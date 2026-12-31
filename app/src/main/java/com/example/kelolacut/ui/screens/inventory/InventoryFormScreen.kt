package com.example.kelolacut.ui.screens.inventory

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import com.example.kelolacut.R
import com.example.kelolacut.ui.components.AppTextField
import com.example.kelolacut.ui.components.DropdownWithCustomField
import com.example.kelolacut.ui.components.KelolaCutTopBar
import com.example.kelolacut.ui.components.RupiahVisualTransformation
import com.example.kelolacut.ui.theme.BorderBeige
import com.example.kelolacut.ui.theme.Dimens
import com.example.kelolacut.ui.theme.ForestGreen
import com.example.kelolacut.ui.theme.WarmCream
import com.example.kelolacut.ui.theme.White
import com.example.kelolacut.ui.viewmodel.inventory.InventoryUiState

// Formulir tambah dan ubah barang, terbagi 2 kartu putih: Informasi Barang & Harga & Batas Stok
@Composable
fun InventoryFormScreen(
    state: InventoryUiState,
    onBackClick: () -> Unit,
    onNamaChange: (String) -> Unit,
    onKategoriChange: (String) -> Unit,
    onSatuanChange: (String) -> Unit,
    onHargaBeliChange: (String) -> Unit,
    onStokMinimumChange: (String) -> Unit,
    onJumlahStokChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onKategoriPresetSelected: (String) -> Unit = onKategoriChange,
    onKategoriOtherSelected: () -> Unit = {},
    onSatuanPresetSelected: (String) -> Unit = onSatuanChange,
    onSatuanOtherSelected: () -> Unit = {}
) {
    val form = state.form
    val isNew = form.id == null
    val titleRes = if (isNew) R.string.inv_add_title else R.string.inv_edit_title

    val categoryPresets = listOf(
        stringResource(R.string.inv_cat_hair_product),
        stringResource(R.string.inv_cat_shaving_tool),
        stringResource(R.string.inv_cat_supplies),
        stringResource(R.string.inv_cat_hygiene)
    )
    val unitPresets = listOf(
        stringResource(R.string.inv_unit_pcs),
        stringResource(R.string.inv_unit_bottle),
        stringResource(R.string.inv_unit_pack),
        stringResource(R.string.inv_unit_box),
        stringResource(R.string.inv_unit_unit),
        stringResource(R.string.inv_unit_tube)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimens.screenPadding, vertical = Dimens.spaceLg)
    ) {
        KelolaCutTopBar(
            title = stringResource(titleRes),
            onBackClick = onBackClick
        )

        Spacer(modifier = Modifier.height(Dimens.spaceLg))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(Dimens.radiusLg),
            colors = CardDefaults.cardColors(containerColor = White),
            border = BorderStroke(Dimens.borderWidth, BorderBeige),
            elevation = CardDefaults.cardElevation(defaultElevation = Dimens.cardElevation)
        ) {
            Column(modifier = Modifier.padding(Dimens.spaceLg)) {
                Text(
                    text = stringResource(R.string.inv_card_info_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen
                )

                Spacer(modifier = Modifier.height(Dimens.spaceMd))

                AppTextField(
                    label = stringResource(R.string.inv_field_name),
                    value = form.nama,
                    onValueChange = onNamaChange,
                    placeholder = stringResource(R.string.inv_hint_name),
                    errorText = form.namaErrorRes?.let { stringResource(it) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(Dimens.spaceMd))

                DropdownWithCustomField(
                    label = stringResource(R.string.inv_field_category),
                    presets = categoryPresets,
                    selectedValue = form.kategori,
                    isCustom = form.isCustomKategori,
                    onPresetSelected = onKategoriPresetSelected,
                    onOtherSelected = onKategoriOtherSelected,
                    onCustomValueChange = onKategoriChange,
                    customLabel = stringResource(R.string.inv_field_category_custom),
                    customPlaceholder = stringResource(R.string.inv_hint_category_custom),
                    errorText = form.kategoriErrorRes?.let { stringResource(it) }
                )

                Spacer(modifier = Modifier.height(Dimens.spaceMd))

                DropdownWithCustomField(
                    label = stringResource(R.string.inv_field_unit),
                    presets = unitPresets,
                    selectedValue = form.satuan,
                    isCustom = form.isCustomSatuan,
                    onPresetSelected = onSatuanPresetSelected,
                    onOtherSelected = onSatuanOtherSelected,
                    onCustomValueChange = onSatuanChange,
                    customLabel = stringResource(R.string.inv_field_unit_custom),
                    customPlaceholder = stringResource(R.string.inv_hint_unit_custom),
                    errorText = form.satuanErrorRes?.let { stringResource(it) }
                )
            }
        }

        Spacer(modifier = Modifier.height(Dimens.spaceMd))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(Dimens.radiusLg),
            colors = CardDefaults.cardColors(containerColor = White),
            border = BorderStroke(Dimens.borderWidth, BorderBeige),
            elevation = CardDefaults.cardElevation(defaultElevation = Dimens.cardElevation)
        ) {
            Column(modifier = Modifier.padding(Dimens.spaceLg)) {
                Text(
                    text = stringResource(R.string.inv_card_price_stock_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen
                )

                Spacer(modifier = Modifier.height(Dimens.spaceMd))

                AppTextField(
                    label = stringResource(R.string.inv_field_price),
                    value = form.hargaBeli,
                    onValueChange = onHargaBeliChange,
                    placeholder = stringResource(R.string.inv_hint_price),
                    keyboardType = KeyboardType.Number,
                    prefix = stringResource(R.string.currency_prefix),
                    visualTransformation = remember { RupiahVisualTransformation() },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(Dimens.spaceMd))

                AppTextField(
                    label = stringResource(R.string.inv_field_min),
                    value = form.stokMinimum,
                    onValueChange = onStokMinimumChange,
                    placeholder = stringResource(R.string.inv_hint_min),
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.fillMaxWidth()
                )

                if (isNew) {
                    Spacer(modifier = Modifier.height(Dimens.spaceMd))

                    AppTextField(
                        label = stringResource(R.string.inv_field_initial),
                        value = form.jumlahStok,
                        onValueChange = onJumlahStokChange,
                        placeholder = stringResource(R.string.inv_hint_initial),
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(Dimens.spaceXl))

        Button(
            onClick = onSaveClick,
            enabled = !state.isSaving,
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimens.primaryButtonHeight),
            shape = RoundedCornerShape(Dimens.radiusMd),
            colors = ButtonDefaults.buttonColors(
                containerColor = ForestGreen,
                contentColor = White
            )
        ) {
            Text(
                text = stringResource(R.string.action_save),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(Dimens.spaceLg))
    }
}
