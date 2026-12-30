package com.example.kelolacut.ui.components

import androidx.annotation.StringRes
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kelolacut.R
import com.example.kelolacut.ui.theme.BorderBeige
import com.example.kelolacut.ui.theme.Dimens
import com.example.kelolacut.ui.theme.ForestGreen
import com.example.kelolacut.ui.theme.SoftGreen
import com.example.kelolacut.ui.theme.TextSecondary
import com.example.kelolacut.ui.theme.White

// Menu bawah: Dashboard, Karyawan, tombol Plus (tengah), Inventaris, Laporan
enum class BottomTab(@StringRes val labelRes: Int, val icon: ImageVector) {
    Dashboard(R.string.tab_dashboard, Icons.Outlined.Home),
    Barber(R.string.tab_barber, Icons.Outlined.Group),
    Inventory(R.string.tab_inventory, Icons.Outlined.Inventory2),
    Report(R.string.tab_report, Icons.Outlined.BarChart)
}

@Composable
fun KelolaCutBottomBar(
    selected: BottomTab?,
    onTabClick: (BottomTab) -> Unit,
    onPlusClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = White,
        shadowElevation = Dimens.barElevation,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(thickness = Dimens.borderWidth, color = BorderBeige)
            Row(
                modifier = Modifier
                    .navigationBarsPadding()
                    .fillMaxWidth()
                    .height(Dimens.bottomBarHeight)
                    .padding(horizontal = Dimens.spaceSm),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TabItem(BottomTab.Dashboard, selected, onTabClick, Modifier.weight(1f))
                TabItem(BottomTab.Barber, selected, onTabClick, Modifier.weight(1f))

                // Tombol Plus bulat ForestGreen sedikit terangkat
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .offset(y = -Dimens.plusButtonLift)
                            .size(Dimens.plusButtonSize)
                            .clip(CircleShape)
                            .background(ForestGreen, CircleShape)
                            .border(2.dp, White, CircleShape)
                            .clickable(onClick = onPlusClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = stringResource(R.string.cd_quick_add),
                            tint = White,
                            modifier = Modifier.size(Dimens.iconLg)
                        )
                    }
                }

                TabItem(BottomTab.Inventory, selected, onTabClick, Modifier.weight(1f))
                TabItem(BottomTab.Report, selected, onTabClick, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun TabItem(
    tab: BottomTab,
    selected: BottomTab?,
    onClick: (BottomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val isSelected = tab == selected
    val label = stringResource(tab.labelRes)
    val tint = if (isSelected) ForestGreen else TextSecondary

    Column(
        modifier = modifier
            .padding(horizontal = 2.dp)
            .clip(RoundedCornerShape(Dimens.radiusMd))
            .background(if (isSelected) SoftGreen else Color.Transparent)
            .clickable { onClick(tab) }
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = tab.icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(Dimens.iconMd)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = tint,
            maxLines = 1,
            softWrap = false
        )
    }
}
