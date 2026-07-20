package com.ticketeasy.app.ui.viewmodel

import com.ticketeasy.app.data.model.User

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val passwordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val generalError: String? = null,
    val isSuccess: Boolean = false
)

data class SignUpUiState(
    val fullName: String = "",
    val age: String = "",
    val email: String = "",
    val mobileNumber: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val fullNameError: String? = null,
    val ageError: String? = null,
    val emailError: String? = null,
    val mobileNumberError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val passwordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val generalError: String? = null,
    val isSuccess: Boolean = false
)

data class ProfileUiState(
    val user: User? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isEditing: Boolean = false,
    val editFullName: String = "",
    val editAge: String = "",
    val editEmail: String = "",
    val editMobileNumber: String = "",
    val editFullNameError: String? = null,
    val editAgeError: String? = null,
    val editEmailError: String? = null,
    val editMobileNumberError: String? = null
)

data class AuthSessionState(
    val isChecking: Boolean = true,
    val isLoggedIn: Boolean = false
)
