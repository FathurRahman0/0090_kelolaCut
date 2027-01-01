package com.example.kelolacut.ui.screens.inventory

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.kelolacut.R
import com.example.kelolacut.data.remote.ApiValues
import com.example.kelolacut.data.remote.dto.response.ItemDto
import com.example.kelolacut.data.remote.dto.response.MovementDto
import com.example.kelolacut.ui.components.AppTextField
import com.example.kelolacut.ui.components.ConfirmDialog
import com.example.kelolacut.ui.components.DateField
import com.example.kelolacut.ui.components.DropdownWithCustomField
import com.example.kelolacut.ui.components.EmptyView
import com.example.kelolacut.ui.components.ErrorView
import com.example.kelolacut.ui.components.KelolaCutTopBar
import com.example.kelolacut.ui.components.LoadingView
import com.example.kelolacut.ui.components.PaymentMethodSelector
import com.example.kelolacut.ui.components.RupiahVisualTransformation
import com.example.kelolacut.ui.components.StatusChip
import com.example.kelolacut.ui.components.StatusTone
import com.example.kelolacut.ui.theme.BorderBeige
import com.example.kelolacut.ui.theme.Dimens
import com.example.kelolacut.ui.theme.ErrorRed
import com.example.kelolacut.ui.theme.ForestGreen
import com.example.kelolacut.ui.theme.LightBeige
import com.example.kelolacut.ui.theme.SoftPeach
import com.example.kelolacut.ui.theme.TextPrimary
import com.example.kelolacut.ui.theme.TextSecondary
import com.example.kelolacut.ui.theme.WalnutBrown
import com.example.kelolacut.ui.theme.WarmCream
import com.example.kelolacut.ui.theme.White
import com.example.kelolacut.ui.viewmodel.inventory.InventoryUiState
import com.example.kelolacut.ui.viewmodel.inventory.StockForm
import com.example.kelolacut.ui.viewmodel.inventory.StockMode
import com.example.kelolacut.utils.CurrencyFormatter
import com.example.kelolacut.utils.DateFormatter

// Pengubah isi dialog stok (dari ViewModel)
class StockFormCallbacks(
    val onJumlahChange: (String) -> Unit,
    val onTanggalChange: (String) -> Unit,
    val onCatatanChange: (String) -> Unit,
    val onPurchaseChange: (Boolean) -> Unit,
    val onHargaChange: (String) -> Unit,
    val onMetodeChange: (String) -> Unit,
    val onReasonPresetSelected: (String) -> Unit = onCatatanChange,
    val onReasonOtherSelected: () -> Unit = {}
)

@Composable
fun InventoryDetailScreen(
    state: InventoryUiState,
    onBackClick: () -> Unit,
    onEditClick: (ItemDto) -> Unit,
    onDeleteConfirmed: (ItemDto) -> Unit,
    onOpenStockDialog: (StockMode) -> Unit,
    onSubmitStock: (StockMode, () -> Unit) -> Unit,
    stockCallbacks: StockFormCallbacks,
    onRetry: () -> Unit
) {
    val item = state.detail
    val errorMessage = state.errorMessage
    var stockMode by remember { mutableStateOf<StockMode?>(null) }
    var showDelete by remember { mutableStateOf(false) }
    val separator = stringResource(R.string.list_separator)

    if (item == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(WarmCream)
                .padding(horizontal = Dimens.screenPadding, vertical = Dimens.spaceLg)
        ) {
            KelolaCutTopBar(
                title = stringResource(R.string.inv_detail_title),
                onBackClick = onBackClick
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                if (state.isLoading) {
                    LoadingView()
                } else {
                    ErrorView(
                        message = errorMessage ?: stringResource(R.string.error_general),
                        onRetry = onRetry
                    )
                }
            }
        }
        return
    }

    val actionShape = RoundedCornerShape(Dimens.radiusMd)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .padding(horizontal = Dimens.screenPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.spaceMd),
        contentPadding = PaddingValues(vertical = Dimens.spaceLg)
    ) {
        item {
            KelolaCutTopBar(
                title = stringResource(R.string.inv_detail_title),
                onBackClick = onBackClick,
                actions = {
                    Box(
                        modifier = Modifier
                            .size(Dimens.backButtonSize)
                            .clip(actionShape)
                            .background(White, actionShape)
                            .border(Dimens.borderWidth, BorderBeige, actionShape)
                            .clickable { onEditClick(item) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = stringResource(R.string.action_edit),
                            tint = WalnutBrown,
                            modifier = Modifier.size(Dimens.iconSm)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(Dimens.backButtonSize)
                            .clip(actionShape)
                            .background(White, actionShape)
                            .border(Dimens.borderWidth, BorderBeige, actionShape)
                            .clickable { showDelete = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = stringResource(R.string.action_delete),
                            tint = ErrorRed,
                            modifier = Modifier.size(Dimens.iconSm)
                        )
                    }
                }
            )
        }

        item { ItemInfoCard(item = item) }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.spaceSm)) {
                if (!item.statusAktif) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SoftPeach, RoundedCornerShape(Dimens.radiusMd))
                            .padding(Dimens.spaceMd)
                    ) {
                        Text(
                            text = stringResource(R.string.inv_inactive_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = WalnutBrown
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.spaceMd)
                ) {
                    Button(
                        onClick = {
                            onOpenStockDialog(StockMode.IN)
                            stockMode = StockMode.IN
                        },
                        enabled = item.statusAktif,
                        modifier = Modifier
                            .weight(1f)
                            .height(Dimens.primaryButtonHeight),
                        shape = RoundedCornerShape(Dimens.radiusMd),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ForestGreen,
                            contentColor = White
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.inv_stock_in),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            onOpenStockDialog(StockMode.OUT)
                            stockMode = StockMode.OUT
                        },
                        enabled = item.statusAktif,
                        modifier = Modifier
                            .weight(1f)
                            .height(Dimens.primaryButtonHeight),
                        shape = RoundedCornerShape(Dimens.radiusMd),
                        border = BorderStroke(Dimens.borderWidth, BorderBeige),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = White,
                            contentColor = ForestGreen
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.inv_stock_out),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(Dimens.spaceXs))
            Text(
                text = stringResource(R.string.inv_history),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ForestGreen
            )
        }

        if (state.movements.isEmpty()) {
            item { EmptyView(text = stringResource(R.string.inv_history_empty)) }
        } else {
            items(items = state.movements, key = { it.idMovement }) { movement ->
                MovementCard(movement = movement, separator = separator)
            }
        }
    }

    stockMode?.let { mode ->
        StockDialog(
            mode = mode,
            form = state.stockForm,
            isSaving = state.isSaving,
            callbacks = stockCallbacks,
            onDismiss = { stockMode = null },
            onConfirm = {
                onSubmitStock(mode) { stockMode = null }
            }
        )
    }

    if (showDelete) {
        ConfirmDialog(
            title = stringResource(R.string.inv_delete_title),
            message = stringResource(R.string.inv_delete_message, item.namaBarang.orEmpty()),
            confirmText = stringResource(R.string.action_delete_confirm),
            isDestructive = true,
            onConfirm = {
                showDelete = false
                onDeleteConfirmed(item)
            },
            onDismiss = { showDelete = false }
        )
    }
}

@Composable
private fun ItemInfoCard(item: ItemDto) {
    val (badgeLabel, badgeTone) = when {
        !item.statusAktif -> stringResource(R.string.inv_tag_inactive) to StatusTone.NEUTRAL
        item.jumlahStok <= 0 -> stringResource(R.string.inv_tag_out) to StatusTone.DANGER
        item.stokRendah || item.jumlahStok <= item.stokMinimum -> stringResource(R.string.inv_tag_low_short) to StatusTone.WARNING
        else -> stringResource(R.string.inv_tag_safe) to StatusTone.SUCCESS
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimens.radiusLg),
        colors = CardDefaults.cardColors(containerColor = White),
        border = BorderStroke(Dimens.borderWidth, BorderBeige),
        elevation = CardDefaults.cardElevation(defaultElevation = Dimens.cardElevation)
    ) {
        Column(modifier = Modifier.padding(Dimens.spaceLg)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.namaBarang.orEmpty(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen
                    )
                    Text(
                        text = item.kategori.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Spacer(modifier = Modifier.width(Dimens.spaceSm))
                StatusChip(text = badgeLabel, tone = badgeTone)
            }

            Spacer(modifier = Modifier.height(Dimens.spaceMd))

            Text(
                text = stringResource(R.string.inv_current_stock_label),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Text(
                text = "${item.jumlahStok} ${item.satuan.orEmpty()}",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = ForestGreen,
                maxLines = 1,
                softWrap = false
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = Dimens.spaceMd),
                thickness = Dimens.borderWidth,
                color = LightBeige
            )

            InfoLine(
                label = stringResource(R.string.inv_info_min),
                value = "${item.stokMinimum} ${item.satuan.orEmpty()}"
            )
            Spacer(modifier = Modifier.height(Dimens.spaceSm))
            InfoLine(
                label = stringResource(R.string.inv_info_price),
                value = CurrencyFormatter.rupiah(item.hargaBeli)
            )
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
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
            color = TextPrimary,
            maxLines = 1,
            softWrap = false
        )
    }
}

// Riwayat pergerakan stok immutable (FR-35): menandai pergerakan yang tercatat sebagai pengeluaran
@Composable
private fun MovementCard(movement: MovementDto, separator: String) {
    val isIn = movement.jenisPergerakan == ApiValues.MOVEMENT_IN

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
                    text = stringResource(if (isIn) R.string.inv_move_in else R.string.inv_move_out),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = ForestGreen
                )
                Text(
                    text = listOf(
                        DateFormatter.toDisplayShort(movement.tanggal.orEmpty()),
                        movement.catatan.orEmpty()
                    ).filter { it.isNotBlank() }.joinToString(separator),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                if (movement.idExpense != null) {
                    Spacer(modifier = Modifier.height(Dimens.spaceSm))
                    StatusChip(
                        text = stringResource(R.string.inv_move_linked),
                        tone = StatusTone.INFO
                    )
                }
            }
            Spacer(modifier = Modifier.width(Dimens.spaceMd))
            Text(
                text = stringResource(
                    if (isIn) R.string.inv_move_qty_in else R.string.inv_move_qty_out,
                    movement.jumlah
                ),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = if (isIn) ForestGreen else ErrorRed,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

// Dialog catat stok masuk atau keluar dengan alasan terstruktur, chip metode pembayaran, .imePadding(), dan bebas ungu M3
@Composable
private fun StockDialog(
    mode: StockMode,
    form: StockForm,
    isSaving: Boolean,
    callbacks: StockFormCallbacks,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val reasonPresets = if (mode == StockMode.IN) {
        listOf(
            stringResource(R.string.stock_in_reason_restock),
            stringResource(R.string.stock_in_reason_purchase),
            stringResource(R.string.stock_in_reason_additional),
            stringResource(R.string.stock_reason_adjustment)
        )
    } else {
        listOf(
            stringResource(R.string.stock_out_reason_operational),
            stringResource(R.string.stock_out_reason_sold),
            stringResource(R.string.stock_out_reason_damaged),
            stringResource(R.string.stock_reason_adjustment)
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = White,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.imePadding(),
        title = {
            Text(
                text = stringResource(
                    if (mode == StockMode.IN) R.string.stock_in_title else R.string.stock_out_title
                ),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = ForestGreen
            )
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                AppTextField(
                    label = stringResource(R.string.stock_field_qty),
                    value = form.jumlah,
                    onValueChange = callbacks.onJumlahChange,
                    placeholder = stringResource(R.string.stock_hint_qty),
                    errorText = form.jumlahErrorRes?.let { stringResource(it) },
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(Dimens.spaceMd))

                DateField(
                    label = stringResource(R.string.field_date),
                    dateApi = form.tanggal,
                    onDateChange = callbacks.onTanggalChange
                )

                Spacer(modifier = Modifier.height(Dimens.spaceMd))

                DropdownWithCustomField(
                    label = stringResource(R.string.stock_field_note),
                    presets = reasonPresets,
                    selectedValue = form.catatan,
                    isCustom = form.isCustomCatatan,
                    onPresetSelected = callbacks.onReasonPresetSelected,
                    onOtherSelected = callbacks.onReasonOtherSelected,
                    onCustomValueChange = callbacks.onCatatanChange,
                    customLabel = stringResource(R.string.stock_field_note_custom),
                    customPlaceholder = stringResource(R.string.stock_hint_note_custom),
                    errorText = form.catatanErrorRes?.let { stringResource(it) }
                )

                if (mode == StockMode.IN) {
                    Spacer(modifier = Modifier.height(Dimens.spaceMd))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.stock_from_purchase),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = ForestGreen,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = form.dariPembelian,
                            onCheckedChange = callbacks.onPurchaseChange,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = White,
                                checkedTrackColor = ForestGreen,
                                uncheckedThumbColor = White,
                                uncheckedTrackColor = BorderBeige,
                                uncheckedBorderColor = BorderBeige
                            )
                        )
                    }

                    if (form.dariPembelian) {
                        Spacer(modifier = Modifier.height(Dimens.spaceMd))

                        AppTextField(
                            label = stringResource(R.string.stock_field_unit_price),
                            value = form.hargaSatuan,
                            onValueChange = callbacks.onHargaChange,
                            placeholder = stringResource(R.string.inv_hint_price),
                            errorText = form.hargaErrorRes?.let { stringResource(it) },
                            keyboardType = KeyboardType.Number,
                            prefix = stringResource(R.string.currency_prefix),
                            visualTransformation = remember { RupiahVisualTransformation() },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(Dimens.spaceMd))

                        PaymentMethodSelector(
                            label = stringResource(R.string.field_method),
                            selectedMethod = form.metode,
                            onMethodSelected = callbacks.onMetodeChange
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = !isSaving) {
                Text(
                    text = stringResource(R.string.action_record),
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
