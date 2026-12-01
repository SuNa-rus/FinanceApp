package com.example.financeapp

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.financeapp.domain.TransactionRepository
import com.example.financeapp.ui.editor.EditorScreen
import com.example.financeapp.ui.editor.EditorStatus
import com.example.financeapp.ui.editor.EditorViewModel
import com.example.financeapp.ui.history.HistoryScreen
import com.example.financeapp.ui.history.HistoryViewModel

private const val HISTORY_ROUTE = "history"
private const val EDITOR_ROUTE = "editor"

@Composable
@Suppress("FunctionNaming")
internal fun FinanceApp(repository: TransactionRepository) {
    val navController = rememberNavController()
    val factory = remember(repository) {
        viewModelFactory {
            initializer { HistoryViewModel(repository) }
            initializer { EditorViewModel(repository) }
        }
    }

    NavHost(
        navController = navController,
        startDestination = HISTORY_ROUTE,
    ) {
        composable(HISTORY_ROUTE) {
            val model: HistoryViewModel = viewModel(factory = factory)
            val state by model.state.collectAsStateWithLifecycle()

            HistoryScreen(
                state = state,
                onIntent = model::onIntent,
                onAdd = {
                    navController.navigate(EDITOR_ROUTE) {
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(EDITOR_ROUTE) {
            val model: EditorViewModel = viewModel(factory = factory)
            EditorRoute(
                model = model,
                onBack = { navController.popBackStack() },
            )
        }
    }
}

@Composable
@Suppress("FunctionNaming")
private fun EditorRoute(model: EditorViewModel, onBack: () -> Unit) {
    val state by model.state.collectAsStateWithLifecycle()

    BackHandler(enabled = state.status == EditorStatus.SAVING) {}

    LaunchedEffect(state.status) {
        if (state.status == EditorStatus.SAVED) {
            onBack()
        }
    }

    EditorScreen(
        state = state,
        onIntent = model::onIntent,
        onBack = onBack,
    )
}
