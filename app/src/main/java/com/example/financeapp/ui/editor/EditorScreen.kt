package com.example.financeapp.ui.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.financeapp.R
import com.example.financeapp.domain.TransactionType

@Composable
@Suppress("FunctionNaming")
internal fun EditorScreen(state: EditorState, onIntent: (EditorIntent) -> Unit, onBack: () -> Unit) {
    val enabled = state.status != EditorStatus.SAVING && state.status != EditorStatus.SAVED

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.mvi_editor_title),
            style = MaterialTheme.typography.headlineMedium,
        )

        EditorTypeSelector(state.type, enabled, onIntent)
        EditorFields(state, enabled, onIntent)

        if (state.status == EditorStatus.SAVE_FAILED) {
            Text(
                text = stringResource(R.string.mvi_save_failed),
                color = MaterialTheme.colorScheme.error,
            )
        }

        Button(
            onClick = { onIntent(EditorIntent.Save) },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
        ) {
            val label = if (state.status == EditorStatus.SAVING) {
                R.string.mvi_saving
            } else {
                R.string.mvi_save
            }
            Text(stringResource(label))
        }

        TextButton(onClick = onBack, enabled = enabled) {
            Text(stringResource(R.string.settings_back))
        }
    }
}

@Composable
@Suppress("FunctionNaming")
private fun EditorTypeSelector(type: TransactionType, enabled: Boolean, onIntent: (EditorIntent) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = type == TransactionType.INCOME,
            onClick = { onIntent(EditorIntent.TypeChanged(TransactionType.INCOME)) },
            enabled = enabled,
            label = { Text(stringResource(R.string.transaction_income)) },
        )
        FilterChip(
            selected = type == TransactionType.EXPENSE,
            onClick = { onIntent(EditorIntent.TypeChanged(TransactionType.EXPENSE)) },
            enabled = enabled,
            label = { Text(stringResource(R.string.transaction_expense)) },
        )
    }
}

@Composable
@Suppress("FunctionNaming")
private fun EditorFields(state: EditorState, enabled: Boolean, onIntent: (EditorIntent) -> Unit) {
    OutlinedTextField(
        value = state.amount,
        onValueChange = { onIntent(EditorIntent.AmountChanged(it)) },
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        label = { Text(stringResource(R.string.transaction_amount)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        isError = state.amountError,
        supportingText = {
            if (state.amountError) {
                Text(stringResource(R.string.mvi_amount_error))
            }
        },
    )

    OutlinedTextField(
        value = state.description,
        onValueChange = { onIntent(EditorIntent.DescriptionChanged(it)) },
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        label = { Text(stringResource(R.string.transaction_description)) },
        singleLine = true,
        isError = state.descriptionError,
        supportingText = {
            if (state.descriptionError) {
                Text(stringResource(R.string.mvi_description_error))
            }
        },
    )
}
