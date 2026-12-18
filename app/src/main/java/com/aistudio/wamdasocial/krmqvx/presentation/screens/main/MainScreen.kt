package com.aistudio.wamdasocial.krmqvx.presentation.screens.main

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Movie
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.SubcomposeAsyncImage
import com.aistudio.wamdasocial.krmqvx.core.components.GlassCard
import com.aistudio.wamdasocial.krmqvx.core.components.WamdaGradientButton
import com.aistudio.wamdasocial.krmqvx.core.theme.AmberGold
import com.aistudio.wamdasocial.krmqvx.core.theme.MutedSlate
import com.aistudio.wamdasocial.krmqvx.core.theme.Obsidian
import com.aistudio.wamdasocial.krmqvx.core.theme.OffWhite
import com.aistudio.wamdasocial.krmqvx.core.theme.PearlAlabaster
import com.aistudio.wamdasocial.krmqvx.core.theme.PureWhite
import com.aistudio.wamdasocial.krmqvx.core.theme.CoolBorder
import com.aistudio.wamdasocial.krmqvx.core.theme.DeepCharcoalSlate
import com.aistudio.wamdasocial.krmqvx.core.theme.MutedCoolGray
import com.aistudio.wamdasocial.krmqvx.core.theme.RoyalIndigo
import com.aistudio.wamdasocial.krmqvx.core.theme.IndigoContainer
import com.aistudio.wamdasocial.krmqvx.core.theme.SunsetCoralAmber
import com.aistudio.wamdasocial.krmqvx.core.util.MediaCompressor
import com.aistudio.wamdasocial.krmqvx.domain.model.Post
import com.aistudio.wamdasocial.krmqvx.domain.model.User
import com.aistudio.wamdasocial.krmqvx.presentation.screens.auth.AuthViewModel
import kotlinx.coroutines.launch

private enum class MainTab { HOME, EXPLORE, CREATE, REELS, PROFILE }

@Composable
fun MainScreen(
    authViewModel: AuthViewModel,
    onLogout: () -> Unit,
    postViewModel: PostViewModel = viewModel(),
    profileViewModel: ProfileViewModel = viewModel(),
    storyViewModel: StoryViewModel = viewModel()
) {
    val authState by authViewModel.uiState.collectAsState()
    val postState by postViewModel.uiState.collectAsState()
    val user = authState.currentUser
    var selectedTab by remember { mutableIntStateOf(MainTab.HOME.ordinal) }
    var showCreatePost by remember { mutableStateOf(false) }
    var createPostInitialIsReel by remember { mutableStateOf(false) }
    var selectedPost by remember { mutableStateOf<Post?>(null) }
    var openStories by remember { mutableStateOf<List<com.aistudio.wamdasocial.krmqvx.domain.model.Story>?>(null) }
    var initialStoryIndex by remember { mutableIntStateOf(0) }
    var showCreateStory by remember { mutableStateOf(false) }
    var showInbox by remember { mutableStateOf(false) }
    var selectedUserId by remember { mutableStateOf<String?>(null) }
    var selectedChatUser by remember { mutableStateOf<User?>(null) }
    val context = LocalContext.current
    val storyState by storyViewModel.uiState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PearlAlabaster)
            .statusBarsPadding()
    ) {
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
                Text("ومضة", color = DeepCharcoalSlate, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = {
                    showInbox = true
                }) {
                    Icon(Icons.Default.MailOutline, contentDescription = "الرسائل", tint = DeepCharcoalSlate)
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (selectedTab) {
                    MainTab.HOME.ordinal -> HomeFeed(
                        posts = postState.posts,
                        isLoading = postState.isLoading,
                        postViewModel = postViewModel,
                        currentUserId = user?.id.orEmpty(),
                        stories = storyState.stories,
                        onAddStory = { showCreateStory = true },
                        onOpenStory = { stories, index ->
                            openStories = stories
                            initialStoryIndex = index
                        },
                        onComments = { selectedPost = it },
                        onOpenProfile = { selectedUserId = it }
                    )
                    MainTab.REELS.ordinal -> ReelsScreen(
                        postViewModel = postViewModel,
                        reels = postState.posts,
                        currentUserId = user?.id.orEmpty(),
                        onComments = { selectedPost = it },
                        onCreateReel = {
                            createPostInitialIsReel = true
                            showCreatePost = true
                        }
                    )
                    MainTab.EXPLORE.ordinal -> ExploreScreen(
                        posts = postState.posts,
                        currentUserId = user?.id.orEmpty(),
                        postViewModel = postViewModel,
                        onOpenProfile = { selectedUserId = it },
                        onComments = { selectedPost = it }
                    )
                    MainTab.PROFILE.ordinal -> ProfileTab(
                        authViewModel = authViewModel,
                        profileViewModel = profileViewModel,
                        onLogout = onLogout,
                        posts = postState.posts,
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
                .padding(horizontal = 20.dp, vertical = 12.dp),
            onTabSelected = { tab ->
                if (tab == MainTab.CREATE.ordinal) {
                    createPostInitialIsReel = false
                    showCreatePost = true
                } else selectedTab = tab
            }
        )

        if (showCreatePost && user != null) {
            CreatePostScreen(
                postViewModel = postViewModel,
                user = user,
                initialIsReel = createPostInitialIsReel,
                onDismiss = {
                    showCreatePost = false
                    createPostInitialIsReel = false
                }
            )
        }
        if (showCreateStory && user != null) {
            CreateStoryScreen(
                storyViewModel = storyViewModel,
                user = user,
                onClose = { showCreateStory = false }
            )
        }
        if (openStories != null && user != null) {
            StoryViewerScreen(
                stories = openStories!!,
                initialIndex = initialStoryIndex,
                currentUserId = user.id,
                storyViewModel = storyViewModel,
                onClose = { openStories = null }
            )
        }
        if (selectedPost != null && user != null) {
            CommentsBottomSheet(post = selectedPost!!, postViewModel = postViewModel, user = user) {
                selectedPost = null
            }
        }
        if (showInbox && user != null) {
            InboxScreen(
                currentUser = user,
                onClose = { showInbox = false },
                onOpenChat = { chatUser -> selectedChatUser = chatUser }
            )
        }
        if (selectedChatUser != null && user != null) {
            ChatScreen(
                currentUser = user,
                otherUser = selectedChatUser!!,
                onClose = { selectedChatUser = null }
            )
        }
        if (selectedUserId != null && user != null) {
            UserProfileScreen(
                userId = selectedUserId!!,
                currentUser = user,
                posts = postState.posts,
                onClose = { selectedUserId = null },
                onMessage = { selectedChatUser = it }
            )
        }
    }
}

@Composable
private fun HomeFeed(
    posts: List<Post>,
    isLoading: Boolean,
    postViewModel: PostViewModel,
    currentUserId: String,
    stories: List<com.aistudio.wamdasocial.krmqvx.domain.model.Story>,
    onAddStory: () -> Unit,
    onOpenStory: (List<com.aistudio.wamdasocial.krmqvx.domain.model.Story>, Int) -> Unit,
    onComments: (Post) -> Unit,
    onOpenProfile: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            MomentsStrip(
                stories = stories,
                currentUserId = currentUserId,
                onAdd = onAddStory,
                onOpen = onOpenStory
            )
        }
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
                onComments = { onComments(post) },
                onAuthorClick = onOpenProfile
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
                Text(title, color = DeepCharcoalSlate, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = MutedCoolGray, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}

@Composable
private fun ProfileTab(
    authViewModel: AuthViewModel,
    profileViewModel: ProfileViewModel,
    onLogout: () -> Unit,
    posts: List<Post>,
    postCount: Int
) {
    val resolvedUser by profileViewModel.user.collectAsState()
    val authState by authViewModel.uiState.collectAsState()
    val user = resolvedUser ?: authState.currentUser
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val mediaCompressor = remember { MediaCompressor() }
    var avatarCompressedFile by remember { mutableStateOf<java.io.File?>(null) }
    var showEdit by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var followers by remember { mutableIntStateOf(0) }
    var following by remember { mutableIntStateOf(0) }

    LaunchedEffect(user?.id) {
        val uid = user?.id.orEmpty()
        if (uid.isNotBlank()) {
            val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()
            firestore.collection("users").document(uid).get().addOnSuccessListener { snapshot ->
                followers = (snapshot.get("followers") as? List<*>)?.size ?: 0
                following = (snapshot.get("following") as? List<*>)?.size ?: 0
            }
        }
    }

    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { selectedUri ->
            scope.launch {
                val file = mediaCompressor.compressImage(context, selectedUri)
                if (file == null) {
                    Toast.makeText(context, "تعذر معالجة صورة الحساب", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                avatarCompressedFile = file
                val bytes = file.readBytes()
                profileViewModel.updateProfileImage(bytes)
                mediaCompressor.delete(file)
                avatarCompressedFile = null
            }
        }
    }
    val userPosts = posts.filter { it.authorId == user?.id }

    Box(modifier = Modifier.fillMaxSize()) {
        androidx.compose.foundation.lazy.LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 96.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                        ProfileAvatar(
                            imageUrl = user?.profileImageUrl.orEmpty(),
                            displayName = user?.displayName.orEmpty(),
                            username = user?.username.orEmpty(),
                            onClick = { avatarPicker.launch("image/*") }
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(onClick = {
                            authViewModel.logout()
                            onLogout()
                        }) {
                            Icon(Icons.Default.Settings, contentDescription = "الإعدادات وتسجيل الخروج", tint = DeepCharcoalSlate)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(user?.displayName?.ifBlank { "مستخدم ومضة" }.orEmpty(), color = DeepCharcoalSlate, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("\u200E@${user?.username.orEmpty()}", color = MutedCoolGray)
                    if (!user?.bio.orEmpty().isBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(user?.bio.orEmpty(), color = DeepCharcoalSlate)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        onClick = { showEdit = true },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, RoyalIndigo)
                    ) {
                        Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Edit, null, tint = RoyalIndigo)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("تعديل الملف الشخصي", color = RoyalIndigo, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, CoolBorder)
                    ) {
                        Row(modifier = Modifier.padding(vertical = 14.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                            ProfileStat(postCount, "المنشورات")
                            ProfileStat(followers, "المتابعون")
                            ProfileStat(following, "يتابع")
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        ProfileTabButton("المنشورات", selectedTab == 0, Icons.Default.GridView) { selectedTab = 0 }
                        ProfileTabButton("الريلز", selectedTab == 1, Icons.Default.Movie) { selectedTab = 1 }
                    }
                }
            }
            item {
                val gridItems = userPosts.filter { if (selectedTab == 1) it.isReel else !it.isReel }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.height(((gridItems.size + 2) / 3 * 132).dp.coerceAtLeast(132.dp)),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp)
                ) {
                    items(gridItems, key = { it.postId }) { post ->
                        val media = post.imageUrl.ifBlank { post.videoUrl }
                        SubcomposeAsyncImage(
                            model = media,
                            contentDescription = null,
                            modifier = Modifier.height(128.dp).clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }
        }
    }

    if (showEdit && user != null) {
        MainEditProfileSheet(
            user = user,
            onDismiss = { showEdit = false },
            onSave = { displayName, username, bio ->
                profileViewModel.updateProfile(displayName, username, bio)
                showEdit = false
            }
        )
    }
}

@Composable
fun ProfileStat(value: Int, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value.toString(), color = DeepCharcoalSlate, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(label, color = MutedCoolGray, fontSize = 12.sp)
    }
}

@Composable
private fun RowScope.ProfileTabButton(
    label: String,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.weight(1f).height(48.dp),
        color = if (selected) IndigoContainer else PureWhite
    ) {
        Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = if (selected) RoyalIndigo else MutedCoolGray, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, color = if (selected) RoyalIndigo else MutedCoolGray, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
        }
    }
}

@Composable
fun MainEditProfileSheet(
    user: User,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var displayName by remember { mutableStateOf(user.displayName) }
    var username by remember { mutableStateOf(user.username) }
    var bio by remember { mutableStateOf(user.bio) }
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = PureWhite) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("تعديل الملف الشخصي", color = DeepCharcoalSlate, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = displayName, onValueChange = { displayName = it }, modifier = Modifier.fillMaxWidth(), label = { Text("الاسم الظاهر") }, singleLine = true)
                OutlinedTextField(value = username, onValueChange = { username = it }, modifier = Modifier.fillMaxWidth(), label = { Text("@اسم المستخدم") }, singleLine = true)
                OutlinedTextField(value = bio, onValueChange = { bio = it }, modifier = Modifier.fillMaxWidth(), label = { Text("نبذة عني") }, minLines = 3)
                Row(modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = onDismiss) { Text("إلغاء", color = MutedCoolGray) }
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(onClick = { onSave(displayName, username, bio) }) { Text("حفظ", color = RoyalIndigo, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
private fun ProfileAvatar(
    imageUrl: String,
    displayName: String,
    username: String,
    onClick: () -> Unit
) {
    val initial = displayName.trim().firstOrNull()
        ?: username.trim().firstOrNull()
        ?: 'W'
    Surface(
        modifier = Modifier.size(86.dp),
        shape = CircleShape,
        color = AmberGold,
        shadowElevation = 12.dp,
        onClick = onClick
    ) {
        if (imageUrl.isBlank()) {
            Box(contentAlignment = Alignment.Center) {
                Text(initial.uppercase(), color = Color(0xFF0B0D14), fontSize = 32.sp, fontWeight = FontWeight.Black)
            }
        } else {
            SubcomposeAsyncImage(
                model = imageUrl,
                contentDescription = "صورة الحساب",
                modifier = Modifier.padding(3.dp).clip(CircleShape),
                contentScale = ContentScale.Crop,
                error = {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(initial.uppercase(), color = Color(0xFF0B0D14), fontSize = 32.sp, fontWeight = FontWeight.Black)
                    }
                }
            )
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
            .height(64.dp),
        shape = RoundedCornerShape(34.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, CoolBorder),
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(0.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PillNavItem("الرئيسية", Icons.Default.Home, MainTab.HOME.ordinal, selectedTab, onTabSelected)
            PillNavItem("استكشف", Icons.Default.Explore, MainTab.EXPLORE.ordinal, selectedTab, onTabSelected)
            PillNavItem("إضافة", Icons.Default.Add, MainTab.CREATE.ordinal, selectedTab, onTabSelected)
            PillNavItem("الريلز", Icons.Default.VideoLibrary, MainTab.REELS.ordinal, selectedTab, onTabSelected)
            PillNavItem("حسابي", Icons.Default.Person, MainTab.PROFILE.ordinal, selectedTab, onTabSelected)
        }
    }
}

@Composable
private fun RowScope.PillNavItem(
    label: String,
    icon: ImageVector,
    tab: Int,
    selectedTab: Int,
    onSelected: (Int) -> Unit
) {
    val active = selectedTab == tab
    val scale by animateFloatAsState(if (active) 1.12f else 1f, label = "navScale")
    val iconColor by animateColorAsState(
        if (active) RoyalIndigo else MutedCoolGray,
        label = "navColor"
    )

    if (tab == MainTab.CREATE.ordinal) {
        Column(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            IconButton(
                onClick = { onSelected(tab) },
                modifier = Modifier
                    .size(44.dp)
                    .scale(scale)
                    .background(
                        Brush.horizontalGradient(listOf(RoyalIndigo, SunsetCoralAmber)),
                        CircleShape
                    )
            ) {
                Icon(Icons.Default.Add, contentDescription = label, tint = Color.White)
            }
        }
    } else {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.weight(1f).fillMaxHeight(),
            verticalArrangement = Arrangement.Center
        ) {
            IconButton(onClick = { onSelected(tab) }, modifier = Modifier.size(44.dp).scale(scale)) {
                Icon(icon, contentDescription = label, tint = iconColor)
            }
            Text(label, color = iconColor, fontSize = 10.sp)
        }
    }
}
