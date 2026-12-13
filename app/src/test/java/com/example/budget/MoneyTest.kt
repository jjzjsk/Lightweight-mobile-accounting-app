package com.example.budget

import com.example.budget.util.Money
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyTest {
    @Test
    fun parsesWholeAndDecimalAmounts() {
        assertEquals(100L, Money.parseToCents("1"))
        assertEquals(150L, Money.parseToCents("1.5"))
        assertEquals(12345L, Money.parseToCents("123.45"))
        assertEquals(0L, Money.parseToCents("0"))
    }

    @Test
    fun rejectsInvalidAmounts() {
        assertNull(Money.parseToCents(""))
        assertNull(Money.parseToCents("   "))
        assertNull(Money.parseToCents("1.234"))
        assertNull(Money.parseToCents("abc"))
        assertNull(Money.parseToCents("-5"))
        assertNull(Money.parseToCents("1,000"))
        assertNull(Money.parseToCents("1.2.3"))
        assertNull(Money.parseToCents("1234567890"))
    }

    @Test
    fun formatsWithGrouping() {
        assertEquals("0.00", Money.format(0))
        assertEquals("1.50", Money.format(150))
        assertEquals("1,234.56", Money.format(123456))
        assertEquals("-1,234.56", Money.format(-123456))
        assertEquals("100.00", Money.format(10000))
    }

    @Test
    fun formatsPlainWithoutGrouping() {
        assertEquals("0.00", Money.formatPlain(0))
        assertEquals("1.50", Money.formatPlain(150))
        assertEquals("1234.56", Money.formatPlain(123456))
        assertEquals("-1.00", Money.formatPlain(-100))
    }

    @Test
    fun roundTripsThroughParseAndFormat() {
        listOf("0.01", "9.99", "100.00", "1234.56").forEach { input ->
            val cents = Money.parseToCents(input)
            assertEquals("round trip for $input", input, Money.formatPlain(cents!!))
        }
    }

    @Test
    fun quickAmountsParseCorrectly() {
        assertEquals(250L, Money.parseToCents("2.5"))
        assertEquals(800L, Money.parseToCents("8"))
        assertEquals(1000L, Money.parseToCents("10"))
    }
}
