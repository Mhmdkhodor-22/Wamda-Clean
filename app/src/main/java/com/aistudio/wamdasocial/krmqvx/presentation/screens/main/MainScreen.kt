package com.aistudio.wamdasocial.krmqvx.presentation.screens.main

import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import com.aistudio.wamdasocial.krmqvx.core.components.WamdaPullToRefreshBox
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
import kotlinx.coroutines.delay
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import com.aistudio.wamdasocial.krmqvx.R
import com.aistudio.wamdasocial.krmqvx.core.preferences.WamdaPreferences
import com.aistudio.wamdasocial.krmqvx.core.localization.LocalAppStrings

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
    val profileUser by profileViewModel.user.collectAsState()
    val profileImageError by profileViewModel.profileImageError.collectAsState()
    val user = profileUser ?: authState.currentUser
    var selectedTab by remember { mutableIntStateOf(MainTab.HOME.ordinal) }
    var showCreatePost by remember { mutableStateOf(false) }
    var createPostInitialIsReel by remember { mutableStateOf(false) }
    var selectedPost by remember { mutableStateOf<Post?>(null) }
    var openStories by remember { mutableStateOf<List<com.aistudio.wamdasocial.krmqvx.domain.model.Story>?>(null) }
    var initialStoryIndex by remember { mutableIntStateOf(0) }
    var showCreateStory by remember { mutableStateOf(false) }
    var showInbox by remember { mutableStateOf(false) }
    var showCreateNote by remember { mutableStateOf(false) }
    var showEditProfile by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showAccountSwitcher by remember { mutableStateOf(false) }
    var showNotifications by remember { mutableStateOf(false) }
    var selectedUserId by remember { mutableStateOf<String?>(null) }
    var selectedChatUser by remember { mutableStateOf<User?>(null) }
    val context = LocalContext.current
    LaunchedEffect(profileImageError) {
        profileImageError?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            profileViewModel.clearProfileImageError()
        }
    }
    DisposableEffect(user?.id, user?.activityStatus) {
        val uid = user?.id.orEmpty()
        val userRef = if (uid.isBlank()) null else com.google.firebase.firestore.FirebaseFirestore.getInstance().collection("users").document(uid)
        userRef?.set(
            mapOf(
                "isOnline" to (user?.activityStatus != false),
                "lastSeenAt" to System.currentTimeMillis()
            ),
            com.google.firebase.firestore.SetOptions.merge()
        )
        onDispose {
            userRef?.set(
                mapOf("isOnline" to false, "lastSeenAt" to System.currentTimeMillis()),
                com.google.firebase.firestore.SetOptions.merge()
            )
        }
    }
    val storyState by storyViewModel.uiState.collectAsState()
    val showFullScreenRoute =
        showCreatePost ||
            showCreateStory ||
            openStories != null ||
            showInbox ||
            showCreateNote ||
            showEditProfile ||
            showSettings ||
            showAccountSwitcher ||
            showNotifications ||
            selectedChatUser != null ||
            selectedUserId != null

    // These screens are local overlays inside MainScreen, so they need an explicit
    // system-back handler instead of allowing Android to finish the Activity.
    BackHandler(enabled = showFullScreenRoute || selectedTab != MainTab.HOME.ordinal) {
        when {
            selectedChatUser != null -> selectedChatUser = null
            selectedUserId != null -> selectedUserId = null
            showNotifications -> showNotifications = false
            showAccountSwitcher -> showAccountSwitcher = false
            showSettings -> showSettings = false
            showEditProfile -> showEditProfile = false
            showCreateNote -> showCreateNote = false
            showInbox -> showInbox = false
            selectedPost != null -> selectedPost = null
            openStories != null -> openStories = null
            showCreateStory -> showCreateStory = false
            showCreatePost -> {
                showCreatePost = false
                createPostInitialIsReel = false
            }
            selectedTab != MainTab.HOME.ordinal -> selectedTab = MainTab.HOME.ordinal
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (selectedTab == MainTab.HOME.ordinal) {
                val isArabic = LocalLayoutDirection.current == LayoutDirection.Rtl
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier,
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier.size(34.dp),
                                shape = CircleShape,
                                color = AmberGold
                            ) {
                                Box(
                                    modifier = Modifier.background(Brush.radialGradient(listOf(PureWhite, AmberGold, RoyalIndigo))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Bolt, null, tint = PureWhite, modifier = Modifier.size(18.dp))
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (isArabic) LocalAppStrings.current.brandArabic else LocalAppStrings.current.brandEnglish,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Surface(
                        onClick = { showInbox = true },
                        modifier = Modifier.size(44.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = LocalAppStrings.current.messages, tint = MaterialTheme.colorScheme.primary)
                            Box(Modifier.align(Alignment.TopEnd).padding(6.dp).size(7.dp).background(MaterialTheme.colorScheme.secondary, CircleShape))
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        onClick = { showNotifications = true },
                        modifier = Modifier.size(44.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Bolt, contentDescription = LocalAppStrings.current.notifications, tint = MaterialTheme.colorScheme.primary)
                            Box(Modifier.align(Alignment.TopEnd).padding(6.dp).size(7.dp).background(MaterialTheme.colorScheme.secondary, CircleShape))
                        }
                    }
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (selectedTab) {
                    MainTab.HOME.ordinal -> HomeFeed(
                        posts = postState.posts,
                        isLoading = postState.isLoading,
                        postViewModel = postViewModel,
                        storyViewModel = storyViewModel,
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
                        postViewModel = postViewModel,
                        onLogout = onLogout,
                        onInbox = { showInbox = true },
                        onEditProfile = { showEditProfile = true },
                        onSettings = { showSettings = true },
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

        if (!showFullScreenRoute) {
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
        }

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
                onOpenChat = { chatUser -> selectedChatUser = chatUser },
                onCreateNote = { showCreateNote = true }
            )
        }
        if (showCreateNote && user != null) {
            CreateNoteScreen(currentUser = user, onClose = { showCreateNote = false })
        }
        if (showEditProfile && user != null) {
            EditProfileScreen(
                user = user,
                onCancel = { showEditProfile = false },
                onSave = { displayName, username, bio, specialty, website, contact ->
                    profileViewModel.updateProfile(displayName, username, bio, specialty, website, contact)
                },
                onAvatarSelected = { bytes -> profileViewModel.updateProfileImage(bytes) }
            )
        }
        if (showSettings) {
            SettingsScreen(
                user = user,
                onClose = { showSettings = false },
                onAccountSwitcher = {
                    showSettings = false
                    showAccountSwitcher = true
                },
                onChangePassword = {},
                onSignOut = {
                    showSettings = false
                    authViewModel.logout()
                    onLogout()
                },
                onPreferencesChanged = { privateAccount, activityStatus, notifications ->
                    profileViewModel.updatePreferences(privateAccount, activityStatus, notifications)
                }
            )
        }
        if (showAccountSwitcher) {
            AccountSwitcherScreen(
                currentUser = user,
                onClose = { showAccountSwitcher = false },
                onAddOrSwitchAccount = {
                    showAccountSwitcher = false
                    authViewModel.logout()
                    onLogout()
                }
            )
        }
        if (showNotifications && user != null) {
            NotificationsScreen(
                userId = user.id,
                onClose = { showNotifications = false }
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
    storyViewModel: StoryViewModel,
    currentUserId: String,
    stories: List<com.aistudio.wamdasocial.krmqvx.domain.model.Story>,
    onAddStory: () -> Unit,
    onOpenStory: (List<com.aistudio.wamdasocial.krmqvx.domain.model.Story>, Int) -> Unit,
    onComments: (Post) -> Unit,
    onOpenProfile: (String) -> Unit
) {
    var isRefreshing by remember { mutableStateOf(false) }
    var completedRefreshes by remember { mutableIntStateOf(0) }
    LaunchedEffect(isRefreshing) {
        if (isRefreshing) {
            delay(5_000)
            isRefreshing = false
        }
    }
    WamdaPullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = {
            if (!isRefreshing) {
                isRefreshing = true
                completedRefreshes = 0
                val onListenerUpdated = {
                    completedRefreshes++
                    if (completedRefreshes >= 2) isRefreshing = false
                }
                postViewModel.refresh(onListenerUpdated)
                storyViewModel.refresh(onListenerUpdated)
            }
        },
        modifier = Modifier.fillMaxSize()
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
            item { Text(LocalAppStrings.current.loadingPosts, modifier = Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        if (posts.isEmpty() && !isLoading) {
            item { PlaceholderTab(LocalAppStrings.current.noPosts, "") }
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
}

@Composable
private fun PlaceholderTab(title: String, subtitle: String) {
    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(title, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                if (subtitle.isNotBlank()) {
                    Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileTab(
    authViewModel: AuthViewModel,
    profileViewModel: ProfileViewModel,
    postViewModel: PostViewModel,
    onLogout: () -> Unit,
    onInbox: () -> Unit,
    onEditProfile: () -> Unit,
    onSettings: () -> Unit,
    posts: List<Post>,
    postCount: Int
) {
    val resolvedUser by profileViewModel.user.collectAsState()
    val authState by authViewModel.uiState.collectAsState()
    val user = resolvedUser ?: authState.currentUser
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val strings = LocalAppStrings.current
    val mediaCompressor = remember { MediaCompressor() }
    var avatarCompressedFile by remember { mutableStateOf<java.io.File?>(null) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var followers by remember { mutableIntStateOf(0) }
    var following by remember { mutableIntStateOf(0) }
    var isRefreshing by remember { mutableStateOf(false) }
    var completedRefreshes by remember { mutableIntStateOf(0) }
    var refreshVersion by remember { mutableIntStateOf(0) }

    LaunchedEffect(isRefreshing) {
        if (isRefreshing) {
            delay(6_000)
            isRefreshing = false
        }
    }

    LaunchedEffect(user?.id, refreshVersion) {
        val uid = user?.id.orEmpty()
        if (uid.isNotBlank()) {
            val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()
            firestore.collection("users").document(uid)
                .get(com.google.firebase.firestore.Source.SERVER)
                .addOnSuccessListener { snapshot ->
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
                    Toast.makeText(context, strings.profileImageError, Toast.LENGTH_SHORT).show()
                    return@launch
                }
                avatarCompressedFile = file
                try {
                    profileViewModel.updateProfileImage(file.readBytes())
                } catch (exception: Exception) {
                    Toast.makeText(
                        context,
                        exception.localizedMessage ?: strings.profileImageError,
                        Toast.LENGTH_LONG
                    ).show()
                } finally {
                    mediaCompressor.delete(file)
                    avatarCompressedFile = null
                }
            }
        }
    }
    val userPosts = posts.filter { it.authorId == user?.id }

    WamdaPullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = {
            if (!isRefreshing) {
                isRefreshing = true
                completedRefreshes = 0
                refreshVersion++
                val onListenerUpdated = {
                    completedRefreshes++
                    if (completedRefreshes >= 2) isRefreshing = false
                }
                profileViewModel.refresh(user?.id.orEmpty(), onListenerUpdated)
                postViewModel.refresh(onListenerUpdated)
            }
        },
        modifier = Modifier.fillMaxSize()
    ) {
    Box(modifier = Modifier.fillMaxSize()) {
        androidx.compose.foundation.lazy.LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 96.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "\u200E@${user?.username.orEmpty()}",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(onClick = onInbox) {
                            Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = LocalAppStrings.current.inbox, tint = MaterialTheme.colorScheme.onBackground)
                        }
                        IconButton(onClick = onSettings) {
                            Icon(Icons.Default.Settings, contentDescription = LocalAppStrings.current.settings, tint = MaterialTheme.colorScheme.onBackground)
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                        ProfileAvatar(
                            imageUrl = user?.profileImageUrl.orEmpty(),
                            displayName = user?.displayName.orEmpty(),
                            username = user?.username.orEmpty(),
                            onClick = { avatarPicker.launch("image/*") }
                        )
                        Spacer(modifier = Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(user?.displayName?.ifBlank { "@${user?.username}" }.orEmpty(), color = MaterialTheme.colorScheme.onBackground, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    if (!user?.bio.orEmpty().isBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(user?.bio.orEmpty(), color = MaterialTheme.colorScheme.onBackground)
                    }
                    if (!user?.specialty.orEmpty().isBlank()) {
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(user?.specialty.orEmpty(), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
                    }
                    if (!user?.website.orEmpty().isBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(user?.website.orEmpty(), color = MaterialTheme.colorScheme.secondary, fontSize = 13.sp)
                    }
                    if (!user?.contactNumber.orEmpty().isBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(user?.contactNumber.orEmpty(), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        onClick = onEditProfile,
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, RoyalIndigo)
                    ) {
                        Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Edit, null, tint = RoyalIndigo)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(LocalAppStrings.current.editProfile, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(modifier = Modifier.padding(vertical = 14.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                            ProfileStat(postCount, LocalAppStrings.current.posts)
                            ProfileStat(followers, LocalAppStrings.current.followers)
                            ProfileStat(following, LocalAppStrings.current.following)
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        ProfileTabButton(LocalAppStrings.current.posts, selectedTab == 0, Icons.Default.GridView) { selectedTab = 0 }
                        ProfileTabButton(LocalAppStrings.current.reels, selectedTab == 1, Icons.Default.Movie) { selectedTab = 1 }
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
    }
}

@Composable
private fun SettingsMenuRow(
    icon: ImageVector,
    title: String,
    tint: Color = DeepCharcoalSlate,
    trailing: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    Surface(
        onClick = onClick ?: {},
        enabled = onClick != null || trailing != null,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(58.dp).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = tint)
            Spacer(modifier = Modifier.width(12.dp))
            Text(title, color = tint, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.weight(1f))
            trailing?.invoke()
        }
    }
}

@Composable
fun ProfileStat(value: Int, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value.toString(), color = MaterialTheme.colorScheme.onSurface, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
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
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
    ) {
        Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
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
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(LocalAppStrings.current.editProfile, color = MaterialTheme.colorScheme.onSurface, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = displayName, onValueChange = { displayName = it }, modifier = Modifier.fillMaxWidth(), label = { Text(LocalAppStrings.current.displayName) }, singleLine = true)
                OutlinedTextField(value = username, onValueChange = { username = it }, modifier = Modifier.fillMaxWidth(), label = { Text(LocalAppStrings.current.username) }, singleLine = true)
                OutlinedTextField(value = bio, onValueChange = { bio = it }, modifier = Modifier.fillMaxWidth(), label = { Text(LocalAppStrings.current.bio) }, minLines = 3)
                Row(modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = onDismiss) { Text(LocalAppStrings.current.cancel, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(onClick = { onSave(displayName, username, bio) }) { Text(LocalAppStrings.current.save, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) }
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
        ?: 'و'
    Box(modifier = Modifier.size(94.dp)) {
        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .size(86.dp),
            shape = CircleShape,
            color = AmberGold,
            shadowElevation = 12.dp,
            onClick = onClick
        ) {
            if (imageUrl.isBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(listOf(SunsetCoralAmber, RoyalIndigo))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                }
            } else {
                SubcomposeAsyncImage(
                    model = imageUrl,
                    contentDescription = "صورة الحساب",
                    modifier = Modifier.padding(3.dp).clip(CircleShape),
                    contentScale = ContentScale.Crop,
                    error = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(listOf(SunsetCoralAmber, RoyalIndigo))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(initial.toString(), color = MaterialTheme.colorScheme.onPrimary, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }
        }
        Surface(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(30.dp)
                .clip(CircleShape),
            shape = CircleShape,
            color = RoyalIndigo,
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.surface),
            shadowElevation = 6.dp,
            onClick = onClick
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Default.CameraAlt,
                    contentDescription = "تغيير صورة الملف الشخصي",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(16.dp)
                )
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
            .height(64.dp),
        shape = RoundedCornerShape(34.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(0.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val strings = LocalAppStrings.current
            PillNavItem(strings.home, Icons.Default.Home, MainTab.HOME.ordinal, selectedTab, onTabSelected)
            PillNavItem(strings.explore, Icons.Default.Explore, MainTab.EXPLORE.ordinal, selectedTab, onTabSelected)
            PillNavItem(strings.create, Icons.Default.Add, MainTab.CREATE.ordinal, selectedTab, onTabSelected)
            PillNavItem(strings.reels, Icons.Default.VideoLibrary, MainTab.REELS.ordinal, selectedTab, onTabSelected)
            PillNavItem(strings.profile, Icons.Default.Person, MainTab.PROFILE.ordinal, selectedTab, onTabSelected)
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
                Icon(Icons.Default.Add, contentDescription = label, tint = MaterialTheme.colorScheme.onPrimary)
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
