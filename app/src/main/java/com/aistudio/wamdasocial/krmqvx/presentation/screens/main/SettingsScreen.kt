package com.aistudio.wamdasocial.krmqvx.presentation.screens.main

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
import com.aistudio.wamdasocial.krmqvx.core.preferences.WamdaPreferences
import com.aistudio.wamdasocial.krmqvx.domain.model.User
import com.aistudio.wamdasocial.krmqvx.core.localization.LocalAppStrings
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Composable
fun SettingsScreen(
    user: User?,
    onClose: () -> Unit,
    onAccountSwitcher: () -> Unit,
    onChangePassword: () -> Unit,
    onSignOut: () -> Unit,
    onPreferencesChanged: (Boolean?, Boolean?, Boolean?) -> Unit = { _, _, _ -> }
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val isArabic = strings.brandArabic == "ومضة"
    val preferences = remember(context) { WamdaPreferences(context) }
    var themeMode by remember { mutableStateOf(preferences.themeMode) }
    var language by remember { mutableStateOf(preferences.language) }
    var privateAccount by remember(user?.id) { mutableStateOf(user?.isPrivate ?: false) }
    var activityStatus by remember(user?.id) { mutableStateOf(user?.activityStatus ?: true) }
    var notifications by remember(user?.id) { mutableStateOf(user?.appNotifications ?: true) }
    var showSignOut by remember { mutableStateOf(false) }
    var showDeactivate by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val auth = remember { FirebaseAuth.getInstance() }
    val firestore = remember { FirebaseFirestore.getInstance() }
    val uid = user?.id.orEmpty()

    DisposableEffect(uid) {
        if (uid.isBlank()) return@DisposableEffect onDispose { }
        val listener = firestore.collection("users").document(uid).addSnapshotListener { doc, _ ->
            if (doc != null && doc.exists()) {
                privateAccount = doc.getBoolean("isPrivate") ?: doc.getBoolean("privateAccount") ?: false
                activityStatus = doc.getBoolean("activityStatus") ?: true
                notifications = doc.getBoolean("appNotifications") ?: true
            }
        }
        onDispose { listener.remove() }
    }

    fun savePreference(field: String, value: Boolean) {
        if (uid.isBlank()) return
        firestore.collection("users").document(uid)
            .set(mapOf(field to value), com.google.firebase.firestore.SetOptions.merge())
            .addOnFailureListener { feedback = if (isArabic) "تعذر حفظ الإعداد. تحقق من الاتصال." else "Could not save setting. Check your connection." }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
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
                            themeMode = "light"; preferences.themeMode = "light"
                        }
                        ThemeChoiceButton(themeMode == "dark", strings.themeDark) {
                            themeMode = "dark"; preferences.themeMode = "dark"
                        }
                        ThemeChoiceButton(themeMode == "system", strings.themeSystem) {
                            themeMode = "system"; preferences.themeMode = "system"
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(strings.appLanguage, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeChoiceButton(language == "ar", strings.arabic) {
                            language = "ar"; preferences.language = "ar"
                        }
                        ThemeChoiceButton(language == "en", strings.english) {
                            language = "en"; preferences.language = "en"
                        }
                    }
                }
            }

            SettingsSectionTitle(strings.privacySecurity)
            SettingsToggle(privateAccount, strings.privateAccount) {
                privateAccount = it; savePreference("isPrivate", it); onPreferencesChanged(it, null, null)
            }
            SettingsToggle(activityStatus, strings.activityStatus) {
                activityStatus = it; savePreference("activityStatus", it); onPreferencesChanged(null, it, null)
            }
            SettingsToggle(notifications, strings.appNotifications) {
                notifications = it; savePreference("appNotifications", it); onPreferencesChanged(null, null, it)
            }
            SettingsSurface(onClick = {
                val current = auth.currentUser
                val isGoogle = current?.providerData?.any { it.providerId == "google.com" } == true &&
                    current.providerData.none { it.providerId == "password" }
                if (isGoogle) {
                    feedback = if (isArabic) "يتم إدارة كلمة مرور هذا الحساب من خلال Google. غيّرها من إعدادات حساب Google." else "This account is managed by Google. Change its password in your Google Account settings."
                } else {
                    val email = current?.email
                    if (email.isNullOrBlank()) feedback = if (isArabic) "لا يوجد بريد إلكتروني مرتبط بالحساب." else "No email address is linked to this account."
                    else {
                        busy = true
                        scope.launch {
                            try {
                                auth.sendPasswordResetEmail(email).await()
                                feedback = if (isArabic) "أرسلنا رابط إعادة تعيين كلمة المرور إلى $email" else "A password reset link was sent to $email"
                            } catch (error: Exception) {
                                feedback = error.localizedMessage ?: if (isArabic) "تعذر إرسال رسالة إعادة التعيين." else "Could not send reset email."
                            } finally { busy = false }
                        }
                    }
                }
            }) {
                Text(strings.changePassword, modifier = Modifier.weight(1f))
                Icon(Icons.Default.ChevronRight, contentDescription = null)
            }

            SettingsSectionTitle(if (isArabic) "إدارة الحساب" else "Account management")
            SettingsSurface(onClick = { showDeactivate = true }) {
                Icon(Icons.Default.Pause, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.width(12.dp))
                Text(if (isArabic) "تعطيل الحساب مؤقتاً" else "Deactivate account", modifier = Modifier.weight(1f))
                Icon(Icons.Default.ChevronRight, contentDescription = null)
            }
            SettingsSurface(onClick = { showDelete = true }) {
                Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Spacer(Modifier.width(12.dp))
                Text(if (isArabic) "حذف الحساب نهائياً" else "Permanently delete account", color = MaterialTheme.colorScheme.error, modifier = Modifier.weight(1f))
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            }

            SettingsSectionTitle(strings.aboutSignOut)
            SettingsSurface {
                Text(if (isArabic) "ومضة • v1.0" else "Wamda • v1.0", modifier = Modifier.weight(1f))
            }
            SettingsSurface(onClick = { showSignOut = true }) {
                Icon(Icons.Default.ExitToApp, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Spacer(Modifier.width(12.dp))
                Text(strings.signOut, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
            }
            if (busy) CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
            if (feedback != null) {
                Text(feedback.orEmpty(), color = MaterialTheme.colorScheme.primary, modifier = Modifier.fillMaxWidth())
                TextButton(onClick = { feedback = null }) { Text(if (isArabic) "حسناً" else "OK") }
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
    if (showDeactivate) {
        AlertDialog(
            onDismissRequest = { if (!busy) showDeactivate = false },
            title = { Text(if (isArabic) "تعطيل الحساب مؤقتاً؟" else "Deactivate account?") },
            text = { Text(if (isArabic) "سيتم تسجيل خروجك ويمكنك العودة بتسجيل الدخول لاحقاً." else "You will be signed out and can return by signing in later.") },
            confirmButton = {
                TextButton(enabled = !busy, onClick = {
                    busy = true
                    firestore.collection("users").document(uid).set(
                        mapOf("isDeactivated" to true, "isOnline" to false),
                        com.google.firebase.firestore.SetOptions.merge()
                    ).addOnSuccessListener { showDeactivate = false; busy = false; onSignOut() }
                        .addOnFailureListener { busy = false; feedback = it.localizedMessage }
                }) { Text(if (isArabic) "تعطيل" else "Deactivate", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { showDeactivate = false }) { Text(strings.cancel) } }
        )
    }
    if (showDelete) {
        AlertDialog(
            onDismissRequest = { if (!busy) showDelete = false },
            title = { Text(if (isArabic) "حذف الحساب نهائياً؟" else "Permanently delete account?") },
            text = { Text(if (isArabic) "لن تتمكن من استعادة حسابك بعد الحذف. قد يطلب Firebase تسجيل الدخول مجدداً قبل إتمام العملية." else "Your account cannot be recovered after deletion. Firebase may require you to sign in again before completing this action.") },
            confirmButton = {
                TextButton(enabled = !busy, onClick = {
                    busy = true
                    scope.launch {
                        try {
                            firestore.collection("users").document(uid).delete().await()
                            auth.currentUser?.delete()?.await()
                            showDelete = false
                            onSignOut()
                        } catch (error: Exception) {
                            feedback = error.localizedMessage ?: if (isArabic) "تعذر حذف الحساب." else "Could not delete account."
                        } finally { busy = false }
                    }
                }) { Text(if (isArabic) "حذف نهائي" else "Delete permanently", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { showDelete = false }) { Text(strings.cancel) } }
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
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}
