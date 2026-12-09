/**
 * HOMIGO CARE — Adaptive Professional App Shell (Screens PR-01 to PR-12)
 * Technology: Kotlin / Jetpack Compose Material 3
 */
package com.example.ui.professional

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
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Reviews
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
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
import com.example.data.AppLanguage
import com.example.data.ProfessionalDestination
import com.example.ui.components.Emergency1122Sheet
import com.example.ui.components.PrototypeDisclaimerBanner
import com.example.ui.theme.BorderTeal
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.LightTealBg
import com.example.ui.theme.LocalHomigoStrings
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SectionSurface
import kotlinx.coroutines.launch

private data class ProNavItem(
    val dest: ProfessionalDestination,
    val label: String,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfessionalShell(
    viewModel: ProfessionalViewModel,
    isLiveMode: Boolean,
    onLanguageChange: (AppLanguage) -> Unit,
    onSwitchToPatient: () -> Unit,
    onSwitchToAdmin: () -> Unit,
    onSignOut: () -> Unit
) {
    val strings = LocalHomigoStrings.current
    val snapshot by viewModel.snapshot.collectAsStateWithLifecycle()
    val destination by viewModel.destination.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val selectedApptId by viewModel.selectedAppointmentId.collectAsStateWithLifecycle()
    val apptTab by viewModel.apptTab.collectAsStateWithLifecycle()
    val apptQuery by viewModel.apptQuery.collectAsStateWithLifecycle()
    val otpLoading by viewModel.otpLoading.collectAsStateWithLifecycle()
    val otpSent by viewModel.otpSent.collectAsStateWithLifecycle()
    val otpCooldown by viewModel.otpCooldown.collectAsStateWithLifecycle()
    val otpResult by viewModel.otpResult.collectAsStateWithLifecycle()

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showEmergencySheet by remember { mutableStateOf(false) }

    BackHandler(enabled = viewModel.canNavigateBack()) {
        viewModel.navigateBack()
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

    val isFullScreenOnboarding = destination in setOf(
        ProfessionalDestination.SPLASH,
        ProfessionalDestination.LANGUAGE,
        ProfessionalDestination.LOGIN_OTP,
        ProfessionalDestination.REGISTER_5STEP
    )

    if (isFullScreenOnboarding) {
        Scaffold(
            containerColor = SectionSurface,
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            Box(Modifier.fillMaxSize().padding(innerPadding)) {
                when (destination) {
                    ProfessionalDestination.SPLASH -> ProSplashScreen(
                        onFinished = { viewModel.navigate(ProfessionalDestination.LANGUAGE, addToBackStack = false) }
                    )
                    ProfessionalDestination.LANGUAGE -> ProLanguageScreen(
                        currentLanguage = strings.language,
                        onSelectLanguage = onLanguageChange,
                        onContinue = { viewModel.navigate(ProfessionalDestination.LOGIN_OTP) }
                    )
                    ProfessionalDestination.LOGIN_OTP -> ProLoginOtpScreen(
                        snapshot = snapshot,
                        otpSent = otpSent,
                        otpLoading = otpLoading,
                        otpCooldown = otpCooldown,
                        otpResult = otpResult,
                        onSendOtp = viewModel::sendProLoginOtp,
                        onVerifyOtp = viewModel::verifyProLoginOtp,
                        onEnterApprovedDemo = { viewModel.enterDemoProfessionalAccount("demo_prof_ayesha") },
                        onEnterPendingDemo = { viewModel.enterDemoProfessionalAccount("demo_prof_sara") },
                        onStartFiveStepRegister = { viewModel.navigate(ProfessionalDestination.REGISTER_5STEP) },
                        onEmergencyClick = { showEmergencySheet = true }
                    )
                    ProfessionalDestination.REGISTER_5STEP -> ProRegistrationFiveStepScreen(
                        onSubmitRegistration = viewModel::submitFiveStepRegistration,
                        onCancelToLogin = { viewModel.navigate(ProfessionalDestination.LOGIN_OTP, addToBackStack = false) }
                    )
                    else -> Unit
                }
            }
        }
        return
    }

    val unreadCount = snapshot.notifications.count { !it.read }
    val isApproved = snapshot.profile?.approvalStatus == "approved"

    val bottomTabs = listOf(
        ProNavItem(ProfessionalDestination.DASHBOARD, strings.proDashboard, Icons.Filled.Dashboard),
        ProNavItem(ProfessionalDestination.APPOINTMENTS, strings.proAppointments, Icons.Filled.CalendarToday),
        ProNavItem(ProfessionalDestination.PATIENTS, strings.proPatients, Icons.Filled.Group),
        ProNavItem(ProfessionalDestination.EARNINGS, strings.proEarnings, Icons.Filled.AccountBalanceWallet),
        ProNavItem(ProfessionalDestination.PROFILE_DOCS, strings.proProfileDocs, Icons.Filled.Person)
    )

    val drawerItems = if (isApproved) {
        listOf(
            ProNavItem(ProfessionalDestination.DASHBOARD, strings.proDashboard, Icons.Filled.Dashboard),
            ProNavItem(ProfessionalDestination.APPOINTMENTS, strings.proAppointments, Icons.Filled.CalendarToday),
            ProNavItem(ProfessionalDestination.PATIENTS, strings.proPatients, Icons.Filled.Group),
            ProNavItem(ProfessionalDestination.SCHEDULE, strings.proSchedule, Icons.Filled.CalendarMonth),
            ProNavItem(ProfessionalDestination.EARNINGS, strings.proEarnings, Icons.Filled.AccountBalanceWallet),
            ProNavItem(ProfessionalDestination.PROFILE_DOCS, strings.proProfileDocs, Icons.Filled.Badge),
            ProNavItem(ProfessionalDestination.REVIEWS, strings.proReviews, Icons.Filled.Reviews),
            ProNavItem(ProfessionalDestination.MORE_HUB, strings.proMoreHub, Icons.AutoMirrored.Filled.Help)
        )
    } else {
        listOf(
            ProNavItem(ProfessionalDestination.PENDING_APPROVAL, strings.proPendingTitle, Icons.Filled.Badge),
            ProNavItem(ProfessionalDestination.PROFILE_DOCS, strings.proProfileDocs, Icons.Filled.Person),
            ProNavItem(ProfessionalDestination.MORE_HUB, strings.proMoreHub, Icons.AutoMirrored.Filled.Help)
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = PureWhite, modifier = Modifier.width(280.dp)) {
                Column(
                    modifier = Modifier.fillMaxWidth().background(DeepTeal).padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(color = PureWhite, shape = RoundedCornerShape(12.dp)) {
                        Image(
                            painter = painterResource(R.drawable.homigo_logo_horizontal),
                            contentDescription = "HOMIGO CARE Logo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxWidth().height(38.dp).padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Text(
                        text = "${strings.professionalPortalTitle} • ${snapshot.profile?.name ?: "Clinician"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldAccent
                    )
                }
                Column(Modifier.verticalScroll(rememberScrollState()).padding(vertical = 8.dp)) {
                    drawerItems.forEach { item ->
                        NavigationDrawerItem(
                            selected = destination == item.dest,
                            onClick = {
                                viewModel.navigate(item.dest)
                                scope.launch { drawerState.close() }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp).testTag("pr_drawer_${item.dest.route}")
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
                        modifier = Modifier.padding(horizontal = 12.dp).testTag("pr_switch_to_patient")
                    )
                    NavigationDrawerItem(
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onSwitchToAdmin()
                        },
                        icon = { Icon(Icons.Filled.AdminPanelSettings, contentDescription = strings.switchPortalLabel, tint = DeepTeal) },
                        label = { Text("${strings.switchPortalLabel}: Admin Panel (Step 1)", color = DeepTeal) },
                        modifier = Modifier.padding(horizontal = 12.dp).testTag("pr_switch_to_admin")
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
        BoxWithConstraints(Modifier.fillMaxSize()) {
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
                                    modifier = Modifier.testTag("pr_open_drawer")
                                ) {
                                    Icon(Icons.Filled.Menu, contentDescription = "Open Professional Menu")
                                }
                            }
                        },
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(color = PureWhite, shape = RoundedCornerShape(10.dp)) {
                                    Image(
                                        painter = painterResource(R.drawable.homigo_logo_icon),
                                        contentDescription = "HOMIGO CARE Icon",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(30.dp).padding(3.dp)
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text(strings.appTitle, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                    Text(strings.professionalPortalTitle, style = MaterialTheme.typography.labelSmall, color = LightTealBg)
                                }
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { viewModel.navigate(ProfessionalDestination.MORE_HUB) },
                                modifier = Modifier.testTag("pr_top_notifications")
                            ) {
                                BadgedBox(badge = { if (unreadCount > 0) Badge { Text(unreadCount.toString()) } }) {
                                    Icon(Icons.Filled.Notifications, contentDescription = strings.notifications, tint = PureWhite)
                                }
                            }
                            val nextLang = when (strings.language) {
                                AppLanguage.ENGLISH -> AppLanguage.ROMAN_URDU
                                AppLanguage.ROMAN_URDU -> AppLanguage.URDU_NASTALIQ
                                AppLanguage.URDU_NASTALIQ -> AppLanguage.ENGLISH
                            }
                            TextButton(
                                onClick = { onLanguageChange(nextLang) },
                                modifier = Modifier.testTag("pr_top_language_toggle")
                            ) {
                                Surface(color = PureWhite.copy(alpha = 0.16f), shape = RoundedCornerShape(16.dp)) {
                                    Text(
                                        text = strings.language.shortLabel,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = { showEmergencySheet = true },
                                modifier = Modifier.testTag("pr_top_emergency_1122")
                            ) {
                                Icon(Icons.Filled.Emergency, contentDescription = "Emergency 1122", tint = PureWhite)
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!isWide && isApproved) {
                        NavigationBar(containerColor = PureWhite, windowInsets = WindowInsets.navigationBars) {
                            bottomTabs.forEach { tab ->
                                NavigationBarItem(
                                    selected = destination == tab.dest,
                                    onClick = { viewModel.navigateRootTab(tab.dest) },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    modifier = Modifier.testTag("pr_tab_${tab.dest.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(Modifier.fillMaxSize().padding(innerPadding)) {
                    if (isWide && isApproved) {
                        NavigationRail(containerColor = PureWhite) {
                            Column(Modifier.verticalScroll(rememberScrollState())) {
                                bottomTabs.forEach { tab ->
                                    NavigationRailItem(
                                        selected = destination == tab.dest,
                                        onClick = { viewModel.navigateRootTab(tab.dest) },
                                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                                        label = { Text(tab.label, maxLines = 1) }
                                    )
                                }
                            }
                        }
                    }

                    Column(Modifier.weight(1f).fillMaxSize()) {
                        Box(Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                            PrototypeDisclaimerBanner(
                                isDemoMode = !isLiveMode || snapshot.settings.demoSampleDataEnabled,
                                onEmergencyClick = { showEmergencySheet = true }
                            )
                        }
                        Box(Modifier.weight(1f).fillMaxWidth()) {
                            val activeAppt = snapshot.appointments.firstOrNull { it.id == selectedApptId }
                                ?: snapshot.appointments.firstOrNull()

                            Crossfade(
                                targetState = destination,
                                animationSpec = tween(250),
                                label = "professionalScreenTransition"
                            ) { dest ->
                                when (dest) {
                                    ProfessionalDestination.PENDING_APPROVAL -> ProPendingApprovalScreen(
                                        snapshot = snapshot,
                                        onOpenHelp = { viewModel.navigate(ProfessionalDestination.MORE_HUB) },
                                        onOpenEmergency = { showEmergencySheet = true },
                                        onSwitchToApprovedDemo = { viewModel.enterDemoProfessionalAccount("demo_prof_ayesha") },
                                        onOpenFiveStepRegister = { viewModel.navigate(ProfessionalDestination.REGISTER_5STEP) }
                                    )
                                    ProfessionalDestination.DASHBOARD -> ProDashboardScreen(
                                        snapshot = snapshot,
                                        onToggleAvailableToday = viewModel::toggleAvailableToday,
                                        onAcceptAppointment = viewModel::acceptAppointment,
                                        onRejectAppointment = viewModel::rejectAppointment,
                                        onOpenAppointmentDetail = viewModel::openAppointmentDetail,
                                        onNavigate = { viewModel.navigate(it) }
                                    )
                                    ProfessionalDestination.APPOINTMENTS -> ProAppointmentsScreen(
                                        appointments = viewModel.filteredAppointments(),
                                        selectedTab = apptTab,
                                        searchQuery = apptQuery,
                                        onSelectTab = viewModel::setApptTab,
                                        onSearchChange = viewModel::setApptQuery,
                                        onOpenDetail = viewModel::openAppointmentDetail,
                                        onAccept = viewModel::acceptAppointment,
                                        onReject = viewModel::rejectAppointment
                                    )
                                    ProfessionalDestination.APPOINTMENT_DETAIL -> ProAppointmentDetailScreen(
                                        appointment = activeAppt,
                                        profile = snapshot.profile,
                                        onAccept = viewModel::acceptAppointment,
                                        onReject = viewModel::rejectAppointment,
                                        onMarkOnWay = viewModel::markOnWay,
                                        onMarkArrived = viewModel::markArrived,
                                        onVerifyArrivalOtpAndStart = viewModel::verifyArrivalOtpAndStart,
                                        onCompleteVisit = viewModel::completeVisit,
                                        onAddClinicalNote = { appt, text ->
                                            viewModel.addClinicalNote(appt, text, "visit_summary")
                                        },
                                        onOpenEmergency1122 = { showEmergencySheet = true },
                                        onBack = { viewModel.navigateRootTab(ProfessionalDestination.APPOINTMENTS) }
                                    )
                                    ProfessionalDestination.PATIENTS -> ProPatientsScreen(
                                        snapshot = snapshot,
                                        onAddClinicalNote = viewModel::addClinicalNote
                                    )
                                    ProfessionalDestination.SCHEDULE -> ProScheduleScreen(
                                        snapshot = snapshot,
                                        onSaveAvailability = viewModel::saveAvailability
                                    )
                                    ProfessionalDestination.EARNINGS -> ProEarningsWalletScreen(
                                        snapshot = snapshot,
                                        onRequestWithdrawal = viewModel::requestWithdrawal,
                                        onOpenAppointments = { viewModel.navigateRootTab(ProfessionalDestination.APPOINTMENTS) }
                                    )
                                    ProfessionalDestination.PROFILE_DOCS -> ProProfileAndDocsScreen(
                                        snapshot = snapshot,
                                        onUpdateProfile = viewModel::updateProfile,
                                        onUploadDocument = viewModel::uploadDocument
                                    )
                                    ProfessionalDestination.REVIEWS -> ProReviewsScreen(
                                        snapshot = snapshot,
                                        onReplyToReview = viewModel::replyToReview
                                    )
                                    ProfessionalDestination.MORE_HUB -> ProMoreNotificationsHelpEmergencyScreen(
                                        snapshot = snapshot,
                                        currentLanguage = strings.language,
                                        onLanguageChange = onLanguageChange,
                                        onMarkNotificationRead = viewModel::markNotificationRead,
                                        onSubmitComplaint = viewModel::submitComplaint
                                    )
                                    else -> Unit
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
