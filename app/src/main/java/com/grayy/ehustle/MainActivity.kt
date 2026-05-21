package com.grayy.ehustle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.navigation.compose.rememberNavController
import com.grayy.ehustle.navigation.AppNavigation
import com.grayy.ehustle.ui.theme.EHustleTheme
import com.grayy.ehustle.viewmodel.AuthViewModel
import com.grayy.ehustle.viewmodel.ProfileViewModel
import com.grayy.ehustle.viewmodel.TransactionViewModel
import kotlin.getValue

class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels()
    private val transactionViewModel: TransactionViewModel by viewModels()

    private val profileViewModel:
            ProfileViewModel
            by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EHustleTheme {
                val navController = rememberNavController()
                AppNavigation(
                    navController = navController,
                    authViewModel = authViewModel,
                    transactionViewModel = transactionViewModel,
                    profileViewModel = profileViewModel
                )
            }
        }
    }
}
