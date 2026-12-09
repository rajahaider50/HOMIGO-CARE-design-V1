/**
 * HOMIGO CARE — Admin Users/Professionals, Appointments & Services/Categories Screens
 * Technology: Kotlin / Jetpack Compose Material 3 + Android Photo Picker (PickVisualMedia)
 */
package com.example.ui.admin

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AdminDashboardSnapshot
import com.example.data.AppointmentRecord
import com.example.data.HealthcareService
import com.example.data.UserAccount
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FilterBarRow
import com.example.ui.components.HomigoButton
import com.example.ui.components.HomigoCard
import com.example.ui.components.HomigoSearchBar
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.ReasonInputDialog
import com.example.ui.components.StatusBadge
import com.example.ui.components.officialCategoryIcon
import com.example.ui.theme.BorderTeal
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.GreyText
import com.example.ui.theme.LightTealBg
import com.example.ui.theme.LocalHomigoStrings
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessGreen

@Composable
fun AdminUsersScreen(
    snapshot: AdminDashboardSnapshot,
    selectedFilter: String,
    onSelectFilter: (String) -> Unit,
    onToggleBlock: (String, Boolean, String) -> Unit
) {
    val strings = LocalHomigoStrings.current
    val isSuperAdmin = snapshot.settings.activeAdminRole == "super_admin"
    var searchQuery by remember { mutableStateOf("") }
    var cityFilter by remember { mutableStateOf("All Cities") }
    var blockTarget by remember { mutableStateOf<Pair<UserAccount, Boolean>?>(null) }

    val filtered = remember(snapshot.users, selectedFilter, searchQuery, cityFilter) {
        snapshot.users.filter { u ->
            val roleOk = when (selectedFilter) {
                "Patients" -> u.role == "patient"
                "Professionals" -> u.role == "professional"
                "Blocked" -> u.status == "blocked"
                else -> true
            }
            val cityOk = cityFilter == "All Cities" || u.city.equals(cityFilter, ignoreCase = true)
            val q = searchQuery.trim().lowercase()
            val qOk = q.isEmpty() || u.name.lowercase().contains(q) || u.phone.lowercase().contains(q) || u.city.lowercase().contains(q)
            roleOk && cityOk && qOk
        }
    }

    blockTarget?.let { (user, block) ->
        ReasonInputDialog(
            title = if (block) "Block ${user.name}" else "Unblock ${user.name}",
            confirmLabel = if (block) strings.block else strings.unblock,
            confirmColor = if (block) DangerRed else SuccessGreen,
            onDismiss = { blockTarget = null },
            onConfirm = { reason ->
                onToggleBlock(user.id, block, reason)
                blockTarget = null
            }
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(strings.usersAndPros, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(8.dp))
            HomigoSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = strings.searchHint
            )
            Spacer(Modifier.height(10.dp))
            FilterBarRow(
                options = listOf("All", "Patients", "Professionals", "Blocked"),
                selected = selectedFilter,
                onSelect = onSelectFilter,
                resultCount = filtered.size,
                hasActiveFilters = selectedFilter != "All" || cityFilter != "All Cities" || searchQuery.isNotBlank(),
                onClearFilters = {
                    searchQuery = ""
                    cityFilter = "All Cities"
                    onSelectFilter("All")
                }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All Cities", "Lahore", "Karachi", "Islamabad").forEach { city ->
                    OutlinedButton(
                        onClick = { cityFilter = city },
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, if (cityFilter == city) PrimaryTeal else BorderTeal)
                    ) {
                        Text(city, style = MaterialTheme.typography.labelSmall, color = if (cityFilter == city) PrimaryTeal else GreyText)
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(onClearFilters = {
                    searchQuery = ""
                    cityFilter = "All Cities"
                    onSelectFilter("All")
                })
            }
        } else {
            items(filtered, key = { it.id }) { user ->
                HomigoCard {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        InitialsAvatar(name = user.name, photoUrl = user.photoUrl, sizeDp = 46)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(user.name, style = MaterialTheme.typography.titleMedium)
                            Text("${user.role.uppercase()} • ${user.city} • ${user.phone}", style = MaterialTheme.typography.labelSmall)
                            StatusBadge(user.status)
                        }
                        val shouldBlock = user.status != "blocked"
                        OutlinedButton(
                            enabled = isSuperAdmin && user.role != "admin",
                            onClick = { blockTarget = user to shouldBlock },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (shouldBlock) DangerRed else SuccessGreen)
                        ) {
                            Icon(
                                if (shouldBlock) Icons.Filled.Block else Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = if (shouldBlock) DangerRed else SuccessGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                if (shouldBlock) strings.block else strings.unblock,
                                color = if (shouldBlock) DangerRed else SuccessGreen,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminAppointmentsScreen(
    snapshot: AdminDashboardSnapshot,
    selectedFilter: String,
    onSelectFilter: (String) -> Unit,
    onUpdateAppointment: (String, String, String, String) -> Unit
) {
    val strings = LocalHomigoStrings.current
    val isSuperAdmin = snapshot.settings.activeAdminRole == "super_admin"
    var searchQuery by remember { mutableStateOf("") }
    var receiptTarget by remember { mutableStateOf<AppointmentRecord?>(null) }
    var cancelTarget by remember { mutableStateOf<AppointmentRecord?>(null) }
    var rescheduleTarget by remember { mutableStateOf<AppointmentRecord?>(null) }

    val filtered = remember(snapshot.appointments, selectedFilter, searchQuery) {
        snapshot.appointments.filter { a ->
            val statusOk = when (selectedFilter) {
                "All" -> true
                else -> a.status.equals(selectedFilter, ignoreCase = true)
            }
            val q = searchQuery.trim().lowercase()
            val qOk = q.isEmpty() ||
                a.patientName.lowercase().contains(q) ||
                a.professionalName.lowercase().contains(q) ||
                a.city.lowercase().contains(q) ||
                a.serviceTitle.lowercase().contains(q)
            statusOk && qOk
        }
    }

    receiptTarget?.let { appt ->
        AlertDialog(
            onDismissRequest = { receiptTarget = null },
            title = { Text("Simulated Booking Receipt") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Patient: ${appt.patientName} (${appt.patientPhone})")
                    Text("Professional: ${appt.professionalName}")
                    Text("Service: ${appt.serviceTitle} (${appt.visitMode})")
                    Text("Slot: ${appt.scheduledSlot}")
                    Text("Arrival OTP (4-digit): ${appt.arrivalOtp}", fontWeight = FontWeight.Bold, color = DeepTeal)
                    Spacer(Modifier.height(4.dp))
                    Text("Professional Fee: PKR ${appt.professionalFeePkr}")
                    Text("Platform Fee: PKR ${appt.platformFeePkr}")
                    Text("Travel Fee: PKR ${appt.travelFeePkr}")
                    Text("Total (Simulated): PKR ${appt.totalFeePkr}", fontWeight = FontWeight.Bold)
                    Text("Method: ${appt.paymentMethod} • ${appt.paymentStatus}", color = GreyText)
                    Text("Red-flag checked: ${appt.redFlagChecked} • Chaperone: ${appt.chaperoneRequested}", style = MaterialTheme.typography.labelSmall)
                }
            },
            confirmButton = {
                TextButton(onClick = { receiptTarget = null }) { Text("Close", color = PrimaryTeal) }
            }
        )
    }

    cancelTarget?.let { appt ->
        ReasonInputDialog(
            title = "Cancel Appointment (${appt.patientName})",
            confirmLabel = strings.cancel,
            confirmColor = DangerRed,
            onDismiss = { cancelTarget = null },
            onConfirm = { reason ->
                onUpdateAppointment(appt.id, "cancelled", appt.scheduledSlot, reason)
                cancelTarget = null
            }
        )
    }

    rescheduleTarget?.let { appt ->
        var newSlot by remember { mutableStateOf("Tomorrow, 11:00 AM") }
        var reason by remember { mutableStateOf("Rescheduled by Admin Ops") }
        AlertDialog(
            onDismissRequest = { rescheduleTarget = null },
            title = { Text("Reschedule Appointment") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newSlot,
                        onValueChange = { newSlot = it },
                        label = { Text("New Date / Time Slot") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Audit Reason") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                HomigoButton(
                    text = strings.reschedule,
                    onClick = {
                        if (newSlot.isNotBlank() && reason.isNotBlank()) {
                            onUpdateAppointment(appt.id, "confirmed", newSlot.trim(), reason.trim())
                            rescheduleTarget = null
                        }
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { rescheduleTarget = null }) { Text("Close") }
            }
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(strings.appointments, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(8.dp))
            HomigoSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Search patient, doctor, city..."
            )
            Spacer(Modifier.height(10.dp))
            FilterBarRow(
                options = listOf("All", "Pending", "Confirmed", "Completed", "Cancelled"),
                selected = selectedFilter,
                onSelect = onSelectFilter,
                resultCount = filtered.size,
                hasActiveFilters = selectedFilter != "All" || searchQuery.isNotBlank(),
                onClearFilters = {
                    searchQuery = ""
                    onSelectFilter("All")
                }
            )
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(onClearFilters = {
                    searchQuery = ""
                    onSelectFilter("All")
                })
            }
        } else {
            items(filtered, key = { it.id }) { appt ->
                HomigoCard {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${appt.patientName} → ${appt.professionalName}", style = MaterialTheme.typography.titleMedium)
                                Text("${appt.serviceTitle} • ${appt.city} (${appt.area})", style = MaterialTheme.typography.bodyMedium)
                                Text("${appt.scheduledSlot} • Mode: ${appt.visitMode.uppercase()} • Arrival OTP: ${appt.arrivalOtp}", style = MaterialTheme.typography.labelSmall)
                            }
                            StatusBadge(appt.status)
                        }
                        Text(
                            text = "Fee Breakup: Prof PKR ${appt.professionalFeePkr} + Platform PKR ${appt.platformFeePkr} + Travel PKR ${appt.travelFeePkr} = Total PKR ${appt.totalFeePkr} (Simulated)",
                            style = MaterialTheme.typography.labelSmall,
                            color = DeepTeal
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { receiptTarget = appt },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Receipt")
                            }
                            if (appt.status != "cancelled" && appt.status != "completed") {
                                OutlinedButton(
                                    enabled = isSuperAdmin,
                                    onClick = { rescheduleTarget = appt },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.reschedule)
                                }
                                OutlinedButton(
                                    enabled = isSuperAdmin,
                                    onClick = { cancelTarget = appt },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, DangerRed)
                                ) {
                                    Icon(Icons.Filled.Cancel, contentDescription = null, tint = DangerRed, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.cancel, color = DangerRed)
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
fun AdminServicesScreen(
    snapshot: AdminDashboardSnapshot,
    onUpsertService: (HealthcareService, Boolean) -> Unit,
    onToggleCategory: (String, Boolean) -> Unit
) {
    val strings = LocalHomigoStrings.current
    val isSuperAdmin = snapshot.settings.activeAdminRole == "super_admin"
    var tab by remember { mutableIntStateOf(0) }
    var editingService by remember { mutableStateOf<Pair<HealthcareService, Boolean>?>(null) }

    editingService?.let { (initial, isNew) ->
        ServiceEditorDialog(
            initial = initial,
            isNew = isNew,
            categories = snapshot.categories.map { it.id to it.name },
            onDismiss = { editingService = null },
            onSave = { saved ->
                onUpsertService(saved, isNew)
                editingService = null
            }
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.services, style = MaterialTheme.typography.headlineSmall)
                if (tab == 0) {
                    HomigoButton(
                        text = "Add Service",
                        icon = Icons.Filled.Add,
                        enabled = isSuperAdmin,
                        onClick = {
                            editingService = HealthcareService(
                                categoryId = snapshot.categories.firstOrNull()?.id ?: "cat_doctor",
                                categoryName = snapshot.categories.firstOrNull()?.name ?: "Doctor"
                            ) to true
                        },
                        testTag = "add_service_button"
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            TabRow(selectedTabIndex = tab, containerColor = PureWhite) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Services (${snapshot.services.size})") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Categories (${snapshot.categories.size})") })
            }
        }

        if (tab == 0) {
            items(snapshot.services, key = { it.id }) { srv ->
                HomigoCard {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        InitialsAvatar(name = srv.title, photoUrl = srv.imageUrl, sizeDp = 48)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(srv.title, style = MaterialTheme.typography.titleMedium)
                            Text("${srv.categoryName} • PKR ${srv.minFeePkr}–${srv.maxFeePkr}", style = MaterialTheme.typography.bodyMedium)
                            Text("Platform: PKR ${srv.platformFeePkr} • Travel: PKR ${srv.travelFeePkr}", style = MaterialTheme.typography.labelSmall)
                            StatusBadge(if (srv.active) "active" else "inactive")
                        }
                        IconButton(
                            enabled = isSuperAdmin,
                            onClick = { editingService = srv to false }
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit service", tint = PrimaryTeal)
                        }
                    }
                }
            }
        } else {
            items(snapshot.categories, key = { it.id }) { cat ->
                HomigoCard {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(color = LightTealBg, shape = RoundedCornerShape(12.dp)) {
                            Icon(
                                officialCategoryIcon(cat.iconKey),
                                contentDescription = cat.name,
                                tint = DeepTeal,
                                modifier = Modifier.padding(10.dp).size(24.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(cat.name, style = MaterialTheme.typography.titleMedium)
                            Text(cat.description, style = MaterialTheme.typography.bodyMedium)
                        }
                        Switch(
                            checked = cat.active,
                            enabled = isSuperAdmin,
                            onCheckedChange = { onToggleCategory(cat.id, it) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ServiceEditorDialog(
    initial: HealthcareService,
    isNew: Boolean,
    categories: List<Pair<String, String>>,
    onDismiss: () -> Unit,
    onSave: (HealthcareService) -> Unit
) {
    var title by remember { mutableStateOf(initial.title) }
    var description by remember { mutableStateOf(initial.description) }
    var minFee by remember { mutableStateOf(initial.minFeePkr.toString()) }
    var maxFee by remember { mutableStateOf(initial.maxFeePkr.toString()) }
    var imageUrl by remember { mutableStateOf(initial.imageUrl) }
    var active by remember { mutableStateOf(initial.active) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) imageUrl = uri.toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNew) "Add Healthcare Service" else "Edit Service") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Service Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, maxLines = 2, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = minFee, onValueChange = { minFee = it }, label = { Text("Min PKR") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = maxFee, onValueChange = { maxFee = it }, label = { Text("Max PKR") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = imageUrl, onValueChange = { imageUrl = it }, label = { Text("Cloudinary Image URL / URI") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedButton(
                    onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Pick Real Service Photo (Android Photo Picker)")
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Active in Catalog")
                    Switch(checked = active, onCheckedChange = { active = it })
                }
            }
        },
        confirmButton = {
            HomigoButton(
                text = "Save",
                onClick = {
                    val minV = minFee.toLongOrNull() ?: 1000L
                    val maxV = (maxFee.toLongOrNull() ?: minV).coerceAtLeast(minV)
                    if (title.trim().length >= 2) {
                        onSave(
                            initial.copy(
                                categoryId = initial.categoryId.ifBlank { categories.firstOrNull()?.first ?: "cat_doctor" },
                                categoryName = initial.categoryName.ifBlank { categories.firstOrNull()?.second ?: "Doctor" },
                                title = title.trim(),
                                description = description.trim(),
                                minFeePkr = minV,
                                maxFeePkr = maxV,
                                imageUrl = imageUrl.trim(),
                                active = active
                            )
                        )
                    }
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
