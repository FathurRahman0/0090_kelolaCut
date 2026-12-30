package com.example.kelolacut.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.kelolacut.R
import com.example.kelolacut.utils.DateFormatter
import com.example.kelolacut.utils.FilterPeriod
import com.example.kelolacut.utils.PeriodHelper

// Label pilihan filter periode: teks dari strings.xml atau nama bulan dari sistem
@Composable
fun FilterPeriod.displayLabel(): String = when (this) {
    FilterPeriod.All -> stringResource(R.string.filter_all_periods)
    FilterPeriod.ThisMonth -> stringResource(R.string.period_this_month)
    FilterPeriod.ThisYear -> stringResource(R.string.period_this_year)
    is FilterPeriod.Month -> PeriodHelper.label(periode)
    is FilterPeriod.Custom -> stringResource(
        R.string.period_custom_display,
        DateFormatter.toDisplayShort(start),
        DateFormatter.toDisplayShort(end)
    )
}
