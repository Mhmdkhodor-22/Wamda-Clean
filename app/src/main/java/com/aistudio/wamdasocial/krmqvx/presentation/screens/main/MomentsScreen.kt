package com.aistudio.wamdasocial.krmqvx.presentation.screens.main

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import com.aistudio.wamdasocial.krmqvx.core.localization.LocalAppStrings
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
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
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.aistudio.wamdasocial.krmqvx.core.components.WamdaGradientButton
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
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Icon(Icons.Default.Add, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(18.dp).fillMaxSize())
                        }
                        Surface(
                            modifier = Modifier.size(20.dp).border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
                            shape = CircleShape,
                            color = SunsetCoralAmber
                        ) {}
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(LocalAppStrings.current.addMoment, fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
                        Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.outlineVariant, MaterialTheme.colorScheme.outlineVariant))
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
    val view = LocalView.current
    SideEffect {
        val activity = view.context as? android.app.Activity
        activity?.window?.let { window ->
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }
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
            .background(MaterialTheme.colorScheme.scrim)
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
                Text("\u200E@${story.username.ifBlank { "wamda" }}", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = com.aistudio.wamdasocial.krmqvx.core.localization.LocalAppStrings.current.close, tint = MaterialTheme.colorScheme.onPrimary)
                }
            }
        }

        Surface(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 18.dp, vertical = 28.dp).height(58.dp).clickable {
                android.widget.Toast.makeText(context, if (strings.brandArabic == "ومضة") "ومضة ⚡" else "Wamda ⚡", android.widget.Toast.LENGTH_SHORT).show()
            },
            shape = RoundedCornerShape(29.dp),
            color = Color(0xCC111827),
            border = BorderStroke(1.dp, Color(0x66FFFFFF))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(LocalAppStrings.current.sendReply, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
fun CreateStoryScreen(
    storyViewModel: StoryViewModel,
    user: User,
    onClose: () -> Unit
) {
    val view = LocalView.current
    val lightStatusBar = MaterialTheme.colorScheme.background.luminance() > 0.5f
    SideEffect {
        val activity = view.context as? android.app.Activity
        activity?.window?.let { window ->
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = lightStatusBar
        }
    }
    val context = LocalContext.current
    val state by storyViewModel.uiState.collectAsState()
    val strings = com.aistudio.wamdasocial.krmqvx.core.localization.LocalAppStrings.current
    var previewUri by remember { mutableStateOf<Uri?>(null) }
    var cameraBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var cameraOutputUri by remember { mutableStateOf<Uri?>(null) }
    var selectedSticker by remember { mutableStateOf("") }
    var textDragX by remember { mutableStateOf(0f) }
    var textDragY by remember { mutableStateOf(0f) }
    var stickerDragX by remember { mutableStateOf(0f) }
    var stickerDragY by remember { mutableStateOf(0f) }
    var textAmber by remember { mutableStateOf(false) }
    var textBackground by remember { mutableStateOf(false) }
    var bytes by remember { mutableStateOf<ByteArray?>(null) }
    var compressedFile by remember { mutableStateOf<File?>(null) }
    var textOverlay by remember { mutableStateOf("") }
    var showTextOverlay by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf("original") }
    var selectedEmoji by remember { mutableStateOf("") }
    val mediaCompressor = remember { MediaCompressor() }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val textOverlayRequester = remember { BringIntoViewRequester() }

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
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val capturedUri = cameraOutputUri
        if (success && capturedUri != null) {
            previewUri = capturedUri
            cameraBitmap = null
            scope.launch {
                val file = mediaCompressor.copyRawStream(context, capturedUri)
                if (file != null) {
                    compressedFile = file
                    bytes = file.readBytes()
                    cameraBitmap = null
                } else {
                    bytes = null
                    previewUri = null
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
            storyViewModel.clearMessages()
            onClose()
        }
    }
    LaunchedEffect(state.errorMessage) {
        if (state.errorMessage != null) {
            mediaCompressor.delete(compressedFile)
            compressedFile = null
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding().navigationBarsPadding()) {
        if (previewUri != null) {
            SubcomposeAsyncImage(model = previewUri, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop, colorFilter = storyPreviewFilter(selectedFilter))
        } else if (cameraBitmap != null) {
            androidx.compose.foundation.Image(cameraBitmap!!.asImageBitmap(), null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop, colorFilter = storyPreviewFilter(selectedFilter))
        } else {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Text(strings.chooseMoment, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        onClick = { gallery.launch("image/*") },
                        modifier = Modifier.weight(1f).height(150.dp),
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Surface(modifier = Modifier.size(58.dp), shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                                Icon(Icons.Default.Add, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(16.dp))
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(strings.gallery, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(
                        onClick = {
                            val cameraDir = File(context.cacheDir, "camera").apply { mkdirs() }
                            val cameraFile = File(cameraDir, "wamda_moment_${System.currentTimeMillis()}.jpg")
                            cameraOutputUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", cameraFile)
                            cameraOutputUri?.let(camera::launch)
                        },
                        modifier = Modifier.weight(1f).height(150.dp),
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Surface(modifier = Modifier.size(58.dp), shape = CircleShape, color = MaterialTheme.colorScheme.secondary) {
                                Icon(Icons.Default.CameraAlt, null, tint = MaterialTheme.colorScheme.onSecondary, modifier = Modifier.padding(16.dp))
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(strings.camera, color = MaterialTheme.colorScheme.onSecondaryContainer, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        if (bytes != null && textOverlay.isNotBlank()) {
            Text(
                text = textOverlay,
                color = if (textAmber) Color(0xFFF59E0B) else Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Center)
                    .offset { IntOffset(textDragX.roundToInt(), textDragY.roundToInt()) }
                    .background(if (textBackground) Color(0x99000000) else Color.Transparent, RoundedCornerShape(12.dp))
                    .padding(10.dp)
                    .pointerInput(Unit) {
                        detectDragGestures { _, amount ->
                            textDragX += amount.x
                            textDragY += amount.y
                        }
                    }
            )
        }
        if (bytes != null && selectedSticker.isNotBlank()) {
            Text(
                text = selectedSticker,
                fontSize = 42.sp,
                modifier = Modifier.align(Alignment.Center)
                    .offset { IntOffset(stickerDragX.roundToInt(), stickerDragY.roundToInt()) }
                    .pointerInput(Unit) {
                        detectDragGestures { _, amount ->
                            stickerDragX += amount.x
                            stickerDragY += amount.y
                        }
                    }
            )
        }
        IconButton(onClick = {
            mediaCompressor.delete(compressedFile)
            compressedFile = null
            onClose()
        }, modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)) {
            Icon(Icons.Default.Close, null, tint = if (previewUri != null) Color.White else MaterialTheme.colorScheme.onBackground)
        }
        if (bytes != null) {
            Column(
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().imePadding().verticalScroll(rememberScrollState()).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (showTextOverlay) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = !textAmber, onClick = { textAmber = false }, label = { Text(if (strings.brandArabic != "ومضة") "White" else "أبيض") })
                        FilterChip(selected = textAmber, onClick = { textAmber = true }, label = { Text(if (strings.brandArabic != "ومضة") "Amber" else "كهرماني") })
                        FilterChip(selected = textBackground, onClick = { textBackground = !textBackground }, label = { Text(if (strings.brandArabic != "ومضة") "Background" else "خلفية") })
                    }
                    OutlinedTextField(
                        value = textOverlay,
                        onValueChange = { textOverlay = it },
                        modifier = Modifier.fillMaxWidth().bringIntoViewRequester(textOverlayRequester)
                            .onFocusEvent { if (it.isFocused) scope.launch { textOverlayRequester.bringIntoView() } },
                        label = { Text(strings.textOverlay) },
                        shape = RoundedCornerShape(16.dp)
                    )
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    listOf("Aa", "🔥", "✨", "❤️").forEach { item ->
                        Surface(
                            onClick = { if (item == "Aa") showTextOverlay = !showTextOverlay else { selectedEmoji = if (selectedEmoji == item) "" else item; selectedSticker = selectedEmoji } },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Text(item, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("original", "warm", "cool", "vivid").forEach { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text(when (filter) { "original" -> if (strings.brandArabic != "ومضة") "Original" else "أصلي"; "warm" -> if (strings.brandArabic != "ومضة") "Warm" else "دافئ"; "cool" -> if (strings.brandArabic != "ومضة") "Cool" else "بارد"; else -> if (strings.brandArabic != "ومضة") "Vivid" else "حيوي" }) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                if (state.errorMessage != null) {
                    Text(state.errorMessage!!, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                }
                WamdaGradientButton(
                    text = if (state.isPublishing) strings.loadingPosts else strings.shareMoment,
                    enabled = !state.isPublishing,
                    loading = state.isPublishing,
                    onClick = {
                        scope.launch {
                            val edited = mediaCompressor.renderStoryEdits(bytes!!, selectedFilter, textOverlay, selectedSticker, 0.5f + textDragX / context.resources.displayMetrics.widthPixels.toFloat().coerceAtLeast(1f), 0.72f + textDragY / context.resources.displayMetrics.heightPixels.toFloat().coerceAtLeast(1f), 0.5f + stickerDragX / context.resources.displayMetrics.widthPixels.toFloat().coerceAtLeast(1f), 0.48f + stickerDragY / context.resources.displayMetrics.heightPixels.toFloat().coerceAtLeast(1f), if (textAmber) android.graphics.Color.rgb(245, 158, 11) else android.graphics.Color.WHITE, textBackground)
                            if (edited != null) storyViewModel.createStory(user, edited, textOverlay = textOverlay, filter = selectedFilter)
                            else android.widget.Toast.makeText(context, if (strings.brandArabic != "ومضة") "Could not process this moment" else if (strings.brandArabic == "ومضة") "تعذرت معالجة اللحظة" else "Could not process this moment", android.widget.Toast.LENGTH_LONG).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

private fun storyPreviewFilter(filter: String): ColorFilter? {
    if (filter == "vivid") {
        return ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(1.35f) })
    }
    val values = when (filter) {
        "warm" -> floatArrayOf(
            1.08f, 0f, 0f, 0f, 8f, 0f, 1.02f, 0f, 0f, 2f,
            0f, 0f, 0.90f, 0f, -4f, 0f, 0f, 0f, 1f, 0f
        )
        "cool" -> floatArrayOf(
            0.92f, 0f, 0f, 0f, -2f, 0f, 1.00f, 0f, 0f, 1f,
            0f, 0f, 1.10f, 0f, 8f, 0f, 0f, 0f, 1f, 0f
        )
        else -> return null
    }
    return ColorFilter.colorMatrix(ColorMatrix(values))
}
