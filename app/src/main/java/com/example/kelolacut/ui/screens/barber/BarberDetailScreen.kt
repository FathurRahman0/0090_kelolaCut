package com.example.kelolacut.ui.screens.barber

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kelolacut.R
import com.example.kelolacut.domain.model.Barber
import com.example.kelolacut.ui.components.BarberAvatar
import com.example.kelolacut.ui.components.ConfirmDialog
import com.example.kelolacut.ui.components.ErrorView
import com.example.kelolacut.ui.components.KelolaCutTopBar
import com.example.kelolacut.ui.components.LoadingView
import com.example.kelolacut.ui.components.StatusChip
import com.example.kelolacut.ui.components.StatusTone
import com.example.kelolacut.ui.theme.BorderBeige
import com.example.kelolacut.ui.theme.Dimens
import com.example.kelolacut.ui.theme.ErrorRed
import com.example.kelolacut.ui.theme.ForestGreen
import com.example.kelolacut.ui.theme.LightBeige
import com.example.kelolacut.ui.theme.SoftPeach
import com.example.kelolacut.ui.theme.SoftRed
import com.example.kelolacut.ui.theme.TextPrimary
import com.example.kelolacut.ui.theme.TextSecondary
import com.example.kelolacut.ui.theme.WalnutBrown
import com.example.kelolacut.ui.theme.WarmCream
import com.example.kelolacut.ui.theme.White
import com.example.kelolacut.ui.viewmodel.barber.BarberUiState
import com.example.kelolacut.utils.CurrencyFormatter
import com.example.kelolacut.utils.DateFormatter

@Composable
fun BarberDetailScreen(
    state: BarberUiState,
    onBackClick: () -> Unit,
    onEditClick: (Barber) -> Unit,
    onHistoryClick: () -> Unit,
    onDeleteConfirmed: (Barber) -> Unit,
    onRetry: () -> Unit
) {
    val barber = state.selected
    val errorMessage = state.errorMessage
    var showDelete by remember { mutableStateOf(false) }

    if (barber == null) {
        when {
            state.isLoading -> LoadingView()
            errorMessage != null -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(WarmCream)
                    .padding(Dimens.screenPadding),
                contentAlignment = Alignment.Center
            ) {
                ErrorView(message = errorMessage, onRetry = onRetry)
            }
        }
        return
    }

    val empty = stringResource(R.string.barber_value_empty)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimens.screenPadding, vertical = Dimens.spaceLg)
    ) {
        KelolaCutTopBar(
            title = stringResource(R.string.barber_detail_title),
            onBackClick = onBackClick
        )

        Spacer(modifier = Modifier.height(Dimens.spaceLg))

        // ---------- Hero card profil karyawan (nominal gaji hanya ditampilkan di sini) ----------
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(Dimens.radiusXl),
            colors = CardDefaults.cardColors(containerColor = ForestGreen),
            elevation = CardDefaults.cardElevation(defaultElevation = Dimens.cardElevation)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.barber_profile_tag),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp,
                        color = White.copy(alpha = 0.75f),
                        modifier = Modifier.weight(1f)
                    )
                    StatusChip(
                        text = stringResource(
                            if (barber.isActive) R.string.status_active else R.string.status_inactive
                        ),
                        tone = if (barber.isActive) StatusTone.SUCCESS else StatusTone.NEUTRAL
                    )
                }

                Spacer(modifier = Modifier.height(Dimens.spaceLg))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    BarberAvatar(photoUrl = barber.photoUrl, name = barber.name, size = 68.dp)
                    Spacer(modifier = Modifier.width(Dimens.spaceLg))
                    Text(
                        text = barber.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(Dimens.spaceLg))

                HorizontalDivider(
                    thickness = Dimens.borderWidth,
                    color = White.copy(alpha = 0.16f)
                )

                Spacer(modifier = Modifier.height(Dimens.spaceMd))

                Row(modifier = Modifier.fillMaxWidth()) {
                    ProfileInfo(
                        label = stringResource(R.string.barber_label_joined),
                        value = DateFormatter.toDisplayShort(barber.joinDate),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(Dimens.spaceMd))
                    ProfileInfo(
                        label = stringResource(R.string.barber_label_effective_salary),
                        value = CurrencyFormatter.rupiah(barber.currentSalary),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(Dimens.spaceLg))

                Button(
                    onClick = { onEditClick(barber) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(Dimens.radiusMd),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = White,
                        contentColor = ForestGreen
                    )
                ) {
                    Text(
                        text = stringResource(R.string.barber_edit_profile_btn),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(Dimens.spaceMd))

        // ---------- Informasi pribadi ----------
        InfoCard(title = stringResource(R.string.barber_info_personal)) {
            InfoRow(stringResource(R.string.barber_label_phone), barber.phone.ifBlank { empty })
            HorizontalDivider(
                modifier = Modifier.padding(vertical = Dimens.spaceMd),
                thickness = Dimens.borderWidth,
                color = LightBeige
            )
            InfoRow(stringResource(R.string.barber_label_address), barber.address.ifBlank { empty })
        }

        Spacer(modifier = Modifier.height(Dimens.spaceMd))

        // ---------- Informasi pekerjaan ----------
        InfoCard(title = stringResource(R.string.barber_info_work)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.barber_label_status),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    modifier = Modifier.weight(1f)
                )
                StatusChip(
                    text = stringResource(
                        if (barber.isActive) R.string.status_active else R.string.status_inactive
                    ),
                    tone = if (barber.isActive) StatusTone.SUCCESS else StatusTone.NEUTRAL
                )
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = Dimens.spaceMd),
                thickness = Dimens.borderWidth,
                color = LightBeige
            )
            InfoRow(
                stringResource(R.string.barber_label_join_date),
                DateFormatter.toDisplayLong(barber.joinDate)
            )
            HorizontalDivider(
                modifier = Modifier.padding(vertical = Dimens.spaceMd),
                thickness = Dimens.borderWidth,
                color = LightBeige
            )
            InfoRow(
                stringResource(R.string.barber_label_duration),
                DateFormatter.workDuration(barber.joinDate)
            )
        }

        Spacer(modifier = Modifier.height(Dimens.spaceMd))

        // ---------- Informasi gaji (fokus pada aturan berlaku & riwayat, tanpa duplikasi nominal) ----------
        InfoCard(title = stringResource(R.string.barber_salary_info)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SoftPeach, RoundedCornerShape(Dimens.radiusMd))
                    .padding(Dimens.spaceMd)
            ) {
                Text(
                    text = stringResource(R.string.barber_salary_rule),
                    style = MaterialTheme.typography.bodySmall,
                    color = WalnutBrown
                )
            }

            Spacer(modifier = Modifier.height(Dimens.spaceMd))

            OutlinedButton(
                onClick = onHistoryClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(Dimens.radiusMd),
                border = BorderStroke(Dimens.borderWidth, BorderBeige),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ForestGreen)
            ) {
                Text(
                    text = stringResource(R.string.barber_salary_history_btn),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(Dimens.spaceLg))

        OutlinedButton(
            onClick = { showDelete = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimens.primaryButtonHeight),
            shape = RoundedCornerShape(Dimens.radiusMd),
            border = BorderStroke(Dimens.borderWidth, ErrorRed.copy(alpha = 0.35f)),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = SoftRed,
                contentColor = ErrorRed
            )
        ) {
            Text(
                text = stringResource(R.string.barber_delete_btn),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(Dimens.spaceXl))
    }

    if (showDelete) {
        ConfirmDialog(
            title = stringResource(R.string.barber_delete_title),
            message = stringResource(R.string.barber_delete_message, barber.name),
            confirmText = stringResource(R.string.action_delete_confirm),
            isDestructive = true,
            onConfirm = {
                showDelete = false
                onDeleteConfirmed(barber)
            },
            onDismiss = { showDelete = false }
        )
    }
}

@Composable
private fun ProfileInfo(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = White.copy(alpha = Dimens.mutedAlpha)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = White,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun InfoCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimens.radiusLg),
        colors = CardDefaults.cardColors(containerColor = White),
        border = BorderStroke(Dimens.borderWidth, BorderBeige),
        elevation = CardDefaults.cardElevation(defaultElevation = Dimens.cardElevation)
    ) {
        Column(modifier = Modifier.padding(Dimens.spaceLg)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ForestGreen
            )
            Spacer(modifier = Modifier.height(Dimens.spaceMd))
            content()
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = TextPrimary
        )
    }
}
