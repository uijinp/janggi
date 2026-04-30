package com.janggi.game.sound

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

/**
 * 장기 음성 안내 매니저.
 * "장군", "외통수" 등을 한국어 TTS로 발음.
 */
class TtsManager(context: Context) {

    private var tts: TextToSpeech? = null
    private var ready = false

    var enabled = true

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val locale = Locale.KOREAN
                val result = tts?.setLanguage(locale)
                ready = result != TextToSpeech.LANG_MISSING_DATA &&
                        result != TextToSpeech.LANG_NOT_SUPPORTED
                tts?.setSpeechRate(0.95f)
                tts?.setPitch(0.95f)
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}
                    override fun onDone(utteranceId: String?) {}
                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {}
                })
            }
        }
    }

    /** "장군!" 발음 */
    fun speakCheck() {
        if (!enabled) return
        speak("장군!", "check")
    }

    /** "외통수!" 발음 */
    fun speakCheckmate() {
        if (!enabled) return
        speak("외통수!", "checkmate")
    }

    /** "한 승리!" 또는 "초 승리!" */
    fun speakWin(isHan: Boolean) {
        if (!enabled) return
        val text = if (isHan) "한 승리" else "초 승리"
        speak(text, "win")
    }

    /** 일반 음성 발음 */
    fun speak(text: String, utteranceId: String = "janggi") {
        if (!enabled || !ready) return
        try {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        } catch (_: Exception) {
        }
    }

    fun stop() {
        try { tts?.stop() } catch (_: Exception) {}
    }

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
        ready = false
    }
}
