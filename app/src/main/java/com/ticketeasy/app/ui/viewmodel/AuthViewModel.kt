package com.ticketeasy.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ticketeasy.app.data.repository.AuthRepository
import com.ticketeasy.app.util.Validator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _loginState = MutableStateFlow(LoginUiState())
    val loginState: StateFlow<LoginUiState> = _loginState.asStateFlow()

    private val _signUpState = MutableStateFlow(SignUpUiState())
    val signUpState: StateFlow<SignUpUiState> = _signUpState.asStateFlow()

    private val _profileState = MutableStateFlow(ProfileUiState())
    val profileState: StateFlow<ProfileUiState> = _profileState.asStateFlow()

    private val _sessionState = MutableStateFlow(AuthSessionState())
    val sessionState: StateFlow<AuthSessionState> = _sessionState.asStateFlow()

    init {
        checkSession()
    }

    private fun checkSession() {
        viewModelScope.launch {
            val user = repository.getActiveUser()
            _sessionState.update { 
                AuthSessionState(
                    isChecking = false,
                    isLoggedIn = user != null
                )
            }
            if (user != null) {
                _profileState.update { it.copy(user = user) }
            }
        }
    }

    // Login Events
    fun onLoginEmailChange(email: String) {
        _loginState.update { it.copy(email = email, emailError = null, generalError = null) }
    }

    fun onLoginPasswordChange(password: String) {
        _loginState.update { it.copy(password = password, passwordError = null, generalError = null) }
    }

    fun toggleLoginPasswordVisibility() {
        _loginState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun login() {
        val email = _loginState.value.email
        val password = _loginState.value.password

        val emailError = Validator.validateEmail(email)
        val passwordError = if (password.isEmpty()) "Password is required." else null

        if (emailError != null || passwordError != null) {
            _loginState.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }

        _loginState.update { it.copy(isLoading = true, generalError = null) }
        viewModelScope.launch {
            val result = repository.login(email, password)
            result.onSuccess { user ->
                _loginState.update { it.copy(isLoading = false, isSuccess = true) }
                _profileState.update { it.copy(user = user) }
                _sessionState.update { it.copy(isLoggedIn = true) }
            }.onFailure { e ->
                _loginState.update { it.copy(isLoading = false, generalError = e.message ?: "Login failed.") }
            }
        }
    }

    fun resetLoginState() {
        _loginState.update { LoginUiState() }
    }

    // Sign Up Events
    fun onSignUpNameChange(name: String) {
        _signUpState.update { it.copy(fullName = name, fullNameError = null, generalError = null) }
    }

    fun onSignUpAgeChange(age: String) {
        _signUpState.update { it.copy(age = age, ageError = null, generalError = null) }
    }

    fun onSignUpEmailChange(email: String) {
        _signUpState.update { it.copy(email = email, emailError = null, generalError = null) }
    }

    fun onSignUpMobileChange(mobile: String) {
        _signUpState.update { it.copy(mobileNumber = mobile, mobileNumberError = null, generalError = null) }
    }

    fun onSignUpPasswordChange(password: String) {
        _signUpState.update { it.copy(password = password, passwordError = null, generalError = null) }
    }

    fun onSignUpConfirmPasswordChange(confirm: String) {
        _signUpState.update { it.copy(confirmPassword = confirm, confirmPasswordError = null, generalError = null) }
    }

    fun toggleSignUpPasswordVisibility() {
        _signUpState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun signUp() {
        val state = _signUpState.value
        val nameErr = Validator.validateName(state.fullName)
        val ageErr = Validator.validateAge(state.age)
        val emailErr = Validator.validateEmail(state.email)
        val mobileErr = Validator.validateMobile(state.mobileNumber)
        val passErr = Validator.validatePassword(state.password)
        val confirmErr = Validator.validateConfirmPassword(state.password, state.confirmPassword)

        if (nameErr != null || ageErr != null || emailErr != null || 
            mobileErr != null || passErr != null || confirmErr != null) {
            _signUpState.update { 
                it.copy(
                    fullNameError = nameErr,
                    ageError = ageErr,
                    emailError = emailErr,
                    mobileNumberError = mobileErr,
                    passwordError = passErr,
                    confirmPasswordError = confirmErr
                )
            }
            return
        }

        _signUpState.update { it.copy(isLoading = true, generalError = null) }
        viewModelScope.launch {
            val result = repository.register(
                fullName = state.fullName,
                age = state.age.toInt(),
                email = state.email,
                mobileNumber = Validator.normalizeMobile(state.mobileNumber),
                password = state.password
            )
            result.onSuccess { user ->
                _signUpState.update { it.copy(isLoading = false, isSuccess = true) }
                _profileState.update { it.copy(user = user) }
                _sessionState.update { it.copy(isLoggedIn = true) }
            }.onFailure { e ->
                _signUpState.update { it.copy(isLoading = false, generalError = e.message ?: "Registration failed.") }
            }
        }
    }

    fun resetSignUpState() {
        _signUpState.update { SignUpUiState() }
    }

    fun logout() {
        repository.logout()
        _profileState.update { ProfileUiState() }
        _sessionState.update { AuthSessionState(isChecking = false, isLoggedIn = false) }
        resetLoginState()
        resetSignUpState()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _profileState.update { it.copy(isLoading = true) }
            val user = repository.getActiveUser()
            if (user != null) {
                _profileState.update { it.copy(user = user, isLoading = false) }
            } else {
                _profileState.update { it.copy(isLoading = false, error = "User not found.") }
                _sessionState.update { it.copy(isLoggedIn = false) }
            }
        }
    }

    class Factory(private val repository: AuthRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return AuthViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
