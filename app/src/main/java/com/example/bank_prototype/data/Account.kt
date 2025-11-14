
package com.example.bank_prototype.data

import java.math.BigDecimal

data class Account(
    val accountName: String,
    val accountType: AccountType,
    val balance: BigDecimal,
    val transactions: List<Transaction>
)

enum class AccountType {
    CHECKING,
    SAVINGS,
    CREDIT_CARD
}
