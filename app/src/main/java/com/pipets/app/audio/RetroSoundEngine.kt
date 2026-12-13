package com.pipets.app.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.min

/**
 * Pure-Kotlin 8-bit square-wave piezo buzzer synthesizer.
 * Recreates the classic Tamagotchi / Digivice "beep-boop" sound without external audio assets.
 */
class RetroSoundEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile
    var enabled: Boolean = true

    data class Note(val freqHz: Double, val durationMs: Int, val gapMs: Int = 18)

    fun beepSelect() = playNotes(listOf(Note(1320.0, 32, 0)))

    fun beepConfirm() = playNotes(listOf(Note(1568.0, 38, 12), Note(2093.0, 52, 0)))

    fun beepCancel() = playNotes(listOf(Note(988.0, 42, 0)))

    fun beepError() = playNotes(listOf(Note(330.0, 75, 20), Note(262.0, 95, 0)))

    fun playEat() = playNotes(
        listOf(
            Note(784.0, 45, 25),
            Note(988.0, 45, 25),
            Note(1175.0, 65, 0),
        ),
    )

    fun playClean() = playNotes(
        listOf(
            Note(1047.0, 40, 15),
            Note(1319.0, 40, 15),
            Note(1568.0, 45, 15),
            Note(2093.0, 70, 0),
        ),
    )

    fun playHappy() = playNotes(
        listOf(
            Note(1047.0, 50, 18),
            Note(1319.0, 50, 18),
            Note(1568.0, 85, 0),
        ),
    )

    fun playHatchFanfare() = playNotes(
        listOf(
            Note(523.25, 65, 20),
            Note(659.25, 65, 20),
            Note(783.99, 65, 20),
            Note(1046.50, 110, 25),
            Note(783.99, 65, 18),
            Note(1046.50, 170, 0),
        ),
    )

    fun playEvolveFanfare() = playNotes(
        listOf(
            Note(587.33, 60, 16),
            Note(739.99, 60, 16),
            Note(880.00, 60, 16),
            Note(1174.66, 80, 18),
            Note(1479.98, 180, 0),
        ),
    )

    private fun playNotes(notes: List<Note>) {
        if (!enabled) return
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val totalSamples = notes.sumOf {
                    ((it.durationMs + it.gapMs) * sampleRate) / 1000
                }
                if (totalSamples <= 0) return@runCatching

                val pcm = ShortArray(totalSamples)
                var offset = 0
                val amplitude = (Short.MAX_VALUE * 0.22).toInt()

                for (note in notes) {
                    val noteSamples = (note.durationMs * sampleRate) / 1000
                    val gapSamples = (note.gapMs * sampleRate) / 1000
                    val period = if (note.freqHz > 0.0) sampleRate / note.freqHz else 0.0
                    val fadeSamples = min(80, noteSamples / 5).coerceAtLeast(1)

                    for (i in 0 until noteSamples) {
                        val env = when {
                            i < fadeSamples -> i.toDouble() / fadeSamples
                            i > noteSamples - fadeSamples -> (noteSamples - i).toDouble() / fadeSamples
                            else -> 1.0
                        }
                        val wave = if (period > 0.0 && ((i % period) < period * 0.5)) 1.0 else -1.0
                        if (offset < pcm.size) {
                            pcm[offset++] = (wave * amplitude * env).toInt().toShort()
                        }
                    }
                    repeat(gapSamples) {
                        if (offset < pcm.size) pcm[offset++] = 0
                    }
                }

                val byteSize = pcm.size * 2
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build(),
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build(),
                    )
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(byteSize)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                val playDurationMs = (totalSamples * 1000L) / sampleRate + 40L
                Thread.sleep(playDurationMs)
                track.stop()
                track.release()
            }
        }
    }

    fun release() {
        scope.cancel()
    }
}
