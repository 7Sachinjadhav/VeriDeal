package com.verideal.app.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.verideal.app.data.model.Organization
import com.verideal.app.data.model.UserProfile
import com.verideal.app.data.model.WorkspaceType
import com.verideal.app.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

sealed class AuthUiState {
    object Unauthenticated : AuthUiState()
    object Authenticating : AuthUiState()
    data class EmailVerificationRequired(val email: String) : AuthUiState()
    object OrganizationSelectionRequired : AuthUiState()
    data class OrganizationSetupRequired(val type: WorkspaceType) : AuthUiState()
    data class Authenticated(val user: UserProfile, val organization: Organization) : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

class AuthViewModel(val repository: AppRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Unauthenticated)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val isAuthLoading = repository.isAuthLoading
    val authErrorMessage = repository.authErrorMessage

    // Login Form State
    var loginEmail by mutableStateOf("")
    var loginPassword by mutableStateOf("")
    var passwordVisible by mutableStateOf(false)

    // Register Form State
    var registerFullName by mutableStateOf("")
    var registerEmail by mutableStateOf("")
    var registerPassword by mutableStateOf("")
    var registerConfirmPassword by mutableStateOf("")
    var termsAccepted by mutableStateOf(false)

    // Organization Setup State
    var selectedOrgType by mutableStateOf(WorkspaceType.PROVIDER)
    var orgName by mutableStateOf("")
    var industry by mutableStateOf("Enterprise Software Development")
    var companySize by mutableStateOf("11-50 employees")
    var description by mutableStateOf("")
    var website by mutableStateOf("")
    var contactEmail by mutableStateOf("")
    var location by mutableStateOf("San Francisco, CA")

    // Password Reset Dialog
    var showForgotPasswordDialog by mutableStateOf(false)
    var resetEmailInput by mutableStateOf("")
    var resetSuccessMessage by mutableStateOf<String?>(null)

    init {
        // Observe user profile to automatically reflect authentication & onboarding status
        viewModelScope.launch {
            repository.currentUserProfile.collectLatest { profile ->
                if (profile == null) {
                    _uiState.value = AuthUiState.Unauthenticated
                } else if (!profile.emailVerified) {
                    _uiState.value = AuthUiState.EmailVerificationRequired(profile.email)
                } else if (!profile.onboardingCompleted || profile.activeOrganizationId == null) {
                    _uiState.value = AuthUiState.OrganizationSelectionRequired
                } else {
                    _uiState.value = AuthUiState.Authenticated(
                        user = profile,
                        organization = repository.organization.value
                    )
                }
            }
        }
    }

    fun login() {
        if (loginEmail.isBlank() || loginPassword.isBlank()) {
            _uiState.value = AuthUiState.Error("Please enter both email and password.")
            return
        }
        _uiState.value = AuthUiState.Authenticating
        repository.loginWithEmail(loginEmail, loginPassword) { result ->
            result.onSuccess { profile ->
                if (!profile.emailVerified) {
                    _uiState.value = AuthUiState.EmailVerificationRequired(profile.email)
                } else if (!profile.onboardingCompleted || profile.activeOrganizationId == null) {
                    _uiState.value = AuthUiState.OrganizationSelectionRequired
                } else {
                    _uiState.value = AuthUiState.Authenticated(profile, repository.organization.value)
                }
            }.onFailure { err ->
                _uiState.value = AuthUiState.Error(err.localizedMessage ?: "Login failed. Please check credentials.")
            }
        }
    }

    fun register() {
        _uiState.value = AuthUiState.Authenticating
        repository.registerWithEmail(
            fullName = registerFullName,
            email = registerEmail,
            password = registerPassword,
            confirmPass = registerConfirmPassword,
            termsAccepted = termsAccepted
        ) { result ->
            result.onSuccess { profile ->
                _uiState.value = AuthUiState.EmailVerificationRequired(profile.email)
            }.onFailure { err ->
                _uiState.value = AuthUiState.Error(err.localizedMessage ?: "Registration failed.")
            }
        }
    }

    fun checkEmailVerification() {
        repository.checkEmailVerificationStatus { isVerified ->
            if (isVerified) {
                val profile = repository.currentUserProfile.value
                if (profile == null || !profile.onboardingCompleted || profile.activeOrganizationId == null) {
                    _uiState.value = AuthUiState.OrganizationSelectionRequired
                } else {
                    _uiState.value = AuthUiState.Authenticated(profile, repository.organization.value)
                }
            } else {
                _uiState.value = AuthUiState.Error("Email not verified yet. Please check your inbox or spam folder.")
            }
        }
    }

    fun resendVerification() {
        repository.resendEmailVerification { result ->
            result.onSuccess {
                // Notified
            }.onFailure { err ->
                _uiState.value = AuthUiState.Error(err.localizedMessage ?: "Failed to resend verification email.")
            }
        }
    }

    fun bypassVerificationForDemo() {
        val current = repository.currentUserProfile.value
        if (current != null) {
            val updated = current.copy(emailVerified = true)
            // Save and advance to organization setup
            _uiState.value = AuthUiState.OrganizationSelectionRequired
        } else {
            _uiState.value = AuthUiState.OrganizationSelectionRequired
        }
    }

    fun selectOrgTypeForSetup(type: WorkspaceType) {
        selectedOrgType = type
        if (type == WorkspaceType.PROVIDER) {
            industry = "Mobile & Cloud Engineering"
            companySize = "25-50 engineers"
        } else {
            industry = "Retail, E-commerce & Logistics"
            companySize = "500-1000 employees"
        }
        _uiState.value = AuthUiState.OrganizationSetupRequired(type)
    }

    fun createOrganization() {
        if (orgName.isBlank()) {
            _uiState.value = AuthUiState.Error("Organization name is required.")
            return
        }
        _uiState.value = AuthUiState.Authenticating
        repository.createOrganizationOnboarding(
            orgName = orgName.trim(),
            orgType = selectedOrgType,
            industry = industry.trim(),
            companySize = companySize.trim(),
            description = description.trim(),
            website = website.trim(),
            contactEmail = contactEmail.ifBlank { repository.currentUserProfile.value?.email ?: "admin@verideal.com" },
            location = location.trim()
        ) { result ->
            result.onSuccess { org ->
                val profile = repository.currentUserProfile.value ?: UserProfile(fullName = "Authorized User")
                _uiState.value = AuthUiState.Authenticated(profile, org)
            }.onFailure { err ->
                _uiState.value = AuthUiState.Error(err.localizedMessage ?: "Organization creation failed.")
            }
        }
    }

    fun sendPasswordReset() {
        if (resetEmailInput.isBlank()) return
        repository.sendPasswordReset(resetEmailInput) { result ->
            result.onSuccess {
                resetSuccessMessage = "Password reset link sent to $resetEmailInput."
            }.onFailure {
                resetSuccessMessage = "Failed: ${it.localizedMessage}"
            }
        }
    }

    fun quickDemoLogin(type: WorkspaceType) {
        repository.quickDemoLogin(type)
        val profile = repository.currentUserProfile.value ?: UserProfile(fullName = "Authorized User")
        val org = repository.organization.value
        _uiState.value = AuthUiState.Authenticated(profile, org)
    }

    fun logout() {
        repository.logout()
        loginEmail = ""
        loginPassword = ""
        _uiState.value = AuthUiState.Unauthenticated
    }

    fun deleteAccount() {
        repository.deleteAccount {
            loginEmail = ""
            loginPassword = ""
            registerFullName = ""
            registerEmail = ""
            registerPassword = ""
            registerConfirmPassword = ""
            orgName = ""
            industry = ""
            description = ""
            website = ""
            contactEmail = ""
            location = ""
            _uiState.value = AuthUiState.Unauthenticated
        }
    }

    fun clearError() {
        if (_uiState.value is AuthUiState.Error) {
            val profile = repository.currentUserProfile.value
            if (profile == null) {
                _uiState.value = AuthUiState.Unauthenticated
            } else if (!profile.emailVerified) {
                _uiState.value = AuthUiState.EmailVerificationRequired(profile.email)
            } else if (!profile.onboardingCompleted) {
                _uiState.value = AuthUiState.OrganizationSelectionRequired
            }
        }
    }
}
