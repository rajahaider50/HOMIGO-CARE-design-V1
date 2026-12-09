/**
 * HOMIGO CARE — Patient Health Passport, Medical Records & Family Screens (PA-12, PA-13, PA-14)
 * Technology: Kotlin / Jetpack Compose Material 3 / Canvas QR Preview / PickVisualMedia
 */
package com.example.ui.patient

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Save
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.data.FamilyMemberItem
import com.example.data.MedicalRecordItem
import com.example.data.PatientProfile
import com.example.data.PatientWorkspaceSnapshot
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FilterBarRow
import com.example.ui.components.HomigoButton
import com.example.ui.components.HomigoCard
import com.example.ui.components.HomigoSearchBar
import com.example.ui.components.StatusBadge
import com.example.ui.theme.BorderTeal
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.GreyText
import com.example.ui.theme.InkText
import com.example.ui.theme.LightTealBg
import com.example.ui.theme.LocalHomigoStrings
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.PureWhite
import kotlin.math.abs

@Composable
fun PatientHealthPassportScreen(
    snapshot: PatientWorkspaceSnapshot,
    onSavePassport: (PatientProfile) -> Unit
) {
    val context = LocalContext.current
    val strings = LocalHomigoStrings.current
    val p = snapshot.profile
    var bloodGroup by remember(p) { mutableStateOf(p.bloodGroup) }
    var allergies by remember(p) { mutableStateOf(p.allergies) }
    var medications by remember(p) { mutableStateOf(p.medications) }
    var conditions by remember(p) { mutableStateOf(p.chronicConditions) }
    var emergencyName by remember(p) { mutableStateOf(p.emergencyContactName) }
    var emergencyPhone by remember(p) { mutableStateOf(p.emergencyContactPhone) }
    var shareConsent by remember(p) { mutableStateOf(p.sharePassportConsent) }
    var showQrPreview by remember { mutableStateOf(false) }

    val summaryText = remember(p.name, bloodGroup, allergies, medications, conditions, emergencyName, emergencyPhone) {
        "HOMIGO CARE Health Passport (Patient-Entered / Demo)\n" +
            "Patient: ${p.name} | City: ${p.city}\n" +
            "Blood Group: $bloodGroup\n" +
            "Allergies: $allergies\n" +
            "Medications: $medications\n" +
            "Conditions: $conditions\n" +
            "Emergency Contact: $emergencyName ($emergencyPhone)"
    }

    if (showQrPreview) {
        AlertDialog(
            onDismissRequest = { showQrPreview = false },
            title = { Text("Health Passport Summary QR") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    DeterministicQrPreview(payload = summaryText, modifier = Modifier.size(180.dp))
                    Text(summaryText, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                HomigoButton(
                    text = "Share Summary",
                    icon = Icons.Filled.Share,
                    onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "HOMIGO CARE Health Passport")
                            putExtra(Intent.EXTRA_TEXT, summaryText)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share Health Passport"))
                    }
                )
            },
            dismissButton = { TextButton(onClick = { showQrPreview = false }) { Text("Close") } }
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Badge, contentDescription = null, tint = PrimaryTeal)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.healthPassportTitle, style = MaterialTheme.typography.titleLarge)
                }
                Text("Patient-entered summary (no auto-generated prescriptions). Only shared when you toggle consent.", style = MaterialTheme.typography.bodySmall, color = GreyText)

                OutlinedTextField(value = bloodGroup, onValueChange = { bloodGroup = it }, label = { Text("Blood Group") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = allergies, onValueChange = { allergies = it }, label = { Text("Allergies") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = medications, onValueChange = { medications = it }, label = { Text("Current Medications") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = conditions, onValueChange = { conditions = it }, label = { Text("Chronic Conditions") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = emergencyName, onValueChange = { emergencyName = it }, label = { Text("Emergency Contact Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = emergencyPhone, onValueChange = { emergencyPhone = it }, label = { Text("Emergency Contact Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                HorizontalDivider(color = BorderTeal)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Consent to Share Health Passport QR / Summary", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text("Required before generating QR or sharing with a clinician.", style = MaterialTheme.typography.bodySmall, color = GreyText)
                    }
                    Switch(checked = shareConsent, onCheckedChange = { shareConsent = it })
                }

                HomigoButton(
                    text = "Save Health Passport",
                    icon = Icons.Filled.Save,
                    onClick = {
                        onSavePassport(
                            p.copy(
                                bloodGroup = bloodGroup.trim(),
                                allergies = allergies.trim(),
                                medications = medications.trim(),
                                chronicConditions = conditions.trim(),
                                emergencyContactName = emergencyName.trim(),
                                emergencyContactPhone = emergencyPhone.trim(),
                                sharePassportConsent = shareConsent
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "pa_save_health_passport"
                )

                HomigoButton(
                    text = "Show Shareable QR / Summary",
                    icon = Icons.Filled.QrCode2,
                    enabled = shareConsent,
                    containerColor = DeepTeal,
                    onClick = { showQrPreview = true },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "pa_show_passport_qr"
                )
            }
        }
    }
}

@Composable
fun DeterministicQrPreview(payload: String, modifier: Modifier = Modifier) {
    Surface(color = PureWhite, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, BorderTeal)) {
        Canvas(modifier = modifier.padding(12.dp)) {
            val grid = 15
            val cell = size.width / grid
            val hash = abs(payload.hashCode())
            for (r in 0 until grid) {
                for (c in 0 until grid) {
                    val isCorner = (r < 4 && c < 4) || (r < 4 && c >= grid - 4) || (r >= grid - 4 && c < 4)
                    val cornerBorder = isCorner && (r == 0 || c == 0 || r == 3 || c == 3 || r == grid - 1 || c == grid - 1 || r == grid - 4 || c == grid - 4 || (r == 1 && c == 1) || (r == 1 && c == grid - 2) || (r == grid - 2 && c == 1))
                    val dataBit = ((hash xor (r * 31 + c * 17)) and 1) == 1
                    if (cornerBorder || (!isCorner && dataBit)) {
                        drawRect(
                            color = InkText,
                            topLeft = Offset(c * cell, r * cell),
                            size = Size(cell * 0.92f, cell * 0.92f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PatientMedicalRecordsScreen(
    snapshot: PatientWorkspaceSnapshot,
    onAddRecord: (title: String, type: String, source: String, date: String, notes: String, imageUrl: String) -> Unit,
    onDeleteRecord: (String) -> Unit
) {
    val context = LocalContext.current
    val strings = LocalHomigoStrings.current
    var query by remember { mutableStateOf("") }
    var typeFilter by remember { mutableStateOf("All") }
    var showAddDialog by remember { mutableStateOf(false) }
    var previewRecord by remember { mutableStateOf<MedicalRecordItem?>(null) }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var recordType by remember { mutableStateOf("Lab Report") }
        var source by remember { mutableStateOf("") }
        var date by remember { mutableStateOf("2026-12-09") }
        var notes by remember { mutableStateOf("") }
        var imageUrl by remember { mutableStateOf("") }

        val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) imageUrl = uri.toString()
        }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Upload Medical Record") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Lab Report", "Prescription", "Discharge Summary").forEach { t ->
                            FilterChip(selected = recordType == t, onClick = { recordType = t }, label = { Text(t, maxLines = 1) })
                        }
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Document Title *") }, singleLine = true)
                    OutlinedTextField(value = source, onValueChange = { source = it }, label = { Text("Doctor / Lab Name") }, singleLine = true)
                    OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date (YYYY-MM-DD)") }, singleLine = true)
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes (Patient / Clinician)") }, minLines = 2)
                    OutlinedButton(
                        onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (imageUrl.isBlank()) "Attach Photo (Photo Picker)" else "Photo Attached ✓")
                    }
                }
            },
            confirmButton = {
                HomigoButton(
                    text = "Save Record",
                    onClick = {
                        if (title.trim().length >= 2) {
                            onAddRecord(title.trim(), recordType, source.trim(), date.trim(), notes.trim(), imageUrl)
                            showAddDialog = false
                        }
                    },
                    testTag = "pa_save_record_button"
                )
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } }
        )
    }

    previewRecord?.let { rec ->
        AlertDialog(
            onDismissRequest = { previewRecord = null },
            title = { Text(rec.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusBadge(rec.recordType)
                    Text("Source: ${rec.doctorOrLabName.ifBlank { "Patient Upload" }} • Date: ${rec.recordDate}", style = MaterialTheme.typography.bodySmall)
                    if (rec.imageUrl.isNotBlank()) {
                        SubcomposeAsyncImage(
                            model = rec.imageUrl,
                            contentDescription = rec.title,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxWidth().height(160.dp)
                        )
                    }
                    Text(rec.notes.ifBlank { "No additional notes." }, style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = {
                HomigoButton(
                    text = "Share / Download",
                    icon = Icons.Filled.Share,
                    onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "${rec.title} (${rec.recordType}) - ${rec.doctorOrLabName} [${rec.recordDate}]\n${rec.notes}")
                        }
                        context.startActivity(Intent.createChooser(intent, "Export Medical Record"))
                    }
                )
            },
            dismissButton = { TextButton(onClick = { previewRecord = null }) { Text("Close") } }
        )
    }

    val filtered = remember(snapshot.medicalRecords, query, typeFilter) {
        val q = query.trim().lowercase()
        snapshot.medicalRecords.filter { r ->
            val matchesType = typeFilter == "All" || r.recordType.equals(typeFilter, ignoreCase = true)
            val matchesQ = q.isEmpty() || r.title.lowercase().contains(q) || r.doctorOrLabName.lowercase().contains(q)
            matchesType && matchesQ
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(strings.medicalRecordsTitle, style = MaterialTheme.typography.titleLarge)
                HomigoButton(
                    text = "Upload",
                    icon = Icons.Filled.Add,
                    onClick = { showAddDialog = true },
                    testTag = "pa_upload_record_button"
                )
            }
            Spacer(Modifier.height(8.dp))
            HomigoSearchBar(query = query, onQueryChange = { query = it }, placeholder = "Search report title or lab/doctor...")
            Spacer(Modifier.height(8.dp))
            FilterBarRow(
                options = listOf("All", "Lab Report", "Prescription", "Discharge Summary"),
                selected = typeFilter,
                onSelect = { typeFilter = it },
                resultCount = filtered.size,
                onClearFilters = { query = ""; typeFilter = "All" },
                hasActiveFilters = query.isNotBlank() || typeFilter != "All"
            )
        }

        if (filtered.isEmpty()) {
            item { EmptyStateCard(onClearFilters = { query = ""; typeFilter = "All" }) }
        } else {
            items(filtered, key = { it.id }) { rec ->
                HomigoCard(onClick = { previewRecord = rec }) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(rec.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                StatusBadge(rec.recordType)
                            }
                            Text("${rec.doctorOrLabName} • ${rec.recordDate}", style = MaterialTheme.typography.bodySmall, color = GreyText)
                        }
                        IconButton(onClick = { onDeleteRecord(rec.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete record", tint = DangerRed)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PatientFamilyScreen(
    snapshot: PatientWorkspaceSnapshot,
    onSaveMember: (FamilyMemberItem) -> Unit,
    onRemoveMember: (String) -> Unit,
    onBookForMember: (String) -> Unit
) {
    val strings = LocalHomigoStrings.current
    var showAddDialog by remember { mutableStateOf(false) }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var relation by remember { mutableStateOf("Mother") }
        var ageText by remember { mutableStateOf("55") }
        var gender by remember { mutableStateOf("Female") }
        var bloodGroup by remember { mutableStateOf("B+") }
        var allergies by remember { mutableStateOf("None") }
        var consent by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Family Member") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name *") }, singleLine = true)
                    OutlinedTextField(value = relation, onValueChange = { relation = it }, label = { Text("Relation (Mother, Father, Child...)") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = ageText,
                            onValueChange = { ageText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Age") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(value = bloodGroup, onValueChange = { bloodGroup = it }, label = { Text("Blood") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Female", "Male").forEach { g ->
                            FilterChip(selected = gender == g, onClick = { gender = g }, label = { Text(g) })
                        }
                    }
                    OutlinedTextField(value = allergies, onValueChange = { allergies = it }, label = { Text("Known Allergies") }, singleLine = true)
                    ConsentCheckboxRow("Guardian / family member booking consent granted", consent) { consent = it }
                }
            },
            confirmButton = {
                HomigoButton(
                    text = "Save Member",
                    enabled = name.trim().length >= 2 && consent,
                    onClick = {
                        onSaveMember(
                            FamilyMemberItem(
                                name = name.trim(),
                                relation = relation.trim(),
                                ageYears = ageText.toLongOrNull() ?: 30L,
                                gender = gender,
                                bloodGroup = bloodGroup.trim(),
                                allergies = allergies.trim(),
                                consentAuthorized = consent
                            )
                        )
                        showAddDialog = false
                    },
                    testTag = "pa_save_family_member"
                )
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } }
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.FamilyRestroom, contentDescription = null, tint = PrimaryTeal)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.familyMembersTitle, style = MaterialTheme.typography.titleLarge)
                }
                HomigoButton(
                    text = "Add Member",
                    icon = Icons.Filled.Add,
                    onClick = { showAddDialog = true },
                    testTag = "pa_add_family_button"
                )
            }
        }
        items(snapshot.familyMembers, key = { it.id }) { member ->
            HomigoCard {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("${member.name} (${member.relation})", style = MaterialTheme.typography.titleMedium)
                            Text("Age ${member.ageYears} • ${member.gender} • Blood ${member.bloodGroup}", style = MaterialTheme.typography.bodySmall, color = GreyText)
                            Text("Allergies: ${member.allergies}", style = MaterialTheme.typography.labelSmall, color = PrimaryTeal)
                        }
                        IconButton(onClick = { onRemoveMember(member.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Remove family member", tint = DangerRed)
                        }
                    }
                    HomigoButton(
                        text = "Book Visit for ${member.name}",
                        onClick = { onBookForMember("${member.name} (${member.relation})") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
