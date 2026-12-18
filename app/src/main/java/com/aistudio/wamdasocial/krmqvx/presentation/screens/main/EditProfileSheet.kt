package com.aistudio.wamdasocial.krmqvx.presentation.screens.main

import androidx.compose.runtime.Composable
import com.aistudio.wamdasocial.krmqvx.domain.model.User

@Composable
fun EditProfileSheet(
    user: User,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    // The profile editor is rendered from MainScreen so it shares the active profile state.
    MainEditProfileSheet(user, onDismiss, onSave)
}
