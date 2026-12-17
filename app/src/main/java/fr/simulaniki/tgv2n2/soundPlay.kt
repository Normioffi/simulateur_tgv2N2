package fr.simulaniki.tgv2n2

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool

object TVMSound {
    private var soundPool: SoundPool? = null
    private var soundId: Int = 0
    private var isLoaded = false

    fun init(context: Context) {
        if (soundPool == null) {
            val audioAttributes =
                AudioAttributes
                    .Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()

            soundPool =
                SoundPool
                    .Builder()
                    .setMaxStreams(2)
                    .setAudioAttributes(audioAttributes)
                    .build()

            soundPool?.setOnLoadCompleteListener { _, _, status ->
                if (status == 0) isLoaded = true
            }

            soundId = soundPool?.load(context.applicationContext, R.raw.tvmsound, 1) ?: 0
        }
    }

    fun play(context: Context) {
        if (soundPool == null) {
            init(context)
        }

        if (isLoaded) {
            soundPool?.play(soundId, 1f, 1f, 0, 0, 1f)
        }
    }

    fun release() {
        soundPool?.release()
        soundPool = null
        isLoaded = false
    }
}
