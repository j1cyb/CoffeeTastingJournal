package com.example.coffeetastingjournal

import java.text.SimpleDateFormat
import java.util.Locale

// Pure validation rules used by the Add/Edit and Sign-in screens.
// Kept free of Android classes so they can be unit-tested on the JVM.
object Validation {

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val DATE_SHAPE = Regex("^\\d{4}-\\d{2}-\\d{2}$")

    const val MIN_PASSWORD_LENGTH = 6

    fun isValidName(name: String): Boolean = name.isNotBlank()

    // Rating must be a whole number from 1 to 5
    fun parseRating(text: String): Int? = text.trim().toIntOrNull()?.takeIf { it in 1..5 }

    // Date must be a real calendar date written exactly as yyyy-MM-dd
    fun isValidDate(text: String): Boolean {
        val value = text.trim()
        if (!DATE_SHAPE.matches(value)) return false
        return try {
            val format = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            format.isLenient = false
            format.parse(value) != null
        } catch (e: Exception) {
            false
        }
    }

    fun isValidEmail(email: String): Boolean = EMAIL_REGEX.matches(email.trim())

    fun isValidPassword(password: String): Boolean = password.length >= MIN_PASSWORD_LENGTH

    // Returns the first problem with the sign-in / sign-up form, or null if it is valid
    fun authError(
        email: String,
        password: String,
        confirmPassword: String,
        isSignUp: Boolean
    ): String? = when {
        email.isBlank() -> "Please enter your email."
        !isValidEmail(email) -> "Please enter a valid email."
        password.isBlank() -> "Please enter your password."
        isSignUp && !isValidPassword(password) ->
            "Password must be at least $MIN_PASSWORD_LENGTH characters."
        isSignUp && password != confirmPassword -> "Passwords do not match."
        else -> null
    }
}
