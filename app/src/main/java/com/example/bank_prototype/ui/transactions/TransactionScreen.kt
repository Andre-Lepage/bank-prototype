
package com.example.bank_prototype.ui.transactions

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.bank_prototype.data.Account
import com.example.bank_prototype.data.AccountType
import com.example.bank_prototype.data.Transaction

/**
 * Composable function for the Transaction Screen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionScreen(
    account: Account,
    onNavigateToTransfer: () -> Unit,
    onNavigateToStatements: () -> Unit,
    onPayBill: () -> Boolean,
    onBack: () -> Unit,
    errorMessage: String?,
    onClearErrorMessage: () -> Unit
) {

    if (errorMessage != null) {
        AlertDialog(
            onDismissRequest = onClearErrorMessage,
            title = { Text("Payment Error") },
            text = { Text(errorMessage) },
            confirmButton = {
                Button(onClick = onClearErrorMessage) {
                    Text("Dismiss")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${account.accountName} Account") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text(text = "Balance: $${account.balance}", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(16.dp))
            Row {
                Button(
                    onClick = onNavigateToTransfer,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    )
                ) {
                    Text("Transfer")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onNavigateToStatements,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    )
                ) {
                    Text("Statements")
                }
                // Show the pay bill button only for the credit card account
                if (account.accountType == AccountType.CREDIT_CARD) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onPayBill() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Pay Bill")
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            account.transactions.forEach {
                TransactionItem(transaction = it)
            }
        }
    }
}

/**
 * Composable function for a single transaction item.
 */
@Composable
fun TransactionItem(transaction: Transaction) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = transaction.description)
        Text(
            text = "$${transaction.amount}",
            color = if (transaction.amount.toDouble() < 0) Color.Red else MaterialTheme.colorScheme.primary
        )
    }
}
