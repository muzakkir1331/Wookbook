package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.model.CatFriend
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * 100% offline procedural PCM sound synthesizer using Android's native AudioTrack.
 * Synthesizes warm kitten meows, cozy purrs, baby mews, kitty chirps, watery bubble bloops,
 * and gentle pentatonic marimba chimes with zero external files or network access.
 */
class ToddlerSoundEngine {

    private val sampleRate = 44100
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val muted = AtomicBoolean(false)
    private val activeTracks = AtomicInteger(0)
    private val maxConcurrentTracks = 5
    private val lastPaintSoundMs = AtomicLong(0L)

    // Warm C-major pentatonic marimba notes for finger painting
    private val pentatonicFrequencies = doubleArrayOf(
        523.25, // C5
        587.33, // D5
        659.25, // E5
        783.99, // G5
        880.00, // A5
        1046.50 // C6
    )

    private val paintNotesCache: List<ShortArray> by lazy {
        pentatonicFrequencies.map { freq -> synthesizeMarimbaNote(freq, 0.24, 0.42) }
    }

    private val catSoundCache: Map<CatFriend, ShortArray> by lazy {
        mapOf(
            CatFriend.TABBY to synthesizeTabbyMeow(),
            CatFriend.TUXEDO to synthesizeTuxedoPurr(),
            CatFriend.CALICO to synthesizeCalicoMew(),
            CatFriend.SIAMESE to synthesizeSiameseChirp()
        )
    }

    private val peekOpenBuffer: ShortArray by lazy { synthesizePeekABooOpen() }
    private val peekCloseBuffer: ShortArray by lazy { synthesizePeekABooClose() }
    private val gateUnlockedBuffer: ShortArray by lazy { synthesizeGateUnlocked() }

    fun setMuted(isMuted: Boolean) {
        muted.set(isMuted)
    }

    fun playPaintSparkle(normalizedY: Float, isStrokeStart: Boolean) {
        if (muted.get()) return
        val now = System.currentTimeMillis()
        val throttleMs = if (isStrokeStart) 55L else 135L
        val previous = lastPaintSoundMs.get()
        if (now - previous < throttleMs) return
        if (!lastPaintSoundMs.compareAndSet(previous, now)) return

        val clamped = (1f - normalizedY.coerceIn(0f, 1f))
        val index = (clamped * (paintNotesCache.size - 1)).toInt()
            .coerceIn(0, paintNotesCache.lastIndex)
        playPcm(paintNotesCache[index])
    }

    fun playCatSound(cat: CatFriend) {
        if (muted.get()) return
        val samples = catSoundCache[cat] ?: return
        playPcm(samples)
    }

    fun playBubblePop(sizeRatio: Float) {
        if (muted.get()) return
        val clamped = sizeRatio.coerceIn(0f, 1f)
        val startFreq = 420.0 - clamped * 170.0
        val samples = synthesizeBubbleBloop(startFreq)
        playPcm(samples)
    }

    fun playPeekABooFlip(revealed: Boolean) {
        if (muted.get()) return
        playPcm(if (revealed) peekOpenBuffer else peekCloseBuffer)
    }

    fun playGateHoldTick(step: Int) {
        if (muted.get()) return
        val freq = when (step) {
            1 -> 440.0
            2 -> 554.37
            else -> 659.25
        }
        playPcm(synthesizeMarimbaNote(freq, 0.10, 0.22))
    }

    fun playGateUnlocked() {
        if (muted.get()) return
        playPcm(gateUnlockedBuffer)
    }

    fun release() {
        scope.cancel()
    }

    private fun playPcm(samples: ShortArray) {
        if (samples.isEmpty() || muted.get()) return
        if (activeTracks.get() >= maxConcurrentTracks) return

        scope.launch {
            if (activeTracks.incrementAndGet() > maxConcurrentTracks) {
                activeTracks.decrementAndGet()
                return@launch
            }

            var track: AudioTrack? = null
            try {
                val byteLength = samples.size * 2
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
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
                    .setBufferSizeInBytes(byteLength)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(samples, 0, samples.size)
                track.play()

                val durationMs = ((samples.size.toDouble() / sampleRate) * 1000.0).toLong() + 80L
                delay(durationMs)
            } catch (_: Throwable) {
                // Gracefully ignore audio contention
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Throwable) {
                }
                activeTracks.decrementAndGet()
            }
        }
    }

    private fun synthesizeMarimbaNote(freq: Double, durationSec: Double, volume: Double): ShortArray {
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val attack = (t / 0.008).coerceAtMost(1.0)
            val decay = exp(-t * 11.0)
            val env = attack * decay
            val wave = sin(2.0 * PI * freq * t) +
                0.22 * sin(2.0 * PI * freq * 2.0 * t) * exp(-t * 18.0) +
                0.08 * sin(2.0 * PI * freq * 3.0 * t) * exp(-t * 26.0)
            out[i] = toPcm16(wave * env * volume)
        }
        return out
    }

    private fun synthesizeBubbleBloop(startFreq: Double): ShortArray {
        val durationSec = 0.115
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val progress = t / durationSec
            val freq = startFreq * (1.0 + 2.4 * progress * progress)
            phase += 2.0 * PI * freq / sampleRate
            val env = sin(PI * progress) * exp(-progress * 1.4)
            val wave = sin(phase) + 0.18 * sin(phase * 2.0)
            out[i] = toPcm16(wave * env * 0.62)
        }
        return out
    }

    /**
     * Sunny Tabby: Classic melodic rising-and-falling warm kitten "Meow!"
     */
    private fun synthesizeTabbyMeow(): ShortArray {
        val durationSec = 0.58
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val p = t / durationSec
            // Smooth vocal contour: rise "Me-" -> peak "-ow" -> gentle drop
            val freq = when {
                p < 0.30 -> 520.0 + (p / 0.30) * 280.0
                p < 0.60 -> 800.0 + 14.0 * sin(2.0 * PI * 8.0 * t)
                else -> 800.0 - ((p - 0.60) / 0.40) * 350.0
            }
            phase += 2.0 * PI * freq / sampleRate
            val attack = (t / 0.045).coerceAtMost(1.0)
            val release = ((durationSec - t) / 0.14).coerceIn(0.0, 1.0)
            // Soft formant-like harmonic blend for vocal warmth
            val vowelBright = sin(PI * p)
            val wave = 0.56 * sin(phase) +
                (0.28 + 0.14 * vowelBright) * sin(phase * 2.0) +
                (0.14 + 0.10 * vowelBright) * sin(phase * 3.0) +
                0.06 * sin(phase * 4.0)
            out[i] = toPcm16(wave * attack * release * 0.48)
        }
        return out
    }

    /**
     * Cozy Tuxedo: Warm, soothing rhythmic cat "Purrrrr!" rumble
     */
    private fun synthesizeTuxedoPurr(): ShortArray {
        val durationSec = 0.78
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val p = t / durationSec
            val baseFreq = 115.0 + 14.0 * sin(2.0 * PI * 1.4 * t)
            phase += 2.0 * PI * baseFreq / sampleRate
            // Signature 26Hz feline purr pulse envelope
            val purrPulse = 0.42 + 0.58 * (0.5 + 0.5 * sin(2.0 * PI * 26.0 * t))
            val breathWave = 0.70 + 0.30 * sin(PI * p)
            val attack = (t / 0.09).coerceAtMost(1.0)
            val release = ((durationSec - t) / 0.16).coerceIn(0.0, 1.0)
            val wave = 0.65 * sin(phase) +
                0.28 * sin(phase * 2.0) +
                0.12 * sin(phase * 3.0)
            out[i] = toPcm16(wave * purrPulse * breathWave * attack * release * 0.55)
        }
        return out
    }

    /**
     * Playful Calico: Adorable high-pitched double baby kitten "Mew! Mew!"
     */
    private fun synthesizeCalicoMew(): ShortArray {
        val durationSec = 0.50
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val localT = when {
                t < 0.19 -> t
                t in 0.25..0.47 -> t - 0.25
                else -> -1.0
            }
            if (localT < 0.0) {
                out[i] = 0
                continue
            }
            val segLen = if (t < 0.19) 0.19 else 0.22
            val p = (localT / segLen).coerceIn(0.0, 1.0)
            val basePeak = if (t < 0.19) 1080.0 else 1180.0
            val freq = 760.0 + (basePeak - 760.0) * sin(PI * p * 0.85)
            phase += 2.0 * PI * freq / sampleRate
            val env = sin(PI * p) * (1.0 - 0.18 * p)
            val wave = 0.62 * sin(phase) +
                0.28 * sin(phase * 2.0) +
                0.12 * sin(phase * 3.0)
            out[i] = toPcm16(wave * env * 0.44)
        }
        return out
    }

    /**
     * Fluffy Siamese: Playful rising kitty greeting trill "Prrrp-Chirp!"
     */
    private fun synthesizeSiameseChirp(): ShortArray {
        val durationSec = 0.46
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val p = t / durationSec
            // Rising trill from 420Hz -> 980Hz with rapid 30Hz cat-trill flutter
            val freq = 420.0 + 560.0 * (p * p) + 32.0 * sin(2.0 * PI * 28.0 * t)
            phase += 2.0 * PI * freq / sampleRate
            val trillAmp = 0.74 + 0.26 * sin(2.0 * PI * 30.0 * t)
            val attack = (t / 0.03).coerceAtMost(1.0)
            val release = ((durationSec - t) / 0.11).coerceIn(0.0, 1.0)
            val wave = 0.58 * sin(phase) +
                0.30 * sin(phase * 2.0) +
                0.14 * sin(phase * 3.0)
            out[i] = toPcm16(wave * trillAmp * attack * release * 0.46)
        }
        return out
    }

    private fun synthesizePeekABooOpen(): ShortArray {
        val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.50)
        val stepSec = 0.075
        val durationSec = 0.48
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            var sum = 0.0
            for (n in notes.indices) {
                val start = n * stepSec
                if (t >= start) {
                    val lt = t - start
                    val env = (lt / 0.008).coerceAtMost(1.0) * exp(-lt * 8.5)
                    sum += (sin(2.0 * PI * notes[n] * lt) + 0.2 * sin(4.0 * PI * notes[n] * lt)) * env
                }
            }
            out[i] = toPcm16(sum * 0.28)
        }
        return out
    }

    private fun synthesizePeekABooClose(): ShortArray {
        val durationSec = 0.28
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            var sum = 0.0
            val env1 = (t / 0.01).coerceAtMost(1.0) * exp(-t * 12.0)
            sum += sin(2.0 * PI * 783.99 * t) * env1
            if (t >= 0.09) {
                val lt = t - 0.09
                val env2 = (lt / 0.01).coerceAtMost(1.0) * exp(-lt * 10.0)
                sum += sin(2.0 * PI * 587.33 * lt) * env2
            }
            out[i] = toPcm16(sum * 0.34)
        }
        return out
    }

    private fun synthesizeGateUnlocked(): ShortArray {
        val durationSec = 0.32
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            var sum = 0.0
            val env1 = (t / 0.008).coerceAtMost(1.0) * exp(-t * 10.0)
            sum += sin(2.0 * PI * 587.33 * t) * env1
            if (t >= 0.075) {
                val lt = t - 0.075
                val env2 = (lt / 0.008).coerceAtMost(1.0) * exp(-lt * 9.0)
                sum += sin(2.0 * PI * 880.0 * lt) * env2
            }
            out[i] = toPcm16(sum * 0.32)
        }
        return out
    }

    private fun toPcm16(value: Double): Short {
        return (value.coerceIn(-0.98, 0.98) * Short.MAX_VALUE).toInt().toShort()
    }
}
