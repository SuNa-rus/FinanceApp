package com.example.financeapp.ui.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionRepository
import com.example.financeapp.domain.TransactionType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal enum class EditorStatus {
    IDLE,
    SAVING,
    SAVED,
    SAVE_FAILED,
}

internal data class EditorState(
    val amount: String = "",
    val description: String = "",
    val type: TransactionType = TransactionType.EXPENSE,
    val status: EditorStatus = EditorStatus.IDLE,
    val amountError: Boolean = false,
    val descriptionError: Boolean = false,
)

internal sealed interface EditorIntent {
    data class AmountChanged(val value: String) : EditorIntent
    data class DescriptionChanged(val value: String) : EditorIntent
    data class TypeChanged(val value: TransactionType) : EditorIntent
    data object Save : EditorIntent
}

internal class EditorViewModel(
    private val repository: TransactionRepository,
) : ViewModel() {
    private val mutableState = MutableStateFlow(EditorState())
    val state = mutableState.asStateFlow()

    fun onIntent(intent: EditorIntent) {
        val current = mutableState.value
        if (current.status == EditorStatus.SAVING || current.status == EditorStatus.SAVED) return

        when (intent) {
            is EditorIntent.AmountChanged -> {
                mutableState.value = current.copy(
                    amount = intent.value,
                    amountError = false,
                    status = EditorStatus.IDLE,
                )
            }

            is EditorIntent.DescriptionChanged -> {
                mutableState.value = current.copy(
                    description = intent.value,
                    descriptionError = false,
                    status = EditorStatus.IDLE,
                )
            }

            is EditorIntent.TypeChanged -> {
                mutableState.value = current.copy(
                    type = intent.value,
                    status = EditorStatus.IDLE,
                )
            }

            EditorIntent.Save -> save()
        }
    }

    private fun save() {
        val current = mutableState.value
        val amount = current.amount.trim().toIntOrNull()
        val description = current.description.trim()

        val amountError = amount == null || amount <= 0
        val descriptionError = description.isEmpty()

        if (amount == null || amountError || descriptionError) {
            mutableState.value = current.copy(
                amountError = amountError,
                descriptionError = descriptionError,
                status = EditorStatus.IDLE,
            )
            return
        }

        val transaction = Transaction(
            id = 0L,
            amount = amount,
            description = description,
            type = current.type,
        )

        mutableState.value = current.copy(
            status = EditorStatus.SAVING,
            amountError = false,
            descriptionError = false,
        )

        viewModelScope.launch {
            val result = runCatching {
                repository.add(transaction)
            }.onFailure {
                if (it is CancellationException) throw it
            }

            mutableState.value = mutableState.value.copy(
                status = if (result.isSuccess) EditorStatus.SAVED else EditorStatus.SAVE_FAILED,
            )
        }
    }
}
