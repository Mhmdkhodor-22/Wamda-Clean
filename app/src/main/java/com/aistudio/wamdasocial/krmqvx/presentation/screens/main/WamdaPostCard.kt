package com.aistudio.wamdasocial.krmqvx.presentation.screens.main

import android.content.Intent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.aistudio.wamdasocial.krmqvx.core.theme.AmberGold
import com.aistudio.wamdasocial.krmqvx.core.theme.MutedSlate
import com.aistudio.wamdasocial.krmqvx.core.theme.OffWhite
import com.aistudio.wamdasocial.krmqvx.domain.model.Post
import com.aistudio.wamdasocial.krmqvx.core.theme.PureWhite
import com.aistudio.wamdasocial.krmqvx.core.theme.CoolBorder
import com.aistudio.wamdasocial.krmqvx.core.theme.DeepCharcoalSlate
import com.aistudio.wamdasocial.krmqvx.core.theme.MutedCoolGray
import com.aistudio.wamdasocial.krmqvx.core.theme.RoyalIndigo
import com.aistudio.wamdasocial.krmqvx.core.theme.SunsetCoralAmber

@Composable
fun WamdaPostCard(
    post: Post,
    isLiked: Boolean,
    onLike: () -> Unit,
    onComments: () -> Unit,
    onAuthorClick: (String) -> Unit = {}
) {
    val context = LocalContext.current
    var bookmarked by remember(post.postId) { mutableStateOf(false) }
    val likeScale by animateFloatAsState(if (isLiked) 1.18f else 1f, label = "likeScale")

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, CoolBorder),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier, verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.clickable { onAuthorClick(post.authorId) }) { Avatar(post) }
                Column(modifier = Modifier.weight(1f).padding(start = 10.dp)) {
                    Text(
                        post.authorName.ifBlank { "مستخدم ومضة" },
                        modifier = Modifier.clickable { onAuthorClick(post.authorId) },
                        color = DeepCharcoalSlate,
                        fontWeight = FontWeight.Bold
                    )
                    Text("\u200E@${post.authorUsername.ifBlank { "wamda" }} · ${relativeArabicTime(post.createdAt)}", color = MutedCoolGray, fontSize = 12.sp)
                }
            }

            if (post.caption.isNotBlank()) {
                Text(post.caption, modifier = Modifier.padding(top = 12.dp), color = DeepCharcoalSlate, lineHeight = 21.sp)
            }

            if (post.imageUrl.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                SubcomposeAsyncImage(
                    model = post.imageUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop,
                    loading = {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF202638), Color(0xFF151926), Color(0xFF202638))
                                    )
                                )
                        )
                    }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onLike, modifier = Modifier.scale(likeScale)) {
                    Icon(
                        imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "إعجاب",
                        tint = if (isLiked) SunsetCoralAmber else DeepCharcoalSlate
                    )
                }
                Text(post.likesCount.toString(), color = DeepCharcoalSlate)

                IconButton(onClick = onComments) {
                    Icon(Icons.Default.ChatBubbleOutline, contentDescription = "تعليقات", tint = DeepCharcoalSlate)
                }
                Text(post.commentsCount.toString(), color = DeepCharcoalSlate)

                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = {
                    val share = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, post.caption.ifBlank { "ومضة" })
                    }
                    context.startActivity(Intent.createChooser(share, "مشاركة الومضة"))
                }) {
                    Icon(Icons.Default.Share, contentDescription = "مشاركة", tint = DeepCharcoalSlate)
                }
                IconButton(onClick = { bookmarked = !bookmarked }) {
                    Icon(
                        imageVector = if (bookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "حفظ",
                        tint = if (bookmarked) RoyalIndigo else DeepCharcoalSlate
                    )
                }
            }
        }
    }
}

@Composable
private fun Avatar(post: Post) {
    Surface(
        modifier = Modifier.size(44.dp),
        shape = CircleShape,
        color = AmberGold,
        border = BorderStroke(1.dp, AmberGold)
    ) {
        if (post.authorAvatarUrl.isBlank()) {
            Box(contentAlignment = Alignment.Center) {
                Text(post.authorName.firstOrNull()?.toString().orEmpty(), color = Color(0xFF11131A), fontWeight = FontWeight.Bold)
            }
        } else {
            SubcomposeAsyncImage(
                model = post.authorAvatarUrl,
                contentDescription = null,
                modifier = Modifier.padding(2.dp).clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        }
    }
}

private fun relativeArabicTime(createdAt: Long): String {
    if (createdAt <= 0L) return "الآن"
    val minutes = ((System.currentTimeMillis() - createdAt).coerceAtLeast(0L) / 60_000L)
    return when {
        minutes < 1 -> "الآن"
        minutes < 60 -> "منذ $minutes دقيقة"
        minutes < 1_440 -> "منذ ${minutes / 60} ساعة"
        minutes < 43_200 -> "منذ ${minutes / 1_440} يوم"
        else -> "منذ ${minutes / 43_200} شهر"
    }
}
