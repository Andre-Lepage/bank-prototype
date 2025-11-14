
package com.example.bank_prototype.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.bank_prototype.data.Account
import com.example.bank_prototype.data.AccountType
import com.example.bank_prototype.data.Transaction
import com.example.bank_prototype.data.TransactionType
import java.math.BigDecimal
import java.util.*

class BankViewModel : ViewModel() {

    val accounts = mutableStateOf<List<Account>>(
        emptyList()
    )

    val errorMessage = mutableStateOf<String?>(null)

    init {
        val initialAccounts = listOf(
            Account("Checking", AccountType.CHECKING, BigDecimal.ZERO,
                listOf(
                    Transaction("Deposit", BigDecimal("1000.00"), Date(), TransactionType.DEPOSIT),
                    Transaction("Tim Hortons", BigDecimal("-5.25"), Date(), TransactionType.WITHDRAWAL),
                    Transaction("Loblaws", BigDecimal("-75.60"), Date(), TransactionType.WITHDRAWAL),
                    Transaction("Gas Station", BigDecimal("-45.00"), Date(), TransactionType.WITHDRAWAL),
                    Transaction("Sent to savings", BigDecimal("-200.00"), Date(), TransactionType.WITHDRAWAL),
                    Transaction("Movie Ticket", BigDecimal("-15.00"), Date(), TransactionType.WITHDRAWAL),
                    Transaction("Amazon", BigDecimal("-32.50"), Date(), TransactionType.WITHDRAWAL)
                )
            ),
            Account("Savings", AccountType.SAVINGS, BigDecimal.ZERO,
                listOf(
                    Transaction("Deposit", BigDecimal("500.00"), Date(), TransactionType.DEPOSIT),
                    Transaction("Sent from checking", BigDecimal("200.00"), Date(), TransactionType.DEPOSIT),
                    Transaction("Interest", BigDecimal("10.50"), Date(), TransactionType.DEPOSIT)
                )
            ),
            Account("Credit Card", AccountType.CREDIT_CARD, BigDecimal.ZERO,
                listOf(
                    Transaction("Target", BigDecimal("-50.00"), Date(), TransactionType.WITHDRAWAL),
                    Transaction("Walmart", BigDecimal("-75.00"), Date(), TransactionType.WITHDRAWAL),
                    Transaction("Best Buy", BigDecimal("-250.00"), Date(), TransactionType.WITHDRAWAL),
                    Transaction("Apple Store", BigDecimal("-125.00"), Date(), TransactionType.WITHDRAWAL)
                )
            )
        )

        accounts.value = initialAccounts.map { account ->
            val newBalance = account.transactions.fold(BigDecimal.ZERO) { acc, transaction ->
                acc + transaction.amount
            }
            account.copy(balance = newBalance)
        }
    }

    fun transfer(fromAccountName: String, toAccountName: String, amount: Double): Boolean {
        val fromAccount = accounts.value.find { it.accountName == fromAccountName }!!
        val toAccount = accounts.value.find { it.accountName == toAccountName }!!
        val amountDecimal = BigDecimal(amount)

        if (fromAccount.balance < amountDecimal) {
            errorMessage.value = "Insufficient funds for this transfer."
            return false
        }

        val updatedFromAccount = fromAccount.copy(
            balance = fromAccount.balance - amountDecimal,
            transactions = fromAccount.transactions + Transaction("Transfer to $toAccountName", -amountDecimal, Date(), TransactionType.WITHDRAWAL)
        )
        val updatedToAccount = toAccount.copy(
            balance = toAccount.balance + amountDecimal,
            transactions = toAccount.transactions + Transaction("Transfer from $fromAccountName", amountDecimal, Date(), TransactionType.DEPOSIT)
        )

        accounts.value = accounts.value.map {
            when (it.accountName) {
                fromAccountName -> updatedFromAccount
                toAccountName -> updatedToAccount
                else -> it
            }
        }
        return true
    }

    fun sendMoney(fromAccountName: String, toEmail: String, amount: Double, isRecurring: Boolean): Boolean {
        val fromAccount = accounts.value.find { it.accountName == fromAccountName }!!
        val amountDecimal = BigDecimal(amount)

        if (fromAccount.balance < amountDecimal) {
            errorMessage.value = "Insufficient funds to send money."
            return false
        }

        val updatedFromAccount = fromAccount.copy(
            balance = fromAccount.balance - amountDecimal,
            transactions = fromAccount.transactions + Transaction("Sent to $toEmail", -amountDecimal, Date(), TransactionType.WITHDRAWAL)
        )

        accounts.value = accounts.value.map {
            if (it.accountName == fromAccountName) updatedFromAccount else it
        }
        return true
    }

    fun payCreditCardBill(): Boolean {
        val checkingAccount = accounts.value.find { it.accountType == AccountType.CHECKING }!!
        val creditCard = accounts.value.find { it.accountType == AccountType.CREDIT_CARD }!!
        val paymentAmount = creditCard.balance.abs()

        if (checkingAccount.balance < paymentAmount) {
            errorMessage.value = "Insufficient funds in checking account to pay credit card bill."
            return false
        }

        val updatedCheckingAccount = checkingAccount.copy(
            balance = checkingAccount.balance - paymentAmount,
            transactions = checkingAccount.transactions + Transaction("Credit Card Payment", -paymentAmount, Date(), TransactionType.WITHDRAWAL)
        )

        val updatedCreditCard = creditCard.copy(
            balance = creditCard.balance + paymentAmount,
            transactions = creditCard.transactions + Transaction("Payment from Checking", paymentAmount, Date(), TransactionType.DEPOSIT)
        )

        accounts.value = accounts.value.map {
            when (it.accountType) {
                AccountType.CHECKING -> updatedCheckingAccount
                AccountType.CREDIT_CARD -> updatedCreditCard
                else -> it
            }
        }
        return true
    }

    fun clearErrorMessage() {
        errorMessage.value = null
    }
}
