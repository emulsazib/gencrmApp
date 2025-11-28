package com.gencrm.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gencrm.android.navigation.NavGraph
import com.gencrm.android.navigation.Screen
import com.gencrm.android.ui.theme.GenCrmTheme
import com.gencrm.android.ui.viewmodel.AuthViewModel
import androidx.compose.runtime.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            GenCrmTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = androidx.compose.material3.MaterialTheme.colorScheme.background
                ) {
                    val authViewModel: AuthViewModel = viewModel()
                    val uiState by authViewModel.uiState.collectAsState()
                    
                    // Determine start destination based on auth state
                    val startDestination = if (uiState.isAuthenticated) {
                        Screen.Home.route
                    } else {
                        Screen.SignIn.route
                    }
                    
                    NavGraph(
                        startDestination = startDestination,
                        onLogout = {
                            // Navigation is handled in NavGraph
                        },
                        authViewModel = authViewModel
                    )
                }
            }
        }
    }
}

