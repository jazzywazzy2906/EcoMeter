package com.example.ui

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.CalculatorInputContent
import com.example.ui.components.CompactEarthsBanner
import com.example.ui.components.ConservationContent
import com.example.ui.components.EarthsHeroWidget
import com.example.ui.components.EmissionsBreakdownCard
import com.example.ui.components.EmissionsKpiRow
import com.example.ui.components.SettingsBottomSheet
import com.example.ui.components.ShareSummaryBottomSheet
import com.example.ui.theme.LocalEcoColors
import com.example.viewmodel.AppDestination
import com.example.viewmodel.EcoMeterUiState
import com.example.viewmodel.EcoMeterViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcoMeterApp(
    viewModel: EcoMeterViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val savedSuccessMsg = stringResource(R.string.snackbar_saved_file)
    val savedErrorMsg = stringResource(R.string.snackbar_save_error)
    val resetDoneMsg = stringResource(R.string.snackbar_reset_done)
    val undoLabel = stringResource(R.string.action_undo)

    // Zero-permission CreateDocument launcher to download summary as .txt
    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null) {
            val saved = runCatching {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(viewModel.buildShareReport().toByteArray(Charsets.UTF_8))
                }
            }.isSuccess
            viewModel.setShowShareSheet(false)
            scope.launch {
                snackbarHostState.showSnackbar(
                    message = if (saved) savedSuccessMsg else savedErrorMsg,
                    duration = SnackbarDuration.Short
                )
            }
        }
    }

    val triggerShareIntent = {
        val report = viewModel.buildShareReport()
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "My EcoMeter Carbon Footprint Summary")
            putExtra(Intent.EXTRA_TEXT, report)
        }
        context.startActivity(Intent.createChooser(intent, "Share EcoMeter Summary"))
        viewModel.setShowShareSheet(false)
    }

    val triggerResetWithUndo: () -> Unit = {
        viewModel.resetToAverageLifestyle()
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val snackbarResult = snackbarHostState.showSnackbar(
                message = resetDoneMsg,
                actionLabel = undoLabel,
                duration = SnackbarDuration.Short
            )
            if (snackbarResult == SnackbarResult.ActionPerformed) {
                viewModel.undoReset()
            }
        }
    }

    // Return to Dashboard when pressing system Back from secondary tabs
    BackHandler(enabled = uiState.currentDestination != AppDestination.DASHBOARD) {
        viewModel.selectDestination(AppDestination.DASHBOARD)
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isExpanded = maxWidth >= 720.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    ),
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Public,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = stringResource(R.string.app_subtitle),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LocalEcoColors.current.textMuted
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { viewModel.setDarkTheme(!uiState.isDarkTheme) },
                            modifier = Modifier.testTag("topbar_theme_toggle")
                        ) {
                            Icon(
                                imageVector = if (uiState.isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = "Switch appearance theme",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = triggerResetWithUndo,
                            modifier = Modifier.testTag("topbar_reset_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RestartAlt,
                                contentDescription = stringResource(R.string.action_reset_average),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { viewModel.setShowShareSheet(true) },
                            modifier = Modifier.testTag("topbar_share_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = stringResource(R.string.action_share_summary),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { viewModel.setShowSettingsSheet(true) },
                            modifier = Modifier.testTag("topbar_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = stringResource(R.string.action_settings),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                )
            },
            bottomBar = {
                if (!isExpanded) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp
                    ) {
                        navItems().forEach { navItem ->
                            val selected = uiState.currentDestination == navItem.destination
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectDestination(navItem.destination) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) navItem.selectedIcon else navItem.unselectedIcon,
                                        contentDescription = stringResource(navItem.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(navItem.labelRes),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag("nav_${navItem.destination.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            if (isExpanded) {
                // Tablet / Foldable / Landscape Canonical Two-Pane Layout with NavigationRail
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        navItems().forEach { navItem ->
                            val selected = uiState.currentDestination == navItem.destination
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectDestination(navItem.destination) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) navItem.selectedIcon else navItem.unselectedIcon,
                                        contentDescription = stringResource(navItem.labelRes)
                                    )
                                },
                                label = { Text(stringResource(navItem.labelRes)) },
                                modifier = Modifier.testTag("rail_${navItem.destination.route}")
                            )
                        }
                    }

                    // Two-pane content: Left pane always shows live Earths Hero & KPIs; Right pane shows active view
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        LazyColumn(
                            modifier = Modifier
                                .weight(0.46f)
                                .fillMaxHeight(),
                            contentPadding = PaddingValues(vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            item {
                                EarthsHeroWidget(result = uiState.result)
                            }
                            item {
                                EmissionsKpiRow(result = uiState.result)
                            }
                            item {
                                QuickActionRow(
                                    onReset = triggerResetWithUndo,
                                    onShare = { viewModel.setShowShareSheet(true) }
                                )
                            }
                            if (uiState.currentDestination != AppDestination.DASHBOARD) {
                                item {
                                    EmissionsBreakdownCard(
                                        result = uiState.result,
                                        selectedCategory = uiState.selectedCategory,
                                        onSelectCategory = viewModel::selectBreakdownCategory
                                    )
                                }
                            }
                        }

                        LazyColumn(
                            modifier = Modifier
                                .weight(0.54f)
                                .fillMaxHeight(),
                            contentPadding = PaddingValues(vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            when (uiState.currentDestination) {
                                AppDestination.DASHBOARD -> {
                                    item {
                                        EmissionsBreakdownCard(
                                            result = uiState.result,
                                            selectedCategory = uiState.selectedCategory,
                                            onSelectCategory = viewModel::selectBreakdownCategory
                                        )
                                    }
                                    item {
                                        DashboardQuickNavCards(
                                            appliedCount = uiState.result.appliedHabitsCount,
                                            onOpenCalculator = { viewModel.selectDestination(AppDestination.CALCULATOR) },
                                            onOpenConserve = { viewModel.selectDestination(AppDestination.CONSERVE) }
                                        )
                                    }
                                }
                                AppDestination.CALCULATOR -> {
                                    item {
                                        CalculatorSectionBound(uiState = uiState, viewModel = viewModel)
                                    }
                                }
                                AppDestination.CONSERVE -> {
                                    item {
                                        ConservationContent(
                                            result = uiState.result,
                                            onToggleHabit = viewModel::toggleConservationHabit,
                                            onApplyAll = viewModel::applyAllConservationHabits,
                                            onClearAll = viewModel::clearAllConservationHabits
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Compact Handheld Layout
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Persistent live Earths mini-banner when editing inputs or toggling conservation habits
                    if (uiState.currentDestination != AppDestination.DASHBOARD) {
                        Box(
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            CompactEarthsBanner(
                                result = uiState.result,
                                onClick = { viewModel.selectDestination(AppDestination.DASHBOARD) }
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 8.dp,
                            bottom = 24.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        when (uiState.currentDestination) {
                            AppDestination.DASHBOARD -> {
                                item {
                                    EarthsHeroWidget(result = uiState.result)
                                }
                                item {
                                    EmissionsKpiRow(result = uiState.result)
                                }
                                item {
                                    DashboardQuickNavCards(
                                        appliedCount = uiState.result.appliedHabitsCount,
                                        onOpenCalculator = { viewModel.selectDestination(AppDestination.CALCULATOR) },
                                        onOpenConserve = { viewModel.selectDestination(AppDestination.CONSERVE) }
                                    )
                                }
                                item {
                                    EmissionsBreakdownCard(
                                        result = uiState.result,
                                        selectedCategory = uiState.selectedCategory,
                                        onSelectCategory = viewModel::selectBreakdownCategory
                                    )
                                }
                                item {
                                    QuickActionRow(
                                        onReset = triggerResetWithUndo,
                                        onShare = { viewModel.setShowShareSheet(true) }
                                    )
                                }
                            }
                            AppDestination.CALCULATOR -> {
                                item {
                                    CalculatorSectionBound(uiState = uiState, viewModel = viewModel)
                                }
                                item {
                                    QuickActionRow(
                                        onReset = triggerResetWithUndo,
                                        onShare = { viewModel.setShowShareSheet(true) }
                                    )
                                }
                            }
                            AppDestination.CONSERVE -> {
                                item {
                                    ConservationContent(
                                        result = uiState.result,
                                        onToggleHabit = viewModel::toggleConservationHabit,
                                        onApplyAll = viewModel::applyAllConservationHabits,
                                        onClearAll = viewModel::clearAllConservationHabits
                                    )
                                }
                                item {
                                    QuickActionRow(
                                        onReset = triggerResetWithUndo,
                                        onShare = { viewModel.setShowShareSheet(true) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Settings Modal Bottom Sheet
    if (uiState.showSettingsSheet) {
        SettingsBottomSheet(
            gridFactor = uiState.input.gridEmissionFactor,
            isDarkTheme = uiState.isDarkTheme,
            onGridFactorChange = viewModel::setGridEmissionFactor,
            onThemeChange = viewModel::setDarkTheme,
            onDismiss = { viewModel.setShowSettingsSheet(false) }
        )
    }

    // Share / Download Summary Sheet
    if (uiState.showShareSheet) {
        ShareSummaryBottomSheet(
            reportText = viewModel.buildShareReport(),
            onShareViaApps = triggerShareIntent,
            onSaveToFile = { createDocumentLauncher.launch("ecometer-carbon-summary.txt") },
            onDismiss = { viewModel.setShowShareSheet(false) }
        )
    }
}

@Composable
private fun CalculatorSectionBound(
    uiState: EcoMeterUiState,
    viewModel: EcoMeterViewModel
) {
    CalculatorInputContent(
        input = uiState.input,
        result = uiState.result,
        expandedSections = uiState.expandedSections,
        activeFilterTab = uiState.activeInputTab,
        onSelectFilterTab = viewModel::selectInputFilterTab,
        onToggleSection = viewModel::toggleInputSection,
        onOpenGridSettings = { viewModel.setShowSettingsSheet(true) },
        onAcCountChange = viewModel::setAcCount,
        onAcHoursChange = viewModel::setAcHours,
        onAcTypeChange = viewModel::setAcType,
        onFanCountChange = viewModel::setFanCount,
        onFanHoursChange = viewModel::setFanHours,
        onFanTypeChange = viewModel::setFanType,
        onBulbCountChange = viewModel::setBulbCount,
        onBulbHoursChange = viewModel::setBulbHours,
        onBulbTypeChange = viewModel::setBulbType,
        onCarCountChange = viewModel::setCarCount,
        onCarKmChange = viewModel::setCarKmPerDay,
        onCarFuelChange = viewModel::setCarFuelType,
        onBikeCountChange = viewModel::setBikeCount,
        onBikeKmChange = viewModel::setBikeKmPerDay,
        onBikeFuelChange = viewModel::setBikeFuelType,
        onPublicWeeklyToggle = viewModel::setPublicTransportWeeklyMode,
        onBusKmChange = viewModel::setBusKmPerDay,
        onMetroKmChange = viewModel::setMetroKmPerDay,
        onFlightHoursChange = viewModel::setFlightHoursPerYear,
        onAddFlightHours = viewModel::addFlightHours,
        onTShirtsChange = viewModel::setTShirtsPerYear,
        onJeansChange = viewModel::setJeansPerYear,
        onJacketsShoesChange = viewModel::setJacketsShoesPerYear,
        onDietTypeChange = viewModel::setDietType
    )
}

@Composable
private fun DashboardQuickNavCards(
    appliedCount: Int,
    onOpenCalculator: () -> Unit,
    onOpenConserve: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            onClick = onOpenCalculator,
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .weight(1f)
                .testTag("quick_open_calculator")
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text(
                        text = "Adjust Habits",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "AC, vehicles, clothes",
                        style = MaterialTheme.typography.bodySmall,
                        color = LocalEcoColors.current.textMuted
                    )
                }
            }
        }

        Surface(
            onClick = onOpenConserve,
            shape = RoundedCornerShape(16.dp),
            color = LocalEcoColors.current.sustainableContainer.copy(alpha = 0.7f),
            border = BorderStroke(1.dp, LocalEcoColors.current.sustainableAccent.copy(alpha = 0.45f)),
            modifier = Modifier
                .weight(1f)
                .testTag("quick_open_conserve")
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Eco,
                    contentDescription = null,
                    tint = LocalEcoColors.current.sustainableAccent
                )
                Column {
                    Text(
                        text = "Cut Carbon",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (appliedCount > 0) "$appliedCount/6 swaps active" else "6 eco-swaps ready",
                        style = MaterialTheme.typography.bodySmall,
                        color = LocalEcoColors.current.sustainableAccent
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionRow(
    onReset: () -> Unit,
    onShare: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedButton(
            onClick = onReset,
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("reset_average_button"),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.RestartAlt,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Reset Average",
                style = MaterialTheme.typography.labelLarge
            )
        }

        Button(
            onClick = onShare,
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("share_summary_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Icon(
                imageVector = Icons.Rounded.Share,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Share Summary",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

private data class NavDestinationItem(
    val destination: AppDestination,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private fun navItems(): List<NavDestinationItem> = listOf(
    NavDestinationItem(
        destination = AppDestination.DASHBOARD,
        labelRes = R.string.nav_dashboard,
        selectedIcon = Icons.Rounded.Dashboard,
        unselectedIcon = Icons.Outlined.Dashboard
    ),
    NavDestinationItem(
        destination = AppDestination.CALCULATOR,
        labelRes = R.string.nav_calculator,
        selectedIcon = Icons.Rounded.Tune,
        unselectedIcon = Icons.Outlined.Tune
    ),
    NavDestinationItem(
        destination = AppDestination.CONSERVE,
        labelRes = R.string.nav_conserve,
        selectedIcon = Icons.Rounded.Eco,
        unselectedIcon = Icons.Outlined.Eco
    )
)
