package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assistant
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.assistant.AssistantRoleHelper
import com.example.assistant.AssistantRoleStatus
import com.example.ui.theme.AlertAmber
import com.example.ui.theme.ArcCyan
import com.example.ui.theme.DeepSpace
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.PanelElevated
import com.example.ui.theme.PanelSurface
import com.example.ui.theme.PulseEmerald
import com.example.ui.theme.SignalCoral
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidObsidian

/**
 * Experimental Settings screen for testing Android's Default Digital Assistant role with Thia.
 *
 * Displays:
 * - Whether Thia is currently the device's default digital assistant.
 * - Whether the app currently holds `android.permission.CAPTURE_AUDIO_HOTWORD` (`checkSelfPermission`).
 * - A button opening Android's Default Digital Assistant selector (`ACTION_VOICE_INPUT_SETTINGS`
 *   with fallback to `ACTION_MANAGE_DEFAULT_APPS_SETTINGS`).
 *
 * Hotword detection is intentionally NOT implemented yet; this screen tests role & permission state.
 */
@Composable
fun AssistantRoleScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var status by remember {
        mutableStateOf(
            try {
                AssistantRoleHelper.queryStatus(context)
            } catch (_: Throwable) {
                AssistantRoleStatus(
                    isDefaultAssistant = false,
                    defaultAssistantDetail = "Unable to read assistant role state.",
                    hasCaptureAudioHotword = false,
                    hasRecordAudio = false,
                    isRoleManagerHeld = false,
                    isVoiceInteractionServiceActive = false,
                    androidVersionLabel = ""
                )
            }
        )
    }
    var actionFeedback by remember { mutableStateOf<String?>(null) }

    val refreshStatus: () -> Unit = remember(context) {
        {
            try {
                status = AssistantRoleHelper.queryStatus(context)
            } catch (_: Throwable) {
                actionFeedback = "Could not refresh assistant role status."
            }
        }
    }

    // Auto-refresh whenever returning from Android's Default Digital Assistant settings screen
    DisposableEffect(lifecycleOwner, refreshStatus) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val backgroundBrush = remember {
        Brush.verticalGradient(listOf(VoidObsidian, DeepSpace, VoidObsidian))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("assistant_role_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to Settings",
                    tint = ArcCyan
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.assistant_role_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
                Text(
                    text = "DIGITAL ASSISTANT ROLE & PERMISSION PROBE",
                    style = MaterialTheme.typography.labelSmall,
                    color = ArcCyan
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // 1. Default digital assistant status card
            RoleStatusCard(
                icon = Icons.Filled.Assistant,
                title = "Default Digital Assistant",
                statusLabel = if (status.isDefaultAssistant) "ACTIVE — Thia is default" else "NOT DEFAULT",
                statusColor = if (status.isDefaultAssistant) PulseEmerald else AlertAmber,
                detail = status.defaultAssistantDetail,
                extraLine = "RoleManager: ${if (status.isRoleManagerHeld) "Held" else "Not held"}  •  VoiceInteractionService: ${if (status.isVoiceInteractionServiceActive) "Active" else "Inactive"}",
                testTag = "assistant_role_default_status_card"
            )

            // 2. CAPTURE_AUDIO_HOTWORD & RECORD_AUDIO permission check card
            RoleStatusCard(
                icon = Icons.Filled.Mic,
                title = "CAPTURE_AUDIO_HOTWORD Permission",
                statusLabel = if (status.hasCaptureAudioHotword) "GRANTED" else "DENIED",
                statusColor = if (status.hasCaptureAudioHotword) PulseEmerald else SignalCoral,
                detail = "Checked via checkSelfPermission(\"android.permission.CAPTURE_AUDIO_HOTWORD\").",
                extraLine = "RECORD_AUDIO: ${if (status.hasRecordAudio) "GRANTED" else "DENIED"}" +
                    if (status.androidVersionLabel.isNotBlank()) "  •  ${status.androidVersionLabel}" else "",
                testTag = "assistant_role_hotword_permission_card"
            )

            // 3. System picker + Refresh actions
            Card(
                colors = CardDefaults.cardColors(containerColor = PanelSurface),
                border = BorderStroke(1.dp, HairlineBorder),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "System Default Assistant Selector",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Tap below to open Android's Digital assistant app settings, pick Thia, then press Back to see whether this ROM grants CAPTURE_AUDIO_HOTWORD.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )

                    Button(
                        onClick = {
                            val result = try {
                                AssistantRoleHelper.openDefaultAssistantSettings(context)
                            } catch (_: Throwable) {
                                null
                            }
                            actionFeedback = result?.message ?: "Could not open system assistant settings."
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ArcCyan,
                            contentColor = VoidObsidian
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("open_default_assistant_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.assistant_role_choose_button),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            refreshStatus()
                            actionFeedback = "Status refreshed."
                        },
                        border = BorderStroke(1.dp, ArcCyan.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("assistant_role_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = null,
                            tint = ArcCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.assistant_role_refresh_button),
                            color = ArcCyan,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    if (!actionFeedback.isNullOrBlank()) {
                        Text(
                            text = actionFeedback.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = PulseEmerald
                        )
                    }
                }
            }

            // 4. Experimental scope note
            Card(
                colors = CardDefaults.cardColors(containerColor = PanelElevated),
                border = BorderStroke(1.dp, AlertAmber.copy(alpha = 0.45f)),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Science,
                            contentDescription = null,
                            tint = AlertAmber,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Experimental Test Notes",
                            style = MaterialTheme.typography.titleMedium,
                            color = AlertAmber
                        )
                    }
                    Text(
                        text = "• Hotword detection via CAPTURE_AUDIO_HOTWORD is NOT implemented yet. This step only tests whether holding the assistant role grants the permission on your device/ROM.\n" +
                            "• When Thia is set as the default digital assistant, triggering the assist gesture (long-press power or home button) opens Thia directly into command listening mode using the existing offline-first pipeline.\n" +
                            "• All existing features, wake word \"Thia\", fast wake-to-command path, Custom Commands, and Hybrid Online mode remain unchanged.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun RoleStatusCard(
    icon: ImageVector,
    title: String,
    statusLabel: String,
    statusColor: Color,
    detail: String,
    extraLine: String,
    testTag: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = PanelSurface),
        border = BorderStroke(1.dp, HairlineBorder),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = ArcCyan,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (statusColor == PulseEmerald) Icons.Filled.CheckCircle else Icons.Filled.WarningAmber,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = statusColor
                )
            }

            Text(
                text = detail,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            if (extraLine.isNotBlank()) {
                Text(
                    text = extraLine,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    color = TextSecondary
                )
            }
        }
    }
}
