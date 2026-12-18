package com.aistudio.wamdasocial.krmqvx.presentation.screens.main

import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Comment
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.aistudio.wamdasocial.krmqvx.core.localization.LocalAppStrings
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.SubcomposeAsyncImage
import com.aistudio.wamdasocial.krmqvx.core.theme.CoolBorder
import com.aistudio.wamdasocial.krmqvx.core.theme.PearlAlabaster
import com.aistudio.wamdasocial.krmqvx.core.theme.RoyalIndigo
import com.aistudio.wamdasocial.krmqvx.core.theme.SunsetCoralAmber
import com.aistudio.wamdasocial.krmqvx.domain.model.Post

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ReelsScreen(
    postViewModel: PostViewModel,
    reels: List<Post>,
    currentUserId: String,
    onComments: (Post) -> Unit,
    onCreateReel: () -> Unit
) {
    val view = LocalView.current
    SideEffect {
        val activity = view.context as? android.app.Activity
        activity?.window?.let { window ->
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = false
        }
    }
    val items = reels.filter { it.isReel && it.videoUrl.isNotBlank() }
    if (items.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(28.dp),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, CoolBorder),
                shadowElevation = 12.dp
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(84.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shadowElevation = 16.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = RoyalIndigo,
                                modifier = Modifier.size(42.dp)
                            )
                        }
                    }
                    val strings = LocalAppStrings.current
                    Text(if (LocalAppStrings.current == com.aistudio.wamdasocial.krmqvx.core.localization.ArabicAppStrings) "لا توجد ريلز بعد" else "No Reels yet", color = MaterialTheme.colorScheme.onSurface, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Surface(
                        onClick = onCreateReel,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = RoyalIndigo,
                        shadowElevation = 8.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Bolt, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            val strings = LocalAppStrings.current
                            Text(if (strings.brandArabic == "ومضة") "انشر أول ريلز لك ⚡" else "Share your first Reel ⚡", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        return
    }
    val pagerState = rememberPagerState(pageCount = { items.size })

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.scrim)) {
        VerticalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            key = { items[it].postId }
        ) { page ->
            ReelPage(
                post = items[page],
                active = page == pagerState.currentPage,
                liked = items[page].likedBy.contains(currentUserId),
                onLike = { if (!items[page].postId.startsWith("sample")) postViewModel.toggleLike(items[page].postId, currentUserId) },
                onComments = { if (!items[page].postId.startsWith("sample")) onComments(items[page]) }
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .height(3.dp)
                .background(Brush.horizontalGradient(listOf(SunsetCoralAmber, RoyalIndigo)))
        )
    }
}

@Composable
private fun ReelPage(
    post: Post,
    active: Boolean,
    liked: Boolean,
    onLike: () -> Unit,
    onComments: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    var muted by remember { mutableStateOf(false) }
    var showMuteIndicator by remember { mutableStateOf(false) }
    val exoPlayer = remember(post.postId) {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_ALL
            playWhenReady = active
            setMediaItem(MediaItem.fromUri(post.videoUrl))
            prepare()
        }
    }

    LaunchedEffect(active) {
        exoPlayer.playWhenReady = active
        if (active) exoPlayer.play() else exoPlayer.pause()
    }
    LaunchedEffect(muted) { exoPlayer.volume = if (muted) 0f else 1f }
    DisposableEffect(exoPlayer) { onDispose { exoPlayer.release() } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable {
                muted = !muted
                showMuteIndicator = true
            }
    ) {
        AndroidView(
            factory = {
                PlayerView(it).apply {
                    player = exoPlayer
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        if (showMuteIndicator) {
            LaunchedEffect(showMuteIndicator) {
                kotlinx.coroutines.delay(700)
                showMuteIndicator = false
            }
            Surface(
                modifier = Modifier.align(Alignment.Center).size(64.dp),
                shape = CircleShape,
                color = Color(0x99000000)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        if (muted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        Column(
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 18.dp, end = 96.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SubcomposeAsyncImage(
                    model = post.authorAvatarUrl,
                    contentDescription = null,
                    modifier = Modifier.size(38.dp).background(MaterialTheme.colorScheme.onPrimary, CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("\u200E@${post.authorUsername.ifBlank { "wamda" }}", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
            }
            Text(
                post.caption.ifBlank { "لحظة ومضة جديدة ⚡" },
                color = MaterialTheme.colorScheme.onPrimary,
                fontSize = 14.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }

        Column(
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 14.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ReelAction(
                icon = if (liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                label = "${post.likesCount}",
                tint = if (liked) SunsetCoralAmber else MaterialTheme.colorScheme.onPrimary,
                onClick = onLike
            )
            ReelAction(Icons.Default.Comment, "${post.commentsCount}", MaterialTheme.colorScheme.onPrimary, onComments)
            ReelAction(Icons.Default.Share, strings.share, MaterialTheme.colorScheme.onPrimary) {
                Toast.makeText(context, if (strings.brandArabic == "ومضة") "مشاركة اللحظة قريبًا" else "Moment sharing coming soon", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

@Composable
private fun ReelAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            modifier = Modifier.size(48.dp).clickable(onClick = onClick),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.scrim,
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, tint = tint)
            }
        }
        Text(label, color = MaterialTheme.colorScheme.onPrimary, fontSize = 11.sp)
    }
}
