package com.aistudio.wamdasocial.krmqvx.presentation.screens.main

import android.app.Activity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.core.os.LocaleListCompat
import com.aistudio.wamdasocial.krmqvx.R
import com.aistudio.wamdasocial.krmqvx.core.preferences.WamdaPreferences
import com.aistudio.wamdasocial.krmqvx.domain.model.User
import com.aistudio.wamdasocial.krmqvx.core.localization.LocalAppStrings

@Composable
fun SettingsScreen(
    user: User?,
    onClose: () -> Unit,
    onAccountSwitcher: () -> Unit,
    onChangePassword: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val preferences = remember(context) { WamdaPreferences(context) }
    var themeMode by remember { mutableStateOf(preferences.themeMode) }
    var language by remember { mutableStateOf(preferences.language) }
    var privateAccount by remember { mutableStateOf(false) }
    var activityStatus by remember { mutableStateOf(true) }
    var notifications by remember { mutableStateOf(true) }
    var showSignOut by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier.fillMaxWidth().statusBarsPadding().height(64.dp).padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) { Icon(Icons.Default.ArrowBack, contentDescription = strings.close) }
                Spacer(Modifier.width(8.dp))
                Text(strings.settings, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SettingsSectionTitle(strings.accountsSwitching)
            SettingsSurface(onClick = onAccountSwitcher) {
                Column(Modifier.weight(1f)) {
                    Text(strings.accountsSwitching, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(user?.displayName?.ifBlank { user.username }.orEmpty(), fontWeight = FontWeight.Bold)
                }
                Text(strings.switchAddAccount, color = MaterialTheme.colorScheme.primary)
            }

            SettingsSectionTitle(strings.appearanceLanguage)
            SettingsSurface {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(strings.themeMode, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeChoiceButton(themeMode == "light", strings.themeLight) {
                            themeMode = "light"; preferences.themeMode = "light"; (context as? Activity)?.recreate()
                        }
                        ThemeChoiceButton(themeMode == "dark", strings.themeDark) {
                            themeMode = "dark"; preferences.themeMode = "dark"; (context as? Activity)?.recreate()
                        }
                        ThemeChoiceButton(themeMode == "system", strings.themeSystem) {
                            themeMode = "system"; preferences.themeMode = "system"; (context as? Activity)?.recreate()
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(strings.appLanguage, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeChoiceButton(language == "ar", strings.arabic) {
                            language = "ar"; preferences.language = "ar"
                            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("ar"))
                            (context as? Activity)?.recreate()
                        }
                        ThemeChoiceButton(language == "en", strings.english) {
                            language = "en"; preferences.language = "en"
                            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("en"))
                            (context as? Activity)?.recreate()
                        }
                    }
                }
            }

            SettingsSectionTitle(strings.privacySecurity)
            SettingsToggle(privateAccount, strings.privateAccount) { privateAccount = it }
            SettingsToggle(activityStatus, strings.activityStatus) { activityStatus = it }
            SettingsToggle(notifications, strings.appNotifications) { notifications = it }
            SettingsSurface(onClick = onChangePassword) {
                Text(strings.changePassword, modifier = Modifier.weight(1f))
                Icon(Icons.Default.ChevronRight, contentDescription = null)
            }

            SettingsSectionTitle(strings.aboutSignOut)
            SettingsSurface {
                Text(strings.brandArabic, modifier = Modifier.weight(1f))
                Text(strings.appVersion, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            SettingsSurface(onClick = { showSignOut = true }) {
                Icon(Icons.Default.ExitToApp, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Spacer(Modifier.width(12.dp))
                Text(strings.signOut, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showSignOut) {
        AlertDialog(
            onDismissRequest = { showSignOut = false },
            title = { Text(strings.signOut) },
            text = { Text(strings.signOutConfirm) },
            confirmButton = { TextButton(onClick = { showSignOut = false; onSignOut() }) { Text(strings.yesSignOut, color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { showSignOut = false }) { Text(strings.cancel) } }
        )
    }
}

@Composable
private fun SettingsSectionTitle(title: String) {
    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
}

@Composable
private fun ThemeChoiceButton(selected: Boolean, label: String, onClick: () -> Unit) {
    FilterChip(selected = selected, onClick = onClick, label = { Text(label) })
}

@Composable
private fun SettingsToggle(checked: Boolean, label: String, onCheckedChange: (Boolean) -> Unit) {
    SettingsSurface {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsSurface(onClick: (() -> Unit)? = null, content: @Composable RowScope.() -> Unit) {
    Surface(
        onClick = onClick ?: {},
        enabled = onClick != null,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}
