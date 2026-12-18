package com.aistudio.wamdasocial.krmqvx.presentation.screens.main

import android.widget.Toast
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aistudio.wamdasocial.krmqvx.core.components.GlassCard
import com.aistudio.wamdasocial.krmqvx.core.components.WamdaGradientButton
import com.aistudio.wamdasocial.krmqvx.core.theme.AmberGold
import com.aistudio.wamdasocial.krmqvx.core.theme.MutedSlate
import com.aistudio.wamdasocial.krmqvx.core.theme.Obsidian
import com.aistudio.wamdasocial.krmqvx.core.theme.OffWhite
import com.aistudio.wamdasocial.krmqvx.domain.model.Post
import com.aistudio.wamdasocial.krmqvx.presentation.screens.auth.AuthViewModel

private enum class MainTab { HOME, EXPLORE, CREATE, PROFILE }

@Composable
fun MainScreen(
    authViewModel: AuthViewModel,
    onLogout: () -> Unit,
    postViewModel: PostViewModel = viewModel()
) {
    val authState by authViewModel.uiState.collectAsState()
    val postState by postViewModel.uiState.collectAsState()
    val user = authState.currentUser
    var selectedTab by remember { mutableIntStateOf(MainTab.HOME.ordinal) }
    var showCreatePost by remember { mutableStateOf(false) }
    var selectedPost by remember { mutableStateOf<Post?>(null) }
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Obsidian)
            .statusBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(190.dp)
                .background(Brush.radialGradient(listOf(Color(0x297C4DFF), Color.Transparent)), CircleShape)
                .blur(34.dp)
        )

        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(42.dp),
                    shape = CircleShape,
                    color = AmberGold
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("W", color = Obsidian, fontWeight = FontWeight.Black, fontSize = 20.sp)
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text("ومضة", color = OffWhite, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = {
                    Toast.makeText(context, "الرسائل قريبًا", Toast.LENGTH_SHORT).show()
                }) {
                    Icon(Icons.Default.MailOutline, contentDescription = "الرسائل", tint = OffWhite)
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (selectedTab) {
                    MainTab.HOME.ordinal -> HomeFeed(postState.posts, postState.isLoading, postViewModel, user?.id.orEmpty()) { selectedPost = it }
                    MainTab.EXPLORE.ordinal -> PlaceholderTab("استكشف", "ميزة الاستكشاف ستكون جاهزة قريبًا")
                    MainTab.PROFILE.ordinal -> ProfileTab(
                        authViewModel = authViewModel,
                        onLogout = onLogout,
                        postCount = postState.posts.count { it.authorId == user?.id }
                    )
                    MainTab.CREATE.ordinal -> {
                        selectedTab = MainTab.HOME.ordinal
                        showCreatePost = true
                    }
                }
            }
        }

        FloatingBottomNavigation(
            selectedTab = selectedTab,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 10.dp),
            onTabSelected = { tab ->
                if (tab == MainTab.CREATE.ordinal) {
                    showCreatePost = true
                } else selectedTab = tab
            }
        )

        if (showCreatePost && user != null) {
            CreatePostScreen(postViewModel = postViewModel, user = user, onDismiss = { showCreatePost = false })
        }
        if (selectedPost != null && user != null) {
            CommentsBottomSheet(post = selectedPost!!, postViewModel = postViewModel, user = user) {
                selectedPost = null
            }
        }
    }
}

@Composable
private fun HomeFeed(
    posts: List<Post>,
    isLoading: Boolean,
    postViewModel: PostViewModel,
    currentUserId: String,
    onComments: (Post) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (isLoading) {
            item { Text("جارٍ تحميل الومضات...", modifier = Modifier.padding(16.dp), color = MutedSlate) }
        }
        if (posts.isEmpty() && !isLoading) {
            item { PlaceholderTab("لا توجد ومضات بعد", "كن أول من يشارك لحظة") }
        }
        items(posts, key = { it.postId }) { post ->
            WamdaPostCard(
                post = post,
                isLiked = post.likedBy.contains(currentUserId),
                onLike = { postViewModel.toggleLike(post.postId, currentUserId) },
                onComments = { onComments(post) }
            )
        }
        item { Spacer(modifier = Modifier.height(96.dp)) }
    }
}

@Composable
private fun PlaceholderTab(title: String, subtitle: String) {
    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        GlassCard(modifier = Modifier.fillMaxWidth(), radius = 20.dp) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(title, color = OffWhite, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = MutedSlate, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}

@Composable
private fun ProfileTab(authViewModel: AuthViewModel, onLogout: () -> Unit, postCount: Int) {
    val authState by authViewModel.uiState.collectAsState()
    val user = authState.currentUser
    Box(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp), contentAlignment = Alignment.Center) {
        GlassCard(modifier = Modifier.fillMaxWidth(), radius = 24.dp) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(modifier = Modifier.size(86.dp), shape = CircleShape, color = AmberGold) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(user?.displayName?.firstOrNull()?.toString().orEmpty(), color = Obsidian, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(user?.displayName?.ifBlank { "مستخدم ومضة" }.orEmpty(), color = OffWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("@${user?.username.orEmpty()}", color = MutedSlate)
                Spacer(modifier = Modifier.height(16.dp))
                Text("$postCount ومضة", color = AmberGold, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(16.dp))
                WamdaGradientButton(text = "تسجيل الخروج", onClick = {
                    authViewModel.logout()
                    onLogout()
                })
            }
        }
    }
}

@Composable
private fun FloatingBottomNavigation(
    selectedTab: Int,
    modifier: Modifier = Modifier,
    onTabSelected: (Int) -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(68.dp),
        shape = RoundedCornerShape(34.dp),
        color = Color(0xE6151926),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
        shadowElevation = 12.dp
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PillNavItem("الرئيسية", Icons.Default.Home, MainTab.HOME.ordinal, selectedTab, onTabSelected)
            PillNavItem("استكشف", Icons.Default.Explore, MainTab.EXPLORE.ordinal, selectedTab, onTabSelected)
            PillNavItem("إضافة", Icons.Default.Add, MainTab.CREATE.ordinal, selectedTab, onTabSelected)
            PillNavItem("حسابي", Icons.Default.Person, MainTab.PROFILE.ordinal, selectedTab, onTabSelected)
        }
    }
}

@Composable
private fun PillNavItem(
    label: String,
    icon: ImageVector,
    tab: Int,
    selectedTab: Int,
    onSelected: (Int) -> Unit
) {
    val active = selectedTab == tab
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (active) AmberGold.copy(alpha = 0.14f) else Color.Transparent)
            .padding(horizontal = 8.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconButton(onClick = { onSelected(tab) }, modifier = Modifier.size(32.dp)) {
            Icon(icon, contentDescription = label, tint = if (active) AmberGold else OffWhite)
        }
        Text(label, color = if (active) AmberGold else MutedSlate, fontSize = 10.sp)
    }
}
