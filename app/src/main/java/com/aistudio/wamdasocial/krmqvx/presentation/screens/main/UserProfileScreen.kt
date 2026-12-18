package com.aistudio.wamdasocial.krmqvx.presentation.screens.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import com.aistudio.wamdasocial.krmqvx.core.localization.LocalAppStrings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun UserProfileScreen(
    userId: String,
    currentUser: User,
    posts: List<Post>,
    onClose: () -> Unit,
    onMessage: (User) -> Unit
) {
    val firestore = remember { FirebaseFirestore.getInstance() }
    var user by remember { mutableStateOf(User(id = userId)) }
    var following by remember { mutableStateOf(false) }
    var followers by remember { mutableIntStateOf(0) }
    var followingCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(userId) {
        firestore.collection("users").document(userId).addSnapshotListener { snapshot, _ ->
            snapshot?.toObject(User::class.java)?.copy(id = snapshot.id)?.let { loaded ->
                user = loaded
                val followerList = snapshot.get("followers") as? List<*>
                val followingList = snapshot.get("following") as? List<*>
                followers = followerList?.size ?: 0
                followingCount = followingList?.size ?: 0
                following = followerList?.contains(currentUser.id) == true
            }
        }
    }

    fun toggleFollow() {
        val targetRef = firestore.collection("users").document(userId)
        val ownRef = firestore.collection("users").document(currentUser.id)
        if (following) {
            targetRef.update("followers", FieldValue.arrayRemove(currentUser.id))
            ownRef.update("following", FieldValue.arrayRemove(userId))
        } else {
            targetRef.update("followers", FieldValue.arrayUnion(currentUser.id))
            ownRef.update("following", FieldValue.arrayUnion(userId))
        }
    }

    val userPosts = posts.filter { it.authorId == userId }

    Box(modifier = Modifier.fillMaxSize().background(PearlAlabaster).statusBarsPadding().navigationBarsPadding()) {
        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 96.dp)) {
            item {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onClose) { Icon(Icons.Default.ArrowBack, null, tint = MaterialTheme.colorScheme.onBackground) }
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp), horizontalAlignment = Alignment.Start) {
                    SubcomposeAsyncImage(
                        model = user.profileImageUrl,
                        contentDescription = null,
                        modifier = Modifier.size(96.dp).clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    val strings = LocalAppStrings.current
                    Text(user.displayName.ifBlank { "@${user.username}" }, color = MaterialTheme.colorScheme.onBackground, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("@${user.username}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (user.bio.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(user.bio, color = MaterialTheme.colorScheme.onBackground)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(modifier = Modifier.padding(vertical = 14.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                            ProfileStat(userPosts.size, strings.posts)
                            ProfileStat(followers, strings.followers)
                            ProfileStat(followingCount, strings.following)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            onClick = ::toggleFollow,
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = if (following) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                            border = if (following) BorderStroke(1.dp, RoyalIndigo) else null
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(if (following) strings.following else strings.followers, color = if (following) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                        Surface(
                            onClick = { onMessage(user) },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.ChatBubbleOutline, null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.messages, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            item {
                Spacer(modifier = Modifier.height(14.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.height(((userPosts.size + 2) / 3 * 132).dp.coerceAtLeast(132.dp)),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    items(userPosts, key = { it.postId }) { post ->
                        SubcomposeAsyncImage(
                            model = post.imageUrl.ifBlank { post.videoUrl },
                            contentDescription = null,
                            modifier = Modifier.height(128.dp).clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }
        }
    }
}
