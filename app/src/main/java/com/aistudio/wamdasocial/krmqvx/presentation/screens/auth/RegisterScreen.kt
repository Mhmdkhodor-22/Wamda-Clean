package com.aistudio.wamdasocial.krmqvx.presentation.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.wamdasocial.krmqvx.core.components.GlassCard
import com.aistudio.wamdasocial.krmqvx.core.components.WamdaGradientButton
import com.aistudio.wamdasocial.krmqvx.core.components.WamdaTextField
import com.aistudio.wamdasocial.krmqvx.core.theme.AmberGold
import com.aistudio.wamdasocial.krmqvx.core.theme.MutedSlate
import com.aistudio.wamdasocial.krmqvx.core.theme.Obsidian
import com.aistudio.wamdasocial.krmqvx.core.theme.OffWhite
import com.aistudio.wamdasocial.krmqvx.core.theme.PearlAlabaster
import com.aistudio.wamdasocial.krmqvx.core.theme.DeepCharcoalSlate
import com.aistudio.wamdasocial.krmqvx.core.theme.MutedCoolGray
import com.aistudio.wamdasocial.krmqvx.core.theme.RoyalIndigo
import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import com.aistudio.wamdasocial.krmqvx.R
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.graphics.Brush
import androidx.compose.material3.MaterialTheme
import com.aistudio.wamdasocial.krmqvx.core.localization.LocalAppStrings
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onRegisterSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val scope = rememberCoroutineScope()
    var fullName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val googleSignInClient = remember(context) {
        val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(context.getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        GoogleSignIn.getClient(context, options)
    }
    val googleLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_CANCELED) {
            viewModel.setGoogleSignInError("تم إلغاء تسجيل الدخول باستخدام Google")
        } else {
            try {
                val account = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                    .getResult(ApiException::class.java)
                val idToken = account.idToken
                if (idToken.isNullOrBlank()) {
                    viewModel.setGoogleSignInError("تعذر الحصول على بيانات تسجيل Google")
                } else {
                    viewModel.signInWithGoogle(idToken)
                }
            } catch (exception: ApiException) {
                viewModel.setGoogleSignInError(
                    "تعذر الاتصال بخدمات Google. تحقق من إعدادات التطبيق (code: ${exception.statusCode})"
                )
            }
        }
    }

    val usernameError = when {
        username.isBlank() -> null
        username.length < 3 -> "الاسم يجب أن يتكون من 3 أحرف على الأقل"
        !username.matches(Regex("^[a-z0-9._]+$")) -> "استخدم الأحرف الإنجليزية والأرقام والنقاط فقط"
        else -> null
    }
    val emailError = when {
        email.isBlank() -> null
        !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "صيغة البريد الإلكتروني غير صحيحة"
        else -> null
    }
    val passwordError = when {
        password.isBlank() -> null
        password.length < 6 -> "كلمة المرور قصيرة؛ 6 أحرف على الأقل"
        else -> null
    }
    val confirmError = when {
        confirmPassword.isBlank() -> null
        confirmPassword != password -> "كلمتا المرور غير متطابقتين"
        else -> null
    }
    val formValid = fullName.trim().isNotEmpty() &&
        username.length >= 3 &&
        usernameError == null &&
        emailError == null &&
        email.isNotEmpty() &&
        passwordError == null &&
        password.isNotEmpty() &&
        confirmError == null &&
        confirmPassword.isNotEmpty()

    LaunchedEffect(state.currentUser) {
        if (state.currentUser != null && state.isAuthChecked && formValid) {
            onRegisterSuccess()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PearlAlabaster)
            .systemBarsPadding()
            .imePadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(RoyalIndigo.copy(alpha = 0.07f), PearlAlabaster)
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "إنشاء حساب",
                color = DeepCharcoalSlate,
                fontSize = 28.sp,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Text(
                text = "ابدأ رحلتك في ومضة",
                color = MutedCoolGray,
                modifier = Modifier.padding(bottom = 18.dp)
            )

            GlassCard(modifier = Modifier.fillMaxWidth(), radius = 24.dp) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    WamdaTextField(
                        value = fullName,
                        onValueChange = {
                            fullName = it
                            viewModel.clearMessages()
                        },
                        label = "الاسم الكامل",
                        leadingIcon = Icons.Default.AccountCircle
                    )
                    WamdaTextField(
                        value = username,
                        onValueChange = {
                            username = it.lowercase().replace(" ", "")
                            viewModel.clearMessages()
                        },
                        label = "اسم المستخدم الفريد",
                        leadingIcon = Icons.Default.AlternateEmail,
                        supportingText = usernameError ?: if (username.isNotEmpty()) "اسم المستخدم متاح الشكل" else null,
                        isError = usernameError != null
                    )
                    WamdaTextField(
                        value = email,
                        onValueChange = {
                            email = it.trim()
                            viewModel.clearMessages()
                        },
                        label = "البريد الإلكتروني",
                        leadingIcon = Icons.Default.Email,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        supportingText = emailError,
                        isError = emailError != null
                    )
                    WamdaTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            viewModel.clearMessages()
                        },
                        label = "كلمة المرور",
                        leadingIcon = Icons.Default.Lock,
                        isPassword = true,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        supportingText = passwordError,
                        isError = passwordError != null,
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = null,
                                    tint = AmberGold
                                )
                            }
                        }
                    )
                    WamdaTextField(
                        value = confirmPassword,
                        onValueChange = {
                            confirmPassword = it
                            viewModel.clearMessages()
                        },
                        label = "تأكيد كلمة المرور",
                        leadingIcon = Icons.Default.Lock,
                        isPassword = true,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        supportingText = confirmError,
                        isError = confirmError != null
                    )

                    if (state.errorMessage != null) {
                        Text(state.errorMessage!!, color = Color(0xFFFF8A8A))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    WamdaGradientButton(
                        text = if (state.isLoading) "جارٍ إنشاء الحساب..." else "إنشاء حساب",
                        enabled = formValid && !state.isLoading,
                        loading = state.isLoading,
                        onClick = {
                            viewModel.register(fullName, username, email, password)
                        }
                    )
                    Surface(
                        onClick = {
                            scope.launch {
                                googleSignInClient.signOut().await()
                                googleLauncher.launch(googleSignInClient.signInIntent)
                            }
                        },
                        enabled = !state.isLoading,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("G", color = Color(0xFF4285F4), fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(LocalAppStrings.current.continueGoogle, color = MaterialTheme.colorScheme.onSurface, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                        }
                    }
                    TextButton(
                        onClick = onNavigateToLogin,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("لديك حساب بالفعل؟ تسجيل الدخول", color = RoyalIndigo)
                    }
                }
            }
        }
    }
}
