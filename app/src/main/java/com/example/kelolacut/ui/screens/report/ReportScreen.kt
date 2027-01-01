package com.example.kelolacut.ui.screens.report

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kelolacut.R
import com.example.kelolacut.data.remote.dto.response.ExpenseDto
import com.example.kelolacut.data.remote.dto.response.IncomeDto
import com.example.kelolacut.data.remote.dto.response.ReportSummaryDto
import com.example.kelolacut.ui.components.DateField
import com.example.kelolacut.ui.components.ErrorView
import com.example.kelolacut.ui.components.KelolaCutTopBar
import com.example.kelolacut.ui.components.PeriodSelector
import com.example.kelolacut.ui.components.StatusChip
import com.example.kelolacut.ui.components.StatusTone
import com.example.kelolacut.ui.components.displayLabel
import com.example.kelolacut.ui.theme.BorderBeige
import com.example.kelolacut.ui.theme.ChartBrown
import com.example.kelolacut.ui.theme.Dimens
import com.example.kelolacut.ui.theme.ErrorRed
import com.example.kelolacut.ui.theme.ForestGreen
import com.example.kelolacut.ui.theme.IconBeige
import com.example.kelolacut.ui.theme.LightBeige
import com.example.kelolacut.ui.theme.TextPrimary
import com.example.kelolacut.ui.theme.TextSecondary
import com.example.kelolacut.ui.theme.WalnutBrown
import com.example.kelolacut.ui.theme.WarmCream
import com.example.kelolacut.ui.theme.White
import com.example.kelolacut.ui.viewmodel.report.ReportUiState
import com.example.kelolacut.utils.CurrencyFormatter
import com.example.kelolacut.utils.DateFormatter
import com.example.kelolacut.utils.FilterPeriod
import com.example.kelolacut.utils.PeriodHelper
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

private const val CUSTOM_RANGE_INDEX = 2
private const val SINGLE_MONTH_MAX_DATES = 8
private val LoadingBlockHeight = Dimens.chartHeight * 2

private data class CashflowBucket(
    val label: String,
    val income: Double,
    val expense: Double
)

// Laporan per periode (FR-60): mendukung Bulan ini, Tahun ini, bulan sebelumnya, dan Rentang tanggal khusus
@Composable
fun ReportScreen(
    state: ReportUiState,
    periods: List<FilterPeriod>,
    onBackClick: () -> Unit,
    onPeriodSelected: (FilterPeriod) -> Unit,
    onRetry: () -> Unit
) {
    val data = state.data
    val errorMessage = state.errorMessage
    val separator = stringResource(R.string.list_separator)
    var showCustomDialog by remember { mutableStateOf(false) }

    val customLabel = stringResource(R.string.period_custom_range)
    val baseLabels = periods.map { it.displayLabel() }
    val insertAt = CUSTOM_RANGE_INDEX.coerceAtMost(baseLabels.size)
    val dropdownOptions = baseLabels.toMutableList().apply { add(insertAt, customLabel) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .padding(horizontal = Dimens.screenPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.spaceMd),
        contentPadding = PaddingValues(top = Dimens.spaceLg, bottom = Dimens.bottomBarHeight)
    ) {
        item {
            KelolaCutTopBar(
                title = stringResource(R.string.report_title),
                onBackClick = onBackClick
            )
        }

        item {
            PeriodSelector(
                selectedLabel = state.period.displayLabel(),
                options = dropdownOptions,
                onSelected = { index ->
                    when {
                        index == insertAt -> showCustomDialog = true
                        index < insertAt -> onPeriodSelected(periods[index])
                        else -> onPeriodSelected(periods[index - 1])
                    }
                }
            )
        }

        when {
            data == null && state.isLoading -> item { LoadingBlock() }
            data == null && errorMessage != null -> item { ErrorView(message = errorMessage, onRetry = onRetry) }
            data != null -> {
                val summary = data.ringkasan ?: ReportSummaryDto()
                val incomes = data.pemasukan?.items.orEmpty()
                val expenses = data.pengeluaran?.items.orEmpty()
                val payments = data.gaji?.items.orEmpty()

                item {
                    SummaryCardsRow(summary = summary)
                }

                item {
                    NetProfitCard(summary = summary)
                }

                item {
                    CashflowCard(
                        incomes = incomes,
                        expenses = expenses,
                        period = state.period
                    )
                }

                item {
                    ReportSectionCard(
                        title = stringResource(R.string.report_income_section),
                        count = incomes.size,
                        total = data.pemasukan?.total ?: 0.0,
                        isEmpty = incomes.isEmpty(),
                        icon = Icons.Outlined.AccountBalanceWallet,
                        headerBackground = ForestGreen.copy(alpha = 0.08f),
                        iconContainerColor = ForestGreen.copy(alpha = 0.14f),
                        accentColor = ForestGreen
                    ) {
                        incomes.forEachIndexed { index, income ->
                            if (index > 0) {
                                HorizontalDivider(thickness = Dimens.borderWidth, color = LightBeige)
                            }
                            ReportItemRow(
                                title = income.sumber.orEmpty(),
                                subtitle = listOf(
                                    DateFormatter.toDisplayShort(income.tanggal.orEmpty()),
                                    income.metodePembayaran.orEmpty()
                                ).filter { it.isNotBlank() }.joinToString(separator),
                                amount = CurrencyFormatter.rupiah(income.jumlah)
                            )
                        }
                    }
                }

                item {
                    ReportSectionCard(
                        title = stringResource(R.string.report_expense_section),
                        count = expenses.size,
                        total = data.pengeluaran?.total ?: 0.0,
                        isEmpty = expenses.isEmpty(),
                        icon = Icons.Outlined.Receipt,
                        headerBackground = ChartBrown.copy(alpha = 0.10f),
                        iconContainerColor = ChartBrown.copy(alpha = 0.18f),
                        accentColor = WalnutBrown
                    ) {
                        expenses.forEachIndexed { index, expense ->
                            if (index > 0) {
                                HorizontalDivider(thickness = Dimens.borderWidth, color = LightBeige)
                            }
                            ReportItemRow(
                                title = expense.namaPengeluaran.orEmpty(),
                                subtitle = listOf(
                                    DateFormatter.toDisplayShort(expense.tanggal.orEmpty()),
                                    expense.kategori.orEmpty()
                                ).filter { it.isNotBlank() }.joinToString(separator),
                                amount = CurrencyFormatter.rupiah(expense.jumlah)
                            )
                        }
                    }
                }

                item {
                    ReportSectionCard(
                        title = stringResource(R.string.report_salary_section),
                        count = payments.size,
                        total = data.gaji?.total ?: 0.0,
                        isEmpty = payments.isEmpty(),
                        icon = Icons.Outlined.Payments,
                        headerBackground = WarmCream,
                        iconContainerColor = IconBeige,
                        accentColor = ForestGreen
                    ) {
                        payments.forEachIndexed { index, payment ->
                            if (index > 0) {
                                HorizontalDivider(thickness = Dimens.borderWidth, color = LightBeige)
                            }
                            ReportItemRow(
                                title = payment.nama.orEmpty(),
                                subtitle = listOf(
                                    stringResource(
                                        R.string.history_item_period,
                                        PeriodHelper.labelFromDate(payment.periodeGaji)
                                    ),
                                    stringResource(
                                        R.string.history_item_paid,
                                        DateFormatter.toDisplayShort(payment.tanggalPembayaran.orEmpty())
                                    )
                                ).joinToString(separator),
                                amount = CurrencyFormatter.rupiah(payment.jumlahGaji)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCustomDialog) {
        val defaultStart = state.period.start ?: PeriodHelper.todayApi()
        val defaultEnd = state.period.end ?: PeriodHelper.todayApi()
        CustomDateRangeDialog(
            initialStart = defaultStart,
            initialEnd = defaultEnd,
            onDismiss = { showCustomDialog = false },
            onApply = { start, end ->
                showCustomDialog = false
                onPeriodSelected(FilterPeriod.Custom(start = start, end = end))
            }
        )
    }
}

@Composable
private fun LoadingBlock() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(LoadingBlockHeight),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = ForestGreen)
    }
}

@Composable
private fun SummaryCardsRow(summary: ReportSummaryDto) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Dimens.spaceMd)
    ) {
        HeroMetricCard(
            label = stringResource(R.string.report_total_income),
            value = CurrencyFormatter.rupiah(summary.totalPemasukan),
            modifier = Modifier.weight(1f)
        )
        HeroMetricCard(
            label = stringResource(R.string.report_total_expense),
            value = CurrencyFormatter.rupiah(summary.totalPengeluaran),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun HeroMetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(Dimens.radiusLg),
        colors = CardDefaults.cardColors(containerColor = ForestGreen),
        elevation = CardDefaults.cardElevation(defaultElevation = Dimens.cardElevation)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = White.copy(alpha = Dimens.mutedAlpha),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Bold,
                color = White,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun NetProfitCard(summary: ReportSummaryDto) {
    val marginPercent = if (summary.totalPemasukan > 0.0) {
        val raw = (summary.keuntunganBersih / summary.totalPemasukan) * 100.0
        if (raw.isFinite()) raw.roundToInt() else 0
    } else {
        0
    }
    val isProfitNegative = summary.keuntunganBersih < 0.0

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimens.radiusLg),
        colors = CardDefaults.cardColors(containerColor = White),
        border = BorderStroke(Dimens.borderWidth, BorderBeige),
        elevation = CardDefaults.cardElevation(defaultElevation = Dimens.cardElevation)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.spaceLg, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.report_profit),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = CurrencyFormatter.rupiah(summary.keuntunganBersih),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isProfitNegative) ErrorRed else ForestGreen,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(Dimens.spaceMd))
            StatusChip(
                text = stringResource(R.string.report_margin_pill, marginPercent),
                tone = when {
                    isProfitNegative -> StatusTone.DANGER
                    summary.totalPemasukan > 0.0 -> StatusTone.SUCCESS
                    else -> StatusTone.NEUTRAL
                }
            )
        }
    }
}

@Composable
private fun CashflowCard(
    incomes: List<IncomeDto>,
    expenses: List<ExpenseDto>,
    period: FilterPeriod
) {
    val weekPrefix = stringResource(R.string.report_week_bucket)
    val buckets = remember(incomes, expenses, period, weekPrefix) {
        buildCashflowBuckets(incomes, expenses, period, weekPrefix)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimens.radiusLg),
        colors = CardDefaults.cardColors(containerColor = White),
        border = BorderStroke(Dimens.borderWidth, BorderBeige),
        elevation = CardDefaults.cardElevation(defaultElevation = Dimens.cardElevation)
    ) {
        Column(modifier = Modifier.padding(Dimens.spaceLg)) {
            Text(
                text = stringResource(R.string.report_cashflow_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ForestGreen
            )
            Text(
                text = stringResource(R.string.report_cashflow_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(Dimens.spaceMd))

            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.spaceLg)) {
                LegendItem(color = ForestGreen, label = stringResource(R.string.report_legend_income))
                LegendItem(color = ChartBrown, label = stringResource(R.string.report_legend_expense))
            }

            Spacer(modifier = Modifier.height(Dimens.spaceLg))

            if (buckets.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .background(WarmCream, RoundedCornerShape(Dimens.radiusMd)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.report_cashflow_empty),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = Dimens.spaceLg)
                    )
                }
            } else {
                GroupedBarChart(buckets = buckets)
            }
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, CircleShape)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
    }
}

@Composable
private fun GroupedBarChart(buckets: List<CashflowBucket>) {
    val maxValue = buckets.maxOfOrNull { maxOf(it.income, it.expense) }?.takeIf { it > 0.0 } ?: 1.0

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimens.chartBarMaxHeight + 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            buckets.forEach { bucket ->
                val incFraction = if (bucket.income > 0.0) {
                    (bucket.income / maxValue).toFloat().coerceIn(Dimens.chartMinBarFraction, 1f)
                } else {
                    0f
                }
                val expFraction = if (bucket.expense > 0.0) {
                    (bucket.expense / maxValue).toFloat().coerceIn(Dimens.chartMinBarFraction, 1f)
                } else {
                    0f
                }

                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Box(
                        modifier = Modifier
                            .width(10.dp)
                            .height(Dimens.chartBarMaxHeight * incFraction)
                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                            .background(ForestGreen)
                    )
                    Box(
                        modifier = Modifier
                            .width(10.dp)
                            .height(Dimens.chartBarMaxHeight * expFraction)
                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                            .background(ChartBrown)
                    )
                }
            }
        }

        HorizontalDivider(thickness = Dimens.borderWidth, color = LightBeige)

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            buckets.forEach { bucket ->
                Text(
                    text = bucket.label,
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

private fun buildCashflowBuckets(
    incomes: List<IncomeDto>,
    expenses: List<ExpenseDto>,
    period: FilterPeriod,
    weekFormat: String
): List<CashflowBucket> {
    if (incomes.isEmpty() && expenses.isEmpty()) return emptyList()

    val localeId = Locale.forLanguageTag("id-ID")
    val incomeDates = incomes.mapNotNull { inc -> parseSafeDate(inc.tanggal)?.let { it to inc.jumlah } }
    val expenseDates = expenses.mapNotNull { exp -> parseSafeDate(exp.tanggal)?.let { it to exp.jumlah } }
    val allDates = incomeDates.map { it.first } + expenseDates.map { it.first }
    if (allDates.isEmpty()) return emptyList()

    val distinctMonths = allDates.map { "${it.year}-${it.monthValue.toString().padStart(2, '0')}" }.distinct().sorted()
    val useMonthly = period == FilterPeriod.ThisYear || distinctMonths.size > 1

    if (useMonthly) {
        val incMap = incomeDates.groupBy { d ->
            "${d.first.year}-${d.first.monthValue.toString().padStart(2, '0')}"
        }.mapValues { (_, list) -> list.sumOf { it.second } }

        val expMap = expenseDates.groupBy { d ->
            "${d.first.year}-${d.first.monthValue.toString().padStart(2, '0')}"
        }.mapValues { (_, list) -> list.sumOf { it.second } }

        return distinctMonths.takeLast(12).map { ymKey ->
            val monthNum = ymKey.substringAfter("-").toIntOrNull() ?: 1
            val monthShort = java.time.Month.of(monthNum).getDisplayName(TextStyle.SHORT, localeId)
            CashflowBucket(
                label = monthShort,
                income = incMap[ymKey] ?: 0.0,
                expense = expMap[ymKey] ?: 0.0
            )
        }
    }

    val distinctDays = allDates.map { it.dayOfMonth }.distinct().sorted()
    return if (distinctDays.size <= SINGLE_MONTH_MAX_DATES) {
        val incMap = incomeDates.groupBy { it.first.dayOfMonth }.mapValues { (_, list) -> list.sumOf { it.second } }
        val expMap = expenseDates.groupBy { it.first.dayOfMonth }.mapValues { (_, list) -> list.sumOf { it.second } }
        distinctDays.map { day ->
            CashflowBucket(
                label = day.toString().padStart(2, '0'),
                income = incMap[day] ?: 0.0,
                expense = expMap[day] ?: 0.0
            )
        }
    } else {
        val weekOf: (LocalDate) -> Int = { ((it.dayOfMonth - 1) / 7) + 1 }
        val weeks = allDates.map(weekOf).distinct().sorted()
        val incMap = incomeDates.groupBy { weekOf(it.first) }.mapValues { (_, list) -> list.sumOf { it.second } }
        val expMap = expenseDates.groupBy { weekOf(it.first) }.mapValues { (_, list) -> list.sumOf { it.second } }
        weeks.map { week ->
            CashflowBucket(
                label = String.format(localeId, weekFormat, week),
                income = incMap[week] ?: 0.0,
                expense = expMap[week] ?: 0.0
            )
        }
    }
}

private fun parseSafeDate(raw: String?): LocalDate? = try {
    raw?.take(10)?.let { LocalDate.parse(it) }
} catch (_: Exception) {
    null
}

@Composable
private fun ReportSectionCard(
    title: String,
    count: Int,
    total: Double,
    isEmpty: Boolean,
    icon: ImageVector,
    headerBackground: Color,
    iconContainerColor: Color,
    accentColor: Color,
    content: @Composable () -> Unit
) {
    val cardShape = RoundedCornerShape(Dimens.radiusLg)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape),
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = White),
        border = BorderStroke(Dimens.borderWidth, BorderBeige),
        elevation = CardDefaults.cardElevation(defaultElevation = Dimens.cardElevation)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerBackground)
                    .padding(horizontal = Dimens.spaceLg, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(iconContainerColor, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(Dimens.iconSm)
                    )
                }
                Spacer(modifier = Modifier.width(Dimens.spaceMd))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.record_count_only, count),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(Dimens.spaceMd))
                Text(
                    text = CurrencyFormatter.rupiah(total),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    softWrap = false
                )
            }

            HorizontalDivider(
                thickness = 1.dp,
                color = BorderBeige
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(White)
                    .padding(
                        horizontal = Dimens.spaceLg,
                        vertical = if (isEmpty) Dimens.spaceLg else Dimens.spaceSm
                    )
            ) {
                if (isEmpty) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(WarmCream, RoundedCornerShape(Dimens.radiusMd))
                            .padding(vertical = Dimens.spaceLg, horizontal = Dimens.spaceMd),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.report_empty_section),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    content()
                }
            }
        }
    }
}

@Composable
private fun ReportItemRow(
    title: String,
    subtitle: String,
    amount: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Dimens.spaceMd),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle.isNotBlank()) {
                Spacer(modifier = Modifier.height(Dimens.spaceXs))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(modifier = Modifier.width(Dimens.spaceMd))
        Text(
            text = amount,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary,
            textAlign = TextAlign.End,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun CustomDateRangeDialog(
    initialStart: String,
    initialEnd: String,
    onDismiss: () -> Unit,
    onApply: (String, String) -> Unit
) {
    var startDate by remember { mutableStateOf(initialStart) }
    var endDate by remember { mutableStateOf(initialEnd) }
    var isInvalid by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = White,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.imePadding(),
        title = {
            Text(
                text = stringResource(R.string.report_custom_dialog_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = ForestGreen
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.spaceMd)) {
                DateField(
                    label = stringResource(R.string.report_custom_start),
                    dateApi = startDate,
                    onDateChange = {
                        startDate = it
                        isInvalid = false
                    }
                )
                DateField(
                    label = stringResource(R.string.report_custom_end),
                    dateApi = endDate,
                    onDateChange = {
                        endDate = it
                        isInvalid = false
                    }
                )
                if (isInvalid) {
                    Text(
                        text = stringResource(R.string.report_custom_invalid_range),
                        style = MaterialTheme.typography.bodySmall,
                        color = ErrorRed
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val start = parseSafeDate(startDate)
                    val end = parseSafeDate(endDate)
                    if (start != null && end != null && start <= end) {
                        onApply(start.toString(), end.toString())
                    } else {
                        isInvalid = true
                    }
                }
            ) {
                Text(
                    text = stringResource(R.string.action_apply),
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.action_cancel),
                    color = TextSecondary
                )
            }
        }
    )
}
