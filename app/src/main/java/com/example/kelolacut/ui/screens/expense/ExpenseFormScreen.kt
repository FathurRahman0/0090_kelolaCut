package com.example.kelolacut.ui.screens.expense

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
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
import com.example.kelolacut.data.remote.ApiValues
import com.example.kelolacut.ui.components.AppTextField
import com.example.kelolacut.ui.components.DateField
import com.example.kelolacut.ui.components.DropdownField
import com.example.kelolacut.ui.components.DropdownWithCustomField
import com.example.kelolacut.ui.components.KelolaCutTopBar
import com.example.kelolacut.ui.components.PaymentMethodSelector
import com.example.kelolacut.ui.components.RupiahVisualTransformation
import com.example.kelolacut.ui.theme.BorderBeige
import com.example.kelolacut.ui.theme.Dimens
import com.example.kelolacut.ui.theme.ForestGreen
import com.example.kelolacut.ui.theme.SoftPeach
import com.example.kelolacut.ui.theme.WalnutBrown
import com.example.kelolacut.ui.theme.WarmCream
import com.example.kelolacut.ui.theme.White
import com.example.kelolacut.ui.viewmodel.expense.ExpenseUiState

// Tinggi kolom catatan (jumlah baris)
private const val NOTE_MIN_LINES = 3

// Formulir tambah dan ubah pengeluaran (form.id == null berarti tambah baru)
@Composable
fun ExpenseFormScreen(
    state: ExpenseUiState,
    onBackClick: () -> Unit,
    onNamaChange: (String) -> Unit,
    onKategoriChange: (String) -> Unit,
    onJumlahChange: (String) -> Unit,
    onTanggalChange: (String) -> Unit,
    onMetodeChange: (String) -> Unit,
    onCatatanChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onKategoriOtherSelected: () -> Unit = {},
    onKategoriCustomChange: (String) -> Unit = onKategoriChange
) {
    val form = state.form
    val titleRes = if (form.id == null) R.string.expense_add_title else R.string.expense_edit_title
    // FR-46: pengeluaran dari pembelian stok hanya dapat mengubah 4 field (nominal, tanggal, metode, catatan)
    val isStockLinked = form.linked == ApiValues.LINKED_STOCK

    val systemLocked = setOf(
        stringResource(R.string.expense_sys_cat_salary).lowercase(),
        stringResource(R.string.expense_sys_cat_salary_alt).lowercase(),
        stringResource(R.string.expense_sys_cat_stock).lowercase()
    )
    val filteredServerCategories = state.categories.filter { it.trim().lowercase() !in systemLocked }
    val fallbackPresets = listOf(
        stringResource(R.string.expense_cat_operational),
        stringResource(R.string.expense_cat_utilities),
        stringResource(R.string.expense_cat_rent),
        stringResource(R.string.expense_cat_supplies),
        stringResource(R.string.expense_cat_maintenance)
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
                    text = stringResource(R.string.finance_form_card_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen
                )

                Spacer(modifier = Modifier.height(Dimens.spaceMd))

                AppTextField(
                    label = stringResource(R.string.expense_field_name),
                    value = form.nama,
                    onValueChange = onNamaChange,
                    placeholder = stringResource(R.string.expense_hint_name),
                    errorText = form.namaErrorRes?.let { stringResource(it) },
                    enabled = !isStockLinked,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(Dimens.spaceMd))

                when {
                    isStockLinked -> {
                        DropdownField(
                            label = stringResource(R.string.field_category),
                            value = form.kategori,
                            options = listOfNotNull(form.kategori.takeIf { it.isNotBlank() }),
                            onSelected = {},
                            enabled = false
                        )
                    }
                    filteredServerCategories.isNotEmpty() -> {
                        val displayCategories = if (
                            form.kategori.isNotBlank() &&
                            filteredServerCategories.none { it.equals(form.kategori.trim(), ignoreCase = true) }
                        ) {
                            listOf(form.kategori.trim()) + filteredServerCategories
                        } else {
                            filteredServerCategories
                        }
                        DropdownField(
                            label = stringResource(R.string.field_category),
                            value = form.kategori,
                            options = displayCategories,
                            onSelected = { index -> onKategoriChange(displayCategories[index]) },
                            errorText = form.kategoriErrorRes?.let { stringResource(it) }
                        )
                    }
                    else -> {
                        DropdownWithCustomField(
                            label = stringResource(R.string.field_category),
                            presets = fallbackPresets,
                            selectedValue = form.kategori,
                            isCustom = form.isCustomKategori,
                            onPresetSelected = onKategoriChange,
                            onOtherSelected = onKategoriOtherSelected,
                            onCustomValueChange = onKategoriCustomChange,
                            customLabel = stringResource(R.string.expense_field_category_custom),
                            customPlaceholder = stringResource(R.string.expense_hint_category_custom),
                            errorText = form.kategoriErrorRes?.let { stringResource(it) }
                        )
                    }
                }

                if (isStockLinked) {
                    Spacer(modifier = Modifier.height(Dimens.spaceSm))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SoftPeach, RoundedCornerShape(Dimens.radiusMd))
                            .padding(Dimens.spaceMd)
                    ) {
                        Text(
                            text = stringResource(R.string.expense_locked_stock_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = WalnutBrown
                        )
                    }
                }

                Spacer(modifier = Modifier.height(Dimens.spaceMd))

                AppTextField(
                    label = stringResource(R.string.field_amount),
                    value = form.jumlah,
                    onValueChange = onJumlahChange,
                    placeholder = stringResource(R.string.expense_hint_amount),
                    errorText = form.jumlahErrorRes?.let { stringResource(it) },
                    keyboardType = KeyboardType.Number,
                    prefix = stringResource(R.string.currency_prefix),
                    visualTransformation = remember { RupiahVisualTransformation() },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(Dimens.spaceMd))

                DateField(
                    label = stringResource(R.string.field_date),
                    dateApi = form.tanggal,
                    onDateChange = onTanggalChange
                )

                Spacer(modifier = Modifier.height(Dimens.spaceMd))

                PaymentMethodSelector(
                    label = stringResource(R.string.field_method),
                    selectedMethod = form.metode,
                    onMethodSelected = onMetodeChange
                )

                Spacer(modifier = Modifier.height(Dimens.spaceMd))

                AppTextField(
                    label = stringResource(R.string.field_note),
                    value = form.catatan,
                    onValueChange = onCatatanChange,
                    placeholder = stringResource(R.string.expense_hint_note),
                    singleLine = false,
                    minLines = NOTE_MIN_LINES,
                    modifier = Modifier.fillMaxWidth()
                )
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
