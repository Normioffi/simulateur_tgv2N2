package fr.simulaniki.tgv2n2

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.isGone
import androidx.core.view.isInvisible
import androidx.core.widget.doOnTextChanged
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.time.Duration.Companion.milliseconds

class FirstScreen : AppCompatActivity() {
    private var telemetryJob: Job? = null
    private var testJob: Job? = null
    private var countDownTimer: CountDownTimer? = null

    private lateinit var tvmBar: ConstraintLayout
    private lateinit var tvmCent: TextView
    private lateinit var tvmDix: TextView
    private lateinit var tvmUn: TextView
    private lateinit var speedometer: SpeedometerController
    private lateinit var aiguille: ImageView
    private lateinit var aiguilleVit: TextView
    private lateinit var chosenSpeed: EditText

    private var url: String = ""
    private var autoBrightness: Boolean = false
    private var smoothNeedle: Boolean = false
    private var isTestMode: Boolean = false
    private var topBrightness: Float = 0.75f
    private var lowestBrightness: Float = 0.25f
    private var isDmiLoaded: Boolean = false
    private var prevSpeed: Float = 0f
    private var oldTvmCode: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sharedPrefs = getSharedPreferences("userSet", MODE_PRIVATE)
        val savedUrl = sharedPrefs.getString("url", null)
        if (savedUrl.isNullOrBlank()) {
            finish()
            return
        }

        url = savedUrl
        autoBrightness = sharedPrefs.getBoolean("autoBrightness", false)
        smoothNeedle = sharedPrefs.getBoolean("smoothNeedle", false)
        isTestMode = intent.getBooleanExtra("TEST_MODE", false)
        isDmiLoaded = intent.getBooleanExtra("DMILoaded", false)
        topBrightness = sharedPrefs.getFloat("SelfChosenBrightnessTop", 0.75f).coerceIn(0.01f, 1.0f)
        lowestBrightness =
            sharedPrefs.getFloat("SelfChosenBrightnessLow", 0.25f).coerceIn(0.01f, 1.0f)
        white_los =
            if (sharedPrefs.getBoolean("tvmAnnounce", false)) {
                R.drawable.white_los
            } else {
                R.drawable.white_cube
            }
        TVMSound.init(this@FirstScreen)

        hideStatusBar()
        setContentView(R.layout.activity_first_screen)

        bindViews()
        speedometer =
            SpeedometerController(
                needle = aiguille,
                speedText = aiguilleVit,
                maxSpeed = MAX_SPEED,
            )
        speedometer.setSpeed(0f)

        if (isTestMode) {
            Log.i("SYSTEM_TEST", "Système est en test.")
            chosenSpeed.visibility = View.VISIBLE
            startSpeedometerTest()
        } else {
            Log.i("SYSTEM_NOT_TEST", "Système n'est pas en test.")
            chosenSpeed.visibility = View.GONE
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
        if (isTestMode) {
            startTVMTest()
            TVMSound.init(this@FirstScreen)
        } else if (isOnline(this)) {
            TVMSound.init(this@FirstScreen)
            startTelemetryLoop()
        }
    }

    override fun onStop() {
        stopActiveLoops()
        TVMSound.release()
        super.onStop()
    }

    override fun onDestroy() {
        stopActiveLoops()
        TVMSound.release()
        super.onDestroy()
    }

    private fun bindViews() {
        tvmBar = findViewById(R.id.tvmBar)
        tvmCent = findViewById(R.id.tvmCent)
        tvmDix = findViewById(R.id.tvmDix)
        tvmUn = findViewById(R.id.tvmUn)
        aiguille = findViewById(R.id.aiguille)
        aiguilleVit = findViewById(R.id.aiguilleVit)
        chosenSpeed = findViewById(R.id.choosenSpeed)
    }

    private fun hideStatusBar() {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    private fun startTelemetryLoop() {
        if (telemetryJob?.isActive == true) return

        telemetryJob =
            lifecycleScope.launch {
                while (isActive) {
                    try {
                        val result =
                            withContext(Dispatchers.IO) {
                                GetLHData(url).getData().data
                            }
                        if (result != null) {
                            if (!checkDMI()) return@launch
                            if (autoBrightness) setBrightness(result.telemetry)
                            setTVM(result.telemetry.tvm)
                            setSpeed(result.telemetry.speed, smoothNeedle)
                            if (result.telemetry.etcs.sounds.sound1 == 1f) {
                                TVMSound.playEtcs(this@FirstScreen)
                            }
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.e(
                            "TELEMETRY_ERROR",
                            "Erreur lors de la récupération de la télémétrie",
                            e,
                        )
                    }

                    delay(POLL_INTERVAL_MS.milliseconds)
                }
            }
    }

    private fun stopActiveLoops() {
        telemetryJob?.cancel()
        telemetryJob = null
        testJob?.cancel()
        testJob = null
        cancelTimer()
    }

    private fun startTimer() {
        cancelTimer()
        countDownTimer =
            object : CountDownTimer(BRIGHTNESS_TIMEOUT_MS, TICK_INTERVAL_MS) {
                override fun onTick(millisUntilFinished: Long) = Unit

                override fun onFinish() {
                    updateScreenBrightness(lowestBrightness)
                }
            }.start()
    }

    private fun cancelTimer() {
        countDownTimer?.cancel()
        countDownTimer = null
    }

    private fun updateScreenBrightness(brightness: Float) {
        val params = window.attributes
        params.screenBrightness = brightness.coerceIn(0.01f, 1.0f)
        window.attributes = params
    }

    private fun setBrightness(telemetry: Telemetry) {
        val actualSpeed = telemetry.speed.kmh
        if (abs(actualSpeed - prevSpeed) > SPEED_DELTA_THRESHOLD) {
            updateScreenBrightness(topBrightness)
            prevSpeed = actualSpeed
            cancelTimer()
        } else if (countDownTimer == null) {
            startTimer()
        }
    }

    private fun setSpeed(
        result: Speed,
        smooth: Boolean,
    ) {
        val targetSpeed = if (result.kmh >= 0.9f) result.kmh - 1f else 0f
        if (smooth) {
            speedometer.animateSpeed(targetSpeed)
        } else {
            speedometer.setSpeed(targetSpeed)
        }
    }

    private fun checkDMI(): Boolean =
        if (!isDmiLoaded) {
            Log.i("SYSTEM_DMI_CHECK", "DMI est inactif. Passage au loader.")
            startActivity(Intent(this@FirstScreen, LoadingScreen::class.java))
            stopActiveLoops()
            finish()
            false
        } else {
            Log.i("SYSTEM_DMI_CHECK", "DMI est actif.")
            true
        }

    private fun setTVM(tvm: Tvm) {
        if (tvm.enabled != 1) return

        if (tvm.beep == 1) TVMSound.playTvm(this)

        val code =
            when {
                tvm.code > 1 -> {
                    "unarmed"
                }

                tvm.execution > 0 -> {
                    Log.i("TVM_EXECUTION_${tvm.execution}", "Vitesse exécution")
                    "e${tvm.execution}"
                }

                tvm.annonce > 0 -> {
                    Log.i("TVM_ANNONCE_${tvm.annonce}", "Vitesse annonce")
                    "a${tvm.annonce}"
                }

                tvm.plafond > 0 -> {
                    Log.i("TVM_PLAFOND_${tvm.plafond}", "Vitesse plafond")
                    "p${tvm.plafond}"
                }

                else -> {
                    null
                }
            }

        if (code != null) {
            tvmUI(code)
        }
    }

    private fun tvmUI(code: String) {
        if (code == oldTvmCode) return
        oldTvmCode = code

        if (tvmBar.isGone || tvmBar.isInvisible) {
            tvmBar.visibility = View.VISIBLE
        }

        val display = TVMCode.fromCode(code) ?: return
        val textColor = getColor(display.color)

        applyTvmDigit(tvmCent, display.centaine, display.drawable, textColor)
        applyTvmDigit(tvmDix, display.dizaine, display.drawable, textColor)
        applyTvmDigit(tvmUn, display.unite, display.drawable, textColor)
    }

    private fun applyTvmDigit(
        view: TextView,
        digitText: String,
        drawableRes: Int,
        colorInt: Int,
    ) {
        view.text = digitText
        view.setBackgroundResource(drawableRes)
        view.setTextColor(colorInt)
    }

    private fun startTVMTest() {
        val values = TVMCode.entries
        testJob?.cancel()
        Log.i("TVM_SYS_TEST", "Système TVM en test.")

        testJob =
            lifecycleScope.launch {
                while (isActive) {
                    for (tvm in values) {
                        tvmUI(tvm.code)
                        Log.i("TVM_SYS_TEST_${tvm.code}", "Code TVM: ${tvm.code}")
                        delay(TVM_TEST_STEP_MS.milliseconds)
                    }
                }
            }
    }

    private fun startSpeedometerTest() {
        chosenSpeed.doOnTextChanged { text, _, _, _ ->
            val rawInput = text?.toString().orEmpty()
            if (rawInput.isEmpty()) return@doOnTextChanged

            val parsedSpeed = rawInput.toFloatOrNull()
            if (parsedSpeed != null) {
                speedometer.animateSpeed(parsedSpeed.coerceIn(0f, MAX_SPEED))
            } else {
                chosenSpeed.setText("")
            }
        }
    }

    companion object {
        private const val MAX_SPEED = 400f
        private const val POLL_INTERVAL_MS = 250L
        private const val BRIGHTNESS_TIMEOUT_MS = 30_000L
        private const val TICK_INTERVAL_MS = 1_000L
        private const val SPEED_DELTA_THRESHOLD = 5f
        private const val TVM_TEST_STEP_MS = 3_500L
    }
}