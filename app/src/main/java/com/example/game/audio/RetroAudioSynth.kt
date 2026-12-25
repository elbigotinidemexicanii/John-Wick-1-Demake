package com.example.game.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight zero-dependency procedural retro PCM audio synthesizer.
 * Mirrors the Web Audio API synth spec from Parte IV (dry shots, empty click,
 * brass clink, CQC impact, coin chime, and pulsing Red Circle synth bass).
 */
class RetroAudioSynth {
    private val sampleRate = 22050
    private val executor = Executors.newSingleThreadExecutor()

    @Volatile
    var muted: Boolean = false

    @Volatile
    private var released = false

    private val cachedSounds = mutableMapOf<String, ShortArray>()

    init {
        cachedSounds["pistol"] = synthGunshot(duration = 0.11f, baseFreq = 210f, noiseMix = 0.65f, decay = 28f)
        cachedSounds["shotgun"] = synthGunshot(duration = 0.24f, baseFreq = 110f, noiseMix = 0.85f, decay = 13f)
        cachedSounds["smg"] = synthGunshot(duration = 0.065f, baseFreq = 310f, noiseMix = 0.58f, decay = 42f)
        cachedSounds["enemy_shot"] = synthGunshot(duration = 0.09f, baseFreq = 260f, noiseMix = 0.55f, decay = 32f)
        cachedSounds["empty"] = synthToneBurst(duration = 0.045f, freq = 1180f, decay = 65f, amp = 0.35f)
        cachedSounds["reload"] = synthReloadRack()
        cachedSounds["cqc"] = synthCqcImpact()
        cachedSounds["headshot"] = synthDoubleChime(880f, 1320f, 0.09f)
        cachedSounds["coin"] = synthDoubleChime(1046f, 1568f, 0.12f)
        cachedSounds["dash"] = synthNoiseWhoosh(0.14f, 0.28f)
        cachedSounds["focus_on"] = synthPitchSweep(360f, 110f, 0.26f)
        cachedSounds["hurt"] = synthGunshot(duration = 0.12f, baseFreq = 90f, noiseMix = 0.35f, decay = 24f)
        cachedSounds["telegraph"] = synthToneBurst(duration = 0.04f, freq = 660f, decay = 40f, amp = 0.16f)
        cachedSounds["bass_pulse"] = synthBassPulse(55f, 0.18f)
        cachedSounds["alarm"] = synthDoubleChime(440f, 330f, 0.22f)
        cachedSounds["dialogue_blip"] = synthToneBurst(duration = 0.025f, freq = 520f, decay = 70f, amp = 0.10f)
        cachedSounds["cover_break"] = synthGunshot(duration = 0.18f, baseFreq = 140f, noiseMix = 0.9f, decay = 18f)
    }

    fun play(name: String, volume: Float = 0.65f) {
        if (muted || released) return
        val pcm = cachedSounds[name] ?: return
        executor.execute {
            if (released || muted) return@execute
            try {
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
                val vol = volume.coerceIn(0f, 1f)
                track.setVolume(vol)
                track.write(pcm, 0, pcm.size)
                track.play()
                val ms = ((pcm.size.toFloat() / sampleRate) * 1000f).toLong() + 30L
                Thread.sleep(ms)
                track.release()
            } catch (_: Exception) {
                // Safe fallback if audio device unavailable in container
            }
        }
    }

    fun release() {
        released = true
        executor.shutdownNow()
    }

    private fun synthGunshot(duration: Float, baseFreq: Float, noiseMix: Float, decay: Float): ShortArray {
        val count = (sampleRate * duration).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val env = exp(-decay * t)
            val body = sin(2.0 * PI * (baseFreq * exp(-10f * t)) * t).toFloat()
            val noise = Random.nextFloat() * 2f - 1f
            val s = ((1f - noiseMix) * body + noiseMix * noise) * env * 0.75f
            out[i] = (s.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthToneBurst(duration: Float, freq: Float, decay: Float, amp: Float): ShortArray {
        val count = (sampleRate * duration).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val s = sin(2.0 * PI * freq * t).toFloat() * exp(-decay * t) * amp
            out[i] = (s.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthNoiseWhoosh(duration: Float, amp: Float): ShortArray {
        val count = (sampleRate * duration).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val progress = i.toFloat() / count
            val env = sin(progress * PI).toFloat()
            val s = (Random.nextFloat() * 2f - 1f) * env * amp
            out[i] = (s.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthPitchSweep(f0: Float, f1: Float, duration: Float): ShortArray {
        val count = (sampleRate * duration).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val p = i.toFloat() / count
            val freq = f0 + (f1 - f0) * p
            phase += 2.0 * PI * freq / sampleRate
            val env = sin(p * PI).toFloat()
            val s = sin(phase).toFloat() * env * 0.35f
            out[i] = (s.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthDoubleChime(f1: Float, f2: Float, duration: Float): ShortArray {
        val count = (sampleRate * duration).toInt()
        val half = count / 2
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = (if (i < half) i else i - half).toFloat() / sampleRate
            val f = if (i < half) f1 else f2
            val s = sin(2.0 * PI * f * t).toFloat() * exp(-28f * t) * 0.45f
            out[i] = (s.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthReloadRack(): ShortArray {
        val count = (sampleRate * 0.16f).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val click1 = if (i < count / 3) exp(-65f * t) * (Random.nextFloat() * 2f - 1f) * 0.5f else 0f
            val click2 = if (i > count * 2 / 3) {
                val t2 = (i - count * 2 / 3).toFloat() / sampleRate
                exp(-55f * t2) * sin(2.0 * PI * 920.0 * t2).toFloat() * 0.45f
            } else 0f
            out[i] = ((click1 + click2).coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthCqcImpact(): ShortArray {
        val count = (sampleRate * 0.16f).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val thud = sin(2.0 * PI * (120f * exp(-18f * t)) * t).toFloat() * exp(-16f * t)
            val snap = (Random.nextFloat() * 2f - 1f) * exp(-40f * t) * 0.55f
            val s = (thud * 0.65f + snap * 0.5f) * 0.85f
            out[i] = (s.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthBassPulse(freq: Float, duration: Float): ShortArray {
        val count = (sampleRate * duration).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val env = exp(-12f * t)
            val wave = sin(2.0 * PI * freq * t).toFloat() + 0.35f * sin(4.0 * PI * freq * t).toFloat()
            val s = wave * env * 0.22f
            out[i] = (s.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }
}
