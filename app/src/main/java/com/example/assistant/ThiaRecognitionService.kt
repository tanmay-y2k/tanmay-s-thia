package com.example.assistant

import android.content.Intent
import android.speech.RecognitionService
import android.speech.SpeechRecognizer
import android.util.Log

/**
 * Minimal [RecognitionService] stub required by Android's [android.service.voice.VoiceInteractionService]
 * metadata so Thia is listed under "Default digital assistant app".
 *
 * Thia continues to use its own existing offline Vosk + Android SpeechRecognizer pipeline.
 */
class ThiaRecognitionService : RecognitionService() {

    override fun onStartListening(recognizerIntent: Intent?, listener: Callback?) {
        try {
            Log.d(TAG, "Stub onStartListening called; reporting ERROR_CLIENT without altering Thia pipeline")
            listener?.error(SpeechRecognizer.ERROR_CLIENT)
        } catch (t: Throwable) {
            Log.w(TAG, "Error in stub onStartListening", t)
        }
    }

    override fun onCancel(listener: Callback?) {
        try {
            Log.d(TAG, "Stub onCancel called")
        } catch (t: Throwable) {
            Log.w(TAG, "Error in stub onCancel", t)
        }
    }

    override fun onStopListening(listener: Callback?) {
        try {
            Log.d(TAG, "Stub onStopListening called")
        } catch (t: Throwable) {
            Log.w(TAG, "Error in stub onStopListening", t)
        }
    }

    companion object {
        private const val TAG = "ThiaRecognitionStub"
    }
}
