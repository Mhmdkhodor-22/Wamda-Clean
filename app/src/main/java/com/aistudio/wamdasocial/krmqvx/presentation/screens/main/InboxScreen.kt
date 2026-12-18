package com.aistudio.wamdasocial.krmqvx.presentation.screens.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.aistudio.wamdasocial.krmqvx.core.theme.CoolBorder
import com.aistudio.wamdasocial.krmqvx.core.theme.DeepCharcoalSlate
import com.aistudio.wamdasocial.krmqvx.core.theme.MutedCoolGray
import com.aistudio.wamdasocial.krmqvx.core.theme.PearlAlabaster
import com.aistudio.wamdasocial.krmqvx.core.theme.PureWhite
import com.aistudio.wamdasocial.krmqvx.core.theme.RoyalIndigo
import com.aistudio.wamdasocial.krmqvx.domain.model.User
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

private data class ChatPreview(
    val chatId: String = "",
    val otherUser: User = User(),
    val lastMessage: String = "",
    val lastTimestamp: Long = 0L
)

@Composable
fun InboxScreen(
    currentUser: User,
    onClose: () -> Unit,
    onOpenChat: (User) -> Unit
) {
    val firestore = remember { FirebaseFirestore.getInstance() }
    var chats by remember { mutableStateOf<List<ChatPreview>>(emptyList()) }
    var users by remember { mutableStateOf<List<User>>(emptyList()) }
    var showUsers by remember { mutableStateOf(false) }

    LaunchedEffect(currentUser.id) {
        firestore.collection("users").get().addOnSuccessListener { snapshot ->
            users = snapshot.documents.mapNotNull { document ->
                document.toObject(User::class.java)?.copy(id = document.id)
            }.filter { it.id != currentUser.id }
        }
        firestore.collection("chats")
            .whereArrayContains("participants", currentUser.id)
            .orderBy("lastTimestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                val previews = snapshot?.documents?.mapNotNull { document ->
                    val participants = document.get("participants") as? List<*>
                    val otherId = participants?.mapNotNull { it as? String }?.firstOrNull { it != currentUser.id }
                        ?: return@mapNotNull null
                    ChatPreview(
                        chatId = document.id,
                        lastMessage = document.getString("lastMessage").orEmpty(),
                        lastTimestamp = document.getLong("lastTimestamp") ?: 0L,
                        otherUser = User(id = otherId)
                    )
                }.orEmpty()
                chats = previews
                previews.forEach { preview ->
                    firestore.collection("users").document(preview.otherUser.id).get()
                        .addOnSuccessListener { userSnapshot ->
                            val user = userSnapshot.toObject(User::class.java)?.copy(id = preview.otherUser.id)
                            if (user != null) {
                                chats = chats.map {
                                    if (it.chatId == preview.chatId) it.copy(otherUser = user) else it
                                }
                            }
                        }
                }
            }
    }

    Box(modifier = Modifier.fillMaxSize().background(PearlAlabaster).statusBarsPadding().navigationBarsPadding()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) { Icon(Icons.Default.ArrowBack, null, tint = DeepCharcoalSlate) }
                Spacer(modifier = Modifier.width(4.dp))
                Text("قائمة المحادثات", color = DeepCharcoalSlate, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = { showUsers = !showUsers }) {
                    Icon(Icons.Default.Chat, null, tint = RoyalIndigo)
                }
            }

            if (showUsers) {
                Text("بدء محادثة جديدة", modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), color = MutedCoolGray, fontWeight = FontWeight.Bold)
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(users, key = { it.id }) { user ->
                        InboxRow(
                            name = user.displayName.ifBlank { "مستخدم ومضة" },
                            preview = "@${user.username}",
                            avatarUrl = user.profileImageUrl,
                            timestamp = "",
                            onClick = { onOpenChat(user) }
                        )
                    }
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    if (chats.isEmpty()) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().height(220.dp), contentAlignment = Alignment.Center) {
                                Text("لا توجد محادثات بعد", color = MutedCoolGray)
                            }
                        }
                    }
                    items(chats, key = { it.chatId }) { chat ->
                        InboxRow(
                            name = chat.otherUser.displayName.ifBlank { "مستخدم ومضة" },
                            preview = chat.lastMessage,
                            avatarUrl = chat.otherUser.profileImageUrl,
                            timestamp = relativeMessageTime(chat.lastTimestamp),
                            onClick = { onOpenChat(chat.otherUser) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InboxRow(
    name: String,
    preview: String,
    avatarUrl: String,
    timestamp: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, CoolBorder)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            SubcomposeAsyncImage(
                model = avatarUrl,
                contentDescription = null,
                modifier = Modifier.size(52.dp).clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(name, color = DeepCharcoalSlate, fontWeight = FontWeight.Bold)
                Text(preview, color = MutedCoolGray, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (timestamp.isNotBlank()) {
                Text(timestamp, color = MutedCoolGray, fontSize = 11.sp)
            }
        }
    }
}

private fun relativeMessageTime(timestamp: Long): String {
    if (timestamp <= 0L) return ""
    val diff = System.currentTimeMillis() - timestamp
    val minutes = TimeUnit.MILLISECONDS.toMinutes(diff)
    return when {
        minutes < 1 -> "الآن"
        minutes < 60 -> "منذ $minutes د"
        minutes < 1440 -> "منذ ${TimeUnit.MILLISECONDS.toHours(diff)} س"
        else -> "منذ ${TimeUnit.MILLISECONDS.toDays(diff)} ي"
    }
}
