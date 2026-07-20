package com.ticketeasy.app.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidatorTest {

    @Test
    fun `validateName with empty name returns error`() {
        val result = Validator.validateName("")
        assertNotNull(result)
        assertEquals("Complete name is required.", result)
    }

    @Test
    fun `validateName with short name returns error`() {
        val result = Validator.validateName("A")
        assertNotNull(result)
        assertEquals("Name must contain at least two meaningful characters.", result)
    }

    @Test
    fun `validateName with valid name returns null`() {
        val result = Validator.validateName("Juan Dela Cruz")
        assertNull(result)
    }

    @Test
    fun `validateAge with non-numeric returns error`() {
        val result = Validator.validateAge("abc")
        assertNotNull(result)
        assertEquals("Age must be numeric.", result)
    }

    @Test
    fun `validateAge with out of range returns error`() {
        val result = Validator.validateAge("150")
        assertNotNull(result)
        assertEquals("Age must be between 1 and 120.", result)
    }

    @Test
    fun `validateAge with valid age returns null`() {
        val result = Validator.validateAge("25")
        assertNull(result)
    }

    @Test
    fun `validateEmail with invalid format returns error`() {
        val result = Validator.validateEmail("invalid-email")
        assertNotNull(result)
        assertEquals("Invalid email format.", result)
    }

    @Test
    fun `validateEmail with valid email returns null`() {
        val result = Validator.validateEmail("test@example.com")
        assertNull(result)
    }

    @Test
    fun `validateMobile with short length returns error`() {
        val result = Validator.validateMobile("12345")
        assertNotNull(result)
        assertEquals("Mobile number must contain 10 to 15 digits.", result)
    }

    @Test
    fun `validateMobile with valid length returns null`() {
        val result = Validator.validateMobile("09123456789")
        assertNull(result)
    }

    @Test
    fun `validatePassword with short password returns error`() {
        val result = Validator.validatePassword("1234567")
        assertNotNull(result)
        assertEquals("Password must contain at least eight characters.", result)
    }

    @Test
    fun `validatePassword with valid password returns null`() {
        val result = Validator.validatePassword("password123")
        assertNull(result)
    }

    @Test
    fun `validateConfirmPassword with mismatch returns error`() {
        val result = Validator.validateConfirmPassword("password123", "password321")
        assertNotNull(result)
        assertEquals("Passwords do not match.", result)
    }

    @Test
    fun `validateConfirmPassword with match returns null`() {
        val result = Validator.validateConfirmPassword("password123", "password123")
        assertNull(result)
    }
}
