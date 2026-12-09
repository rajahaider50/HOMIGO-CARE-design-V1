/**
 * HOMIGO CARE — Admin Dashboard & Approvals Queue (Master PDF v6.0 Section 8)
 * Technology: Kotlin / Jetpack Compose Material 3
 */
package com.example.ui.admin

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AdminDashboardSnapshot
import com.example.data.AdminDestination
import com.example.data.ProfessionalDocument
import com.example.data.ProfessionalProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FilterBarRow
import com.example.ui.components.HomigoButton
import com.example.ui.components.HomigoCard
import com.example.ui.components.HomigoSearchBar
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.RatingStarsBadge
import com.example.ui.components.ReasonInputDialog
import com.example.ui.components.StatusBadge
import com.example.ui.theme.BorderTeal
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GreyText
import com.example.ui.theme.InkText
import com.example.ui.theme.LightTealBg
import com.example.ui.theme.LocalHomigoStrings
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SectionSurface
import com.example.ui.theme.SoftDangerBg
import com.example.ui.theme.SoftSuccessBg
import com.example.ui.theme.SoftWarningBg
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@Composable
fun AdminDashboardScreen(
    snapshot: AdminDashboardSnapshot,
    onOpenUsers: () -> Unit,
    onOpenApprovals: (String) -> Unit,
    onOpenAppointments: () -> Unit,
    onOpenPayments: () -> Unit,
    onOpenComplaints: () -> Unit,
    onNavigate: (AdminDestination) -> Unit
) {
    val strings = LocalHomigoStrings.current
    val pendingPros = snapshot.professionals.filter { it.approvalStatus == "pending" }
    val approvedPros = snapshot.professionals.count { it.approvalStatus == "approved" }
    val openComplaints = snapshot.complaints.count { it.status == "open" || it.status == "assigned" }
    val revenuePkr = snapshot.payments.filter { it.status == "paid" }.sumOf { it.amountPkr }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = strings.dashboard,
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "Tap any summary card to open its filtered operational list.",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // Clickable KPI Grid (2 columns)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KpiStatCard(
                        title = strings.totalUsers,
                        value = snapshot.users.size.toString(),
                        icon = Icons.Filled.Group,
                        accent = PrimaryTeal,
                        bg = LightTealBg,
                        onClick = onOpenUsers,
                        modifier = Modifier.weight(1f).testTag("kpi_total_users")
                    )
                    KpiStatCard(
                        title = strings.approvedPros,
                        value = approvedPros.toString(),
                        icon = Icons.Filled.VerifiedUser,
                        accent = SuccessGreen,
                        bg = SoftSuccessBg,
                        onClick = { onOpenApprovals("Approved") },
                        modifier = Modifier.weight(1f).testTag("kpi_approved_pros")
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KpiStatCard(
                        title = strings.pendingApprovals,
                        value = pendingPros.size.toString(),
                        icon = Icons.Filled.PendingActions,
                        accent = WarningAmber,
                        bg = SoftWarningBg,
                        onClick = { onOpenApprovals("Pending") },
                        modifier = Modifier.weight(1f).testTag("kpi_pending_approvals")
                    )
                    KpiStatCard(
                        title = strings.appointmentsToday,
                        value = snapshot.appointments.size.toString(),
                        icon = Icons.Filled.CalendarToday,
                        accent = DeepTeal,
                        bg = LightTealBg,
                        onClick = onOpenAppointments,
                        modifier = Modifier.weight(1f).testTag("kpi_appointments_today")
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KpiStatCard(
                        title = strings.revenueSimulated,
                        value = "PKR $revenuePkr",
                        icon = Icons.Filled.AttachMoney,
                        accent = GoldAccent,
                        bg = LightTealBg,
                        onClick = onOpenPayments,
                        modifier = Modifier.weight(1f).testTag("kpi_revenue")
                    )
                    KpiStatCard(
                        title = strings.openComplaints,
                        value = openComplaints.toString(),
                        icon = Icons.Filled.ReportProblem,
                        accent = DangerRed,
                        bg = SoftDangerBg,
                        onClick = onOpenComplaints,
                        modifier = Modifier.weight(1f).testTag("kpi_complaints")
                    )
                }
            }
        }

        // Quick Pending Queue
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Pending Approvals (${pendingPros.size})", style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = { onOpenApprovals("Pending") }) {
                    Text("View Queue", color = PrimaryTeal, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (pendingPros.isEmpty()) {
            item {
                HomigoCard {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("All caught up!", style = MaterialTheme.typography.titleMedium)
                        Text("No professionals currently waiting for verification.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        } else {
            items(pendingPros.take(3), key = { it.id }) { prof ->
                HomigoCard(onClick = { onOpenApprovals("Pending") }) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        InitialsAvatar(name = prof.name, photoUrl = prof.photoUrl, sizeDp = 46)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(prof.name, style = MaterialTheme.typography.titleMedium)
                            Text("${prof.category} • ${prof.city} • ${prof.licenceNo}", style = MaterialTheme.typography.bodyMedium)
                        }
                        StatusBadge(prof.approvalStatus)
                    }
                }
            }
        }

        // Recent Audit Log + Shortcuts
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Recent Audit Trail", style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = { onNavigate(AdminDestination.AUDIT_LOGS) }) {
                    Text("All Logs", color = PrimaryTeal, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        items(snapshot.auditLogs.take(4), key = { it.id }) { log ->
            HomigoCard {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(log.action, style = MaterialTheme.typography.labelLarge, color = DeepTeal)
                        Text(log.targetCollection, style = MaterialTheme.typography.labelSmall, color = GreyText)
                    }
                    Text(log.reason, style = MaterialTheme.typography.bodyLarge)
                    Text("By ${log.actorEmail} (${log.actorRole})", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun KpiStatCard(
    title: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    bg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    HomigoCard(modifier = modifier, onClick = onClick) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(color = bg, shape = RoundedCornerShape(10.dp)) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.padding(8.dp).size(20.dp))
            }
            Text(value, style = MaterialTheme.typography.headlineSmall, color = InkText)
            Text(title, style = MaterialTheme.typography.labelSmall, color = GreyText)
        }
    }
}

@Composable
fun AdminApprovalsScreen(
    snapshot: AdminDashboardSnapshot,
    selectedFilter: String,
    onSelectFilter: (String) -> Unit,
    onApproveOrReject: (String, Boolean, String) -> Unit
) {
    val strings = LocalHomigoStrings.current
    val isSuperAdmin = snapshot.settings.activeAdminRole == "super_admin"
    var searchQuery by remember { mutableStateOf("") }
    var sortBy by remember { mutableStateOf("Pending First") }
    var actionTarget by remember { mutableStateOf<Pair<ProfessionalProfile, Boolean>?>(null) }
    var previewDoc by remember { mutableStateOf<ProfessionalDocument?>(null) }

    val filtered = remember(snapshot.professionals, selectedFilter, searchQuery, sortBy) {
        snapshot.professionals
            .filter { p ->
                val matchesTab = when (selectedFilter) {
                    "Pending" -> p.approvalStatus == "pending"
                    "Approved" -> p.approvalStatus == "approved"
                    "Rejected" -> p.approvalStatus == "rejected"
                    else -> true
                }
                val q = searchQuery.trim().lowercase()
                val matchesQuery = q.isEmpty() ||
                    p.name.lowercase().contains(q) ||
                    p.city.lowercase().contains(q) ||
                    p.category.lowercase().contains(q) ||
                    p.licenceNo.lowercase().contains(q)
                matchesTab && matchesQuery
            }
            .let { list ->
                when (sortBy) {
                    "Fee Low→High" -> list.sortedBy { it.feePkr }
                    "Experience" -> list.sortedByDescending { it.experienceYears }
                    else -> list.sortedBy { if (it.approvalStatus == "pending") 0 else 1 }
                }
            }
    }

    actionTarget?.let { (prof, approve) ->
        ReasonInputDialog(
            title = if (approve) "Approve ${prof.name}" else "Reject ${prof.name}",
            confirmLabel = if (approve) strings.approve else strings.reject,
            confirmColor = if (approve) SuccessGreen else DangerRed,
            initialReason = if (approve) "Documents verified against PMDC/CNIC demo rules" else "",
            onDismiss = { actionTarget = null },
            onConfirm = { reason ->
                onApproveOrReject(prof.id, approve, reason)
                actionTarget = null
            }
        )
    }

    previewDoc?.let { doc ->
        DocumentZoomPreviewDialog(doc = doc, onDismiss = { previewDoc = null })
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(strings.approvals, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(8.dp))
            HomigoSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Search doctor, licence, city..."
            )
            Spacer(Modifier.height(10.dp))
            FilterBarRow(
                options = listOf("Pending", "Approved", "Rejected", "All"),
                selected = selectedFilter,
                onSelect = onSelectFilter,
                resultCount = filtered.size,
                hasActiveFilters = selectedFilter != "All" || searchQuery.isNotBlank(),
                onClearFilters = {
                    searchQuery = ""
                    onSelectFilter("All")
                }
            )
            // Sort Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Pending First", "Fee Low→High", "Experience").forEach { sortOption ->
                    OutlinedButton(
                        onClick = { sortBy = sortOption },
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, if (sortBy == sortOption) PrimaryTeal else BorderTeal)
                    ) {
                        Text(
                            sortOption,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (sortBy == sortOption) PrimaryTeal else GreyText
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(onClearFilters = {
                    searchQuery = ""
                    onSelectFilter("All")
                })
            }
        } else {
            items(filtered, key = { it.id }) { prof ->
                val docs = snapshot.documents.filter { it.professionalId == prof.id }
                HomigoCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            InitialsAvatar(name = prof.name, photoUrl = prof.photoUrl, sizeDp = 52)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(prof.name, style = MaterialTheme.typography.titleMedium)
                                Text("${prof.category} • ${prof.speciality}", style = MaterialTheme.typography.bodyMedium)
                                Text("${prof.city} (${prof.area}) • ${prof.experienceYears} yrs • PKR ${prof.feePkr}", style = MaterialTheme.typography.labelSmall)
                            }
                            StatusBadge(prof.approvalStatus)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            RatingStarsBadge(prof.rating, prof.reviewCount)
                            Surface(color = LightTealBg, shape = RoundedCornerShape(20.dp)) {
                                Row(Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Badge, contentDescription = null, tint = DeepTeal, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(prof.verificationBadge, style = MaterialTheme.typography.labelSmall, color = DeepTeal)
                                }
                            }
                        }

                        Text(
                            text = "Licence: ${prof.licenceNo} • CNIC: ${prof.maskedCnic}",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkText
                        )
                        Text(prof.bio, style = MaterialTheme.typography.bodyMedium)

                        if (prof.rejectionReason.isNotBlank()) {
                            Text("Last rejection reason: ${prof.rejectionReason}", color = DangerRed, style = MaterialTheme.typography.labelSmall)
                        }

                        // Documents list with Zoom Preview + Download
                        Text("Uploaded Documents (${docs.size})", style = MaterialTheme.typography.labelLarge)
                        if (docs.isEmpty()) {
                            Text("No documents uploaded yet.", style = MaterialTheme.typography.labelSmall)
                        } else {
                            docs.forEach { doc ->
                                Surface(
                                    color = SectionSurface,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, BorderTeal),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Filled.Description, contentDescription = null, tint = PrimaryTeal)
                                        Spacer(Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(doc.title, style = MaterialTheme.typography.bodyLarge)
                                            Text("${doc.docType} • ${doc.status}", style = MaterialTheme.typography.labelSmall)
                                        }
                                        IconButton(
                                            onClick = { previewDoc = doc },
                                            modifier = Modifier.testTag("preview_doc_${doc.id}")
                                        ) {
                                            Icon(Icons.Filled.ZoomIn, contentDescription = "Preview & zoom document", tint = PrimaryTeal)
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HomigoButton(
                                text = strings.approve,
                                icon = Icons.Filled.CheckCircle,
                                containerColor = SuccessGreen,
                                enabled = isSuperAdmin,
                                onClick = { actionTarget = prof to true },
                                modifier = Modifier.weight(1f),
                                testTag = "approve_${prof.id}"
                            )
                            HomigoButton(
                                text = strings.reject,
                                icon = Icons.Filled.Close,
                                containerColor = DangerRed,
                                enabled = isSuperAdmin,
                                onClick = { actionTarget = prof to false },
                                modifier = Modifier.weight(1f),
                                testTag = "reject_${prof.id}"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DocumentZoomPreviewDialog(
    doc: ProfessionalDocument,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var zoom by remember { mutableFloatStateOf(1f) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${doc.docType} Preview (${String.format("%.1fx", zoom)})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(doc.title, style = MaterialTheme.typography.titleMedium)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(LightTealBg)
                        .pointerInput(Unit) {
                            detectTransformGestures { _, _, scaleChange, _ ->
                                zoom = (zoom * scaleChange).coerceIn(1f, 3f)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (doc.cloudinaryUrl.startsWith("http")) {
                        AsyncImage(
                            model = doc.cloudinaryUrl,
                            contentDescription = doc.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer(scaleX = zoom, scaleY = zoom)
                        )
                    } else {
                        Column(
                            modifier = Modifier
                                .padding(16.dp)
                                .graphicsLayer(scaleX = zoom, scaleY = zoom),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.Badge, contentDescription = null, tint = DeepTeal, modifier = Modifier.size(48.dp))
                            Text("DEMO VERIFICATION CERTIFICATE", style = MaterialTheme.typography.labelLarge, color = DeepTeal)
                            Text(doc.title, style = MaterialTheme.typography.bodyMedium)
                            Text("Source: ${doc.cloudinaryUrl}", style = MaterialTheme.typography.labelSmall, color = GreyText)
                            Text("Pinch or tap Zoom button to inspect", style = MaterialTheme.typography.labelSmall, color = PrimaryTeal)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { zoom = if (zoom >= 2f) 1f else zoom + 0.5f },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.ZoomIn, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Zoom")
                    }
                    OutlinedButton(
                        onClick = {
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "HOMIGO CARE Document Verification Export\nTitle: ${doc.title}\nType: ${doc.docType}\nURL: ${doc.cloudinaryUrl}")
                            }
                            context.startActivity(Intent.createChooser(share, "Export Document Info"))
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Export")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = PrimaryTeal) }
        }
    )
}
