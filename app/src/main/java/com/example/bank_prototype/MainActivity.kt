
package com.example.bank_prototype

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.bank_prototype.data.AccountType
import com.example.bank_prototype.data.User
import com.example.bank_prototype.ui.contact.ContactUsScreen
import com.example.bank_prototype.ui.home.HomeScreen
import com.example.bank_prototype.ui.login.LoginScreen
import com.example.bank_prototype.ui.profile.ProfileScreen
import com.example.bank_prototype.ui.sendmoney.SendMoneyScreen
import com.example.bank_prototype.ui.statements.StatementsScreen
import com.example.bank_prototype.ui.theme.BankPrototypeTheme
import com.example.bank_prototype.ui.transactions.TransactionScreen
import com.example.bank_prototype.ui.transfer.TransferScreen
import com.example.bank_prototype.viewmodel.BankViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: BankViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BankPrototypeTheme {
                BankPrototypeApp(viewModel)
            }
        }
    }
}

@Composable
fun BankPrototypeApp(viewModel: BankViewModel) {
    val navController = rememberNavController()
    val user = User("Andre", "andre@cab.com", "123 Main St", "555-555-5555")
    val accounts = viewModel.accounts.value.filter { it.accountType != AccountType.CREDIT_CARD }

    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(onLoginClicked = { navController.navigate("home") })
        }
        composable("home") {
            HomeScreen(
                accounts = viewModel.accounts.value,
                onAccountClicked = { accountName ->
                    navController.navigate("transactions/$accountName")
                },
                onLogoutClicked = {
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                    }
                },
                onProfileClicked = { navController.navigate("profile") },
                onContactUsClicked = { navController.navigate("contact") },
                onSendMoneyClicked = { navController.navigate("send_money") }
            )
        }
        composable(
            "transactions/{accountName}",
            arguments = listOf(navArgument("accountName") { type = NavType.StringType })
        ) { backStackEntry ->
            val accountName = backStackEntry.arguments?.getString("accountName") ?: ""
            val account = viewModel.accounts.value.find { it.accountName == accountName }!!
            TransactionScreen(
                account = account,
                onNavigateToTransfer = { navController.navigate("transfer") },
                onNavigateToStatements = { navController.navigate("statements/$accountName") },
                onPayBill = { viewModel.payCreditCardBill() },
                onBack = { navController.popBackStack() },
                errorMessage = viewModel.errorMessage.value,
                onClearErrorMessage = { viewModel.clearErrorMessage() }
            )
        }
        composable("transfer") {
            TransferScreen(
                accounts = accounts,
                onTransfer = { from, to, amount ->
                    val success = viewModel.transfer(from, to, amount)
                    if (success) {
                        navController.popBackStack()
                    }
                    success
                },
                onBack = { navController.popBackStack() },
                errorMessage = viewModel.errorMessage.value,
                onClearErrorMessage = { viewModel.clearErrorMessage() }
            )
        }
        composable(
            "statements/{accountName}",
            arguments = listOf(navArgument("accountName") { type = NavType.StringType })
        ) { backStackEntry ->
            StatementsScreen(
                accountName = backStackEntry.arguments?.getString("accountName") ?: "",
                onBack = { navController.popBackStack() }
            )
        }
        composable("profile") {
            ProfileScreen(user = user, onUpdate = { navController.popBackStack() }, onBack = { navController.popBackStack() })
        }
        composable("contact") {
            ContactUsScreen(onBack = { navController.popBackStack() })
        }
        composable("send_money") {
            SendMoneyScreen(
                accounts = accounts,
                onSendMoney = { from, to, amount, isRecurring ->
                    val success = viewModel.sendMoney(from, to, amount, isRecurring)
                    if (success) {
                        navController.popBackStack()
                    }
                    success
                },
                onBack = { navController.popBackStack() },
                errorMessage = viewModel.errorMessage.value,
                onClearErrorMessage = { viewModel.clearErrorMessage() }
            )
        }
    }
}
