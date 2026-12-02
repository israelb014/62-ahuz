package com.ibfix.sixtytwo

import android.Manifest
import android.os.Build
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.GrantPermissionRule
import com.ibfix.sixtytwo.data.AppDatabase
import com.ibfix.sixtytwo.domain.He
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runner.RunWith
import org.junit.runners.model.Statement
import java.time.YearMonth

/** בדיקת אמולטור קצרה: הקמה, כניסה, יציאה ופתיחת הדוח החודשי */
@RunWith(AndroidJUnit4::class)
class SmokeTest {

    private val cleanState = TestRule { base: Statement, _: Description ->
        object : Statement() {
            override fun evaluate() {
                val ctx = InstrumentationRegistry.getInstrumentation().targetContext
                ctx.getSharedPreferences("settings", 0).edit().clear().commit()
                runBlocking { AppDatabase.get(ctx).clearAllTables() }
                base.evaluate()
            }
        }
    }

    private val permission: TestRule =
        if (Build.VERSION.SDK_INT >= 33) GrantPermissionRule.grant(Manifest.permission.POST_NOTIFICATIONS)
        else TestRule { b, _ -> b }

    private val compose = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(cleanState).around(permission).around(compose)

    /** צילום מסך לתיקיית הפלט של ה-CI */
    private fun shot(name: String) {
        runCatching {
            compose.waitForIdle()
            Thread.sleep(1200)
            val inst = InstrumentationRegistry.getInstrumentation()
            val bmp = inst.uiAutomation.takeScreenshot() ?: return
            val dir = java.io.File(inst.targetContext.getExternalFilesDir(null), "shots").apply { mkdirs() }
            java.io.File(dir, "$name.png").outputStream().use { bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    @Test
    fun clockInClockOutAndOpenMonthlyReport() {
        shot("0-setup")
        compose.onNodeWithTag("setup_go").performScrollTo().performClick()

        compose.waitUntil(10_000) { compose.onAllNodes(hasTestTag("btn_in")).fetchSemanticsNodes().isNotEmpty() }
        // הבועה החד-פעמית "לא בטוחה מה לעשות?" נעלמת בלחיצה
        if (compose.onAllNodes(hasTestTag("help_hint")).fetchSemanticsNodes().isNotEmpty()) {
            shot("0b-hint")
            compose.onNodeWithTag("help_hint").performClick()
        }
        // צילום זמני של מסך העזרה לבדיקה חזותית
        compose.onNodeWithTag("nav_help").performClick()
        shot("0c-help")
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitUntil(10_000) { compose.onAllNodes(hasTestTag("btn_in")).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("נכנסתי").assertIsDisplayed()
        shot("1-idle")
        compose.onNodeWithTag("btn_in").performClick()

        compose.waitUntil(10_000) { compose.onAllNodes(hasText("נכנסת ב-", substring = true)).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("today_pct").assertIsDisplayed()
        shot("2-in-shift")
        compose.onNodeWithTag("btn_out").performClick()

        compose.waitUntil(10_000) { compose.onAllNodes(hasTestTag("done_pct")).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("סה\"כ").assertIsDisplayed()
        shot("3-done")

        compose.onNodeWithTag("nav_more").performClick()
        compose.waitUntil(10_000) { compose.onAllNodes(hasTestTag("tile_report")).fetchSemanticsNodes().isNotEmpty() }
        shot("4-more")
        compose.onNodeWithTag("tile_report").performClick()

        compose.waitUntil(10_000) { compose.onAllNodes(hasTestTag("month_title")).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("month_title").assertIsDisplayed()
        compose.onNodeWithText(He.monthTitle(YearMonth.now())).assertIsDisplayed()
        shot("5-report")
    }
}
