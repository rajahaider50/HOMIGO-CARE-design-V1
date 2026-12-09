/**
 * HOMIGO CARE — Adaptive Admin Panel Shell (Mobile NavigationBar + Drawer, Tablet NavigationRail)
 * Technology: Kotlin / Jetpack Compose Material 3
 */
package com.example.ui.admin

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AdminDestination
import com.example.data.AppLanguage
import com.example.ui.components.Emergency1122Sheet
import com.example.ui.components.PrototypeDisclaimerBanner
import com.example.ui.components.ShimmerSkeletonCard
import com.example.ui.theme.BorderTeal
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.LightTealBg
import com.example.ui.theme.LocalHomigoStrings
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SectionSurface
import com.example.ui.theme.SoftDangerBg
import kotlinx.coroutines.launch

private data class NavMeta(
    val dest: AdminDestination,
    val label: String,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminShell(
    viewModel: AdminViewModel,
    isLiveMode: Boolean,
    onLanguageChange: (AppLanguage) -> Unit,
    onSwitchToPatient: () -> Unit = {},
    onSwitchToPro: () -> Unit = {},
    onSignOut: () -> Unit
) {
    val strings = LocalHomigoStrings.current
    val snapshot by viewModel.snapshot.collectAsStateWithLifecycle()
    val destination by viewModel.destination.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val approvalFilter by viewModel.approvalFilter.collectAsStateWithLifecycle()
    val usersFilter by viewModel.usersTabFilter.collectAsStateWithLifecycle()
    val apptFilter by viewModel.appointmentFilter.collectAsStateWithLifecycle()
    val complaintFilter by viewModel.complaintFilter.collectAsStateWithLifecycle()
    val whatsappTestResult by viewModel.whatsappTestResult.collectAsStateWithLifecycle()
    val isTestingWhatsApp by viewModel.isTestingWhatsApp.collectAsStateWithLifecycle()

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showEmergencySheet by remember { mutableStateOf(false) }

    BackHandler(enabled = destination != AdminDestination.DASHBOARD) {
        viewModel.navigate(AdminDestination.DASHBOARD)
    }

    LaunchedEffect(statusBanner) {
        statusBanner?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    if (showEmergencySheet) {
        Emergency1122Sheet(onDismiss = { showEmergencySheet = false })
    }

    val allNavItems = listOf(
        NavMeta(AdminDestination.DASHBOARD, strings.dashboard, Icons.Filled.Dashboard),
        NavMeta(AdminDestination.APPROVALS, strings.approvals, Icons.Filled.PendingActions),
        NavMeta(AdminDestination.USERS, strings.usersAndPros, Icons.Filled.Group),
        NavMeta(AdminDestination.APPOINTMENTS, strings.appointments, Icons.Filled.CalendarToday),
        NavMeta(AdminDestination.SERVICES, strings.services, Icons.Filled.MedicalServices),
        NavMeta(AdminDestination.PAYMENTS, strings.payments, Icons.Filled.Payments),
        NavMeta(AdminDestination.COMPLAINTS, strings.complaints, Icons.Filled.ReportProblem),
        NavMeta(AdminDestination.NOTIFICATIONS, strings.notifications, Icons.Filled.Notifications),
        NavMeta(AdminDestination.CONTENT, strings.contentCms, Icons.AutoMirrored.Filled.Article),
        NavMeta(AdminDestination.SETTINGS, strings.settings, Icons.Filled.Settings),
        NavMeta(AdminDestination.AUDIT_LOGS, strings.auditLogs, Icons.Filled.History),
        NavMeta(AdminDestination.PUBLIC_WEBSITE, strings.publicWebsite, Icons.Filled.Public),
        NavMeta(AdminDestination.CHECKLIST_DEMO, strings.checklistDemo, Icons.Filled.Checklist)
    )

    val bottomQuickItems = listOf(
        allNavItems[0], // Dashboard
        allNavItems[1], // Approvals
        allNavItems[3], // Appointments
        allNavItems[9], // Settings
        allNavItems[11] // Website
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = PureWhite,
                modifier = Modifier.width(280.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DeepTeal)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(color = PureWhite, shape = RoundedCornerShape(12.dp)) {
                        Image(
                            painter = painterResource(R.drawable.homigo_logo_horizontal),
                            contentDescription = "HOMIGO CARE Logo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxWidth().height(40.dp).padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Text(
                        text = "${strings.adminSubtitle} • Role: ${snapshot.settings.activeAdminRole.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldAccent
                    )
                }
                Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(vertical = 8.dp)) {
                    allNavItems.forEach { item ->
                        NavigationDrawerItem(
                            selected = destination == item.dest,
                            onClick = {
                                viewModel.navigate(item.dest)
                                scope.launch { drawerState.close() }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp).testTag("drawer_${item.dest.route}")
                        )
                    }
                    HorizontalDivider(Modifier.padding(vertical = 8.dp), color = BorderTeal)
                    NavigationDrawerItem(
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onSwitchToPatient()
                        },
                        icon = { Icon(Icons.Filled.MedicalServices, contentDescription = strings.switchPortalLabel, tint = PrimaryTeal) },
                        label = { Text("${strings.switchPortalLabel}: Patient App (Step 2)", color = PrimaryTeal) },
                        modifier = Modifier.padding(horizontal = 12.dp).testTag("admin_switch_to_patient")
                    )
                    NavigationDrawerItem(
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onSwitchToPro()
                        },
                        icon = { Icon(Icons.Filled.MedicalServices, contentDescription = strings.switchPortalLabel, tint = DeepTeal) },
                        label = { Text("${strings.switchPortalLabel}: Professional App (Step 3)", color = DeepTeal) },
                        modifier = Modifier.padding(horizontal = 12.dp).testTag("admin_switch_to_pro")
                    )
                    NavigationDrawerItem(
                        selected = false,
                        onClick = onSignOut,
                        icon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = strings.signOut, tint = DangerRed) },
                        label = { Text(strings.signOut, color = DangerRed) },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            }
        }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 720.dp

            Scaffold(
                containerColor = SectionSurface,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = DeepTeal,
                            titleContentColor = PureWhite,
                            navigationIconContentColor = PureWhite,
                            actionIconContentColor = PureWhite
                        ),
                        navigationIcon = {
                            if (!isWide) {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("open_admin_drawer")
                                ) {
                                    Icon(Icons.Filled.Menu, contentDescription = "Open Admin Menu")
                                }
                            }
                        },
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(color = PureWhite, shape = RoundedCornerShape(10.dp)) {
                                    Image(
                                        painter = painterResource(R.drawable.homigo_logo_icon),
                                        contentDescription = "Homigo Care Icon",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(32.dp).padding(3.dp)
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(strings.appTitle, style = MaterialTheme.typography.titleLarge, color = PureWhite)
                                    Text(
                                        text = allNavItems.first { it.dest == destination }.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LightTealBg
                                    )
                                }
                            }
                        },
                        actions = {
                            val nextLang = when (strings.language) {
                                AppLanguage.ENGLISH -> AppLanguage.ROMAN_URDU
                                AppLanguage.ROMAN_URDU -> AppLanguage.URDU_NASTALIQ
                                AppLanguage.URDU_NASTALIQ -> AppLanguage.ENGLISH
                            }
                            TextButton(
                                onClick = { onLanguageChange(nextLang) },
                                modifier = Modifier.testTag("top_language_toggle")
                            ) {
                                Surface(color = PureWhite.copy(alpha = 0.16f), shape = RoundedCornerShape(16.dp)) {
                                    Text(
                                        text = strings.language.shortLabel,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = { showEmergencySheet = true },
                                modifier = Modifier.testTag("top_emergency_1122")
                            ) {
                                Icon(Icons.Filled.Emergency, contentDescription = "Emergency 1122", tint = PureWhite)
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!isWide) {
                        NavigationBar(
                            containerColor = PureWhite,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            bottomQuickItems.forEach { item ->
                                NavigationBarItem(
                                    selected = destination == item.dest,
                                    onClick = { viewModel.navigate(item.dest) },
                                    icon = { Icon(item.icon, contentDescription = item.label) },
                                    label = { Text(item.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    modifier = Modifier.testTag("bottom_${item.dest.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isWide) {
                        NavigationRail(containerColor = PureWhite) {
                            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                allNavItems.forEach { item ->
                                    NavigationRailItem(
                                        selected = destination == item.dest,
                                        onClick = { viewModel.navigate(item.dest) },
                                        icon = { Icon(item.icon, contentDescription = item.label) },
                                        label = { Text(item.label, maxLines = 1) }
                                    )
                                }
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PrototypeDisclaimerBanner(
                                isDemoMode = !isLiveMode || snapshot.settings.demoSampleDataEnabled,
                                onEmergencyClick = { showEmergencySheet = true }
                            )
                            if (snapshot.settings.activeAdminRole != "super_admin") {
                                Surface(color = SoftDangerBg, shape = RoundedCornerShape(10.dp)) {
                                    Text(
                                        text = strings.viewerReadOnlyNotice,
                                        color = DangerRed,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        if (isLoading) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ShimmerSkeletonCard()
                                ShimmerSkeletonCard()
                                ShimmerSkeletonCard()
                            }
                        } else {
                            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                Crossfade(
                                    targetState = destination,
                                    animationSpec = tween(250),
                                    label = "adminScreenTransition"
                                ) { dest ->
                                    when (dest) {
                                        AdminDestination.DASHBOARD -> AdminDashboardScreen(
                                            snapshot = snapshot,
                                            onOpenUsers = { viewModel.openUsers("All") },
                                            onOpenApprovals = { viewModel.openApprovals(it) },
                                            onOpenAppointments = { viewModel.openAppointments("All") },
                                            onOpenPayments = { viewModel.navigate(AdminDestination.PAYMENTS) },
                                            onOpenComplaints = { viewModel.openComplaints("All") },
                                            onNavigate = { viewModel.navigate(it) }
                                        )
                                        AdminDestination.APPROVALS -> AdminApprovalsScreen(
                                            snapshot = snapshot,
                                            selectedFilter = approvalFilter,
                                            onSelectFilter = viewModel::setApprovalFilter,
                                            onApproveOrReject = viewModel::approveOrReject
                                        )
                                        AdminDestination.USERS -> AdminUsersScreen(
                                            snapshot = snapshot,
                                            selectedFilter = usersFilter,
                                            onSelectFilter = viewModel::setUsersFilter,
                                            onToggleBlock = viewModel::toggleUserBlock
                                        )
                                        AdminDestination.APPOINTMENTS -> AdminAppointmentsScreen(
                                            snapshot = snapshot,
                                            selectedFilter = apptFilter,
                                            onSelectFilter = viewModel::setAppointmentFilter,
                                            onUpdateAppointment = viewModel::updateAppointment
                                        )
                                        AdminDestination.SERVICES -> AdminServicesScreen(
                                            snapshot = snapshot,
                                            onUpsertService = viewModel::upsertService,
                                            onToggleCategory = viewModel::toggleCategoryActive
                                        )
                                        AdminDestination.PAYMENTS -> AdminPaymentsScreen(
                                            snapshot = snapshot,
                                            onRefundPayment = viewModel::refundPayment
                                        )
                                        AdminDestination.COMPLAINTS -> AdminComplaintsScreen(
                                            snapshot = snapshot,
                                            selectedFilter = complaintFilter,
                                            onSelectFilter = viewModel::setComplaintFilter,
                                            onUpdateComplaint = viewModel::updateComplaint
                                        )
                                        AdminDestination.NOTIFICATIONS -> AdminNotificationsScreen(
                                            snapshot = snapshot,
                                            onSendNotification = viewModel::sendNotification
                                        )
                                        AdminDestination.CONTENT -> AdminContentCmsScreen(
                                            snapshot = snapshot,
                                            onSaveContentPage = viewModel::saveContentPage
                                        )
                                        AdminDestination.SETTINGS -> AdminSettingsScreen(
                                            snapshot = snapshot,
                                            whatsappTestResult = whatsappTestResult,
                                            isTestingWhatsApp = isTestingWhatsApp,
                                            onSaveSettings = viewModel::saveSettings,
                                            onTestSendOtp = viewModel::testSendWhatsAppOtp,
                                            onTestVerifyOtp = viewModel::testVerifyWhatsAppOtp,
                                            onResetDemoData = viewModel::resetDemoData
                                        )
                                        AdminDestination.AUDIT_LOGS -> AdminAuditLogsScreen(snapshot = snapshot)
                                        AdminDestination.PUBLIC_WEBSITE -> PublicWebsitePreviewScreen(
                                            snapshot = snapshot,
                                            onNavigate = viewModel::navigate
                                        )
                                        AdminDestination.CHECKLIST_DEMO -> ChecklistAndPitchingScreen(
                                            snapshot = snapshot,
                                            onNavigate = viewModel::navigate
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
