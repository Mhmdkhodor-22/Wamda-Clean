package com.aistudio.wamdasocial.krmqvx.presentation.screens.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import coil.compose.SubcomposeAsyncImage
import com.aistudio.wamdasocial.krmqvx.core.localization.LocalAppStrings
import com.aistudio.wamdasocial.krmqvx.domain.model.User
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.aistudio.wamdasocial.krmqvx.core.components.WamdaPullToRefreshBox
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

private data class ChatPreview(
    val chatId: String = "",
    val otherUser: User = User(),
    val lastMessage: String = "",
    val lastTimestamp: Long = 0L,
    val unreadCount: Int = 0
)
private data class NotePreview(val userId: String = "", val text: String = "", val avatarUrl: String = "")

@Composable
fun InboxScreen(
    currentUser: User,
    onClose: () -> Unit,
    onOpenChat: (User) -> Unit,
    onCreateNote: () -> Unit
) {
    val strings = LocalAppStrings.current
    val firestore = remember { FirebaseFirestore.getInstance() }
    var chats by remember { mutableStateOf<List<ChatPreview>>(emptyList()) }
    var users by remember { mutableStateOf<List<User>>(emptyList()) }
    var notes by remember { mutableStateOf<List<NotePreview>>(emptyList()) }
    var search by remember { mutableStateOf("") }
    var showUsers by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }
    var refreshKey by remember { mutableIntStateOf(0) }
    var completedRefreshSnapshots by remember { mutableIntStateOf(0) }

    LaunchedEffect(isRefreshing) {
        if (isRefreshing) {
            delay(6_000)
            isRefreshing = false
        }
    }

    DisposableEffect(currentUser.id, refreshKey) {
        val activeRefreshKey = refreshKey
        fun completeRefreshSnapshot() {
            if (isRefreshing && activeRefreshKey == refreshKey) {
                completedRefreshSnapshots++
                if (completedRefreshSnapshots >= 3) isRefreshing = false
            }
        }
        val usersListener = firestore.collection("users").addSnapshotListener { snapshot, _ ->
            users = snapshot?.documents.orEmpty().mapNotNull { doc ->
                doc.toObject(User::class.java)?.copy(id = doc.id)
            }.filter { it.id != currentUser.id }
            chats = chats.map { chat ->
                chat.copy(otherUser = users.firstOrNull { it.id == chat.otherUser.id } ?: chat.otherUser)
            }
            completeRefreshSnapshot()
        }
        val notesListener = firestore.collection("notes")
            .whereGreaterThan("expiresAt", System.currentTimeMillis())
            .addSnapshotListener { snapshot, _ ->
                notes = snapshot?.documents.orEmpty().mapNotNull { doc ->
                    val text = doc.getString("noteText") ?: doc.getString("text").orEmpty()
                    if (text.isBlank()) null else NotePreview(
                        doc.getString("userId") ?: doc.id,
                        text,
                        doc.getString("avatarUrl").orEmpty()
                    )
                }
                completeRefreshSnapshot()
            }
        val chatsListener = firestore.collection("chats")
            .whereArrayContains("participants", currentUser.id)
            .addSnapshotListener { snapshot, _ ->
                val previews = snapshot?.documents.orEmpty().mapNotNull { doc ->
                    val participants = doc.get("participants") as? List<*> ?: return@mapNotNull null
                    val otherId = participants.filterIsInstance<String>().firstOrNull { it != currentUser.id }
                        ?: return@mapNotNull null
                    val unread = (doc.get("unreadCounts") as? Map<*, *>)?.get(currentUser.id) as? Long ?: 0L
                    ChatPreview(
                        chatId = doc.id,
                        otherUser = users.firstOrNull { it.id == otherId } ?: User(id = otherId),
                        lastMessage = doc.getString("lastMessage").orEmpty(),
                        lastTimestamp = doc.getLong("lastTimestamp") ?: 0L,
                        unreadCount = unread.toInt()
                    )
                }.sortedByDescending { it.lastTimestamp }
                chats = previews
                completeRefreshSnapshot()
            }
        onDispose {
            usersListener.remove()
            notesListener.remove()
            chatsListener.remove()
        }
    }

    val filteredUsers = users.filter {
        it.displayName.contains(search, true) || it.username.contains(search, true)
    }
    val filteredChats = chats.filter {
        it.otherUser.displayName.contains(search, true) ||
            it.otherUser.username.contains(search, true) ||
            it.lastMessage.contains(search, true)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().height(64.dp).padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.close)
                }
                Column(Modifier.weight(1f)) {
                    Text("الرسائل", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("@${currentUser.username}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Button(
                    onClick = { showUsers = !showUsers; search = "" },
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    Icon(if (showUsers) Icons.Rounded.Close else Icons.Rounded.Edit, null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (showUsers) "إغلاق" else "محادثة جديدة", fontSize = 12.sp)
                }
            }
        }
    ) { padding ->
        WamdaPullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = {
                if (!isRefreshing) {
                    isRefreshing = true
                    completedRefreshSnapshots = 0
                    refreshKey++
                }
            },
            modifier = Modifier.padding(padding).fillMaxSize()
        ) {
        Column(Modifier.fillMaxSize()) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                leadingIcon = { Icon(Icons.Rounded.ChatBubbleOutline, null, tint = MaterialTheme.colorScheme.primary) },
                placeholder = { Text(if (showUsers) "ابحث عن شخص لبدء محادثة" else strings.searchMessages) },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                )
            )

            if (!showUsers) {
                Text(strings.notes, modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 10.dp), fontWeight = FontWeight.Bold)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        NoteBubble(
                            name = "ملاحظتك",
                            avatarUrl = currentUser.profileImageUrl,
                            text = notes.firstOrNull { it.userId == currentUser.id }?.text.orEmpty(),
                            isOwn = true,
                            onClick = onCreateNote
                        )
                    }
                    items(notes.filter { it.userId != currentUser.id }, key = { it.userId }) { note ->
                        val notedUser = users.firstOrNull { it.id == note.userId }
                        NoteBubble(
                            name = notedUser?.username?.let { "@$it" } ?: "@${note.userId.take(8)}",
                            avatarUrl = note.avatarUrl.ifBlank { notedUser?.profileImageUrl.orEmpty() },
                            text = note.text,
                            onClick = {}
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (showUsers) {
                    items(filteredUsers, key = { it.id }) { person ->
                        InboxRow(
                            name = person.displayName.ifBlank { "@${person.username}" },
                            preview = "@${person.username}",
                            avatarUrl = person.profileImageUrl,
                            timestamp = "",
                            unreadCount = 0,
                            online = person.isOnline
                        ) { onOpenChat(person) }
                    }
                    if (filteredUsers.isEmpty()) item {
                        EmptyInboxState("لا توجد حسابات مطابقة")
                    }
                } else {
                    items(filteredChats, key = { it.chatId }) { chat ->
                        InboxRow(
                            name = chat.otherUser.displayName.ifBlank { "@${chat.otherUser.username}" },
                            preview = chat.lastMessage,
                            avatarUrl = chat.otherUser.profileImageUrl,
                            timestamp = relativeMessageTime(chat.lastTimestamp, strings.now),
                            unreadCount = chat.unreadCount,
                            online = chat.otherUser.isOnline
                        ) { onOpenChat(chat.otherUser) }
                    }
                    if (filteredChats.isEmpty()) item {
                        EmptyInboxState(strings.noConversations)
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun NoteBubble(name: String, avatarUrl: String, text: String, isOwn: Boolean = false, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(78.dp).clickable(onClick = onClick)) {
        Box(Modifier.size(72.dp), contentAlignment = Alignment.BottomEnd) {
            SubcomposeAsyncImage(
                model = avatarUrl,
                contentDescription = name,
                modifier = Modifier.align(Alignment.BottomCenter).size(58.dp).clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            if (text.isNotBlank()) {
                Surface(
                    modifier = Modifier.align(Alignment.TopCenter).widthIn(max = 78.dp),
                    shape = RoundedCornerShape(13.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f))
                ) {
                    Text(text, modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp), maxLines = 2, overflow = TextOverflow.Ellipsis, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSecondaryContainer)
                }
            }
            if (isOwn) {
                Surface(
                    Modifier.align(Alignment.BottomEnd).size(23.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.background)
                ) {
                    Box(contentAlignment = Alignment.Center) { Text("+", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Black) }
                }
            }
        }
        Spacer(Modifier.height(5.dp))
        Text(name, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun InboxRow(
    name: String,
    preview: String,
    avatarUrl: String,
    timestamp: String,
    unreadCount: Int,
    online: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
            Box {
                SubcomposeAsyncImage(model = avatarUrl, contentDescription = name, modifier = Modifier.size(52.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                if (online) Box(Modifier.align(Alignment.BottomEnd).size(13.dp).background(MaterialTheme.colorScheme.tertiary, CircleShape).padding(2.dp).background(MaterialTheme.colorScheme.surface, CircleShape))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(name, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                Text(preview, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 13.sp)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                if (timestamp.isNotBlank()) Text(timestamp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                if (unreadCount > 0) Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                    Text(unreadCount.coerceAtMost(99).toString(), modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp), color = MaterialTheme.colorScheme.onPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun EmptyInboxState(message: String) {
    Box(Modifier.fillMaxWidth().height(170.dp), contentAlignment = Alignment.Center) {
        Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun CreateNoteScreen(currentUser: User, onClose: () -> Unit) {
    val firestore = remember { FirebaseFirestore.getInstance() }
    val context = androidx.compose.ui.platform.LocalContext.current
    val strings = LocalAppStrings.current
    var noteText by remember(currentUser.id) { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var hasActiveNote by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(currentUser.id) {
        firestore.collection("notes").document(currentUser.id).get().addOnSuccessListener { doc ->
            val expiry = doc.getLong("noteExpiresAt") ?: doc.getLong("expiresAt") ?: 0L
            if (expiry > System.currentTimeMillis()) {
                noteText = doc.getString("noteText") ?: doc.getString("text").orEmpty()
                hasActiveNote = noteText.isNotBlank()
            }
        }
    }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Row(Modifier.fillMaxWidth().statusBarsPadding().height(62.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
                Text("ملاحظة جديدة", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.weight(1f))
                TextButton(
                    enabled = !saving && noteText.isNotBlank(),
                    onClick = {
                        val clean = noteText.trim()
                        if (clean.isNotBlank() && !saving) {
                            scope.launch {
                                saving = true
                                error = null
                                try {
                                    val now = System.currentTimeMillis()
                                    val expiresAt = now + 24L * 60L * 60L * 1000L
                                    firestore.collection("notes").document(currentUser.id).set(
                                        mapOf(
                                            "userId" to currentUser.id,
                                            "noteText" to clean,
                                            "text" to clean,
                                            "avatarUrl" to currentUser.profileImageUrl,
                                            "createdAt" to now,
                                            "expiresAt" to expiresAt,
                                            "noteExpiresAt" to expiresAt
                                        )
                                    ).await()
                                    Toast.makeText(context, "تم نشر الملاحظة بنجاح", Toast.LENGTH_SHORT).show()
                                    onClose()
                                } catch (exception: Exception) {
                                    error = exception.localizedMessage ?: exception.message ?: "تعذر نشر الملاحظة"
                                } finally {
                                    saving = false
                                }
                            }
                        }
                    }
                ) { Text("مشاركة", fontWeight = FontWeight.Bold) }
            }
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).imePadding().padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(34.dp))
            Box(Modifier.size(190.dp), contentAlignment = Alignment.BottomCenter) {
                Surface(Modifier.size(116.dp), shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                    SubcomposeAsyncImage(model = currentUser.profileImageUrl, contentDescription = "صورتك", modifier = Modifier.fillMaxSize().clip(CircleShape), contentScale = ContentScale.Crop)
                }
                Surface(
                    Modifier.align(Alignment.TopCenter).widthIn(max = 178.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f))
                ) {
                    Text(noteText.ifBlank { "بماذا تفكر؟" }, modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp), color = MaterialTheme.colorScheme.onSecondaryContainer, fontWeight = FontWeight.Medium)
                }
            }
            Spacer(Modifier.height(26.dp))
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it.take(60); error = null },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("اكتب ملاحظتك") },
                placeholder = { Text("شارك فكرة قصيرة مع أصدقائك…") },
                supportingText = { Text("${noteText.length}/60", modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.End) },
                singleLine = true,
                shape = RoundedCornerShape(18.dp)
            )
            if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
            if (hasActiveNote) {
                TextButton(
                    enabled = !saving,
                    onClick = {
                        if (!saving) scope.launch {
                            saving = true
                            error = null
                            try {
                                firestore.collection("notes").document(currentUser.id).delete().await()
                                Toast.makeText(context, "تم حذف الملاحظة", Toast.LENGTH_SHORT).show()
                                onClose()
                            } catch (exception: Exception) {
                                error = exception.localizedMessage ?: exception.message ?: "تعذر حذف الملاحظة"
                            } finally {
                                saving = false
                            }
                        }
                    },
                    modifier = Modifier.padding(top = 14.dp)
                ) { Text("حذف الملاحظة", color = MaterialTheme.colorScheme.error) }
            }
            if (saving) CircularProgressIndicator(Modifier.padding(top = 12.dp), strokeWidth = 2.dp)
        }
    }
}

private fun relativeMessageTime(timestamp: Long, nowText: String): String {
    if (timestamp <= 0L) return ""
    val diff = (System.currentTimeMillis() - timestamp).coerceAtLeast(0L)
    val minutes = diff / 60000
    return if (minutes < 1) nowText else if (minutes < 60) "${minutes}m" else if (minutes < 1440) "${minutes / 60}h" else "${minutes / 1440}d"
}
