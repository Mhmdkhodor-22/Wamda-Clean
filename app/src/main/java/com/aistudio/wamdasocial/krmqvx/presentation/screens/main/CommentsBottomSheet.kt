package com.aistudio.wamdasocial.krmqvx.presentation.screens.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.material3.MaterialTheme
import com.aistudio.wamdasocial.krmqvx.core.localization.LocalAppStrings
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aistudio.wamdasocial.krmqvx.core.theme.AmberGold
import com.aistudio.wamdasocial.krmqvx.core.theme.MutedSlate
import com.aistudio.wamdasocial.krmqvx.core.theme.OffWhite
import com.aistudio.wamdasocial.krmqvx.domain.model.Post
import com.aistudio.wamdasocial.krmqvx.domain.model.User

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsBottomSheet(
    post: Post,
    postViewModel: PostViewModel,
    user: User,
    onDismiss: () -> Unit
) {
    val state by postViewModel.uiState.collectAsState()
    var commentText by remember { mutableStateOf("") }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(post.postId) {
        postViewModel.observeComments(post.postId)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.72f)
                .imePadding()
                .padding(horizontal = 16.dp)
        ) {
            Text(LocalAppStrings.current.comments, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            LazyColumn(
                modifier = Modifier.weight(1f).padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (state.comments.isEmpty()) {
                    item { Text("كن أول من يترك تعليقًا", color = MutedSlate) }
                }
                items(state.comments, key = { it.commentId }) { comment ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(comment.authorName.ifBlank { "مستخدم ومضة" }, color = AmberGold, fontWeight = FontWeight.SemiBold)
                        Text(comment.text, color = OffWhite)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = commentText,
                    onValueChange = { commentText = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("اكتب تعليقًا") },
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true
                )
                TextButton(onClick = {
                    postViewModel.addComment(post.postId, commentText, user)
                    commentText = ""
                }) {
                    Text("إرسال", color = AmberGold)
                }
            }
        }
    }
}
