/**
 * HOMIGO CARE — Professional Practice Management (PR-07 Patients & Immutable Addenda, PR-08 Schedule & Availability, PR-09 Earnings & Simulated Withdrawals)
 * Technology: Kotlin / Jetpack Compose Material 3
 */
package com.example.ui.professional

import android.content.Intent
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.data.AvailabilitySlotItem
import com.example.data.ClinicalNoteItem
import com.example.data.ProfessionalWorkspaceSnapshot
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HomigoButton
import com.example.ui.components.HomigoCard
import com.example.ui.components.HomigoSearchBar
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.KpiStatCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.BorderTeal
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GreyText
import com.example.ui.theme.LightTealBg
import com.example.ui.theme.LocalHomigoStrings
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftGoldBg
import com.example.ui.theme.SoftSuccessBg
import com.example.ui.theme.SoftWarningBg
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@Composable
fun ProPatientsScreen(
    snapshot: ProfessionalWorkspaceSnapshot,
    onAddClinicalNote: (AppointmentRecord, String, String, String) -> Unit
) {
    val strings = LocalHomigoStrings.current
    var query by remember { mutableStateOf("") }
    var noteTargetAppt by remember { mutableStateOf<AppointmentRecord?>(null) }
    var addendumParent by remember { mutableStateOf<ClinicalNoteItem?>(null) }
    var noteText by remember { mutableStateOf("") }

    if (noteTargetAppt != null) {
        val isAddendum = addendumParent != null
        AlertDialog(
            onDismissRequest = {
                noteTargetAppt = null
                addendumParent = null
            },
            containerColor = PureWhite,
            title = { Text(if (isAddendum) "Add Immutable Clinical Addendum" else "New Signed Visit Summary") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isAddendum) {
                            "Signed records cannot be edited or deleted. This addendum links permanently to original note by ${addendumParent!!.signedBy}."
                        } else {
                            "Patient: ${noteTargetAppt!!.patientName}. Clinician-authored observations only — no automated prescriptions."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = GreyText
                    )
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text(if (isAddendum) "Correction / Addendum Text" else "Clinical Observation Summary") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("pr_clinical_note_input")
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (noteText.isNotBlank()) {
                            onAddClinicalNote(
                                noteTargetAppt!!,
                                noteText,
                                if (isAddendum) "addendum" else "visit_summary",
                                addendumParent?.id ?: ""
                            )
                            noteText = ""
                            noteTargetAppt = null
                            addendumParent = null
                        }
                    }
                ) { Text("Sign & Save", color = PrimaryTeal) }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        noteTargetAppt = null
                        addendumParent = null
                    }
                ) { Text("Cancel") }
            }
        )
    }

    val groupedPatients = remember(snapshot.appointments, query) {
        snapshot.appointments
            .filter {
                query.isBlank() ||
                    it.patientName.contains(query, ignoreCase = true) ||
                    it.area.contains(query, ignoreCase = true) ||
                    it.serviceTitle.contains(query, ignoreCase = true)
            }
            .groupBy { it.patientName }
            .entries
            .toList()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HomigoSearchBar(
                query = query,
                onQueryChange = { query = it },
                placeholder = "Search assigned patients, area, service...",
                testTag = "pr_patients_search"
            )
        }
        item {
            Surface(color = LightTealBg, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Lock, contentDescription = null, tint = DeepTeal, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Privacy & Governance: Only patients with appointments assigned to you appear here. Signed clinical notes are immutable; corrections use addenda.",
                        style = MaterialTheme.typography.labelSmall,
                        color = DeepTeal
                    )
                }
            }
        }
        item {
            Text(strings.resultsCount(groupedPatients.size), style = MaterialTheme.typography.labelLarge, color = GreyText)
        }
        if (groupedPatients.isEmpty()) {
            item {
                EmptyStateCard(
                    message = "No assigned patients match your search.",
                    actionLabel = "Clear Search",
                    onAction = { query = "" }
                )
            }
        } else {
            items(groupedPatients, key = { it.key }) { (patientName, appts) ->
                val latestAppt = appts.first()
                val patientNotes = snapshot.clinicalNotes.filter {
                    it.patientName == patientName || appts.any { a -> a.id == it.appointmentId }
                }
                HomigoCard {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            InitialsAvatar(patientName, "", size = 44.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(patientName, style = MaterialTheme.typography.titleMedium)
                                Text("${appts.size} visit(s) • ${latestAppt.area}, ${latestAppt.city}", style = MaterialTheme.typography.bodySmall, color = GreyText)
                            }
                            OutlinedButton(
                                onClick = {
                                    addendumParent = null
                                    noteTargetAppt = latestAppt
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.NoteAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Add Note")
                            }
                        }

                        HorizontalDivider(color = BorderTeal)
                        Text("Immutable Clinical Records & Addenda (${patientNotes.size})", style = MaterialTheme.typography.labelLarge, color = DeepTeal)
                        if (patientNotes.isEmpty()) {
                            Text("No clinical notes recorded yet.", style = MaterialTheme.typography.bodySmall, color = GreyText)
                        } else {
                            patientNotes.forEach { note ->
                                Surface(
                                    color = if (note.noteType == "addendum") SoftGoldBg else SectionSurfaceSurface(),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, BorderTeal),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            StatusBadge(
                                                text = if (note.noteType == "addendum") "ADDENDUM" else "SIGNED SUMMARY",
                                                color = if (note.noteType == "addendum") GoldAccent else PrimaryTeal,
                                                bgColor = if (note.noteType == "addendum") PureWhite else LightTealBg
                                            )
                                            if (note.noteType != "addendum") {
                                                TextButton(
                                                    onClick = {
                                                        addendumParent = note
                                                        noteTargetAppt = latestAppt
                                                    }
                                                ) { Text("+ Addendum", style = MaterialTheme.typography.labelSmall) }
                                            }
                                        }
                                        Text(note.noteText, style = MaterialTheme.typography.bodySmall)
                                        Text("Signed: ${note.signedBy}", style = MaterialTheme.typography.labelSmall, color = GreyText)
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

@Composable
private fun SectionSurfaceSurface() = com.example.ui.theme.SectionSurface

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProScheduleScreen(
    snapshot: ProfessionalWorkspaceSnapshot,
    onSaveAvailability: (AvailabilitySlotItem) -> Unit
) {
    val slotState = snapshot.availability
    var selectedSlots by remember(slotState.id, slotState.timeSlots) { mutableStateOf(slotState.timeSlots) }
    var leaveDates by remember(slotState.id, slotState.leaveDates) { mutableStateOf(slotState.leaveDates) }
    var serviceAreas by remember(slotState.id, slotState.serviceAreas) { mutableStateOf(slotState.serviceAreas) }
    var availableToday by remember(slotState.id, slotState.availableToday) { mutableStateOf(slotState.availableToday) }
    var homeVisitEnabled by remember(slotState.id, slotState.homeVisitEnabled) { mutableStateOf(slotState.homeVisitEnabled) }
    var onlineEnabled by remember(slotState.id, slotState.onlineEnabled) { mutableStateOf(slotState.onlineEnabled) }

    var newLeaveInput by remember { mutableStateOf("") }
    var newAreaInput by remember { mutableStateOf("") }

    val standardSlots = listOf(
        "08:30 AM", "09:30 AM", "11:00 AM", "12:30 PM",
        "02:30 PM", "04:30 PM", "06:00 PM", "07:30 PM"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        HomigoCard {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = PrimaryTeal)
                    Spacer(Modifier.width(8.dp))
                    Text("Availability & Visit Mode Toggles", style = MaterialTheme.typography.titleMedium)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Available Today for Bookings")
                    Switch(checked = availableToday, onCheckedChange = { availableToday = it })
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Home Visits Enabled")
                    Switch(checked = homeVisitEnabled, onCheckedChange = { homeVisitEnabled = it })
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Online Video Consultations Enabled")
                    Switch(checked = onlineEnabled, onCheckedChange = { onlineEnabled = it })
                }
            }
        }

        HomigoCard {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Daily Time Slots (${selectedSlots.size} active)", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    standardSlots.forEach { slot ->
                        val active = slot in selectedSlots
                        FilterChip(
                            selected = active,
                            onClick = {
                                selectedSlots = if (active) selectedSlots - slot else selectedSlots + slot
                            },
                            label = { Text(slot) }
                        )
                    }
                }
            }
        }

        HomigoCard {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Service Areas (${serviceAreas.size})", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    serviceAreas.forEach { area ->
                        FilterChip(
                            selected = true,
                            onClick = { serviceAreas = serviceAreas - area },
                            label = { Text("$area ×") }
                        )
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newAreaInput,
                        onValueChange = { newAreaInput = it },
                        label = { Text("Add Area (e.g. Johar Town)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = {
                            if (newAreaInput.isNotBlank()) {
                                serviceAreas = (serviceAreas + newAreaInput.trim()).distinct()
                                newAreaInput = ""
                            }
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) { Icon(Icons.Filled.Add, contentDescription = "Add Area") }
                }
            }
        }

        HomigoCard {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Leave / Off Days (${leaveDates.size})", style = MaterialTheme.typography.titleMedium)
                if (leaveDates.isEmpty()) {
                    Text("No off days scheduled.", style = MaterialTheme.typography.bodySmall, color = GreyText)
                } else {
                    leaveDates.forEach { d ->
                        Surface(color = SoftWarningBg, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(d, style = MaterialTheme.typography.bodySmall)
                                IconButton(onClick = { leaveDates = leaveDates - d }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Remove leave", tint = WarningAmber)
                                }
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newLeaveInput,
                        onValueChange = { newLeaveInput = it },
                        label = { Text("Leave Date (e.g. 2026-12-30)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = {
                            if (newLeaveInput.isNotBlank()) {
                                leaveDates = (leaveDates + newLeaveInput.trim()).distinct()
                                newLeaveInput = ""
                            }
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) { Icon(Icons.Filled.Add, contentDescription = "Add Leave") }
                }
            }
        }

        HomigoButton(
            text = "Save Schedule & Availability",
            icon = Icons.Filled.CheckCircle,
            onClick = {
                onSaveAvailability(
                    slotState.copy(
                        timeSlots = selectedSlots,
                        leaveDates = leaveDates,
                        serviceAreas = serviceAreas,
                        homeVisitEnabled = homeVisitEnabled,
                        onlineEnabled = onlineEnabled,
                        availableToday = availableToday
                    )
                )
            },
            modifier = Modifier.fillMaxWidth(),
            testTag = "pr_save_schedule_btn"
        )
    }
}

@Composable
fun ProEarningsWalletScreen(
    snapshot: ProfessionalWorkspaceSnapshot,
    onRequestWithdrawal: (Long, String, String, String) -> Unit,
    onOpenAppointments: () -> Unit = {}
) {
    val context = LocalContext.current
    var showWithdrawDialog by remember { mutableStateOf(false) }
    var showPendingInfo by remember { mutableStateOf(false) }
    var amountStr by remember { mutableStateOf(snapshot.availableForWithdrawalPkr.coerceAtLeast(500L).toString()) }
    var method by remember { mutableStateOf("JazzCash (Sim)") }
    var accountTitle by remember { mutableStateOf(snapshot.profile?.name ?: "Clinician") }
    var maskedNo by remember { mutableStateOf("0301-***4321") }

    if (showPendingInfo) {
        AlertDialog(
            onDismissRequest = { showPendingInfo = false },
            containerColor = PureWhite,
            title = { Text("Pending Earnings (Simulated)") },
            text = {
                Text(
                    "Pending PKR ${snapshot.pendingEarningsPkr} moves to Available balance once scheduled visits are completed and verified with Arrival OTP."
                )
            },
            confirmButton = {
                TextButton(onClick = { showPendingInfo = false }) { Text("Got It", color = PrimaryTeal) }
            }
        )
    }

    if (showWithdrawDialog) {
        AlertDialog(
            onDismissRequest = { showWithdrawDialog = false },
            containerColor = PureWhite,
            title = { Text("Request Simulated Withdrawal") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Available Balance: PKR ${snapshot.availableForWithdrawalPkr} (Prototype simulation — no real payout).", style = MaterialTheme.typography.bodySmall, color = GreyText)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("JazzCash (Sim)", "EasyPaisa (Sim)", "Bank (Sim)").forEach { m ->
                            FilterChip(selected = method == m, onClick = { method = m }, label = { Text(m) })
                        }
                    }
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Amount (PKR)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = accountTitle,
                        onValueChange = { accountTitle = it },
                        label = { Text("Account Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = maskedNo,
                        onValueChange = { maskedNo = it },
                        label = { Text("Masked Account / Mobile") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val amt = amountStr.toLongOrNull() ?: 0L
                        onRequestWithdrawal(amt, method, accountTitle, maskedNo)
                        showWithdrawDialog = false
                    }
                ) { Text("Submit Request", color = PrimaryTeal) }
            },
            dismissButton = { TextButton(onClick = { showWithdrawDialog = false }) { Text("Cancel") } }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiStatCard(
                    title = "Available (Sim)",
                    value = "PKR ${snapshot.availableForWithdrawalPkr}",
                    icon = Icons.Filled.AccountBalanceWallet,
                    accentColor = SuccessGreen,
                    onClick = { showWithdrawDialog = true },
                    modifier = Modifier.weight(1f)
                )
                KpiStatCard(
                    title = "Pending (Sim)",
                    value = "PKR ${snapshot.pendingEarningsPkr}",
                    icon = Icons.Filled.AccountBalanceWallet,
                    accentColor = WarningAmber,
                    onClick = { showPendingInfo = true },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            HomigoCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Net Earnings (Sim)", style = MaterialTheme.typography.titleMedium)
                        Text("PKR ${snapshot.totalNetEarningsPkr}", style = MaterialTheme.typography.titleMedium, color = DeepTeal, fontWeight = FontWeight.Bold)
                    }
                    Text("Total Withdrawn (Demo): PKR ${snapshot.withdrawnTotalPkr}", style = MaterialTheme.typography.bodySmall, color = GreyText)
                    HomigoButton(
                        text = "Withdraw Available Balance (Simulated)",
                        icon = Icons.Filled.AccountBalanceWallet,
                        enabled = snapshot.availableForWithdrawalPkr >= 100L,
                        onClick = { showWithdrawDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "pr_request_withdraw_btn"
                    )
                }
            }
        }

        item { SectionHeader("Simulated Visit Earnings Ledger (${snapshot.earnings.size})") }
        if (snapshot.earnings.isEmpty()) {
            item {
                EmptyStateCard(
                    message = "Complete an appointment to see simulated earnings & receipts here.",
                    actionLabel = "View Appointments",
                    onAction = onOpenAppointments
                )
            }
        } else {
            items(snapshot.earnings, key = { it.id }) { e ->
                HomigoCard {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(e.serviceTitle, style = MaterialTheme.typography.titleSmall)
                                Text("Patient: ${e.patientName} • Ref: ${e.receiptNo}", style = MaterialTheme.typography.bodySmall, color = GreyText)
                            }
                            StatusBadge(
                                text = e.status.uppercase(),
                                color = if (e.status == "available") SuccessGreen else WarningAmber,
                                bgColor = if (e.status == "available") SoftSuccessBg else SoftWarningBg
                            )
                        }
                        Text("Gross PKR ${e.grossPkr} − Platform PKR ${e.platformFeePkr} = Net PKR ${e.netEarningPkr}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = DeepTeal)
                        OutlinedButton(
                            onClick = {
                                val receipt = "HOMIGO CARE (PROTOTYPE SIMULATED RECEIPT)\nReceipt: ${e.receiptNo}\nClinician: ${snapshot.profile?.name}\nService: ${e.serviceTitle}\nGross: PKR ${e.grossPkr}\nPlatform Fee: PKR ${e.platformFeePkr}\nNet Earning: PKR ${e.netEarningPkr}"
                                context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, receipt)
                                }, "Share Earning Receipt"))
                            },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Share Simulated Receipt")
                        }
                    }
                }
            }
        }

        item { SectionHeader("Withdrawal Requests (${snapshot.withdrawals.size})") }
        items(snapshot.withdrawals, key = { it.id }) { w ->
            HomigoCard {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("${w.referenceNo} • ${w.method}", style = MaterialTheme.typography.titleSmall)
                        Text("PKR ${w.amountPkr} → ${w.maskedAccountNo}", style = MaterialTheme.typography.bodySmall, color = GreyText)
                    }
                    StatusBadge(
                        text = w.status.uppercase(),
                        color = if (w.status == "processed_demo") SuccessGreen else WarningAmber,
                        bgColor = if (w.status == "processed_demo") SoftSuccessBg else SoftWarningBg
                    )
                }
            }
        }
    }
}
