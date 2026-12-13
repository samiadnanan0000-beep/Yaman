package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.curriculum.ArabicExtendedCurriculum
import com.example.data.local.BustanDatabase
import com.example.data.local.SettingsRepository
import com.example.data.repository.BackupManager
import com.example.data.repository.BackupValidationResult
import com.example.data.repository.ProgressRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BustanDatabaseAndBackupTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun repository_zero_punishment_and_backup_round_trip() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, BustanDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val settingsRepo = SettingsRepository(context)
        val repo = ProgressRepository(
            dao = db.bustanDao(),
            settingsRepo = settingsRepo,
            roomDecorCatalog = ArabicExtendedCurriculum.roomDecorCatalog,
            badgesCatalog = ArabicExtendedCurriculum.badgesCatalog
        )
        val backupMgr = BackupManager(db.bustanDao(), settingsRepo)

        // Earn 3 stars on Alif, then later attempt with 1 star -> must stay 3 (zero punishment)
        repo.recordLearningActivity("alif", "LETTER", 1, 3, 0.95f, true)
        repo.recordLearningActivity("alif", "LETTER", 1, 1, 0.40f, false)
        assertEquals(3, repo.totalStarsFlow.first())

        // Purchase a 3-star lamp for Furfur's room
        val lamp = ArabicExtendedCurriculum.roomDecorCatalog.first()
        assertTrue(repo.purchaseOrToggleRoomItem(lamp))
        assertEquals(0, repo.availableStarsFlow.first())

        // Export & verify SHA-256 integrity
        val json = backupMgr.exportJson()
        val validResult = backupMgr.validateBackupJson(json)
        assertTrue(validResult is BackupValidationResult.Valid)
        val valid = validResult as BackupValidationResult.Valid
        assertEquals(3, valid.preview.totalStars)

        // Tamper with JSON -> must fail checksum
        val tampered = json.replace("\"stars\": 3", "\"stars\": 99")
        val invalidResult = backupMgr.validateBackupJson(tampered)
        assertTrue(invalidResult is BackupValidationResult.Invalid)

        // Wipe and restore
        repo.resetAllProgress()
        assertEquals(0, repo.totalStarsFlow.first())
        backupMgr.restoreVerifiedBackup(valid.preview.payload)
        assertEquals(3, repo.totalStarsFlow.first())

        db.close()
    }

    @Test
    fun cuj_home_to_letters_and_tracing_canvas() {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_grid")
            .performScrollToNode(hasTestTag("nav_letters_card"))
        composeTestRule.onNodeWithTag("nav_letters_card").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("letter_card_alif").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("open_trace_letter_button")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("smart_tracing_canvas").assertIsDisplayed()
    }

    @Test
    fun cuj_parent_portal_gate_unlocks_and_shows_backup() {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("parent_portal_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("parent_gate_input").performTextInput("28")
        composeTestRule.onNodeWithTag("parent_gate_unlock_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("parents_portal_list")
            .performScrollToNode(hasTestTag("export_backup_btn"))
        composeTestRule.onNodeWithTag("export_backup_btn").assertIsDisplayed()
    }
}
