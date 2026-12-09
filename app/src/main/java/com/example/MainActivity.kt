/**
 * HOMIGO CARE — Application Entry Point & Auth-Gated Root Composition
 * Technology: Kotlin / Jetpack Compose / Firebase Auth (Google Sign-In) + Firestore + Demo Mode
 */
package com.example

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppLanguage
import com.example.data.AppPortalMode
import com.example.data.HomigoRepository
import com.example.data.PatientRepository
import com.example.data.ProfessionalRepository
import com.example.ui.admin.AdminShell
import com.example.ui.admin.AdminViewModel
import com.example.ui.auth.AuthScreen
import com.example.ui.patient.PatientShell
import com.example.ui.patient.PatientViewModel
import com.example.ui.professional.ProfessionalShell
import com.example.ui.professional.ProfessionalViewModel
import com.example.ui.theme.HomigoCareTheme
import com.example.ui.theme.LocalHomigoStrings
import com.example.ui.theme.stringsFor
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HomigoCareTheme {
                HomigoRootApp()
            }
        }
    }
}

@Composable
fun HomigoRootApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var demoModeActive by remember { mutableStateOf(false) }
    var activePortal by remember { mutableStateOf(AppPortalMode.AUTH_SELECT) }
    var skipPatientOnboarding by remember { mutableStateOf(false) }
    var language by remember { mutableStateOf(AppLanguage.ENGLISH) }

    val sharedRepo = remember {
        val dbId = context.applicationContext.getString(R.string.firestore_database_id)
        val db = FirebaseFirestore.getInstance(dbId)
        HomigoRepository(db, Firebase.auth)
    }
    val patientRepo = remember(sharedRepo) { PatientRepository(sharedRepo) }
    val proRepo = remember(sharedRepo) { ProfessionalRepository(sharedRepo) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val localizedStrings = remember(language) { stringsFor(language) }

    CompositionLocalProvider(
        LocalHomigoStrings provides localizedStrings,
        LocalLayoutDirection provides localizedStrings.layoutDirection
    ) {
        val user = currentUser
        if (user == null && !demoModeActive) {
            AuthScreen(
                language = language,
                onLanguageChange = { language = it },
                onGoogleAuthSuccess = { targetPortal ->
                    currentUser = Firebase.auth.currentUser
                    skipPatientOnboarding = false
                    activePortal = if (targetPortal == AppPortalMode.AUTH_SELECT) {
                        AppPortalMode.PATIENT_APP
                    } else {
                        targetPortal
                    }
                },
                onEnterDemoMode = { targetPortal ->
                    demoModeActive = true
                    skipPatientOnboarding = false
                    activePortal = if (targetPortal == AppPortalMode.AUTH_SELECT) {
                        AppPortalMode.PATIENT_APP
                    } else {
                        targetPortal
                    }
                }
            )
        } else {
            val isLive = user != null
            val sessionKey = user?.uid ?: "demo_shared_session"
            val effectivePortal = if (activePortal == AppPortalMode.AUTH_SELECT) {
                AppPortalMode.PATIENT_APP
            } else {
                activePortal
            }

            key(sessionKey) {
                val adminViewModel: AdminViewModel = viewModel(
                    key = "admin_$sessionKey",
                    factory = viewModelFactory {
                        initializer {
                            // Ensure APPLICATION_KEY is accessed properly if needed
                            checkNotNull(this[APPLICATION_KEY])
                            AdminViewModel(
                                repository = sharedRepo,
                                sessionKey = sessionKey,
                                isLiveMode = isLive
                            )
                        }
                    }
                )
                val patientViewModel: PatientViewModel = viewModel(
                    key = "patient_$sessionKey",
                    factory = viewModelFactory {
                        initializer {
                            checkNotNull(this[APPLICATION_KEY])
                            PatientViewModel(
                                repository = patientRepo,
                                sessionKey = sessionKey,
                                isLiveMode = isLive,
                                skipOnboarding = skipPatientOnboarding
                            )
                        }
                    }
                )

                val proViewModel: ProfessionalViewModel = viewModel(
                    key = "pro_$sessionKey",
                    factory = viewModelFactory {
                        initializer {
                            checkNotNull(this[APPLICATION_KEY])
                            ProfessionalViewModel(
                                repository = proRepo,
                                sessionKey = sessionKey,
                                isLiveMode = isLive
                            )
                        }
                    }
                )

                LaunchedEffect(language) {
                    adminViewModel.setLanguage(language)
                    patientViewModel.setLanguage(language)
                    proViewModel.setLanguage(language)
                }

                val handleSignOut: () -> Unit = {
                    demoModeActive = false
                    activePortal = AppPortalMode.AUTH_SELECT
                    skipPatientOnboarding = false
                    scope.launch {
                        withContext(NonCancellable) {
                            try {
                                credentialManager.clearCredentialState(ClearCredentialStateRequest())
                            } catch (e: Exception) {
                                Log.w("Auth", "Clear credential failed: ${e.message}")
                            } finally {
                                Firebase.auth.signOut()
                            }
                        }
                    }
                }

                when (effectivePortal) {
                    AppPortalMode.ADMIN_PANEL -> AdminShell(
                        viewModel = adminViewModel,
                        isLiveMode = isLive,
                        onLanguageChange = { language = it },
                        onSwitchToPatient = {
                            skipPatientOnboarding = false
                            activePortal = AppPortalMode.PATIENT_APP
                        },
                        onSwitchToPro = {
                            activePortal = AppPortalMode.PROFESSIONAL_APP
                        },
                        onSignOut = handleSignOut
                    )
                    AppPortalMode.PROFESSIONAL_APP -> ProfessionalShell(
                        viewModel = proViewModel,
                        isLiveMode = isLive,
                        onLanguageChange = { language = it },
                        onSwitchToPatient = {
                            skipPatientOnboarding = false
                            activePortal = AppPortalMode.PATIENT_APP
                        },
                        onSwitchToAdmin = {
                            activePortal = AppPortalMode.ADMIN_PANEL
                        },
                        onSignOut = handleSignOut
                    )
                    AppPortalMode.PATIENT_APP, AppPortalMode.AUTH_SELECT -> PatientShell(
                        viewModel = patientViewModel,
                        isLiveMode = isLive,
                        onLanguageChange = { language = it },
                        onSwitchToAdmin = {
                            activePortal = AppPortalMode.ADMIN_PANEL
                        },
                        onSwitchToPro = {
                            activePortal = AppPortalMode.PROFESSIONAL_APP
                        },
                        onSignOut = handleSignOut
                    )
                }
            }
        }
    }
}
