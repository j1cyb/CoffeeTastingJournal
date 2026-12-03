package com.example.coffeetastingjournal

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidationTest {

    // ---------- Coffee name ----------

    @Test
    fun name_withText_isValid() = assertTrue(Validation.isValidName("Ethiopia Yirgacheffe"))

    @Test
    fun name_empty_isInvalid() = assertFalse(Validation.isValidName(""))

    @Test
    fun name_onlySpaces_isInvalid() = assertFalse(Validation.isValidName("   "))

    // ---------- Rating ----------

    @Test
    fun rating_1to5_isAccepted() {
        for (r in 1..5) assertEquals(r, Validation.parseRating(r.toString()))
    }

    @Test
    fun rating_withSpaces_isAccepted() = assertEquals(4, Validation.parseRating(" 4 "))

    @Test
    fun rating_zero_isRejected() = assertNull(Validation.parseRating("0"))

    @Test
    fun rating_six_isRejected() = assertNull(Validation.parseRating("6"))

    @Test
    fun rating_negative_isRejected() = assertNull(Validation.parseRating("-1"))

    @Test
    fun rating_decimal_isRejected() = assertNull(Validation.parseRating("4.5"))

    @Test
    fun rating_text_isRejected() = assertNull(Validation.parseRating("five"))

    @Test
    fun rating_empty_isRejected() = assertNull(Validation.parseRating(""))

    // ---------- Date ----------

    @Test
    fun date_correctFormat_isValid() = assertTrue(Validation.isValidDate("2026-11-20"))

    @Test
    fun date_leapDay_isValid() = assertTrue(Validation.isValidDate("2024-02-29"))

    @Test
    fun date_nonLeapFeb29_isInvalid() = assertFalse(Validation.isValidDate("2026-02-29"))

    @Test
    fun date_month13_isInvalid() = assertFalse(Validation.isValidDate("2026-13-01"))

    @Test
    fun date_day32_isInvalid() = assertFalse(Validation.isValidDate("2026-01-32"))

    @Test
    fun date_wrongOrder_isInvalid() = assertFalse(Validation.isValidDate("20-11-2026"))

    @Test
    fun date_slashes_isInvalid() = assertFalse(Validation.isValidDate("2026/11/20"))

    @Test
    fun date_missingZeros_isInvalid() = assertFalse(Validation.isValidDate("2026-1-5"))

    @Test
    fun date_extraTextAfter_isInvalid() = assertFalse(Validation.isValidDate("2026-11-20abc"))

    @Test
    fun date_empty_isInvalid() = assertFalse(Validation.isValidDate(""))

    // ---------- Email ----------

    @Test
    fun email_normal_isValid() = assertTrue(Validation.isValidEmail("ghala@test.com"))

    @Test
    fun email_withSpaces_isValid() = assertTrue(Validation.isValidEmail("  ghala@test.com  "))

    @Test
    fun email_noAt_isInvalid() = assertFalse(Validation.isValidEmail("ghala.test.com"))

    @Test
    fun email_noDomain_isInvalid() = assertFalse(Validation.isValidEmail("ghala@"))

    @Test
    fun email_noDotInDomain_isInvalid() = assertFalse(Validation.isValidEmail("ghala@test"))

    // ---------- Sign in / sign up form ----------

    @Test
    fun auth_signIn_validInput_hasNoError() =
        assertNull(Validation.authError("ghala@test.com", "abc", "", isSignUp = false))

    @Test
    fun auth_emptyEmail_showsError() =
        assertEquals("Please enter your email.", Validation.authError("", "secret1", "", false))

    @Test
    fun auth_badEmail_showsError() =
        assertEquals("Please enter a valid email.", Validation.authError("ghala", "secret1", "", false))

    @Test
    fun auth_emptyPassword_showsError() =
        assertEquals("Please enter your password.", Validation.authError("ghala@test.com", "", "", false))

    @Test
    fun auth_signUp_shortPassword_showsError() =
        assertEquals(
            "Password must be at least 6 characters.",
            Validation.authError("ghala@test.com", "12345", "12345", isSignUp = true)
        )

    @Test
    fun auth_signUp_passwordsDoNotMatch_showsError() =
        assertEquals(
            "Passwords do not match.",
            Validation.authError("ghala@test.com", "secret1", "secret2", isSignUp = true)
        )

    @Test
    fun auth_signUp_validInput_hasNoError() =
        assertNull(Validation.authError("ghala@test.com", "secret1", "secret1", isSignUp = true))
}
