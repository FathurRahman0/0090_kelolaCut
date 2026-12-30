package com.example.kelolacut.ui.screens.salary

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.kelolacut.R
import com.example.kelolacut.data.remote.dto.response.SalaryPaymentDto
import com.example.kelolacut.ui.components.EmptyView
import com.example.kelolacut.ui.components.KelolaCutTopBar
import com.example.kelolacut.ui.components.LoadingView
import com.example.kelolacut.ui.components.PeriodSelector
import com.example.kelolacut.ui.components.SearchField
import com.example.kelolacut.ui.components.StatusChip
import com.example.kelolacut.ui.components.StatusTone
import com.example.kelolacut.ui.components.SummaryTotalCard
import com.example.kelolacut.ui.theme.BorderBeige
import com.example.kelolacut.ui.theme.Dimens
import com.example.kelolacut.ui.theme.ForestGreen
import com.example.kelolacut.ui.theme.TextSecondary
import com.example.kelolacut.ui.theme.WarmCream
import com.example.kelolacut.ui.theme.White
import com.example.kelolacut.ui.viewmodel.salary.SalaryUiState
import com.example.kelolacut.utils.CurrencyFormatter
import com.example.kelolacut.utils.DateFormatter
import com.example.kelolacut.utils.PeriodChoice
import com.example.kelolacut.utils.PeriodHelper

// Riwayat pembayaran gaji immutable dengan pencarian nama karyawan & filter periode (FR-52)
@Composable
fun SalaryHistoryScreen(
    state: SalaryUiState,
    onBackClick: () -> Unit,
    onSearchChange: (String) -> Unit,
    periods: List<PeriodChoice> = PeriodHelper.recentPeriods(),
    onPeriodSelected: (String?) -> Unit = {}
) {
    val allPeriodsLabel = stringResource(R.string.filter_all_periods)
    val selectedPeriodLabel = state.historyPeriode?.let { PeriodHelper.label(it) } ?: allPeriodsLabel
    val periodOptions = listOf(allPeriodsLabel) + periods.map { it.label }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .padding(horizontal = Dimens.screenPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.spaceMd),
        contentPadding = PaddingValues(top = Dimens.spaceLg, bottom = Dimens.spaceXl)
    ) {
        item {
            KelolaCutTopBar(
                title = stringResource(R.string.history_title),
                onBackClick = onBackClick
            )
        }

        item {
            PeriodSelector(
                selectedLabel = selectedPeriodLabel,
                options = periodOptions,
                onSelected = { index ->
                    onPeriodSelected(if (index == 0) null else periods[index - 1].value)
                }
            )
        }

        item {
            SearchField(
                value = state.historySearch,
                onValueChange = onSearchChange,
                hint = stringResource(R.string.history_search_hint)
            )
        }

        item {
            SummaryTotalCard(
                label = stringResource(R.string.history_total_label),
                value = CurrencyFormatter.rupiah(state.historyTotal),
                subtitle = stringResource(R.string.record_count_period, state.history.size, selectedPeriodLabel)
            )
        }

        item {
            Text(
                text = stringResource(R.string.history_list_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ForestGreen,
                modifier = Modifier.padding(top = Dimens.spaceXs)
            )
        }

        when {
            state.isHistoryLoading && state.history.isEmpty() -> item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    LoadingView()
                }
            }
            state.history.isEmpty() -> item {
                EmptyView(text = stringResource(R.string.history_empty))
            }
            else -> items(items = state.history, key = { it.idSalaryPayment }) { payment ->
                PaymentItem(payment)
            }
        }
    }
}

@Composable
private fun PaymentItem(payment: SalaryPaymentDto) {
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
                    text = payment.nama.orEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(
                        R.string.history_item_period,
                        PeriodHelper.labelFromDate(payment.periodeGaji)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Text(
                    text = stringResource(
                        R.string.history_item_paid,
                        DateFormatter.toDisplayShort(payment.tanggalPembayaran.orEmpty())
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(Dimens.spaceSm))
                StatusChip(
                    text = stringResource(R.string.status_paid),
                    tone = StatusTone.SUCCESS
                )
            }
            Spacer(modifier = Modifier.width(Dimens.spaceMd))
            Text(
                text = CurrencyFormatter.rupiah(payment.jumlahGaji),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ForestGreen,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}
