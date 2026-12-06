package com.example.assistant

import android.os.Bundle
import android.service.voice.VoiceInteractionSession
import android.service.voice.VoiceInteractionSessionService
import android.util.Log

/**
 * Minimal [VoiceInteractionSessionService] that creates [ThiaVoiceInteractionSession]
 * when the system invokes the digital assistant gesture.
 */
class ThiaVoiceInteractionSessionService : VoiceInteractionSessionService() {

    override fun onNewSession(args: Bundle?): VoiceInteractionSession {
        return try {
            Log.d(TAG, "Creating new ThiaVoiceInteractionSession")
            ThiaVoiceInteractionSession(this)
        } catch (t: Throwable) {
            Log.e(TAG, "Fallback creating ThiaVoiceInteractionSession", t)
            ThiaVoiceInteractionSession(applicationContext ?: this)
        }
    }

    companion object {
        private const val TAG = "ThiaSessionService"
    }
}
