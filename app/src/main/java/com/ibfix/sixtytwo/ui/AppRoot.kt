package com.ibfix.sixtytwo.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.ibfix.sixtytwo.domain.Backup
import com.ibfix.sixtytwo.domain.Calc
import com.ibfix.sixtytwo.domain.MissedDays
import com.ibfix.sixtytwo.ui.screens.AboutScreen
import com.ibfix.sixtytwo.ui.screens.HelpHint
import com.ibfix.sixtytwo.ui.screens.HelpScreen
import com.ibfix.sixtytwo.ui.screens.MissedDayDialog
import java.time.YearMonth
import com.ibfix.sixtytwo.ui.screens.ExportScreen
import com.ibfix.sixtytwo.ui.screens.HistoryScreen
import com.ibfix.sixtytwo.ui.screens.HomeScreen
import com.ibfix.sixtytwo.ui.screens.MoreScreen
import com.ibfix.sixtytwo.ui.screens.ReportScreen
import com.ibfix.sixtytwo.ui.screens.SettingsScreen
import com.ibfix.sixtytwo.ui.screens.SetupScreen
import com.ibfix.sixtytwo.ui.screens.UpdateDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

@Composable
fun AppRoot(vm: MainVm) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings by vm.settings.collectAsState()

    val notifPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    val saveBackup = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) scope.launch {
            val ok = runCatching {
                val json = vm.backupJson()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri, "wt")!!.use { it.write(json.toByteArray()) }
                }
            }.isSuccess
            if (ok) vm.backupDone() else vm.message.value = "שמירת הגיבוי נכשלה"
        }
    }
    var pendingRestore by remember { mutableStateOf<String?>(null) }
    val openBackup = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            val text = runCatching {
                withContext(Dispatchers.IO) { context.contentResolver.openInputStream(uri)!!.use { it.readBytes().decodeToString() } }
            }.getOrNull()
            if (text == null) vm.message.value = "לא הצלחתי לקרוא את הקובץ" else pendingRestore = text
        }
    }
    val doBackup = { saveBackup.launch(Backup.fileName(LocalDate.now())) }
    val doRestore = { openBackup.launch(arrayOf("application/json", "application/octet-stream", "text/plain", "*/*")) }

    val backupRequest by vm.backupRequest.collectAsState()
    LaunchedEffect(backupRequest) { if (backupRequest > 0) doBackup() }

    Box(Modifier.fillMaxSize().background(C.Bg).safeDrawingPadding()) {
        if (!settings.setupDone) {
            SetupScreen(vm) {
                if (Build.VERSION.SDK_INT >= 33) notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            BackHandler(enabled = vm.stack.size > 1) { vm.back() }
            val screen = vm.stack.last()
            AnimatedContent(
                targetState = screen,
                transitionSpec = {
                    (fadeIn(tween(220)) + slideInHorizontally(tween(260)) { -it / 12 }) togetherWith fadeOut(tween(160))
                },
                label = "nav",
            ) { s ->
                when (s) {
                    Screen.Home -> HomeScreen(vm)
                    Screen.More -> MoreScreen(vm)
                    Screen.Settings -> SettingsScreen(vm, doBackup, doRestore)
                    is Screen.Report -> ReportScreen(vm, s.ym)
                    Screen.History -> HistoryScreen(vm)
                    Screen.Export -> ExportScreen(vm)
                    Screen.About -> AboutScreen(vm)
                    Screen.Help -> HelpScreen(vm)
                }
            }
            if (screen == Screen.Home && !settings.helpHintShown) HelpHint { vm.helpHintSeen() }

            // ימים שלא נרשמו: רק אחרי שאין משמרת שנשכחה פתוחה
            val queue by vm.missedQueue.collectAsState()
            val shifts by vm.shifts.collectAsState()
            val marks by vm.marks.collectAsState()
            val all = shifts
            if (all != null && Calc.forgottenShift(all, vm.today) == null) {
                val day = queue.firstOrNull { MissedDays.isUnrecorded(it, all, marks) }
                if (day != null) {
                    MissedDayDialog(vm, day, Calc.dailyTargetMillis(YearMonth.from(day), settings))
                }
            }
        }
        MessageBar(vm)
        UpdateDialog(vm)
        pendingRestore?.let { text ->
            ConfirmDialog(
                title = "לשחזר מהגיבוי?",
                text = "זה יחליף את כל הנתונים הקיימים",
                confirm = "שחזרי",
                danger = true,
                onDismiss = { pendingRestore = null },
                onConfirm = { pendingRestore = null; vm.restore(text) },
            )
        }
    }
}
