package com.example.financeapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.financeapp.data.RoomTransactionRepository
import com.example.financeapp.data.TransactionDatabase
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FinanceAppUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun emptyHistoryAndBackWithoutSaving() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = Room.inMemoryDatabaseBuilder(
            context,
            TransactionDatabase::class.java,
        ).build()

        val repository = RoomTransactionRepository(database.transactionDao())

        try {
            composeRule.setContent {
                FinanceAppTheme {
                    FinanceApp(repository)
                }
            }

            val emptyHistory = context.getString(R.string.mvi_empty_history)
            val balance = context.getString(R.string.mvi_balance, 0L)
            val add = context.getString(R.string.mvi_add)

            composeRule.waitUntil(timeoutMillis = 15_000L) {
                composeRule.onAllNodesWithText(emptyHistory).fetchSemanticsNodes().isNotEmpty()
            }

            composeRule.onNodeWithText(emptyHistory).assertIsDisplayed()
            composeRule.onNodeWithText(balance).assertIsDisplayed()
            composeRule.onNodeWithText(add).performClick()

            composeRule.onNodeWithText(
                context.getString(R.string.mvi_editor_title),
            ).assertIsDisplayed()

            composeRule.onNodeWithText(
                context.getString(R.string.settings_back),
            ).performClick()

            composeRule.waitUntil(timeoutMillis = 15_000L) {
                composeRule.onAllNodesWithText(emptyHistory).fetchSemanticsNodes().isNotEmpty()
            }

            composeRule.onNodeWithText(emptyHistory).assertIsDisplayed()
            composeRule.onNodeWithText(balance).assertIsDisplayed()
        } finally {
            database.close()
        }
    }
}
