
package com.example.bank_prototype.ui.home

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.bank_prototype.data.Account

/**
 * Composable function for the Home Screen.
 * This is the main screen of the app, displaying a summary of accounts and navigation options.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    accounts: List<Account>,
    onAccountClicked: (String) -> Unit,
    onLogoutClicked: () -> Unit,
    onProfileClicked: () -> Unit,
    onContactUsClicked: () -> Unit,
    onSendMoneyClicked: () -> Unit
) {
    // Scaffold provides the basic structure of the screen, including top and bottom app bars.
    Scaffold(
        topBar = {
            // TopAppBar displays the title of the screen and main actions.
            TopAppBar(
                title = { Text(text = "Welcome to CBA") },
                actions = {
                    TextButton(onClick = onProfileClicked) {
                        Text("Profile", color = Color.White)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(onClick = onSendMoneyClicked) {
                        Text("Send Money", color = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
            // BottomAppBar provides access to secondary actions like 'Contact Us' and 'Logout'.
            BottomAppBar(
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onContactUsClicked) {
                        Text("Contact Us", color = Color.White)
                    }
                    TextButton(onClick = onLogoutClicked) {
                        Text("Logout", color = Color.White)
                    }
                }
            }
        }
    ) { paddingValues ->
        // Main content of the screen, displaying the list of accounts.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            accounts.forEach {
                AccountCard(account = it, onClick = { onAccountClicked(it.accountName) })
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

/**
 * Composable function for a single account card.
 * This card displays the account name and its current balance.
 * It's clickable to navigate to the transaction details screen for the account.
 */
@Composable
fun AccountCard(account: Account, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(
                width = 2.dp,
                color = MaterialTheme.colorScheme.primary,
                shape = MaterialTheme.shapes.medium
            )
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = account.accountName, style = MaterialTheme.typography.titleLarge)
            // Display the balance, colored red if it's negative (e.g., for credit cards).
            Text(
                text = "$${account.balance}",
                style = MaterialTheme.typography.titleLarge.copy(color = if (account.balance.toDouble() < 0) Color.Red else MaterialTheme.colorScheme.primary)
            )
        }
    }
}
