package com.example.audio

import android.content.Context
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

enum class ArabicVoiceStatus(val titleAr: String, val detailAr: String) {
    CHECKING("جارٍ فحص الصوت العربي...", "يتم التحقق من حزمة النطق على الجهاز"),
    READY_OFFLINE("حزمة النطق العربي جاهزة دون إنترنت", "المحتوى الأساسي والمؤثرات ومحرك النطق العربي متاحة محلياً"),
    BUNDLED_ONLY_TTS_MISSING("الصوت الأساسي مدمج (حزمة TTS العربية غير مثبّتة)", "المؤثرات والتسجيلات المدمجة تعمل بدون إنترنت؛ لتفعيل نطق الجمل الإضافية يُنصح بتثبيت صوت العربية من إعدادات الجهاز"),
    UNAVAILABLE("محرك النطق غير متاح في هذه البيئة", "التسجيلات والمؤثرات المدمجة تظل فعالة")
}

/**
 * Hybrid offline audio coordinator:
 * 1) Plays bundled human voice recordings in res/raw (<audioKey>_normal / <audioKey>_slow) when present.
 * 2) Plays distinct offline PCM chimes/celebration cues via SoundEffectEngine.
 * 3) Falls back cleanly to Android TextToSpeech (Arabic) for supplementary/dynamic utterances or unrecorded keys.
 */
class OfflineAudioCoordinator(
    private val context: Context,
    val soundEffects: SoundEffectEngine = SoundEffectEngine()
) {
    private val _ttsStatus = MutableStateFlow(ArabicVoiceStatus.CHECKING)
    val ttsStatus: StateFlow<ArabicVoiceStatus> = _ttsStatus.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    @Volatile
    var speechEnabled: Boolean = true

    @Volatile
    var userSpeechSpeed: Float = 0.95f

    private var tts: TextToSpeech? = null
    private var ttsReady: Boolean = false
    private var mediaPlayer: MediaPlayer? = null
    private val arabicLocale = Locale("ar")

    init {
        initTts()
    }

    private fun initTts() {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val engine = tts ?: return@TextToSpeech
                    val result = engine.setLanguage(arabicLocale)
                    val available = result != TextToSpeech.LANG_MISSING_DATA &&
                        result != TextToSpeech.LANG_NOT_SUPPORTED
                    ttsReady = available
                    _ttsStatus.value = if (available) {
                        ArabicVoiceStatus.READY_OFFLINE
                    } else {
                        ArabicVoiceStatus.BUNDLED_ONLY_TTS_MISSING
                    }
                    engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            _isSpeaking.value = true
                        }

                        override fun onDone(utteranceId: String?) {
                            _isSpeaking.value = false
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            _isSpeaking.value = false
                        }
                    })
                } else {
                    ttsReady = false
                    _ttsStatus.value = ArabicVoiceStatus.UNAVAILABLE
                }
            }
        } catch (_: Throwable) {
            ttsReady = false
            _ttsStatus.value = ArabicVoiceStatus.UNAVAILABLE
        }
    }

    fun hasBundledAudio(audioKey: String, slow: Boolean): Boolean {
        val suffix = if (slow) "_slow" else "_normal"
        val exactId = context.resources.getIdentifier("${audioKey}${suffix}", "raw", context.packageName)
        if (exactId != 0) return true
        val baseId = context.resources.getIdentifier(audioKey, "raw", context.packageName)
        return baseId != 0
    }

    fun speak(
        textAr: String,
        audioKey: String? = null,
        slow: Boolean = false,
        onComplete: (() -> Unit)? = null
    ) {
        if (!speechEnabled) {
            onComplete?.invoke()
            return
        }
        stopSpeech()

        // Priority 1: Bundled human recording in res/raw
        if (!audioKey.isNullOrBlank()) {
            val preferredName = "${audioKey}_${if (slow) "slow" else "normal"}"
            val exactResId = context.resources.getIdentifier(preferredName, "raw", context.packageName)
            val fallbackResId = if (exactResId != 0) exactResId else {
                if (!slow) context.resources.getIdentifier(audioKey, "raw", context.packageName) else 0
            }
            if (fallbackResId != 0 && playBundledRaw(fallbackResId, onComplete)) {
                return
            }
        }

        // Priority 2: Android TextToSpeech Arabic fallback
        val engine = tts
        if (ttsReady && engine != null) {
            val rate = if (slow) (userSpeechSpeed * 0.65f).coerceIn(0.48f, 0.72f) else userSpeechSpeed.coerceIn(0.7f, 1.25f)
            engine.setSpeechRate(rate)
            engine.setPitch(1.05f)
            val utteranceId = "bustan_${System.currentTimeMillis()}"
            if (onComplete != null) {
                engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(id: String?) {
                        _isSpeaking.value = true
                    }

                    override fun onDone(id: String?) {
                        _isSpeaking.value = false
                        if (id == utteranceId) onComplete()
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(id: String?) {
                        _isSpeaking.value = false
                        if (id == utteranceId) onComplete()
                    }
                })
            }
            engine.speak(textAr, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        } else {
            // Even if TTS isn't installed, keep interactive flow responsive with gentle tap chime
            soundEffects.play(SoundCue.TAP)
            onComplete?.invoke()
        }
    }

    private fun playBundledRaw(resId: Int, onComplete: (() -> Unit)?): Boolean {
        return try {
            val player = MediaPlayer.create(context, resId) ?: return false
            mediaPlayer = player
            _isSpeaking.value = true
            player.setOnCompletionListener {
                _isSpeaking.value = false
                it.release()
                if (mediaPlayer === it) mediaPlayer = null
                onComplete?.invoke()
            }
            player.setOnErrorListener { mp, _, _ ->
                _isSpeaking.value = false
                mp.release()
                if (mediaPlayer === mp) mediaPlayer = null
                false
            }
            player.start()
            true
        } catch (_: Throwable) {
            false
        }
    }

    fun playCue(cue: SoundCue) {
        soundEffects.play(cue)
    }

    fun stopSpeech() {
        _isSpeaking.value = false
        try {
            mediaPlayer?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
            mediaPlayer = null
        } catch (_: Throwable) {
        }
        try {
            tts?.stop()
        } catch (_: Throwable) {
        }
    }

    fun recheckArabicVoice() {
        tts?.shutdown()
        tts = null
        ttsReady = false
        _ttsStatus.value = ArabicVoiceStatus.CHECKING
        initTts()
    }

    fun release() {
        stopSpeech()
        try {
            tts?.shutdown()
        } catch (_: Throwable) {
        }
        tts = null
    }
}
