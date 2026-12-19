package com.aistudio.wamdasocial.krmqvx.presentation.screens.main

import android.graphics.Bitmap
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.runtime.DisposableEffect
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.FilterChip
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.aistudio.wamdasocial.krmqvx.core.util.MediaCompressor
import com.aistudio.wamdasocial.krmqvx.domain.model.User
import kotlinx.coroutines.launch
import java.io.File
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.material3.MaterialTheme
import com.aistudio.wamdasocial.krmqvx.core.localization.LocalAppStrings
import androidx.compose.foundation.ExperimentalFoundationApi

@Composable
@OptIn(ExperimentalFoundationApi::class, UnstableApi::class)
fun CreatePostScreen(
    postViewModel: PostViewModel,
    user: User,
    onDismiss: () -> Unit,
    initialIsReel: Boolean = false
) {
    val context = LocalContext.current
    val state by postViewModel.uiState.collectAsState()
    var caption by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var cameraBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var cameraOutputUri by remember { mutableStateOf<Uri?>(null) }
    var imageBytes by remember { mutableStateOf<ByteArray?>(null) }
    var location by remember { mutableStateOf("") }
    var allowComments by remember { mutableStateOf(true) }
    var isReel by remember { mutableStateOf(initialIsReel) }
    var selectedMediaMime by remember { mutableStateOf("") }
    var mediaError by remember { mutableStateOf<String?>(null) }
    var compressedFile by remember { mutableStateOf<File?>(null) }
    var aspectWide by remember { mutableStateOf(false) }
    val mediaCompressor = remember { MediaCompressor() }
    val scope = rememberCoroutineScope()
    val strings = LocalAppStrings.current
    val captionRequester = remember { BringIntoViewRequester() }

    LaunchedEffect(state.successMessage) {
        if (state.successMessage != null) {
            mediaCompressor.delete(compressedFile)
            compressedFile = null
            postViewModel.clearMessages()
            onDismiss()
        }
    }
    LaunchedEffect(state.errorMessage) {
        if (state.errorMessage != null) {
            mediaCompressor.delete(compressedFile)
            compressedFile = null
        }
    }

    val galleryPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let {
            imageUri = it
            cameraBitmap = null
            selectedMediaMime = context.contentResolver.getType(it).orEmpty()
            mediaError = null
            imageBytes = null
            mediaCompressor.delete(compressedFile)
            compressedFile = null
            scope.launch {
                if (selectedMediaMime.startsWith("video")) {
                    val validation = mediaCompressor.validateReel(context, it)
                    if (!validation.isValid) {
                        mediaError = if (strings.brandArabic == "ومضة") validation.errorMessage else "Reels must be 60 seconds or less and under 30 MB."
                        imageUri = null
                        selectedMediaMime = ""
                        return@launch
                    }
                    imageBytes = mediaCompressor.readBytesLimited(context, it, 30L * 1024 * 1024)
                    if (imageBytes == null) {
                        mediaError = if (strings.brandArabic != "ومضة") "Video exceeds the 30 MB limit or cannot be read" else "حجم الفيديو يتجاوز 30 ميغابايت أو تعذرت قراءته"
                        imageUri = null
                        selectedMediaMime = ""
                    }
                } else {
                    val file = mediaCompressor.compressImage(context, it)
                        ?: mediaCompressor.copyRawStream(context, it)
                    if (file != null) {
                        compressedFile = file
                        imageBytes = file.readBytes()
                    } else {
                        mediaError = if (strings.brandArabic == "ومضة") "تعذر معالجة الصورة المختارة" else "Could not process the selected image"
                        imageUri = null
                    }
                }
            }
        }
    }
    val cameraPicker = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val capturedUri = cameraOutputUri
        if (success && capturedUri != null) {
            imageUri = capturedUri
            cameraBitmap = null
            selectedMediaMime = "image/jpeg"
            scope.launch {
                val file = mediaCompressor.compressImage(context, capturedUri)
                if (file != null) {
                    compressedFile = file
                    imageBytes = file.readBytes()
                } else {
                    mediaError = if (strings.brandArabic == "ومضة") "تعذر معالجة الصورة المختارة" else "Could not process the selected image"
                    imageUri = null
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text(strings.cancel, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(if (isReel) strings.reels else strings.post, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.weight(1f))
                TextButton(
                    enabled = state.isPublishing.not() && (
                        (!isReel && (caption.trim().isNotEmpty() || imageBytes != null)) ||
                            (isReel && selectedMediaMime.startsWith("video") && imageBytes != null)
                        ),
                    onClick = {
                        postViewModel.createPost(
                            caption = caption,
                            mediaBytes = imageBytes,
                            user = user,
                            location = location,
                            allowComments = allowComments,
                            isReel = isReel
                        )
                    }
                ) {
                    if (state.isPublishing) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    else Text(strings.publish, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }

            if (state.isPublishing) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Text(
                    if (strings.brandArabic == "ومضة") "جارِ ضغط ورفع الوسائط..." else "Compressing and uploading media...",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (!isReel) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    FilterChip(selected = !aspectWide, onClick = { aspectWide = false }, label = { Text("1:1") })
                    Spacer(Modifier.width(8.dp))
                    FilterChip(selected = aspectWide, onClick = { aspectWide = true }, label = { Text("4:5") })
                }
                TabRow(
                    selectedTabIndex = if (isReel) 1 else 0,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    Tab(
                        selected = !isReel,
                        onClick = {
                            isReel = false
                            if (selectedMediaMime.startsWith("video")) {
                                imageUri = null
                                imageBytes = null
                                selectedMediaMime = ""
                            }
                        },
                        text = { Text(if (strings.brandArabic != "ومضة") "Post" else "منشور") }
                    )
                    Tab(
                        selected = isReel,
                        onClick = { isReel = true },
                        text = { Text(if (strings.brandArabic != "ومضة") "Reel" else "ريلز") }
                    )
                }

                Surface(
                    modifier = Modifier.fillMaxWidth().then(if (isReel) Modifier.aspectRatio(9f / 16f) else Modifier.aspectRatio(if (aspectWide) 4f / 5f else 1f)),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    if (imageUri != null) {
                        if (selectedMediaMime.startsWith("video")) {
                            val player = remember(imageUri) {
                                ExoPlayer.Builder(context).build().apply {
                                    setMediaItem(MediaItem.fromUri(imageUri!!))
                                    prepare()
                                    playWhenReady = false
                                }
                            }
                            DisposableEffect(player) { onDispose { player.release() } }
                            AndroidView(factory = { PlayerView(it).apply { this.player = player; useController = true } }, modifier = Modifier.fillMaxSize())
                        } else {
                            SubcomposeAsyncImage(
                                model = imageUri,
                                contentDescription = if (strings.brandArabic == "ومضة") "معاينة الصورة" else "Image preview",
                                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(20.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                    } else if (cameraBitmap != null) {
                        androidx.compose.foundation.Image(
                            bitmap = cameraBitmap!!.asImageBitmap(),
                            contentDescription = if (strings.brandArabic == "ومضة") "معاينة الصورة" else "Image preview",
                            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(20.dp)),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(if (isReel) { if (strings.brandArabic != "ومضة") "Choose a video for your Reel" else "اختر فيديو للريلز" } else { if (strings.brandArabic != "ومضة") "Choose a photo or take one" else "اختر صورة أو التقط لحظة" }, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = {
                            galleryPicker.launch(
                                PickVisualMediaRequest(
                                    if (isReel) ActivityResultContracts.PickVisualMedia.VideoOnly
                                    else ActivityResultContracts.PickVisualMedia.ImageOnly
                                )
                            )
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (imageUri == null && cameraBitmap == null) strings.gallery else if (strings.brandArabic != "ومضة") "Change" else "تغيير", color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                    Surface(
                        onClick = {
                            val cameraDir = File(context.cacheDir, "camera").apply { mkdirs() }
                            val cameraFile = File(cameraDir, "wamda_post_${System.currentTimeMillis()}.jpg")
                            cameraOutputUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", cameraFile)
                            cameraOutputUri?.let(cameraPicker::launch)
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.camera, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }

                if (imageUri != null || cameraBitmap != null) {
                    TextButton(
                        onClick = {
                            imageUri = null
                            cameraBitmap = null
                            imageBytes = null
                            mediaCompressor.delete(compressedFile)
                            compressedFile = null
                        },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.removeImage, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                OutlinedTextField(
                    value = caption,
                    onValueChange = {
                        caption = it
                        postViewModel.clearMessages()
                    },
                    modifier = Modifier.fillMaxWidth().bringIntoViewRequester(captionRequester)
                        .onFocusEvent { if (it.isFocused) scope.launch { captionRequester.bringIntoView() } },
                    label = { Text(strings.captionHint) },
                    minLines = 4,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )

                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(strings.location) },
                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.allowComments, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                            Text(if (allowComments) strings.commentsEnabled else strings.commentsDisabled, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                        }
                        Switch(checked = allowComments, onCheckedChange = { allowComments = it })
                    }
                }

                if (state.errorMessage != null) {
                    Text(state.errorMessage!!, color = MaterialTheme.colorScheme.error)
                }
                if (mediaError != null) {
                    Text(mediaError!!, color = MaterialTheme.colorScheme.error)
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

