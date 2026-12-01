package com.example.financeapp.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

internal sealed interface HistoryState {
    data object Loading : HistoryState

    data class Ready(
        val transactions: List<Transaction>,
        val balance: Long,
    ) : HistoryState

    data object LoadFailed : HistoryState
}

internal sealed interface HistoryIntent {
    data object Retry : HistoryIntent
}

internal class HistoryViewModel(
    private val repository: TransactionRepository,
) : ViewModel() {

    private val mutableState = MutableStateFlow<HistoryState>(HistoryState.Loading)
    val state = mutableState.asStateFlow()

    private var historyJob: Job? = null

    init {
        observeHistory()
    }

    fun onIntent(intent: HistoryIntent) {
        when (intent) {
            HistoryIntent.Retry -> observeHistory()
        }
    }

    private fun observeHistory() {
        historyJob?.cancel()
        mutableState.value = HistoryState.Loading

        historyJob = viewModelScope.launch {
            repository.observeTransactions()
                .catch {
                    mutableState.value = HistoryState.LoadFailed
                }
                .collect { transactions ->
                    val balance = transactions.sumOf(Transaction::signedAmount)
                    mutableState.value = HistoryState.Ready(transactions, balance)
                }
        }
    }
}
