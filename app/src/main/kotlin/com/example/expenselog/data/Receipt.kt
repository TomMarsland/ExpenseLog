package com.example.expenselog.data

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

data class Receipt(val photo: String, val date: String, val pence: Long)

fun total(receipts: List<Receipt>): Long {
    var sum = 0L
    for (receipt in receipts) {
        sum = sum + receipt.pence
    }
    return sum
}

fun toPence(input: String): Long? {
    val text = input.trim()
    if (text.any { it !in "0123456789." }) return null
    val amount = text.toBigDecimalOrNull() ?: return null
    if (amount <= BigDecimal.ZERO || amount > BigDecimal("999999.99")) return null
    if (amount.scale() > 2) return null
    return amount.movePointRight(2).toLong()
}

fun pounds(pence: Long): String {
    val amount = BigDecimal.valueOf(pence, 2)
    return NumberFormat.getCurrencyInstance(Locale.UK).format(amount)
}
