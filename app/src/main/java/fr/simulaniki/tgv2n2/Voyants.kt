package fr.simulaniki.tgv2n2

import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.milliseconds

class Voyants : AppCompatActivity() {
    private var telemetryJob: Job? = null
    private var countDownTimer: CountDownTimer? = null
    private var prevDjState: Float = 0f

    private var url: String? = null
    private var autoBrightness: Boolean = true
    private var isTestMode: Boolean = false
    private var topBrightness: Float = 0.75f
    private var lowestBrightness: Float = 0.25f

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: VoyantsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_voyants)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.voyants)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        hideStatusBar()

        val sharedPrefs = getSharedPreferences("userSet", MODE_PRIVATE)
        url = sharedPrefs.getString("url", null)
        autoBrightness = sharedPrefs.getBoolean("autoBrightness", true)
        isTestMode = intent.getBooleanExtra("TEST_MODE", false)
        topBrightness = sharedPrefs.getFloat("SelfChosenBrightnessTop", 0.75f).coerceIn(0.01f, 1.0f)
        lowestBrightness =
            sharedPrefs.getFloat("SelfChosenBrightnessLow", 0.25f).coerceIn(0.01f, 1.0f)

        recyclerView = findViewById(R.id.recyclerVoyants)
        adapter = VoyantsAdapter(voyantChecker(null))
        recyclerView.layoutManager =
            GridLayoutManager(this, GRID_COLUMNS, GridLayoutManager.VERTICAL, false)
        recyclerView.adapter = adapter

        if (isTestMode) {
            Log.i("SYSTEM_VOYANT_TEST", "Système des voyants est en test.")
        } else {
            Log.i("SYSTEM_NOT_TEST", "Système n'est pas en test.")
            if (!isOnline(this)) {
                Log.w("NO_INTERNET", "L'utilisateur n'a pas de connexion internet.")
                AlertDialog
                    .Builder(this)
                    .setTitle("Pas d'internet")
                    .setMessage("Cette application nécessite une connexion internet.")
                    .setOnDismissListener { finish() }
                    .show()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        if (!isTestMode && isOnline(this) && !url.isNullOrBlank()) {
            startTelemetryLoop()
        }
    }

    override fun onStop() {
        stopActiveWork()
        super.onStop()
    }

    override fun onDestroy() {
        stopActiveWork()
        super.onDestroy()
    }

    private fun startTelemetryLoop() {
        if (telemetryJob?.isActive == true) return
        val currentUrl = url ?: return

        telemetryJob =
            lifecycleScope.launch {
                while (isActive) {
                    try {
                        val result =
                            withContext(Dispatchers.IO) {
                                GetLHData(currentUrl).getData().data
                            }

                        if (result != null) {
                            if (autoBrightness) {
                                updateBrightnessFromDj(result.telemetry.indicators.dj)
                            }

                            val newIndicators = voyantChecker(result.telemetry.indicators)
                            // Idéalement : remplacer par adapter.updateIndicators(newIndicators)
                            adapter = VoyantsAdapter(newIndicators)
                            recyclerView.adapter = adapter

                            Log.i("SYSTEM_DMI", result.telemetry.dmi.toString())
                            Log.i("SYSTEM_COMPLETE_VALUES", result.telemetry.systems.toString())
                            Log.i(
                                "SYSTEM_DMI_INITIALIZED",
                                result.telemetry.systems.initialized
                                    .toString(),
                            )
                            Log.i(
                                "SYSTEM_IS_STARTING_DMI",
                                result.telemetry.dmi.power
                                    .toString(),
                            )
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.e(
                            "VOYANTS_TELEMETRY_ERR",
                            "Erreur lors de la mise à jour des voyants",
                            e,
                        )
                    }

                    delay(POLL_INTERVAL_MS.milliseconds)
                }
            }
    }

    private fun stopActiveWork() {
        telemetryJob?.cancel()
        telemetryJob = null
        cancelTimer()
    }

    private fun updateBrightnessFromDj(actualState: Float) {
        if (actualState != prevDjState) {
            setScreenBrightness(topBrightness)
            prevDjState = actualState
            cancelTimer()
        } else if (countDownTimer == null) {
            startTimerForBR()
        }
    }

    private fun setScreenBrightness(brightness: Float) {
        val params = window.attributes
        params.screenBrightness = brightness.coerceIn(0.01f, 1.0f)
        window.attributes = params
    }

    private fun startTimerForBR() {
        cancelTimer()
        countDownTimer =
            object : CountDownTimer(BRIGHTNESS_TIMEOUT_MS, TICK_INTERVAL_MS) {
                override fun onTick(millisUntilFinished: Long) = Unit

                override fun onFinish() {
                    setScreenBrightness(lowestBrightness)
                }
            }.start()
    }

    private fun cancelTimer() {
        countDownTimer?.cancel()
        countDownTimer = null
    }

    private fun hideStatusBar() {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    fun voyantChecker(states: Indicators?): MutableList<Int> {
        val showAllActive = states == null || states.bsi == 1f

        val a1 = if (showAllActive || states?.dj == 1f) R.drawable.voyant_disjoncteur_ouvert else 0
        val a2 =
            if (showAllActive || states?.dj == 1f) R.drawable.voyant_disjoncteur_ouvert_jaune else 0
        val a3 = if (showAllActive || states?.lsGR == 1f) R.drawable.voyant_manipulateur_0 else 0
        val a4 = if (showAllActive) R.drawable.voyant_sablage_automatique else 0
        val a6 = if (showAllActive) R.drawable.voyant_defaut_portes else 0
        val a7 =
            if (showAllActive || states?.authDj == 1f) R.drawable.voyant_autorisation_fermeture_disjoncteur else 0
        val a8 = if (showAllActive) R.drawable.voyant_autre_cabine_utilisee else 0

        val b1 = if (showAllActive) R.drawable.voyant_defaut_traction else 0
        val b2 = if (showAllActive) R.drawable.voyant_defaut_disjoncteur_continu else 0
        val b3 = if (showAllActive) R.drawable.voyant_defaut_anti_enrayeur_batterie else 0
        val b5 = if (showAllActive) R.drawable.voyant_defaut_frein else 0
        val b7 = if (showAllActive) R.drawable.voyant_defaut_surveillance_instabilite else 0
        val b8 = if (states?.bsi == 1f || states?.frvAn == 1f) R.drawable.volet_air_neuf else 0

        val c6 = if (showAllActive || states?.fep == 1f) R.drawable.voyant_fep1 else 0
        val c8 = if (showAllActive || states?.temoinSal == 1f) R.drawable.voyant_sos_lum else 0

        return mutableListOf(
            // Ligne A
            a1,
            a2,
            a3,
            a4,
            0,
            a6,
            a7,
            a8,
            // Ligne B
            b1,
            b2,
            b3,
            0,
            b5,
            0,
            b7,
            b8,
            // Ligne C
            0,
            0,
            0,
            0,
            0,
            c6,
            0,
            c8,
            // Ligne D
            0,
            0,
            0,
            0,
            0,
            0,
            0,
            0,
        )
    }

    companion object {
        private const val GRID_COLUMNS = 8
        private const val POLL_INTERVAL_MS = 250L
        private const val BRIGHTNESS_TIMEOUT_MS = 30_000L
        private const val TICK_INTERVAL_MS = 1_000L
    }
}
