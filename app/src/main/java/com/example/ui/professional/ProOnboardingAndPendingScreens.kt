/**
 * HOMIGO CARE — Professional App Onboarding & Approval Gate (PR-01 Splash/Lang/OTP, PR-02 5-Step Registration, PR-03 Pending)
 * Technology: Kotlin / Jetpack Compose Material 3 / ActivityResultContracts.PickVisualMedia / WhatsAppOtpService
 */
package com.example.ui.professional

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.ProfessionalDocument
import com.example.data.ProfessionalProfile
import com.example.data.ProfessionalWorkspaceSnapshot
import com.example.data.WhatsAppOtpResult
import com.example.data.WhatsAppOtpService
import com.example.ui.components.HomigoButton
import com.example.ui.components.HomigoCard
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.PrototypeDisclaimerBanner
import com.example.ui.components.StatusBadge
import com.example.ui.theme.BorderTeal
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GreyText
import com.example.ui.theme.LightTealBg
import com.example.ui.theme.LocalHomigoStrings
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftDangerBg
import com.example.ui.theme.SoftSuccessBg
import com.example.ui.theme.SoftWarningBg
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import kotlinx.coroutines.delay

@Composable
fun ProSplashScreen(onFinished: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        visible = true
        delay(1600L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DeepTeal, PrimaryTeal)))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(visible = visible, enter = fadeIn() + scaleIn(initialScale = 0.92f)) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.widthIn(max = 420.dp)
            ) {
                Surface(color = PureWhite, shape = RoundedCornerShape(24.dp), shadowElevation = 6.dp) {
                    Image(
                        painter = painterResource(R.drawable.homigo_logo_stacked),
                        contentDescription = "HOMIGO CARE Professional Logo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(180.dp).padding(18.dp)
                    )
                }
                Box(Modifier.width(90.dp).height(3.dp).background(GoldAccent))
                Text(
                    text = "HOMIGO CARE • CLINICIAN APP",
                    style = MaterialTheme.typography.headlineSmall,
                    color = PureWhite
                )
                Text(
                    text = "Doctor • Nurse • Physiotherapist • Caregiver",
                    style = MaterialTheme.typography.bodyMedium,
                    color = LightTealBg
                )
                Surface(color = PureWhite.copy(alpha = 0.14f), shape = RoundedCornerShape(20.dp)) {
                    Text(
                        text = "Prototype — Not Real Medical Service",
                        color = PureWhite,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ProLanguageScreen(
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onContinue: () -> Unit
) {
    val strings = LocalHomigoStrings.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        HomigoCard(modifier = Modifier.widthIn(max = 540.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Filled.Language, contentDescription = null, tint = DeepTeal, modifier = Modifier.size(40.dp))
                Text(strings.chooseLanguage, style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "Select English, Roman Urdu, or Urdu Nastaliq (RTL) across the Professional App.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = GreyText
                )
                AppLanguage.entries.forEach { lang ->
                    val selected = currentLanguage == lang
                    Surface(
                        onClick = { onSelectLanguage(lang) },
                        color = if (selected) LightTealBg else PureWhite,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) PrimaryTeal else BorderTeal),
                        modifier = Modifier.fillMaxWidth().testTag("pro_lang_option_${lang.name}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(lang.displayName, style = MaterialTheme.typography.titleMedium)
                                Text("Mode: ${lang.shortLabel}", style = MaterialTheme.typography.labelSmall, color = GreyText)
                            }
                            if (selected) Icon(Icons.Filled.CheckCircle, contentDescription = "Selected", tint = PrimaryTeal)
                        }
                    }
                }
                HomigoButton(
                    text = strings.continueLabel,
                    onClick = onContinue,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "pro_language_continue"
                )
            }
        }
    }
}

@Composable
fun ProLoginOtpScreen(
    snapshot: ProfessionalWorkspaceSnapshot,
    otpSent: Boolean,
    otpLoading: Boolean,
    otpCooldown: Int,
    otpResult: WhatsAppOtpResult?,
    onSendOtp: (String) -> Unit,
    onVerifyOtp: (String, String) -> Unit,
    onEnterApprovedDemo: () -> Unit,
    onEnterPendingDemo: () -> Unit,
    onStartFiveStepRegister: () -> Unit,
    onEmergencyClick: () -> Unit
) {
    val strings = LocalHomigoStrings.current
    var phone by remember { mutableStateOf("0301-7654321") }
    var otpCode by remember { mutableStateOf("123456") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        PrototypeDisclaimerBanner(
            isDemoMode = true,
            onEmergencyClick = onEmergencyClick,
            modifier = Modifier.widthIn(max = 560.dp)
        )

        HomigoCard(modifier = Modifier.widthIn(max = 560.dp)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = DeepTeal)
                    Spacer(Modifier.width(8.dp))
                    Text("${strings.professionalPortalTitle} — ${strings.loginWhatsAppTitle}", style = MaterialTheme.typography.titleLarge)
                }
                Text(
                    text = "Uses private server (${snapshot.settings.whatsappApiUrl}) → EmailJS fallback → Demo OTP 123456.",
                    style = MaterialTheme.typography.bodySmall,
                    color = GreyText
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Pakistani Mobile (e.g. 0301-7654321)") },
                    supportingText = {
                        Text("Formatted: +${WhatsAppOtpService.normalizePakistanNumber(phone)}")
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("pro_otp_phone_input")
                )

                HomigoButton(
                    text = if (otpCooldown > 0) "Resend in ${otpCooldown}s" else strings.sendOtpLabel,
                    enabled = !otpLoading && otpCooldown == 0 && phone.isNotBlank(),
                    icon = Icons.Filled.Send,
                    onClick = { onSendOtp(phone) },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "pro_send_otp_button"
                )

                if (otpSent || snapshot.settings.demoOtpEnabled) {
                    OutlinedTextField(
                        value = otpCode,
                        onValueChange = { if (it.length <= 6) otpCode = it },
                        label = { Text("6-Digit OTP (Demo: 123456)") },
                        leadingIcon = { Icon(Icons.Filled.Key, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("pro_otp_code_input")
                    )
                    HomigoButton(
                        text = strings.verifyOtpLabel,
                        enabled = !otpLoading && otpCode.trim().length >= 4,
                        icon = Icons.Filled.VerifiedUser,
                        onClick = { onVerifyOtp(phone, otpCode) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "pro_verify_otp_button"
                    )
                }

                if (otpLoading) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        CircularProgressIndicator(Modifier.size(24.dp), color = PrimaryTeal)
                    }
                }
                otpResult?.let { res ->
                    Surface(
                        color = if (res.success) SoftSuccessBg else SoftDangerBg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val channelLabel = if (res.usedDemoFallback) "Demo Fallback" else "WhatsApp Server"
                        Text(
                            text = "$channelLabel: ${res.message}",
                            color = if (res.success) SuccessGreen else DangerRed,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }

        // Section 11 Quick Pitching Demo Accounts
        HomigoCard(modifier = Modifier.widthIn(max = 560.dp)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Section 11 Demo Accounts & New Clinician", style = MaterialTheme.typography.titleMedium)
                HomigoButton(
                    text = "Demo: Dr. Ayesha Khan (Approved — 0301-7654321)",
                    icon = Icons.Filled.PlayArrow,
                    onClick = onEnterApprovedDemo,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "pro_demo_approved_btn"
                )
                OutlinedButton(
                    onClick = onEnterPendingDemo,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, WarningAmber),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pro_demo_pending_btn")
                ) {
                    Icon(Icons.Filled.HourglassTop, contentDescription = null, tint = WarningAmber)
                    Spacer(Modifier.width(6.dp))
                    Text("Demo: Dr. Sara Malik (Pending — 0302-1112223)", color = WarningAmber, fontWeight = FontWeight.SemiBold)
                }
                HorizontalDivider(color = BorderTeal)
                OutlinedButton(
                    onClick = onStartFiveStepRegister,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, PrimaryTeal),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pro_open_5step_reg")
                ) {
                    Icon(Icons.Filled.MedicalServices, contentDescription = null, tint = PrimaryTeal)
                    Spacer(Modifier.width(6.dp))
                    Text("New Professional? Register (5 Steps → Pending)", color = PrimaryTeal, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProRegistrationFiveStepScreen(
    onSubmitRegistration: (ProfessionalProfile, List<ProfessionalDocument>, List<String>) -> Unit,
    onCancelToLogin: () -> Unit
) {
    val strings = LocalHomigoStrings.current
    var step by remember { mutableIntStateOf(1) }

    // Step 1: Personal
    var name by remember { mutableStateOf("") }
    var maskedCnic by remember { mutableStateOf("35202-*******-9") }
    var city by remember { mutableStateOf("Lahore") }
    var area by remember { mutableStateOf("Gulberg III") }
    var gender by remember { mutableStateOf("Female") }
    var photoUri by remember { mutableStateOf("") }

    // Step 2: Professional
    var category by remember { mutableStateOf("Doctor") }
    var speciality by remember { mutableStateOf("General Physician") }
    var licenceNo by remember { mutableStateOf("") }
    var experienceStr by remember { mutableStateOf("5") }
    var bio by remember { mutableStateOf("") }

    // Step 3: Documents (PickVisualMedia -> Cloudinary URL preview)
    var cnicDocUri by remember { mutableStateOf("") }
    var licenceDocUri by remember { mutableStateOf("") }
    var degreeDocUri by remember { mutableStateOf("") }

    // Step 4: Services + Fee + Areas
    var feeStr by remember { mutableStateOf("2200") }
    var areasCsv by remember { mutableStateOf("Gulberg III, Model Town, DHA Phase 5") }
    var homeVisit by remember { mutableStateOf(true) }
    var onlineVisit by remember { mutableStateOf(true) }

    // Step 5: 4 Separate Consents (NEVER pre-ticked!)
    var cTerms by remember { mutableStateOf(false) }
    var cCredentials by remember { mutableStateOf(false) }
    var cSafety by remember { mutableStateOf(false) }
    var cPrivacy by remember { mutableStateOf(false) }
    var formError by remember { mutableStateOf<String?>(null) }

    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) photoUri = uri.toString()
    }
    val cnicDocPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) cnicDocUri = uri.toString()
    }
    val licenceDocPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) licenceDocUri = uri.toString()
    }
    val degreeDocPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) degreeDocUri = uri.toString()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        HomigoCard(modifier = Modifier.widthIn(max = 580.dp)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(strings.proRegisterTitle, style = MaterialTheme.typography.titleLarge)
                Text("Step $step of 5", style = MaterialTheme.typography.labelMedium, color = PrimaryTeal)
                LinearProgressIndicator(
                    progress = { step / 5f },
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                    color = PrimaryTeal,
                    trackColor = LightTealBg
                )

                when (step) {
                    1 -> {
                        Text("1. Personal Details & Photo", style = MaterialTheme.typography.titleMedium)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            InitialsAvatar(name.ifBlank { "DR" }, photoUri, size = 56.dp)
                            OutlinedButton(
                                onClick = { avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.AddAPhoto, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(if (photoUri.isBlank()) "Upload Photo" else "Photo Selected")
                            }
                        }
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Full Name (e.g. Dr. Hina Tariq)") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("pr_reg_name")
                        )
                        OutlinedTextField(
                            value = maskedCnic,
                            onValueChange = { maskedCnic = it },
                            label = { Text("Masked CNIC (e.g. 35202-*******-9)") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Lahore", "Karachi", "Islamabad", "Rawalpindi").forEach { c ->
                                FilterChip(selected = city == c, onClick = { city = c }, label = { Text(c) })
                            }
                        }
                        OutlinedTextField(
                            value = area,
                            onValueChange = { area = it },
                            label = { Text("Primary Area") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Female", "Male").forEach { g ->
                                FilterChip(selected = gender == g, onClick = { gender = g }, label = { Text(g) })
                            }
                        }
                    }

                    2 -> {
                        Text("2. Clinical Credentials", style = MaterialTheme.typography.titleMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Doctor", "Nurse", "Physio", "Caregiver").forEach { cat ->
                                FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                            }
                        }
                        OutlinedTextField(
                            value = speciality,
                            onValueChange = { speciality = it },
                            label = { Text("Speciality (e.g. General Physician)") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = licenceNo,
                            onValueChange = { licenceNo = it },
                            label = { Text("PMC / PNC / Council Licence No.") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("pr_reg_licence")
                        )
                        OutlinedTextField(
                            value = experienceStr,
                            onValueChange = { experienceStr = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Years of Experience") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = bio,
                            onValueChange = { bio = it },
                            label = { Text("Short Bio (Demo / Qualifications)") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    3 -> {
                        Text("3. Verification Documents (Photo Picker → Cloudinary)", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Upload masked CNIC, Practice Licence & Degree. Uses Android Photo Picker (no broad storage permissions).",
                            style = MaterialTheme.typography.bodySmall,
                            color = GreyText
                        )
                        DocPickerRow("Masked CNIC Copy", cnicDocUri) {
                            cnicDocPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                        DocPickerRow("PMC / PNC / Council Licence", licenceDocUri) {
                            licenceDocPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                        DocPickerRow("Degree / Diploma Certificate", degreeDocUri) {
                            degreeDocPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                    }

                    4 -> {
                        Text("4. Services, Fee (PKR) & Areas", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = feeStr,
                            onValueChange = { feeStr = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Consultation Fee (PKR)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = areasCsv,
                            onValueChange = { areasCsv = it },
                            label = { Text("Service Areas (comma separated)") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Enable Home Visits")
                            Switch(checked = homeVisit, onCheckedChange = { homeVisit = it })
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Enable Online Video Consults")
                            Switch(checked = onlineVisit, onCheckedChange = { onlineVisit = it })
                        }
                    }

                    5 -> {
                        Text("5. Review & Separate Explicit Consents", style = MaterialTheme.typography.titleMedium)
                        Surface(color = LightTealBg, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${name.ifBlank { "Unnamed Clinician" }} • $category ($speciality)", fontWeight = FontWeight.Bold)
                                Text("City: $city ($area) • Licence: ${licenceNo.ifBlank { "Pending" }}", style = MaterialTheme.typography.bodySmall)
                                Text("Fee: PKR ${feeStr.ifBlank { "2000" }} • Docs attached: ${listOf(cnicDocUri, licenceDocUri, degreeDocUri).count { it.isNotBlank() }}/3", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        ConsentCheckRow("Accept Platform Terms & Non-Emergency Policy", cTerms) { cTerms = it }
                        ConsentCheckRow("Consent to Admin Credential Verification & Audit Log", cCredentials) { cCredentials = it }
                        ConsentCheckRow("Agree to Visit Safety, Arrival OTP & Chaperone Guidelines", cSafety) { cSafety = it }
                        ConsentCheckRow("Consent to Privacy & Masked CNIC Display Policy", cPrivacy) { cPrivacy = it }
                    }
                }

                formError?.let {
                    Text(it, color = DangerRed, style = MaterialTheme.typography.labelSmall)
                }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            formError = null
                            if (step > 1) step-- else onCancelToLogin()
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text(if (step > 1) "Back" else "Cancel")
                    }
                    HomigoButton(
                        text = if (step < 5) "Next Step" else "Submit → Pending",
                        onClick = {
                            formError = null
                            when (step) {
                                1 -> if (name.isBlank()) formError = "Full name is required" else step = 2
                                2 -> if (licenceNo.isBlank()) formError = "Licence / Registration No. is required" else step = 3
                                3 -> step = 4
                                4 -> if ((feeStr.toLongOrNull() ?: 0L) < 500L) formError = "Minimum demo fee is PKR 500" else step = 5
                                5 -> {
                                    if (!cTerms || !cCredentials || !cSafety || !cPrivacy) {
                                        formError = "All 4 separate consents must be reviewed and checked."
                                    } else {
                                        val prof = ProfessionalProfile(
                                            name = name.trim(),
                                            category = category,
                                            speciality = speciality.trim(),
                                            city = city,
                                            area = area.trim(),
                                            gender = gender,
                                            languages = listOf("English", "Urdu"),
                                            licenceNo = licenceNo.trim(),
                                            maskedCnic = maskedCnic.trim(),
                                            experienceYears = experienceStr.toLongOrNull() ?: 3L,
                                            feePkr = feeStr.toLongOrNull() ?: 2200L,
                                            homeVisitEnabled = homeVisit,
                                            onlineEnabled = onlineVisit,
                                            availabilityToday = true,
                                            bio = bio.ifBlank { "Registered home healthcare clinician (Demo onboarding)." },
                                            photoUrl = photoUri
                                        )
                                        val docs = listOfNotNull(
                                            ProfessionalDocument(docType = "CNIC", title = "Masked CNIC ($maskedCnic)", cloudinaryUrl = cnicDocUri.ifBlank { "cloudinary://cnic_demo" }),
                                            ProfessionalDocument(docType = "Licence", title = "Licence ($licenceNo)", cloudinaryUrl = licenceDocUri.ifBlank { "cloudinary://licence_demo" }),
                                            ProfessionalDocument(docType = "Degree", title = "$category Degree Certificate", cloudinaryUrl = degreeDocUri.ifBlank { "cloudinary://degree_demo" })
                                        )
                                        val areas = areasCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
                                        onSubmitRegistration(prof, docs, areas)
                                    }
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "pr_reg_next_submit"
                    )
                }
            }
        }
    }
}

@Composable
private fun DocPickerRow(label: String, uri: String, onPick: () -> Unit) {
    Surface(color = LightTealBg, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = if (uri.isBlank()) "Optional demo attachment or pick photo" else "Attached: ${uri.takeLast(28)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = GreyText
                )
            }
            OutlinedButton(onClick = onPick, shape = RoundedCornerShape(10.dp)) {
                Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (uri.isBlank()) "Pick" else "Change")
            }
        }
    }
}

@Composable
private fun ConsentCheckRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun ProPendingApprovalScreen(
    snapshot: ProfessionalWorkspaceSnapshot,
    onOpenHelp: () -> Unit,
    onOpenEmergency: () -> Unit,
    onSwitchToApprovedDemo: () -> Unit,
    onOpenFiveStepRegister: () -> Unit
) {
    val prof = snapshot.profile
    val status = prof?.approvalStatus ?: "pending"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        HomigoCard(modifier = Modifier.widthIn(max = 580.dp)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.HourglassTop, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Approval Me Hai (Under Review)", style = MaterialTheme.typography.titleLarge)
                    }
                    StatusBadge(
                        text = status.uppercase(),
                        color = if (status == "rejected" || status == "suspended") DangerRed else WarningAmber,
                        bgColor = if (status == "rejected" || status == "suspended") SoftDangerBg else SoftWarningBg
                    )
                }

                if (prof != null) {
                    Text("${prof.name} • ${prof.category} (${prof.city})", style = MaterialTheme.typography.titleMedium)
                    Text("Licence: ${prof.licenceNo.ifBlank { "Pending" }} • Masked CNIC: ${prof.maskedCnic}", style = MaterialTheme.typography.bodySmall, color = GreyText)
                    if (prof.rejectionReason.isNotBlank()) {
                        Surface(color = SoftDangerBg, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Admin Review Note: ${prof.rejectionReason}",
                                color = DangerRed,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                } else {
                    Text(
                        text = "No professional registration found for this account yet. Complete the 5-step onboarding to enter the approval queue.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    HomigoButton(
                        text = "Start 5-Step Registration",
                        onClick = onOpenFiveStepRegister,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Text(
                    text = "Governance Rule: Expired, pending, or suspended credentials cannot accept visits. Once an Admin approves your account in Admin Panel → Approvals, your Dashboard & Appointments unlock automatically.",
                    style = MaterialTheme.typography.bodySmall,
                    color = GreyText
                )

                HorizontalDivider(color = BorderTeal)
                Text("Submitted Documents (${snapshot.documents.size})", style = MaterialTheme.typography.titleSmall)
                snapshot.documents.forEach { d ->
                    Surface(color = LightTealBg, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text("${d.docType}: ${d.title}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                if (d.reviewNote.isNotBlank()) {
                                    Text(d.reviewNote, style = MaterialTheme.typography.labelSmall, color = GreyText)
                                }
                            }
                            StatusBadge(
                                text = d.status.uppercase(),
                                color = if (d.status == "approved") SuccessGreen else if (d.status == "rejected") DangerRed else WarningAmber,
                                bgColor = if (d.status == "approved") SoftSuccessBg else if (d.status == "rejected") SoftDangerBg else SoftWarningBg
                            )
                        }
                    }
                }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onOpenHelp,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Help, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Help / Support")
                    }
                    OutlinedButton(
                        onClick = onOpenEmergency,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, DangerRed),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Filled.Emergency, contentDescription = null, tint = DangerRed)
                        Spacer(Modifier.width(6.dp))
                        Text("1122 Safety", color = DangerRed)
                    }
                }
            }
        }

        HomigoCard(modifier = Modifier.widthIn(max = 580.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Pitching Demo Shortcut", style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "Tip: Switch to Admin Panel via the top-left menu → Approvals to approve Dr. Sara Malik live, or preview Dr. Ayesha Khan's Approved clinician portal below.",
                    style = MaterialTheme.typography.bodySmall,
                    color = GreyText
                )
                HomigoButton(
                    text = "Preview Approved Clinician (Dr. Ayesha Khan)",
                    icon = Icons.Filled.Badge,
                    onClick = onSwitchToApprovedDemo,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "pro_pending_switch_ayesha"
                )
            }
        }
    }
}
