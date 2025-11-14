
package com.example.bank_prototype.ui.statements

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.bank_prototype.data.Statement
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatementsScreen(accountName: String, onBack: () -> Unit) {
    val statements = listOf(
        Statement(accountName, Date(), "January 2023"),
        Statement(accountName, Date(), "February 2023"),
        Statement(accountName, Date(), "March 2023"),
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Statements for $accountName") },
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
            statements.forEach {
                Text(text = it.description, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}
