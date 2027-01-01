package com.noop.ui

import android.app.Application
import android.net.Uri
import android.text.format.DateUtils
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.noop.R
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class, qualifiers = "de")
class BackupPreviewLocalizationTest {
    @get:Rule val compose = createComposeRule()

    @Test fun selectedFilePreviewUsesLocalizedLabel() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        assertEquals(
            "Historische Datensätze aus der ausgewählten Datei prüfen, ohne aktuelle Daten zu ändern.",
            context.getString(R.string.backup_merge_preview_body,
                context.getString(R.string.backup_merge_selected_file)),
        )
    }

    @Test fun datedSnapshotSelectionUsesLocalizedLabelAndPreservesUri() {
        val snapshot = BackupSync.SnapshotDoc("backup.noopbak",
            Uri.parse("content://synthetic/backup/1"), System.currentTimeMillis() - 86_400_000L)
        val whenLabel = DateUtils.getRelativeTimeSpanString(snapshot.timeMs).toString()
        val selections = mutableListOf<Pair<String, Uri>>()
        compose.setContent {
            BackupSnapshotPickerBody(listOf(snapshot)) { label, uri -> selections.add(label to uri) }
        }
        compose.onNodeWithText(whenLabel).performClick()
        compose.runOnIdle {
            assertEquals(listOf("der Sicherung von $whenLabel" to snapshot.uri), selections)
            val context = ApplicationProvider.getApplicationContext<Application>()
            assertEquals(
                "Historische Datensätze aus der Sicherung von $whenLabel prüfen, ohne aktuelle Daten zu ändern.",
                context.getString(R.string.backup_merge_preview_body, selections.single().first),
            )
        }
    }
}
