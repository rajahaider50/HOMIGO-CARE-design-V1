/**
 * HOMIGO CARE — Settings (Firebase/Cloudinary/EmailJS/WhatsApp/Demo/Roles), Audit Logs, Public Website Preview & Checklist/Pitching
 * Technology: Kotlin / Jetpack Compose Material 3
 */
package com.example.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AdminDashboardSnapshot
import com.example.data.AdminDestination
import com.example.data.AdminIntegrationSettings
import com.example.data.WhatsAppOtpResult
import com.example.data.WhatsAppOtpService
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HomigoButton
import com.example.ui.components.HomigoCard
import com.example.ui.components.HomigoSearchBar
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.RatingStarsBadge
import com.example.ui.components.StatusBadge
import com.example.ui.components.officialCategoryIcon
import com.example.ui.theme.BorderTeal
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GreyText
import com.example.ui.theme.LightTealBg
import com.example.ui.theme.LocalHomigoStrings
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SectionSurface
import com.example.ui.theme.SoftDangerBg
import com.example.ui.theme.SoftSuccessBg
import com.example.ui.theme.SuccessGreen
import kotlinx.coroutines.delay

@Composable
fun AdminSettingsScreen(
    snapshot: AdminDashboardSnapshot,
    whatsappTestResult: WhatsAppOtpResult? = null,
    isTestingWhatsApp: Boolean = false,
    onSaveSettings: (AdminIntegrationSettings, String) -> Unit,
    onTestSendOtp: (AdminIntegrationSettings, String) -> Unit = { _, _ -> },
    onTestVerifyOtp: (AdminIntegrationSettings, String, String) -> Unit = { _, _, _ -> },
    onResetDemoData: () -> Unit
) {
    val strings = LocalHomigoStrings.current
    var draft by remember(snapshot.settings) { mutableStateOf(snapshot.settings) }
    var activeSection by remember { mutableStateOf("whatsapp") }
    val isSuperAdmin = draft.activeAdminRole == "super_admin"

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(strings.settings, style = MaterialTheme.typography.headlineSmall)
            Text("Keys are saved in Firestore appSettings/* — never hardcoded in source.", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val tabs = listOf(
                    "whatsapp" to "WhatsApp OTP",
                    "firebase" to "Firebase Config",
                    "cloudinary" to "Cloudinary",
                    "emailjs" to "EmailJS",
                    "demo_mode" to "Demo Mode",
                    "roles" to "Admin Roles"
                )
                items(tabs) { (key, label) ->
                    OutlinedButton(
                        onClick = { activeSection = key },
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, if (activeSection == key) PrimaryTeal else BorderTeal)
                    ) {
                        Text(label, color = if (activeSection == key) PrimaryTeal else GreyText, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        item {
            when (activeSection) {
                "whatsapp" -> {
                    var apiKeyVisible by remember { mutableStateOf(false) }
                    var testPhone by remember(draft.whatsappPhoneNumber) {
                        mutableStateOf(draft.whatsappPhoneNumber.ifBlank { "923495031007" })
                    }
                    var testOtpCode by remember { mutableStateOf("") }
                    var resendCooldownLeft by remember { mutableIntStateOf(0) }

                    LaunchedEffect(resendCooldownLeft) {
                        if (resendCooldownLeft > 0) {
                            delay(1000L)
                            resendCooldownLeft -= 1
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        HomigoCard {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("WhatsApp OTP — Private Server (whatsapp-otp.bot-keep.xyz)", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Connects via POST /api/v1/send-otp & /api/v1/verify-otp with header x-api-key. Stored in Firestore appSettings/whatsapp (never hardcoded).",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                OutlinedTextField(
                                    value = draft.whatsappApiUrl,
                                    onValueChange = { draft = draft.copy(whatsappApiUrl = it) },
                                    label = { Text("Gateway Base URL") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("whatsapp_api_url_input")
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = draft.whatsappSendPath,
                                        onValueChange = { draft = draft.copy(whatsappSendPath = it) },
                                        label = { Text("Send Path") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f).testTag("whatsapp_send_path_input")
                                    )
                                    OutlinedTextField(
                                        value = draft.whatsappVerifyPath,
                                        onValueChange = { draft = draft.copy(whatsappVerifyPath = it) },
                                        label = { Text("Verify Path") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f).testTag("whatsapp_verify_path_input")
                                    )
                                }
                                OutlinedTextField(
                                    value = draft.whatsappApiKey,
                                    onValueChange = { draft = draft.copy(whatsappApiKey = it) },
                                    label = { Text("x-api-key Header Secret") },
                                    leadingIcon = { Icon(Icons.Filled.Key, contentDescription = null, tint = PrimaryTeal) },
                                    trailingIcon = {
                                        IconButton(onClick = { apiKeyVisible = !apiKeyVisible }) {
                                            Icon(
                                                imageVector = if (apiKeyVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                                contentDescription = if (apiKeyVisible) "Hide API Key" else "Show API Key"
                                            )
                                        }
                                    },
                                    visualTransformation = if (apiKeyVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("whatsapp_api_key_input")
                                )
                                OutlinedTextField(
                                    value = draft.whatsappPhoneNumber,
                                    onValueChange = { draft = draft.copy(whatsappPhoneNumber = it) },
                                    label = { Text("Primary Linked Number (923XXXXXXXXX)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("whatsapp_phone_input")
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = draft.whatsappOtpLifetimeSec.toString(),
                                        onValueChange = { raw ->
                                            draft = draft.copy(whatsappOtpLifetimeSec = raw.filter { it.isDigit() }.toIntOrNull() ?: 300)
                                        },
                                        label = { Text("OTP Lifetime (sec)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = draft.whatsappResendCooldownSec.toString(),
                                        onValueChange = { raw ->
                                            draft = draft.copy(whatsappResendCooldownSec = raw.filter { it.isDigit() }.toIntOrNull() ?: 60)
                                        },
                                        label = { Text("Resend Cooldown (sec)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                OutlinedTextField(
                                    value = draft.whatsappTemplate,
                                    onValueChange = { draft = draft.copy(whatsappTemplate = it) },
                                    label = { Text("OTP Message Template") },
                                    minLines = 2,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                ToggleRow("WhatsApp OTP Enabled", draft.whatsappEnabled) { draft = draft.copy(whatsappEnabled = it) }
                                ToggleRow("EmailJS OTP Fallback Enabled", draft.emailFallbackEnabled) { draft = draft.copy(emailFallbackEnabled = it) }
                                ToggleRow("Demo OTP (123456) for Pitching", draft.demoOtpEnabled) { draft = draft.copy(demoOtpEnabled = it) }
                                HomigoButton(
                                    text = "Save WhatsApp Settings",
                                    icon = Icons.Filled.Save,
                                    enabled = isSuperAdmin,
                                    onClick = { onSaveSettings(draft, "whatsapp") },
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "save_whatsapp_settings"
                                )
                            }
                        }

                        HomigoCard {
                            val normalizedPreview = WhatsAppOtpService.normalizePakistanNumber(testPhone)
                            val validNumber = WhatsAppOtpService.isValidPakistanGatewayNumber(normalizedPreview)
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Send, contentDescription = null, tint = PrimaryTeal)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Live Gateway Test (Send & Verify OTP)", style = MaterialTheme.typography.titleMedium)
                                }
                                Text(
                                    "Enter a Pakistani number (+92 locked, 10 digits starting with 3, or 03XXXXXXXXX). Normalized payload: {\"number\": \"${normalizedPreview.ifBlank { "923495031007" }}\"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (validNumber) PrimaryTeal else GreyText
                                )
                                OutlinedTextField(
                                    value = testPhone,
                                    onValueChange = { testPhone = it },
                                    label = { Text("Recipient Mobile Number (e.g. 923495031007 or 03495031007)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("test_whatsapp_phone_input")
                                )
                                HomigoButton(
                                    text = when {
                                        isTestingWhatsApp -> "Contacting Gateway..."
                                        resendCooldownLeft > 0 -> "Resend Available in ${resendCooldownLeft}s"
                                        else -> "Send Live Test OTP"
                                    },
                                    icon = Icons.Filled.Send,
                                    enabled = !isTestingWhatsApp && resendCooldownLeft == 0 && validNumber,
                                    onClick = {
                                        onTestSendOtp(draft, testPhone)
                                        resendCooldownLeft = draft.whatsappResendCooldownSec.coerceAtLeast(1)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "test_send_whatsapp_otp"
                                )

                                HorizontalDivider(color = BorderTeal)

                                OutlinedTextField(
                                    value = testOtpCode,
                                    onValueChange = { raw -> testOtpCode = raw.filter { it.isDigit() }.take(6) },
                                    label = { Text("6-Digit OTP to Verify") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("test_verify_otp_input")
                                )
                                HomigoButton(
                                    text = "Verify Live OTP",
                                    icon = Icons.Filled.VerifiedUser,
                                    enabled = !isTestingWhatsApp && validNumber && testOtpCode.length == 6,
                                    onClick = { onTestVerifyOtp(draft, testPhone, testOtpCode) },
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "test_verify_whatsapp_otp"
                                )

                                if (isTestingWhatsApp) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = PrimaryTeal)
                                        Text("Sending request to ${draft.whatsappApiUrl}...", style = MaterialTheme.typography.bodySmall)
                                    }
                                }

                                whatsappTestResult?.let { result ->
                                    Surface(
                                        color = if (result.success) SoftSuccessBg else SoftDangerBg,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = if (result.usedDemoFallback) "Demo Fallback" else if (result.success) "HTTP ${result.httpCode} OK" else "HTTP ${result.httpCode} Error",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = if (result.success) SuccessGreen else DangerRed
                                                )
                                                StatusBadge(if (result.success) "approved" else "rejected")
                                            }
                                            Text(result.message, style = MaterialTheme.typography.bodyMedium)
                                            if (result.rawJson.isNotBlank()) {
                                                Surface(
                                                    color = SectionSurface,
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text(
                                                        text = result.rawJson,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                                        modifier = Modifier.padding(8.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "firebase" -> HomigoCard {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Settings, contentDescription = null, tint = PrimaryTeal)
                            Spacer(Modifier.width(8.dp))
                            Text("Firebase Config (Stored in appSettings/firebase)", style = MaterialTheme.typography.titleMedium)
                        }
                        OutlinedTextField(value = draft.firebaseApiKey, onValueChange = { draft = draft.copy(firebaseApiKey = it) }, label = { Text("Web/Client API Key") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = draft.firebaseProjectId, onValueChange = { draft = draft.copy(firebaseProjectId = it) }, label = { Text("Project ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = draft.firebaseAuthDomain, onValueChange = { draft = draft.copy(firebaseAuthDomain = it) }, label = { Text("Auth Domain") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = draft.firebaseDatabaseUrl, onValueChange = { draft = draft.copy(firebaseDatabaseUrl = it) }, label = { Text("Realtime DB URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        HomigoButton(
                            text = "Save Firebase Config",
                            icon = Icons.Filled.Save,
                            enabled = isSuperAdmin,
                            onClick = { onSaveSettings(draft, "firebase") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                "cloudinary" -> HomigoCard {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CloudUpload, contentDescription = null, tint = PrimaryTeal)
                            Spacer(Modifier.width(8.dp))
                            Text("Cloudinary (FREE Image & Document Storage)", style = MaterialTheme.typography.titleMedium)
                        }
                        OutlinedTextField(value = draft.cloudinaryCloudName, onValueChange = { draft = draft.copy(cloudinaryCloudName = it) }, label = { Text("Cloud Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = draft.cloudinaryUploadPreset, onValueChange = { draft = draft.copy(cloudinaryUploadPreset = it) }, label = { Text("Unsigned Upload Preset") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = draft.cloudinaryFolder, onValueChange = { draft = draft.copy(cloudinaryFolder = it) }, label = { Text("Folder") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        HomigoButton(
                            text = "Save Cloudinary Config",
                            icon = Icons.Filled.Save,
                            enabled = isSuperAdmin,
                            onClick = { onSaveSettings(draft, "cloudinary") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                "emailjs" -> HomigoCard {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Email, contentDescription = null, tint = PrimaryTeal)
                            Spacer(Modifier.width(8.dp))
                            Text("EmailJS (FREE OTP & Approval Emails)", style = MaterialTheme.typography.titleMedium)
                        }
                        OutlinedTextField(value = draft.emailJsServiceId, onValueChange = { draft = draft.copy(emailJsServiceId = it) }, label = { Text("Service ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = draft.emailJsTemplateId, onValueChange = { draft = draft.copy(emailJsTemplateId = it) }, label = { Text("Template ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = draft.emailJsPublicKey, onValueChange = { draft = draft.copy(emailJsPublicKey = it) }, label = { Text("Public Key") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        HomigoButton(
                            text = "Save EmailJS Config",
                            icon = Icons.Filled.Save,
                            enabled = isSuperAdmin,
                            onClick = { onSaveSettings(draft, "emailjs") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                "demo_mode" -> HomigoCard {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Demo & Pitching Controls", style = MaterialTheme.typography.titleMedium)
                        ToggleRow("Backup Sample Data ON (If Live Empty/Slow)", draft.demoSampleDataEnabled) {
                            draft = draft.copy(demoSampleDataEnabled = it)
                        }
                        ToggleRow("Show Demo OTP (123456) Banner", draft.demoOtpVisibleInUi) {
                            draft = draft.copy(demoOtpVisibleInUi = it)
                        }
                        HomigoButton(
                            text = "Save Demo Settings",
                            icon = Icons.Filled.Save,
                            enabled = isSuperAdmin,
                            onClick = { onSaveSettings(draft, "demo_mode") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedButton(
                            onClick = onResetDemoData,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Reset Fictional Demo Dataset")
                        }
                    }
                }

                else -> HomigoCard {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Security, contentDescription = null, tint = PrimaryTeal)
                            Spacer(Modifier.width(8.dp))
                            Text("Admin Role Mode (Super Admin vs Viewer)", style = MaterialTheme.typography.titleMedium)
                        }
                        Text("Switch to Viewer to verify that all Approve, Reject, Block, Refund, Cancel, and CMS edits are disabled.", style = MaterialTheme.typography.bodyMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("super_admin" to "Super Admin", "viewer" to "Viewer (Read-Only)").forEach { (roleKey, label) ->
                                OutlinedButton(
                                    onClick = {
                                        val updated = draft.copy(activeAdminRole = roleKey)
                                        draft = updated
                                        onSaveSettings(updated, "roles")
                                    },
                                    border = BorderStroke(1.dp, if (draft.activeAdminRole == roleKey) PrimaryTeal else BorderTeal),
                                    modifier = Modifier.weight(1f).testTag("role_$roleKey")
                                ) {
                                    Text(label, color = if (draft.activeAdminRole == roleKey) PrimaryTeal else GreyText)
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
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun AdminAuditLogsScreen(snapshot: AdminDashboardSnapshot) {
    val strings = LocalHomigoStrings.current
    var searchQuery by remember { mutableStateOf("") }
    val filtered = remember(snapshot.auditLogs, searchQuery) {
        val q = searchQuery.trim().lowercase()
        snapshot.auditLogs.filter {
            q.isEmpty() || it.action.lowercase().contains(q) || it.reason.lowercase().contains(q) || it.actorEmail.lowercase().contains(q)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.History, contentDescription = null, tint = PrimaryTeal)
                Spacer(Modifier.width(8.dp))
                Text("${strings.auditLogs} (Create-Only Immutable)", style = MaterialTheme.typography.headlineSmall)
            }
            Spacer(Modifier.height(8.dp))
            HomigoSearchBar(query = searchQuery, onQueryChange = { searchQuery = it }, placeholder = "Filter audit action, actor, reason...")
        }
        if (filtered.isEmpty()) {
            item { EmptyStateCard(onClearFilters = { searchQuery = "" }) }
        } else {
            items(filtered, key = { it.id }) { log ->
                HomigoCard {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(log.action, style = MaterialTheme.typography.labelLarge, color = DeepTeal)
                            StatusBadge(log.targetCollection)
                        }
                        Text("Reason: ${log.reason}", style = MaterialTheme.typography.bodyLarge)
                        Text("Target: ${log.targetId} • Actor: ${log.actorEmail} (${log.actorRole})", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
fun PublicWebsitePreviewScreen(
    snapshot: AdminDashboardSnapshot,
    onNavigate: (AdminDestination) -> Unit
) {
    // Public Website ONLY shows Approved professionals (Master PDF v6.0 Section 8)
    val approvedDoctors = remember(snapshot.professionals) {
        snapshot.professionals.filter { it.approvalStatus == "approved" }
    }

    var apkInfoMessage by remember { mutableStateOf<String?>(null) }

    apkInfoMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { apkInfoMessage = null },
            title = { Text("APK Build & Distribution Schedule") },
            text = { Text(msg) },
            confirmButton = {
                TextButton(onClick = { apkInfoMessage = null }) {
                    Text("Close")
                }
            }
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(PrimaryTeal, DeepTeal)), RoundedCornerShape(18.dp))
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(color = PureWhite, shape = RoundedCornerShape(12.dp)) {
                        Image(
                            painter = painterResource(R.drawable.homigo_logo_horizontal),
                            contentDescription = "HOMIGO CARE Logo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxWidth().height(42.dp).padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Public, contentDescription = null, tint = PureWhite)
                        Spacer(Modifier.width(8.dp))
                        Text("Public Website Preview", style = MaterialTheme.typography.titleLarge, color = PureWhite)
                    }
                    Text(
                        "Trusted Non-Emergency Home Healthcare in Lahore, Karachi, Islamabad & Rawalpindi.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = LightTealBg
                    )
                    Box(Modifier.fillMaxWidth(0.3f).height(2.dp).background(GoldAccent))
                    Text("Prototype — Not real medical advice • No ambulance dispatch", style = MaterialTheme.typography.labelSmall, color = PureWhite.copy(alpha = 0.85f))
                }
            }
        }

        item { Text("Services & Transparent Pricing (Simulated PKR)", style = MaterialTheme.typography.titleLarge) }
        items(snapshot.services.filter { it.active }, key = { it.id }) { srv ->
            HomigoCard {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = LightTealBg, shape = RoundedCornerShape(12.dp)) {
                        Icon(officialCategoryIcon(srv.categoryName), contentDescription = srv.title, tint = DeepTeal, modifier = Modifier.padding(10.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(srv.title, style = MaterialTheme.typography.titleMedium)
                        Text(srv.description, style = MaterialTheme.typography.bodyMedium)
                        Text("Fee Range: PKR ${srv.minFeePkr} – ${srv.maxFeePkr}", style = MaterialTheme.typography.labelSmall, color = PrimaryTeal)
                    }
                }
            }
        }

        item { Text("Approved Professionals Only (${approvedDoctors.size})", style = MaterialTheme.typography.titleLarge) }
        items(approvedDoctors, key = { it.id }) { doc ->
            HomigoCard {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    InitialsAvatar(name = doc.name, photoUrl = doc.photoUrl, sizeDp = 48)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(doc.name, style = MaterialTheme.typography.titleMedium)
                        Text("${doc.speciality} • ${doc.city}", style = MaterialTheme.typography.bodyMedium)
                        Text("Fee: PKR ${doc.feePkr} • ${doc.verificationBadge}", style = MaterialTheme.typography.labelSmall, color = PrimaryTeal)
                    }
                    RatingStarsBadge(doc.rating, doc.reviewCount)
                }
            }
        }

        item {
            HomigoCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("How It Works & APK Downloads", style = MaterialTheme.typography.titleMedium)
                    Text("1. Choose service & verified professional\n2. Complete red-flag safety checklist & view full PKR fee breakup\n3. Verify arrival with 4-digit OTP", style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                apkInfoMessage = "Patient App flows (Screens 1–19) are scheduled for Step 2 after you verify Step 1 Admin Panel."
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Patient APK")
                        }
                        OutlinedButton(
                            onClick = {
                                apkInfoMessage = "Professional App flows (Screens 1–12) are scheduled for Step 3 after Step 2 Patient App verification."
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Pro APK")
                        }
                    }
                    HomigoButton(
                        text = "Back to Admin Console",
                        onClick = { onNavigate(AdminDestination.DASHBOARD) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
fun ChecklistAndPitchingScreen(
    snapshot: AdminDashboardSnapshot,
    onNavigate: (AdminDestination) -> Unit
) {
    val checklistItems = remember {
        listOf(
            "Step 1 Admin modules complete (Dashboard, Approvals, Users, Bookings, Services, Payments, Complaints, Notifications, CMS, Settings, Audit, Website)",
            "Every list has Search + Filter + Result Count + Clear Filter + Empty State",
            "WhatsApp OTP private server + EmailJS fallback + Demo OTP toggle in Admin Settings",
            "Firebase rules & auto-collection seed implemented (no hardcoded secrets)",
            "Prototype disclaimer + 1122 Emergency + Masked CNIC + Audit logs active",
            "English / Roman Urdu / Urdu Nastaliq RTL instant switcher verified"
        )
    }
    val checkedMap = remember { mutableStateMapOf<Int, Boolean>().apply { checklistItems.indices.forEach { put(it, true) } } }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Section 9 Checklist & 10-Min Pitching Flow", style = MaterialTheme.typography.headlineSmall)
        }
        item {
            HomigoCard(containerColor = SoftSuccessBg) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessGreen)
                        Spacer(Modifier.width(8.dp))
                        Text("Section 11 Demo Accounts Ready", style = MaterialTheme.typography.titleMedium)
                    }
                    Text("• Patient Demo: 0300-1234567 (OTP 123456) — Ali Raza, Lahore", style = MaterialTheme.typography.bodyMedium)
                    Text("• Pro Approved: 0301-7654321 (OTP 123456) — Dr. Ayesha Khan", style = MaterialTheme.typography.bodyMedium)
                    Text("• Pro Pending: 0302-1112223 (OTP 123456) — Dr. Sara Malik (Live Approval)", style = MaterialTheme.typography.bodyMedium)
                    Text("• Admin Demo: admin@homigocare.pk / Admin@123", style = MaterialTheme.typography.bodyMedium)
                    Text("Pending Queue Count right now: ${snapshot.professionals.count { it.approvalStatus == "pending" }}", style = MaterialTheme.typography.labelLarge, color = DeepTeal)
                }
            }
        }
        item {
            HomigoCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Admin Verification Checklist (Section 9)", style = MaterialTheme.typography.titleMedium)
                    checklistItems.forEachIndexed { idx, label ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = checkedMap[idx] == true,
                                onCheckedChange = { checkedMap[idx] = it }
                            )
                            Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        }
                    }
                    HomigoButton(
                        text = "Jump to Pending Approvals Demo",
                        onClick = { onNavigate(AdminDestination.APPROVALS) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
