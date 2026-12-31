package com.example.kelolacut.ui.components

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.kelolacut.R
import com.example.kelolacut.data.local.storage.PhotoStorage
import com.example.kelolacut.ui.theme.BorderBeige
import com.example.kelolacut.ui.theme.Dimens
import com.example.kelolacut.ui.theme.ErrorRed
import com.example.kelolacut.ui.theme.ForestGreen
import com.example.kelolacut.ui.theme.LightBeige
import com.example.kelolacut.ui.theme.SoftRed
import com.example.kelolacut.ui.theme.SoftTan
import com.example.kelolacut.ui.theme.TextPrimary
import com.example.kelolacut.ui.theme.TextSecondary
import com.example.kelolacut.ui.theme.WalnutBrown
import com.example.kelolacut.ui.theme.WarmCream
import com.example.kelolacut.ui.theme.White
import com.example.kelolacut.utils.DateFormatter
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.launch

// === RUPIAH VISUAL TRANSFORMATION ===
// Menampilkan pemisah ribuan titik otomatis (misal "250000" -> "250.000") tanpa mengubah nilai state asli
class RupiahVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        if (raw.isEmpty() || !raw.all { it.isDigit() }) {
            return TransformedText(text, OffsetMapping.Identity)
        }

        val length = raw.length
        val digitPositions = IntArray(length)
        val builder = StringBuilder(length + (length - 1) / 3)

        for (i in 0 until length) {
            if (i > 0 && (length - i) % 3 == 0) {
                builder.append('.')
            }
            digitPositions[i] = builder.length
            builder.append(raw[i])
        }

        val formatted = builder.toString()
        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val clamped = offset.coerceIn(0, length)
                val mapped = if (clamped == 0) 0 else digitPositions[clamped - 1] + 1
                return mapped.coerceIn(0, formatted.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                val clamped = offset.coerceIn(0, formatted.length)
                var digitsBefore = 0
                for (i in 0 until clamped) {
                    if (formatted[i].isDigit()) {
                        digitsBefore++
                    }
                }
                return digitsBefore.coerceIn(0, length)
            }
        }

        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }
}

// === APP TEXT FIELD ===
// Kolom isian formulir dengan label di atas, placeholder halus, pesan kesalahan di bawah, dan awalan opsional
@Composable
fun AppTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    errorText: String? = null,
    enabled: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    prefix: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(Dimens.spaceXs))

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            isError = errorText != null,
            singleLine = singleLine,
            minLines = if (singleLine) 1 else minLines,
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                color = if (enabled) TextPrimary else TextSecondary
            ),
            placeholder = placeholder?.let { text ->
                {
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary.copy(alpha = 0.6f)
                    )
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            visualTransformation = visualTransformation,
            prefix = prefix?.let { text ->
                {
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondary
                    )
                }
            },
            supportingText = errorText?.let { text ->
                {
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodySmall,
                        color = ErrorRed
                    )
                }
            },
            shape = RoundedCornerShape(Dimens.radiusMd),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = White,
                unfocusedContainerColor = White,
                disabledContainerColor = WarmCream,
                errorContainerColor = White,
                focusedBorderColor = ForestGreen,
                unfocusedBorderColor = BorderBeige,
                disabledBorderColor = LightBeige,
                errorBorderColor = ErrorRed,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                disabledTextColor = TextSecondary,
                cursorColor = ForestGreen,
                focusedPlaceholderColor = TextSecondary.copy(alpha = 0.5f),
                unfocusedPlaceholderColor = TextSecondary.copy(alpha = 0.6f),
                errorSupportingTextColor = ErrorRed
            )
        )
    }
}

// === AUTH TEXT FIELD ===
@Composable
fun KelolaCutTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    leadingIcon: ImageVector? = null,
    isPassword: Boolean = false,
    errorMessage: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next
) {
    var passwordVisible by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        // Label di atas kolom isian
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = White.copy(alpha = 0.85f)
        )
        Spacer(modifier = Modifier.height(4.dp))

        // Kolom transparan dengan garis di bawah untuk latar gelap Auth
        TextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    color = White.copy(alpha = 0.6f)
                )
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            leadingIcon = if (leadingIcon != null) {
                {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = AuthSand,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else null,
            trailingIcon = if (isPassword) {
                {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) {
                                Icons.Outlined.VisibilityOff
                            } else {
                                Icons.Outlined.Visibility
                            },
                            contentDescription = stringResource(
                                if (passwordVisible) R.string.cd_hide_password else R.string.cd_show_password
                            ),
                            tint = White.copy(alpha = 0.7f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            } else null,
            visualTransformation = if (isPassword && !passwordVisible) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = if (isPassword) KeyboardType.Password else keyboardType,
                imeAction = imeAction
            ),
            isError = errorMessage != null,
            supportingText = if (errorMessage != null) {
                { Text(errorMessage) }
            } else null,
            colors = TextFieldDefaults.colors(
                focusedTextColor = White,
                unfocusedTextColor = White,
                errorTextColor = White,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                errorContainerColor = Color.Transparent,
                cursorColor = AuthSand,
                focusedIndicatorColor = AuthSand,
                unfocusedIndicatorColor = White.copy(alpha = 0.35f),
                errorIndicatorColor = SoftRed,
                errorSupportingTextColor = SoftRed,
                errorLeadingIconColor = SoftRed
            )
        )
    }
}

// === SEARCH FIELD ===
// Kolom pencarian dengan ikon kaca pembesar dan tombol hapus saat terisi
@Composable
fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
        placeholder = {
            Text(
                text = hint,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary.copy(alpha = 0.7f)
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = stringResource(R.string.cd_search),
                tint = WalnutBrown,
                modifier = Modifier.size(20.dp)
            )
        },
        trailingIcon = if (value.isNotEmpty()) {
            {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.cd_clear_search),
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        } else null,
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = White,
            unfocusedContainerColor = White,
            focusedBorderColor = ForestGreen,
            unfocusedBorderColor = BorderBeige,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            cursorColor = ForestGreen,
            focusedPlaceholderColor = TextSecondary.copy(alpha = 0.55f),
            unfocusedPlaceholderColor = TextSecondary.copy(alpha = 0.7f)
        )
    )
}

// === DATE FIELD ===
// Kolom tanggal dengan pemilih tanggal bergaya palet natural (bebas ungu M3).
// dateApi dan hasilnya berformat YYYY-MM-DD.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateField(
    label: String,
    dateApi: String,
    onDateChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showPicker by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(Dimens.radiusMd)

    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(Dimens.spaceXs))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(shape)
                .background(White, shape)
                .border(Dimens.borderWidth, BorderBeige, shape)
                .clickable { showPicker = true }
                .padding(horizontal = Dimens.spaceLg),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = DateFormatter.toDisplayLong(dateApi),
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Outlined.CalendarToday,
                contentDescription = null,
                tint = WalnutBrown,
                modifier = Modifier.size(Dimens.iconSm)
            )
        }
    }

    if (showPicker) {
        val initialMillis = try {
            LocalDate.parse(dateApi).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        } catch (_: Exception) {
            null
        }
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        val pickerColors = DatePickerDefaults.colors(
            containerColor = White,
            titleContentColor = ForestGreen,
            headlineContentColor = ForestGreen,
            weekdayContentColor = TextSecondary,
            subheadContentColor = ForestGreen,
            navigationContentColor = ForestGreen,
            yearContentColor = TextPrimary,
            currentYearContentColor = ForestGreen,
            selectedYearContentColor = White,
            selectedYearContainerColor = ForestGreen,
            dayContentColor = TextPrimary,
            selectedDayContainerColor = ForestGreen,
            selectedDayContentColor = White,
            todayContentColor = ForestGreen,
            todayDateBorderColor = ForestGreen,
            dividerColor = LightBeige
        )

        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            colors = pickerColors,
            tonalElevation = 0.dp,
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            val picked = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                            onDateChange(picked.toString())
                        }
                        showPicker = false
                    }
                ) {
                    Text(
                        text = stringResource(R.string.action_pick_date),
                        color = ForestGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text(
                        text = stringResource(R.string.action_cancel),
                        color = TextSecondary
                    )
                }
            }
        ) {
            DatePicker(
                state = pickerState,
                colors = pickerColors
            )
        }
    }
}

// === DROPDOWN FIELD ===
// Kolom pilihan (dropdown). onSelected menerima nomor urut pilihan.
@Composable
fun DropdownField(
    label: String,
    value: String,
    options: List<String>,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    errorText: String? = null
) {
    var expanded by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(Dimens.radiusMd)
    val bgColor = if (enabled) White else WarmCream
    val borderColor = when {
        errorText != null -> ErrorRed
        enabled -> BorderBeige
        else -> LightBeige
    }

    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(Dimens.spaceXs))

        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(shape)
                    .background(bgColor, shape)
                    .border(Dimens.borderWidth, borderColor, shape)
                    .clickable(enabled = enabled && options.isNotEmpty()) { expanded = true }
                    .padding(horizontal = Dimens.spaceLg),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = value.ifBlank { stringResource(R.string.action_choose) },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (value.isBlank() || !enabled) TextSecondary else TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = if (enabled) ForestGreen else TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = White
            ) {
                options.forEachIndexed { index, option ->
                    val isCurrent = option == value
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
                            onSelected(index)
                            expanded = false
                        }
                    )
                }
            }
        }

        if (errorText != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = errorText,
                style = MaterialTheme.typography.bodySmall,
                color = ErrorRed
            )
        }
    }
}

// === FILTER CHIP ===
// Chip filter berbentuk pil: ForestGreen solid saat aktif, putih berborder BorderBeige saat nonaktif
@Composable
fun KelolaCutFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (selected) ForestGreen else White
    val borderColor = if (selected) ForestGreen else BorderBeige
    val textColor = if (selected) White else TextSecondary

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(bgColor, CircleShape)
            .border(Dimens.borderWidth, borderColor, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = textColor,
            maxLines = 1,
            softWrap = false
        )
    }
}

// === CHOICE SELECTOR ===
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

// === PHOTO PICKER FIELD ===
// Pemilih foto karyawan. Foto dipilih dari galeri, disimpan ke penyimpanan lokal aplikasi,
// lalu alamat filenya dikirim lewat onPhotoChanged (null = foto dihapus).
@Composable
fun PhotoPickerField(
    photoPath: String?,
    onPhotoChanged: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val storage = remember { PhotoStorage(context) }
    val scope = rememberCoroutineScope()

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val saved = storage.savePhoto(uri)
                if (saved == null) {
                    Toast.makeText(context, context.getString(R.string.photo_save_failed), Toast.LENGTH_LONG).show()
                } else {
                    // Foto lama dihapus supaya tidak menumpuk di penyimpanan
                    storage.deletePhoto(photoPath)
                    onPhotoChanged(saved)
                }
            }
        }
    }

    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.photo_label),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary
        )
        Spacer(modifier = Modifier.height(Dimens.spaceXs))

        Row(
            horizontalArrangement = Arrangement.spacedBy(Dimens.spaceLg),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(Dimens.photoSize)
                    .clip(RoundedCornerShape(Dimens.radiusMd))
                    .background(SoftTan),
                contentAlignment = Alignment.Center
            ) {
                if (photoPath.isNullOrBlank()) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = stringResource(R.string.cd_photo),
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(Dimens.iconLg)
                    )
                } else {
                    AsyncImage(
                        model = photoPath,
                        contentDescription = stringResource(R.string.cd_photo),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(Dimens.photoSize)
                    )
                }
            }

            Column {
                OutlinedButton(
                    onClick = {
                        launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                ) {
                    Text(
                        text = stringResource(
                            if (photoPath.isNullOrBlank()) R.string.photo_pick else R.string.photo_change
                        )
                    )
                }
                if (!photoPath.isNullOrBlank()) {
                    TextButton(
                        onClick = {
                            scope.launch {
                                storage.deletePhoto(photoPath)
                                onPhotoChanged(null)
                            }
                        }
                    ) {
                        Text(
                            text = stringResource(R.string.photo_remove),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}
