package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Zero-asset procedural synthesizer for Neon Rush SFX and 128 BPM synthwave music.
 */
class SoundEngine {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    var musicEnabled: Boolean = true
        set(value) {
            field = value
            updateMusicPlayback()
        }

    @Volatile
    var appForegrounded: Boolean = true
        set(value) {
            field = value
            updateMusicPlayback()
        }

    @Volatile
    var musicDucked: Boolean = false

    private var musicJob: Job? = null
    private val activeSfxTracks = mutableListOf<AudioTrack>()
    private val trackLock = Any()

    // Pre-baked PCM buffers for instant, zero-allocation playback
    private val coinBuffer: ShortArray by lazy { buildCoinBuffer(1.0f) }
    private val jumpBuffer: ShortArray by lazy { buildJumpBuffer() }
    private val slideBuffer: ShortArray by lazy { buildSlideBuffer() }
    private val laneBuffer: ShortArray by lazy { buildLaneBuffer() }
    private val nearMissBuffer: ShortArray by lazy { buildNearMissBuffer() }
    private val crashBuffer: ShortArray by lazy { buildCrashBuffer() }
    private val clickBuffer: ShortArray by lazy { buildClickBuffer() }
    private val rewardBuffer: ShortArray by lazy { buildRewardBuffer() }
    private val musicLoopBuffer: ShortArray by lazy { buildSynthwaveLoop() }

    fun startIfReady() {
        updateMusicPlayback()
    }

    private fun updateMusicPlayback() {
        val shouldPlay = musicEnabled && appForegrounded
        if (shouldPlay && (musicJob == null || musicJob?.isActive != true)) {
            startMusicLoop()
        } else if (!shouldPlay) {
            musicJob?.cancel()
            musicJob = null
        }
    }

    private fun startMusicLoop() {
        musicJob?.cancel()
        musicJob = scope.launch {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(4096)

            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            runCatching { track.play() }
            val loop = musicLoopBuffer
            val chunkSize = 1024
            var offset = 0
            try {
                while (isActive && musicEnabled && appForegrounded) {
                    val count = minOf(chunkSize, loop.size - offset)
                    if (musicDucked) {
                        val ducked = ShortArray(count) { i -> (loop[offset + i] * 0.45f).toInt().toShort() }
                        track.write(ducked, 0, count)
                    } else {
                        track.write(loop, offset, count)
                    }
                    offset += count
                    if (offset >= loop.size) offset = 0
                }
            } catch (_: Throwable) {
            } finally {
                runCatching {
                    track.pause()
                    track.flush()
                    track.release()
                }
            }
        }
    }

    fun playCoin(combo: Int = 1) {
        if (!soundEnabled) return
        if (combo <= 1) {
            playSfxBuffer(coinBuffer, 0.55f)
        } else {
            val pitchScale = 1f + (combo.coerceAtMost(8) - 1) * 0.045f
            scope.launch { playSfxBuffer(buildCoinBuffer(pitchScale), 0.58f) }
        }
    }

    fun playJump() {
        if (!soundEnabled) return
        playSfxBuffer(jumpBuffer, 0.55f)
    }

    fun playSlide() {
        if (!soundEnabled) return
        playSfxBuffer(slideBuffer, 0.50f)
    }

    fun playLaneSwitch() {
        if (!soundEnabled) return
        playSfxBuffer(laneBuffer, 0.36f)
    }

    fun playNearMiss() {
        if (!soundEnabled) return
        playSfxBuffer(nearMissBuffer, 0.65f)
    }

    fun playCrash() {
        if (!soundEnabled) return
        playSfxBuffer(crashBuffer, 0.78f)
    }

    fun playClick() {
        if (!soundEnabled) return
        playSfxBuffer(clickBuffer, 0.42f)
    }

    fun playReward() {
        if (!soundEnabled) return
        playSfxBuffer(rewardBuffer, 0.70f)
    }

    private fun playSfxBuffer(pcm: ShortArray, volume: Float) {
        scope.launch {
            runCatching {
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.setVolume(volume)
                synchronized(trackLock) {
                    if (activeSfxTracks.size >= 8) {
                        val oldest = activeSfxTracks.removeAt(0)
                        runCatching { oldest.release() }
                    }
                    activeSfxTracks.add(track)
                }
                track.play()
                val durationMs = (pcm.size * 1000L / sampleRate) + 40L
                kotlinx.coroutines.delay(durationMs)
                synchronized(trackLock) {
                    activeSfxTracks.remove(track)
                }
                runCatching {
                    track.stop()
                    track.release()
                }
            }
        }
    }

    fun release() {
        musicJob?.cancel()
        synchronized(trackLock) {
            activeSfxTracks.forEach { runCatching { it.release() } }
            activeSfxTracks.clear()
        }
        scope.cancel()
    }

    // --- Synthesizers ---

    private fun buildCoinBuffer(pitchScale: Float): ShortArray {
        val len = (sampleRate * 0.14f).toInt()
        val out = ShortArray(len)
        var phase = 0.0
        for (i in 0 until len) {
            val t = i.toFloat() / len
            val freq = (if (t < 0.38f) 987.77f else 1318.51f) * pitchScale
            phase += 2.0 * PI * freq / sampleRate
            val env = exp(-t * 5.2f)
            val s = (sin(phase) * 0.7 + sin(phase * 2.0) * 0.25) * env
            out[i] = (s * 24000).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun buildJumpBuffer(): ShortArray {
        val len = (sampleRate * 0.16f).toInt()
        val out = ShortArray(len)
        var phase = 0.0
        for (i in 0 until len) {
            val t = i.toFloat() / len
            val freq = 230f + 460f * t * t
            phase += 2.0 * PI * freq / sampleRate
            val env = (1f - t) * (1f - t * 0.3f)
            val s = (sin(phase) * 0.65 + (if (sin(phase) > 0) 0.2 else -0.2)) * env
            out[i] = (s * 22000).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun buildSlideBuffer(): ShortArray {
        val len = (sampleRate * 0.18f).toInt()
        val out = ShortArray(len)
        val rng = Random(42)
        var phase = 0.0
        var lp = 0.0
        for (i in 0 until len) {
            val t = i.toFloat() / len
            val freq = 420f * (1f - 0.65f * t)
            phase += 2.0 * PI * freq / sampleRate
            val noise = rng.nextDouble(-1.0, 1.0)
            lp = lp * 0.72 + noise * 0.28
            val env = sin(t * PI).toFloat()
            val s = (lp * 0.65 + sin(phase) * 0.35) * env
            out[i] = (s * 21000).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun buildLaneBuffer(): ShortArray {
        val len = (sampleRate * 0.055f).toInt()
        val out = ShortArray(len)
        var phase = 0.0
        for (i in 0 until len) {
            val t = i.toFloat() / len
            val freq = 340f + 220f * t
            phase += 2.0 * PI * freq / sampleRate
            val env = exp(-t * 4.5f)
            out[i] = (sin(phase) * env * 19000).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun buildNearMissBuffer(): ShortArray {
        val len = (sampleRate * 0.22f).toInt()
        val out = ShortArray(len)
        var phase = 0.0
        val notes = floatArrayOf(880f, 1174.66f, 1567.98f)
        for (i in 0 until len) {
            val t = i.toFloat() / len
            val freq = notes[(t * notes.size).toInt().coerceIn(0, 2)]
            phase += 2.0 * PI * freq / sampleRate
            val env = exp(-t * 3.8f)
            val s = (sin(phase) * 0.6 + sin(phase * 1.5) * 0.3) * env
            out[i] = (s * 23000).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun buildCrashBuffer(): ShortArray {
        val len = (sampleRate * 0.38f).toInt()
        val out = ShortArray(len)
        val rng = Random(99)
        var phase = 0.0
        var lp = 0.0
        for (i in 0 until len) {
            val t = i.toFloat() / len
            val freq = 135f * exp(-t * 3.0f) + 38f
            phase += 2.0 * PI * freq / sampleRate
            val noise = rng.nextDouble(-1.0, 1.0)
            lp = lp * 0.65 + noise * 0.35
            val env = exp(-t * 4.2f)
            val s = (sin(phase) * 0.7 + lp * 0.55) * env
            out[i] = (s * 29000).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun buildClickBuffer(): ShortArray {
        val len = (sampleRate * 0.035f).toInt()
        val out = ShortArray(len)
        var phase = 0.0
        for (i in 0 until len) {
            val t = i.toFloat() / len
            phase += 2.0 * PI * 760.0 / sampleRate
            val env = exp(-t * 9.0f)
            out[i] = (sin(phase) * env * 18000).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun buildRewardBuffer(): ShortArray {
        val notes = floatArrayOf(523.25f, 659.25f, 783.99f, 987.77f, 1046.50f)
        val noteLen = (sampleRate * 0.09f).toInt()
        val total = noteLen * notes.size + (sampleRate * 0.15f).toInt()
        val out = ShortArray(total)
        var phase = 0.0
        for (i in 0 until total) {
            val idx = (i / noteLen).coerceAtMost(notes.lastIndex)
            val localT = (i - idx * noteLen).toFloat() / noteLen
            val freq = notes[idx]
            phase += 2.0 * PI * freq / sampleRate
            val env = if (idx == notes.lastIndex) {
                exp(-((i - idx * noteLen).toFloat() / (total - idx * noteLen)) * 3.2f)
            } else {
                exp(-localT * 2.8f)
            }
            val s = (sin(phase) * 0.65 + sin(phase * 2.0) * 0.25) * env
            out[i] = (s * 24000).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun buildSynthwaveLoop(): ShortArray {
        // 128 BPM -> 16th note = 0.1171875s; 64 steps (4 bars) = 7.5s seamless loop
        val stepSamples = (sampleRate * 0.1171875).toInt()
        val totalSteps = 64
        val totalSamples = stepSamples * totalSteps
        val out = ShortArray(totalSamples)

        // Driving minor synthwave bass progression: A1, F1, G1, E1
        val bassRoots = doubleArrayOf(55.0, 43.65, 49.0, 41.20)
        // Sparkling cyber arpeggio notes per bar
        val arpNotes = arrayOf(
            doubleArrayOf(220.0, 261.63, 329.63, 440.0),
            doubleArrayOf(174.61, 220.0, 261.63, 349.23),
            doubleArrayOf(196.0, 246.94, 293.66, 392.0),
            doubleArrayOf(164.81, 196.0, 246.94, 329.63)
        )

        var bassPhase = 0.0
        var arpPhase = 0.0
        var kickPhase = 0.0
        val rng = Random(1337)

        for (step in 0 until totalSteps) {
            val bar = step / 16
            val stepInBar = step % 16
            val bassFreq = bassRoots[bar] * (if (step % 2 == 1) 2.0 else 1.0)
            val arpFreq = arpNotes[bar][(stepInBar) % 4]
            val hasKick = (stepInBar % 4 == 0)
            val hasSnare = (stepInBar == 4 || stepInBar == 12)
            val hasHat = (step % 2 == 1)

            if (hasKick) kickPhase = 0.0

            for (j in 0 until stepSamples) {
                val sampleIdx = step * stepSamples + j
                val st = j.toDouble() / stepSamples

                // Bass saw-ish synth
                bassPhase += 2.0 * PI * bassFreq / sampleRate
                val bassEnv = exp(-st * 2.8)
                val bassWave = (sin(bassPhase) * 0.65 + sin(bassPhase * 2.0) * 0.25) * bassEnv * 0.34

                // Arp pluck
                arpPhase += 2.0 * PI * arpFreq / sampleRate
                val arpEnv = exp(-st * 4.5)
                val arpWave = sin(arpPhase) * arpEnv * 0.16

                // Punchy kick on quarter beats
                var drum = 0.0
                if (hasKick) {
                    val kFreq = 110.0 * exp(-st * 6.0) + 42.0
                    kickPhase += 2.0 * PI * kFreq / sampleRate
                    drum += sin(kickPhase) * exp(-st * 5.0) * 0.32
                }
                if (hasSnare && st < 0.65) {
                    drum += rng.nextDouble(-1.0, 1.0) * exp(-st * 8.0) * 0.18
                } else if (hasHat && st < 0.35) {
                    drum += rng.nextDouble(-1.0, 1.0) * exp(-st * 14.0) * 0.08
                }

                val mix = bassWave + arpWave + drum
                out[sampleIdx] = (mix * 16500).toInt().coerceIn(-32767, 32767).toShort()
            }
        }
        return out
    }
}
