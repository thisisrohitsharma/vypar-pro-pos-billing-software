package com.example.data.service

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

object SoundEffectsPlayer {

    private val audioScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private const val SAMPLE_RATE = 44100

    /** Crisp tactile POS Pop/Click sound synthesized offline for Photo Grid taps */
    fun playPosPopClick() {
        audioScope.launch {
            playSynthesizedPcm(durationMs = 48) { t, duration ->
                // Quick upward pitch sweep 720Hz -> 1280Hz with sharp exponential decay
                val freq = 720.0 + (560.0 * (t / duration))
                val env = exp(-t * 52.0)
                sin(2.0 * PI * freq * t) * env * 0.45
            }
        }
    }

    /** Authentic 1800Hz Supermarket Barcode Scanner Beep synthesized offline */
    fun playBarcodeScannerBeep() {
        audioScope.launch {
            playSynthesizedPcm(durationMs = 115) { t, duration ->
                val attack = (t / 0.006).coerceIn(0.0, 1.0)
                val release = ((duration - t) / 0.015).coerceIn(0.0, 1.0)
                val env = attack * release
                (sin(2.0 * PI * 1800.0 * t) * 0.55 + sin(2.0 * PI * 3600.0 * t) * 0.12) * env
            }
        }
    }

    private fun playSynthesizedPcm(
        durationMs: Int,
        sampleFormula: (tSec: Double, totalSec: Double) -> Double
    ) {
        runCatching {
            val totalSamples = (SAMPLE_RATE * durationMs) / 1000
            val totalSec = durationMs / 1000.0
            val pcm = ShortArray(totalSamples)
            for (i in 0 until totalSamples) {
                val t = i.toDouble() / SAMPLE_RATE
                val sample = sampleFormula(t, totalSec).coerceIn(-1.0, 1.0)
                pcm[i] = (sample * Short.MAX_VALUE).toInt().toShort()
            }

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 40L)
            track.stop()
            track.release()
        }
    }
}
