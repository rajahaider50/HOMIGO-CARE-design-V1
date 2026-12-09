/**
 * HOMIGO CARE — Adaptive Patient App Shell (Screens PA-01 to PA-19)
 * Technology: Kotlin / Jetpack Compose Material 3
 */
package com.example.ui.patient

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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.FolderShared
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.data.PatientDestination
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

private data class PatientNavItem(
    val dest: PatientDestination,
    val label: String,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientShell(
    viewModel: PatientViewModel,
    isLiveMode: Boolean,
    onLanguageChange: (AppLanguage) -> Unit,
    onSwitchToAdmin: () -> Unit,
    onSwitchToPro: () -> Unit = {},
    onSignOut: () -> Unit
) {
    val strings = LocalHomigoStrings.current
    val snapshot by viewModel.snapshot.collectAsStateWithLifecycle()
    val destination by viewModel.destination.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val filterState by viewModel.doctorFilter.collectAsStateWithLifecycle()
    val selectedDocId by viewModel.selectedDoctorId.collectAsStateWithLifecycle()
    val bookingForMember by viewModel.bookingForMemberName.collectAsStateWithLifecycle()
    val trackingApptId by viewModel.selectedTrackingApptId.collectAsStateWithLifecycle()
    val otpLoading by viewModel.otpLoading.collectAsStateWithLifecycle()
    val otpSent by viewModel.otpSent.collectAsStateWithLifecycle()
    val otpCooldown by viewModel.otpResendCooldown.collectAsStateWithLifecycle()
    val otpResult by viewModel.otpResult.collectAsStateWithLifecycle()

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val isAuthFlowScreen = destination in setOf(
        PatientDestination.SPLASH,
        PatientDestination.LANGUAGE,
        PatientDestination.LOGIN_OTP,
        PatientDestination.REGISTER
    )

    BackHandler(enabled = viewModel.canNavigateBack()) {
        viewModel.navigateBack()
    }

    LaunchedEffect(statusBanner) {
        statusBanner?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    if (isAuthFlowScreen) {
        Scaffold(
            containerColor = SectionSurface,
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            Box(Modifier.fillMaxSize().padding(innerPadding)) {
                when (destination) {
                    PatientDestination.SPLASH -> PatientSplashScreen(
                        onFinished = { viewModel.navigate(PatientDestination.LANGUAGE, addToBackStack = false) }
                    )
                    PatientDestination.LANGUAGE -> PatientLanguageScreen(
                        currentLanguage = strings.language,
                        onSelectLanguage = onLanguageChange,
                        onContinue = { viewModel.navigate(PatientDestination.LOGIN_OTP) }
                    )
                    PatientDestination.LOGIN_OTP -> PatientLoginOtpScreen(
                        snapshot = snapshot,
                        otpSent = otpSent,
                        otpLoading = otpLoading,
                        otpCooldown = otpCooldown,
                        otpResult = otpResult,
                        onSendOtp = viewModel::sendPatientLoginOtp,
                        onVerifyOtp = { phone, otp ->
                            viewModel.verifyPatientLoginOtp(phone, otp) { needsReg ->
                                viewModel.navigate(
                                    if (needsReg) PatientDestination.REGISTER else PatientDestination.HOME,
                                    addToBackStack = false
                                )
                            }
                        },
                        onQuickDemoPatientLogin = {
                            viewModel.navigateRootTab(PatientDestination.HOME)
                        },
                        onOpenRegistration = { viewModel.navigate(PatientDestination.REGISTER) },
                        onEmergencyClick = { viewModel.navigate(PatientDestination.EMERGENCY) }
                    )
                    PatientDestination.REGISTER -> PatientRegistrationScreen(
                        initialProfile = snapshot.profile,
                        onSaveAndContinue = { updated ->
                            viewModel.savePatientProfile(updated, navigateHomeAfter = true)
                        }
                    )
                    else -> Unit
                }
            }
        }
        return
    }

    val bottomTabs = listOf(
        PatientNavItem(PatientDestination.HOME, strings.patientHome, Icons.Filled.Home),
        PatientNavItem(PatientDestination.DOCTOR_LIST, strings.patientDoctors, Icons.Filled.MedicalServices),
        PatientNavItem(PatientDestination.MY_BOOKINGS, strings.patientBookings, Icons.Filled.CalendarToday),
        PatientNavItem(PatientDestination.HEALTH_PASSPORT, strings.patientHealth, Icons.Filled.Badge),
        PatientNavItem(PatientDestination.PROFILE_SETTINGS, strings.patientProfile, Icons.Filled.Person)
    )

    val drawerItems = listOf(
        PatientNavItem(PatientDestination.HOME, strings.patientHome, Icons.Filled.Home),
        PatientNavItem(PatientDestination.CATEGORIES, strings.categoriesTitle, Icons.Filled.Category),
        PatientNavItem(PatientDestination.DOCTOR_LIST, strings.patientDoctors, Icons.Filled.LocalHospital),
        PatientNavItem(PatientDestination.MY_BOOKINGS, strings.patientBookings, Icons.Filled.CalendarToday),
        PatientNavItem(PatientDestination.TRACKING, "Live Tracking", Icons.Filled.LocationOn),
        PatientNavItem(PatientDestination.HEALTH_PASSPORT, strings.healthPassportTitle, Icons.Filled.Badge),
        PatientNavItem(PatientDestination.MEDICAL_RECORDS, strings.medicalRecordsTitle, Icons.Filled.FolderShared),
        PatientNavItem(PatientDestination.FAMILY, strings.familyMembersTitle, Icons.Filled.FamilyRestroom),
        PatientNavItem(PatientDestination.WALLET, strings.walletPaymentsTitle, Icons.Filled.AccountBalanceWallet),
        PatientNavItem(PatientDestination.NOTIFICATIONS, strings.notifications, Icons.Filled.Notifications),
        PatientNavItem(PatientDestination.PROFILE_SETTINGS, strings.patientProfile, Icons.Filled.Person),
        PatientNavItem(PatientDestination.HELP_FAQ, strings.helpFaqTitle, Icons.Filled.Help),
        PatientNavItem(PatientDestination.EMERGENCY, strings.emergency1122, Icons.Filled.Emergency)
    )

    val unreadCount = snapshot.notifications.count { !it.read }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = PureWhite, modifier = Modifier.width(280.dp)) {
                Column(
                    modifier = Modifier.fillMaxWidth().background(PrimaryTeal).padding(18.dp),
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
                    Text("${strings.patientPortalTitle} • ${snapshot.profile.name}", style = MaterialTheme.typography.labelSmall, color = GoldAccent)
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
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp).testTag("pa_drawer_${item.dest.route}")
                        )
                    }
                    HorizontalDivider(Modifier.padding(vertical = 8.dp), color = BorderTeal)
                    NavigationDrawerItem(
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onSwitchToAdmin()
                        },
                        icon = { Icon(Icons.Filled.AdminPanelSettings, contentDescription = strings.switchPortalLabel, tint = DeepTeal) },
                        label = { Text("${strings.switchPortalLabel}: Admin Panel", color = DeepTeal) },
                        modifier = Modifier.padding(horizontal = 12.dp).testTag("pa_switch_to_admin")
                    )
                    NavigationDrawerItem(
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onSwitchToPro()
                        },
                        icon = { Icon(Icons.Filled.MedicalServices, contentDescription = strings.switchPortalLabel, tint = PrimaryTeal) },
                        label = { Text("${strings.switchPortalLabel}: Professional App (Step 3)", color = PrimaryTeal) },
                        modifier = Modifier.padding(horizontal = 12.dp).testTag("pa_switch_to_pro")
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
                            containerColor = PrimaryTeal,
                            titleContentColor = PureWhite,
                            navigationIconContentColor = PureWhite,
                            actionIconContentColor = PureWhite
                        ),
                        navigationIcon = {
                            if (!isWide) {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("pa_open_drawer")
                                ) {
                                    Icon(Icons.Filled.Menu, contentDescription = "Open Patient Menu")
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
                                    Text(strings.patientPortalTitle, style = MaterialTheme.typography.labelSmall, color = LightTealBg)
                                }
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { viewModel.navigate(PatientDestination.NOTIFICATIONS) },
                                modifier = Modifier.testTag("pa_top_notifications")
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
                                modifier = Modifier.testTag("pa_top_language_toggle")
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
                                onClick = { viewModel.navigate(PatientDestination.EMERGENCY) },
                                modifier = Modifier.testTag("pa_top_emergency_1122")
                            ) {
                                Icon(Icons.Filled.Emergency, contentDescription = "Emergency 1122", tint = PureWhite)
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!isWide) {
                        NavigationBar(containerColor = PureWhite, windowInsets = WindowInsets.navigationBars) {
                            bottomTabs.forEach { tab ->
                                NavigationBarItem(
                                    selected = destination == tab.dest,
                                    onClick = { viewModel.navigateRootTab(tab.dest) },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    modifier = Modifier.testTag("pa_tab_${tab.dest.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(Modifier.fillMaxSize().padding(innerPadding)) {
                    if (isWide) {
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
                                onEmergencyClick = { viewModel.navigate(PatientDestination.EMERGENCY) }
                            )
                        }
                        Box(Modifier.weight(1f).fillMaxWidth()) {
                            val selectedDoc = snapshot.approvedProfessionals.firstOrNull { it.id == selectedDocId }
                                ?: snapshot.approvedProfessionals.firstOrNull()
                            val trackingAppt = snapshot.appointments.firstOrNull { it.id == trackingApptId }
                                ?: snapshot.appointments.firstOrNull { it.status.lowercase() !in listOf("completed", "cancelled") }
                                ?: snapshot.appointments.firstOrNull()

                            Crossfade(
                                targetState = destination,
                                animationSpec = tween(250),
                                label = "patientScreenTransition"
                            ) { dest ->
                                when (dest) {
                                    PatientDestination.HOME -> PatientHomeScreen(
                                        snapshot = snapshot,
                                        onSearchQuery = { q ->
                                            viewModel.updateDoctorFilter { it.copy(query = q) }
                                            viewModel.navigate(PatientDestination.DOCTOR_LIST)
                                        },
                                        onSelectCategory = viewModel::openCategoryDoctors,
                                        onQuickFilter = viewModel::updateDoctorFilter,
                                        onOpenDoctorDetail = viewModel::openDoctorDetail,
                                        onNavigate = { viewModel.navigate(it) },
                                        onTrackAppointment = viewModel::openTracking
                                    )
                                    PatientDestination.CATEGORIES -> PatientCategoriesScreen(
                                        snapshot = snapshot,
                                        onSelectCategory = viewModel::openCategoryDoctors
                                    )
                                    PatientDestination.DOCTOR_LIST -> PatientDoctorListScreen(
                                        snapshot = snapshot,
                                        filterState = filterState,
                                        filteredDoctors = viewModel.filteredAndSortedDoctors(),
                                        onUpdateFilter = viewModel::updateDoctorFilter,
                                        onClearFilters = viewModel::clearDoctorFilters,
                                        onOpenDoctorDetail = viewModel::openDoctorDetail
                                    )
                                    PatientDestination.DOCTOR_DETAIL -> PatientDoctorDetailScreen(
                                        snapshot = snapshot,
                                        professional = selectedDoc,
                                        onBookNow = { docId -> viewModel.startBookingFor(docId) }
                                    )
                                    PatientDestination.BOOKING_FLOW -> PatientBookingFlowScreen(
                                        snapshot = snapshot,
                                        professional = selectedDoc,
                                        initialBookingForName = bookingForMember,
                                        onConfirmBooking = viewModel::confirmBooking,
                                        onOpenEmergency1122 = { viewModel.navigate(PatientDestination.EMERGENCY) },
                                        onOpenTracking = viewModel::openTracking,
                                        onBackToBookings = { viewModel.navigateRootTab(PatientDestination.MY_BOOKINGS) }
                                    )
                                    PatientDestination.MY_BOOKINGS -> PatientMyBookingsScreen(
                                        snapshot = snapshot,
                                        onTrackAppointment = viewModel::openTracking,
                                        onCancelBooking = viewModel::cancelBooking,
                                        onRescheduleBooking = viewModel::rescheduleBooking,
                                        onSubmitReview = viewModel::submitReview,
                                        onBrowseDoctors = { viewModel.navigate(PatientDestination.DOCTOR_LIST) }
                                    )
                                    PatientDestination.TRACKING -> PatientTrackingScreen(
                                        appointment = trackingAppt,
                                        onAdvanceStageDemo = viewModel::advanceTrackingStageDemo,
                                        onOpenEmergency1122 = { viewModel.navigate(PatientDestination.EMERGENCY) },
                                        onBackToBookings = { viewModel.navigateRootTab(PatientDestination.MY_BOOKINGS) }
                                    )
                                    PatientDestination.HEALTH_PASSPORT -> PatientHealthPassportScreen(
                                        snapshot = snapshot,
                                        onSavePassport = { updated -> viewModel.savePatientProfile(updated) }
                                    )
                                    PatientDestination.MEDICAL_RECORDS -> PatientMedicalRecordsScreen(
                                        snapshot = snapshot,
                                        onAddRecord = viewModel::addMedicalRecord,
                                        onDeleteRecord = viewModel::deleteMedicalRecord
                                    )
                                    PatientDestination.FAMILY -> PatientFamilyScreen(
                                        snapshot = snapshot,
                                        onSaveMember = viewModel::saveFamilyMember,
                                        onRemoveMember = viewModel::removeFamilyMember,
                                        onBookForMember = viewModel::bookForFamilyMember
                                    )
                                    PatientDestination.WALLET -> PatientWalletPaymentsScreen(snapshot = snapshot)
                                    PatientDestination.NOTIFICATIONS -> PatientNotificationsScreen(
                                        snapshot = snapshot,
                                        onMarkRead = viewModel::markNotificationRead,
                                        onMarkAllRead = viewModel::markAllNotificationsRead
                                    )
                                    PatientDestination.PROFILE_SETTINGS -> PatientProfileSettingsScreen(
                                        snapshot = snapshot,
                                        currentLanguage = strings.language,
                                        onLanguageChange = onLanguageChange,
                                        onSaveProfile = { updated -> viewModel.savePatientProfile(updated) },
                                        onRequestDeleteAccount = { reason ->
                                            viewModel.submitComplaint("Account Deletion Request", "Privacy", reason)
                                        }
                                    )
                                    PatientDestination.HELP_FAQ -> PatientHelpFaqAboutScreen(
                                        snapshot = snapshot,
                                        currentLanguage = strings.language,
                                        onSubmitComplaint = viewModel::submitComplaint
                                    )
                                    PatientDestination.EMERGENCY -> PatientEmergency1122Screen(snapshot = snapshot)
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
