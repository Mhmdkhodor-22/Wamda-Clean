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
import androidx.activity.compose.BackHandler
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Comment
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.media3.common.util.UnstableApi
import androidx.compose.ui.platform.LocalContext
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
import com.aistudio.wamdasocial.krmqvx.core.components.WamdaPullToRefreshBox
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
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
    var selectedPost by remember { mutableStateOf<Post?>(null) }
    var isRefreshing by remember { mutableStateOf(false) }
    var refreshKey by remember { mutableIntStateOf(0) }
    var completedRefreshes by remember { mutableIntStateOf(0) }

    LaunchedEffect(isRefreshing) {
        if (isRefreshing) {
            delay(5_000)
            isRefreshing = false
        }
    }

    DisposableEffect(refreshKey) {
        val activeRefreshKey = refreshKey
        val registration = FirebaseFirestore.getInstance().collection("users")
            .addSnapshotListener { snapshot, _ ->
                users = snapshot?.documents.orEmpty().mapNotNull { doc ->
                    doc.toObject(User::class.java)?.copy(id = doc.id)
                }
                if (isRefreshing && activeRefreshKey == refreshKey) {
                    completedRefreshes++
                    if (completedRefreshes >= 1) isRefreshing = false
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
    BackHandler(enabled = selectedPost != null) { selectedPost = null }

    val orderedPosts = remember(posts) {
        posts.filter { it.imageUrl.isNotBlank() || it.videoUrl.isNotBlank() }
            .sortedByDescending { it.createdAt }
    }

    WamdaPullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = {
            if (!isRefreshing) {
                isRefreshing = true
                completedRefreshes = 0
                refreshKey++
                postViewModel.refresh {
                    completedRefreshes++
                    if (completedRefreshes >= 2) isRefreshing = false
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    ) {
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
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
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(strings.noPosts, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(start = 2.dp, end = 2.dp, top = 2.dp, bottom = 100.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                items(orderedPosts, key = { it.postId }) { post ->
                    Box(
                        modifier = Modifier.fillMaxWidth().aspectRatio(0.82f)
                            .clip(RoundedCornerShape(5.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { selectedPost = post }
                    ) {
                        SubcomposeAsyncImage(
                            model = post.imageUrl.ifBlank { post.videoUrl },
                            contentDescription = post.caption,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        if (post.imageUrl.isBlank() && post.videoUrl.isNotBlank()) {
                            Box(Modifier.align(Alignment.Center).size(52.dp).clip(CircleShape).background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.55f)), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.PlayArrow, contentDescription = strings.reels, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(34.dp))
                            }
                        }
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
    selectedPost?.let { post ->
        ExplorePostDetail(post = post, onClose = { selectedPost = null }, onComments = {
            selectedPost = null
            onComments(post)
        })
    }
    }
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun ExplorePostDetail(post: Post, onClose: () -> Unit, onComments: () -> Unit) {
    val context = LocalContext.current
    val player = remember(post.postId) {
        if (post.videoUrl.isBlank()) null else ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(post.videoUrl))
            prepare()
            playWhenReady = true
        }
    }
    DisposableEffect(player) { onDispose { player?.release() } }
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().height(58.dp).padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = LocalAppStrings.current.close) }
                Column(Modifier.weight(1f)) {
                    Text(post.authorName.ifBlank { "@${post.authorUsername}" }, fontWeight = FontWeight.Bold)
                    if (post.location.isNotBlank()) Text(post.location, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onComments) { Icon(Icons.Default.Comment, contentDescription = LocalAppStrings.current.comments) }
            }
            if (player != null) {
                AndroidView(
                    factory = { PlayerView(it).apply { this.player = player; useController = true } },
                    modifier = Modifier.fillMaxWidth().weight(1f)
                )
            } else {
                SubcomposeAsyncImage(
                    model = post.imageUrl,
                    contentDescription = post.caption,
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentScale = ContentScale.Fit
                )
            }
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text(post.caption, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(6.dp))
                Text("${post.likesCount} ${LocalAppStrings.current.like}", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}
