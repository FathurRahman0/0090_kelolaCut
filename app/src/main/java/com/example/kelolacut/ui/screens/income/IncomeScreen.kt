package com.example.kelolacut.ui.screens.income

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kelolacut.R
import com.example.kelolacut.data.remote.dto.response.IncomeDto
import com.example.kelolacut.ui.components.CategoryBreakdownCard
import com.example.kelolacut.ui.components.ConfirmDialog
import com.example.kelolacut.ui.components.EmptyView
import com.example.kelolacut.ui.components.ErrorView
import com.example.kelolacut.ui.components.KelolaCutTopBar
import com.example.kelolacut.ui.components.LoadingView
import com.example.kelolacut.ui.components.PeriodSelector
import com.example.kelolacut.ui.components.RecordCard
import com.example.kelolacut.ui.components.SearchField
import com.example.kelolacut.ui.components.SummaryTotalCard
import com.example.kelolacut.ui.components.displayLabel
import com.example.kelolacut.ui.theme.Dimens
import com.example.kelolacut.ui.theme.ForestGreen
import com.example.kelolacut.ui.theme.WarmCream
import com.example.kelolacut.ui.theme.White
import com.example.kelolacut.ui.viewmodel.income.IncomeUiState
import com.example.kelolacut.utils.CurrencyFormatter
import com.example.kelolacut.utils.DateFormatter
import com.example.kelolacut.utils.FilterPeriod

@Composable
fun IncomeScreen(
    state: IncomeUiState,
    periods: List<FilterPeriod>,
    onBackClick: () -> Unit,
    onSearchChange: (String) -> Unit,
    onPeriodSelected: (FilterPeriod) -> Unit,
    onAddClick: () -> Unit,
    onEditClick: (IncomeDto) -> Unit,
    onDeleteConfirmed: (IncomeDto) -> Unit,
    onRetry: () -> Unit
) {
    var pendingDelete by remember { mutableStateOf<IncomeDto?>(null) }
    val separator = stringResource(R.string.list_separator)
    val errorMessage = state.errorMessage
    val periodLabel = state.period.displayLabel()
    val periodLabels = periods.map { it.displayLabel() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = Dimens.screenPadding,
                end = Dimens.screenPadding,
                top = Dimens.spaceLg,
                bottom = Dimens.listFabClearance
            ),
            verticalArrangement = Arrangement.spacedBy(Dimens.spaceMd)
        ) {
            item {
                KelolaCutTopBar(
                    title = stringResource(R.string.income_title),
                    onBackClick = onBackClick
                )
            }

            item {
                PeriodSelector(
                    selectedLabel = periodLabel,
                    options = periodLabels,
                    onSelected = { index -> onPeriodSelected(periods[index]) }
                )
            }

            item {
                SummaryTotalCard(
                    label = stringResource(R.string.income_total),
                    value = CurrencyFormatter.rupiah(state.total),
                    subtitle = stringResource(R.string.record_count_period, state.items.size, periodLabel)
                )
            }

            if (state.items.isNotEmpty()) {
                item {
                    CategoryBreakdownCard(
                        title = stringResource(R.string.income_breakdown_title),
                        rawEntries = state.items.map { it.sumber.orEmpty() to it.jumlah }
                    )
                }
            }

            item {
                Text(
                    text = stringResource(R.string.income_history_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen,
                    modifier = Modifier.padding(top = Dimens.spaceXs)
                )
            }

            item {
                SearchField(
                    value = state.search,
                    onValueChange = onSearchChange,
                    hint = stringResource(R.string.income_search_hint)
                )
            }

            when {
                state.isLoading && state.items.isEmpty() -> item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        LoadingView()
                    }
                }
                state.items.isEmpty() && errorMessage != null -> item {
                    ErrorView(message = errorMessage, onRetry = onRetry)
                }
                state.items.isEmpty() -> item {
                    EmptyView(text = stringResource(R.string.income_empty))
                }
                else -> items(items = state.items, key = { it.idIncome }) { income ->
                    val subtitle = listOf(
                        DateFormatter.toDisplayShort(income.tanggal.orEmpty()),
                        income.metodePembayaran.orEmpty()
                    ).filter { it.isNotBlank() }.joinToString(separator)

                    RecordCard(
                        title = income.sumber.orEmpty(),
                        subtitle = subtitle,
                        amount = CurrencyFormatter.rupiah(income.jumlah),
                        onEdit = { onEditClick(income) },
                        onDelete = { pendingDelete = income }
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = onAddClick,
            containerColor = ForestGreen,
            contentColor = White,
            shape = RoundedCornerShape(16.dp),
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = 2.dp,
                pressedElevation = 4.dp
            ),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(Dimens.screenPadding)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = stringResource(R.string.cd_add)
            )
        }
    }

    pendingDelete?.let { income ->
        ConfirmDialog(
            title = stringResource(R.string.income_delete_title),
            message = stringResource(
                R.string.income_delete_message,
                income.sumber.orEmpty(),
                CurrencyFormatter.rupiah(income.jumlah)
            ),
            confirmText = stringResource(R.string.action_delete_confirm),
            isDestructive = true,
            onConfirm = {
                pendingDelete = null
                onDeleteConfirmed(income)
            },
            onDismiss = { pendingDelete = null }
        )
    }
}
