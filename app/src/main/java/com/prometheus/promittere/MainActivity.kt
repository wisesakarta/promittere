package com.prometheus.promittere

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.prometheus.promittere.ui.screens.LedgerScreen
import com.prometheus.promittere.ui.screens.TaskInspectorScreen
import com.prometheus.promittere.ui.theme.PromittereTheme
import com.prometheus.promittere.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val app = application as PromittereApplication
        val viewModelFactory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MainViewModel(
                    taskDao = app.database.taskDao(),
                    dailyCompletionDao = app.database.dailyCompletionDao(),
                    taskEventDao = app.database.taskEventDao(),
                    initialParentCompletionPolicy = app.getSavedParentCompletionPolicy(),
                    onParentCompletionPolicyChanged = { policy -> app.saveParentCompletionPolicy(policy) }
                ) as T
            }
        }

        setContent {
            PromittereTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    NavHost(navController = navController, startDestination = "ledger") {
                        composable("ledger") {
                            LedgerScreen(
                                navController = navController,
                                factory = viewModelFactory
                            )
                        }
                        composable("inspector/{taskId}") { backStackEntry ->
                            val taskId = backStackEntry.arguments?.getString("taskId")
                            TaskInspectorScreen(
                                navController = navController,
                                factory = viewModelFactory,
                                taskId = taskId
                            )
                        }
                    }
                }
            }
        }
    }
}
