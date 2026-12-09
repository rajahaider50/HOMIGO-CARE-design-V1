/**
 * HOMIGO CARE — Patient Bookings & Live Tracking Screens (PA-10 My Bookings + Rating, PA-11 Live Tracking + Arrival OTP)
 * Technology: Kotlin / Jetpack Compose Material 3
 */
package com.example.ui.patient

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppointmentRecord
import com.example.data.PatientWorkspaceSnapshot
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FilterBarRow
import com.example.ui.components.HomigoButton
import com.example.ui.components.HomigoCard
import com.example.ui.components.HomigoSearchBar
import com.example.ui.components.RatingStarsBadge
import com.example.ui.components.ReasonInputDialog
import com.example.ui.components.StatusBadge
import com.example.ui.theme.BorderTeal
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GreyText
import com.example.ui.theme.LightTealBg
import com.example.ui.theme.LocalHomigoStrings
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.SoftDangerBg
import com.example.ui.theme.SuccessGreen

@Composable
fun PatientMyBookingsScreen(
    snapshot: PatientWorkspaceSnapshot,
    onTrackAppointment: (String) -> Unit,
    onCancelBooking: (String, String) -> Unit,
    onRescheduleBooking: (String, String, String) -> Unit,
    onSubmitReview: (AppointmentRecord, Double, String) -> Unit,
    onBrowseDoctors: () -> Unit
) {
    val strings = LocalHomigoStrings.current
    var selectedTab by remember { mutableStateOf("Upcoming") }
    var searchQuery by remember { mutableStateOf("") }
    var modeFilter by remember { mutableStateOf("All") }

    var cancelTarget by remember { mutableStateOf<AppointmentRecord?>(null) }
    var rescheduleTarget by remember { mutableStateOf<AppointmentRecord?>(null) }
    var rateTarget by remember { mutableStateOf<AppointmentRecord?>(null) }

    cancelTarget?.let { appt ->
        ReasonInputDialog(
            title = "Cancel ${appt.serviceTitle}",
            confirmLabel = strings.cancel,
            confirmColor = DangerRed,
            onDismiss = { cancelTarget = null },
            onConfirm = { reason ->
                onCancelBooking(appt.id, reason)
                cancelTarget = null
            }
        )
    }

    rescheduleTarget?.let { appt ->
        var newSlot by remember { mutableStateOf("Tomorrow, 11:30 AM") }
        var reason by remember { mutableStateOf("Schedule change requested by patient") }
        AlertDialog(
            onDismissRequest = { rescheduleTarget = null },
            title = { Text("Reschedule Booking") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = newSlot, onValueChange = { newSlot = it }, label = { Text("New Time Slot") })
                    OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Reason") })
                }
            },
            confirmButton = {
                HomigoButton(
                    text = strings.reschedule,
                    onClick = {
                        if (newSlot.isNotBlank() && reason.isNotBlank()) {
                            onRescheduleBooking(appt.id, newSlot.trim(), reason.trim())
                            rescheduleTarget = null
                        }
                    }
                )
            },
            dismissButton = { TextButton(onClick = { rescheduleTarget = null }) { Text("Close") } }
        )
    }

    rateTarget?.let { appt ->
        var stars by remember { mutableIntStateOf(5) }
        var comment by remember { mutableStateOf("Respectful and clear home care consultation.") }
        AlertDialog(
            onDismissRequest = { rateTarget = null },
            title = { Text("Rate ${appt.professionalName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                        (1..5).forEach { s ->
                            IconButton(onClick = { stars = s }) {
                                Icon(
                                    imageVector = if (s <= stars) Icons.Filled.Star else Icons.Filled.StarBorder,
                                    contentDescription = "$s Stars",
                                    tint = GoldAccent,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it },
                        label = { Text("Feedback Comment") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                HomigoButton(
                    text = "Submit ${stars}★ Review",
                    onClick = {
                        onSubmitReview(appt, stars.toDouble(), comment.trim())
                        rateTarget = null
                    },
                    testTag = "pa_submit_review_button"
                )
            },
            dismissButton = { TextButton(onClick = { rateTarget = null }) { Text("Cancel") } }
        )
    }

    val filtered = remember(snapshot.appointments, selectedTab, searchQuery, modeFilter) {
        val q = searchQuery.trim().lowercase()
        snapshot.appointments.filter { a ->
            val st = a.status.lowercase()
            val matchesTab = when (selectedTab) {
                "Upcoming" -> st in listOf("pending", "confirmed", "on_way", "arrived", "in_progress")
                "Completed" -> st == "completed"
                "Cancelled" -> st == "cancelled"
                else -> true
            }
            val matchesMode = modeFilter == "All" || a.visitMode.equals(modeFilter, ignoreCase = true)
            val matchesQuery = q.isEmpty() ||
                a.professionalName.lowercase().contains(q) ||
                a.serviceTitle.lowercase().contains(q) ||
                a.scheduledSlot.lowercase().contains(q)
            matchesTab && matchesMode && matchesQuery
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(strings.patientBookings, style = MaterialTheme.typography.headlineSmall)
                OutlinedButton(onClick = onBrowseDoctors, shape = RoundedCornerShape(14.dp)) {
                    Text("+ New Booking")
                }
            }
            Spacer(Modifier.height(8.dp))
            HomigoSearchBar(query = searchQuery, onQueryChange = { searchQuery = it }, placeholder = "Search doctor, service, slot...")
            Spacer(Modifier.height(8.dp))
            FilterBarRow(
                options = listOf("Upcoming", "Completed", "Cancelled", "All"),
                selected = selectedTab,
                onSelect = { selectedTab = it },
                resultCount = filtered.size,
                onClearFilters = { selectedTab = "All"; searchQuery = ""; modeFilter = "All" },
                hasActiveFilters = selectedTab != "All" || searchQuery.isNotBlank() || modeFilter != "All"
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "home", "online").forEach { m ->
                    FilterChip(
                        selected = modeFilter == m,
                        onClick = { modeFilter = m },
                        label = { Text(m.replaceFirstChar { it.uppercase() }) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(onClearFilters = { selectedTab = "All"; searchQuery = ""; modeFilter = "All" })
            }
        } else {
            items(filtered, key = { it.id }) { appt ->
                val isUpcoming = appt.status.lowercase() in listOf("pending", "confirmed", "on_way", "arrived", "in_progress")
                HomigoCard {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(appt.serviceTitle, style = MaterialTheme.typography.titleMedium)
                                Text("${appt.professionalName} • ${appt.patientName}", style = MaterialTheme.typography.bodySmall, color = GreyText)
                            }
                            StatusBadge(appt.status)
                        }
                        Text("${appt.scheduledSlot} • ${appt.visitMode.uppercase()} • ${appt.area}, ${appt.city}", style = MaterialTheme.typography.bodySmall)
                        Text("Total: PKR ${appt.totalFeePkr} (${appt.paymentMethod}) • Arrival OTP: ${appt.arrivalOtp}", style = MaterialTheme.typography.labelSmall, color = PrimaryTeal)

                        if (isUpcoming) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                HomigoButton(
                                    text = "Track Visit",
                                    onClick = { onTrackAppointment(appt.id) },
                                    modifier = Modifier.weight(1f),
                                    testTag = "pa_track_${appt.id}"
                                )
                                OutlinedButton(onClick = { rescheduleTarget = appt }, modifier = Modifier.weight(1f)) {
                                    Text(strings.reschedule)
                                }
                            }
                            OutlinedButton(
                                onClick = { cancelTarget = appt },
                                border = BorderStroke(1.dp, DangerRed),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(strings.cancel, color = DangerRed)
                            }
                        } else if (appt.status.lowercase() == "completed") {
                            if (appt.rating > 0.0) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    RatingStarsBadge(appt.rating, 1L)
                                    Text(appt.reviewComment, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                }
                            } else {
                                HomigoButton(
                                    text = "Rate Visit (1–5★)",
                                    onClick = { rateTarget = appt },
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "pa_rate_${appt.id}"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PatientTrackingScreen(
    appointment: AppointmentRecord?,
    onAdvanceStageDemo: (AppointmentRecord) -> Unit,
    onOpenEmergency1122: () -> Unit,
    onBackToBookings: () -> Unit
) {
    val context = LocalContext.current
    if (appointment == null) {
        EmptyStateCard(onClearFilters = onBackToBookings)
        return
    }

    val stages = listOf(
        "pending" to "Booking Received",
        "confirmed" to "Professional Accepted & Confirmed",
        "on_way" to "Professional On My Way",
        "arrived" to "Arrived at Location (Verify Arrival OTP)",
        "in_progress" to "Visit Started",
        "completed" to "Visit Completed"
    )
    val currentIdx = stages.indexOfFirst { it.first == appointment.status.lowercase() }.coerceAtLeast(0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HomigoCard {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(appointment.professionalName, style = MaterialTheme.typography.titleLarge)
                    StatusBadge(appointment.status)
                }
                Text("${appointment.serviceTitle} • ${appointment.scheduledSlot}", style = MaterialTheme.typography.bodyMedium)
                Text("Location: ${appointment.area}, ${appointment.city}", style = MaterialTheme.typography.bodySmall, color = GreyText)
            }
        }

        HomigoCard(containerColor = LightTealBg) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("4-Digit Arrival OTP", style = MaterialTheme.typography.labelLarge, color = DeepTeal)
                Text(appointment.arrivalOtp, style = MaterialTheme.typography.headlineMedium, color = PrimaryTeal, fontWeight = FontWeight.Bold)
                Text(
                    "Share this code ONLY when ${appointment.professionalName} reaches your door and shows verified ID.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        HomigoCard {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Live Visit Progress Timeline", style = MaterialTheme.typography.titleMedium)
                stages.forEachIndexed { idx, (_, label) ->
                    val reached = idx <= currentIdx
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (reached) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                            contentDescription = label,
                            tint = if (reached) SuccessGreen else GreyText,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (idx == currentIdx) FontWeight.Bold else FontWeight.Normal,
                                color = if (reached) DeepTeal else GreyText
                            )
                        )
                    }
                }
                HorizontalDivider(color = BorderTeal)
                if (appointment.status.lowercase() != "completed" && appointment.status.lowercase() != "cancelled") {
                    OutlinedButton(
                        onClick = { onAdvanceStageDemo(appointment) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("pa_advance_tracking_demo")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("[Demo Pitching] Advance Next Visit Stage")
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    val uri = Uri.parse("geo:0,0?q=${Uri.encode("${appointment.area}, ${appointment.city}")}")
                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Open Maps")
            }
            HomigoButton(
                text = "Emergency 1122",
                containerColor = DangerRed,
                icon = Icons.Filled.Emergency,
                onClick = onOpenEmergency1122,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
