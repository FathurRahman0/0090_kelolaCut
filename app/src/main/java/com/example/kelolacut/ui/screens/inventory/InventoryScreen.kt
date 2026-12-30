package com.example.kelolacut.ui.screens.inventory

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kelolacut.R
import com.example.kelolacut.data.remote.dto.response.ItemDto
import com.example.kelolacut.ui.components.EmptyView
import com.example.kelolacut.ui.components.ErrorView
import com.example.kelolacut.ui.components.KelolaCutFilterChip
import com.example.kelolacut.ui.components.KelolaCutTopBar
import com.example.kelolacut.ui.components.LoadingView
import com.example.kelolacut.ui.components.SearchField
import com.example.kelolacut.ui.components.StatusChip
import com.example.kelolacut.ui.components.StatusTone
import com.example.kelolacut.ui.theme.AmberText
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
import com.example.kelolacut.ui.viewmodel.inventory.InventoryUiState
import com.example.kelolacut.utils.CurrencyFormatter

@Composable
fun InventoryScreen(
    state: InventoryUiState,
    onBackClick: () -> Unit,
    onSearchChange: (String) -> Unit,
    onLowStockToggle: (Boolean) -> Unit,
    onAddClick: () -> Unit,
    onItemClick: (ItemDto) -> Unit,
    onRetry: () -> Unit,
    onEditItemClick: (ItemDto) -> Unit = onItemClick
) {
    val errorMessage = state.errorMessage
    val summarySource = if (state.allItems.isNotEmpty()) state.allItems else state.items
    val totalCount = summarySource.size
    val outCount = summarySource.count { it.statusAktif && it.jumlahStok <= 0 }
    val lowCount = summarySource.count {
        it.statusAktif && it.jumlahStok > 0 && (it.stokRendah || it.jumlahStok <= it.stokMinimum)
    }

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
                        title = stringResource(R.string.inv_title),
                        onBackClick = onBackClick
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.inv_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            item {
                InventoryStatsCard(
                    total = totalCount,
                    low = lowCount,
                    out = outCount
                )
            }

            item {
                SearchField(
                    value = state.search,
                    onValueChange = onSearchChange,
                    hint = stringResource(R.string.inv_search_hint)
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(Dimens.spaceSm)) {
                    KelolaCutFilterChip(
                        label = stringResource(R.string.inv_filter_all),
                        selected = !state.onlyLowStock,
                        onClick = { onLowStockToggle(false) }
                    )
                    KelolaCutFilterChip(
                        label = stringResource(R.string.inv_filter_low),
                        selected = state.onlyLowStock,
                        onClick = { onLowStockToggle(true) }
                    )
                }
            }

            when {
                state.isLoading && state.items.isEmpty() -> item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        LoadingView()
                    }
                }
                state.items.isEmpty() && errorMessage != null -> item {
                    ErrorView(message = errorMessage, onRetry = onRetry)
                }
                state.items.isEmpty() -> item {
                    EmptyView(text = stringResource(R.string.inv_empty))
                }
                else -> items(items = state.items, key = { it.idItem }) { item ->
                    ItemCard(
                        item = item,
                        onEditClick = { onEditItemClick(item) },
                        onStockClick = { onItemClick(item) }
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
}

@Composable
private fun InventoryStatsCard(total: Int, low: Int, out: Int) {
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
            InvStatColumn(stringResource(R.string.inv_total_items), total, ForestGreen, Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .width(Dimens.borderWidth)
                    .height(36.dp)
                    .background(BorderBeige)
            )
            InvStatColumn(stringResource(R.string.inv_stat_low), low, if (low > 0) AmberText else ForestGreen, Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .width(Dimens.borderWidth)
                    .height(36.dp)
                    .background(BorderBeige)
            )
            InvStatColumn(stringResource(R.string.inv_stat_out), out, if (out > 0) ErrorRed else ForestGreen, Modifier.weight(1f))
        }
    }
}

@Composable
private fun InvStatColumn(label: String, value: Int, valueColor: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = valueColor,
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

@Composable
private fun ItemCard(
    item: ItemDto,
    onEditClick: () -> Unit,
    onStockClick: () -> Unit
) {
    val shape = RoundedCornerShape(Dimens.radiusLg)
    val separator = stringResource(R.string.list_separator)
    val unit = item.satuan.orEmpty()

    val (badgeLabel, badgeTone) = when {
        !item.statusAktif -> stringResource(R.string.inv_tag_inactive) to StatusTone.NEUTRAL
        item.jumlahStok <= 0 -> stringResource(R.string.inv_tag_out) to StatusTone.DANGER
        item.stokRendah || item.jumlahStok <= item.stokMinimum -> stringResource(R.string.inv_tag_low_short) to StatusTone.WARNING
        else -> stringResource(R.string.inv_tag_safe) to StatusTone.SUCCESS
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onStockClick),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = White),
        border = BorderStroke(Dimens.borderWidth, BorderBeige),
        elevation = CardDefaults.cardElevation(defaultElevation = Dimens.cardElevation)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(IconBeige, RoundedCornerShape(Dimens.radiusMd)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Inventory2,
                        contentDescription = null,
                        tint = WalnutBrown,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(Dimens.spaceMd))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.namaBarang.orEmpty(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.kategori.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(Dimens.spaceSm))

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = item.jumlahStok.toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            !item.statusAktif -> TextSecondary
                            item.jumlahStok <= 0 -> ErrorRed
                            item.stokRendah || item.jumlahStok <= item.stokMinimum -> AmberText
                            else -> ForestGreen
                        },
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = unit,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = listOf(
                        stringResource(R.string.inv_price_per_unit, CurrencyFormatter.rupiah(item.hargaBeli), unit),
                        stringResource(R.string.inv_min_stock_short, item.stokMinimum, unit)
                    ).joinToString(separator),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(Dimens.spaceSm))
                StatusChip(text = badgeLabel, tone = badgeTone)
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                thickness = Dimens.borderWidth,
                color = LightBeige
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimens.spaceSm)
            ) {
                OutlinedButton(
                    onClick = onEditClick,
                    modifier = Modifier
                        .weight(0.9f)
                        .height(Dimens.compactButtonHeight),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(Dimens.borderWidth, BorderBeige),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ForestGreen)
                ) {
                    Text(
                        text = stringResource(R.string.inv_btn_edit_item),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                OutlinedButton(
                    onClick = onStockClick,
                    modifier = Modifier
                        .weight(1.2f)
                        .height(Dimens.compactButtonHeight),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(Dimens.borderWidth, BorderBeige),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ForestGreen)
                ) {
                    Text(
                        text = stringResource(R.string.inv_btn_stock_io),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}
