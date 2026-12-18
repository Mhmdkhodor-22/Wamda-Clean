package com.aistudio.wamdasocial.krmqvx.presentation.screens.main

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.aistudio.wamdasocial.krmqvx.core.components.WamdaGradientButton
import com.aistudio.wamdasocial.krmqvx.core.theme.CoolBorder
import com.aistudio.wamdasocial.krmqvx.core.theme.PearlAlabaster
import com.aistudio.wamdasocial.krmqvx.core.theme.PureWhite
import com.aistudio.wamdasocial.krmqvx.core.theme.RoyalIndigo
import com.aistudio.wamdasocial.krmqvx.core.theme.SunsetCoralAmber
import com.aistudio.wamdasocial.krmqvx.core.theme.DeepCharcoalSlate
import com.aistudio.wamdasocial.krmqvx.core.util.MediaCompressor
import com.aistudio.wamdasocial.krmqvx.domain.model.Story
import com.aistudio.wamdasocial.krmqvx.domain.model.User
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun MomentsStrip(
    stories: List<Story>,
    currentUserId: String,
    onAdd: () -> Unit,
    onOpen: (List<Story>, Int) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        shape = RoundedCornerShape(22.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, CoolBorder),
        shadowElevation = 2.dp
    ) {
        LazyRow(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Column(
                    modifier = Modifier.width(66.dp).clickable(onClick = onAdd),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        Surface(
                            modifier = Modifier.size(58.dp),
                            shape = RoundedCornerShape(18.dp),
                            color = PearlAlabaster,
                            border = BorderStroke(1.dp, CoolBorder)
                        ) {
                            Icon(Icons.Default.Add, null, tint = RoyalIndigo, modifier = Modifier.padding(18.dp).fillMaxSize())
                        }
                        Surface(
                            modifier = Modifier.size(20.dp).border(2.dp, PureWhite, CircleShape),
                            shape = CircleShape,
                            color = SunsetCoralAmber
                        ) {}
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    Text("أضف لحظة", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            items(stories, key = { it.id }) { story ->
                val index = stories.indexOf(story)
                val viewed = story.viewersList.contains(currentUserId)
                Column(
                    modifier = Modifier.width(66.dp).clickable { onOpen(stories, index) },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val ring = if (viewed) {
                        Brush.horizontalGradient(listOf(CoolBorder, CoolBorder))
                    } else {
                        Brush.horizontalGradient(listOf(RoyalIndigo, SunsetCoralAmber))
                    }
                    Box(
                        modifier = Modifier.size(60.dp).border(3.dp, ring, CircleShape).padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        SubcomposeAsyncImage(
                            model = story.userAvatarUrl.ifBlank { story.mediaUrl },
                            contentDescription = story.username,
                            modifier = Modifier.fillMaxSize().clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    Text("\u200E@${story.username.ifBlank { "wamda" }}", fontSize = 10.sp, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun StoryViewerScreen(
    stories: List<Story>,
    initialIndex: Int,
    currentUserId: String,
    storyViewModel: StoryViewModel,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    var index by remember(initialIndex) { mutableIntStateOf(initialIndex) }
    var paused by remember { mutableStateOf(false) }
    val story = stories.getOrNull(index) ?: return

    LaunchedEffect(story.id) { storyViewModel.markViewed(story, currentUserId) }
    LaunchedEffect(index, paused) {
        if (!paused) {
            delay(6_000)
            if (index < stories.lastIndex) index++ else onClose()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .statusBarsPadding()
            .pointerInput(index) {
                detectTapGestures(
                    onLongPress = { paused = true },
                    onPress = {
                        tryAwaitRelease()
                        paused = false
                    },
                    onTap = { offset ->
                        if (offset.x < size.width / 3f) {
                            if (index > 0) index-- else onClose()
                        } else if (offset.x > size.width * 2f / 3f) {
                            if (index < stories.lastIndex) index++ else onClose()
                        }
                    }
                )
            }
    ) {
        SubcomposeAsyncImage(
            model = story.mediaUrl,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                stories.forEachIndexed { storyIndex, _ ->
                    Box(
                        modifier = Modifier.weight(1f).height(3.dp).clip(CircleShape).background(
                            if (storyIndex <= index) Brush.horizontalGradient(listOf(SunsetCoralAmber, RoyalIndigo)) else Brush.horizontalGradient(listOf(Color(0x55FFFFFF), Color(0x55FFFFFF)))
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SubcomposeAsyncImage(
                    model = story.userAvatarUrl,
                    contentDescription = null,
                    modifier = Modifier.size(38.dp).clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("\u200E@${story.username.ifBlank { "wamda" }}", color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = "إغلاق", tint = Color.White)
                }
            }
        }

        Surface(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 18.dp, vertical = 28.dp).height(58.dp).clickable {
                android.widget.Toast.makeText(context, "ومضة ⚡", android.widget.Toast.LENGTH_SHORT).show()
            },
            shape = RoundedCornerShape(29.dp),
            color = Color(0xCC111827),
            border = BorderStroke(1.dp, Color(0x66FFFFFF))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("أرسل رداً أو ومضة ⚡", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun CreateStoryScreen(
    storyViewModel: StoryViewModel,
    user: User,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val state by storyViewModel.uiState.collectAsState()
    var previewUri by remember { mutableStateOf<Uri?>(null) }
    var cameraBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var bytes by remember { mutableStateOf<ByteArray?>(null) }
    var compressedFile by remember { mutableStateOf<File?>(null) }
    val mediaCompressor = remember { MediaCompressor() }
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            previewUri = it
            cameraBitmap = null
            mediaCompressor.delete(compressedFile)
            compressedFile = null
            scope.launch {
                val file = mediaCompressor.compressImage(context, it)
                if (file != null) {
                    compressedFile = file
                    bytes = file.readBytes()
                } else {
                    bytes = null
                    previewUri = null
                }
            }
        }
    }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        bitmap?.let {
            previewUri = null
            cameraBitmap = it
            scope.launch {
                val file = mediaCompressor.compressBitmap(context, it)
                if (file != null) {
                    compressedFile = file
                    bytes = file.readBytes()
                } else {
                    bytes = null
                    cameraBitmap = null
                }
            }
        }
    }

    LaunchedEffect(state.isPublishing) {
        if (!state.isPublishing && bytes != null && state.errorMessage == null) {
            // Keep preview open until repository success; publish button closes explicitly.
        }
    }
    LaunchedEffect(state.successMessage) {
        if (state.successMessage != null) {
            mediaCompressor.delete(compressedFile)
            compressedFile = null
            onClose()
        }
    }
    LaunchedEffect(state.errorMessage) {
        if (state.errorMessage != null) {
            mediaCompressor.delete(compressedFile)
            compressedFile = null
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black).statusBarsPadding()) {
        if (previewUri != null) {
            SubcomposeAsyncImage(model = previewUri, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else if (cameraBitmap != null) {
            androidx.compose.foundation.Image(cameraBitmap!!.asImageBitmap(), null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Text("اختر لحظة جديدة", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        onClick = { gallery.launch("image/*") },
                        modifier = Modifier.weight(1f).height(150.dp),
                        shape = RoundedCornerShape(24.dp),
                        color = PureWhite
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Surface(modifier = Modifier.size(58.dp), shape = CircleShape, color = Color(0xFFEEF2FF)) {
                                Icon(Icons.Default.Add, null, tint = RoyalIndigo, modifier = Modifier.padding(16.dp))
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("اختيار من المعرض", color = DeepCharcoalSlate, fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(
                        onClick = { camera.launch(null) },
                        modifier = Modifier.weight(1f).height(150.dp),
                        shape = RoundedCornerShape(24.dp),
                        color = SunsetCoralAmber
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Surface(modifier = Modifier.size(58.dp), shape = CircleShape, color = Color(0x33FFFFFF)) {
                                Icon(Icons.Default.CameraAlt, null, tint = PureWhite, modifier = Modifier.padding(16.dp))
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("التقاط بالكاميرا", color = PureWhite, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        IconButton(onClick = {
            mediaCompressor.delete(compressedFile)
            compressedFile = null
            onClose()
        }, modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)) {
            Icon(Icons.Default.Close, null, tint = Color.White)
        }
        if (bytes != null) {
            WamdaGradientButton(
                text = if (state.isPublishing) "جارِ ضغط ورفع الوسائط..." else "نشر اللحظة",
                enabled = !state.isPublishing,
                loading = state.isPublishing,
                onClick = {
                    storyViewModel.createStory(user, bytes!!)
                },
                modifier = Modifier.align(Alignment.BottomCenter).padding(18.dp)
            )
        }
    }
}
