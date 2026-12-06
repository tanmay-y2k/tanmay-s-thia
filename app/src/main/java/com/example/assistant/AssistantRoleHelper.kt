package com.example.assistant

import android.Manifest
import android.app.role.RoleManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.service.voice.VoiceInteractionService
import android.util.Log
import androidx.core.content.ContextCompat

/**
 * Snapshot of Thia's experimental Digital Assistant role and audio permission states.
 */
data class AssistantRoleStatus(
    val isDefaultAssistant: Boolean,
    val defaultAssistantDetail: String,
    val hasCaptureAudioHotword: Boolean,
    val hasRecordAudio: Boolean,
    val isRoleManagerHeld: Boolean,
    val isVoiceInteractionServiceActive: Boolean,
    val androidVersionLabel: String
)

/**
 * Outcome of opening the system Default Digital Assistant picker.
 */
data class AssistantSettingsOpenResult(
    val opened: Boolean,
    val message: String
)

/**
 * Safe diagnostic and navigation helper for Thia's experimental Assistant Role mode.
 * All platform calls are wrapped in try/catch so OEM/ROM quirks never crash the app.
 */
object AssistantRoleHelper {

    private const val TAG = "AssistantRoleHelper"
    const val PERMISSION_CAPTURE_AUDIO_HOTWORD = "android.permission.CAPTURE_AUDIO_HOTWORD"

    fun queryStatus(context: Context): AssistantRoleStatus {
        val roleHeld = isAssistantRoleHeld(context)
        val activeVoiceService = isThiaVoiceInteractionActive(context)
        val matchesSecure = matchesSecureAssistantSetting(context)
        val isDefault = roleHeld || activeVoiceService || matchesSecure

        val detail = when {
            roleHeld && activeVoiceService -> "Held via RoleManager & active VoiceInteractionService"
            roleHeld -> "Held via Android RoleManager (ROLE_ASSISTANT)"
            activeVoiceService -> "Active via VoiceInteractionService"
            matchesSecure -> "Matched in system default assistant setting"
            else -> "Not currently selected as the default digital assistant"
        }

        val hasHotwordPerm = try {
            ContextCompat.checkSelfPermission(
                context,
                PERMISSION_CAPTURE_AUDIO_HOTWORD
            ) == PackageManager.PERMISSION_GRANTED
        } catch (t: Throwable) {
            Log.w(TAG, "checkSelfPermission failed for CAPTURE_AUDIO_HOTWORD", t)
            false
        }

        val hasRecordPerm = try {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        } catch (t: Throwable) {
            Log.w(TAG, "checkSelfPermission failed for RECORD_AUDIO", t)
            false
        }

        return AssistantRoleStatus(
            isDefaultAssistant = isDefault,
            defaultAssistantDetail = detail,
            hasCaptureAudioHotword = hasHotwordPerm,
            hasRecordAudio = hasRecordPerm,
            isRoleManagerHeld = roleHeld,
            isVoiceInteractionServiceActive = activeVoiceService,
            androidVersionLabel = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
        )
    }

    /**
     * Opens Android's system screen to choose the Default digital assistant app.
     * Primary: [Settings.ACTION_VOICE_INPUT_SETTINGS]
     * Fallback 1: [Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS]
     * Fallback 2: [Settings.ACTION_SETTINGS]
     */
    fun openDefaultAssistantSettings(context: Context): AssistantSettingsOpenResult {
        val attempts = listOf(
            Settings.ACTION_VOICE_INPUT_SETTINGS to "Opened Digital Assistant / Voice Input settings.",
            Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS to "Opened Default Apps settings (select Digital assistant app).",
            Settings.ACTION_SETTINGS to "Opened System Settings (go to Apps > Default apps > Digital assistant app)."
        )

        for ((action, successMessage) in attempts) {
            try {
                val intent = Intent(action).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                return AssistantSettingsOpenResult(opened = true, message = successMessage)
            } catch (t: Throwable) {
                Log.w(TAG, "Unable to launch $action, trying next fallback", t)
            }
        }

        return AssistantSettingsOpenResult(
            opened = false,
            message = "Could not open system assistant settings automatically. Open Settings > Apps > Default apps > Digital assistant app."
        )
    }

    private fun isAssistantRoleHeld(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false
        return try {
            val roleManager = context.getSystemService(RoleManager::class.java)
            roleManager != null &&
                roleManager.isRoleAvailable(RoleManager.ROLE_ASSISTANT) &&
                roleManager.isRoleHeld(RoleManager.ROLE_ASSISTANT)
        } catch (t: Throwable) {
            Log.w(TAG, "RoleManager check failed safely", t)
            false
        }
    }

    private fun isThiaVoiceInteractionActive(context: Context): Boolean {
        return try {
            val component = ComponentName(context, ThiaVoiceInteractionService::class.java)
            VoiceInteractionService.isActiveService(context, component)
        } catch (t: Throwable) {
            Log.w(TAG, "VoiceInteractionService.isActiveService check failed safely", t)
            false
        }
    }

    private fun matchesSecureAssistantSetting(context: Context): Boolean {
        return try {
            val pkgPrefix = "${context.packageName}/"
            val assistant = Settings.Secure.getString(context.contentResolver, "assistant").orEmpty()
            val voiceSvc = Settings.Secure.getString(context.contentResolver, "voice_interaction_service").orEmpty()
            assistant.startsWith(pkgPrefix) || voiceSvc.startsWith(pkgPrefix)
        } catch (t: Throwable) {
            Log.w(TAG, "Secure assistant setting check failed safely", t)
            false
        }
    }
}
