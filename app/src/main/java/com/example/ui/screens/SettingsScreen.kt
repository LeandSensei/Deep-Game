package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GameSettings
import com.example.ui.components.PicoboomActionModal
import com.example.ui.components.PicoboomBackButton
import com.example.ui.components.PicoboomSettingsCard
import com.example.ui.components.PicoboomSettingsDivider
import com.example.ui.components.PicoboomSettingsRow
import com.example.ui.components.PicoboomToggleSwitch
import com.example.ui.components.StickerIconKind
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoCrimsonSplash
import com.example.ui.theme.PicoElectricGreen
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoTeal
import com.example.ui.theme.PicoViolet
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureWhite
import com.example.ui.theme.UiSansFontFamily
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    settings: GameSettings,
    onBack: () -> Unit,
    onSetHapticsEnabled: (Boolean) -> Unit,
    onSetReducedMotionEnabled: (Boolean) -> Unit,
    onSetLoserConsequencesEnabled: (Boolean) -> Unit = {},
    onSetDarkModeEnabled: (Boolean) -> Unit = {},
    onSetSoundEnabled: (Boolean) -> Unit = {},
    onSetMusicEnabled: (Boolean) -> Unit = {},
    onGetBackupJson: suspend () -> String,
    onRestoreBackupJson: (String) -> Unit,
    onResetStarterContent: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showResetConfirm by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = onGetBackupJson()
                    context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(json) }
                }.onSuccess {
                    Toast.makeText(context, "Backup exported!", Toast.LENGTH_SHORT).show()
                }.onFailure {
                    Toast.makeText(context, "Export failed", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        ?: error("Empty file")
                }.onSuccess { json ->
                    onRestoreBackupJson(json)
                }.onFailure {
                    Toast.makeText(context, "Could not read file", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val themeColors = PicoboomTheme.colors

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(themeColors.stageBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 28.dp)
                .widthIn(max = 580.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Authentic Picoboom Settings top bar: bare back arrow left + clean bold plain title
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                PicoboomBackButton(
                    onClick = onBack,
                    hapticsEnabled = settings.hapticsEnabled,
                    modifier = Modifier.align(Alignment.CenterStart),
                    testTag = "settings_back_button"
                )
                Text(
                    text = stringResource(id = R.string.settings_title),
                    fontFamily = UiSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    letterSpacing = (-0.3).sp,
                    color = themeColors.primaryText,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            // Preferences grouped card (exact Picoboom layout)
            PicoboomSettingsCard(sectionTitle = "Preferences") {
                PicoboomSettingsRow(
                    title = "Sound Effects",
                    subtitle = "Mascot squeaks, timer ticks & reveals",
                    iconKind = StickerIconKind.SPEAKER_SOUND,
                    iconTint = PicoCobalt,
                    hapticsEnabled = settings.hapticsEnabled,
                    onClick = { onSetSoundEnabled(!settings.soundEnabled) },
                    trailing = {
                        PicoboomToggleSwitch(
                            checked = settings.soundEnabled,
                            onCheckedChange = onSetSoundEnabled,
                            hapticsEnabled = settings.hapticsEnabled,
                            testTag = "settings_sound_toggle"
                        )
                    }
                )
                PicoboomSettingsDivider()
                PicoboomSettingsRow(
                    title = "Background Music",
                    subtitle = "Adaptive party beats per game mood",
                    iconKind = StickerIconKind.PLAY_TRIANGLE,
                    iconTint = PicoElectricGreen,
                    hapticsEnabled = settings.hapticsEnabled,
                    onClick = { onSetMusicEnabled(!settings.musicEnabled) },
                    trailing = {
                        PicoboomToggleSwitch(
                            checked = settings.musicEnabled,
                            onCheckedChange = onSetMusicEnabled,
                            hapticsEnabled = settings.hapticsEnabled,
                            testTag = "settings_music_toggle"
                        )
                    }
                )
                PicoboomSettingsDivider()
                PicoboomSettingsRow(
                    title = "Dark Mode",
                    subtitle = "Signature OLED black shell theme",
                    iconKind = StickerIconKind.STAR_FAVORITE,
                    iconTint = PicoViolet,
                    hapticsEnabled = settings.hapticsEnabled,
                    onClick = { onSetDarkModeEnabled(!settings.darkModeEnabled) },
                    trailing = {
                        PicoboomToggleSwitch(
                            checked = settings.darkModeEnabled,
                            onCheckedChange = onSetDarkModeEnabled,
                            hapticsEnabled = settings.hapticsEnabled,
                            testTag = "settings_dark_mode_toggle"
                        )
                    }
                )
                PicoboomSettingsDivider()
                PicoboomSettingsRow(
                    title = "Vibrations",
                    subtitle = "Tactile haptic feedback on taps",
                    iconKind = StickerIconKind.VIBRATE_PULSE,
                    iconTint = PicoMagenta,
                    hapticsEnabled = settings.hapticsEnabled,
                    onClick = { onSetHapticsEnabled(!settings.hapticsEnabled) },
                    trailing = {
                        PicoboomToggleSwitch(
                            checked = settings.hapticsEnabled,
                            onCheckedChange = onSetHapticsEnabled,
                            hapticsEnabled = settings.hapticsEnabled,
                            testTag = "settings_haptics_toggle"
                        )
                    }
                )
                PicoboomSettingsDivider()
                PicoboomSettingsRow(
                    title = "Reduced Motion",
                    subtitle = "Calm mascot & card flip animations",
                    iconKind = StickerIconKind.MOTION_SPARK,
                    iconTint = PicoTeal,
                    hapticsEnabled = settings.hapticsEnabled,
                    onClick = { onSetReducedMotionEnabled(!settings.reducedMotionEnabled) },
                    trailing = {
                        PicoboomToggleSwitch(
                            checked = settings.reducedMotionEnabled,
                            onCheckedChange = onSetReducedMotionEnabled,
                            hapticsEnabled = settings.hapticsEnabled,
                            testTag = "settings_motion_toggle"
                        )
                    }
                )
                PicoboomSettingsDivider()
                PicoboomSettingsRow(
                    title = "Loser Consequences",
                    subtitle = "Spin a fun party dare when a player or team loses",
                    iconKind = StickerIconKind.REFRESH_SPIN,
                    iconTint = PicoCrimsonSplash,
                    hapticsEnabled = settings.hapticsEnabled,
                    onClick = { onSetLoserConsequencesEnabled(!settings.loserConsequencesEnabled) },
                    trailing = {
                        PicoboomToggleSwitch(
                            checked = settings.loserConsequencesEnabled,
                            onCheckedChange = onSetLoserConsequencesEnabled,
                            hapticsEnabled = settings.hapticsEnabled,
                            testTag = "settings_loser_consequences_toggle"
                        )
                    }
                )
            }

            // Data & Backup grouped card
            PicoboomSettingsCard(sectionTitle = "Data & Backup") {
                PicoboomSettingsRow(
                    title = "Export Backup JSON",
                    subtitle = "Save groups, custom decks, and pairs",
                    iconKind = StickerIconKind.UPLOAD_BACKUP,
                    iconTint = PicoCobalt,
                    hapticsEnabled = settings.hapticsEnabled,
                    onClick = { exportLauncher.launch("deep_game_backup.json") },
                    testTag = "settings_export_json_button"
                )
                PicoboomSettingsDivider()
                PicoboomSettingsRow(
                    title = "Restore Backup JSON",
                    subtitle = "Import a previously exported file",
                    iconKind = StickerIconKind.DOWNLOAD_RESTORE,
                    iconTint = PicoElectricGreen,
                    hapticsEnabled = settings.hapticsEnabled,
                    onClick = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                    testTag = "settings_restore_json_button"
                )
                PicoboomSettingsDivider()
                PicoboomSettingsRow(
                    title = "Reset Starter Content",
                    subtitle = "Restore built-in decks to defaults",
                    iconKind = StickerIconKind.RESET_SPARK,
                    iconTint = PicoCrimsonSplash,
                    hapticsEnabled = settings.hapticsEnabled,
                    onClick = { showResetConfirm = true },
                    testTag = "settings_reset_starters_button"
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Deep Game • 17 Party Modes",
                fontFamily = UiSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = themeColors.mutedCaption,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showResetConfirm) {
        PicoboomActionModal(
            title = "RESET STARTERS?",
            subtitle = "Restores built-in starter decks and spectrum pairs to defaults. Custom decks you created stay intact.",
            headerColor = PicoCrimsonSplash,
            iconKind = StickerIconKind.RESET_SPARK,
            primaryLabel = "Reset defaults",
            primaryButtonColor = PicoCrimsonSplash,
            primaryButtonContentColor = PureWhite,
            onPrimaryClick = {
                onResetStarterContent()
                showResetConfirm = false
            },
            dismissLabel = "Cancel",
            onDismiss = { showResetConfirm = false },
            hapticsEnabled = settings.hapticsEnabled
        )
    }
}
