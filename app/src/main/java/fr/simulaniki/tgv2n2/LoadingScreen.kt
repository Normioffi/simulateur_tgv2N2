package fr.simulaniki.tgv2n2

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.milliseconds

class LoadingScreen : AppCompatActivity() {
    private var countDownTimer: CountDownTimer? = null
    private var telemetryJob: Job? = null

    private var url: String? = null
    private var isTestMode: Boolean = false
    private var isNavigating: Boolean = false

    private lateinit var timerIcon: ImageView
    private lateinit var frameBack: FrameLayout
    private lateinit var firstScreenIntent: Intent

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_loading_screen)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.loader)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        hideStatusBar()

        val sharedPrefs = getSharedPreferences("userSet", MODE_PRIVATE)
        val savedUrl = sharedPrefs.getString("url", null)
        if (savedUrl.isNullOrBlank()) {
            finish()
            return
        }

        url = savedUrl
        isTestMode = intent.getBooleanExtra("TEST_MODE", false)
        firstScreenIntent = Intent(this, FirstScreen::class.java)

        timerIcon = findViewById(R.id.LoadIcon)
        frameBack = findViewById(R.id.LoadBg)

        if (isTestMode) {
            Log.i("SYSTEM_TEST", "Système en test.")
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
        if (!isTestMode && !isNavigating && isOnline(this)) {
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
                while (isActive && !isNavigating) {
                    try {
                        val result =
                            withContext(Dispatchers.IO) {
                                GetLHData(currentUrl).getData().data
                            }

                        if (result != null) {
                            val dmiPower = result.telemetry.dmi.power
                            val startup = result.telemetry.systems.startup
                            val bsi = result.telemetry.indicators.bsi

                            when {
                                dmiPower == 1f && startup == 1f && bsi == 1f -> {
                                    if (countDownTimer == null) {
                                        Log.i(
                                            "SYSTEM_DMI_LOADER_STARTED",
                                            "DMI est inactif, démarrage du temps de chargement.",
                                        )
                                        startTimer(firstScreenIntent)
                                    }
                                }

                                dmiPower == 1f && startup == 1f && bsi != 1f -> {
                                    Log.i(
                                        "SYSTEM_DMI_LOADER_ALREADY_DONE",
                                        "DMI est déjà actif. Passage à l'écran principal.",
                                    )
                                    navigateToFirstScreen(firstScreenIntent)
                                    return@launch
                                }

                                dmiPower == 0f -> {
                                    Log.i("SYSTEM_DMI_OFF", "DMI est inactif et éteint.")
                                    cancelTimer()
                                    timerIcon.visibility = View.INVISIBLE
                                    frameBack.visibility = View.INVISIBLE
                                }
                            }
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.e("LOADER_TELEMETRY_ERR", "Erreur lors de la lecture de l'état DMI", e)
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

    private fun navigateToFirstScreen(targetIntent: Intent) {
        if (isNavigating) return
        isNavigating = true
        cancelTimer()
        targetIntent.putExtra("DMILoaded", true)
        startActivity(targetIntent)
        finish()
    }

    fun startTimer(intent: Intent) {
        cancelTimer()
        countDownTimer =
            object : CountDownTimer(LOADER_DURATION_MS, TICK_INTERVAL_MS) {
                override fun onTick(millisUntilFinished: Long) {
                    Log.i("COUNTDOWN_TICK", millisUntilFinished.toString())
                    if (millisUntilFinished in REVEAL_MAX_MS..REVEAL_MIN_MS) {
                        timerIcon.visibility = View.VISIBLE
                        frameBack.visibility = View.VISIBLE
                    }
                }

                override fun onFinish() {
                    countDownTimer = null
                    navigateToFirstScreen(intent)
                }
            }.start()
    }

    fun cancelTimer() {
        countDownTimer?.cancel()
        countDownTimer = null
    }

    private fun hideStatusBar() {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    companion object {
        private const val POLL_INTERVAL_MS = 1_000L
        private const val LOADER_DURATION_MS = 71_000L
        private const val TICK_INTERVAL_MS = 1_000L
        private const val REVEAL_MIN_MS = 37_000L
        private const val REVEAL_MAX_MS = 36_000L
    }
}
