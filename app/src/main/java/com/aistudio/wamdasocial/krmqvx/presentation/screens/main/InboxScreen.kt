package com.aistudio.wamdasocial.krmqvx.presentation.screens.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.clickable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.aistudio.wamdasocial.krmqvx.core.localization.LocalAppStrings
import com.aistudio.wamdasocial.krmqvx.domain.model.User
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

private data class ChatPreview(
    val chatId: String = "",
    val otherUser: User = User(),
    val lastMessage: String = "",
    val lastTimestamp: Long = 0L
)

private data class NotePreview(val userId: String = "", val text: String = "", val avatarUrl: String = "")

@Composable
fun InboxScreen(currentUser: User, onClose: () -> Unit, onOpenChat: (User) -> Unit) {
    val strings = LocalAppStrings.current
    val firestore = remember { FirebaseFirestore.getInstance() }
    var chats by remember { mutableStateOf<List<ChatPreview>>(emptyList()) }
    var users by remember { mutableStateOf<List<User>>(emptyList()) }
    var notes by remember { mutableStateOf<List<NotePreview>>(emptyList()) }
    var search by remember { mutableStateOf("") }
    var showUsers by remember { mutableStateOf(false) }
    var showNoteDialog by remember { mutableStateOf(false) }
    var noteText by remember { mutableStateOf("") }

    LaunchedEffect(currentUser.id) {
        firestore.collection("users").get().addOnSuccessListener { snapshot ->
            users = snapshot.documents.mapNotNull { it.toObject(User::class.java)?.copy(id = it.id) }
                .filter { it.id != currentUser.id }
        }
        firestore.collection("notes")
            .whereGreaterThan("expiresAt", System.currentTimeMillis())
            .orderBy("expiresAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                notes = snapshot?.documents?.map {
                    NotePreview(it.getString("userId").orEmpty(), it.getString("text").orEmpty(), it.getString("avatarUrl").orEmpty())
                }.orEmpty()
            }
        firestore.collection("chats").whereArrayContains("participants", currentUser.id)
            .orderBy("lastTimestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                val previews = snapshot?.documents?.mapNotNull { document ->
                    val participants = document.get("participants") as? List<*> ?: return@mapNotNull null
                    val otherId = participants.mapNotNull { it as? String }.firstOrNull { it != currentUser.id }
                        ?: return@mapNotNull null
                    ChatPreview(document.id, User(id = otherId), document.getString("lastMessage").orEmpty(), document.getLong("lastTimestamp") ?: 0L)
                }.orEmpty()
                chats = previews
                previews.forEach { preview ->
                    firestore.collection("users").document(preview.otherUser.id).get().addOnSuccessListener { userSnapshot ->
                        val user = userSnapshot.toObject(User::class.java)?.copy(id = preview.otherUser.id)
                        if (user != null) chats = chats.map { if (it.chatId == preview.chatId) it.copy(otherUser = user) else it }
                    }
                }
            }
    }

    Scaffold(
        topBar = {
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().height(64.dp).padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.close) }
                Spacer(Modifier.width(8.dp))
                Text("@${currentUser.username}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { showUsers = !showUsers }) {
                    Icon(Icons.Rounded.Edit, contentDescription = strings.newMessage, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                leadingIcon = { Icon(Icons.Rounded.ChatBubbleOutline, null, tint = MaterialTheme.colorScheme.primary) },
                placeholder = { Text(strings.searchMessages) },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                )
            )

            Text(strings.notes, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), fontWeight = FontWeight.Bold)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    NoteBubble(name = "@${currentUser.username}", avatarUrl = currentUser.profileImageUrl, text = "+", isOwn = true) { showNoteDialog = true }
                }
                items(notes.filter { it.userId != currentUser.id }) { note ->
                    NoteBubble(name = "@${note.userId.take(8)}", avatarUrl = note.avatarUrl, text = note.text) {}
                }
            }

            Spacer(Modifier.height(10.dp))
            val filteredChats = chats.filter { it.otherUser.displayName.contains(search, true) || it.otherUser.username.contains(search, true) || it.lastMessage.contains(search, true) }
            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 20.dp)) {
                if (showUsers) {
                    val filteredUsers = users.filter { it.displayName.contains(search, true) || it.username.contains(search, true) }
                    items(filteredUsers, key = { it.id }) { user ->
                        InboxRow(user.displayName.ifBlank { "@${user.username}" }, "@${user.username}", user.profileImageUrl, "") { onOpenChat(user) }
                    }
                } else if (filteredChats.isEmpty()) {
                    item { Box(Modifier.fillMaxWidth().height(180.dp), contentAlignment = Alignment.Center) { Text(strings.noConversations, color = MaterialTheme.colorScheme.onSurfaceVariant) } }
                } else {
                    items(filteredChats, key = { it.chatId }) { chat ->
                        InboxRow(chat.otherUser.displayName.ifBlank { "@${chat.otherUser.username}" }, chat.lastMessage, chat.otherUser.profileImageUrl, relativeMessageTime(chat.lastTimestamp, strings.now)) { onOpenChat(chat.otherUser) }
                    }
                }
            }
        }
    }

    if (showNoteDialog) {
        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            title = { Text(strings.notes) },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it.take(80) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val now = System.currentTimeMillis()
                    firestore.collection("notes").document(currentUser.id).set(
                        mapOf(
                            "userId" to currentUser.id,
                            "text" to noteText.trim(),
                            "avatarUrl" to currentUser.profileImageUrl,
                            "createdAt" to now,
                            "expiresAt" to now + 24 * 60 * 60 * 1000L
                        )
                    )
                    showNoteDialog = false
                    noteText = ""
                }) { Text(strings.save) }
            },
            dismissButton = { TextButton(onClick = { showNoteDialog = false }) { Text(strings.cancel) } }
        )
    }
}

@Composable
private fun NoteBubble(name: String, avatarUrl: String, text: String, isOwn: Boolean = false, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(74.dp).clickable(onClick = onClick)) {
        Box(modifier = Modifier.size(62.dp).clip(CircleShape), contentAlignment = Alignment.TopEnd) {
            SubcomposeAsyncImage(model = avatarUrl, contentDescription = name, modifier = Modifier.fillMaxSize().clip(CircleShape), contentScale = ContentScale.Crop)
            if (isOwn) {
                Surface(Modifier.align(Alignment.BottomEnd).size(22.dp), shape = CircleShape, color = MaterialTheme.colorScheme.secondary) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("+", color = MaterialTheme.colorScheme.onSecondary, fontWeight = FontWeight.Black) }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        if (text.isNotBlank() && !isOwn) Text(text, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 11.sp)
        Text(name, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 11.sp)
    }
}

@Composable
private fun InboxRow(name: String, preview: String, avatarUrl: String, timestamp: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box {
                SubcomposeAsyncImage(model = avatarUrl, contentDescription = name, modifier = Modifier.size(52.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                Box(Modifier.align(Alignment.BottomEnd).size(12.dp).background(MaterialTheme.colorScheme.primary, CircleShape).padding(1.dp).background(MaterialTheme.colorScheme.surface, CircleShape))
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(name, fontWeight = FontWeight.Bold)
                Text(preview, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (timestamp.isNotBlank()) Text(timestamp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
        }
    }
}

private fun relativeMessageTime(timestamp: Long, nowText: String): String {
    if (timestamp <= 0L) return ""
    val diff = System.currentTimeMillis() - timestamp
    val minutes = diff / 60000
    return if (minutes < 1) nowText else if (minutes < 60) "${minutes}m" else if (minutes < 1440) "${minutes / 60}h" else "${minutes / 1440}d"
}
