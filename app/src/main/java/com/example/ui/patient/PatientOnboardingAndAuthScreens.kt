/**
 * HOMIGO CARE — Patient Onboarding & Auth Screens (PA-01 Splash, PA-02 Language, PA-03 WhatsApp OTP Login, PA-04 Registration)
 * Technology: Kotlin / Jetpack Compose Material 3 / ActivityResultContracts.PickVisualMedia / WhatsAppOtpService
 */
package com.example.ui.patient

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
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.example.data.PatientProfile
import com.example.data.PatientWorkspaceSnapshot
import com.example.data.WhatsAppOtpResult
import com.example.data.WhatsAppOtpService
import com.example.ui.components.HomigoButton
import com.example.ui.components.HomigoCard
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.PrototypeDisclaimerBanner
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
import com.example.ui.theme.SuccessGreen
import kotlinx.coroutines.delay

@Composable
fun PatientSplashScreen(onFinished: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        visible = true
        delay(1700L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(PrimaryTeal, DeepTeal)))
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
                        contentDescription = "HOMIGO CARE Logo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(180.dp).padding(18.dp)
                    )
                }
                Box(Modifier.width(90.dp).height(3.dp).background(GoldAccent))
                Text(
                    text = "Trusted Home Healthcare — Pakistan",
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite
                )
                Text(
                    text = "Prototype — Not real medical advice • Lahore • Karachi • Islamabad • Rawalpindi",
                    style = MaterialTheme.typography.labelSmall,
                    color = LightTealBg
                )
                OutlinedButton(
                    onClick = onFinished,
                    border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("splash_skip_button")
                ) {
                    Text("Continue", color = PureWhite)
                }
            }
        }
    }
}

@Composable
fun PatientLanguageScreen(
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
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Language, contentDescription = null, tint = PrimaryTeal)
                    Spacer(Modifier.width(10.dp))
                    Text(strings.chooseLanguage, style = MaterialTheme.typography.headlineSmall)
                }
                Text(
                    "Instant switch across English, Roman Urdu, and Urdu Nastaliq (RTL).",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        AppLanguage.entries.forEach { lang ->
            val selected = currentLanguage == lang
            HomigoCard(
                modifier = Modifier.widthIn(max = 540.dp).testTag("pa_lang_${lang.name}"),
                onClick = { onSelectLanguage(lang) },
                containerColor = if (selected) LightTealBg else PureWhite
            ) {
                Row(
                    modifier = Modifier.padding(18.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(lang.displayName, style = MaterialTheme.typography.titleMedium, color = DeepTeal)
                        Text(
                            when (lang) {
                                AppLanguage.ENGLISH -> "Standard LTR medical & booking interface"
                                AppLanguage.ROMAN_URDU -> "Aasan Pakistani Roman Urdu labels"
                                AppLanguage.URDU_NASTALIQ -> "مکمل دائیں سے بائیں (RTL) اردو انٹرفیس"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = GreyText
                        )
                    }
                    if (selected) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = "Selected", tint = PrimaryTeal)
                    }
                }
            }
        }

        HomigoButton(
            text = strings.continueLabel,
            onClick = onContinue,
            modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth(),
            testTag = "pa_language_continue"
        )
    }
}

@Composable
fun PatientLoginOtpScreen(
    snapshot: PatientWorkspaceSnapshot,
    otpSent: Boolean,
    otpLoading: Boolean,
    otpCooldown: Int,
    otpResult: WhatsAppOtpResult?,
    onSendOtp: (String) -> Unit,
    onVerifyOtp: (String, String) -> Unit,
    onQuickDemoPatientLogin: () -> Unit,
    onOpenRegistration: () -> Unit,
    onEmergencyClick: () -> Unit
) {
    val strings = LocalHomigoStrings.current
    var phoneInput by remember { mutableStateOf("0300-1234567") }
    var otpInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        PrototypeDisclaimerBanner(
            isDemoMode = snapshot.settings.demoSampleDataEnabled,
            onEmergencyClick = onEmergencyClick,
            modifier = Modifier.widthIn(max = 540.dp)
        )

        HomigoCard(modifier = Modifier.widthIn(max = 540.dp)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = PrimaryTeal)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.loginWhatsAppTitle, style = MaterialTheme.typography.titleLarge)
                }
                Text(
                    "Gateway: ${snapshot.settings.whatsappApiUrl} • Fallback: ${if (snapshot.settings.emailFallbackEnabled) "EmailJS Ready" else "Off"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = GreyText
                )

                val normalized = WhatsAppOtpService.normalizePakistanNumber(phoneInput)
                OutlinedTextField(
                    value = phoneInput,
                    onValueChange = { phoneInput = it },
                    label = { Text("Pakistani Mobile Number (e.g. 0300-1234567)") },
                    supportingText = { Text("Gateway format: ${normalized.ifBlank { "923XXXXXXXXX" }}") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("pa_login_phone")
                )

                HomigoButton(
                    text = when {
                        otpLoading -> "Sending OTP..."
                        otpCooldown > 0 -> "Resend OTP in ${otpCooldown}s"
                        else -> strings.sendOtpLabel
                    },
                    icon = Icons.Filled.Send,
                    enabled = !otpLoading && otpCooldown == 0,
                    onClick = { onSendOtp(phoneInput) },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "pa_send_otp_button"
                )

                if (otpSent || snapshot.settings.demoOtpEnabled) {
                    HorizontalDivider(color = BorderTeal)
                    OutlinedTextField(
                        value = otpInput,
                        onValueChange = { raw -> otpInput = raw.filter { it.isDigit() }.take(6) },
                        label = { Text("6-Digit WhatsApp OTP") },
                        leadingIcon = { Icon(Icons.Filled.Key, contentDescription = null, tint = PrimaryTeal) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("pa_otp_input")
                    )
                    if (snapshot.settings.demoOtpEnabled && snapshot.settings.demoOtpVisibleInUi) {
                        Text(
                            "Pitching Demo OTP: 123456 (Ali Raza: 0300-1234567)",
                            style = MaterialTheme.typography.labelSmall,
                            color = DeepTeal
                        )
                    }
                    HomigoButton(
                        text = strings.verifyOtpLabel,
                        icon = Icons.Filled.VerifiedUser,
                        enabled = !otpLoading && otpInput.length == 6,
                        onClick = { onVerifyOtp(phoneInput, otpInput) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "pa_verify_otp_button"
                    )
                }

                if (otpLoading) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = PrimaryTeal, strokeWidth = 2.dp)
                    }
                }

                otpResult?.let { res ->
                    Surface(
                        color = if (res.success) SoftSuccessBg else SoftDangerBg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = res.message,
                            color = if (res.success) SuccessGreen else DangerRed,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }

        HomigoCard(modifier = Modifier.widthIn(max = 540.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("10-Min Pitching Demo Shortcuts (Section 11)", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onQuickDemoPatientLogin,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, PrimaryTeal),
                        modifier = Modifier.weight(1f).testTag("pa_demo_ali_login")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = PrimaryTeal)
                        Spacer(Modifier.width(4.dp))
                        Text("Demo: Ali Raza", color = PrimaryTeal, fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = onOpenRegistration,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).testTag("pa_open_register_button")
                    ) {
                        Text("New Patient Form")
                    }
                }
            }
        }
    }
}

@Composable
fun PatientRegistrationScreen(
    initialProfile: PatientProfile,
    onSaveAndContinue: (PatientProfile) -> Unit
) {
    val strings = LocalHomigoStrings.current
    var name by remember { mutableStateOf(initialProfile.name.ifBlank { "" }) }
    var phone by remember { mutableStateOf(initialProfile.phone.ifBlank { "0300-1234567" }) }
    var city by remember { mutableStateOf(initialProfile.city.ifBlank { "Lahore" }) }
    var area by remember { mutableStateOf(initialProfile.area.ifBlank { "Model Town" }) }
    var gender by remember { mutableStateOf(initialProfile.gender.ifBlank { "Male" }) }
    var dob by remember { mutableStateOf(initialProfile.dob.ifBlank { "1994-05-12" }) }
    var emergencyName by remember { mutableStateOf(initialProfile.emergencyContactName) }
    var emergencyPhone by remember { mutableStateOf(initialProfile.emergencyContactPhone) }
    var address by remember { mutableStateOf(initialProfile.address) }
    var photoUrl by remember { mutableStateOf(initialProfile.photoUrl) }

    // Rule 7 & §1.2: Never pre-tick consents! Separate explicit checkboxes for Terms, Health Data, Location, Marketing.
    var consentTerms by remember { mutableStateOf(false) }
    var consentHealthData by remember { mutableStateOf(false) }
    var consentLocation by remember { mutableStateOf(false) }
    var consentMarketing by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) photoUrl = uri.toString()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HomigoCard(modifier = Modifier.widthIn(max = 560.dp)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(strings.registerTitle, style = MaterialTheme.typography.titleLarge)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    InitialsAvatar(name = name.ifBlank { "Patient" }, photoUrl = photoUrl, sizeDp = 56)
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Pick Profile Photo")
                    }
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("reg_name_input"))
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Lahore", "Karachi", "Islamabad", "Rawalpindi").forEach { c ->
                        FilterChip(selected = city == c, onClick = { city = c }, label = { Text(c) })
                    }
                }
                OutlinedTextField(value = area, onValueChange = { area = it }, label = { Text("Area / Sector") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Male", "Female", "Other").forEach { g ->
                        FilterChip(selected = gender == g, onClick = { gender = g }, label = { Text(g) })
                    }
                }
                OutlinedTextField(value = dob, onValueChange = { dob = it }, label = { Text("Date of Birth (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Home Address") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = emergencyName, onValueChange = { emergencyName = it }, label = { Text("Emergency Contact Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = emergencyPhone, onValueChange = { emergencyPhone = it }, label = { Text("Emergency Contact Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                HorizontalDivider(color = BorderTeal)
                Text("Separate Explicit Consents (Required & Optional)", style = MaterialTheme.typography.titleMedium)
                ConsentCheckboxRow("I accept HOMIGO CARE Prototype Terms & Safety Rules (Required)", consentTerms) { consentTerms = it }
                ConsentCheckboxRow("I consent to storing my Health Passport & Records (Required)", consentHealthData) { consentHealthData = it }
                ConsentCheckboxRow("I allow area/location matching for Home Visits (Optional)", consentLocation) { consentLocation = it }
                ConsentCheckboxRow("I want promotional updates via WhatsApp/Email (Optional)", consentMarketing) { consentMarketing = it }

                validationError?.let { Text(it, color = DangerRed, style = MaterialTheme.typography.labelSmall) }

                HomigoButton(
                    text = "Complete Registration",
                    onClick = {
                        when {
                            name.trim().length < 2 -> validationError = "Please enter your full name."
                            !consentTerms || !consentHealthData -> validationError = "Please accept the Terms and Health Data consents separately."
                            else -> {
                                validationError = null
                                onSaveAndContinue(
                                    initialProfile.copy(
                                        name = name.trim(),
                                        phone = phone.trim(),
                                        city = city,
                                        area = area.trim(),
                                        gender = gender,
                                        dob = dob.trim(),
                                        address = address.trim(),
                                        emergencyContactName = emergencyName.trim(),
                                        emergencyContactPhone = emergencyPhone.trim(),
                                        photoUrl = photoUrl,
                                        consentTerms = consentTerms,
                                        consentHealthData = consentHealthData,
                                        consentLocation = consentLocation,
                                        consentMarketing = consentMarketing
                                    )
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "reg_submit_button"
                )
            }
        }
    }
}

@Composable
fun ConsentCheckboxRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Text(label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
    }
}
