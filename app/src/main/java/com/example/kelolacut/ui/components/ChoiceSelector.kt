package com.example.kelolacut.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kelolacut.R
import com.example.kelolacut.ui.theme.Dimens
import com.example.kelolacut.ui.theme.TextSecondary

// Memetakan nilai tersimpan ke daftar preset (case-insensitive) atau menandainya sebagai input kustom (Lainnya)
fun resolvePresetOrCustom(rawValue: String, presets: List<String>): Pair<String, Boolean> {
    val trimmed = rawValue.trim()
    if (trimmed.isEmpty()) return "" to false
    val matched = presets.firstOrNull { it.equals(trimmed, ignoreCase = true) }
    return if (matched != null) matched to false else trimmed to true
}

// Pemilih metode pembayaran berbasis chip 1-tap. Menjaga nilai lama jika tidak ada di preset (mode Edit).
@Composable
fun PaymentMethodSelector(
    label: String,
    selectedMethod: String,
    onMethodSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val presets = listOf(
        stringResource(R.string.pay_method_cash),
        stringResource(R.string.pay_method_qris),
        stringResource(R.string.pay_method_transfer),
        stringResource(R.string.pay_method_debit)
    )
    val trimmedSelected = selectedMethod.trim()
    val displayOptions = if (
        trimmedSelected.isNotEmpty() && presets.none { it.equals(trimmedSelected, ignoreCase = true) }
    ) {
        presets + trimmedSelected
    } else {
        presets
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Dimens.spaceSm),
            verticalArrangement = Arrangement.spacedBy(Dimens.spaceSm)
        ) {
            displayOptions.forEach { option ->
                KelolaCutFilterChip(
                    label = option,
                    selected = option.equals(trimmedSelected, ignoreCase = true),
                    onClick = { if (enabled) onMethodSelected(option) }
                )
            }
        }
    }
}

// Dropdown dengan opsi terakhir "Lainnya" yang membuka kolom input kustom ringkas
@Composable
fun DropdownWithCustomField(
    label: String,
    presets: List<String>,
    selectedValue: String,
    isCustom: Boolean,
    onPresetSelected: (String) -> Unit,
    onOtherSelected: () -> Unit,
    onCustomValueChange: (String) -> Unit,
    customLabel: String,
    customPlaceholder: String,
    modifier: Modifier = Modifier,
    errorText: String? = null,
    enabled: Boolean = true
) {
    val otherLabel = stringResource(R.string.option_other)
    val options = presets + otherLabel

    Column(modifier = modifier.fillMaxWidth()) {
        DropdownField(
            label = label,
            value = if (isCustom) otherLabel else selectedValue,
            options = options,
            enabled = enabled,
            errorText = if (!isCustom) errorText else null,
            onSelected = { idx ->
                if (idx < presets.size) onPresetSelected(presets[idx]) else onOtherSelected()
            }
        )
        if (isCustom) {
            Spacer(modifier = Modifier.height(Dimens.spaceSm))
            AppTextField(
                label = customLabel,
                value = selectedValue,
                onValueChange = onCustomValueChange,
                placeholder = customPlaceholder,
                errorText = errorText,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
