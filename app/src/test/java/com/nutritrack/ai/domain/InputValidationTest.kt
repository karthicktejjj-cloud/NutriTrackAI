package com.nutritrack.ai.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InputValidationTest {

    @Test
    fun `sanitizeDecimal keeps digits and a single separator`() {
        assertEquals("72.5", InputValidation.sanitizeDecimal("72.5"))
        assertEquals("72.5", InputValidation.sanitizeDecimal("72,5"))
        assertEquals("72.34", InputValidation.sanitizeDecimal("72.3.4"))
        assertEquals("0.", InputValidation.sanitizeDecimal("."))
        assertEquals("", InputValidation.sanitizeDecimal(""))
    }

    @Test
    fun `sanitizeDecimal strips letters and limits decimals and integer digits`() {
        assertEquals("12.3", InputValidation.sanitizeDecimal("abc12.3kg"))
        assertEquals("12.34", InputValidation.sanitizeDecimal("12.3456", maxDecimals = 2))
        assertEquals("12.3", InputValidation.sanitizeDecimal("12.3456", maxDecimals = 1))
        assertEquals("12345.6", InputValidation.sanitizeDecimal("1234567.6"))
    }

    @Test
    fun `sanitizeInteger keeps only digits up to the limit`() {
        assertEquals("2000", InputValidation.sanitizeInteger("2,000"))
        assertEquals("12345", InputValidation.sanitizeInteger("123456789", maxDigits = 5))
        assertEquals("", InputValidation.sanitizeInteger("abc"))
    }

    @Test
    fun `parseWeightKg accepts realistic weights and rejects out of range values`() {
        assertEquals(72.4, InputValidation.parseWeightKg("72.4")!!, 0.0001)
        assertEquals(72.4, InputValidation.parseWeightKg(" 72,4 ")!!, 0.0001)
        assertEquals(20.0, InputValidation.parseWeightKg("20")!!, 0.0001)
        assertEquals(500.0, InputValidation.parseWeightKg("500")!!, 0.0001)
        assertNull(InputValidation.parseWeightKg("19.9"))
        assertNull(InputValidation.parseWeightKg("500.1"))
        assertNull(InputValidation.parseWeightKg(""))
        assertNull(InputValidation.parseWeightKg("abc"))
        assertNull(InputValidation.parseWeightKg("NaN"))
        assertNull(InputValidation.parseWeightKg("Infinity"))
    }

    @Test
    fun `parseWeightGrams requires a positive portion up to five kilograms`() {
        assertEquals(150.0, InputValidation.parseWeightGrams("150")!!, 0.0001)
        assertEquals(0.1, InputValidation.parseWeightGrams("0.1")!!, 0.0001)
        assertEquals(5000.0, InputValidation.parseWeightGrams("5000")!!, 0.0001)
        assertEquals(85.5, InputValidation.parseWeightGrams(" 85,5 ")!!, 0.0001)
        assertNull(InputValidation.parseWeightGrams("0"))
        assertNull(InputValidation.parseWeightGrams("0.0"))
        assertNull(InputValidation.parseWeightGrams("-10"))
        assertNull(InputValidation.parseWeightGrams("5000.1"))
        assertNull(InputValidation.parseWeightGrams(""))
        assertNull(InputValidation.parseWeightGrams("abc"))
        assertNull(InputValidation.parseWeightGrams("NaN"))
    }

    @Test
    fun `parseFoodCalories allows zero up to nine hundred per hundred grams`() {
        assertEquals(0.0, InputValidation.parseFoodCalories("0")!!, 0.0001)
        assertEquals(620.0, InputValidation.parseFoodCalories("620")!!, 0.0001)
        assertEquals(900.0, InputValidation.parseFoodCalories("900")!!, 0.0001)
        assertNull(InputValidation.parseFoodCalories("900.1"))
        assertNull(InputValidation.parseFoodCalories("-5"))
        assertNull(InputValidation.parseFoodCalories(""))
        assertNull(InputValidation.parseFoodCalories("many"))
    }

    @Test
    fun `parseFoodMacro allows zero up to one hundred grams per hundred grams`() {
        assertEquals(0.0, InputValidation.parseFoodMacro("0")!!, 0.0001)
        assertEquals(12.5, InputValidation.parseFoodMacro("12.5")!!, 0.0001)
        assertEquals(100.0, InputValidation.parseFoodMacro("100")!!, 0.0001)
        assertNull(InputValidation.parseFoodMacro("100.1"))
        assertNull(InputValidation.parseFoodMacro(""))
        assertNull(InputValidation.parseFoodMacro("-1"))
    }

    @Test
    fun `parseOptionalFoodMacro treats blank as unavailable`() {
        assertNull(InputValidation.parseOptionalFoodMacro(""))
        assertNull(InputValidation.parseOptionalFoodMacro("   "))
        assertEquals(3.5, InputValidation.parseOptionalFoodMacro("3.5")!!, 0.0001)
        assertEquals(0.0, InputValidation.parseOptionalFoodMacro("0")!!, 0.0001)
        assertNull(InputValidation.parseOptionalFoodMacro("101"))
        assertNull(InputValidation.parseOptionalFoodMacro("lots"))
    }

    @Test
    fun `parseCalorieTarget accepts only whole numbers between 800 and 8000`() {
        assertEquals(800, InputValidation.parseCalorieTarget("800"))
        assertEquals(2000, InputValidation.parseCalorieTarget("2000"))
        assertEquals(8000, InputValidation.parseCalorieTarget("8000"))
        assertNull(InputValidation.parseCalorieTarget("799"))
        assertNull(InputValidation.parseCalorieTarget("8001"))
        assertNull(InputValidation.parseCalorieTarget("2000.5"))
        assertNull(InputValidation.parseCalorieTarget(""))
        assertNull(InputValidation.parseCalorieTarget("many"))
    }

    @Test
    fun `parseMacroTarget accepts zero up to one thousand grams`() {
        assertEquals(150.0, InputValidation.parseMacroTarget("150")!!, 0.0001)
        assertEquals(0.0, InputValidation.parseMacroTarget("0")!!, 0.0001)
        assertEquals(1000.0, InputValidation.parseMacroTarget("1000")!!, 0.0001)
        assertNull(InputValidation.parseMacroTarget("1000.1"))
        assertNull(InputValidation.parseMacroTarget(""))
    }

    @Test
    fun `isValidName rejects blank and overlong names`() {
        assertTrue(InputValidation.isValidName("Karthik", 24))
        assertTrue(InputValidation.isValidName("a".repeat(60), 60))
        assertFalse(InputValidation.isValidName("   ", 24))
        assertFalse(InputValidation.isValidName("", 24))
        assertFalse(InputValidation.isValidName("a".repeat(25), 24))
    }
}
