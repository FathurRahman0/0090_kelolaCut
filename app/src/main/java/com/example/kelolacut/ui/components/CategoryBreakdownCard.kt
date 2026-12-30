package com.example.kelolacut.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import com.example.kelolacut.ui.theme.ForestGreen
import com.example.kelolacut.ui.theme.LightBeige
import com.example.kelolacut.ui.theme.TextPrimary
import com.example.kelolacut.ui.theme.WalnutBrown
import com.example.kelolacut.ui.theme.White
import com.example.kelolacut.utils.CurrencyFormatter
import kotlin.math.roundToInt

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
