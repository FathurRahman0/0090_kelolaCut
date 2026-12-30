package com.example.kelolacut.ui.screens.auth.register

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kelolacut.R
import com.example.kelolacut.ui.components.AuthBackground
import com.example.kelolacut.ui.components.AuthFooter
import com.example.kelolacut.ui.components.AuthLogo
import com.example.kelolacut.ui.components.AuthSand
import com.example.kelolacut.ui.components.KelolaCutTextField
import com.example.kelolacut.ui.theme.ChartBrown
import com.example.kelolacut.ui.theme.KelolaCutTheme
import com.example.kelolacut.ui.theme.White
import com.example.kelolacut.ui.viewmodel.AppViewModelProvider
import com.example.kelolacut.ui.viewmodel.auth.AuthViewModel

@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit = {},
    onLoginClick: () -> Unit = {},
    authViewModel: AuthViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by authViewModel.registerState.collectAsState()

    AuthBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 28.dp)
            ) {
                AuthLogo()

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = stringResource(R.string.register_headline),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = White
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = stringResource(R.string.register_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = White.copy(alpha = 0.8f)
                )

                Spacer(modifier = Modifier.height(28.dp))

                KelolaCutTextField(
                    value = state.name,
                    onValueChange = authViewModel::onRegisterNameChange,
                    label = stringResource(R.string.register_label_owner_name),
                    placeholder = stringResource(R.string.register_hint_owner_name),
                    leadingIcon = Icons.Outlined.Person,
                    errorMessage = state.nameError
                )

                Spacer(modifier = Modifier.height(16.dp))

                KelolaCutTextField(
                    value = state.email,
                    onValueChange = authViewModel::onRegisterEmailChange,
                    label = stringResource(R.string.login_label_email),
                    placeholder = stringResource(R.string.login_hint_email),
                    leadingIcon = Icons.Outlined.Email,
                    keyboardType = KeyboardType.Email,
                    errorMessage = state.emailError
                )

                Spacer(modifier = Modifier.height(16.dp))

                KelolaCutTextField(
                    value = state.password,
                    onValueChange = authViewModel::onRegisterPasswordChange,
                    label = stringResource(R.string.login_label_password),
                    placeholder = stringResource(R.string.login_hint_password),
                    leadingIcon = Icons.Outlined.Lock,
                    isPassword = true,
                    errorMessage = state.passwordError
                )

                Spacer(modifier = Modifier.height(16.dp))

                KelolaCutTextField(
                    value = state.confirmPassword,
                    onValueChange = authViewModel::onRegisterConfirmPasswordChange,
                    label = stringResource(R.string.register_label_confirm_password),
                    placeholder = stringResource(R.string.register_hint_confirm_password),
                    leadingIcon = Icons.Outlined.Lock,
                    isPassword = true,
                    imeAction = ImeAction.Done,
                    errorMessage = state.confirmPasswordError
                )

                Spacer(modifier = Modifier.height(28.dp))

                Button(
                    onClick = { authViewModel.onRegisterClick(onSuccess = onRegisterSuccess) },
                    enabled = state.isFormFilled && !state.isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChartBrown,
                        contentColor = White,
                        disabledContainerColor = if (state.isLoading) {
                            ChartBrown
                        } else {
                            White.copy(alpha = 0.14f)
                        },
                        disabledContentColor = if (state.isLoading) {
                            White
                        } else {
                            White.copy(alpha = 0.42f)
                        }
                    )
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = White,
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.register_btn_daftar),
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.register_prompt_login),
                        style = MaterialTheme.typography.bodyMedium,
                        color = White.copy(alpha = 0.85f)
                    )
                    TextButton(onClick = onLoginClick) {
                        Text(
                            text = stringResource(R.string.register_link_masuk),
                            color = AuthSand,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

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
