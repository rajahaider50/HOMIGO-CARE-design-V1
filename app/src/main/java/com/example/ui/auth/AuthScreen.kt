/**
 * HOMIGO CARE — Admin Authentication Gate (Google Sign-In via Credential Manager + Pitching Demo Mode)
 * Technology: Kotlin / Jetpack Compose / androidx.credentials.CredentialManager (GetSignInWithGoogleOption)
 */
package com.example.ui.auth

import android.app.Activity
import android.content.Context
import android.util.Log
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.data.AppLanguage
import com.example.ui.components.Emergency1122Sheet
import com.example.ui.components.HomigoButton
import com.example.ui.components.HomigoCard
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
import com.example.ui.theme.SectionSurface
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(context, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Google Sign-In config missing: default_web_client_id not found")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(context as Activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("Unexpected credential type returned")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Google Sign-In failed")
        }
    }
}

@Composable
fun AuthScreen(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onGoogleAuthSuccess: (targetPortal: com.example.data.AppPortalMode) -> Unit,
    onEnterDemoMode: (targetPortal: com.example.data.AppPortalMode) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val strings = LocalHomigoStrings.current

    var isLoading by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var showEmergencySheet by remember { mutableStateOf(false) }

    // Section 11 Demo Admin credentials (for offline pitching validation)
    var demoEmail by remember { mutableStateOf("admin@homigocare.pk") }
    var demoPassword by remember { mutableStateOf("Admin@123") }

    var selectedPortal by remember { mutableStateOf(com.example.data.AppPortalMode.PATIENT_APP) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { onGoogleAuthSuccess(selectedPortal) },
            onUnauthenticated = {},
            scope = scope
        )
    }

    if (showEmergencySheet) {
        Emergency1122Sheet(onDismiss = { showEmergencySheet = false })
    }

    Scaffold(containerColor = SectionSurface) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Header Card with Real Homigo Care Stacked Logo
            HomigoCard(
                modifier = Modifier.widthIn(max = 560.dp),
                containerColor = PureWhite
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.homigo_logo_stacked),
                        contentDescription = "HOMIGO CARE — Because Care Begins at Home",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxWidth(0.75f).height(110.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.35f)
                            .height(2.dp)
                            .background(GoldAccent)
                    )
                    Text(
                        text = "Admin Panel • Patient App • Professional App (v6.0)",
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepTeal
                    )
                    Text(
                        text = "Lahore • Karachi • Islamabad • Rawalpindi",
                        style = MaterialTheme.typography.labelSmall,
                        color = GreyText
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = selectedPortal == com.example.data.AppPortalMode.PATIENT_APP,
                            onClick = { selectedPortal = com.example.data.AppPortalMode.PATIENT_APP },
                            label = { Text("Patient", maxLines = 1) },
                            modifier = Modifier.weight(1f).testTag("portal_select_patient")
                        )
                        FilterChip(
                            selected = selectedPortal == com.example.data.AppPortalMode.PROFESSIONAL_APP,
                            onClick = { selectedPortal = com.example.data.AppPortalMode.PROFESSIONAL_APP },
                            label = { Text("Professional", maxLines = 1) },
                            modifier = Modifier.weight(1f).testTag("portal_select_professional")
                        )
                        FilterChip(
                            selected = selectedPortal == com.example.data.AppPortalMode.ADMIN_PANEL,
                            onClick = { selectedPortal = com.example.data.AppPortalMode.ADMIN_PANEL },
                            label = { Text("Admin", maxLines = 1) },
                            modifier = Modifier.weight(1f).testTag("portal_select_admin")
                        )
                    }
                }
            }

            // Language Switcher (EN / Roman Urdu / Urdu Nastaliq RTL)
            Row(
                modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppLanguage.entries.forEach { lang ->
                    FilterChip(
                        selected = language == lang,
                        onClick = { onLanguageChange(lang) },
                        label = { Text(lang.displayName, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.weight(1f).testTag("auth_lang_${lang.name}")
                    )
                }
            }

            PrototypeDisclaimerBanner(
                isDemoMode = true,
                onEmergencyClick = { showEmergencySheet = true },
                modifier = Modifier.widthIn(max = 560.dp)
            )

            // Live Firebase Google Sign-In Card
            HomigoCard(modifier = Modifier.widthIn(max = 560.dp)) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Shield, contentDescription = null, tint = PrimaryTeal)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = when (selectedPortal) {
                                com.example.data.AppPortalMode.PATIENT_APP -> "Live Cloud Patient App (Firebase)"
                                com.example.data.AppPortalMode.PROFESSIONAL_APP -> "Live Cloud Professional App (Firebase)"
                                else -> "Live Cloud Admin Console (Firebase)"
                            },
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Text(
                        text = "Sign in with Google to connect directly to Firestore for live bookings, Health Passport, approvals, and audit logs.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (authError != null) {
                        Text(authError!!, color = DangerRed, style = MaterialTheme.typography.labelSmall)
                    }
                    HomigoButton(
                        text = if (isLoading) "Signing in..." else strings.signInGoogle,
                        enabled = !isLoading,
                        icon = if (isLoading) null else Icons.Filled.AdminPanelSettings,
                        onClick = {
                            isLoading = true
                            authError = null
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isLoading = false
                                    onGoogleAuthSuccess(selectedPortal)
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    authError = msg
                                },
                                scope = scope,
                                onAuthCancelled = { isLoading = false }
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "google_signin_button"
                    )
                    if (isLoading) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = PrimaryTeal, strokeWidth = 2.dp)
                        }
                    }
                }
            }

            // Section 11 Demo Mode Pitching Card
            HomigoCard(
                modifier = Modifier.widthIn(max = 560.dp),
                containerColor = PureWhite
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("10-Minute Pitching / Demo Mode", style = MaterialTheme.typography.titleMedium)
                    HomigoButton(
                        text = "Open Patient App (Splash → WhatsApp OTP → Home)",
                        icon = Icons.Filled.MedicalServices,
                        onClick = {
                            authError = null
                            onEnterDemoMode(com.example.data.AppPortalMode.PATIENT_APP)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "enter_patient_demo_button"
                    )
                    OutlinedButton(
                        onClick = {
                            authError = null
                            onEnterDemoMode(com.example.data.AppPortalMode.PROFESSIONAL_APP)
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, PrimaryTeal),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("enter_professional_demo_button")
                    ) {
                        Icon(Icons.Filled.MedicalServices, contentDescription = null, tint = PrimaryTeal)
                        Spacer(Modifier.width(6.dp))
                        Text("Open Professional App (Step 3)", color = PrimaryTeal, fontWeight = FontWeight.SemiBold)
                    }
                    Text(
                        text = "Or enter Section 11 Demo Admin credentials below to inspect Admin Panel:",
                        style = MaterialTheme.typography.bodySmall,
                        color = GreyText
                    )
                    OutlinedTextField(
                        value = demoEmail,
                        onValueChange = { demoEmail = it },
                        label = { Text("Demo Admin Email") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("demo_email_input")
                    )
                    OutlinedTextField(
                        value = demoPassword,
                        onValueChange = { demoPassword = it },
                        label = { Text("Demo Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("demo_password_input")
                    )
                    OutlinedButton(
                        onClick = {
                            if (demoEmail.trim() == "admin@homigocare.pk" && demoPassword == "Admin@123") {
                                authError = null
                                onEnterDemoMode(com.example.data.AppPortalMode.ADMIN_PANEL)
                            } else {
                                authError = "Use Section 11 Demo Admin: admin@homigocare.pk / Admin@123"
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, PrimaryTeal),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("enter_demo_mode_button")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = PrimaryTeal)
                        Spacer(Modifier.width(6.dp))
                        Text("Open Admin Panel (Demo Mode)", color = PrimaryTeal, fontWeight = FontWeight.SemiBold)
                    }
                    Text(
                        text = "Patient: 0300-1234567 • Pro Approved: 0301-7654321 • Pro Pending: 0302-1112223 (OTP 123456)",
                        style = MaterialTheme.typography.labelSmall,
                        color = GreyText
                    )
                }
            }
        }
    }
}
