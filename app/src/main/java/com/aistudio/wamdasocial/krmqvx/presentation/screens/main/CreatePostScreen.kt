package com.aistudio.wamdasocial.krmqvx.presentation.screens.main

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.aistudio.wamdasocial.krmqvx.core.components.WamdaGradientButton
import com.aistudio.wamdasocial.krmqvx.core.theme.AmberGold
import com.aistudio.wamdasocial.krmqvx.core.theme.OffWhite
import com.aistudio.wamdasocial.krmqvx.domain.model.User

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostScreen(
    postViewModel: PostViewModel,
    user: User,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val state by postViewModel.uiState.collectAsState()
    var caption by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var imageBytes by remember { mutableStateOf<ByteArray?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(state.successMessage) {
        if (state.successMessage != null) {
            postViewModel.clearMessages()
            onDismiss()
        }
    }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            imageUri = it
            imageBytes = runCatching {
                context.contentResolver.openInputStream(it)?.use { stream -> stream.readBytes() }
            }.getOrNull()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF151926)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            Text("إضافة ومضة", color = OffWhite, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = { imagePicker.launch("image/*") }) {
                Text(if (imageUri == null) "اختيار صورة" else "تغيير الصورة", color = AmberGold)
            }

            imageUri?.let { uri ->
                SubcomposeAsyncImage(
                    model = uri,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it; postViewModel.clearMessages() },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("اكتب الومضة") },
                minLines = 3,
                shape = RoundedCornerShape(16.dp)
            )

            if (state.errorMessage != null) {
                Text(state.errorMessage!!, color = Color(0xFFFF8A8A), modifier = Modifier.padding(top = 8.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))
            WamdaGradientButton(
                text = if (state.isPublishing) "جارٍ النشر..." else "نشر الومضة",
                enabled = state.isPublishing.not() && (caption.trim().isNotEmpty() || imageBytes != null),
                onClick = { postViewModel.createPost(caption, imageBytes, user) }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
