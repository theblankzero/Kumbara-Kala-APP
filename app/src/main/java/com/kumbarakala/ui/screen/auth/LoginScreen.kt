package com.kumbarakala.ui.screen.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.kumbarakala.ui.components.ClayTextField
import com.kumbarakala.ui.components.GradientButton
import com.kumbarakala.ui.theme.ClayOrange
import com.kumbarakala.ui.theme.CreamWhite
import com.kumbarakala.ui.theme.EarthBrown
import com.kumbarakala.ui.theme.ErrorRed
import com.kumbarakala.ui.theme.SandBeige
import com.kumbarakala.ui.theme.SoftTerracotta
import com.kumbarakala.ui.theme.Terracotta
import com.kumbarakala.ui.theme.WarmAmber

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var passwordVisible by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onLoginSuccess()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(CreamWhite, SandBeige, WarmAmber.copy(alpha = 0.3f))
                )
            )
    ) {
        // Decorative top wave
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
        ) {
            val w = size.width
            val h = size.height
            val wavePath = Path().apply {
                moveTo(0f, 0f)
                lineTo(0f, h * 0.7f)
                cubicTo(w * 0.25f, h * 1.0f, w * 0.75f, h * 0.4f, w, h * 0.75f)
                lineTo(w, 0f)
                close()
            }
            drawPath(
                path = wavePath,
                brush = Brush.verticalGradient(
                    colors = listOf(EarthBrown, Terracotta)
                ),
                style = Fill
            )
            // Subtle pattern dots
            for (i in 0..8) {
                for (j in 0..3) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.08f),
                        radius = 4f,
                        center = Offset(w * (i / 8f), h * (j / 4f) * 0.6f)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            // Logo
            Canvas(modifier = Modifier.size(72.dp)) {
                val cx = size.width / 2
                val cy = size.height / 2
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(SandBeige, CreamWhite)
                    ),
                    radius = size.width / 2,
                    center = Offset(cx, cy)
                )
                val potPath = Path().apply {
                    moveTo(cx - 12f, cy - 15f)
                    cubicTo(cx - 22f, cy, cx - 20f, cy + 18f, cx - 10f, cy + 22f)
                    lineTo(cx + 10f, cy + 22f)
                    cubicTo(cx + 20f, cy + 18f, cx + 22f, cy, cx + 12f, cy - 15f)
                    close()
                }
                drawPath(potPath, color = Terracotta, style = Fill)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Kumbara-Kala",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = Color.Red
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Welcome text
            Text(
                text = if (uiState.isLoginMode) "Welcome Back, Artisan" else "Join the Artisan Community",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = EarthBrown,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (uiState.isLoginMode) "Sign in to continue your journey"
                else "Create your artisan profile",
                fontSize = 14.sp,
                color = ClayOrange.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Form
            Column(
                modifier = Modifier.animateContentSize(
                    animationSpec = tween(300, easing = FastOutSlowInEasing)
                )
            ) {
                // Registration-only fields
                AnimatedVisibility(
                    visible = !uiState.isLoginMode,
                    enter = fadeIn() + slideInVertically(),
                    exit = fadeOut() + slideOutVertically()
                ) {
                    Column {
                        ClayTextField(
                            value = uiState.name,
                            onValueChange = viewModel::updateName,
                            label = "Artisan Name",
                            placeholder = "Enter your name"
                        )
                        ClayTextField(
                            value = uiState.village,
                            onValueChange = viewModel::updateVillage,
                            label = "Village",
                            placeholder = "Your village name"
                        )
                        ClayTextField(
                            value = uiState.phone,
                            onValueChange = viewModel::updatePhone,
                            label = "Phone Number",
                            placeholder = "10-digit mobile number",
                            keyboardType = KeyboardType.Phone
                        )
                    }
                }

                ClayTextField(
                    value = uiState.email,
                    onValueChange = viewModel::updateEmail,
                    label = "Email",
                    placeholder = "artisan@example.com",
                    keyboardType = KeyboardType.Email
                )

                ClayTextField(
                    value = uiState.password,
                    onValueChange = viewModel::updatePassword,
                    label = "Password",
                    placeholder = "Enter password",
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                    visualTransformation = if (passwordVisible) VisualTransformation.None
                        else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Filled.Visibility
                                    else Icons.Filled.VisibilityOff,
                                contentDescription = "Toggle password",
                                tint = Terracotta
                            )
                        }
                    }
                )
            }

            // Error message
            if (uiState.error != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = uiState.error!!,
                    color = ErrorRed,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Submit button
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    color = Terracotta,
                    modifier = Modifier.size(48.dp)
                )
            } else {
                GradientButton(
                    text = if (uiState.isLoginMode) "Login" else "Create Account",
                    onClick = {
                        if (uiState.isLoginMode) viewModel.login()
                        else viewModel.register()
                    },
                    animated = true
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Toggle login/register
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (uiState.isLoginMode) "New artisan? " else "Already registered? ",
                    color = EarthBrown.copy(alpha = 0.7f),
                    fontSize = 14.sp
                )
                TextButton(onClick = viewModel::toggleMode) {
                    Text(
                        text = if (uiState.isLoginMode) "Register" else "Login",
                        color = Terracotta,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}
