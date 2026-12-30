package com.example.kelolacut.ui.screens.barber

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.kelolacut.R
import com.example.kelolacut.domain.model.Barber
import com.example.kelolacut.ui.components.BarberAvatar
import com.example.kelolacut.ui.components.EmptyView
import com.example.kelolacut.ui.components.ErrorView
import com.example.kelolacut.ui.components.KelolaCutFilterChip
import com.example.kelolacut.ui.components.KelolaCutTopBar
import com.example.kelolacut.ui.components.LoadingView
import com.example.kelolacut.ui.components.SearchField
import com.example.kelolacut.ui.components.StatusChip
import com.example.kelolacut.ui.components.StatusTone
import com.example.kelolacut.ui.theme.BorderBeige
import com.example.kelolacut.ui.theme.Dimens
import com.example.kelolacut.ui.theme.ForestGreen
import com.example.kelolacut.ui.theme.TextSecondary
import com.example.kelolacut.ui.theme.WalnutBrown
import com.example.kelolacut.ui.theme.WarmCream
import com.example.kelolacut.ui.theme.White
import com.example.kelolacut.ui.viewmodel.barber.BarberStatusFilter
import com.example.kelolacut.ui.viewmodel.barber.BarberUiState
import com.example.kelolacut.utils.CurrencyFormatter
import com.example.kelolacut.utils.DateFormatter

@Composable
fun BarberScreen(
    state: BarberUiState,
    onBackClick: () -> Unit,
    onSearchChange: (String) -> Unit,
    onFilterChange: (BarberStatusFilter) -> Unit,
    onAddClick: () -> Unit,
    onBarberClick: (Barber) -> Unit,
    onRetry: () -> Unit
) {
    val visible = state.visibleBarbers
    val activeCount = state.barbers.count { it.isActive }
    val errorMessage = state.errorMessage
    val isFiltering = state.search.isNotBlank() || state.statusFilter != BarberStatusFilter.ALL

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
                Column(modifier = Modifier.fillMaxWidth()) {
                    KelolaCutTopBar(
                        title = stringResource(R.string.barber_title),
                        onBackClick = onBackClick
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.barber_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            item {
                StatsCard(
                    total = state.barbers.size,
                    active = activeCount,
                    inactive = state.barbers.size - activeCount
                )
            }

            item {
                SearchField(
                    value = state.search,
                    onValueChange = onSearchChange,
                    hint = stringResource(R.string.barber_search_hint)
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(Dimens.spaceSm)) {
                    KelolaCutFilterChip(
                        label = stringResource(R.string.filter_status_all),
                        selected = state.statusFilter == BarberStatusFilter.ALL,
                        onClick = { onFilterChange(BarberStatusFilter.ALL) }
                    )
                    KelolaCutFilterChip(
                        label = stringResource(R.string.filter_status_active),
                        selected = state.statusFilter == BarberStatusFilter.ACTIVE,
                        onClick = { onFilterChange(BarberStatusFilter.ACTIVE) }
                    )
                    KelolaCutFilterChip(
                        label = stringResource(R.string.filter_status_inactive),
                        selected = state.statusFilter == BarberStatusFilter.INACTIVE,
                        onClick = { onFilterChange(BarberStatusFilter.INACTIVE) }
                    )
                }
            }

            when {
                state.isLoading && state.barbers.isEmpty() -> item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        LoadingView()
                    }
                }
                state.barbers.isEmpty() && errorMessage != null -> item {
                    ErrorView(message = errorMessage, onRetry = onRetry)
                }
                visible.isEmpty() -> item {
                    EmptyView(
                        text = stringResource(
                            if (isFiltering) R.string.barber_not_found_hint else R.string.barber_empty_hint
                        )
                    )
                }
                else -> items(items = visible, key = { it.id }) { barber ->
                    BarberItem(barber = barber, onClick = { onBarberClick(barber) })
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
                contentDescription = stringResource(R.string.cd_add_barber)
            )
        }
    }
}

@Composable
private fun StatsCard(total: Int, active: Int, inactive: Int) {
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
                .padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatColumn(stringResource(R.string.barber_stat_total), total, Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .width(Dimens.borderWidth)
                    .height(36.dp)
                    .background(BorderBeige)
            )
            StatColumn(stringResource(R.string.barber_stat_active), active, Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .width(Dimens.borderWidth)
                    .height(36.dp)
                    .background(BorderBeige)
            )
            StatColumn(stringResource(R.string.barber_stat_inactive), inactive, Modifier.weight(1f))
        }
    }
}

@Composable
private fun StatColumn(label: String, value: Int, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = ForestGreen,
            maxLines = 1,
            softWrap = false
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            maxLines = 1
        )
    }
}

// Kartu karyawan wajib menampilkan nama, foto/avatar, status, gaji berlaku (FR-24), dan tanggal bergabung
@Composable
private fun BarberItem(barber: Barber, onClick: () -> Unit) {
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
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BarberAvatar(photoUrl = barber.photoUrl, name = barber.name, size = 52.dp)

            Spacer(modifier = Modifier.width(Dimens.spaceMd))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = barber.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(
                        R.string.barber_card_salary,
                        CurrencyFormatter.rupiah(barber.currentSalary)
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = WalnutBrown,
                    maxLines = 1,
                    softWrap = false
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(
                        R.string.barber_joined,
                        DateFormatter.toDisplayShort(barber.joinDate)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(Dimens.spaceSm))

            StatusChip(
                text = stringResource(
                    if (barber.isActive) R.string.status_active else R.string.status_inactive
                ),
                tone = if (barber.isActive) StatusTone.SUCCESS else StatusTone.NEUTRAL
            )
        }
    }
}
