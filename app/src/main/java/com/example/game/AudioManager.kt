package com.example.game

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Rich multi-voice polyphonic musical environments for all 9 game spaces:
 * Each theme mixes a warm pad chord, subtle bass pulse, lead voice, and shimmer harmonic.
 */
enum class MusicTheme(
    val melody: DoubleArray,
    val bass: DoubleArray,
    val padRatio: Double,
    val tempoMs: Long,
    val brightness: Double
) {
    // Electronic fantasy menu loop
    HOME(
        melody = doubleArrayOf(392.0, 493.88, 587.33, 783.99, 659.25, 587.33, 493.88, 440.0, 523.25, 659.25, 587.33, 493.88),
        bass = doubleArrayOf(196.0, 196.0, 146.83, 146.83, 164.81, 164.81, 130.81, 130.81),
        padRatio = 1.5,
        tempoMs = 460L,
        brightness = 0.28
    ),
    // Smart gentle melody for classic phrase guessing
    CLASSIC_GAME(
        melody = doubleArrayOf(523.25, 659.25, 783.99, 659.25, 587.33, 659.25, 523.25, 392.0, 440.0, 523.25, 659.25, 587.33),
        bass = doubleArrayOf(130.81, 130.81, 146.83, 146.83, 164.81, 164.81, 174.61, 196.0),
        padRatio = 1.25,
        tempoMs = 430L,
        brightness = 0.20
    ),
    // Calm focused chords for crossword solving
    CROSSWORD(
        melody = doubleArrayOf(329.63, 392.0, 493.88, 523.25, 493.88, 392.0, 349.23, 440.0, 523.25, 440.0),
        bass = doubleArrayOf(164.81, 164.81, 130.81, 130.81, 174.61, 174.61, 146.83, 146.83),
        padRatio = 1.5,
        tempoMs = 560L,
        brightness = 0.14
    ),
    // Serene ambient glass tones for picture puzzle
    PUZZLE(
        melody = doubleArrayOf(440.0, 523.25, 659.25, 783.99, 659.25, 523.25, 392.0, 493.88),
        bass = doubleArrayOf(110.0, 110.0, 130.81, 130.81, 98.0, 98.0, 123.47, 123.47),
        padRatio = 1.5,
        tempoMs = 520L,
        brightness = 0.24
    ),
    // Mysterious minor suspense for maze
    MAZE(
        melody = doubleArrayOf(220.0, 261.63, 329.63, 293.66, 261.63, 246.94, 196.0, 246.94),
        bass = doubleArrayOf(110.0, 110.0, 98.0, 98.0, 82.41, 82.41, 98.0, 98.0),
        padRatio = 1.189, // minor third tension
        tempoMs = 600L,
        brightness = 0.34
    ),
    // Futuristic tech synth arpeggio for decoder
    DECODER(
        melody = doubleArrayOf(349.23, 440.0, 523.25, 698.46, 659.25, 523.25, 440.0, 392.0),
        bass = doubleArrayOf(174.61, 174.61, 130.81, 130.81, 146.83, 146.83, 164.81, 196.0),
        padRatio = 2.0,
        tempoMs = 360L,
        brightness = 0.38
    ),
    // Energetic quiz-show rhythm for trivia
    TRIVIA(
        melody = doubleArrayOf(587.33, 659.25, 739.99, 880.0, 739.99, 659.25, 587.33, 493.88),
        bass = doubleArrayOf(146.83, 146.83, 185.0, 185.0, 220.0, 196.0, 146.83, 146.83),
        padRatio = 1.5,
        tempoMs = 390L,
        brightness = 0.30
    ),
    // Short inviting luxury boutique groove for shop
    SHOP(
        melody = doubleArrayOf(523.25, 587.33, 659.25, 783.99, 880.0, 783.99, 659.25, 587.33),
        bass = doubleArrayOf(130.81, 164.81, 196.0, 164.81, 174.61, 196.0, 146.83, 196.0),
        padRatio = 1.25,
        tempoMs = 410L,
        brightness = 0.26
    ),
    // Joyful celebratory fanfare for victory
    VICTORY(
        melody = doubleArrayOf(523.25, 659.25, 783.99, 1046.50, 783.99, 1046.50),
        bass = doubleArrayOf(130.81, 164.81, 196.0, 261.63),
        padRatio = 1.5,
        tempoMs = 320L,
        brightness = 0.36
    )
}

/**
 * Fully offline polyphonic procedural AudioManager with layered chord pads,
 * bass pulses, crystalline lead synthesis, independent music/SFX volumes,
 * full mute controls, and tactile haptics.
 */
class AudioManager(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sampleRate = 22050

    private var sfxEnabled: Boolean = true
    private var musicEnabled: Boolean = true
    private var vibrationEnabled: Boolean = true
    private var musicVolume: Float = 0.55f
    private var sfxVolume: Float = 0.85f
    private var currentTheme: MusicTheme = MusicTheme.HOME
    private var musicJob: Job? = null

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            appContext.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    fun applySettings(settings: GameSettings) {
        val masterOff = settings.masterMuted
        sfxEnabled = settings.sfxEnabled && !masterOff
        vibrationEnabled = settings.vibrationEnabled
        musicVolume = if (masterOff) 0f else settings.musicVolume.coerceIn(0f, 1f)
        sfxVolume = if (masterOff) 0f else settings.sfxVolume.coerceIn(0f, 1f)
        val wasMusicOn = musicEnabled
        musicEnabled = settings.musicEnabled && !masterOff
        if (musicEnabled && musicVolume > 0.01f && !wasMusicOn) {
            startBackgroundMusic()
        } else if (!musicEnabled || musicVolume <= 0.01f) {
            stopBackgroundMusic()
        }
    }

    fun setTheme(theme: MusicTheme) {
        if (currentTheme == theme && musicJob?.isActive == true) return
        currentTheme = theme
        if (musicEnabled && musicVolume > 0.01f) {
            stopBackgroundMusic()
            startBackgroundMusic()
        }
    }

    fun startBackgroundMusic() {
        if (!musicEnabled || musicVolume <= 0.01f || musicJob?.isActive == true) return
        val themeSnapshot = currentTheme
        musicJob = scope.launch {
            var idx = 0
            while (isActive && musicEnabled && musicVolume > 0.01f) {
                val vol = (0.095f * musicVolume).coerceIn(0.005f, 0.16f)
                val leadFreq = themeSnapshot.melody[idx % themeSnapshot.melody.size]
                val bassFreq = themeSnapshot.bass[idx % themeSnapshot.bass.size]
                val includePad = (idx % 2 == 0)
                val stepMs = (themeSnapshot.tempoMs - 20L).coerceAtLeast(220L).toInt()
                playPcm(
                    synthesizeLayeredStep(
                        leadFreq = leadFreq,
                        bassFreq = bassFreq,
                        padFreq = if (includePad) bassFreq * themeSnapshot.padRatio else 0.0,
                        durationMs = stepMs,
                        volume = vol,
                        brightness = themeSnapshot.brightness
                    )
                )
                idx++
                delay(20L)
            }
        }
    }

    fun stopBackgroundMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    private fun sfxAmp(base: Float): Float = (base * sfxVolume).coerceIn(0f, 0.45f)

    fun playButtonClick() {
        vibrate(14L)
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        scope.launch { playPcm(synthesizeChime(660.0, 56, sfxAmp(0.18f), 0.28)) }
    }

    fun playLetterTap() {
        vibrate(10L)
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        scope.launch { playPcm(synthesizeChime(820.0, 65, sfxAmp(0.20f), 0.34)) }
    }

    fun playLetterErase() {
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        scope.launch { playPcm(synthesizeChime(410.0, 60, sfxAmp(0.16f), 0.18)) }
    }

    fun playHintUsed() {
        vibrate(24L)
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        scope.launch {
            playPcm(
                concat(
                    synthesizeChime(659.25, 85, sfxAmp(0.18f), 0.35),
                    synthesizeChime(880.0, 100, sfxAmp(0.21f), 0.38),
                    synthesizeChord(doubleArrayOf(1174.66, 1479.98), 180, sfxAmp(0.20f))
                )
            )
        }
    }

    fun playCoin() {
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        scope.launch {
            playPcm(
                concat(
                    synthesizeChime(987.77, 72, sfxAmp(0.22f), 0.42),
                    synthesizeChord(doubleArrayOf(1318.51, 1975.53), 170, sfxAmp(0.22f))
                )
            )
        }
    }

    fun playChestOpen() {
        vibrate(40L)
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        scope.launch {
            playPcm(
                concat(
                    synthesizeChime(392.0, 85, sfxAmp(0.20f), 0.30),
                    synthesizeChime(523.25, 85, sfxAmp(0.22f), 0.34),
                    synthesizeChime(659.25, 95, sfxAmp(0.24f), 0.38),
                    synthesizeChord(doubleArrayOf(783.99, 1046.50, 1567.98), 320, sfxAmp(0.26f))
                )
            )
        }
    }

    fun playLevelUnlock() {
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        scope.launch {
            playPcm(
                concat(
                    synthesizeChime(523.25, 80, sfxAmp(0.18f), 0.32),
                    synthesizeChime(659.25, 80, sfxAmp(0.19f), 0.32),
                    synthesizeChord(doubleArrayOf(783.99, 1174.66), 160, sfxAmp(0.21f))
                )
            )
        }
    }

    fun playLevelUp() {
        vibratePattern(longArrayOf(0L, 45L, 45L, 75L))
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        scope.launch {
            playPcm(
                concat(
                    synthesizeChime(523.25, 80, sfxAmp(0.22f), 0.35),
                    synthesizeChime(659.25, 80, sfxAmp(0.23f), 0.38),
                    synthesizeChime(783.99, 85, sfxAmp(0.24f), 0.40),
                    synthesizeChord(doubleArrayOf(1046.50, 1318.51, 1567.98), 360, sfxAmp(0.26f))
                )
            )
        }
    }

    fun playCorrect() {
        vibrate(50L)
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        scope.launch {
            playPcm(
                concat(
                    synthesizeChime(523.25, 85, sfxAmp(0.22f), 0.34),
                    synthesizeChime(659.25, 85, sfxAmp(0.23f), 0.36),
                    synthesizeChime(783.99, 90, sfxAmp(0.24f), 0.38),
                    synthesizeChord(doubleArrayOf(1046.50, 1318.51, 1567.98), 290, sfxAmp(0.25f))
                )
            )
        }
    }

    fun playStarEarned(starIndex: Int) {
        vibrate(18L)
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        val freq = when (starIndex.coerceIn(1, 3)) {
            1 -> 659.25
            2 -> 880.0
            else -> 1174.66
        }
        scope.launch {
            playPcm(
                concat(
                    synthesizeChime(freq, 95, sfxAmp(0.22f), 0.42),
                    synthesizeChime(freq * 1.25, 135, sfxAmp(0.18f), 0.38)
                )
            )
        }
    }

    fun playPurchaseSuccess() {
        vibratePattern(longArrayOf(0L, 28L, 35L, 48L))
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        scope.launch {
            playPcm(
                concat(
                    synthesizeChime(587.33, 75, sfxAmp(0.20f), 0.36),
                    synthesizeChime(880.0, 80, sfxAmp(0.22f), 0.40),
                    synthesizeChord(doubleArrayOf(1174.66, 1479.98, 1760.0), 280, sfxAmp(0.24f))
                )
            )
        }
    }

    fun playPuzzleComplete() {
        vibratePattern(longArrayOf(0L, 35L, 40L, 65L))
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        scope.launch {
            playPcm(
                concat(
                    synthesizeChime(440.0, 80, sfxAmp(0.20f), 0.30),
                    synthesizeChime(554.37, 80, sfxAmp(0.21f), 0.34),
                    synthesizeChime(659.25, 85, sfxAmp(0.22f), 0.36),
                    synthesizeChord(doubleArrayOf(880.0, 1108.73, 1318.51), 340, sfxAmp(0.25f))
                )
            )
        }
    }

    fun playWrong() {
        vibratePattern(longArrayOf(0L, 45L, 40L, 55L))
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        scope.launch {
            playPcm(
                concat(
                    synthesizeBuzz(215.0, 110, sfxAmp(0.18f)),
                    synthesizeBuzz(170.0, 155, sfxAmp(0.18f))
                )
            )
        }
    }

    fun playWheelTick() {
        vibrate(8L)
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        scope.launch { playPcm(synthesizeChime(1080.0, 28, sfxAmp(0.16f), 0.22)) }
    }

    fun playWheelWin() {
        vibratePattern(longArrayOf(0L, 35L, 35L, 55L, 35L, 80L))
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        scope.launch {
            playPcm(
                concat(
                    synthesizeChime(523.25, 75, sfxAmp(0.22f), 0.36),
                    synthesizeChime(659.25, 75, sfxAmp(0.23f), 0.38),
                    synthesizeChime(783.99, 80, sfxAmp(0.24f), 0.40),
                    synthesizeChime(1046.50, 95, sfxAmp(0.25f), 0.42),
                    synthesizeChord(doubleArrayOf(1046.50, 1318.51, 1567.98, 2093.0), 340, sfxAmp(0.25f))
                )
            )
        }
    }

    fun playClueDiscovered() {
        vibrate(20L)
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        scope.launch {
            playPcm(
                concat(
                    synthesizeChime(587.33, 65, sfxAmp(0.18f), 0.40),
                    synthesizeChime(880.0, 90, sfxAmp(0.20f), 0.44),
                    synthesizeChord(doubleArrayOf(1174.66, 1760.0), 170, sfxAmp(0.18f))
                )
            )
        }
    }

    fun playDoorUnlock() {
        vibratePattern(longArrayOf(0L, 28L, 30L, 55L))
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        scope.launch {
            playPcm(
                concat(
                    synthesizeBuzz(190.0, 65, sfxAmp(0.15f)),
                    synthesizeChime(523.25, 75, sfxAmp(0.20f), 0.34),
                    synthesizeChord(doubleArrayOf(783.99, 1046.50, 1318.51), 240, sfxAmp(0.22f))
                )
            )
        }
    }

    fun playAchievementUnlocked() {
        vibratePattern(longArrayOf(0L, 40L, 45L, 70L))
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        scope.launch {
            playPcm(
                concat(
                    synthesizeChime(659.25, 75, sfxAmp(0.22f), 0.36),
                    synthesizeChime(783.99, 75, sfxAmp(0.23f), 0.38),
                    synthesizeChime(1046.50, 90, sfxAmp(0.24f), 0.42),
                    synthesizeChord(doubleArrayOf(1318.51, 1567.98, 2093.0), 310, sfxAmp(0.24f))
                )
            )
        }
    }

    fun release() {
        stopBackgroundMusic()
        scope.cancel()
    }

    private fun vibrate(durationMs: Long) {
        if (!vibrationEnabled) return
        try {
            val vib = vibrator ?: return
            if (!vib.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(durationMs)
            }
        } catch (_: Exception) {
        }
    }

    private fun vibratePattern(pattern: LongArray) {
        if (!vibrationEnabled) return
        try {
            val vib = vibrator ?: return
            if (!vib.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createWaveform(pattern, -1))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(pattern, -1)
            }
        } catch (_: Exception) {
        }
    }

    /**
     * Synthesizes one polyphonic music step mixing lead chime, warm bass pulse,
     * and lush harmonic pad chord for authentic atmosphere without bundled MP3 bloat.
     */
    private fun synthesizeLayeredStep(
        leadFreq: Double,
        bassFreq: Double,
        padFreq: Double,
        durationMs: Int,
        volume: Float,
        brightness: Double
    ): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val progress = i.toDouble() / count
            val attack = (i / (sampleRate * 0.012)).coerceAtMost(1.0)
            val release = ((1.0 - progress) * 5.0).coerceAtMost(1.0)
            val leadEnv = exp(-t * (1000.0 / durationMs) * 2.8) * attack
            val bassEnv = exp(-t * (1000.0 / durationMs) * 1.9) * attack
            val padEnv = attack * release

            val lead = (sin(2.0 * PI * leadFreq * t) + brightness * sin(4.0 * PI * leadFreq * t)) * 0.56 * leadEnv
            val bass = (sin(2.0 * PI * bassFreq * t) + 0.16 * sin(4.0 * PI * bassFreq * t)) * 0.34 * bassEnv
            val pad = if (padFreq > 0.0) {
                (sin(2.0 * PI * padFreq * t) + 0.35 * sin(2.0 * PI * padFreq * 1.5 * t)) * 0.20 * padEnv
            } else 0.0

            val sample = (lead + bass + pad) * volume
            out[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun synthesizeChime(freq: Double, durationMs: Int, volume: Float, overtone: Double = 0.28): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = exp(-t * (1000.0 / durationMs) * 3.8)
            val attack = (i / (sampleRate * 0.004)).coerceAtMost(1.0)
            val sample = (
                sin(2.0 * PI * freq * t) +
                    overtone * sin(4.0 * PI * freq * t) +
                    (overtone * 0.32) * sin(6.0 * PI * freq * t)
                ) * env * attack * volume
            out[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun synthesizeChord(freqs: DoubleArray, durationMs: Int, volume: Float): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        val norm = 1.0 / freqs.size.coerceAtLeast(1)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = exp(-t * (1000.0 / durationMs) * 3.0)
            val attack = (i / (sampleRate * 0.008)).coerceAtMost(1.0)
            var sum = 0.0
            for (f in freqs) {
                sum += sin(2.0 * PI * f * t) + 0.18 * sin(4.0 * PI * f * t)
            }
            val sample = sum * norm * env * attack * volume
            out[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun synthesizeBuzz(freq: Double, durationMs: Int, volume: Float): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = (1.0 - i.toDouble() / count)
            val wave = sin(2.0 * PI * freq * t) + 0.38 * sin(6.0 * PI * freq * t)
            out[i] = (wave * env * volume * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun concat(vararg arrays: ShortArray): ShortArray {
        val total = arrays.sumOf { it.size }
        val result = ShortArray(total)
        var offset = 0
        for (arr in arrays) {
            arr.copyInto(result, offset)
            offset += arr.size
        }
        return result
    }

    private fun playPcm(samples: ShortArray) {
        try {
            val bufferSize = samples.size * 2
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
                .setBufferSizeInBytes(bufferSize.coerceAtLeast(AudioTrack.getMinBufferSize(sampleRate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            val sleepMs = (samples.size * 1000L / sampleRate) + 40L
            Thread.sleep(sleepMs)
            track.release()
        } catch (_: Exception) {
        }
    }
}
