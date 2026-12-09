/**
 * HOMIGO CARE — Admin Payments, Complaints, Notifications & Content CMS Screens
 * Technology: Kotlin / Jetpack Compose Material 3
 */
package com.example.ui.admin

import android.content.Intent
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import com.example.data.AdminDashboardSnapshot
import com.example.data.ComplaintTicket
import com.example.data.ContentPage
import com.example.data.PaymentRecord
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FilterBarRow
import com.example.ui.components.HomigoButton
import com.example.ui.components.HomigoCard
import com.example.ui.components.HomigoSearchBar
import com.example.ui.components.ReasonInputDialog
import com.example.ui.components.StatusBadge
import com.example.ui.theme.BorderTeal
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.GreyText
import com.example.ui.theme.LocalHomigoStrings
import com.example.ui.theme.PrimaryTeal

@Composable
fun AdminPaymentsScreen(
    snapshot: AdminDashboardSnapshot,
    onRefundPayment: (String, String) -> Unit
) {
    val context = LocalContext.current
    val strings = LocalHomigoStrings.current
    val isSuperAdmin = snapshot.settings.activeAdminRole == "super_admin"
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("All") }
    var refundTarget by remember { mutableStateOf<PaymentRecord?>(null) }
    var receiptTarget by remember { mutableStateOf<PaymentRecord?>(null) }

    val filtered = remember(snapshot.payments, searchQuery, statusFilter) {
        snapshot.payments.filter { p ->
            val sOk = statusFilter == "All" || p.status.equals(statusFilter, ignoreCase = true)
            val q = searchQuery.trim().lowercase()
            val qOk = q.isEmpty() || p.receiptNo.lowercase().contains(q) || p.patientName.lowercase().contains(q) || p.method.lowercase().contains(q)
            sOk && qOk
        }
    }

    refundTarget?.let { pay ->
        ReasonInputDialog(
            title = "Simulated Refund (${pay.receiptNo})",
            confirmLabel = strings.refund,
            confirmColor = DangerRed,
            onDismiss = { refundTarget = null },
            onConfirm = { reason ->
                onRefundPayment(pay.id, reason)
                refundTarget = null
            }
        )
    }

    receiptTarget?.let { pay ->
        AlertDialog(
            onDismissRequest = { receiptTarget = null },
            title = { Text("Simulated Payment Receipt") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Receipt No: ${pay.receiptNo}", fontWeight = FontWeight.Bold)
                    Text("Patient: ${pay.patientName}")
                    Text("Professional: ${pay.professionalName}")
                    Text("Method: ${pay.method}")
                    Text("Amount (Simulated): PKR ${pay.amountPkr}")
                    Text("Platform Fee: PKR ${pay.platformFeePkr}")
                    Text("Status: ${pay.status}")
                    if (pay.refundReason.isNotBlank()) Text("Refund Reason: ${pay.refundReason}", color = DangerRed)
                    Text("Prototype Notice: No real payment charged.", style = MaterialTheme.typography.labelSmall, color = GreyText)
                }
            },
            confirmButton = { TextButton(onClick = { receiptTarget = null }) { Text("Close", color = PrimaryTeal) } }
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
                Text(strings.payments, style = MaterialTheme.typography.headlineSmall)
                OutlinedButton(
                    onClick = {
                        val csv = buildString {
                            appendLine("ReceiptNo,Patient,Professional,Method,AmountPKR,Status")
                            filtered.forEach {
                                appendLine("${it.receiptNo},${it.patientName},${it.professionalName},${it.method},${it.amountPkr},${it.status}")
                            }
                        }
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, csv)
                        }
                        context.startActivity(Intent.createChooser(intent, "Export Payments CSV (Simulated)"))
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Export")
                }
            }
            Spacer(Modifier.height(8.dp))
            HomigoSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Search receipt, patient, JazzCash/EasyPaisa..."
            )
            Spacer(Modifier.height(10.dp))
            FilterBarRow(
                options = listOf("All", "Paid", "Pending", "Refunded"),
                selected = statusFilter,
                onSelect = { statusFilter = it },
                resultCount = filtered.size,
                hasActiveFilters = statusFilter != "All" || searchQuery.isNotBlank(),
                onClearFilters = { searchQuery = ""; statusFilter = "All" }
            )
        }

        if (filtered.isEmpty()) {
            item { EmptyStateCard(onClearFilters = { searchQuery = ""; statusFilter = "All" }) }
        } else {
            items(filtered, key = { it.id }) { pay ->
                HomigoCard {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text("${pay.receiptNo} • PKR ${pay.amountPkr} (Sim)", style = MaterialTheme.typography.titleMedium)
                                Text("${pay.patientName} → ${pay.professionalName}", style = MaterialTheme.typography.bodyMedium)
                                Text("${pay.method} • Platform Fee: PKR ${pay.platformFeePkr}", style = MaterialTheme.typography.labelSmall)
                            }
                            StatusBadge(pay.status)
                        }
                        if (pay.refundReason.isNotBlank()) {
                            Text("Refund Reason: ${pay.refundReason}", color = DangerRed, style = MaterialTheme.typography.labelSmall)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { receiptTarget = pay }, shape = RoundedCornerShape(12.dp)) {
                                Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Receipt")
                            }
                            if (pay.status == "paid") {
                                OutlinedButton(
                                    enabled = isSuperAdmin,
                                    onClick = { refundTarget = pay },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, DangerRed)
                                ) {
                                    Icon(Icons.Filled.Replay, contentDescription = null, tint = DangerRed, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.refund, color = DangerRed)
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
fun AdminComplaintsScreen(
    snapshot: AdminDashboardSnapshot,
    selectedFilter: String,
    onSelectFilter: (String) -> Unit,
    onUpdateComplaint: (String, String, String, String) -> Unit
) {
    val strings = LocalHomigoStrings.current
    val isSuperAdmin = snapshot.settings.activeAdminRole == "super_admin"
    var searchQuery by remember { mutableStateOf("") }
    var editTarget by remember { mutableStateOf<ComplaintTicket?>(null) }

    val filtered = remember(snapshot.complaints, selectedFilter, searchQuery) {
        snapshot.complaints.filter { c ->
            val sOk = selectedFilter == "All" || c.status.equals(selectedFilter, ignoreCase = true)
            val q = searchQuery.trim().lowercase()
            val qOk = q.isEmpty() || c.referenceNo.lowercase().contains(q) || c.subject.lowercase().contains(q) || c.reporterName.lowercase().contains(q)
            sOk && qOk
        }
    }

    editTarget?.let { cmp ->
        var assigned by remember { mutableStateOf(cmp.assignedTo.ifBlank { "Support Lead (Demo)" }) }
        var reply by remember { mutableStateOf(cmp.adminReply) }
        var status by remember { mutableStateOf(cmp.status) }
        AlertDialog(
            onDismissRequest = { editTarget = null },
            title = { Text("Manage ${cmp.referenceNo}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = assigned, onValueChange = { assigned = it }, label = { Text("Assign To") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = reply, onValueChange = { reply = it }, label = { Text("Admin Reply") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("assigned", "resolved", "closed").forEach { st ->
                            OutlinedButton(
                                onClick = { status = st },
                                border = BorderStroke(1.dp, if (status == st) PrimaryTeal else BorderTeal)
                            ) { Text(st, style = MaterialTheme.typography.labelSmall) }
                        }
                    }
                }
            },
            confirmButton = {
                HomigoButton(
                    text = "Save",
                    onClick = {
                        onUpdateComplaint(cmp.id, status, assigned.trim(), reply.trim())
                        editTarget = null
                    }
                )
            },
            dismissButton = { TextButton(onClick = { editTarget = null }) { Text("Cancel") } }
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(strings.complaints, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(8.dp))
            HomigoSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Search Ref No. (HC-CMP-...), reporter, subject..."
            )
            Spacer(Modifier.height(10.dp))
            FilterBarRow(
                options = listOf("All", "Open", "Assigned", "Resolved", "Closed"),
                selected = selectedFilter,
                onSelect = onSelectFilter,
                resultCount = filtered.size,
                hasActiveFilters = selectedFilter != "All" || searchQuery.isNotBlank(),
                onClearFilters = { searchQuery = ""; onSelectFilter("All") }
            )
        }

        if (filtered.isEmpty()) {
            item { EmptyStateCard(onClearFilters = { searchQuery = ""; onSelectFilter("All") }) }
        } else {
            items(filtered, key = { it.id }) { cmp ->
                HomigoCard {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${cmp.referenceNo} • ${cmp.category}", style = MaterialTheme.typography.labelLarge, color = DeepTeal)
                            StatusBadge(cmp.status)
                        }
                        Text(cmp.subject, style = MaterialTheme.typography.titleMedium)
                        Text("${cmp.reporterName} (${cmp.reporterRole}): ${cmp.description}", style = MaterialTheme.typography.bodyMedium)
                        if (cmp.assignedTo.isNotBlank()) Text("Assigned: ${cmp.assignedTo}", style = MaterialTheme.typography.labelSmall)
                        if (cmp.adminReply.isNotBlank()) Text("Admin Reply: ${cmp.adminReply}", style = MaterialTheme.typography.labelSmall, color = PrimaryTeal)
                        HomigoButton(
                            text = "Assign / Reply / Close",
                            enabled = isSuperAdmin,
                            onClick = { editTarget = cmp },
                            testTag = "manage_complaint_${cmp.id}"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminNotificationsScreen(
    snapshot: AdminDashboardSnapshot,
    onSendNotification: (String, String, String, String) -> Unit
) {
    val strings = LocalHomigoStrings.current
    val isSuperAdmin = snapshot.settings.activeAdminRole == "super_admin"
    var segment by remember { mutableStateOf("all") }
    var channel by remember { mutableStateOf("WhatsApp") }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(strings.notifications, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(8.dp))
            HomigoCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Compose Broadcast / Targeted Alert", style = MaterialTheme.typography.titleMedium)
                    Text("Audience", style = MaterialTheme.typography.labelSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("all", "patients", "professionals", "single").forEach { seg ->
                            OutlinedButton(
                                onClick = { segment = seg },
                                border = BorderStroke(1.dp, if (segment == seg) PrimaryTeal else BorderTeal)
                            ) { Text(seg, style = MaterialTheme.typography.labelSmall) }
                        }
                    }
                    Text("Channel", style = MaterialTheme.typography.labelSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("WhatsApp", "Email", "Push").forEach { ch ->
                            OutlinedButton(
                                onClick = { channel = ch },
                                border = BorderStroke(1.dp, if (channel == ch) PrimaryTeal else BorderTeal)
                            ) { Text(ch, style = MaterialTheme.typography.labelSmall) }
                        }
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Notification Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Message Body") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    HomigoButton(
                        text = "Send via $channel",
                        icon = Icons.AutoMirrored.Filled.Send,
                        enabled = isSuperAdmin && title.trim().length >= 2 && body.trim().length >= 2,
                        onClick = {
                            onSendNotification(segment, channel, title.trim(), body.trim())
                            title = ""
                            body = ""
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "send_notification_button"
                    )
                }
            }
        }

        item {
            Text("Dispatch Log (${snapshot.notifications.size})", style = MaterialTheme.typography.titleLarge)
        }
        items(snapshot.notifications, key = { it.id }) { n ->
            HomigoCard {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(n.title, style = MaterialTheme.typography.titleMedium)
                        StatusBadge(n.channel)
                    }
                    Text(n.body, style = MaterialTheme.typography.bodyMedium)
                    Text("Target: ${n.targetSegment}", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
fun AdminContentCmsScreen(
    snapshot: AdminDashboardSnapshot,
    onSaveContentPage: (ContentPage) -> Unit
) {
    val strings = LocalHomigoStrings.current
    val isSuperAdmin = snapshot.settings.activeAdminRole == "super_admin"
    var selectedSlug by remember { mutableStateOf(snapshot.contentPages.firstOrNull()?.slug ?: "faq") }
    val activePage = snapshot.contentPages.find { it.slug == selectedSlug } ?: snapshot.contentPages.firstOrNull()

    var titleEn by remember(activePage?.id) { mutableStateOf(activePage?.titleEn ?: "") }
    var bodyEn by remember(activePage?.id) { mutableStateOf(activePage?.bodyEn ?: "") }
    var bodyRoman by remember(activePage?.id) { mutableStateOf(activePage?.bodyRomanUrdu ?: "") }
    var bodyUrdu by remember(activePage?.id) { mutableStateOf(activePage?.bodyUrdu ?: "") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(strings.contentCms, style = MaterialTheme.typography.headlineSmall)
            Text("Edits reflect immediately across Website & App Help/Terms screens.", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                snapshot.contentPages.forEach { p ->
                    OutlinedButton(
                        onClick = { selectedSlug = p.slug },
                        border = BorderStroke(1.dp, if (selectedSlug == p.slug) PrimaryTeal else BorderTeal)
                    ) {
                        Text(p.slug.uppercase(), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        if (activePage != null) {
            item {
                HomigoCard {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("English Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = bodyEn, onValueChange = { bodyEn = it }, label = { Text("English Body") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = bodyRoman, onValueChange = { bodyRoman = it }, label = { Text("Roman Urdu Body") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = bodyUrdu, onValueChange = { bodyUrdu = it }, label = { Text("Urdu Nastaliq Body") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                        HomigoButton(
                            text = strings.save,
                            icon = Icons.Filled.Save,
                            enabled = isSuperAdmin && titleEn.isNotBlank() && bodyEn.isNotBlank(),
                            onClick = {
                                onSaveContentPage(
                                    activePage.copy(
                                        titleEn = titleEn.trim(),
                                        bodyEn = bodyEn.trim(),
                                        bodyRomanUrdu = bodyRoman.trim(),
                                        bodyUrdu = bodyUrdu.trim()
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "save_cms_button"
                        )
                    }
                }
            }
        }
    }
}
