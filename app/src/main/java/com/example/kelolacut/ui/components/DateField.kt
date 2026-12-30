package com.example.kelolacut.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.unit.dp
import com.example.kelolacut.R
import com.example.kelolacut.ui.theme.BorderBeige
import com.example.kelolacut.ui.theme.Dimens
import com.example.kelolacut.ui.theme.ForestGreen
import com.example.kelolacut.ui.theme.LightBeige
import com.example.kelolacut.ui.theme.TextPrimary
import com.example.kelolacut.ui.theme.TextSecondary
import com.example.kelolacut.ui.theme.WalnutBrown
import com.example.kelolacut.ui.theme.White
import com.example.kelolacut.utils.DateFormatter
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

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
