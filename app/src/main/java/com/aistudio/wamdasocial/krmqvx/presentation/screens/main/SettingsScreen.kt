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

@Composable
fun SettingsScreen(
    user: User?,
    onClose: () -> Unit,
    onAccountSwitcher: () -> Unit,
    onChangePassword: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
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
                IconButton(onClick = onClose) { Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.close)) }
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.settings), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SettingsSectionTitle(R.string.accounts_switching)
            SettingsSurface(onClick = onAccountSwitcher) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.current_account), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(user?.displayName?.ifBlank { user.username }.orEmpty(), fontWeight = FontWeight.Bold)
                }
                Text(stringResource(R.string.switch_add_account), color = MaterialTheme.colorScheme.primary)
            }

            SettingsSectionTitle(R.string.appearance_language)
            SettingsSurface {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.theme_mode), fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeChoiceButton(themeMode == "light", R.string.theme_light) {
                            themeMode = "light"; preferences.themeMode = "light"; (context as? Activity)?.recreate()
                        }
                        ThemeChoiceButton(themeMode == "dark", R.string.theme_dark) {
                            themeMode = "dark"; preferences.themeMode = "dark"; (context as? Activity)?.recreate()
                        }
                        ThemeChoiceButton(themeMode == "system", R.string.theme_system) {
                            themeMode = "system"; preferences.themeMode = "system"; (context as? Activity)?.recreate()
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(stringResource(R.string.app_language), fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeChoiceButton(language == "ar", R.string.language_arabic) {
                            language = "ar"; preferences.language = "ar"
                            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("ar"))
                            (context as? Activity)?.recreate()
                        }
                        ThemeChoiceButton(language == "en", R.string.language_english) {
                            language = "en"; preferences.language = "en"
                            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("en"))
                            (context as? Activity)?.recreate()
                        }
                    }
                }
            }

            SettingsSectionTitle(R.string.privacy_security)
            SettingsToggle(privateAccount, R.string.private_account) { privateAccount = it }
            SettingsToggle(activityStatus, R.string.activity_status) { activityStatus = it }
            SettingsToggle(notifications, R.string.app_notifications) { notifications = it }
            SettingsSurface(onClick = onChangePassword) {
                Text(stringResource(R.string.change_password), modifier = Modifier.weight(1f))
                Icon(Icons.Default.ChevronRight, contentDescription = null)
            }

            SettingsSectionTitle(R.string.about_sign_out)
            SettingsSurface {
                Text(stringResource(R.string.app_name), modifier = Modifier.weight(1f))
                Text(stringResource(R.string.app_version), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            SettingsSurface(onClick = { showSignOut = true }) {
                Icon(Icons.Default.ExitToApp, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Spacer(Modifier.width(12.dp))
                Text(stringResource(R.string.sign_out), color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showSignOut) {
        AlertDialog(
            onDismissRequest = { showSignOut = false },
            title = { Text(stringResource(R.string.sign_out)) },
            text = { Text(stringResource(R.string.sign_out_confirm)) },
            confirmButton = { TextButton(onClick = { showSignOut = false; onSignOut() }) { Text(stringResource(R.string.yes_sign_out), color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { showSignOut = false }) { Text(stringResource(R.string.cancel)) } }
        )
    }
}

@Composable
private fun SettingsSectionTitle(resourceId: Int) {
    Text(stringResource(resourceId), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
}

@Composable
private fun ThemeChoiceButton(selected: Boolean, labelRes: Int, onClick: () -> Unit) {
    FilterChip(selected = selected, onClick = onClick, label = { Text(stringResource(labelRes)) })
}

@Composable
private fun SettingsToggle(checked: Boolean, labelRes: Int, onCheckedChange: (Boolean) -> Unit) {
    SettingsSurface {
        Text(stringResource(labelRes), modifier = Modifier.weight(1f))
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
