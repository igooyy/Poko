package com.example.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.room.TransactionEntity
import com.example.domain.TransactionType
import com.example.domain.TxCategory
import com.example.ui.components.PokoBackdrop
import com.example.ui.components.PokoButton
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InsightScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PinLoginScreen
import com.example.ui.screens.PocketsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QrisScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SplitBillScreen
import com.example.ui.screens.TransferScreen
import com.example.ui.theme.LocalPokoColors
import com.example.ui.theme.tabular
import com.example.ui.viewmodel.PokoEvent
import com.example.ui.viewmodel.PokoViewModel
import com.example.util.LocalIsEnglish
import com.example.util.formatFullDateTime
import com.example.util.formatRupiah

object PokoRoutes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val HOME = "home"
    const val POCKETS = "pockets"
    const val INSIGHT = "insight"
    const val HISTORY = "history"
    const val PROFILE = "profile"
    const val TRANSFER = "transfer"
    const val QRIS = "qris"
    const val SPLIT_BILL = "split_bill"
}

private data class BottomTab(
    val route: String,
    val labelId: String,
    val labelEn: String,
    val iconSelected: ImageVector,
    val iconUnselected: ImageVector,
)

private val bottomTabs = listOf(
    BottomTab(PokoRoutes.HOME, "Beranda", "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    BottomTab(PokoRoutes.POCKETS, "Kantong", "Pockets", Icons.Rounded.Savings, Icons.Outlined.Savings),
    BottomTab(PokoRoutes.INSIGHT, "Insight", "Insight", Icons.Rounded.BarChart, Icons.Outlined.BarChart),
    BottomTab(PokoRoutes.HISTORY, "Riwayat", "History", Icons.Rounded.History, Icons.Outlined.History),
    BottomTab(PokoRoutes.PROFILE, "Profil", "Profile", Icons.Rounded.Person, Icons.Outlined.PersonOutline),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokoApp(viewModel: PokoViewModel) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val isInitialized by viewModel.isInitialized.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val account by viewModel.account.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val contacts by viewModel.contacts.collectAsStateWithLifecycle()
    val pockets by viewModel.pockets.collectAsStateWithLifecycle()
    val insight by viewModel.insightSummary.collectAsStateWithLifecycle()
    val insightWeekly by viewModel.insightWeekly.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()

    var inspectedTx by remember { mutableStateOf<TransactionEntity?>(null) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is PokoEvent.Toast -> snackbarHostState.showSnackbar(event.message)
                is PokoEvent.PocketGoalReached -> snackbarHostState.showSnackbar("Target kantong ${event.pocketName} tercapai!")
            }
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in bottomTabs.map { it.route }

    Box(modifier = Modifier.fillMaxSize()) {
        PokoBackdrop(showFloatingOrnaments = showBottomBar) {
            NavHost(
                navController = navController,
                startDestination = PokoRoutes.SPLASH,
                enterTransition = { fadeIn(tween(240)) },
                exitTransition = { fadeOut(tween(180)) },
            ) {
                composable(PokoRoutes.SPLASH) {
                    SplashScreen(
                        isReady = isInitialized,
                        onFinished = {
                            val next = if (prefs.hasCompletedOnboarding) PokoRoutes.LOGIN else PokoRoutes.ONBOARDING
                            navController.navigate(next) {
                                popUpTo(PokoRoutes.SPLASH) { inclusive = true }
                            }
                        },
                    )
                }

                composable(PokoRoutes.ONBOARDING) {
                    OnboardingScreen(
                        onFinish = {
                            viewModel.completeOnboarding()
                            navController.navigate(PokoRoutes.LOGIN) {
                                popUpTo(PokoRoutes.ONBOARDING) { inclusive = true }
                            }
                        },
                    )
                }

                composable(PokoRoutes.LOGIN) {
                    PinLoginScreen(
                        expectedPin = prefs.pinCode,
                        ownerName = account?.ownerName ?: "Nadia Putri",
                        onUnlocked = {
                            viewModel.unlockApp()
                            navController.navigate(PokoRoutes.HOME) {
                                popUpTo(PokoRoutes.LOGIN) { inclusive = true }
                            }
                        },
                    )
                }

                composable(PokoRoutes.HOME) {
                    HomeScreen(
                        account = account,
                        transactions = transactions,
                        insight = insight,
                        hideBalance = prefs.hideBalance,
                        isRefreshing = isRefreshing,
                        onRefresh = viewModel::refreshHome,
                        onToggleBalance = viewModel::toggleHideBalance,
                        onOpenTransfer = { navController.navigate(PokoRoutes.TRANSFER) },
                        onOpenQris = { navController.navigate(PokoRoutes.QRIS) },
                        onOpenSplitBill = { navController.navigate(PokoRoutes.SPLIT_BILL) },
                        onOpenInsight = {
                            navController.navigate(PokoRoutes.INSIGHT) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onOpenHistory = {
                            navController.navigate(PokoRoutes.HISTORY) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onTopUp = viewModel::performTopUp,
                        onInspectTransaction = { inspectedTx = it },
                    )
                }

                composable(PokoRoutes.POCKETS) {
                    PocketsScreen(
                        pockets = pockets,
                        mainBalance = account?.balance ?: 0L,
                        onDeposit = viewModel::depositToPocket,
                        onWithdraw = viewModel::withdrawFromPocket,
                        onCreatePocket = viewModel::createPocket,
                        onDeletePocket = viewModel::deletePocket,
                    )
                }

                composable(PokoRoutes.INSIGHT) {
                    InsightScreen(
                        insight = insight,
                        isWeekly = insightWeekly,
                        onToggleWeekly = viewModel::setInsightWeekly,
                    )
                }

                composable(PokoRoutes.HISTORY) {
                    HistoryScreen(
                        transactions = transactions,
                        onInspectTransaction = { inspectedTx = it },
                    )
                }

                composable(PokoRoutes.PROFILE) {
                    ProfileScreen(
                        account = account,
                        prefs = prefs,
                        onThemeModeChange = viewModel::setThemeMode,
                        onLanguageChange = viewModel::setLanguage,
                        onReduceMotionChange = viewModel::setReduceMotion,
                        onHapticsChange = viewModel::setHapticsEnabled,
                        onUpdatePin = viewModel::updatePin,
                        onResetDemoData = viewModel::resetDemoData,
                        onLockApp = {
                            viewModel.lockApp()
                            navController.navigate(PokoRoutes.LOGIN) {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                    )
                }

                composable(PokoRoutes.TRANSFER) {
                    TransferScreen(
                        contacts = contacts,
                        currentBalance = account?.balance ?: 0L,
                        onExecuteTransfer = viewModel::performTransfer,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(PokoRoutes.QRIS) {
                    QrisScreen(
                        currentBalance = account?.balance ?: 0L,
                        onPayMerchant = viewModel::performQrisPayment,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(PokoRoutes.SPLIT_BILL) {
                    SplitBillScreen(
                        contacts = contacts,
                        onSendReminder = viewModel::notifySplitBill,
                        onBack = { navController.popBackStack() },
                    )
                }
            }

            if (showBottomBar) {
                PokoGlassBottomBar(
                    currentRoute = currentRoute,
                    onSelectTab = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = if (showBottomBar) 92.dp else 18.dp, start = 20.dp, end = 20.dp),
        )
    }

    if (inspectedTx != null) {
        val tx = inspectedTx!!
        val isIncome = tx.type == TransactionType.INCOME.name
        val category = runCatching { TxCategory.valueOf(tx.category) }.getOrDefault(TxCategory.FOOD)
        ModalBottomSheet(
            onDismissRequest = { inspectedTx = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 10.dp),
            ) {
                Text(
                    text = "Detail Transaksi",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = formatRupiah(tx.amount, showSign = true, isIncome = isIncome),
                    style = MaterialTheme.typography.displayMedium.tabular().copy(fontWeight = FontWeight.ExtraBold),
                    color = if (isIncome) LocalPokoColors.current.income else MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(14.dp))
                DetailLine("Judul", "${tx.title} ${tx.sticker}".trim())
                DetailLine("Kategori", category.label(LocalIsEnglish.current))
                DetailLine("Waktu", formatFullDateTime(tx.timestamp))
                DetailLine("Pihak Terkait", tx.counterparty.ifBlank { tx.subtitle })
                DetailLine("Catatan", tx.note.ifBlank { "-" })
                DetailLine("ID Ref", tx.refId.ifBlank { "-" })
                Spacer(Modifier.height(20.dp))
                PokoButton(
                    text = "Tutup",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { inspectedTx = null },
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun PokoGlassBottomBar(
    currentRoute: String?,
    onSelectTab: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pokoColors = LocalPokoColors.current
    val isEnglish = LocalIsEnglish.current
    val selectedIndex = bottomTabs.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(pokoColors.navBarGlass)
                .border(
                    BorderStroke(
                        1.dp,
                        Brush.linearGradient(
                            listOf(
                                pokoColors.glassHighlightTop,
                                pokoColors.glassBorder.copy(alpha = 0.3f),
                            ),
                        ),
                    ),
                    RoundedCornerShape(30.dp),
                )
                .padding(6.dp),
        ) {
            val tabWidth = maxWidth / bottomTabs.size
            val indicatorOffset by animateDpAsState(
                targetValue = tabWidth * selectedIndex,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
                label = "nav_pill_offset",
            )

            // Smooth sliding active pill indicator
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(tabWidth)
                    .height(56.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(pokoColors.lime.copy(alpha = if (pokoColors.isDark) 0.9f else 0.95f)),
            )

            Row(modifier = Modifier.fillMaxSize()) {
                bottomTabs.forEachIndexed { index, tab ->
                    val selected = index == selectedIndex
                    val contentColor by animateColorAsState(
                        targetValue = if (selected) pokoColors.onLime else MaterialTheme.colorScheme.onSurfaceVariant,
                        label = "tab_tint_$index",
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(24.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) { onSelectTab(tab.route) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = if (selected) tab.iconSelected else tab.iconUnselected,
                            contentDescription = if (isEnglish) tab.labelEn else tab.labelId,
                            tint = contentColor,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (isEnglish) tab.labelEn else tab.labelId,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = contentColor,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
