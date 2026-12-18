package com.aistudio.wamdasocial.krmqvx.presentation.screens.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.focusable
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.aistudio.wamdasocial.krmqvx.core.localization.LocalAppStrings
import coil.compose.SubcomposeAsyncImage
import com.aistudio.wamdasocial.krmqvx.R
import com.aistudio.wamdasocial.krmqvx.domain.model.User
import androidx.compose.foundation.ExperimentalFoundationApi

@Composable
@OptIn(ExperimentalFoundationApi::class)
fun EditProfileScreen(
    user: User,
    onCancel: () -> Unit,
    onSave: (String, String, String, String, String, String) -> Unit
) {
    var displayName by remember(user) { mutableStateOf(user.displayName) }
    var username by remember(user) { mutableStateOf(user.username) }
    var bio by remember(user) { mutableStateOf(user.bio) }
    var specialty by remember(user) { mutableStateOf(user.specialty) }
    var website by remember(user) { mutableStateOf(user.website) }
    var contact by remember(user) { mutableStateOf(user.contactNumber) }
    val strings = LocalAppStrings.current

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
                TextButton(onClick = { onSave(displayName, username, bio, specialty, website, contact) }) {
                    Text(strings.save, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).imePadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                modifier = Modifier.align(Alignment.CenterHorizontally).size(112.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                border = BorderStroke(4.dp, MaterialTheme.colorScheme.secondary)
            ) {
                if (user.profileImageUrl.isBlank()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(displayName.firstOrNull()?.toString().orEmpty(), style = MaterialTheme.typography.headlineLarge)
                    }
                } else {
                    SubcomposeAsyncImage(
                        model = user.profileImageUrl,
                        contentDescription = strings.profileImageError,
                        modifier = Modifier.fillMaxSize().padding(4.dp).clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            RichProfileField(displayName, { displayName = it }, strings.displayName)
            RichProfileField(username, { username = it.removePrefix("@") }, strings.username)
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
        shape = RoundedCornerShape(16.dp)
    )
}
