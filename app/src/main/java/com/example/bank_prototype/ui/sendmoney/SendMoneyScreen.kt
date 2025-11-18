
package com.example.bank_prototype.ui.sendmoney

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.bank_prototype.data.Account

/**
 * Composable function for the Send Money Screen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SendMoneyScreen(
    accounts: List<Account>,
    onSendMoney: (String, String, Double, Boolean) -> Boolean,
    onBack: () -> Unit,
    errorMessage: String?,
    onClearErrorMessage: () -> Unit
) {
    var fromAccount by remember { mutableStateOf<Account?>(null) }
    var toEmail by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var isRecurring by remember { mutableStateOf(false) }
    var fromExpanded by remember { mutableStateOf(false) }

    if (errorMessage != null) {
        AlertDialog(
            onDismissRequest = onClearErrorMessage,
            title = { Text("Send Money Error") },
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
                title = { Text("Send Money") },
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
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Dropdown for selecting the account to send money from
            ExposedDropdownMenuBox(expanded = fromExpanded, onExpandedChange = { fromExpanded = !fromExpanded }) {
                TextField(
                    value = fromAccount?.accountName ?: "",
                    onValueChange = {},
                    label = { Text("From Account") },
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = fromExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = fromExpanded, onDismissRequest = { fromExpanded = false }) {
                    accounts.forEach { account ->
                        DropdownMenuItem(
                            text = { Text(account.accountName) },
                            onClick = {
                                fromAccount = account
                                fromExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            TextField(
                value = toEmail,
                onValueChange = { toEmail = it },
                label = { Text("To Email") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            TextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Amount") },
                modifier = Modifier.fillMaxWidth()
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = isRecurring,
                    onCheckedChange = { isRecurring = it }
                )
                Text(text = "Recurring monthly payment")
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    if (fromAccount != null && toEmail.isNotBlank() && amount.isNotBlank()) {
                        onSendMoney(fromAccount!!.accountName, toEmail, amount.toDouble(), isRecurring)
                    }
                },
                enabled = fromAccount != null && toEmail.isNotBlank() && amount.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                )
            ) {
                Text("Send")
            }
        }
    }
}
