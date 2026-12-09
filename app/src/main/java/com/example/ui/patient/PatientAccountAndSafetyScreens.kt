/**
 * HOMIGO CARE — Patient Account, Wallet, Notifications, Help/FAQ & Emergency Screens (PA-15, PA-16, PA-17, PA-18, PA-19)
 * Technology: Kotlin / Jetpack Compose Material 3
 */
package com.example.ui.patient

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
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
import com.example.data.AppLanguage
import com.example.data.PatientProfile
import com.example.data.PatientWorkspaceSnapshot
import com.example.data.WalletTransactionItem
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FilterBarRow
import com.example.ui.components.HomigoButton
import com.example.ui.components.HomigoCard
import com.example.ui.components.HomigoSearchBar
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.StatusBadge
import com.example.ui.theme.BorderTeal
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.GreyText
import com.example.ui.theme.InkText
import com.example.ui.theme.LightTealBg
import com.example.ui.theme.LocalHomigoStrings
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.SoftDangerBg
import com.example.ui.theme.SoftSuccessBg
import com.example.ui.theme.SuccessGreen

@Composable
fun PatientWalletPaymentsScreen(snapshot: PatientWorkspaceSnapshot) {
    val context = LocalContext.current
    val strings = LocalHomigoStrings.current
    var selectedReceipt by remember { mutableStateOf<WalletTransactionItem?>(null) }

    selectedReceipt?.let { tx ->
        val receiptBody = "HOMIGO CARE Simulated Receipt\nReceipt No: ${tx.receiptNo}\nItem: ${tx.title}\nAmount (Simulated): PKR ${tx.amountPkr}\nMethod: ${tx.method}"
        AlertDialog(
            onDismissRequest = { selectedReceipt = null },
            title = { Text("Simulated Receipt ${tx.receiptNo}") },
            text = { Text(receiptBody) },
            confirmButton = {
                HomigoButton(
                    text = "Share Receipt",
                    icon = Icons.Filled.Share,
                    onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, receiptBody)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share Receipt"))
                    }
                )
            },
            dismissButton = { TextButton(onClick = { selectedReceipt = null }) { Text("Close") } }
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HomigoCard(containerColor = LightTealBg) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = PrimaryTeal)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.walletPaymentsTitle, style = MaterialTheme.typography.titleMedium)
                    }
                    Text("PKR ${snapshot.simulatedWalletBalancePkr} (Simulated)", style = MaterialTheme.typography.headlineMedium, color = DeepTeal, fontWeight = FontWeight.Bold)
                    Text("Supported display methods: Cash on Visit • JazzCash (Sim) • EasyPaisa (Sim) • Bank (Sim). No real money charged in prototype.", style = MaterialTheme.typography.bodySmall, color = GreyText)
                }
            }
        }
        item { Text("Transaction & Receipt History (${snapshot.walletTransactions.size})", style = MaterialTheme.typography.titleMedium) }
        items(snapshot.walletTransactions, key = { it.id }) { tx ->
            HomigoCard(onClick = { selectedReceipt = tx }) {
                Row(Modifier.padding(14.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(tx.title, style = MaterialTheme.typography.titleSmall)
                        Text("${tx.method} • ${tx.receiptNo}", style = MaterialTheme.typography.bodySmall, color = GreyText)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        val prefix = if (tx.txType == "credit") "+" else "-"
                        Text(
                            text = "$prefix PKR ${tx.amountPkr}",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (tx.txType == "credit") SuccessGreen else DeepTeal
                        )
                        Text("Tap receipt", style = MaterialTheme.typography.labelSmall, color = PrimaryTeal)
                    }
                }
            }
        }
    }
}

@Composable
fun PatientNotificationsScreen(
    snapshot: PatientWorkspaceSnapshot,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit
) {
    val strings = LocalHomigoStrings.current
    var filter by remember { mutableStateOf("All") }
    val filtered = remember(snapshot.notifications, filter) {
        snapshot.notifications.filter { n ->
            when (filter) {
                "Unread" -> !n.read
                "Read" -> n.read
                else -> true
            }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Notifications, contentDescription = null, tint = PrimaryTeal)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.notifications, style = MaterialTheme.typography.headlineSmall)
                }
                TextButton(onClick = onMarkAllRead) {
                    Icon(Icons.Filled.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Mark All Read")
                }
            }
            Spacer(Modifier.height(6.dp))
            FilterBarRow(
                options = listOf("All", "Unread", "Read"),
                selected = filter,
                onSelect = { filter = it },
                resultCount = filtered.size,
                onClearFilters = { filter = "All" },
                hasActiveFilters = filter != "All"
            )
        }
        if (filtered.isEmpty()) {
            item { EmptyStateCard(onClearFilters = { filter = "All" }) }
        } else {
            items(filtered, key = { it.id }) { n ->
                HomigoCard(
                    onClick = { onMarkRead(n.id) },
                    containerColor = if (n.read) MaterialTheme.colorScheme.surface else LightTealBg
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(n.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            StatusBadge(if (n.read) "Read" else "Unread")
                        }
                        Text(n.body, style = MaterialTheme.typography.bodyMedium)
                        Text("Channel: ${n.channel}", style = MaterialTheme.typography.labelSmall, color = GreyText)
                    }
                }
            }
        }
    }
}

@Composable
fun PatientProfileSettingsScreen(
    snapshot: PatientWorkspaceSnapshot,
    currentLanguage: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onSaveProfile: (PatientProfile) -> Unit,
    onRequestDeleteAccount: (String) -> Unit
) {
    val p = snapshot.profile
    var name by remember(p) { mutableStateOf(p.name) }
    var phone by remember(p) { mutableStateOf(p.phone) }
    var city by remember(p) { mutableStateOf(p.city) }
    var area by remember(p) { mutableStateOf(p.area) }
    var address by remember(p) { mutableStateOf(p.address) }
    var emergencyPhone by remember(p) { mutableStateOf(p.emergencyContactPhone) }
    var photoUrl by remember(p) { mutableStateOf(p.photoUrl) }
    var consentLocation by remember(p) { mutableStateOf(p.consentLocation) }
    var consentMarketing by remember(p) { mutableStateOf(p.consentMarketing) }
    var confirmDeleteDialog by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) photoUrl = uri.toString()
    }

    if (confirmDeleteDialog) {
        AlertDialog(
            onDismissRequest = { confirmDeleteDialog = false },
            title = { Text("Request Account Deletion?") },
            text = { Text("This logs an account deletion request ticket for Admin review without deleting active audit trails.") },
            confirmButton = {
                HomigoButton(
                    text = "Submit Request",
                    containerColor = DangerRed,
                    onClick = {
                        onSaveProfile(p.copy(deleteRequested = true))
                        onRequestDeleteAccount("Patient requested account & data deletion review via PA-17.")
                        confirmDeleteDialog = false
                    }
                )
            },
            dismissButton = { TextButton(onClick = { confirmDeleteDialog = false }) { Text("Cancel") } }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HomigoCard {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    InitialsAvatar(name = name, photoUrl = photoUrl, sizeDp = 56)
                    OutlinedButton(onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                        Icon(Icons.Filled.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Update Photo")
                    }
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Lahore", "Karachi", "Islamabad", "Rawalpindi").forEach { c ->
                        FilterChip(selected = city == c, onClick = { city = c }, label = { Text(c) })
                    }
                }
                OutlinedTextField(value = area, onValueChange = { area = it }, label = { Text("Area") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Home Address") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = emergencyPhone, onValueChange = { emergencyPhone = it }, label = { Text("Emergency Contact Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                HorizontalDivider(color = BorderTeal)
                Text("App Language (Instant Switch)", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(selected = currentLanguage == lang, onClick = { onLanguageChange(lang) }, label = { Text(lang.displayName) })
                    }
                }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Location Area Matching Consent", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Switch(checked = consentLocation, onCheckedChange = { consentLocation = it })
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Marketing Updates Consent", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Switch(checked = consentMarketing, onCheckedChange = { consentMarketing = it })
                }

                HomigoButton(
                    text = "Save Profile & Privacy",
                    icon = Icons.Filled.Save,
                    onClick = {
                        onSaveProfile(
                            p.copy(
                                name = name.trim(),
                                phone = phone.trim(),
                                city = city,
                                area = area.trim(),
                                address = address.trim(),
                                emergencyContactPhone = emergencyPhone.trim(),
                                photoUrl = photoUrl,
                                consentLocation = consentLocation,
                                consentMarketing = consentMarketing
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "pa_save_profile_button"
                )

                OutlinedButton(
                    onClick = { confirmDeleteDialog = true },
                    border = BorderStroke(1.dp, DangerRed),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = DangerRed)
                    Spacer(Modifier.width(6.dp))
                    Text(if (p.deleteRequested) "Deletion Request Submitted" else "Request Account Deletion", color = DangerRed)
                }
            }
        }
    }
}

@Composable
fun PatientHelpFaqAboutScreen(
    snapshot: PatientWorkspaceSnapshot,
    currentLanguage: AppLanguage,
    onSubmitComplaint: (subject: String, category: String, description: String) -> Unit
) {
    val strings = LocalHomigoStrings.current
    var searchQuery by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Service") }
    var description by remember { mutableStateOf("") }
    var appFeedbackStars by remember { mutableIntStateOf(5) }
    var appFeedbackSubmitted by remember { mutableStateOf(false) }

    val matchingPages = remember(snapshot.contentPages, searchQuery) {
        val q = searchQuery.trim().lowercase()
        snapshot.contentPages.filter { page ->
            q.isEmpty() || page.titleEn.lowercase().contains(q) || page.bodyEn.lowercase().contains(q) || page.bodyRomanUrdu.lowercase().contains(q)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Help, contentDescription = null, tint = PrimaryTeal)
                Spacer(Modifier.width(8.dp))
                Text(strings.helpFaqTitle, style = MaterialTheme.typography.headlineSmall)
            }
            Spacer(Modifier.height(8.dp))
            HomigoSearchBar(query = searchQuery, onQueryChange = { searchQuery = it }, placeholder = "Search FAQ, Help, Terms, Privacy...")
        }
        items(matchingPages, key = { it.id }) { page ->
            HomigoCard {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (currentLanguage == AppLanguage.URDU_NASTALIQ && page.titleUrdu.isNotBlank()) page.titleUrdu else page.titleEn,
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepTeal
                    )
                    Text(
                        text = when (currentLanguage) {
                            AppLanguage.ENGLISH -> page.bodyEn
                            AppLanguage.ROMAN_URDU -> page.bodyRomanUrdu.ifBlank { page.bodyEn }
                            AppLanguage.URDU_NASTALIQ -> page.bodyUrdu.ifBlank { page.bodyEn }
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        item {
            HomigoCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Submit Support / Safety Complaint", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Service", "Tracking / OTP", "Payments", "Safety").forEach { c ->
                            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                        }
                    }
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject *") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("pa_complaint_subject"))
                    OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Describe issue *") }, minLines = 3, modifier = Modifier.fillMaxWidth().testTag("pa_complaint_desc"))
                    HomigoButton(
                        text = "Submit Complaint (Get Ref No.)",
                        enabled = subject.trim().length >= 3 && description.trim().length >= 5,
                        onClick = {
                            onSubmitComplaint(subject.trim(), category, description.trim())
                            subject = ""
                            description = ""
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "pa_submit_complaint"
                    )
                }
            }
        }

        item {
            HomigoCard(containerColor = if (appFeedbackSubmitted) SoftSuccessBg else MaterialTheme.colorScheme.surface) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("App Feedback & Rating", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (1..5).forEach { s ->
                            FilterChip(
                                selected = appFeedbackStars == s,
                                onClick = { appFeedbackStars = s },
                                label = { Text("${s}★") }
                            )
                        }
                    }
                    HomigoButton(
                        text = if (appFeedbackSubmitted) "Feedback Recorded ✓" else "Send App Feedback",
                        onClick = { appFeedbackSubmitted = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
fun PatientEmergency1122Screen(snapshot: PatientWorkspaceSnapshot) {
    val context = LocalContext.current
    val strings = LocalHomigoStrings.current
    val p = snapshot.profile

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(color = SoftDangerBg, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, DangerRed)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Emergency, contentDescription = null, tint = DangerRed, modifier = Modifier.size(30.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(strings.emergency1122, style = MaterialTheme.typography.headlineSmall, color = DangerRed)
                }
                Row(verticalAlignment = Alignment.Top) {
                    Icon(Icons.Filled.Warning, contentDescription = null, tint = DangerRed)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.emergencyNotResponse, style = MaterialTheme.typography.bodyLarge, color = InkText, fontWeight = FontWeight.Medium)
                }
                HomigoButton(
                    text = strings.call1122Now,
                    containerColor = DangerRed,
                    icon = Icons.Filled.Call,
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:1122")))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "pa_screen_call_1122"
                )
            }
        }

        HomigoCard {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Patient Location & Emergency Contact", style = MaterialTheme.typography.titleMedium)
                Text("Location: ${p.address.ifBlank { "${p.area}, ${p.city}" }}", style = MaterialTheme.typography.bodyMedium)
                Text("Emergency Contact: ${p.emergencyContactName.ifBlank { "Not set" }} (${p.emergencyContactPhone.ifBlank { "-" }})", style = MaterialTheme.typography.bodyMedium)
                if (p.emergencyContactPhone.isNotBlank()) {
                    OutlinedButton(
                        onClick = {
                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${p.emergencyContactPhone}")))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Call Emergency Contact")
                    }
                }
            }
        }

        HomigoCard {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Emergency Health Summary", style = MaterialTheme.typography.titleMedium)
                Text("Blood Group: ${p.bloodGroup}", style = MaterialTheme.typography.bodyMedium)
                Text("Allergies: ${p.allergies}", style = MaterialTheme.typography.bodyMedium)
                Text("Medications: ${p.medications}", style = MaterialTheme.typography.bodyMedium)
                DeterministicQrPreview(
                    payload = "EMERGENCY:${p.name}|${p.bloodGroup}|Allergies:${p.allergies}|Call:${p.emergencyContactPhone}",
                    modifier = Modifier.size(130.dp)
                )
            }
        }
    }
}
