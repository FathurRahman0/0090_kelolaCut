package com.example.kelolacut.ui.screens.expense

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.kelolacut.R
import com.example.kelolacut.data.remote.ApiValues
import com.example.kelolacut.data.remote.dto.response.ExpenseDto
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
import com.example.kelolacut.ui.theme.BorderBeige
import com.example.kelolacut.ui.theme.Dimens
import com.example.kelolacut.ui.theme.ForestGreen
import com.example.kelolacut.ui.theme.IconBeige
import com.example.kelolacut.ui.theme.TextPrimary
import com.example.kelolacut.ui.theme.TextSecondary
import com.example.kelolacut.ui.theme.WalnutBrown
import com.example.kelolacut.ui.theme.WarmCream
import com.example.kelolacut.ui.theme.White
import com.example.kelolacut.ui.viewmodel.expense.ExpenseUiState
import com.example.kelolacut.utils.CurrencyFormatter
import com.example.kelolacut.utils.DateFormatter
import com.example.kelolacut.utils.FilterPeriod

@Composable
fun ExpenseScreen(
    state: ExpenseUiState,
    periods: List<FilterPeriod>,
    onBackClick: () -> Unit,
    onSearchChange: (String) -> Unit,
    onPeriodSelected: (FilterPeriod) -> Unit,
    onCategorySelected: (String?) -> Unit,
    onAddClick: () -> Unit,
    onEditClick: (ExpenseDto) -> Unit,
    onDeleteConfirmed: (ExpenseDto) -> Unit,
    onRetry: () -> Unit,
    onSalaryClick: () -> Unit = {}
) {
    var pendingDelete by remember { mutableStateOf<ExpenseDto?>(null) }
    val separator = stringResource(R.string.list_separator)
    val allCategoriesLabel = stringResource(R.string.filter_all_categories)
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
                    title = stringResource(R.string.expense_title),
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
                    label = stringResource(R.string.expense_total),
                    value = CurrencyFormatter.rupiah(state.total),
                    subtitle = stringResource(R.string.record_count_period, state.items.size, periodLabel)
                )
            }

            // Kartu pintasan menuju Pembayaran Gaji
            item {
                SalaryShortcutCard(onClick = onSalaryClick)
            }

            if (state.items.isNotEmpty()) {
                item {
                    CategoryBreakdownCard(
                        title = stringResource(R.string.expense_breakdown_title),
                        rawEntries = state.items.map { it.kategori.orEmpty() to it.jumlah }
                    )
                }
            }

            // Header Riwayat pengeluaran + dropdown filter Kategori kompak di kanan
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = Dimens.spaceXs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.expense_history_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(Dimens.spaceSm))
                    CompactCategoryFilter(
                        selectedLabel = state.categoryFilter ?: allCategoriesLabel,
                        options = listOf(allCategoriesLabel) + state.categories,
                        onSelected = { index ->
                            onCategorySelected(if (index == 0) null else state.categories[index - 1])
                        }
                    )
                }
            }

            item {
                SearchField(
                    value = state.search,
                    onValueChange = onSearchChange,
                    hint = stringResource(R.string.expense_search_hint)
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
                    EmptyView(text = stringResource(R.string.expense_empty))
                }
                else -> items(items = state.items, key = { it.idExpense }) { expense ->
                    ExpenseItem(
                        expense = expense,
                        separator = separator,
                        onEdit = { onEditClick(expense) },
                        onDelete = { pendingDelete = expense }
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

    pendingDelete?.let { expense ->
        ConfirmDialog(
            title = stringResource(R.string.expense_delete_title),
            message = stringResource(
                R.string.expense_delete_message,
                expense.namaPengeluaran.orEmpty(),
                CurrencyFormatter.rupiah(expense.jumlah)
            ),
            confirmText = stringResource(R.string.action_delete_confirm),
            isDestructive = true,
            onConfirm = {
                pendingDelete = null
                onDeleteConfirmed(expense)
            },
            onDismiss = { pendingDelete = null }
        )
    }
}

@Composable
private fun SalaryShortcutCard(onClick: () -> Unit) {
    val shape = RoundedCornerShape(Dimens.radiusLg)

    Card(
        modifier = Modifier
            .fillMaxWidth()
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
                .padding(horizontal = Dimens.spaceLg, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(IconBeige, RoundedCornerShape(Dimens.radiusMd)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Payments,
                    contentDescription = null,
                    tint = WalnutBrown,
                    modifier = Modifier.size(Dimens.iconMd)
                )
            }
            Spacer(modifier = Modifier.width(Dimens.spaceMd))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.expense_shortcut_salary_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen
                )
                Text(
                    text = stringResource(R.string.expense_shortcut_salary_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = WalnutBrown
            )
        }
    }
}

@Composable
private fun CompactCategoryFilter(
    selectedLabel: String,
    options: List<String>,
    onSelected: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(10.dp)

    Box {
        Row(
            modifier = Modifier
                .clip(shape)
                .background(White, shape)
                .border(Dimens.borderWidth, BorderBeige, shape)
                .clickable(enabled = options.isNotEmpty()) { expanded = true }
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = selectedLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = ForestGreen,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = stringResource(R.string.field_category),
                tint = ForestGreen,
                modifier = Modifier.size(16.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = White
        ) {
            options.forEachIndexed { index, option ->
                val isCurrent = option == selectedLabel
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                            color = if (isCurrent) ForestGreen else TextPrimary
                        )
                    },
                    onClick = {
                        expanded = false
                        onSelected(index)
                    }
                )
            }
        }
    }
}

// Aturan FR-46: pengeluaran dari gaji tidak bisa diubah atau dihapus,
// dari pembelian stok hanya bisa diubah (4 field), selain itu bebas.
@Composable
private fun ExpenseItem(
    expense: ExpenseDto,
    separator: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val isSalary = expense.terhubung == ApiValues.LINKED_SALARY
    val isStock = expense.terhubung == ApiValues.LINKED_STOCK

    val subtitle = listOf(
        DateFormatter.toDisplayShort(expense.tanggal.orEmpty()),
        expense.kategori.orEmpty()
    ).filter { it.isNotBlank() }.joinToString(separator)

    val tag = when {
        isSalary -> stringResource(R.string.expense_tag_salary)
        isStock -> stringResource(R.string.expense_tag_stock)
        else -> null
    }

    RecordCard(
        title = expense.namaPengeluaran.orEmpty(),
        subtitle = subtitle,
        amount = CurrencyFormatter.rupiah(expense.jumlah),
        tag = tag,
        onEdit = if (isSalary) null else onEdit,
        onDelete = if (isSalary || isStock) null else onDelete
    )
}
