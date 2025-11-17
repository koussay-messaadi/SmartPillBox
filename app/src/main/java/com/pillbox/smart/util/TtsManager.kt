package com.pillbox.smart.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

class TtsManager(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech = TextToSpeech(context, this)
    private var isReady = false
    private val pendingQueue = mutableListOf<String>()

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts.setLanguage(Locale.ENGLISH)
            isReady = result != TextToSpeech.LANG_MISSING_DATA &&
                    result != TextToSpeech.LANG_NOT_SUPPORTED
            if (isReady && pendingQueue.isNotEmpty()) {
                pendingQueue.forEach { speak(it) }
                pendingQueue.clear()
            }
        } else {
            Log.e("TtsManager", "TTS initialization failed")
        }
    }

    fun speak(text: String) {
        if (isReady) {
            tts.speak(text, TextToSpeech.QUEUE_ADD, null, "pillbox_${System.currentTimeMillis()}")
        } else {
            pendingQueue.add(text)
        }
    }

    fun speakMedicationReminder(medicationName: String, dosageCount: Int, dayLabel: String) {
        val message = "Time to take your medication. Please take $dosageCount " +
                "${if (dosageCount == 1) "tablet" else "tablets"} of $medicationName " +
                "from your $dayLabel compartment."
        speak(message)
    }

    fun stop() {
        if (isReady) tts.stop()
    }

    fun shutdown() {
        tts.shutdown()
    }
}
