
package com.example.bank_prototype.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.bank_prototype.data.Account
import com.example.bank_prototype.data.AccountType
import com.example.bank_prototype.data.Transaction
import com.example.bank_prototype.data.TransactionType
import java.math.BigDecimal
import java.util.*

/**
 * ViewModel for the banking application.
 * This class manages the app\'s data and business logic, such as handling transactions and calculating balances.
 */
class BankViewModel : ViewModel() {

    // Holds the list of bank accounts.
    val accounts = mutableStateOf<List<Account>>(
        emptyList()
    )

    // Holds the current error message, if any.
    val errorMessage = mutableStateOf<String?>(null)

    init {
        // Initialize the accounts with dummy data.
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

        // Calculate the initial balance for each account based on its transactions.
        accounts.value = initialAccounts.map { account ->
            val newBalance = account.transactions.fold(BigDecimal.ZERO) { acc, transaction ->
                acc + transaction.amount
            }
            account.copy(balance = newBalance)
        }
    }

    /**
     * Authenticates the user based on email and password.
     * @param email The user's email.
     * @param password The user's password.
     * @return True if login is successful, false otherwise.
     */
    fun login(email: String, password: String): Boolean {
        return if (email == "andre@cab.com" && password == "password") {
            clearErrorMessage() // Clear previous errors on success
            true
        } else {
            errorMessage.value = "Invalid email or password."
            false
        }
    }

    /**
     * Transfers a certain amount from one account to another.
     * @param fromAccountName The name of the account to transfer from.
     * @param toAccountName The name of the account to transfer to.
     * @param amount The amount to transfer.
     * @return True if the transfer was successful, false otherwise.
     */
    fun transfer(fromAccountName: String, toAccountName: String, amount: Double): Boolean {
        val fromAccount = accounts.value.find { it.accountName == fromAccountName }!!
        val toAccount = accounts.value.find { it.accountName == toAccountName }!!
        val amountDecimal = BigDecimal(amount)

        // Check for sufficient funds before proceeding.
        if (fromAccount.balance < amountDecimal) {
            errorMessage.value = "Insufficient funds for this transfer."
            return false
        }

        // Update the balances and transaction lists for both accounts.
        val updatedFromAccount = fromAccount.copy(
            balance = fromAccount.balance - amountDecimal,
            transactions = fromAccount.transactions + Transaction("Transfer to $toAccountName", -amountDecimal, Date(), TransactionType.WITHDRAWAL)
        )
        val updatedToAccount = toAccount.copy(
            balance = toAccount.balance + amountDecimal,
            transactions = toAccount.transactions + Transaction("Transfer from $fromAccountName", amountDecimal, Date(), TransactionType.DEPOSIT)
        )

        // Update the state with the new account information.
        accounts.value = accounts.value.map {
            when (it.accountName) {
                fromAccountName -> updatedFromAccount
                toAccountName -> updatedToAccount
                else -> it
            }
        }
        return true
    }

    /**
     * Sends a certain amount from one account to an email address.
     * @param fromAccountName The name of the account to send money from.
     * @param toEmail The email address to send money to.
     * @param amount The amount to send.
     * @param isRecurring Whether the payment is recurring or not.
     * @return True if the payment was successful, false otherwise.
     */
    fun sendMoney(fromAccountName: String, toEmail: String, amount: Double, isRecurring: Boolean): Boolean {
        val fromAccount = accounts.value.find { it.accountName == fromAccountName }!!
        val amountDecimal = BigDecimal(amount)

        // Check for sufficient funds.
        if (fromAccount.balance < amountDecimal) {
            errorMessage.value = "Insufficient funds to send money."
            return false
        }

        // Update the account balance and transaction list.
        val updatedFromAccount = fromAccount.copy(
            balance = fromAccount.balance - amountDecimal,
            transactions = fromAccount.transactions + Transaction("Sent to $toEmail", -amountDecimal, Date(), TransactionType.WITHDRAWAL)
        )

        accounts.value = accounts.value.map {
            if (it.accountName == fromAccountName) updatedFromAccount else it
        }
        return true
    }

    /**
     * Pays the credit card bill from the checking account.
     * @return True if the payment was successful, false otherwise.
     */
    fun payCreditCardBill(): Boolean {
        val checkingAccount = accounts.value.find { it.accountType == AccountType.CHECKING }!!
        val creditCard = accounts.value.find { it.accountType == AccountType.CREDIT_CARD }!!
        val paymentAmount = creditCard.balance.abs()

        // Check for sufficient funds in the checking account.
        if (checkingAccount.balance < paymentAmount) {
            errorMessage.value = "Insufficient funds in checking account to pay credit card bill."
            return false
        }

        // Update the balances and transaction lists for both accounts.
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

    /**
     * Clears the error message.
     */
    fun clearErrorMessage() {
        errorMessage.value = null
    }
}
