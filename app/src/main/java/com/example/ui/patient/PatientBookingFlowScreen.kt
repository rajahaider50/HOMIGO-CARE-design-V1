/**
 * HOMIGO CARE — Patient Multi-Step Booking Flow (PA-09: Service -> Slot/Chaperone -> Red-Flag Checklist -> Fee Breakup -> Confirm + Arrival OTP)
 * Technology: Kotlin / Jetpack Compose Material 3
 */
package com.example.ui.patient

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppointmentRecord
import com.example.data.HealthcareService
import com.example.data.PatientWorkspaceSnapshot
import com.example.data.ProfessionalProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HomigoButton
import com.example.ui.components.HomigoCard
import com.example.ui.theme.BorderTeal
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.GreyText
import com.example.ui.theme.LightTealBg
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.SoftDangerBg
import com.example.ui.theme.SoftSuccessBg
import com.example.ui.theme.SuccessGreen

@Composable
fun PatientBookingFlowScreen(
    snapshot: PatientWorkspaceSnapshot,
    professional: ProfessionalProfile?,
    initialBookingForName: String?,
    onConfirmBooking: (
        professional: ProfessionalProfile,
        service: HealthcareService,
        bookingForName: String,
        visitMode: String,
        scheduledSlot: String,
        address: String,
        genderPreference: String,
        chaperoneRequested: Boolean,
        paymentMethod: String,
        onDone: (AppointmentRecord) -> Unit
    ) -> Unit,
    onOpenEmergency1122: () -> Unit,
    onOpenTracking: (String) -> Unit,
    onBackToBookings: () -> Unit
) {
    if (professional == null) {
        EmptyStateCard(onClearFilters = onBackToBookings)
        return
    }

    val services = remember(snapshot.services, professional.category) {
        val matching = snapshot.services.filter { it.categoryName.equals(professional.category, ignoreCase = true) }
        matching.ifEmpty { snapshot.services }
    }
    var selectedService by remember(services) { mutableStateOf(services.firstOrNull() ?: HealthcareService(title = "Home Consultation", minFeePkr = professional.feePkr)) }
    var bookingFor by remember { mutableStateOf(initialBookingForName ?: snapshot.profile.name) }
    var visitMode by remember { mutableStateOf(if (professional.homeVisitEnabled) "home" else "online") }
    var selectedSlot by remember { mutableStateOf("Today, 05:00 PM") }
    var address by remember { mutableStateOf(snapshot.profile.address.ifBlank { "${snapshot.profile.area}, ${snapshot.profile.city}" }) }
    var genderPreference by remember { mutableStateOf("Any") }
    var chaperoneRequested by remember { mutableStateOf(false) }

    // Red-flag emergency symptoms (must ALL be unchecked + non-emergency box checked)
    var rfChestPain by remember { mutableStateOf(false) }
    var rfBreathing by remember { mutableStateOf(false) }
    var rfBleeding by remember { mutableStateOf(false) }
    var rfUnconscious by remember { mutableStateOf(false) }
    var confirmNonEmergency by remember { mutableStateOf(false) }

    var paymentMethod by remember { mutableStateOf("Cash on Visit (Simulated)") }
    var step by remember { mutableIntStateOf(1) }
    var bookedRecord by remember { mutableStateOf<AppointmentRecord?>(null) }

    val anyRedFlag = rfChestPain || rfBreathing || rfBleeding || rfUnconscious

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LinearProgressIndicator(
            progress = { step / 5f },
            color = PrimaryTeal,
            trackColor = LightTealBg,
            modifier = Modifier.fillMaxWidth().height(8.dp)
        )
        Text("Step $step of 5 — Booking with ${professional.name}", style = MaterialTheme.typography.titleMedium, color = DeepTeal)

        when (step) {
            1 -> HomigoCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("1. Select Service, Patient & Mode", style = MaterialTheme.typography.titleMedium)
                    Text("Service", style = MaterialTheme.typography.labelLarge)
                    services.forEach { srv ->
                        val selected = selectedService.id == srv.id
                        Surface(
                            color = if (selected) LightTealBg else MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (selected) PrimaryTeal else BorderTeal),
                            onClick = { selectedService = srv },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Text(srv.title, style = MaterialTheme.typography.titleSmall)
                                Text("Fee range: PKR ${srv.minFeePkr}–${srv.maxFeePkr}", style = MaterialTheme.typography.labelSmall, color = PrimaryTeal)
                            }
                        }
                    }

                    Text("Booking For", style = MaterialTheme.typography.labelLarge)
                    val patientChoices = listOf(snapshot.profile.name) + snapshot.familyMembers.map { "${it.name} (${it.relation})" }
                    patientChoices.forEach { option ->
                        FilterChip(
                            selected = bookingFor == option,
                            onClick = { bookingFor = option },
                            label = { Text(option) }
                        )
                    }

                    Text("Visit Mode", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (professional.homeVisitEnabled) {
                            FilterChip(selected = visitMode == "home", onClick = { visitMode = "home" }, label = { Text("Home Visit") })
                        }
                        if (professional.onlineEnabled) {
                            FilterChip(selected = visitMode == "online", onClick = { visitMode = "online" }, label = { Text("Online Video") })
                        }
                    }

                    HomigoButton(
                        text = "Next: Date, Address & Chaperone",
                        onClick = { step = 2 },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "booking_step1_next"
                    )
                }
            }

            2 -> HomigoCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("2. Slot, Address & Safety Preferences", style = MaterialTheme.typography.titleMedium)
                    listOf("Today, 05:00 PM", "Today, 07:30 PM", "Tomorrow, 11:00 AM", "Tomorrow, 04:00 PM").forEach { slot ->
                        FilterChip(
                            selected = selectedSlot == slot,
                            onClick = { selectedSlot = slot },
                            label = { Text(slot) }
                        )
                    }
                    if (visitMode == "home") {
                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text("Home Visit Address (${snapshot.profile.city})") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Text("Clinician Gender Preference", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Any", "Female", "Male").forEach { g ->
                            FilterChip(selected = genderPreference == g, onClick = { genderPreference = g }, label = { Text(g) })
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Request Chaperone / Family Presence", style = MaterialTheme.typography.bodyLarge)
                            Text("Recommended for home visits per safety policy.", style = MaterialTheme.typography.bodySmall, color = GreyText)
                        }
                        Switch(checked = chaperoneRequested, onCheckedChange = { chaperoneRequested = it })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { step = 1 }, modifier = Modifier.weight(1f)) { Text("Back") }
                        HomigoButton(
                            text = "Next: Red-Flag Check",
                            onClick = { step = 3 },
                            modifier = Modifier.weight(1f),
                            testTag = "booking_step2_next"
                        )
                    }
                }
            }

            3 -> HomigoCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Shield, contentDescription = null, tint = DangerRed)
                        Spacer(Modifier.width(8.dp))
                        Text("3. Mandatory Red-Flag Safety Checklist", style = MaterialTheme.typography.titleMedium)
                    }
                    Text("HOMIGO CARE is ONLY for non-emergency visits. Tick any active symptom:", style = MaterialTheme.typography.bodyMedium)

                    RedFlagRow("Severe chest pain or pressure", rfChestPain) { rfChestPain = it }
                    RedFlagRow("Difficulty breathing / choking", rfBreathing) { rfBreathing = it }
                    RedFlagRow("Uncontrolled bleeding or severe trauma", rfBleeding) { rfBleeding = it }
                    RedFlagRow("Unconsciousness, seizure, or sudden stroke signs", rfUnconscious) { rfUnconscious = it }

                    if (anyRedFlag) {
                        Surface(color = SoftDangerBg, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, DangerRed)) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    "URGENT SAFETY WARNING: Do NOT wait for a scheduled home visit. Call Rescue 1122 or go to the nearest hospital emergency immediately.",
                                    color = DangerRed,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                HomigoButton(
                                    text = "Open Emergency 1122",
                                    containerColor = DangerRed,
                                    icon = Icons.Filled.Emergency,
                                    onClick = onOpenEmergency1122,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    } else {
                        HorizontalDivider(color = BorderTeal)
                        RedFlagRow("I confirm this is a non-emergency visit and none of the red-flag symptoms above are present.", confirmNonEmergency) {
                            confirmNonEmergency = it
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { step = 2 }, modifier = Modifier.weight(1f)) { Text("Back") }
                        HomigoButton(
                            text = "Next: Fee Breakup",
                            enabled = !anyRedFlag && confirmNonEmergency,
                            onClick = { step = 4 },
                            modifier = Modifier.weight(1f),
                            testTag = "booking_step3_next"
                        )
                    }
                }
            }

            4 -> {
                val profFee = professional.feePkr.coerceAtLeast(selectedService.minFeePkr)
                val platformFee = selectedService.platformFeePkr
                val travelFee = if (visitMode == "home") selectedService.travelFeePkr else 0L
                val totalFee = profFee + platformFee + travelFee

                HomigoCard {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Payments, contentDescription = null, tint = PrimaryTeal)
                            Spacer(Modifier.width(8.dp))
                            Text("4. Transparent PKR Fee Breakup (Simulated)", style = MaterialTheme.typography.titleMedium)
                        }
                        Surface(color = LightTealBg, shape = RoundedCornerShape(12.dp)) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Clinician: ${professional.name} (${selectedService.title})", style = MaterialTheme.typography.titleSmall)
                                Text("Professional Fee: PKR $profFee", style = MaterialTheme.typography.bodyMedium)
                                Text("Platform Coordination Fee: PKR $platformFee", style = MaterialTheme.typography.bodyMedium)
                                Text("Travel Fee: PKR $travelFee", style = MaterialTheme.typography.bodyMedium)
                                HorizontalDivider(Modifier.padding(vertical = 4.dp), color = BorderTeal)
                                Text("Total Payable (Simulated): PKR $totalFee", style = MaterialTheme.typography.titleMedium, color = DeepTeal)
                            }
                        }
                        Text(
                            "Cancellation / Refund Rule: Free cancellation or reschedule ≥ 2 hours prior. Simulated receipt only — no real money charged in prototype.",
                            style = MaterialTheme.typography.bodySmall,
                            color = GreyText
                        )
                        Text("Payment Method (Simulated Display)", style = MaterialTheme.typography.labelLarge)
                        listOf("Cash on Visit (Simulated)", "JazzCash (Simulated)", "EasyPaisa (Simulated)", "Bank Transfer (Simulated)").forEach { m ->
                            FilterChip(
                                selected = paymentMethod == m,
                                onClick = { paymentMethod = m },
                                label = { Text(m) }
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { step = 3 }, modifier = Modifier.weight(1f)) { Text("Back") }
                            HomigoButton(
                                text = "Confirm Booking",
                                onClick = {
                                    onConfirmBooking(
                                        professional,
                                        selectedService,
                                        bookingFor,
                                        visitMode,
                                        selectedSlot,
                                        address,
                                        genderPreference,
                                        chaperoneRequested,
                                        paymentMethod
                                    ) { created ->
                                        bookedRecord = created
                                        step = 5
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                testTag = "booking_confirm_button"
                            )
                        }
                    }
                }
            }

            else -> {
                val created = bookedRecord
                HomigoCard(containerColor = SoftSuccessBg) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Booking Created & Queued!", style = MaterialTheme.typography.titleLarge, color = DeepTeal)
                        }
                        if (created != null) {
                            Text("Service: ${created.serviceTitle} with ${created.professionalName}", style = MaterialTheme.typography.bodyLarge)
                            Text("Patient: ${created.patientName} • Slot: ${created.scheduledSlot}", style = MaterialTheme.typography.bodyMedium)
                            Text("Total (Simulated): PKR ${created.totalFeePkr} (${created.paymentMethod})", style = MaterialTheme.typography.bodyMedium)
                            Surface(color = LightTealBg, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, PrimaryTeal)) {
                                Column(Modifier.padding(14.dp)) {
                                    Text("4-Digit Arrival OTP (Share ONLY when professional arrives)", style = MaterialTheme.typography.labelSmall, color = DeepTeal)
                                    Text(created.arrivalOtp, style = MaterialTheme.typography.headlineMedium, color = PrimaryTeal, fontWeight = FontWeight.Bold)
                                }
                            }
                            Text("WhatsApp & Email confirmation alerts logged (Prototype).", style = MaterialTheme.typography.labelSmall, color = GreyText)
                            HomigoButton(
                                text = "Track Live Visit & Arrival OTP",
                                onClick = { onOpenTracking(created.id) },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "booking_open_tracking"
                            )
                        }
                        OutlinedButton(onClick = onBackToBookings, modifier = Modifier.fillMaxWidth()) {
                            Text("View My Bookings")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RedFlagRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
    }
}
