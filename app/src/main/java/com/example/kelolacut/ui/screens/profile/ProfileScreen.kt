package com.example.kelolacut.ui.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.kelolacut.R
import com.example.kelolacut.ui.components.ConfirmDialog
import com.example.kelolacut.ui.components.KelolaCutTopBar
import com.example.kelolacut.ui.theme.BorderBeige
import com.example.kelolacut.ui.theme.Dimens
import com.example.kelolacut.ui.theme.ErrorRed
import com.example.kelolacut.ui.theme.ForestGreen
import com.example.kelolacut.ui.theme.IconBeige
import com.example.kelolacut.ui.theme.LightBeige
import com.example.kelolacut.ui.theme.TextSecondary
import com.example.kelolacut.ui.theme.WalnutBrown
import com.example.kelolacut.ui.theme.WarmCream
import com.example.kelolacut.ui.theme.White
import com.example.kelolacut.ui.viewmodel.profile.ProfileUiState
import com.example.kelolacut.utils.initialsOf

// Profil Owner (FR-20): hanya nama Owner, email Owner, dan tombol Logout dengan dialog konfirmasi.
// Tidak ada menu ubah profil atau ganti password.
@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onBackClick: () -> Unit,
    onLogoutConfirmed: () -> Unit
) {
    var showLogoutDialog by remember { mutableStateOf(false) }
    val avatarShape = RoundedCornerShape(18.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .padding(horizontal = Dimens.screenPadding, vertical = Dimens.spaceLg),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        KelolaCutTopBar(
            title = stringResource(R.string.profile_title),
            onBackClick = onBackClick,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(Dimens.spaceXl))

        // ---------- 1 kartu putih terpusat ----------
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(Dimens.radiusLg),
            colors = CardDefaults.cardColors(containerColor = White),
            border = BorderStroke(Dimens.borderWidth, BorderBeige),
            elevation = CardDefaults.cardElevation(defaultElevation = Dimens.cardElevation)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.spaceLg, vertical = Dimens.spaceXl),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(IconBeige, avatarShape)
                        .border(Dimens.borderWidth, BorderBeige, avatarShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initialsOf(state.name.ifBlank { stringResource(R.string.dash_owner_fallback) }),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen
                    )
                }

                Spacer(modifier = Modifier.height(Dimens.spaceLg))

                Text(
                    text = state.name.ifBlank { stringResource(R.string.dash_owner_fallback) },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(Dimens.spaceXs))

                Text(
                    text = stringResource(R.string.profile_role_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = WalnutBrown,
                    textAlign = TextAlign.Center
                )

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = Dimens.spaceLg),
                    thickness = Dimens.borderWidth,
                    color = LightBeige
                )

                Text(
                    text = stringResource(R.string.profile_email),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = state.email.ifBlank { stringResource(R.string.barber_value_empty) },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = ForestGreen,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(Dimens.spaceLg))

        // ---------- Tombol Logout putih berborder BorderBeige teks merah ----------
        OutlinedButton(
            onClick = { showLogoutDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimens.primaryButtonHeight),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(Dimens.borderWidth, BorderBeige),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = White,
                contentColor = ErrorRed
            )
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.Logout,
                contentDescription = null,
                tint = ErrorRed,
                modifier = Modifier.size(Dimens.iconSm)
            )
            Spacer(modifier = Modifier.width(Dimens.spaceSm))
            Text(
                text = stringResource(R.string.profile_logout),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = ErrorRed
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // ---------- Footer lembut ----------
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(bottom = Dimens.spaceSm)
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = ForestGreen.copy(alpha = 0.65f)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.profile_footer_no_barber_login),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }

    if (showLogoutDialog) {
        ConfirmDialog(
            title = stringResource(R.string.profile_logout_title),
            message = stringResource(R.string.profile_logout_message),
            confirmText = stringResource(R.string.profile_logout_confirm),
            isDestructive = true,
            onConfirm = {
                showLogoutDialog = false
                onLogoutConfirmed()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }
}
