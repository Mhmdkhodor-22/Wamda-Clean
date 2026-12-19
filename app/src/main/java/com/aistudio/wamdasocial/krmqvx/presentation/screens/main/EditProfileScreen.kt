package com.aistudio.wamdasocial.krmqvx.presentation.screens.main

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.aistudio.wamdasocial.krmqvx.core.localization.LocalAppStrings
import coil.compose.SubcomposeAsyncImage
import com.aistudio.wamdasocial.krmqvx.core.util.MediaCompressor
import com.aistudio.wamdasocial.krmqvx.domain.model.User
import androidx.compose.foundation.ExperimentalFoundationApi

@Composable
@OptIn(ExperimentalFoundationApi::class)
fun EditProfileScreen(
    user: User,
    onCancel: () -> Unit,
    onSave: suspend (String, String, String, String, String, String) -> String?,
    onAvatarSelected: (ByteArray) -> Unit = {}
) {
    var displayName by remember(user.id) { mutableStateOf(user.displayName) }
    var username by remember(user.id) { mutableStateOf(user.username) }
    var bio by remember(user.id) { mutableStateOf(user.bio) }
    var specialty by remember(user.id) { mutableStateOf(user.specialty) }
    var website by remember(user.id) { mutableStateOf(user.website) }
    var contact by remember(user.id) { mutableStateOf(user.contactNumber) }
    var uploading by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var saveError by remember { mutableStateOf<String?>(null) }
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val compressor = remember { MediaCompressor() }
    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) scope.launch {
            uploading = true
            val file = compressor.compressImage(context, uri)
            if (file == null) {
                Toast.makeText(context, strings.profileImageError, Toast.LENGTH_SHORT).show()
            } else {
                try {
                    onAvatarSelected(file.readBytes())
                } catch (exception: Exception) {
                    Toast.makeText(
                        context,
                        exception.localizedMessage ?: strings.profileImageError,
                        Toast.LENGTH_LONG
                    ).show()
                } finally {
                    compressor.delete(file)
                }
            }
            uploading = false
        }
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier.fillMaxWidth().statusBarsPadding().height(64.dp).padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onCancel) { Text(strings.cancel, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                Spacer(Modifier.weight(1f))
                Text(strings.editProfile, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                TextButton(
                    enabled = !saving && !uploading,
                    onClick = {
                        scope.launch {
                            saving = true
                            saveError = onSave(displayName.trim(), username.trim().removePrefix("@"), bio, specialty, website, contact)
                            saving = false
                            if (saveError == null) onCancel()
                        }
                    }
                ) {
                    if (saving) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    else Text(strings.save, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(Modifier.align(Alignment.CenterHorizontally).size(120.dp)) {
                Surface(
                    modifier = Modifier.align(Alignment.Center).size(108.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(3.dp, MaterialTheme.colorScheme.secondary)
                ) {
                    if (user.profileImageUrl.isBlank()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(displayName.firstOrNull()?.toString().orEmpty(), style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    } else {
                        SubcomposeAsyncImage(
                            model = user.profileImageUrl,
                            contentDescription = strings.profileImageError,
                            modifier = Modifier.fillMaxSize().padding(3.dp).clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
                FilledIconButton(
                    onClick = { avatarPicker.launch("image/*") },
                    modifier = Modifier.align(Alignment.BottomEnd).size(38.dp),
                    enabled = !uploading
                ) { Icon(Icons.Default.CameraAlt, contentDescription = "تغيير الصورة") }
            }
            if (uploading) {
                Row(Modifier.align(Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("جارٍ رفع الصورة…", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (saveError != null) {
                Text(saveError.orEmpty(), color = MaterialTheme.colorScheme.error, modifier = Modifier.fillMaxWidth())
            }
            RichProfileField(displayName, { displayName = it; saveError = null }, strings.displayName)
            RichProfileField(username, { username = it.removePrefix("@").lowercase(); saveError = null }, strings.username)
            RichProfileField(bio, { bio = it }, strings.bio, minLines = 3)
            RichProfileField(specialty, { specialty = it }, strings.specialty)
            RichProfileField(website, { website = it }, strings.website)
            RichProfileField(contact, { contact = it }, strings.contactNumber)
        }
    }
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
private fun RichProfileField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    minLines: Int = 1
) {
    val requester = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth().bringIntoViewRequester(requester)
            .onFocusEvent { if (it.isFocused) scope.launch { requester.bringIntoView() } },
        label = { Text(label) },
        minLines = minLines,
        shape = RoundedCornerShape(16.dp),
        singleLine = minLines == 1
    )
}
