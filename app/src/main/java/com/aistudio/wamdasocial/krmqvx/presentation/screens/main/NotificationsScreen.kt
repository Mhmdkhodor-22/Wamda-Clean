package com.aistudio.wamdasocial.krmqvx.presentation.screens.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aistudio.wamdasocial.krmqvx.core.localization.LocalAppStrings
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

private data class AppNotification(
    val id: String = "",
    val title: String = "",
    val message: String = "",
    val createdAt: Long = 0L
)

@Composable
fun NotificationsScreen(userId: String, onClose: () -> Unit) {
    val strings = LocalAppStrings.current
    var notifications by remember { mutableStateOf<List<AppNotification>>(emptyList()) }

    LaunchedEffect(userId) {
        FirebaseFirestore.getInstance().collection("notifications")
            .whereEqualTo("userId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                notifications = snapshot?.documents?.map {
                    AppNotification(
                        id = it.id,
                        title = it.getString("title").orEmpty(),
                        message = it.getString("message").orEmpty(),
                        createdAt = it.getLong("createdAt") ?: 0L
                    )
                }.orEmpty()
            }
    }

    Scaffold(
        topBar = {
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().height(64.dp).padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) { Icon(Icons.Default.ArrowBack, contentDescription = strings.close) }
                Spacer(Modifier.width(8.dp))
                Text(strings.notifications, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (notifications.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth().height(220.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(Modifier.size(64.dp), shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                                Icon(Icons.Rounded.NotificationsNone, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(18.dp))
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(strings.noNotifications, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            items(notifications, key = { it.id }) { notification ->
                Surface(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(notification.title.ifBlank { strings.notifications }, fontWeight = FontWeight.Bold)
                        if (notification.message.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(notification.message, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
