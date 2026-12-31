package com.example.kelolacut.ui.screens.income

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
import com.example.kelolacut.ui.components.DateField
import com.example.kelolacut.ui.components.DropdownWithCustomField
import com.example.kelolacut.ui.components.KelolaCutTopBar
import com.example.kelolacut.ui.components.PaymentMethodSelector
import com.example.kelolacut.ui.components.RupiahVisualTransformation
import com.example.kelolacut.ui.theme.BorderBeige
import com.example.kelolacut.ui.theme.Dimens
import com.example.kelolacut.ui.theme.ForestGreen
import com.example.kelolacut.ui.theme.WarmCream
import com.example.kelolacut.ui.theme.White
import com.example.kelolacut.ui.viewmodel.income.IncomeUiState

// Tinggi kolom catatan (jumlah baris)
private const val NOTE_MIN_LINES = 3

// Formulir tambah dan ubah pemasukan (form.id == null berarti tambah baru)
@Composable
fun IncomeFormScreen(
    state: IncomeUiState,
    onBackClick: () -> Unit,
    onSumberChange: (String) -> Unit,
    onJumlahChange: (String) -> Unit,
    onTanggalChange: (String) -> Unit,
    onMetodeChange: (String) -> Unit,
    onCatatanChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onSumberPresetSelected: (String) -> Unit = onSumberChange,
    onSumberOtherSelected: () -> Unit = {}
) {
    val form = state.form
    val titleRes = if (form.id == null) R.string.income_add_title else R.string.income_edit_title
    val sourcePresets = listOf(
        stringResource(R.string.income_src_haircut),
        stringResource(R.string.income_src_grooming),
        stringResource(R.string.income_src_treatment),
        stringResource(R.string.income_src_product)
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

                DropdownWithCustomField(
                    label = stringResource(R.string.income_field_source),
                    presets = sourcePresets,
                    selectedValue = form.sumber,
                    isCustom = form.isCustomSumber,
                    onPresetSelected = onSumberPresetSelected,
                    onOtherSelected = onSumberOtherSelected,
                    onCustomValueChange = onSumberChange,
                    customLabel = stringResource(R.string.income_field_source_custom),
                    customPlaceholder = stringResource(R.string.income_hint_source_custom),
                    errorText = form.sumberErrorRes?.let { stringResource(it) }
                )

                Spacer(modifier = Modifier.height(Dimens.spaceMd))

                AppTextField(
                    label = stringResource(R.string.field_amount),
                    value = form.jumlah,
                    onValueChange = onJumlahChange,
                    placeholder = stringResource(R.string.income_hint_amount),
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
                    label = stringResource(R.string.income_field_method),
                    selectedMethod = form.metode,
                    onMethodSelected = onMetodeChange
                )

                Spacer(modifier = Modifier.height(Dimens.spaceMd))

                AppTextField(
                    label = stringResource(R.string.field_note),
                    value = form.catatan,
                    onValueChange = onCatatanChange,
                    placeholder = stringResource(R.string.income_hint_note),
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
