package com.ticketeasy.app.util

/** Validates user input and business rules. */
object Validator {

    fun validateName(name: String): String? {
        val trimmed = name.trim()
        return when {
            trimmed.isEmpty() -> "Complete name is required."
            trimmed.length < 2 -> "Name must contain at least two meaningful characters."
            else -> null
        }
    }

    fun validateAge(age: String): String? {
        if (age.isEmpty()) return "Age is required."
        val ageInt = age.toIntOrNull()
        return when {
            ageInt == null -> "Age must be numeric."
            ageInt !in 1..120 -> "Age must be between 1 and 120."
            else -> null
        }
    }

    fun validateEmail(email: String): String? {
        val trimmed = email.trim()
        if (trimmed.isEmpty()) return "Email is required."
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[a-z]+$".toRegex()
        return if (!emailRegex.matches(trimmed.lowercase())) {
            "Invalid email format."
        } else {
            null
        }
    }

    fun validateMobile(mobile: String): String? {
        val normalized = normalizeMobile(mobile)
        return when {
            normalized.isEmpty() -> "Mobile number is required."
            normalized.length !in 10..15 -> "Mobile number must contain 10 to 15 digits."
            !normalized.all { it.isDigit() } -> "Mobile number must contain only digits."
            else -> null
        }
    }

    fun validatePassword(password: String): String? {
        return when {
            password.isEmpty() -> "Password is required."
            password.length < 8 -> "Password must contain at least eight characters."
            else -> null
        }
    }

    fun validateConfirmPassword(password: String, confirm: String): String? {
        return if (password != confirm) {
            "Passwords do not match."
        } else {
            null
        }
    }

    fun normalizeMobile(mobile: String): String {
        return mobile.replace(Regex("[^0-9]"), "") // Removes non-digits.
    }

    fun normalizeEmail(email: String): String {
        return email.trim().lowercase() // Standardizes email format.
    }
}
