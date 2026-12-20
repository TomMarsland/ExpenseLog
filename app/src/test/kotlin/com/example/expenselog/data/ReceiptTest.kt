package com.example.expenselog.data

import org.junit.Assert.*
import org.junit.Test

class ReceiptTest {
    @Test fun convertPoundsToPence() {
        assertEquals(100L, toPence("1"))
        assertEquals(350L, toPence("3.5"))
        assertEquals(1234L, toPence("12.34"))
        assertEquals(1L, toPence("0.01"))
        assertEquals(99999999L, toPence("999999.99"))
    }

    @Test fun rejectInvalidAmounts() {
        val invalid = listOf("", "  ", "0", "0.00", "-1", "abc", "1.234", "1..2", "1e3", "1000000")
        for (text in invalid) assertNull(text, toPence(text))
    }

    @Test fun calculateRunningTotal() {
        val train = Receipt("one.jpg", "1 Jun 2026, 09:00:00", 1234)
        val lunch = Receipt("two.jpg", "1 Jun 2026, 12:30:00", 766)
        assertEquals("£0.00", pounds(total(emptyList())))
        assertEquals("£12.34", pounds(total(listOf(train))))
        assertEquals("£20.00", pounds(total(listOf(train, lunch))))
    }

    @Test fun addSmallAmountsExactly() {
        val small = Receipt("sample.jpg", "1 Jun 2026, 10:00:00", 10)
        assertEquals("£0.30", pounds(total(listOf(small, small, small))))
    }

    @Test fun entriesCanHaveTheSameAmount() {
        val a = Receipt("a.jpg", "Monday", 500)
        val b = Receipt("b.jpg", "Tuesday", 500)
        assertEquals(1000L, total(listOf(a, b)))
    }
}
