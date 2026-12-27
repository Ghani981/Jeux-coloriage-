package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.model.AnimalId
import com.example.model.SoundMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/**
 * Offline acoustic animal sound synthesizer + multilingual TextToSpeech companion.
 * Generates warm, gentle, recognizable animal cries and plays the opening greeting ("سلام صوفيا")
 * with Arabic TTS (or natural French fallback if no Arabic voice pack is installed).
 */
class AnimalSoundEngine(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sampleRate = 22050
    private val isReleased = AtomicBoolean(false)

    private val arabicLocale = Locale.forLanguageTag("ar")
    private val frenchLocale = Locale.FRENCH

    @Volatile
    private var tts: TextToSpeech? = null

    @Volatile
    private var ttsReady = false

    @Volatile
    private var arabicSupported = false

    @Volatile
    private var frenchSupported = false

    @Volatile
    private var pendingWelcome = false

    @Volatile
    var isMuted: Boolean = false

    @Volatile
    var soundMode: SoundMode = SoundMode.BOTH

    companion object {
        private const val UTTERANCE_WELCOME = "welcome_greeting_sofia"
        private const val WELCOME_TEXT_AR = "سلام صوفيا"
        private const val WELCOME_TEXT_FALLBACK = "Salam Sofia !"
    }

    init {
        runCatching {
            tts = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS && !isReleased.get()) {
                    val engine = tts ?: return@TextToSpeech
                    val frResult = engine.isLanguageAvailable(frenchLocale)
                    frenchSupported = frResult >= TextToSpeech.LANG_AVAILABLE

                    val arResult = engine.isLanguageAvailable(arabicLocale)
                    arabicSupported = arResult >= TextToSpeech.LANG_AVAILABLE

                    if (frenchSupported) {
                        engine.language = frenchLocale
                    }
                    engine.setSpeechRate(0.90f)
                    engine.setPitch(1.08f)

                    engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) = Unit
                        override fun onDone(utteranceId: String?) {
                            if (utteranceId == UTTERANCE_WELCOME && frenchSupported && !isReleased.get()) {
                                runCatching { tts?.language = frenchLocale }
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            if (utteranceId == UTTERANCE_WELCOME && frenchSupported && !isReleased.get()) {
                                runCatching { tts?.language = frenchLocale }
                            }
                        }
                    })

                    ttsReady = true

                    if (pendingWelcome) {
                        pendingWelcome = false
                        if (!isMuted) {
                            speakWelcomeNow()
                        }
                    }
                }
            }
        }
    }

    fun playWelcomeGreeting(playChime: Boolean = true) {
        if (isMuted || isReleased.get()) return

        if (playChime) {
            scope.launch {
                playPcm(synthesizeWelcomeChime())
                if (ttsReady) {
                    speakWelcomeNow()
                } else {
                    pendingWelcome = true
                }
            }
        } else {
            if (ttsReady) {
                speakWelcomeNow()
            } else {
                pendingWelcome = true
            }
        }
    }

    private fun speakWelcomeNow() {
        val engine = tts ?: return
        if (isMuted || isReleased.get()) return
        runCatching {
            val text = if (arabicSupported) {
                engine.language = arabicLocale
                WELCOME_TEXT_AR
            } else {
                if (frenchSupported) engine.language = frenchLocale
                WELCOME_TEXT_FALLBACK
            }
            engine.setSpeechRate(0.86f)
            engine.setPitch(1.08f)
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, UTTERANCE_WELCOME)
        }
    }

    fun playAnimal(animalId: AnimalId, onFinished: (() -> Unit)? = null) {
        if (isMuted || isReleased.get()) {
            onFinished?.invoke()
            return
        }

        val mode = soundMode
        val shouldPlaySfx = mode == SoundMode.BOTH || mode == SoundMode.SFX_ONLY
        val shouldSpeak = mode == SoundMode.BOTH || mode == SoundMode.VOICE_ONLY

        scope.launch {
            if (shouldPlaySfx) {
                val pcm = synthesizeAnimal(animalId)
                playPcm(pcm)
            }
            if (shouldSpeak && ttsReady && frenchSupported && !isMuted && !isReleased.get()) {
                runCatching {
                    val engine = tts ?: return@runCatching
                    engine.language = frenchLocale
                    engine.setSpeechRate(0.92f)
                    engine.setPitch(1.10f)
                    engine.speak(
                        animalId.speechPhraseFr,
                        TextToSpeech.QUEUE_FLUSH,
                        null,
                        "animal_${animalId.id}"
                    )
                }
            }
            onFinished?.invoke()
        }
    }

    fun playPopChime(pitchStep: Int = 0) {
        if (isMuted || isReleased.get()) return
        scope.launch {
            val scale = floatArrayOf(523.25f, 587.33f, 659.25f, 783.99f, 880.0f, 1046.5f)
            val freq = scale[abs(pitchStep) % scale.size]
            val pcm = synthesizeChime(freq, durationSec = 0.11f, volume = 0.25f)
            playPcm(pcm)
        }
    }

    fun playCelebrationChord() {
        if (isMuted || isReleased.get()) return
        scope.launch {
            val notes = listOf(523.25f, 659.25f, 783.99f, 1046.50f)
            val totalSamples = (sampleRate * 0.95f).toInt()
            val out = ShortArray(totalSamples)
            notes.forEachIndexed { idx, freq ->
                val startSample = (idx * sampleRate * 0.10f).toInt()
                val noteLen = (sampleRate * 0.55f).toInt()
                for (i in 0 until noteLen) {
                    val pos = startSample + i
                    if (pos >= totalSamples) break
                    val t = i.toFloat() / sampleRate
                    val env = envelope(t, 0.55f, attack = 0.01f, release = 0.35f)
                    val sample = (sin(2 * PI * freq * t) + 0.25 * sin(4 * PI * freq * t)) * env * 0.19
                    val mixed = out[pos] + (sample * Short.MAX_VALUE).toInt()
                    out[pos] = mixed.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
            }
            playPcm(out)
        }
    }

    fun release() {
        if (isReleased.compareAndSet(false, true)) {
            runCatching {
                tts?.stop()
                tts?.shutdown()
            }
            tts = null
            scope.cancel()
        }
    }

    private fun synthesizeWelcomeChime(): ShortArray {
        val notes = listOf(523.25f, 659.25f, 783.99f)
        val totalSamples = (sampleRate * 0.58f).toInt()
        val out = ShortArray(totalSamples)
        notes.forEachIndexed { idx, freq ->
            val startSample = (idx * sampleRate * 0.09f).toInt()
            val noteLen = (sampleRate * 0.36f).toInt()
            for (i in 0 until noteLen) {
                val pos = startSample + i
                if (pos >= totalSamples) break
                val t = i.toFloat() / sampleRate
                val env = envelope(t, 0.36f, attack = 0.01f, release = 0.24f)
                val sample = (sin(2 * PI * freq * t) + 0.18 * sin(4 * PI * freq * t)) * env * 0.17
                val mixed = out[pos] + (sample * Short.MAX_VALUE).toInt()
                out[pos] = mixed.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
        }
        return out
    }

    private fun playPcm(pcm: ShortArray) {
        if (isReleased.get() || isMuted || pcm.isEmpty()) return
        var track: AudioTrack? = null
        try {
            val byteSize = pcm.size * 2
            val minBuffer = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(byteSize)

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
                .setBufferSizeInBytes(minBuffer)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()
            val sleepMs = ((pcm.size.toLong() * 1000L) / sampleRate) + 40L
            Thread.sleep(sleepMs)
        } catch (_: Throwable) {
            // Silently ignore audio device errors on headless/muted environments
        } finally {
            runCatching {
                track?.stop()
                track?.release()
            }
        }
    }

    private fun synthesizeAnimal(animalId: AnimalId): ShortArray = when (animalId) {
        AnimalId.CAT -> synthCatMeow()
        AnimalId.DOG -> synthDogBark()
        AnimalId.COW -> synthCowMoo()
        AnimalId.SHEEP -> synthSheepBleat()
        AnimalId.DUCK -> synthDuckQuack()
        AnimalId.FROG -> synthFrogCroak()
        AnimalId.LION -> synthLionRoar()
        AnimalId.BIRD -> synthBirdChirp()
    }

    private fun synthCatMeow(): ShortArray {
        val dur = 0.65f
        val n = (sampleRate * dur).toInt()
        val out = ShortArray(n)
        var phase = 0.0
        for (i in 0 until n) {
            val t = i.toFloat() / sampleRate
            val p = t / dur
            val freq = when {
                p < 0.25f -> 460f + (p / 0.25f) * 340f
                p < 0.60f -> 800f - ((p - 0.25f) / 0.35f) * 80f
                else -> 720f - ((p - 0.60f) / 0.40f) * 300f
            }
            phase += 2.0 * PI * freq / sampleRate
            val env = envelope(t, dur, attack = 0.06f, release = 0.18f)
            val wave = 0.55 * sin(phase) + 0.30 * sin(2 * phase) + 0.15 * sin(3 * phase)
            out[i] = (wave * env * 0.42 * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun synthDogBark(): ShortArray {
        val dur = 0.62f
        val n = (sampleRate * dur).toInt()
        val out = ShortArray(n)
        val bursts = listOf(0.0f to 0.18f, 0.28f to 0.20f)
        for ((start, len) in bursts) {
            val sIdx = (start * sampleRate).toInt()
            val bLen = (len * sampleRate).toInt()
            var phase = 0.0
            for (i in 0 until bLen) {
                val pos = sIdx + i
                if (pos >= n) break
                val t = i.toFloat() / sampleRate
                val p = t / len
                val freq = 340f - 155f * p + 40f * sin(2 * PI * 18 * t).toFloat()
                phase += 2.0 * PI * freq / sampleRate
                val env = envelope(t, len, attack = 0.015f, release = 0.08f)
                val gritty = 0.55 * sin(phase) + 0.30 * sin(2 * phase) + 0.15 * sin(3.5 * phase)
                out[pos] = (gritty * env * 0.48 * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
            }
        }
        return out
    }

    private fun synthCowMoo(): ShortArray {
        val dur = 0.92f
        val n = (sampleRate * dur).toInt()
        val out = ShortArray(n)
        var phase = 0.0
        for (i in 0 until n) {
            val t = i.toFloat() / sampleRate
            val p = t / dur
            val freq = 135f + 22f * sin(PI * p).toFloat() + 4f * sin(2 * PI * 5.2f * t).toFloat()
            phase += 2.0 * PI * freq / sampleRate
            val env = envelope(t, dur, attack = 0.12f, release = 0.25f)
            val wave = 0.50 * sin(phase) + 0.28 * sin(2 * phase) + 0.14 * sin(3 * phase) + 0.08 * sin(4 * phase)
            out[i] = (wave * env * 0.48 * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun synthSheepBleat(): ShortArray {
        val dur = 0.72f
        val n = (sampleRate * dur).toInt()
        val out = ShortArray(n)
        var phase = 0.0
        for (i in 0 until n) {
            val t = i.toFloat() / sampleRate
            val p = t / dur
            val freq = 310f - 35f * p + 18f * sin(2 * PI * 14f * t).toFloat()
            phase += 2.0 * PI * freq / sampleRate
            val tremolo = 0.65 + 0.35 * sin(2 * PI * 13f * t)
            val env = envelope(t, dur, attack = 0.04f, release = 0.18f)
            val wave = 0.48 * sin(phase) + 0.32 * sin(2 * phase) + 0.20 * sin(3 * phase)
            out[i] = (wave * tremolo * env * 0.42 * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun synthDuckQuack(): ShortArray {
        val dur = 0.60f
        val n = (sampleRate * dur).toInt()
        val out = ShortArray(n)
        val bursts = listOf(0.0f to 0.19f, 0.28f to 0.21f)
        for ((start, len) in bursts) {
            val sIdx = (start * sampleRate).toInt()
            val bLen = (len * sampleRate).toInt()
            var phase = 0.0
            for (i in 0 until bLen) {
                val pos = sIdx + i
                if (pos >= n) break
                val t = i.toFloat() / sampleRate
                val p = t / len
                val freq = 430f + 120f * sin(PI * p).toFloat() - 70f * p
                phase += 2.0 * PI * freq / sampleRate
                val env = envelope(t, len, attack = 0.01f, release = 0.07f)
                val nasal = 0.35 * sin(phase) + 0.35 * sin(2 * phase) + 0.22 * sin(3 * phase) + 0.12 * sin(4 * phase)
                out[pos] = (nasal * env * 0.44 * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
            }
        }
        return out
    }

    private fun synthFrogCroak(): ShortArray {
        val dur = 0.68f
        val n = (sampleRate * dur).toInt()
        val out = ShortArray(n)
        val bursts = listOf(0.0f to 0.24f, 0.34f to 0.26f)
        for ((start, len) in bursts) {
            val sIdx = (start * sampleRate).toInt()
            val bLen = (len * sampleRate).toInt()
            var phase = 0.0
            for (i in 0 until bLen) {
                val pos = sIdx + i
                if (pos >= n) break
                val t = i.toFloat() / sampleRate
                val p = t / len
                val freq = 145f + 75f * sin(PI * p).toFloat()
                phase += 2.0 * PI * freq / sampleRate
                val ribbitPulse = 0.55 + 0.45 * sin(2 * PI * 28f * t)
                val env = envelope(t, len, attack = 0.02f, release = 0.06f)
                val wave = 0.55 * sin(phase) + 0.30 * sin(2 * phase) + 0.15 * sin(3 * phase)
                out[pos] = (wave * ribbitPulse * env * 0.48 * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
            }
        }
        return out
    }

    private fun synthLionRoar(): ShortArray {
        val dur = 0.90f
        val n = (sampleRate * dur).toInt()
        val out = ShortArray(n)
        var phase = 0.0
        for (i in 0 until n) {
            val t = i.toFloat() / sampleRate
            val p = t / dur
            val freq = 128f + 50f * sin(PI * p).toFloat() - 35f * p
            phase += 2.0 * PI * freq / sampleRate
            val growl = 0.62 + 0.38 * sin(2 * PI * 21f * t)
            val env = envelope(t, dur, attack = 0.10f, release = 0.28f)
            val wave = 0.48 * sin(phase) + 0.28 * sin(1.98 * phase) + 0.18 * sin(3.03 * phase) + 0.10 * sin(4.1 * phase)
            out[i] = (wave * growl * env * 0.48 * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun synthBirdChirp(): ShortArray {
        val dur = 0.66f
        val n = (sampleRate * dur).toInt()
        val out = ShortArray(n)
        val chirps = listOf(0.0f to 0.13f, 0.20f to 0.13f, 0.40f to 0.18f)
        chirps.forEachIndexed { idx, (start, len) ->
            val sIdx = (start * sampleRate).toInt()
            val bLen = (len * sampleRate).toInt()
            var phase = 0.0
            for (i in 0 until bLen) {
                val pos = sIdx + i
                if (pos >= n) break
                val t = i.toFloat() / sampleRate
                val p = t / len
                val base = if (idx == 2) 1650f else 1480f
                val freq = base + 950f * sin(PI * p).toFloat() + 90f * sin(2 * PI * 32f * t).toFloat()
                phase += 2.0 * PI * freq / sampleRate
                val env = envelope(t, len, attack = 0.015f, release = 0.05f)
                val wave = 0.85 * sin(phase) + 0.15 * sin(2 * phase)
                out[pos] = (wave * env * 0.30 * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
            }
        }
        return out
    }

    private fun synthesizeChime(freq: Float, durationSec: Float, volume: Float): ShortArray {
        val n = (sampleRate * durationSec).toInt()
        val out = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toFloat() / sampleRate
            val env = envelope(t, durationSec, attack = 0.008f, release = durationSec * 0.8f)
            val wave = sin(2 * PI * freq * t) + 0.2 * sin(4 * PI * freq * t)
            out[i] = (wave * env * volume * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun envelope(t: Float, duration: Float, attack: Float, release: Float): Float {
        return when {
            t < attack -> (t / attack).coerceIn(0f, 1f)
            t > duration - release -> ((duration - t) / release).coerceIn(0f, 1f)
            else -> 1f
        }
    }
}
