package fr.simulaniki.tgv2n2

import android.animation.ValueAnimator
import android.widget.ImageView
import android.widget.TextView
import kotlin.math.roundToInt

class SpeedometerController(
    private val needle: ImageView,
    private val speedText: TextView,
    private val maxSpeed: Float = 320f,
) {
    private var currentSpeed = 0f
    private var speedAnimator: ValueAnimator? = null

    private val calibration =
        listOf(
            0f to -152.5f,
            10f to -143f,
            20f to -135f,
            30f to -125f,
            40f to -115f,
            50f to -105f,
            60f to -95f,
            70f to -85f,
            80f to -75f,
            90f to -65f,
            100f to -53.5f,
            110f to -43.5f,
            120f to -33f,
            130f to -22f,
            140f to -11.5f,
            150f to 0.25f,
            160f to 10.75f,
            170f to 22f,
            180f to 33f,
            190f to 43.5f,
            200f to 54f,
            210f to 59f,
            220f to 64f,
            230f to 68.75f,
            240f to 74.5f,
            250f to 80f,
            260f to 85f,
            270f to 90f,
            280f to 95f,
            290f to 100f,
            300f to 105f,
            310f to 110f,
            320f to 115f,
            330f to 120f,
            340f to 125f,
            350f to 129.5f,
            360f to 134.5f,
            370f to 139f,
            380f to 143.5f,
            390f to 147.5f,
            400f to 152.5f,
        )

    /**
     * Met directement à jour la vitesse, sans animation.
     */
    fun setSpeed(speed: Float) {
        val normalizedSpeed = speed.coerceIn(0f, maxSpeed)

        currentSpeed = normalizedSpeed
        needle.rotation = speedToAngle(normalizedSpeed)
        speedText.text = normalizedSpeed.roundToInt().toString()
    }

    /**
     * Met à jour la vitesse avec une animation fluide.
     */
    fun animateSpeed(
        speed: Float,
        duration: Long = 300L,
    ) {
        val targetSpeed = speed.coerceIn(0f, maxSpeed)

        speedAnimator?.cancel()

        speedAnimator =
            ValueAnimator.ofFloat(currentSpeed, targetSpeed).apply {
                this.duration = duration

                addUpdateListener { animator ->
                    val animatedSpeed = animator.animatedValue as Float

                    currentSpeed = animatedSpeed
                    needle.rotation = speedToAngle(animatedSpeed)
                    speedText.text = (animatedSpeed.roundToInt()).toString()
                }

                start()
            }
    }

    private fun speedToAngle(speed: Float): Float {
        val clamped = speed.coerceIn(0f, maxSpeed)

        val lower =
            calibration.lastOrNull {
                it.first <= clamped
            } ?: calibration.first()

        val upper =
            calibration.firstOrNull {
                it.first >= clamped
            } ?: calibration.last()

        if (lower.first == upper.first) {
            return lower.second
        }

        val ratio =
            (clamped - lower.first) /
                (upper.first - lower.first)

        return lower.second +
            (upper.second - lower.second) * ratio
    }

    fun release() {
        speedAnimator?.cancel()
        speedAnimator = null
    }
}
