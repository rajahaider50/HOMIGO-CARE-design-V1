/**
 * HOMIGO CARE — Professional Profile/Docs, Reviews & More Hub
 * (PR-10 Profile + Documents + Re-Approval Gate, PR-11 Reviews + Reply, PR-12 Notifications / Settings / Help / Emergency 1122)
 * Technology: Kotlin / Jetpack Compose Material 3 / ActivityResultContracts.PickVisualMedia
 */
package com.example.ui.professional

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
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
import com.example.data.AppLanguage
import com.example.data.PatientReviewItem
import com.example.data.ProfessionalProfile
import com.example.data.ProfessionalWorkspaceSnapshot
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FilterBarRow
import com.example.ui.components.HomigoButton
import com.example.ui.components.HomigoCard
import com.example.ui.components.HomigoSearchBar
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.RatingStarsBadge
import com.example.ui.components.SectionHeader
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
import com.example.ui.theme.SoftDangerBg
import com.example.ui.theme.SoftGoldBg
import com.example.ui.theme.SoftWarningBg
import com.example.ui.theme.UrduNastaliqFontFamily
import com.example.ui.theme.WarningAmber

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProProfileAndDocsScreen(
    snapshot: ProfessionalWorkspaceSnapshot,
    onUpdateProfile: (ProfessionalProfile, Boolean) -> Unit,
    onUploadDocument: (String, String, String) -> Unit
) {
    val strings = LocalHomigoStrings.current
    val prof = snapshot.profile ?: ProfessionalProfile(name = "Clinician")

    var photoUrl by remember(prof.id, prof.photoUrl) { mutableStateOf(prof.photoUrl) }
    var bio by remember(prof.id, prof.bio) { mutableStateOf(prof.bio) }
    var city by remember(prof.id, prof.city) { mutableStateOf(prof.city) }
    var area by remember(prof.id, prof.area) { mutableStateOf(prof.area) }
    var feeText by remember(prof.id, prof.feePkr) { mutableStateOf(prof.feePkr.toString()) }
    var homeVisit by remember(prof.id, prof.homeVisitEnabled) { mutableStateOf(prof.homeVisitEnabled) }
    var onlineVisit by remember(prof.id, prof.onlineEnabled) { mutableStateOf(prof.onlineEnabled) }

    // Sensitive fields (editing requires Admin re-approval)
    var name by remember(prof.id, prof.name) { mutableStateOf(prof.name) }
    var category by remember(prof.id, prof.category) { mutableStateOf(prof.category) }
    var speciality by remember(prof.id, prof.speciality) { mutableStateOf(prof.speciality) }
    var licenceNo by remember(prof.id, prof.licenceNo) { mutableStateOf(prof.licenceNo) }
    var maskedCnic by remember(prof.id, prof.maskedCnic) { mutableStateOf(prof.maskedCnic) }

    var showSensitiveDialog by remember { mutableStateOf(false) }
    var showDocDialog by remember { mutableStateOf(false) }
    var docType by remember { mutableStateOf("Licence") }
    var docTitle by remember { mutableStateOf("") }
    var docUri by remember { mutableStateOf("") }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            photoUrl = uri.toString()
        }
    }

    val docPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            docUri = uri.toString()
        }
    }

    val sensitiveChanged = name.trim() != prof.name.trim() ||
        category.trim() != prof.category.trim() ||
        speciality.trim() != prof.speciality.trim() ||
        licenceNo.trim() != prof.licenceNo.trim() ||
        maskedCnic.trim() != prof.maskedCnic.trim()

    if (showSensitiveDialog) {
        AlertDialog(
            onDismissRequest = { showSensitiveDialog = false },
            containerColor = PureWhite,
            title = { Text("Confirm Sensitive Credential Edit") },
            text = {
                Text(
                    "You modified your Name, Category, Speciality, Licence No., or Masked CNIC. Saving this will set your account to PENDING until Admin re-approves your credentials."
                )
            },
            confirmButton = {
                HomigoButton(
                    text = "Submit for Re-Approval",
                    containerColor = WarningAmber,
                    onClick = {
                        showSensitiveDialog = false
                        onUpdateProfile(
                            prof.copy(
                                name = name.trim(),
                                category = category.trim(),
                                speciality = speciality.trim(),
                                licenceNo = licenceNo.trim(),
                                maskedCnic = maskedCnic.trim(),
                                bio = bio.trim(),
                                city = city.trim(),
                                area = area.trim(),
                                feePkr = feeText.toLongOrNull() ?: prof.feePkr,
                                photoUrl = photoUrl,
                                homeVisitEnabled = homeVisit,
                                onlineEnabled = onlineVisit
                            ),
                            true
                        )
                    },
                    testTag = "pr10_confirm_reapproval"
                )
            },
            dismissButton = {
                OutlinedButton(onClick = { showSensitiveDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showDocDialog) {
        AlertDialog(
            onDismissRequest = { showDocDialog = false },
            containerColor = PureWhite,
            title = { Text("Upload Credential Document") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("CNIC (Masked)", "Licence", "Degree", "Certificate").forEach { dt ->
                            FilterChip(
                                selected = docType == dt,
                                onClick = { docType = dt },
                                label = { Text(dt) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = docTitle,
                        onValueChange = { docTitle = it },
                        label = { Text("Document Title (e.g. PMDC Renewal 2026)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = {
                            docPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.UploadFile, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (docUri.isBlank()) "Pick Image via Photo Picker" else "Image Selected ✓")
                    }
                    Text(
                        text = "Safety Rule: Mask sensitive CNIC digits before uploading. Zero broad storage permissions needed.",
                        style = MaterialTheme.typography.labelSmall,
                        color = GreyText
                    )
                }
            },
            confirmButton = {
                HomigoButton(
                    text = "Upload",
                    enabled = docTitle.isNotBlank(),
                    onClick = {
                        val finalUri = docUri.ifBlank { "cloudinary://homigo/demo/${docType.lowercase()}_doc.jpg" }
                        onUploadDocument(docType, docTitle.trim(), finalUri)
                        showDocDialog = false
                        docTitle = ""
                        docUri = ""
                    },
                    testTag = "pr10_confirm_doc_upload"
                )
            },
            dismissButton = {
                OutlinedButton(onClick = { showDocDialog = false }) { Text("Cancel") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = strings.proProfileDocs,
                subtitle = "Non-sensitive changes update live • Credential edits trigger Admin re-approval"
            )
        }

        // Profile Photo + Verification Header
        item {
            HomigoCard {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    InitialsAvatar(name = name, photoUrl = photoUrl, sizeDp = 64)
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(name, style = MaterialTheme.typography.titleMedium)
                        Text("${prof.category} • ${prof.speciality}", style = MaterialTheme.typography.bodySmall, color = GreyText)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            StatusBadge(prof.approvalStatus)
                            StatusBadge(prof.verificationBadge)
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("pr10_pick_avatar")
                    ) {
                        Icon(Icons.Filled.AddAPhoto, contentDescription = "Change Photo", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Live-editable Practice Fields
        item {
            HomigoCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = PrimaryTeal, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Live Practice Profile (Instant Save)", style = MaterialTheme.typography.titleMedium)
                    }
                    OutlinedTextField(
                        value = bio,
                        onValueChange = { bio = it },
                        label = { Text("Clinical Bio") },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("pr10_bio_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = city,
                            onValueChange = { city = it },
                            label = { Text("City") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = area,
                            onValueChange = { area = it },
                            label = { Text("Primary Area") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = feeText,
                        onValueChange = { feeText = it.filter(Char::isDigit) },
                        label = { Text("Consultation Fee (PKR — Simulated)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Home Visits Enabled", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = homeVisit, onCheckedChange = { homeVisit = it })
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Online Consultations Enabled", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = onlineVisit, onCheckedChange = { onlineVisit = it })
                    }
                }
            }
        }

        // Sensitive Credentials Card
        item {
            HomigoCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Shield, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Verified Credentials (Triggers Re-Approval)", style = MaterialTheme.typography.titleMedium)
                    }
                    Surface(color = SoftWarningBg, shape = RoundedCornerShape(10.dp)) {
                        Text(
                            text = "Editing Name, Category, Speciality, Licence No., or CNIC requires Admin verification before public listing.",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkText,
                            modifier = Modifier.fillMaxWidth().padding(10.dp)
                        )
                    }
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Doctor", "Nurse", "Physio", "Caregiver").forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = speciality,
                        onValueChange = { speciality = it },
                        label = { Text("Speciality") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = licenceNo,
                        onValueChange = { licenceNo = it },
                        label = { Text("PMDC / PNC / Licence Number") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = maskedCnic,
                        onValueChange = { maskedCnic = it },
                        label = { Text("Masked CNIC (e.g. 35202-*******-9)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    HomigoButton(
                        text = if (sensitiveChanged) "Save & Request Re-Approval" else "Save Profile Changes",
                        icon = Icons.Filled.Save,
                        containerColor = if (sensitiveChanged) WarningAmber else PrimaryTeal,
                        onClick = {
                            if (sensitiveChanged) {
                                showSensitiveDialog = true
                            } else {
                                onUpdateProfile(
                                    prof.copy(
                                        bio = bio.trim(),
                                        city = city.trim(),
                                        area = area.trim(),
                                        feePkr = feeText.toLongOrNull() ?: prof.feePkr,
                                        photoUrl = photoUrl,
                                        homeVisitEnabled = homeVisit,
                                        onlineEnabled = onlineVisit
                                    ),
                                    false
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "pr10_save_profile_btn"
                    )
                }
            }
        }

        // Uploaded Credential Documents
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionHeader(
                    title = "Credential Documents (${snapshot.documents.size})",
                    subtitle = "Reviewed by HOMIGO Admin in Approvals Queue"
                )
                OutlinedButton(
                    onClick = { showDocDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("pr10_upload_doc_button")
                ) {
                    Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Upload")
                }
            }
        }

        if (snapshot.documents.isEmpty()) {
            item {
                HomigoCard {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("No documents uploaded yet", style = MaterialTheme.typography.titleSmall)
                        Text("Upload your Licence, Degree, or Masked CNIC for Admin verification.", style = MaterialTheme.typography.bodySmall, color = GreyText)
                    }
                }
            }
        } else {
            items(snapshot.documents, key = { it.id }) { doc ->
                HomigoCard {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(doc.title.ifBlank { doc.docType }, style = MaterialTheme.typography.titleSmall)
                            Text("Type: ${doc.docType}", style = MaterialTheme.typography.bodySmall, color = GreyText)
                            if (doc.reviewNote.isNotBlank()) {
                                Text("Admin note: ${doc.reviewNote}", style = MaterialTheme.typography.labelSmall, color = DeepTeal)
                            }
                        }
                        StatusBadge(doc.status)
                    }
                }
            }
        }
    }
}

@Composable
fun ProReviewsScreen(
    snapshot: ProfessionalWorkspaceSnapshot,
    onReplyToReview: (String, String) -> Unit
) {
    val strings = LocalHomigoStrings.current
    var searchQuery by remember { mutableStateOf("") }
    var filterStar by remember { mutableStateOf("All") }
    var replyTarget by remember { mutableStateOf<PatientReviewItem?>(null) }
    var replyText by remember { mutableStateOf("") }

    val reviews = snapshot.reviews
    val avgRating = if (reviews.isEmpty()) (snapshot.profile?.rating ?: 0.0) else reviews.map { it.rating }.average()

    val filtered = reviews.filter { rev ->
        val matchesStar = when (filterStar) {
            "5★" -> rev.rating >= 4.5
            "4★+" -> rev.rating >= 4.0
            "Needs Reply" -> rev.professionalReply.isBlank()
            else -> true
        }
        val q = searchQuery.trim().lowercase()
        val matchesQuery = q.isBlank() || rev.patientName.lowercase().contains(q) || rev.comment.lowercase().contains(q)
        matchesStar && matchesQuery
    }

    if (replyTarget != null) {
        AlertDialog(
            onDismissRequest = { replyTarget = null },
            containerColor = PureWhite,
            title = { Text("Reply to ${replyTarget!!.patientName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("\"${replyTarget!!.comment}\"", style = MaterialTheme.typography.bodySmall, color = GreyText)
                    OutlinedTextField(
                        value = replyText,
                        onValueChange = { replyText = it },
                        label = { Text("Professional Response") },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("pr11_reply_input")
                    )
                }
            },
            confirmButton = {
                HomigoButton(
                    text = "Publish Reply",
                    enabled = replyText.isNotBlank(),
                    onClick = {
                        onReplyToReview(replyTarget!!.id, replyText.trim())
                        replyTarget = null
                        replyText = ""
                    },
                    testTag = "pr11_confirm_reply"
                )
            },
            dismissButton = {
                OutlinedButton(onClick = { replyTarget = null }) { Text("Cancel") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = strings.proReviews,
                subtitle = "Patient feedback summary • Replies controlled by Admin policy"
            )
        }

        // Rating Summary Card
        item {
            HomigoCard(containerColor = SoftGoldBg) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = String.format("%.1f ★", avgRating),
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, color = InkText)
                            )
                            Text("${reviews.size} verified visit reviews (demo)", style = MaterialTheme.typography.labelSmall, color = GreyText)
                        }
                        RatingStarsBadge(avgRating, reviews.size.toLong())
                    }
                    listOf(5, 4, 3).forEach { star ->
                        val count = reviews.count { it.rating.toInt() == star }
                        val ratio = if (reviews.isEmpty()) 0f else count.toFloat() / reviews.size.toFloat()
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("$star★", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(24.dp))
                            LinearProgressIndicator(
                                progress = { ratio },
                                color = GoldAccent,
                                trackColor = PureWhite,
                                modifier = Modifier.weight(1f).height(8.dp)
                            )
                            Text("$count", style = MaterialTheme.typography.labelSmall, color = GreyText)
                        }
                    }
                    if (!snapshot.settings.allowProfessionalReviewReply) {
                        Text(
                            text = "Note: Review replies are currently disabled by Admin policy.",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarningAmber
                        )
                    }
                }
            }
        }

        item {
            HomigoSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Search patient name or review text...",
                testTag = "pr11_search_input"
            )
        }

        item {
            FilterBarRow(
                options = listOf("All", "5★", "4★+", "Needs Reply"),
                selected = filterStar,
                onSelect = { filterStar = it },
                resultCount = filtered.size,
                hasActiveFilters = filterStar != "All" || searchQuery.isNotBlank(),
                onClearFilters = {
                    filterStar = "All"
                    searchQuery = ""
                }
            )
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(onClearFilters = {
                    filterStar = "All"
                    searchQuery = ""
                })
            }
        } else {
            items(filtered, key = { it.id }) { rev ->
                HomigoCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                InitialsAvatar(name = rev.patientName, sizeDp = 38)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(rev.patientName, style = MaterialTheme.typography.titleSmall)
                                    Text("Visit #${rev.appointmentId}", style = MaterialTheme.typography.labelSmall, color = GreyText)
                                }
                            }
                            RatingStarsBadge(rev.rating, 1L)
                        }
                        Text(rev.comment, style = MaterialTheme.typography.bodyMedium)
                        if (rev.professionalReply.isNotBlank()) {
                            Surface(color = LightTealBg, shape = RoundedCornerShape(10.dp)) {
                                Column(Modifier.fillMaxWidth().padding(10.dp)) {
                                    Text("Your Reply:", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = DeepTeal))
                                    Text(rev.professionalReply, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        } else if (snapshot.settings.allowProfessionalReviewReply) {
                            OutlinedButton(
                                onClick = {
                                    replyTarget = rev
                                    replyText = "Thank you for trusting HOMIGO CARE!"
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("pr11_reply_${rev.id}")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Reply, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Reply")
                            }
                        }
                    }
                }
            }
        }
    }
}

private enum class ProMoreTab(val label: String) {
    ALERTS("Notifications"),
    SETTINGS("Settings"),
    HELP("Help & Complaints"),
    EMERGENCY("Emergency 1122")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProMoreNotificationsHelpEmergencyScreen(
    snapshot: ProfessionalWorkspaceSnapshot,
    currentLanguage: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onMarkNotificationRead: (String) -> Unit,
    onSubmitComplaint: (String, String, String) -> Unit
) {
    val strings = LocalHomigoStrings.current
    val context = LocalContext.current
    var activeTab by remember { mutableStateOf(ProMoreTab.ALERTS) }
    var unreadOnly by remember { mutableStateOf(false) }
    var faqQuery by remember { mutableStateOf("") }
    var complaintSubject by remember { mutableStateOf("") }
    var complaintCategory by remember { mutableStateOf("Payout / Schedule") }
    var complaintBody by remember { mutableStateOf("") }

    val filteredNotifs = snapshot.notifications.filter { !unreadOnly || !it.read }
    val filteredCms = snapshot.contentPages.filter {
        val q = faqQuery.trim().lowercase()
        q.isBlank() || it.titleEn.lowercase().contains(q) || it.bodyEn.lowercase().contains(q)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = strings.proMoreHub,
                subtitle = "Alerts • Language & Safety Settings • Help & Complaints • Rescue 1122"
            )
        }

        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProMoreTab.entries.forEach { tab ->
                    FilterChip(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        label = { Text(tab.label) },
                        modifier = Modifier.testTag("pr12_tab_${tab.name}")
                    )
                }
            }
        }

        when (activeTab) {
            ProMoreTab.ALERTS -> {
                item {
                    FilterBarRow(
                        options = listOf("All", "Unread Only"),
                        selected = if (unreadOnly) "Unread Only" else "All",
                        onSelect = { unreadOnly = it == "Unread Only" },
                        resultCount = filteredNotifs.size,
                        hasActiveFilters = unreadOnly,
                        onClearFilters = { unreadOnly = false }
                    )
                }
                if (filteredNotifs.isEmpty()) {
                    item { EmptyStateCard(onClearFilters = { unreadOnly = false }) }
                } else {
                    items(filteredNotifs, key = { it.id }) { notif ->
                        HomigoCard(containerColor = if (notif.read) PureWhite else LightTealBg) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Notifications, contentDescription = null, tint = PrimaryTeal)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(notif.title, style = MaterialTheme.typography.titleSmall)
                                    Text(notif.body, style = MaterialTheme.typography.bodySmall, color = GreyText)
                                    Text("Channel: ${notif.channel}", style = MaterialTheme.typography.labelSmall, color = DeepTeal)
                                }
                                if (!notif.read) {
                                    TextButton(onClick = { onMarkNotificationRead(notif.id) }) {
                                        Icon(Icons.Filled.MarkEmailRead, contentDescription = "Mark read", modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Read")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            ProMoreTab.SETTINGS -> {
                item {
                    HomigoCard {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Language, contentDescription = null, tint = PrimaryTeal)
                                Spacer(Modifier.width(8.dp))
                                Text(strings.chooseLanguage, style = MaterialTheme.typography.titleMedium)
                            }
                            AppLanguage.entries.forEach { lang ->
                                val selected = currentLanguage == lang
                                Surface(
                                    onClick = { onLanguageChange(lang) },
                                    color = if (selected) LightTealBg else PureWhite,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) PrimaryTeal else BorderTeal),
                                    modifier = Modifier.fillMaxWidth().testTag("pr12_lang_${lang.name}")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(lang.displayName, style = MaterialTheme.typography.bodyLarge)
                                        if (selected) Icon(Icons.Filled.CheckCircle, contentDescription = "Selected", tint = PrimaryTeal)
                                    }
                                }
                            }
                        }
                    }
                }
                item {
                    HomigoCard {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = PrimaryTeal)
                                Spacer(Modifier.width(8.dp))
                                Text("Governance & Clinical Safety Rules", style = MaterialTheme.typography.titleMedium)
                            }
                            Text("• Clinical notes are immutable once signed; corrections require an addendum.", style = MaterialTheme.typography.bodySmall)
                            Text("• Prototype mode: Simulated earnings/payouts and fictional patient profiles only.", style = MaterialTheme.typography.bodySmall)
                            Text("• WhatsApp OTP Gateway: ${if (snapshot.settings.whatsappEnabled) "Enabled" else "Fallback"}", style = MaterialTheme.typography.bodySmall, color = GreyText)
                        }
                    }
                }
            }

            ProMoreTab.HELP -> {
                item {
                    HomigoSearchBar(
                        query = faqQuery,
                        onQueryChange = { faqQuery = it },
                        placeholder = "Search FAQ, Help & Safety Policy...",
                        testTag = "pr12_faq_search"
                    )
                }
                items(filteredCms, key = { it.id }) { page ->
                    val localizedBody = when (currentLanguage) {
                        AppLanguage.ENGLISH -> page.bodyEn
                        AppLanguage.ROMAN_URDU -> page.bodyRomanUrdu.ifBlank { page.bodyEn }
                        AppLanguage.URDU_NASTALIQ -> page.bodyUrdu.ifBlank { page.bodyEn }
                    }
                    HomigoCard {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(page.titleEn, style = MaterialTheme.typography.titleSmall, color = DeepTeal)
                            Text(
                                text = localizedBody,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = if (currentLanguage == AppLanguage.URDU_NASTALIQ) UrduNastaliqFontFamily else MaterialTheme.typography.bodySmall.fontFamily
                                )
                            )
                        }
                    }
                }

                item {
                    HomigoCard {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.ReportProblem, contentDescription = null, tint = PrimaryTeal)
                                Spacer(Modifier.width(8.dp))
                                Text("Submit Clinician Support / Incident Ticket", style = MaterialTheme.typography.titleMedium)
                            }
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("Payout / Schedule", "Patient Safety", "Verification", "App Bug").forEach { c ->
                                    FilterChip(
                                        selected = complaintCategory == c,
                                        onClick = { complaintCategory = c },
                                        label = { Text(c) }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = complaintSubject,
                                onValueChange = { complaintSubject = it },
                                label = { Text("Subject") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("pr12_complaint_subject")
                            )
                            OutlinedTextField(
                                value = complaintBody,
                                onValueChange = { complaintBody = it },
                                label = { Text("Describe the issue (Ref HC-CMP-XXXX will be created)") },
                                minLines = 3,
                                maxLines = 5,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("pr12_complaint_body")
                            )
                            HomigoButton(
                                text = "Submit Ticket",
                                enabled = complaintSubject.isNotBlank() && complaintBody.isNotBlank(),
                                onClick = {
                                    onSubmitComplaint(complaintSubject.trim(), complaintCategory, complaintBody.trim())
                                    complaintSubject = ""
                                    complaintBody = ""
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "pr12_submit_complaint"
                            )
                        }
                    }
                }

                if (snapshot.complaints.isNotEmpty()) {
                    items(snapshot.complaints, key = { it.id }) { ticket ->
                        HomigoCard {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${ticket.referenceNo} • ${ticket.subject}", style = MaterialTheme.typography.titleSmall)
                                    StatusBadge(ticket.status)
                                }
                                Text(ticket.description, style = MaterialTheme.typography.bodySmall, color = GreyText)
                                if (ticket.adminReply.isNotBlank()) {
                                    HorizontalDivider(color = BorderTeal)
                                    Text("Admin Reply: ${ticket.adminReply}", style = MaterialTheme.typography.labelSmall, color = DeepTeal)
                                }
                            }
                        }
                    }
                }
            }

            ProMoreTab.EMERGENCY -> {
                item {
                    HomigoCard(containerColor = SoftDangerBg) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Emergency, contentDescription = null, tint = DangerRed, modifier = Modifier.size(30.dp))
                                Spacer(Modifier.width(10.dp))
                                Text(strings.emergency1122, style = MaterialTheme.typography.headlineSmall, color = DangerRed)
                            }
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(Icons.Filled.Warning, contentDescription = null, tint = DangerRed)
                                Spacer(Modifier.width(8.dp))
                                Text(strings.emergencyNotResponse, style = MaterialTheme.typography.bodyMedium, color = InkText)
                            }
                            Text(
                                text = "If a patient shows red-flag symptoms (chest pain, breathing difficulty, unconsciousness, severe bleeding) during a home visit, instruct family and dial Rescue 1122 immediately.",
                                style = MaterialTheme.typography.bodySmall
                            )
                            HomigoButton(
                                text = strings.call1122Now,
                                containerColor = DangerRed,
                                icon = Icons.Filled.Call,
                                onClick = {
                                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:1122"))
                                    context.startActivity(intent)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "pr12_call_1122_btn"
                            )
                        }
                    }
                }
            }
        }
    }
}
