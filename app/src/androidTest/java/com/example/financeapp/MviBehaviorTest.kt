package com.example.financeapp

import androidx.lifecycle.viewModelScope
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionRepository
import com.example.financeapp.domain.TransactionType
import com.example.financeapp.ui.editor.EditorIntent
import com.example.financeapp.ui.editor.EditorStatus
import com.example.financeapp.ui.editor.EditorViewModel
import com.example.financeapp.ui.history.HistoryIntent
import com.example.financeapp.ui.history.HistoryState
import com.example.financeapp.ui.history.HistoryViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MviBehaviorTest {

    private class FakeRepository : TransactionRepository {
        val transactions = MutableStateFlow<List<Transaction>>(emptyList())
        val saveGate = CompletableDeferred<Unit>()

        var failNextRead = false
        var failNextSave = false
        var saveCount = 0

        override fun observeTransactions(): Flow<List<Transaction>> = flow {
            if (failNextRead) {
                failNextRead = false
                error("Read failed")
            }
            emitAll(transactions)
        }

        override suspend fun add(transaction: Transaction) {
            saveCount++

            if (failNextSave) {
                failNextSave = false
                error("Save failed")
            }

            saveGate.await()

            transactions.value = listOf(transaction.copy(id = 1L)) + transactions.value
        }
    }

    @Test
    fun editorValidatesInputAndPreventsDuplicateSave() {
        runBlocking {
            withTimeout(10_000L) {
                withContext(Dispatchers.Main) {
                    val repository = FakeRepository()
                    val model = EditorViewModel(repository)

                    try {
                        model.onIntent(EditorIntent.AmountChanged("0"))
                        model.onIntent(EditorIntent.DescriptionChanged("Lunch"))
                        model.onIntent(EditorIntent.Save)

                        assertTrue(model.state.value.amountError)
                        assertEquals("0", model.state.value.amount)
                        assertEquals(0, repository.saveCount)

                        model.onIntent(EditorIntent.AmountChanged("2147483648"))
                        model.onIntent(EditorIntent.Save)

                        assertTrue(model.state.value.amountError)
                        assertEquals(0, repository.saveCount)

                        model.onIntent(EditorIntent.AmountChanged(""))
                        assertEquals("", model.state.value.amount)

                        model.onIntent(EditorIntent.AmountChanged("250"))
                        model.onIntent(EditorIntent.DescriptionChanged("   "))
                        model.onIntent(EditorIntent.Save)

                        assertTrue(model.state.value.descriptionError)
                        assertEquals(0, repository.saveCount)

                        model.onIntent(EditorIntent.DescriptionChanged(" Lunch "))
                        model.onIntent(EditorIntent.Save)
                        model.onIntent(EditorIntent.Save)

                        assertEquals(EditorStatus.SAVING, model.state.value.status)

                        repository.saveGate.complete(Unit)

                        model.state.first { it.status == EditorStatus.SAVED }

                        assertEquals(1, repository.saveCount)
                        assertEquals(1, repository.transactions.value.size)
                        assertEquals("Lunch", repository.transactions.value.first().description)
                        assertEquals(-250L, repository.transactions.value.first().signedAmount)
                    } finally {
                        model.viewModelScope.cancel()
                    }
                }
            }
        }
    }

    @Test
    fun editorCanRetryAfterSaveFailure() {
        runBlocking {
            withTimeout(10_000L) {
                withContext(Dispatchers.Main) {
                    val repository = FakeRepository()
                    repository.failNextSave = true

                    val model = EditorViewModel(repository)

                    try {
                        model.onIntent(EditorIntent.AmountChanged("1000"))
                        model.onIntent(EditorIntent.DescriptionChanged("Income"))
                        model.onIntent(EditorIntent.TypeChanged(TransactionType.INCOME))
                        model.onIntent(EditorIntent.Save)

                        model.state.first { it.status == EditorStatus.SAVE_FAILED }

                        assertEquals("1000", model.state.value.amount)
                        assertEquals("Income", model.state.value.description)
                        assertTrue(repository.transactions.value.isEmpty())

                        repository.saveGate.complete(Unit)
                        model.onIntent(EditorIntent.Save)

                        model.state.first { it.status == EditorStatus.SAVED }

                        assertEquals(2, repository.saveCount)
                        assertEquals(1, repository.transactions.value.size)
                        assertEquals(1000L, repository.transactions.value.first().signedAmount)
                    } finally {
                        model.viewModelScope.cancel()
                    }
                }
            }
        }
    }

    @Test
    fun historyCanRetryAndObserveBalance() {
        runBlocking {
            withTimeout(10_000L) {
                withContext(Dispatchers.Main) {
                    val repository = FakeRepository()
                    repository.failNextRead = true

                    val model = HistoryViewModel(repository)

                    try {
                        model.state.first { it == HistoryState.LoadFailed }

                        model.onIntent(HistoryIntent.Retry)

                        val empty = model.state.first {
                            it is HistoryState.Ready
                        } as HistoryState.Ready

                        assertEquals(0L, empty.balance)
                        assertTrue(empty.transactions.isEmpty())

                        repository.transactions.value = listOf(
                            Transaction(
                                id = 2L,
                                amount = 250,
                                type = TransactionType.EXPENSE,
                                description = "Lunch",
                            ),
                            Transaction(
                                id = 1L,
                                amount = 1000,
                                type = TransactionType.INCOME,
                                description = "Income",
                            ),
                        )

                        val ready = model.state.first {
                            it is HistoryState.Ready && it.transactions.size == 2
                        } as HistoryState.Ready

                        assertEquals(750L, ready.balance)
                        assertEquals(2L, ready.transactions.first().id)
                    } finally {
                        model.viewModelScope.cancel()
                    }
                }
            }
        }
    }
}
