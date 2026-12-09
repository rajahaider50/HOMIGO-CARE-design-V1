/**
 * HOMIGO CARE — Professional Operational Screens (PR-04 Dashboard, PR-05 Appointments, PR-06 Appointment Detail + Arrival OTP)
 * Technology: Kotlin / Jetpack Compose Material 3
 */
package com.example.ui.professional

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AppointmentRecord
import com.example.data.ProfessionalDestination
import com.example.data.ProfessionalProfile
import com.example.data.ProfessionalWorkspaceSnapshot
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HomigoButton
import com.example.ui.components.HomigoCard
import com.example.ui.components.HomigoSearchBar
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.KpiStatCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.appointmentStatusColor
import com.example.ui.theme.BorderTeal
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GreyText
import com.example.ui.theme.LightTealBg
import com.example.ui.theme.LocalHomigoStrings
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftDangerBg
import com.example.ui.theme.SoftGoldBg
import com.example.ui.theme.SoftSuccessBg
import com.example.ui.theme.SoftWarningBg
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@Composable
fun ProDashboardScreen(
    snapshot: ProfessionalWorkspaceSnapshot,
    onToggleAvailableToday: (Boolean) -> Unit,
    onAcceptAppointment: (AppointmentRecord) -> Unit,
    onRejectAppointment: (AppointmentRecord, String) -> Unit,
    onOpenAppointmentDetail: (String) -> Unit,
    onNavigate: (ProfessionalDestination) -> Unit
) {
    val prof = snapshot.profile
    val todayAppts = snapshot.appointments.filter { it.scheduledSlot.contains("Today", ignoreCase = true) && it.status != "cancelled" }
    val pendingAppts = snapshot.appointments.filter { it.status == "pending" }
    val activeAppts = snapshot.appointments.filter { it.status in listOf("confirmed", "on_way", "arrived", "in_progress") }

    var rejectTarget by remember { mutableStateOf<AppointmentRecord?>(null) }
    var rejectReason by remember { mutableStateOf("") }

    if (rejectTarget != null) {
        AlertDialog(
            onDismissRequest = { rejectTarget = null },
            containerColor = PureWhite,
            title = { Text("Reject Appointment") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Provide a clear reason for rejecting ${rejectTarget!!.patientName}'s request:")
                    OutlinedTextField(
                        value = rejectReason,
                        onValueChange = { rejectReason = it },
                        label = { Text("Rejection Reason") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (rejectReason.isNotBlank()) {
                            onRejectAppointment(rejectTarget!!, rejectReason)
                            rejectReason = ""
                            rejectTarget = null
                        }
                    }
                ) { Text("Confirm Reject", color = DangerRed) }
            },
            dismissButton = {
                TextButton(onClick = { rejectTarget = null }) { Text("Cancel") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            HomigoCard {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        InitialsAvatar(prof?.name ?: "Dr", prof?.photoUrl ?: "", size = 50.dp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(prof?.name ?: "Verified Clinician", style = MaterialTheme.typography.titleMedium)
                            Text("${prof?.category ?: "Doctor"} • ${prof?.city ?: "Lahore"}", style = MaterialTheme.typography.bodySmall, color = GreyText)
                            StatusBadge(
                                text = prof?.verificationBadge ?: "Verified (demo)",
                                color = SuccessGreen,
                                bgColor = SoftSuccessBg
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Available Today", style = MaterialTheme.typography.labelSmall)
                        Switch(
                            checked = prof?.availabilityToday ?: true,
                            onCheckedChange = onToggleAvailableToday,
                            modifier = Modifier.testTag("pr_dash_available_toggle")
                        )
                    }
                }
            }
        }

        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiStatCard(
                    title = "Today's Visits",
                    value = todayAppts.size.toString(),
                    icon = Icons.Filled.CalendarToday,
                    accentColor = PrimaryTeal,
                    onClick = { onNavigate(ProfessionalDestination.APPOINTMENTS) },
                    modifier = Modifier.weight(1f)
                )
                KpiStatCard(
                    title = "Earnings (Sim)",
                    value = "PKR ${snapshot.totalNetEarningsPkr}",
                    icon = Icons.Filled.AccountBalanceWallet,
                    accentColor = SuccessGreen,
                    onClick = { onNavigate(ProfessionalDestination.EARNINGS) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiStatCard(
                    title = "Pending Actions",
                    value = pendingAppts.size.toString(),
                    icon = Icons.Filled.Schedule,
                    accentColor = WarningAmber,
                    onClick = { onNavigate(ProfessionalDestination.APPOINTMENTS) },
                    modifier = Modifier.weight(1f)
                )
                KpiStatCard(
                    title = "Rating (${prof?.reviewCount ?: snapshot.reviews.size})",
                    value = "${prof?.rating ?: 4.9} ★",
                    icon = Icons.Filled.Star,
                    accentColor = GoldAccent,
                    onClick = { onNavigate(ProfessionalDestination.REVIEWS) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (pendingAppts.isNotEmpty()) {
            item { SectionHeader("Pending Booking Requests (${pendingAppts.size})") }
            items(pendingAppts, key = { "pending_${it.id}" }) { appt ->
                HomigoCard {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(appt.patientName, style = MaterialTheme.typography.titleMedium)
                                Text("${appt.serviceTitle} • ${appt.scheduledSlot}", style = MaterialTheme.typography.bodySmall, color = GreyText)
                                Text("${appt.city} (${appt.area}) • ${appt.visitMode.uppercase()} • PKR ${appt.totalFeePkr}", style = MaterialTheme.typography.labelSmall, color = PrimaryTeal)
                            }
                            StatusBadge(text = "PENDING", color = WarningAmber, bgColor = SoftWarningBg)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            HomigoButton(
                                text = "Accept",
                                icon = Icons.Filled.CheckCircle,
                                onClick = { onAcceptAppointment(appt) },
                                modifier = Modifier.weight(1f),
                                testTag = "pr_dash_accept_${appt.id}"
                            )
                            OutlinedButton(
                                onClick = { rejectTarget = appt },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, DangerRed),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = null, tint = DangerRed)
                                Spacer(Modifier.width(4.dp))
                                Text("Reject", color = DangerRed)
                            }
                        }
                    }
                }
            }
        }

        item { SectionHeader("Active & Today's Schedule (${activeAppts.size})") }
        if (activeAppts.isEmpty()) {
            item {
                EmptyStateCard(
                    message = "No active visits scheduled right now.",
                    actionLabel = "View All Appointments",
                    onAction = { onNavigate(ProfessionalDestination.APPOINTMENTS) }
                )
            }
        } else {
            items(activeAppts, key = { "active_${it.id}" }) { appt ->
                ProAppointmentCard(
                    appt = appt,
                    onOpenDetail = { onOpenAppointmentDetail(appt.id) },
                    onAccept = { onAcceptAppointment(appt) },
                    onReject = { rejectTarget = appt }
                )
            }
        }

        item {
            Surface(
                onClick = { onNavigate(ProfessionalDestination.MORE_HUB) },
                color = SoftDangerBg,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Filled.Emergency, contentDescription = null, tint = DangerRed)
                    Column(Modifier.weight(1f)) {
                        Text("Safety & Rescue 1122 Support", color = DangerRed, fontWeight = FontWeight.Bold)
                        Text("If a patient develops red-flag emergency symptoms, immediately advise Rescue 1122.", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
fun ProAppointmentsScreen(
    appointments: List<AppointmentRecord>,
    selectedTab: ProApptTab,
    searchQuery: String,
    onSelectTab: (ProApptTab) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenDetail: (String) -> Unit,
    onAccept: (AppointmentRecord) -> Unit,
    onReject: (AppointmentRecord, String) -> Unit
) {
    val strings = LocalHomigoStrings.current
    var rejectTarget by remember { mutableStateOf<AppointmentRecord?>(null) }
    var rejectReason by remember { mutableStateOf("") }

    if (rejectTarget != null) {
        AlertDialog(
            onDismissRequest = { rejectTarget = null },
            containerColor = PureWhite,
            title = { Text("Reject Booking") },
            text = {
                OutlinedTextField(
                    value = rejectReason,
                    onValueChange = { rejectReason = it },
                    label = { Text("Reason (mandatory)") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (rejectReason.isNotBlank()) {
                            onReject(rejectTarget!!, rejectReason)
                            rejectReason = ""
                            rejectTarget = null
                        }
                    }
                ) { Text("Reject", color = DangerRed) }
            },
            dismissButton = { TextButton(onClick = { rejectTarget = null }) { Text("Cancel") } }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HomigoSearchBar(
                query = searchQuery,
                onQueryChange = onSearchChange,
                placeholder = "Search patient, area, service, ID...",
                testTag = "pr_appt_search"
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ProApptTab.entries) { tab ->
                    FilterChip(
                        selected = selectedTab == tab,
                        onClick = { onSelectTab(tab) },
                        label = { Text(tab.label) },
                        modifier = Modifier.testTag("pr_appt_tab_${tab.name}")
                    )
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(strings.resultsCount(appointments.size), style = MaterialTheme.typography.labelLarge, color = GreyText)
                if (selectedTab != ProApptTab.ALL || searchQuery.isNotBlank()) {
                    TextButton(onClick = {
                        onSelectTab(ProApptTab.ALL)
                        onSearchChange("")
                    }) { Text(strings.clearFilters) }
                }
            }
        }
        if (appointments.isEmpty()) {
            item {
                EmptyStateCard(
                    message = strings.emptyTitle,
                    actionLabel = strings.emptyAction,
                    onAction = {
                        onSelectTab(ProApptTab.ALL)
                        onSearchChange("")
                    }
                )
            }
        } else {
            items(appointments, key = { it.id }) { appt ->
                ProAppointmentCard(
                    appt = appt,
                    onOpenDetail = { onOpenDetail(appt.id) },
                    onAccept = { onAccept(appt) },
                    onReject = { rejectTarget = appt }
                )
            }
        }
    }
}

@Composable
private fun ProAppointmentCard(
    appt: AppointmentRecord,
    onOpenDetail: () -> Unit,
    onAccept: () -> Unit,
    onReject: () -> Unit
) {
    val (color, bg) = appointmentStatusColor(appt.status)
    HomigoCard(onClick = onOpenDetail) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(appt.patientName, style = MaterialTheme.typography.titleMedium)
                    Text("${appt.serviceTitle} • ${appt.visitMode.uppercase()}", style = MaterialTheme.typography.bodySmall, color = GreyText)
                }
                StatusBadge(text = appt.status.replace('_', ' ').uppercase(), color = color, bgColor = bg)
            }
            Text("Slot: ${appt.scheduledSlot} • Area: ${appt.area}, ${appt.city}", style = MaterialTheme.typography.bodySmall)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Fee: PKR ${appt.totalFeePkr} (${appt.paymentMethod})", style = MaterialTheme.typography.labelLarge, color = DeepTeal)
                if (appt.chaperoneRequested) {
                    StatusBadge(text = "Chaperone", color = PrimaryTeal, bgColor = LightTealBg)
                }
            }
            if (appt.status == "pending") {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HomigoButton(text = "Accept", onClick = onAccept, modifier = Modifier.weight(1f))
                    OutlinedButton(
                        onClick = onReject,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, DangerRed),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("Reject", color = DangerRed) }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProAppointmentDetailScreen(
    appointment: AppointmentRecord?,
    profile: ProfessionalProfile?,
    onAccept: (AppointmentRecord) -> Unit,
    onReject: (AppointmentRecord, String) -> Unit,
    onMarkOnWay: (AppointmentRecord) -> Unit,
    onMarkArrived: (AppointmentRecord) -> Unit,
    onVerifyArrivalOtpAndStart: (AppointmentRecord, String) -> Unit,
    onCompleteVisit: (AppointmentRecord) -> Unit,
    onAddClinicalNote: (AppointmentRecord, String) -> Unit,
    onOpenEmergency1122: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    if (appointment == null) {
        EmptyStateCard(
            message = "Select an appointment to view clinical visit details.",
            actionLabel = "Back to Visits",
            onAction = onBack
        )
        return
    }

    var arrivalOtpInput by remember(appointment.id) { mutableStateOf("") }
    var visitNoteInput by remember(appointment.id) { mutableStateOf("") }
    var showRejectDialog by remember { mutableStateOf(false) }
    var rejectReason by remember { mutableStateOf("") }
    val (statusColor, statusBg) = appointmentStatusColor(appointment.status)

    if (showRejectDialog) {
        AlertDialog(
            onDismissRequest = { showRejectDialog = false },
            containerColor = PureWhite,
            title = { Text("Reject Appointment") },
            text = {
                OutlinedTextField(
                    value = rejectReason,
                    onValueChange = { rejectReason = it },
                    label = { Text("Mandatory Reason") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (rejectReason.isNotBlank()) {
                            onReject(appointment, rejectReason)
                            rejectReason = ""
                            showRejectDialog = false
                        }
                    }
                ) { Text("Reject", color = DangerRed) }
            },
            dismissButton = { TextButton(onClick = { showRejectDialog = false }) { Text("Cancel") } }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        HomigoCard {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(appointment.patientName, style = MaterialTheme.typography.titleLarge)
                        Text("${appointment.serviceTitle} • ${appointment.scheduledSlot}", style = MaterialTheme.typography.bodySmall, color = GreyText)
                    }
                    StatusBadge(text = appointment.status.replace('_', ' ').uppercase(), color = statusColor, bgColor = statusBg)
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge(
                        text = if (appointment.redFlagChecked) "Red-Flag Cleared" else "Red-Flag Unchecked",
                        color = if (appointment.redFlagChecked) SuccessGreen else DangerRed,
                        bgColor = if (appointment.redFlagChecked) SoftSuccessBg else SoftDangerBg
                    )
                    StatusBadge(text = "Gender Pref: ${appointment.genderPreference}", color = PrimaryTeal, bgColor = LightTealBg)
                    if (appointment.chaperoneRequested) {
                        StatusBadge(text = "Chaperone Requested", color = GoldAccent, bgColor = SoftGoldBg)
                    }
                }
                HorizontalDivider(color = BorderTeal)
                Text("Patient Summary (Consent Verified)", style = MaterialTheme.typography.labelLarge, color = DeepTeal)
                Text("Phone: ${appointment.patientPhone.ifBlank { "Shared via visit call" }}", style = MaterialTheme.typography.bodySmall)
                Text("Address: ${appointment.area}, ${appointment.city} (${appointment.visitMode.uppercase()})", style = MaterialTheme.typography.bodySmall)

                if (appointment.visitMode == "home") {
                    OutlinedButton(
                        onClick = {
                            val query = Uri.encode("${appointment.area}, ${appointment.city}, Pakistan")
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com/?q=$query")))
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = PrimaryTeal)
                        Spacer(Modifier.width(6.dp))
                        Text("Open Patient Area in Google Maps")
                    }
                }
            }
        }

        // Transparent Fee Breakup
        HomigoCard {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Transparent Fee Breakup (Simulated PKR)", style = MaterialTheme.typography.titleSmall)
                FeeRow("Professional Visit Fee", "PKR ${appointment.professionalFeePkr}")
                FeeRow("Platform Fee", "PKR ${appointment.platformFeePkr}")
                FeeRow("Travel Fee", "PKR ${appointment.travelFeePkr}")
                HorizontalDivider(color = BorderTeal)
                FeeRow("Patient Total (${appointment.paymentMethod})", "PKR ${appointment.totalFeePkr}", bold = true)
            }
        }

        // Visit Workflow & Arrival OTP Verification
        HomigoCard {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Visit Workflow & Arrival OTP Gate", style = MaterialTheme.typography.titleMedium)
                when (appointment.status) {
                    "pending" -> {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            HomigoButton(text = "Accept Booking", icon = Icons.Filled.CheckCircle, onClick = { onAccept(appointment) }, modifier = Modifier.weight(1f))
                            OutlinedButton(
                                onClick = { showRejectDialog = true },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, DangerRed),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) { Text("Reject", color = DangerRed) }
                        }
                    }
                    "confirmed" -> {
                        HomigoButton(
                            text = "Start Travel — Mark On My Way",
                            icon = Icons.Filled.DirectionsCar,
                            onClick = { onMarkOnWay(appointment) },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "pr_mark_on_way"
                        )
                    }
                    "on_way" -> {
                        HomigoButton(
                            text = "Mark Arrived at Patient Door",
                            icon = Icons.Filled.LocationOn,
                            onClick = { onMarkArrived(appointment) },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "pr_mark_arrived"
                        )
                    }
                    "arrived" -> {
                        Surface(color = SoftGoldBg, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Ask patient for their 4-digit Arrival OTP before starting the visit. (Demo hint: ${appointment.arrivalOtp})",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        OutlinedTextField(
                            value = arrivalOtpInput,
                            onValueChange = { if (it.length <= 4) arrivalOtpInput = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Enter 4-Digit Arrival OTP") },
                            leadingIcon = { Icon(Icons.Filled.Key, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("pr_arrival_otp_input")
                        )
                        HomigoButton(
                            text = "Verify Arrival OTP & Start Visit",
                            icon = Icons.Filled.VerifiedUser,
                            enabled = arrivalOtpInput.length == 4,
                            onClick = { onVerifyArrivalOtpAndStart(appointment, arrivalOtpInput) },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "pr_verify_arrival_otp_btn"
                        )
                    }
                    "in_progress" -> {
                        Text("Visit In Progress — complete after recording clinical care summary.", style = MaterialTheme.typography.bodySmall, color = SuccessGreen)
                        HomigoButton(
                            text = "Complete Visit & Credit Simulated Earning",
                            icon = Icons.Filled.CheckCircle,
                            onClick = { onCompleteVisit(appointment) },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "pr_complete_visit_btn"
                        )
                    }
                    else -> {
                        Text("Status: ${appointment.status.uppercase()}", style = MaterialTheme.typography.bodyMedium, color = GreyText)
                    }
                }
            }
        }

        // Quick Clinician Note (Immutable Record + No Auto-Prescriptions)
        if (appointment.status in listOf("in_progress", "completed")) {
            HomigoCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Shield, contentDescription = null, tint = PrimaryTeal)
                        Spacer(Modifier.width(6.dp))
                        Text("Signed Visit Summary Note (Immutable)", style = MaterialTheme.typography.titleSmall)
                    }
                    Text(
                        text = "Safety rule: Clinician-written notes only — no algorithm-generated prescriptions. Once signed, corrections are added as addenda.",
                        style = MaterialTheme.typography.labelSmall,
                        color = GreyText
                    )
                    OutlinedTextField(
                        value = visitNoteInput,
                        onValueChange = { visitNoteInput = it },
                        label = { Text("Observations & Care Plan (signed by ${profile?.name ?: "Clinician"})") },
                        minLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    HomigoButton(
                        text = "Sign & Save Visit Note",
                        icon = Icons.Filled.NoteAdd,
                        enabled = visitNoteInput.isNotBlank(),
                        onClick = {
                            onAddClinicalNote(appointment, visitNoteInput)
                            visitNoteInput = ""
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        OutlinedButton(
            onClick = onOpenEmergency1122,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, DangerRed),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Icon(Icons.Filled.Emergency, contentDescription = null, tint = DangerRed)
            Spacer(Modifier.width(6.dp))
            Text("Red-Flag Emergency? Open 1122 Guidance", color = DangerRed)
        }
    }
}

@Composable
private fun FeeRow(label: String, value: String, bold: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium, color = if (bold) DeepTeal else GreyText)
    }
}
