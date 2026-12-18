package com.aistudio.wamdasocial.krmqvx.presentation.screens.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.material3.MaterialTheme
import com.aistudio.wamdasocial.krmqvx.core.localization.LocalAppStrings
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.aistudio.wamdasocial.krmqvx.core.theme.CoolBorder
import com.aistudio.wamdasocial.krmqvx.core.theme.DeepCharcoalSlate
import com.aistudio.wamdasocial.krmqvx.core.theme.MutedCoolGray
import com.aistudio.wamdasocial.krmqvx.core.theme.PearlAlabaster
import com.aistudio.wamdasocial.krmqvx.core.theme.PureWhite
import com.aistudio.wamdasocial.krmqvx.core.theme.RoyalIndigo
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
    var query by remember { mutableStateOf("") }
    var users by remember { mutableStateOf<List<User>>(emptyList()) }

    LaunchedEffect(Unit) {
        FirebaseFirestore.getInstance().collection("users").addSnapshotListener { snapshot, _ ->
            users = snapshot?.documents?.mapNotNull { document ->
                document.toObject(User::class.java)?.copy(id = document.id)
            }.orEmpty()
        }
    }

    val filteredUsers = users.filter {
        it.id != currentUserId &&
            (it.displayName.contains(query, ignoreCase = true) ||
                it.username.contains(query.trimStart('@'), ignoreCase = true))
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text(LocalAppStrings.current.searchUsers) },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = RoyalIndigo) },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                )
            )
        }
        if (query.isNotBlank() && filteredUsers.isNotEmpty()) {
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredUsers, key = { it.id }) { user ->
                        Surface(
                            onClick = { onOpenProfile(user.id) },
                            modifier = Modifier.width(170.dp).height(84.dp),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SubcomposeAsyncImage(
                                    model = user.profileImageUrl,
                                    contentDescription = null,
                                    modifier = Modifier.size(48.dp).clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(user.displayName.ifBlank { "@${user.username}" }, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                                    Text("@${user.username}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }
        items(posts.filter { it.imageUrl.isNotBlank() }.ifEmpty { posts }, key = { it.postId }) { post ->
            WamdaPostCard(
                post = post,
                isLiked = post.likedBy.contains(currentUserId),
                onLike = { postViewModel.toggleLike(post.postId, currentUserId) },
                onComments = { onComments(post) },
                onAuthorClick = onOpenProfile
            )
        }
        if (posts.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(LocalAppStrings.current.noPosts, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
