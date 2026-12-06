package com.example.assistant

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.service.voice.VoiceInteractionSession
import android.util.Log
import com.example.MainActivity

/**
 * Minimal [VoiceInteractionSession] triggered by the system assist gesture
 * (power button or home long-press / corner swipe).
 *
 * Immediately opens [MainActivity] directly into command listening mode, reusing Thia's
 * existing offline-first voice pipeline, and hides the empty session overlay.
 */
class ThiaVoiceInteractionSession(context: Context) : VoiceInteractionSession(context) {

    override fun onShow(args: Bundle?, showFlags: Int) {
        try {
            super.onShow(args, showFlags)
            Log.i(TAG, "Assist gesture received (showFlags=$showFlags) -> launching Thia command listening")
            launchThiaIntoCommandListening()
        } catch (t: Throwable) {
            Log.e(TAG, "Error handling VoiceInteractionSession.onShow", t)
        } finally {
            try {
                hide()
            } catch (t: Throwable) {
                Log.w(TAG, "Unable to hide session cleanly", t)
            }
        }
    }

    private fun launchThiaIntoCommandListening() {
        val assistIntent = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_ASSIST
            putExtra(MainActivity.EXTRA_START_COMMAND_LISTEN, true)
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
            )
        }

        val launchedDirectly = try {
            context.startActivity(assistIntent)
            true
        } catch (t: Throwable) {
            Log.w(TAG, "Direct context.startActivity failed from assist session, trying startAssistantActivity", t)
            false
        }

        if (!launchedDirectly) {
            try {
                startAssistantActivity(assistIntent)
            } catch (t: Throwable) {
                Log.e(TAG, "startAssistantActivity fallback also failed", t)
            }
        }
    }

    companion object {
        private const val TAG = "ThiaVoiceSession"
        const val EXTRA_FROM_KEYGUARD = "extra_from_keyguard"
    }
}
