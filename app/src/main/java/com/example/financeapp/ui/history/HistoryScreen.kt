package com.example.financeapp.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.financeapp.R
import com.example.financeapp.domain.TransactionType

@Composable
@Suppress("FunctionNaming")
internal fun HistoryScreen(state: HistoryState, onIntent: (HistoryIntent) -> Unit, onAdd: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.transaction_history),
            style = MaterialTheme.typography.headlineMedium,
        )

        when (state) {
            is HistoryState.Loading -> CircularProgressIndicator()

            is HistoryState.LoadFailed -> {
                Text(stringResource(R.string.transaction_database_error))
                Button(onClick = { onIntent(HistoryIntent.Retry) }) {
                    Text(stringResource(R.string.mvi_retry))
                }
            }

            is HistoryState.Ready -> HistoryContent(state, onAdd)
        }
    }
}

@Composable
@Suppress("FunctionNaming")
private fun HistoryContent(state: HistoryState.Ready, onAdd: () -> Unit) {
    Text(
        text = stringResource(R.string.mvi_balance, state.balance),
        style = MaterialTheme.typography.headlineSmall,
    )

    Button(
        onClick = onAdd,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(stringResource(R.string.mvi_add))
    }

    if (state.transactions.isEmpty()) {
        Text(stringResource(R.string.mvi_empty_history))
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(state.transactions, key = { it.id }) { transaction ->
                val format = when (transaction.type) {
                    TransactionType.INCOME -> R.string.transaction_history_income
                    TransactionType.EXPENSE -> R.string.transaction_history_expense
                }

                Text(
                    text = stringResource(format, transaction.description, transaction.amount),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
    }
}
