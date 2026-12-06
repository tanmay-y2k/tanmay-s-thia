package com.example.assistant

import android.os.Bundle
import android.service.voice.VoiceInteractionService
import android.service.voice.VoiceInteractionSession
import android.util.Log

/**
 * Minimal experimental [VoiceInteractionService] allowing Thia to be selected as the
 * device's Default digital assistant app.
 *
 * Intentionally does NOT implement hotword detection yet; this step is solely for testing
 * the assistant role registration, assist gesture handoff, and CAPTURE_AUDIO_HOTWORD grant status.
 */
class ThiaVoiceInteractionService : VoiceInteractionService() {

    override fun onReady() {
        try {
            super.onReady()
            Log.i(TAG, "ThiaVoiceInteractionService ready (experimental assistant role)")
        } catch (t: Throwable) {
            Log.e(TAG, "Error in onReady", t)
        }
    }

    override fun onLaunchVoiceAssistFromKeyguard() {
        try {
            val args = Bundle().apply {
                putBoolean(ThiaVoiceInteractionSession.EXTRA_FROM_KEYGUARD, true)
            }
            showSession(args, VoiceInteractionSession.SHOW_WITH_ASSIST)
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to launch voice assist session from keyguard", t)
        }
    }

    override fun onShutdown() {
        try {
            Log.i(TAG, "ThiaVoiceInteractionService shutting down")
            super.onShutdown()
        } catch (t: Throwable) {
            Log.e(TAG, "Error in onShutdown", t)
        }
    }

    companion object {
        private const val TAG = "ThiaVoiceInteractSvc"
    }
}
