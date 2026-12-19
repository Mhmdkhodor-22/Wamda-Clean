package com.aistudio.wamdasocial.krmqvx.presentation.screens.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items as rowItems
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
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
import coil.compose.SubcomposeAsyncImage
import com.aistudio.wamdasocial.krmqvx.core.localization.LocalAppStrings
import com.aistudio.wamdasocial.krmqvx.domain.model.Post
import com.aistudio.wamdasocial.krmqvx.domain.model.User
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun ExploreScreen(
    posts: List<Post>,
    currentUserId: String,
    postViewModel: PostViewModel,
    onOpenProfile: (String) -> Unit,
    onComments: (Post) -> Unit
) {
    val strings = LocalAppStrings.current
    var query by remember { mutableStateOf("") }
    var users by remember { mutableStateOf<List<User>>(emptyList()) }

    DisposableEffect(Unit) {
        val registration = FirebaseFirestore.getInstance().collection("users")
            .addSnapshotListener { snapshot, _ ->
                users = snapshot?.documents.orEmpty().mapNotNull { doc ->
                    doc.toObject(User::class.java)?.copy(id = doc.id)
                }
            }
        onDispose { registration.remove() }
    }

    val filteredUsers = remember(users, query, currentUserId) {
        if (query.isBlank()) emptyList() else users.filter {
            it.id != currentUserId &&
                (it.displayName.contains(query, true) || it.username.contains(query.trimStart('@'), true))
        }
    }
    val orderedPosts = remember(posts) {
        posts.filter { it.imageUrl.isNotBlank() || it.videoUrl.isNotBlank() }
            .sortedByDescending { it.createdAt }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp),
            placeholder = { Text(strings.searchUsers) },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = MaterialTheme.colorScheme.primary) },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
            )
        )

        if (query.isNotBlank() && filteredUsers.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems(filteredUsers, key = { it.id }) { user ->
                    Surface(
                        onClick = { onOpenProfile(user.id) },
                        modifier = Modifier.width(170.dp).height(76.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            SubcomposeAsyncImage(
                                model = user.profileImageUrl,
                                contentDescription = null,
                                modifier = Modifier.size(44.dp).clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text(user.displayName.ifBlank { "@${user.username}" }, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("@${user.username}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, maxLines = 1)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        if (orderedPosts.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(strings.noPosts, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 2.dp, end = 2.dp, top = 2.dp, bottom = 100.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                items(orderedPosts, key = { it.postId }) { post ->
                    Box(
                        modifier = Modifier.fillMaxWidth().aspectRatio(0.82f)
                            .clip(RoundedCornerShape(5.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { onComments(post) }
                    ) {
                        SubcomposeAsyncImage(
                            model = post.imageUrl.ifBlank { post.videoUrl },
                            contentDescription = post.caption,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        if (post.isReel || post.videoUrl.isNotBlank()) {
                            Surface(
                                modifier = Modifier.align(Alignment.TopEnd).padding(5.dp).size(25.dp),
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.65f)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = strings.reels, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(17.dp))
                                }
                            }
                        }
                        if (post.caption.isNotBlank()) {
                            Box(
                                Modifier.align(Alignment.BottomStart).fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.45f)).padding(horizontal = 5.dp, vertical = 4.dp)
                            ) {
                                Text(post.caption, color = MaterialTheme.colorScheme.onPrimary, fontSize = 10.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }
}
