package com.example.kelolacut.ui.screens.auth.register

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kelolacut.ui.components.AuthBackground
import com.example.kelolacut.ui.components.AuthFooter
import com.example.kelolacut.ui.components.AuthLogo
import com.example.kelolacut.ui.components.AuthSand
import com.example.kelolacut.ui.components.KelolaCutTextField
import com.example.kelolacut.ui.theme.KelolaCutTheme
import com.example.kelolacut.ui.viewmodel.auth.AuthViewModel
import androidx.compose.material3.CircularProgressIndicator

@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit = {},
    onLoginClick: () -> Unit = {},
    authViewModel: AuthViewModel = viewModel()
) {
    val state by authViewModel.registerState.collectAsState()

    AuthBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Bagian isi, bisa di-scroll dan mengisi sisa layar
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 32.dp)
            ) {
                AuthLogo()

                Spacer(modifier = Modifier.height(40.dp))

                // Judul
                Text(
                    text = "Mulai kelola,\nbisnis Anda.",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Daftar sebagai Owner dan kelola barbershop Anda dengan lebih mudah.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.8f)
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Form
                KelolaCutTextField(
                    value = state.name,
                    onValueChange = authViewModel::onRegisterNameChange,
                    label = "Nama Owner",
                    placeholder = "Nama lengkap",
                    leadingIcon = Icons.Outlined.Person,
                    errorMessage = state.nameError
                )

                Spacer(modifier = Modifier.height(16.dp))

                KelolaCutTextField(
                    value = state.email,
                    onValueChange = authViewModel::onRegisterEmailChange,
                    label = "Email",
                    placeholder = "Masukkan email",
                    leadingIcon = Icons.Outlined.Email,
                    keyboardType = KeyboardType.Email,
                    errorMessage = state.emailError
                )

                Spacer(modifier = Modifier.height(16.dp))

                KelolaCutTextField(
                    value = state.password,
                    onValueChange = authViewModel::onRegisterPasswordChange,
                    label = "Password",
                    placeholder = "Masukkan password",
                    leadingIcon = Icons.Outlined.Lock,
                    isPassword = true,
                    errorMessage = state.passwordError
                )

                Spacer(modifier = Modifier.height(16.dp))

                KelolaCutTextField(
                    value = state.confirmPassword,
                    onValueChange = authViewModel::onRegisterConfirmPasswordChange,
                    label = "Konfirmasi password",
                    placeholder = "Ulangi password",
                    leadingIcon = Icons.Outlined.Lock,
                    isPassword = true,
                    imeAction = ImeAction.Done,
                    errorMessage = state.confirmPasswordError
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Tombol mati (abu-abu) selama masih ada field yang kosong
                Button(
                    onClick = { authViewModel.onRegisterClick(onSuccess = onRegisterSuccess) },
                    enabled = state.isFormFilled && !state.isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFA87950),
                        contentColor = Color.White,
                        // Saat loading, tombol tetap berwarna cokelat (tidak jadi abu-abu)
                        disabledContainerColor = if (state.isLoading) {
                            Color(0xFFA87950)
                        } else {
                            Color.White.copy(alpha = 0.12f)
                        },
                        disabledContentColor = if (state.isLoading) {
                            Color.White
                        } else {
                            Color.White.copy(alpha = 0.38f)
                        }
                    )
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Text(
                            text = "Daftar",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Link kembali ke halaman Login
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Sudah punya akun?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    TextButton(onClick = onLoginClick) {
                        Text(
                            text = "Masuk",
                            color = AuthSand,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Footer di paling bawah layar
            AuthFooter()
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun RegisterScreenPreview() {
    KelolaCutTheme {
        RegisterScreen()
    }
}