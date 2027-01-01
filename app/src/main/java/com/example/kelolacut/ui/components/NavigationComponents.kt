package com.example.kelolacut.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.kelolacut.R
import com.example.kelolacut.ui.navigation.Screen
import com.example.kelolacut.ui.theme.BorderBeige
import com.example.kelolacut.ui.theme.DarkGreen
import com.example.kelolacut.ui.theme.Dimens
import com.example.kelolacut.ui.theme.ForestGreen
import com.example.kelolacut.ui.theme.IconBeige
import com.example.kelolacut.ui.theme.SoftGreen
import com.example.kelolacut.ui.theme.TextSecondary
import com.example.kelolacut.ui.theme.WalnutBrown
import com.example.kelolacut.ui.theme.WarmCream
import com.example.kelolacut.ui.theme.White
import com.example.kelolacut.ui.theme.WoodBeige

// === TOP BAR ===
// Judul halaman dengan tombol kembali kotak membulat dan slot aksi opsional di kanan
@Composable
fun KelolaCutTopBar(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val buttonShape = RoundedCornerShape(Dimens.radiusMd)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(Dimens.topBarHeight),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(Dimens.backButtonSize)
                .clip(buttonShape)
                .background(White, buttonShape)
                .border(Dimens.borderWidth, BorderBeige, buttonShape)
                .clickable(onClick = onBackClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.action_back),
                tint = ForestGreen,
                modifier = Modifier.size(Dimens.iconSm)
            )
        }

        Spacer(modifier = Modifier.width(Dimens.spaceMd))

        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = ForestGreen,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(Dimens.spaceSm),
            verticalAlignment = Alignment.CenterVertically,
            content = actions
        )
    }
}

// === BOTTOM BAR ===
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

// === MAIN SCAFFOLD ===
// Halaman yang menampilkan menu bawah (formulir tambah dan ubah tidak menampilkannya)
private val routesWithBottomBar = setOf(
    Screen.Dashboard.route,
    Screen.Barber.route,
    Screen.Inventory.route,
    Screen.Report.route,
    Screen.Income.route,
    Screen.Expense.route,
    Screen.Salary.route,
    Screen.Profile.route
)

private fun tabFor(route: String?): BottomTab? = when (route) {
    Screen.Dashboard.route -> BottomTab.Dashboard
    Screen.Barber.route -> BottomTab.Barber
    Screen.Inventory.route -> BottomTab.Inventory
    Screen.Report.route -> BottomTab.Report
    else -> null
}

private fun routeFor(tab: BottomTab): String = when (tab) {
    BottomTab.Dashboard -> Screen.Dashboard.route
    BottomTab.Barber -> Screen.Barber.route
    BottomTab.Inventory -> Screen.Inventory.route
    BottomTab.Report -> Screen.Report.route
}

// Pembungkus NavHost: menambahkan menu bawah dan menu Plus.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(
    navController: NavHostController,
    content: @Composable (Modifier) -> Unit
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route
    val showBottomBar = route != null && route in routesWithBottomBar
    var showPlusMenu by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = WarmCream,
        bottomBar = {
            if (showBottomBar) {
                KelolaCutBottomBar(
                    selected = tabFor(route),
                    onTabClick = { tab ->
                        val targetRoute = routeFor(tab)
                        val currentRoute = navController.currentBackStackEntry?.destination?.route
                        if (currentRoute != targetRoute) {
                            val popped = navController.popBackStack(targetRoute, inclusive = false)
                            if (!popped) {
                                navController.navigate(targetRoute) {
                                    popUpTo(Screen.Dashboard.route) { inclusive = false }
                                    launchSingleTop = true
                                }
                            }
                        }
                    },
                    onPlusClick = { showPlusMenu = true }
                )
            }
        }
    ) { innerPadding ->
        content(
            Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        )
    }

    // Tepat 3 shortcut sesuai SRS FR-59
    if (showPlusMenu) {
        ModalBottomSheet(
            onDismissRequest = { showPlusMenu = false },
            containerColor = WarmCream,
            tonalElevation = 0.dp,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp, bottom = 10.dp)
                        .width(40.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(BorderBeige)
                )
            }
        ) {
            PlusMenuContent(
                onAddIncomeClick = {
                    showPlusMenu = false
                    navController.navigate(Screen.AddIncome.route)
                },
                onAddExpenseClick = {
                    showPlusMenu = false
                    navController.navigate(Screen.AddExpense.route)
                },
                onSalaryClick = {
                    showPlusMenu = false
                    navController.navigate(Screen.Salary.route)
                }
            )
        }
    }
}

// === PLUS MENU SHEET ===
// Isi menu Plus (Tambah Cepat). Sesuai SRS FR-59 wajib tepat 3 shortcut.
@Composable
fun PlusMenuContent(
    onAddIncomeClick: () -> Unit,
    onAddExpenseClick: () -> Unit,
    onSalaryClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = Dimens.screenPadding)
            .padding(bottom = Dimens.spaceXl)
    ) {
        Text(
            text = stringResource(R.string.plus_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = ForestGreen
        )
        Spacer(modifier = Modifier.height(Dimens.spaceXs))
        Text(
            text = stringResource(R.string.plus_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(Dimens.spaceLg))

        PlusMenuItem(
            icon = Icons.Outlined.AccountBalanceWallet,
            title = stringResource(R.string.plus_income_title),
            subtitle = stringResource(R.string.plus_income_desc),
            onClick = onAddIncomeClick
        )
        Spacer(modifier = Modifier.height(Dimens.spaceMd))
        PlusMenuItem(
            icon = Icons.Outlined.Receipt,
            title = stringResource(R.string.plus_expense_title),
            subtitle = stringResource(R.string.plus_expense_desc),
            onClick = onAddExpenseClick
        )
        Spacer(modifier = Modifier.height(Dimens.spaceMd))
        PlusMenuItem(
            icon = Icons.Outlined.Payments,
            title = stringResource(R.string.plus_salary_title),
            subtitle = stringResource(R.string.plus_salary_desc),
            onClick = onSalaryClick
        )
    }
}

@Composable
private fun PlusMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(Dimens.radiusLg)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = White),
        border = BorderStroke(Dimens.borderWidth, BorderBeige),
        elevation = CardDefaults.cardElevation(defaultElevation = Dimens.cardElevation)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.spaceLg),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(Dimens.menuIconBox)
                    .background(IconBeige, RoundedCornerShape(Dimens.radiusMd)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = WalnutBrown,
                    modifier = Modifier.size(Dimens.iconMd)
                )
            }

            Spacer(modifier = Modifier.width(Dimens.spaceMd))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = WalnutBrown
            )
        }
    }
}

// === AUTH LAYOUT ===
// Warna krem-cokelat muda untuk aksen di atas latar gelap
val AuthSand = WoodBeige

// Latar halaman Login dan Register: foto + lapisan gelap supaya tulisan tetap terbaca
@Composable
fun AuthBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.latar_halaman),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Lapisan gelap (hijau tua) di atas foto
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            DarkGreen.copy(alpha = 0.72f),
                            DarkGreen.copy(alpha = 0.86f),
                            DarkGreen.copy(alpha = 0.96f)
                        )
                    )
                )
        )

        content()
    }
}

// Logo gunting + tulisan KelolaCut.
@Composable
fun AuthLogo() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(
                    color = ForestGreen,
                    shape = RoundedCornerShape(14.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.ContentCut,
                contentDescription = stringResource(R.string.cd_logo),
                tint = White,
                modifier = Modifier.size(26.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = stringResource(R.string.brand_name_dot),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = White
        )
    }
}

// Footer di paling bawah layar: garis kecil + KelolaCut · Manajemen Barbershop
@Composable
fun AuthFooter() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .width(28.dp)
                .height(1.dp)
                .background(AuthSand)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = stringResource(R.string.auth_footer_text),
            style = MaterialTheme.typography.bodySmall,
            color = White.copy(alpha = 0.7f)
        )
    }
}
