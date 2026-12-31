package com.example.kelolacut.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.kelolacut.R
import com.example.kelolacut.ui.theme.BorderBeige
import com.example.kelolacut.ui.theme.Dimens
import com.example.kelolacut.ui.theme.ErrorRed
import com.example.kelolacut.ui.theme.ForestGreen
import com.example.kelolacut.ui.theme.LightBeige
import com.example.kelolacut.ui.theme.TextPrimary
import com.example.kelolacut.ui.theme.TextSecondary
import com.example.kelolacut.ui.theme.WalnutBrown
import com.example.kelolacut.ui.theme.White
import com.example.kelolacut.utils.CurrencyFormatter
import com.example.kelolacut.utils.DateFormatter
import com.example.kelolacut.utils.FilterPeriod
import com.example.kelolacut.utils.PeriodHelper
import kotlin.math.roundToInt

// === SUMMARY TOTAL CARD ===
// Kartu hero hijau berisi total utama dan catatan opsional
@Composable
fun SummaryTotalCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimens.radiusXl),
        colors = CardDefaults.cardColors(containerColor = ForestGreen),
        elevation = CardDefaults.cardElevation(defaultElevation = Dimens.cardElevation)
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = White.copy(alpha = Dimens.mutedAlpha)
            )
            Spacer(modifier = Modifier.height(Dimens.spaceXs))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = White,
                maxLines = 1,
                softWrap = false
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(Dimens.spaceXs))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = White.copy(alpha = Dimens.mutedAlpha),
                    maxLines = 1
                )
            }
        }
    }
}

// === CATEGORY BREAKDOWN CARD ===
private const val MAX_DIRECT_CATEGORIES = 5
private const val TOP_CATEGORIES_COUNT = 4

private data class BreakdownEntry(
    val label: String,
    val amount: Double,
    val fraction: Float,
    val percent: Int
)

// Kartu ringkasan proporsi per kategori/sumber dengan progress bar horizontal WalnutBrown di atas LightBeige
@Composable
fun CategoryBreakdownCard(
    title: String,
    rawEntries: List<Pair<String, Double>>,
    modifier: Modifier = Modifier
) {
    val otherLabel = stringResource(R.string.category_other)

    val entries = remember(rawEntries, otherLabel) {
        val grouped = rawEntries
            .filter { it.second > 0.0 }
            .groupBy { it.first.trim().ifBlank { otherLabel } }
            .map { (key, list) -> key to list.sumOf { it.second } }
            .sortedByDescending { it.second }

        val total = grouped.sumOf { it.second }
        if (grouped.isEmpty() || total <= 0.0) {
            emptyList()
        } else {
            val condensed = if (grouped.size > MAX_DIRECT_CATEGORIES) {
                val top = grouped.take(TOP_CATEGORIES_COUNT)
                val restSum = grouped.drop(TOP_CATEGORIES_COUNT).sumOf { it.second }
                top + (otherLabel to restSum)
            } else {
                grouped
            }
            condensed.map { (label, amount) ->
                val ratio = (amount / total).coerceIn(0.0, 1.0)
                BreakdownEntry(
                    label = label,
                    amount = amount,
                    fraction = ratio.toFloat(),
                    percent = (ratio * 100.0).roundToInt()
                )
            }
        }
    }

    if (entries.isEmpty()) return

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimens.radiusLg),
        colors = CardDefaults.cardColors(containerColor = White),
        border = BorderStroke(Dimens.borderWidth, BorderBeige),
        elevation = CardDefaults.cardElevation(defaultElevation = Dimens.cardElevation)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.spaceLg),
            verticalArrangement = Arrangement.spacedBy(Dimens.spaceMd)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ForestGreen
            )

            entries.forEach { entry ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = entry.label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(Dimens.spaceSm))
                        Text(
                            text = "${CurrencyFormatter.rupiah(entry.amount)} (${stringResource(R.string.percentage_format, entry.percent)})",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = WalnutBrown,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(CircleShape)
                            .background(LightBeige)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(entry.fraction.coerceIn(0.04f, 1f))
                                .height(7.dp)
                                .clip(CircleShape)
                                .background(WalnutBrown)
                        )
                    }
                }
            }
        }
    }
}

// === RECORD CARD ===
// Kartu satu catatan keuangan flat dengan border BorderBeige dan tombol ubah/hapus kotak tipis
@Composable
fun RecordCard(
    title: String,
    subtitle: String,
    amount: String,
    modifier: Modifier = Modifier,
    tag: String? = null,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    val actionShape = RoundedCornerShape(10.dp)

    Card(
        modifier = modifier.fillMaxWidth(),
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
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = ForestGreen,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (tag != null) {
                    Spacer(modifier = Modifier.height(Dimens.spaceSm))
                    StatusChip(text = tag, tone = StatusTone.INFO)
                }
            }

            Spacer(modifier = Modifier.width(Dimens.spaceMd))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = amount,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen,
                    maxLines = 1,
                    softWrap = false
                )
                if (onEdit != null || onDelete != null) {
                    Spacer(modifier = Modifier.height(Dimens.spaceSm))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (onEdit != null) {
                            Box(
                                modifier = Modifier
                                    .size(Dimens.actionButtonSize)
                                    .clip(actionShape)
                                    .background(White, actionShape)
                                    .border(Dimens.borderWidth, BorderBeige, actionShape)
                                    .clickable(onClick = onEdit),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = stringResource(R.string.action_edit),
                                    tint = WalnutBrown,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        if (onDelete != null) {
                            Box(
                                modifier = Modifier
                                    .size(Dimens.actionButtonSize)
                                    .clip(actionShape)
                                    .background(White, actionShape)
                                    .border(Dimens.borderWidth, BorderBeige, actionShape)
                                    .clickable(onClick = onDelete),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = stringResource(R.string.action_delete),
                                    tint = ErrorRed,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// === PERIOD LABELS ===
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

// === PERIOD SELECTOR ===
// Kartu pemilih periode satu baris: label muted di kiri, nilai terpilih bold ForestGreen + chevron di kanan
@Composable
fun PeriodSelector(
    selectedLabel: String,
    options: List<String>,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    label: String = stringResource(R.string.filter_period)
) {
    var expanded by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(16.dp)

    Box(modifier = modifier.fillMaxWidth()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .clickable(enabled = options.isNotEmpty()) { expanded = true },
            shape = shape,
            colors = CardDefaults.cardColors(containerColor = White),
            border = BorderStroke(Dimens.borderWidth, BorderBeige),
            elevation = CardDefaults.cardElevation(defaultElevation = Dimens.cardElevation)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.spaceLg, vertical = Dimens.spaceMd),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(Dimens.spaceSm))
                Text(
                    text = selectedLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(Dimens.spaceXs))
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = stringResource(R.string.cd_pick_period),
                    tint = ForestGreen,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = White
        ) {
            options.forEachIndexed { index, option ->
                val isCurrent = option == selectedLabel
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
                        expanded = false
                        onSelected(index)
                    }
                )
            }
        }
    }
}
