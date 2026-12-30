package com.example.kelolacut.ui.screens.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kelolacut.R
import com.example.kelolacut.data.remote.dto.response.ChartPointDto
import com.example.kelolacut.data.remote.dto.response.DashboardResponse
import com.example.kelolacut.data.remote.dto.response.SalarySummaryDto
import com.example.kelolacut.ui.components.ErrorView
import com.example.kelolacut.ui.components.LoadingView
import com.example.kelolacut.ui.components.PeriodSelector
import com.example.kelolacut.ui.components.StatusChip
import com.example.kelolacut.ui.components.StatusTone
import com.example.kelolacut.ui.theme.AmberText
import com.example.kelolacut.ui.theme.BorderBeige
import com.example.kelolacut.ui.theme.Dimens
import com.example.kelolacut.ui.theme.ErrorRed
import com.example.kelolacut.ui.theme.ForestGreen
import com.example.kelolacut.ui.theme.IconBeige
import com.example.kelolacut.ui.theme.KelolaCutTheme
import com.example.kelolacut.ui.theme.LightBeige
import com.example.kelolacut.ui.theme.TextPrimary
import com.example.kelolacut.ui.theme.TextSecondary
import com.example.kelolacut.ui.theme.WalnutBrown
import com.example.kelolacut.ui.theme.WarmCream
import com.example.kelolacut.ui.theme.White
import com.example.kelolacut.ui.viewmodel.dashboard.DashboardUiState
import com.example.kelolacut.utils.CurrencyFormatter
import com.example.kelolacut.utils.DashboardPeriod
import com.example.kelolacut.utils.PeriodHelper
import com.example.kelolacut.utils.initialsOf
import kotlin.math.ceil

// Jumlah barang stok rendah yang ditampilkan di Dashboard (selebihnya lewat Inventaris)
private const val LOW_STOCK_PREVIEW_COUNT = 3
private const val CHART_TARGET_LABELS = 8

@Composable
fun DashboardScreen(
    state: DashboardUiState,
    periods: List<DashboardPeriod>,
    onPeriodSelected: (DashboardPeriod) -> Unit,
    onRetry: () -> Unit,
    onIncomeClick: () -> Unit,
    onExpenseClick: () -> Unit,
    onReportClick: () -> Unit,
    onSalaryClick: () -> Unit,
    onInventoryClick: () -> Unit,
    onProfileClick: () -> Unit,
    onBarberClick: () -> Unit = {}
) {
    val data = state.data
    val errorMessage = state.errorMessage

    when {
        data == null && state.isLoading -> LoadingView()
        data == null && errorMessage != null -> Box(
            modifier = Modifier
                .fillMaxSize()
                .background(WarmCream)
                .padding(Dimens.screenPadding),
            contentAlignment = Alignment.Center
        ) {
            ErrorView(message = errorMessage, onRetry = onRetry)
        }
        else -> DashboardContent(
            state = state,
            data = data ?: DashboardResponse(),
            periods = periods,
            onPeriodSelected = onPeriodSelected,
            onIncomeClick = onIncomeClick,
            onExpenseClick = onExpenseClick,
            onReportClick = onReportClick,
            onSalaryClick = onSalaryClick,
            onBarberClick = onBarberClick,
            onInventoryClick = onInventoryClick,
            onProfileClick = onProfileClick
        )
    }
}

@Composable
private fun DashboardContent(
    state: DashboardUiState,
    data: DashboardResponse,
    periods: List<DashboardPeriod>,
    onPeriodSelected: (DashboardPeriod) -> Unit,
    onIncomeClick: () -> Unit,
    onExpenseClick: () -> Unit,
    onReportClick: () -> Unit,
    onSalaryClick: () -> Unit,
    onBarberClick: () -> Unit,
    onInventoryClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val ownerName = state.ownerName.ifBlank { stringResource(R.string.dash_owner_fallback) }
    val periodLabel = state.selectedPeriod.displayLabel()
    val periodLabels = periods.map { it.displayLabel() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimens.screenPadding, vertical = Dimens.spaceLg)
    ) {
        // ---------- Header: logo dan avatar Owner ----------
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(Dimens.avatarSize)
                    .background(ForestGreen, RoundedCornerShape(Dimens.radiusMd)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCut,
                    contentDescription = stringResource(R.string.cd_logo),
                    tint = White,
                    modifier = Modifier.size(Dimens.iconMd)
                )
            }

            Spacer(modifier = Modifier.width(Dimens.spaceMd))

            Text(
                text = stringResource(R.string.dash_app_name),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ForestGreen
            )

            Spacer(modifier = Modifier.weight(1f))

            Box(
                modifier = Modifier
                    .size(Dimens.avatarSize)
                    .clip(RoundedCornerShape(Dimens.radiusMd))
                    .background(IconBeige, RoundedCornerShape(Dimens.radiusMd))
                    .border(Dimens.borderWidth, BorderBeige, RoundedCornerShape(Dimens.radiusMd))
                    .clickable(onClick = onProfileClick),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initialsOf(ownerName),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = WalnutBrown
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ---------- Sapaan ----------
        Text(
            text = stringResource(R.string.dash_greeting),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Text(
            text = ownerName,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = ForestGreen
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = stringResource(R.string.dash_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(Dimens.spaceLg))

        // ---------- Pilihan periode ----------
        PeriodSelector(
            label = stringResource(R.string.dash_period_label),
            selectedLabel = periodLabel,
            options = periodLabels,
            onSelected = { index -> onPeriodSelected(periods[index]) }
        )

        Spacer(modifier = Modifier.height(Dimens.spaceMd))

        // ---------- Hero card hijau: Ringkasan Pemasukan ----------
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Dimens.radiusXl))
                .clickable(onClick = onIncomeClick),
            shape = RoundedCornerShape(Dimens.radiusXl),
            colors = CardDefaults.cardColors(containerColor = ForestGreen),
            elevation = CardDefaults.cardElevation(defaultElevation = Dimens.cardElevation)
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.dash_income_summary),
                        style = MaterialTheme.typography.bodyMedium,
                        color = White.copy(alpha = Dimens.mutedAlpha),
                        modifier = Modifier.weight(1f)
                    )
                    IconBadge(
                        icon = Icons.Outlined.AccountBalanceWallet,
                        background = White.copy(alpha = Dimens.softAlpha),
                        tint = White
                    )
                }

                Spacer(modifier = Modifier.height(Dimens.spaceSm))

                Text(
                    text = CurrencyFormatter.rupiah(data.totalPemasukan),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = White,
                    maxLines = 1,
                    softWrap = false
                )
                Spacer(modifier = Modifier.height(Dimens.spaceXs))
                Text(
                    text = stringResource(R.string.dash_income_note, periodLabel),
                    style = MaterialTheme.typography.bodySmall,
                    color = White.copy(alpha = Dimens.mutedAlpha)
                )
            }
        }

        Spacer(modifier = Modifier.height(Dimens.spaceMd))

        // ---------- Grid 2 kolom: Pengeluaran dan Keuntungan bersih ----------
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Dimens.spaceMd)
        ) {
            MoneyCard(
                label = stringResource(R.string.dash_expense),
                value = CurrencyFormatter.rupiah(data.totalPengeluaran),
                valueColor = ForestGreen,
                onClick = onExpenseClick,
                modifier = Modifier.weight(1f)
            )
            MoneyCard(
                label = stringResource(R.string.dash_profit),
                value = CurrencyFormatter.rupiah(data.keuntunganBersih),
                valueColor = if (data.keuntunganBersih < 0.0) ErrorRed else ForestGreen,
                onClick = onReportClick,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(Dimens.spaceMd))

        // ---------- Grid 2 kolom: Karyawan aktif dan Total barang (FR-57 wajib bisa diklik) ----------
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Dimens.spaceMd)
        ) {
            StatCard(
                value = data.jumlahKaryawanAktif.toString(),
                label = stringResource(R.string.dash_active_barbers),
                icon = Icons.Outlined.Group,
                onClick = onBarberClick,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                value = data.totalJenisBarang.toString(),
                label = stringResource(R.string.dash_total_items),
                icon = Icons.Outlined.Inventory2,
                onClick = onInventoryClick,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(Dimens.spaceMd))

        // ---------- Pembayaran gaji ----------
        SalarySummaryCard(
            summary = data.ringkasanGaji ?: SalarySummaryDto(),
            onClick = onSalaryClick
        )

        Spacer(modifier = Modifier.height(Dimens.spaceMd))

        // ---------- Stok rendah ----------
        LowStockCard(
            data = data,
            onClick = onInventoryClick
        )

        Spacer(modifier = Modifier.height(Dimens.spaceMd))

        // ---------- Performa pendapatan ----------
        IncomeChartCard(
            total = data.totalPemasukan,
            periodLabel = periodLabel,
            points = data.grafikPendapatan,
            onReportClick = onReportClick
        )

        Spacer(modifier = Modifier.height(Dimens.spaceLg))
    }
}

@Composable
private fun DashboardPeriod.displayLabel(): String = when (this) {
    DashboardPeriod.ThisMonth -> stringResource(R.string.period_this_month)
    DashboardPeriod.ThisYear -> stringResource(R.string.period_this_year)
    is DashboardPeriod.Month -> PeriodHelper.label(periode)
}

@Composable
private fun SectionCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(Dimens.radiusLg)
    val clickModifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .then(clickModifier),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = White),
        border = BorderStroke(Dimens.borderWidth, BorderBeige),
        elevation = CardDefaults.cardElevation(defaultElevation = Dimens.cardElevation)
    ) {
        Column(modifier = Modifier.padding(Dimens.spaceLg)) {
            content()
        }
    }
}

@Composable
private fun MoneyCard(
    label: String,
    value: String,
    valueColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(Dimens.radiusLg)

    Card(
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = White),
        border = BorderStroke(Dimens.borderWidth, BorderBeige),
        elevation = CardDefaults.cardElevation(defaultElevation = Dimens.cardElevation)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Bold,
                color = valueColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun IconBadge(
    icon: ImageVector,
    background: Color,
    tint: Color,
    size: androidx.compose.ui.unit.Dp = 40.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .background(background, RoundedCornerShape(Dimens.radiusMd)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(Dimens.iconMd)
        )
    }
}

@Composable
private fun StatCard(
    value: String,
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(Dimens.radiusLg)

    Card(
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = White),
        border = BorderStroke(Dimens.borderWidth, BorderBeige),
        elevation = CardDefaults.cardElevation(defaultElevation = Dimens.cardElevation)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconBadge(
                icon = icon,
                background = IconBeige,
                tint = WalnutBrown,
                size = 38.dp
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SalarySummaryCard(summary: SalarySummaryDto, onClick: () -> Unit) {
    val refPeriod = summary.periodeAcuan?.takeIf { it.isNotBlank() }?.let { PeriodHelper.label(it) }

    SectionCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.dash_salary_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ForestGreen,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = stringResource(R.string.dash_view_detail),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = WalnutBrown
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = WalnutBrown,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.height(Dimens.spaceMd))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.dash_salary_paid),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = CurrencyFormatter.rupiah(summary.totalDibayar),
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.dash_salary_paid_count, summary.jumlahSudahDibayar),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            Box(
                modifier = Modifier
                    .padding(horizontal = Dimens.spaceMd)
                    .width(Dimens.borderWidth)
                    .height(44.dp)
                    .background(LightBeige)
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (refPeriod != null) {
                        stringResource(R.string.dash_salary_unpaid, refPeriod)
                    } else {
                        stringResource(R.string.status_unpaid)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.dash_salary_unpaid_count, summary.jumlahBelumDibayar),
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (summary.jumlahBelumDibayar > 0) AmberText else ForestGreen,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
private fun LowStockCard(data: DashboardResponse, onClick: () -> Unit) {
    val isAllSafe = data.stokRendah.isEmpty()

    SectionCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.dash_stock_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ForestGreen,
                modifier = Modifier.weight(1f)
            )
            StatusChip(
                text = stringResource(
                    if (isAllSafe) R.string.dash_stock_safe_badge else R.string.dash_stock_low_badge
                ),
                tone = if (isAllSafe) StatusTone.SUCCESS else StatusTone.WARNING
            )
        }

        Spacer(modifier = Modifier.height(Dimens.spaceSm))

        if (isAllSafe) {
            Text(
                text = stringResource(R.string.dash_stock_all_ok),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        } else {
            data.stokRendah.take(LOW_STOCK_PREVIEW_COUNT).forEachIndexed { index, item ->
                if (index > 0) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = Dimens.spaceSm),
                        thickness = Dimens.borderWidth,
                        color = LightBeige
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.namaBarang.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(Dimens.spaceSm))
                    Text(
                        text = stringResource(
                            R.string.dash_stock_remaining,
                            item.jumlahStok,
                            item.satuan.orEmpty()
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (item.jumlahStok <= 0) ErrorRed else AmberText,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun IncomeChartCard(
    total: Double,
    periodLabel: String,
    points: List<ChartPointDto>,
    onReportClick: () -> Unit
) {
    val peakValue = points.maxOfOrNull { it.total } ?: 0.0

    SectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.dash_chart_tag),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.6.sp,
                color = WalnutBrown,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = stringResource(R.string.dash_view_report),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = WalnutBrown,
                modifier = Modifier.clickable(onClick = onReportClick)
            )
        }

        Spacer(modifier = Modifier.height(Dimens.spaceXs))
        Text(
            text = stringResource(R.string.dash_chart_title),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(Dimens.spaceMd))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = CurrencyFormatter.rupiah(total),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = stringResource(R.string.dash_chart_total_caption, periodLabel),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(ForestGreen, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(Dimens.spaceXs))
                    Text(
                        text = stringResource(R.string.dash_legend_income),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                if (points.isNotEmpty() && peakValue > 0.0) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.dash_chart_peak, CurrencyFormatter.rupiah(peakValue)),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = WalnutBrown,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(Dimens.spaceLg))

        if (points.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimens.chartHeight)
                    .background(WarmCream, RoundedCornerShape(Dimens.radiusMd)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.dash_chart_empty),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = Dimens.spaceLg)
                )
            }
        } else {
            IncomeBarChart(points = points)
        }
    }
}

// Grafik batang ForestGreen dengan label sumbu horizontal adaptif agar tidak menumpuk
@Composable
private fun IncomeBarChart(points: List<ChartPointDto>) {
    val maxValue = points.maxOfOrNull { it.total }?.takeIf { it > 0.0 } ?: 1.0
    val labelStride = if (points.size <= Dimens.chartMaxLabels) {
        1
    } else {
        ceil(points.size.toFloat() / CHART_TARGET_LABELS).toInt().coerceAtLeast(1)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimens.chartBarMaxHeight + 8.dp),
            horizontalArrangement = Arrangement.spacedBy(Dimens.chartBarGap),
            verticalAlignment = Alignment.Bottom
        ) {
            points.forEach { point ->
                val fraction = (point.total / maxValue).toFloat().coerceIn(Dimens.chartMinBarFraction, 1f)
                val isPeak = point.total == maxValue
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(Dimens.chartBarMaxHeight * fraction)
                        .background(
                            color = if (isPeak) ForestGreen else ForestGreen.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp, bottomStart = 2.dp, bottomEnd = 2.dp)
                        )
                )
            }
        }

        HorizontalDivider(thickness = Dimens.borderWidth, color = LightBeige)

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Dimens.chartBarGap)
        ) {
            points.forEachIndexed { index, point ->
                val showLabel = index % labelStride == 0 || index == points.lastIndex
                Text(
                    text = if (showLabel) point.label.orEmpty().takeLast(2) else "",
                    style = MaterialTheme.typography.labelMedium,
                    fontSize = 10.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun DashboardScreenPreview() {
    KelolaCutTheme {
        DashboardScreen(
            state = DashboardUiState(data = DashboardResponse()),
            periods = PeriodHelper.dashboardOptions(),
            onPeriodSelected = {},
            onRetry = {},
            onIncomeClick = {},
            onExpenseClick = {},
            onReportClick = {},
            onSalaryClick = {},
            onInventoryClick = {},
            onProfileClick = {},
            onBarberClick = {}
        )
    }
}
