package com.example.kelolacut.ui.screens.salary

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kelolacut.R
import com.example.kelolacut.data.remote.dto.response.OverviewItemDto
import com.example.kelolacut.ui.components.ConfirmDialog
import com.example.kelolacut.ui.components.DateField
import com.example.kelolacut.ui.components.DropdownField
import com.example.kelolacut.ui.components.EmptyView
import com.example.kelolacut.ui.components.ErrorView
import com.example.kelolacut.ui.components.KelolaCutTopBar
import com.example.kelolacut.ui.components.StatusChip
import com.example.kelolacut.ui.components.StatusTone
import com.example.kelolacut.ui.theme.BorderBeige
import com.example.kelolacut.ui.theme.Dimens
import com.example.kelolacut.ui.theme.ForestGreen
import com.example.kelolacut.ui.theme.LightBeige
import com.example.kelolacut.ui.theme.SoftGreen
import com.example.kelolacut.ui.theme.SoftPeach
import com.example.kelolacut.ui.theme.TextPrimary
import com.example.kelolacut.ui.theme.TextSecondary
import com.example.kelolacut.ui.theme.WalnutBrown
import com.example.kelolacut.ui.theme.WarmCream
import com.example.kelolacut.ui.theme.White
import com.example.kelolacut.ui.viewmodel.salary.SalaryUiState
import com.example.kelolacut.utils.CurrencyFormatter
import com.example.kelolacut.utils.DateFormatter
import com.example.kelolacut.utils.PeriodChoice
import com.example.kelolacut.utils.PeriodHelper

@Composable
fun SalaryScreen(
    state: SalaryUiState,
    periods: List<PeriodChoice>,
    onBackClick: () -> Unit,
    onPeriodSelected: (String) -> Unit,
    onBarberSelected: (Int) -> Unit,
    onDateChange: (String) -> Unit,
    onConfirmPayment: () -> Unit,
    onHistoryClick: () -> Unit,
    onRetry: () -> Unit
) {
    val overview = state.overview
    val items = overview?.items.orEmpty()
    val selected = items.firstOrNull { it.idBarber == state.selectedBarberId }
    val isPaid = selected?.idSalaryPayment != null
    val periodLabel = PeriodHelper.label(state.periode)
    var showConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimens.screenPadding, vertical = Dimens.spaceLg)
    ) {
        KelolaCutTopBar(
            title = stringResource(R.string.salary_title),
            onBackClick = onBackClick
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = stringResource(R.string.salary_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(Dimens.spaceMd))

        // ---------- Banner informasi SoftPeach berborder tipis ----------
        val bannerShape = RoundedCornerShape(Dimens.radiusMd)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SoftPeach, bannerShape)
                .border(Dimens.borderWidth, BorderBeige, bannerShape)
                .padding(Dimens.spaceMd),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = WalnutBrown,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(Dimens.iconSm)
            )
            Spacer(modifier = Modifier.width(Dimens.spaceSm))
            Text(
                text = stringResource(R.string.salary_info_banner),
                style = MaterialTheme.typography.bodySmall,
                color = WalnutBrown
            )
        }

        Spacer(modifier = Modifier.height(Dimens.spaceMd))

        // ---------- Tombol putih Lihat Riwayat Pembayaran ----------
        val buttonShape = RoundedCornerShape(14.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(buttonShape)
                .background(White, buttonShape)
                .border(Dimens.borderWidth, BorderBeige, buttonShape)
                .clickable(onClick = onHistoryClick)
                .padding(horizontal = Dimens.spaceLg),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.History,
                contentDescription = null,
                tint = ForestGreen,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(Dimens.spaceSm))
            Text(
                text = stringResource(R.string.salary_view_history),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = ForestGreen,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = WalnutBrown
            )
        }

        Spacer(modifier = Modifier.height(Dimens.spaceMd))

        // ---------- Kartu pemilihan karyawan, periode gaji, tanggal pembayaran ----------
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(Dimens.radiusLg),
            colors = CardDefaults.cardColors(containerColor = White),
            border = BorderStroke(Dimens.borderWidth, BorderBeige),
            elevation = CardDefaults.cardElevation(defaultElevation = Dimens.cardElevation)
        ) {
            Column(modifier = Modifier.padding(Dimens.spaceLg)) {
                Text(
                    text = stringResource(R.string.salary_info_section),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen
                )

                Spacer(modifier = Modifier.height(Dimens.spaceMd))

                DropdownField(
                    label = stringResource(R.string.salary_field_barber),
                    value = selected?.nama.orEmpty(),
                    options = items.map { it.nama.orEmpty() },
                    onSelected = { index -> onBarberSelected(items[index].idBarber) }
                )

                Spacer(modifier = Modifier.height(Dimens.spaceMd))

                DropdownField(
                    label = stringResource(R.string.salary_field_period),
                    value = periodLabel,
                    options = periods.map { it.label },
                    onSelected = { index -> onPeriodSelected(periods[index].value) }
                )

                Spacer(modifier = Modifier.height(Dimens.spaceMd))

                DateField(
                    label = stringResource(R.string.salary_field_date),
                    dateApi = state.paymentDate,
                    onDateChange = onDateChange
                )
            }
        }

        Spacer(modifier = Modifier.height(Dimens.spaceMd))

        // ---------- Ringkasan gaji ----------
        when {
            state.isLoading && overview == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Dimens.spaceXl),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = ForestGreen)
                }
            }
            overview == null && state.errorMessage != null -> {
                ErrorView(message = state.errorMessage, onRetry = onRetry)
            }
            selected == null -> {
                EmptyView(text = stringResource(R.string.salary_empty))
            }
            else -> {
                SalarySummary(item = selected, periodLabel = periodLabel, isPaid = isPaid)

                overview?.ringkasan?.let { summary ->
                    Spacer(modifier = Modifier.height(Dimens.spaceSm))
                    Text(
                        text = stringResource(
                            R.string.salary_period_summary,
                            summary.jumlahSudahDibayar,
                            summary.jumlahSudahDibayar + summary.jumlahBelumDibayar
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(Dimens.spaceLg))

                Button(
                    onClick = { showConfirm = true },
                    enabled = !isPaid && !state.isSaving,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Dimens.primaryButtonHeight),
                    shape = RoundedCornerShape(Dimens.radiusMd),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ForestGreen,
                        contentColor = White,
                        disabledContainerColor = LightBeige,
                        disabledContentColor = TextSecondary
                    )
                ) {
                    Text(
                        text = stringResource(
                            if (isPaid) R.string.salary_already_paid else R.string.salary_confirm_button
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(Dimens.spaceLg))
    }

    if (showConfirm && selected != null) {
        ConfirmDialog(
            title = stringResource(R.string.salary_confirm_title),
            message = stringResource(
                R.string.salary_confirm_message,
                selected.nama.orEmpty(),
                periodLabel,
                CurrencyFormatter.rupiah(selected.gaji),
                DateFormatter.toDisplayLong(state.paymentDate)
            ),
            confirmText = stringResource(R.string.salary_confirm_yes),
            onConfirm = {
                showConfirm = false
                onConfirmPayment()
            },
            onDismiss = { showConfirm = false }
        )
    }
}

@Composable
private fun SalarySummary(
    item: OverviewItemDto,
    periodLabel: String,
    isPaid: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimens.radiusLg),
        colors = CardDefaults.cardColors(containerColor = SoftGreen),
        border = BorderStroke(Dimens.borderWidth, ForestGreen.copy(alpha = 0.18f)),
        elevation = CardDefaults.cardElevation(defaultElevation = Dimens.cardElevation)
    ) {
        Column(modifier = Modifier.padding(Dimens.spaceLg)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.salary_summary_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen,
                    modifier = Modifier.weight(1f)
                )
                StatusChip(
                    text = stringResource(if (isPaid) R.string.status_paid else R.string.status_unpaid),
                    tone = if (isPaid) StatusTone.SUCCESS else StatusTone.WARNING
                )
            }

            Spacer(modifier = Modifier.height(Dimens.spaceMd))

            InfoRow(
                label = stringResource(R.string.salary_label_barber),
                value = item.nama.orEmpty()
            )
            Spacer(modifier = Modifier.height(Dimens.spaceXs))
            InfoRow(
                label = stringResource(R.string.salary_label_period),
                value = periodLabel
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = Dimens.spaceMd),
                thickness = Dimens.borderWidth,
                color = ForestGreen.copy(alpha = 0.12f)
            )

            Text(
                text = stringResource(R.string.salary_effective),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = CurrencyFormatter.rupiah(item.gaji),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = ForestGreen,
                maxLines = 1,
                softWrap = false
            )

            Spacer(modifier = Modifier.height(Dimens.spaceSm))

            Text(
                text = stringResource(R.string.salary_note),
                style = MaterialTheme.typography.bodySmall,
                color = WalnutBrown
            )

            if (isPaid) {
                Spacer(modifier = Modifier.height(Dimens.spaceSm))
                Text(
                    text = stringResource(
                        R.string.salary_paid_on,
                        DateFormatter.toDisplayLong(item.tanggalPembayaran.orEmpty())
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = ForestGreen
                )
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary
        )
    }
}
