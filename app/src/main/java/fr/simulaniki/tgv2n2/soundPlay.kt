package fr.simulaniki.tgv2n2

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool

object TVMSound {
    private var soundPool: SoundPool? = null
    private var soundTvmId: Int = 0
    private var soundEtcsId: Int = 0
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

            soundTvmId = soundPool?.load(context.applicationContext, R.raw.tvmsound, 1) ?: 0
            soundEtcsId = soundPool?.load(context.applicationContext, R.raw.etcs, 1) ?: 0
        }
    }

    fun playTvm(context: Context) {
        if (soundPool == null) {
            init(context)
        }

        if (isLoaded) {
            soundPool?.play(soundTvmId, 1f, 1f, 0, 0, 1f)
        }
    }

    fun playEtcs(context: Context) {
        if (soundPool == null) {
            init(context)
        }

        if (isLoaded) {
            soundPool?.play(soundEtcsId, 1f, 1f, 0, 0, 1f)
        }
    }

    fun release() {
        soundPool?.release()
        soundPool = null
        isLoaded = false
    }
}
