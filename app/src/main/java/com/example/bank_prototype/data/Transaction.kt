
package com.example.bank_prototype.data

import java.math.BigDecimal
import java.util.Date

data class Transaction(
    val description: String,
    val amount: BigDecimal,
    val date: Date,
    val type: TransactionType
)

enum class TransactionType {
    DEPOSIT,
    WITHDRAWAL
}
