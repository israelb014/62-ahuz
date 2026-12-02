package com.ibfix.sixtytwo.ui

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ibfix.sixtytwo.BuildConfig
import com.ibfix.sixtytwo.Sync
import com.ibfix.sixtytwo.data.Repo
import com.ibfix.sixtytwo.domain.AppSettings
import com.ibfix.sixtytwo.domain.Backup
import com.ibfix.sixtytwo.domain.DayType
import com.ibfix.sixtytwo.domain.MissedDays
import com.ibfix.sixtytwo.domain.Shift
import com.ibfix.sixtytwo.update.UpdateInfo
import com.ibfix.sixtytwo.update.Updater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

sealed interface Screen {
    data object Home : Screen
    data object More : Screen
    data object Settings : Screen
    data class Report(val ym: YearMonth) : Screen
    data object History : Screen
    data object Export : Screen
    data object About : Screen
    data object Help : Screen
}

data class Undo(val token: Long, val message: String, val action: suspend () -> Unit)

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data object UpToDate : UpdateState
    data object Failed : UpdateState
    data class Available(val info: UpdateInfo) : UpdateState
    data class Downloading(val info: UpdateInfo, val progress: Float) : UpdateState
}

class MainVm(app: Application) : AndroidViewModel(app) {
    val repo = Repo.get(app)
    val settings: StateFlow<AppSettings> = repo.settings.flow
    val shifts: StateFlow<List<Shift>?> = repo.shifts.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val marks: StateFlow<Map<LocalDate, DayType>> = repo.marks.stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())
    val now = MutableStateFlow(System.currentTimeMillis())
    val undo = MutableStateFlow<Undo?>(null)
    val askExtra = MutableStateFlow(false)
    val backupRequest = MutableStateFlow(0)
    val message = MutableStateFlow<String?>(null)
    val update = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val showUpdateDialog = MutableStateFlow(false)
    val stack = mutableStateListOf<Screen>(Screen.Home)
    /** ימים שלא נרשמו ושעליהם האפליקציה שואלת בפתיחה הזו */
    val missedQueue = MutableStateFlow<List<LocalDate>>(emptyList())
    private var checkedUpdate = false

    init {
        viewModelScope.launch(Dispatchers.Default) {
            while (true) {
                delay(5_000)
                now.value = System.currentTimeMillis()
            }
        }
    }

    val today: LocalDate get() = Repo.date(now.value)

    fun onResume() {
        now.value = System.currentTimeMillis()
        viewModelScope.launch(Dispatchers.IO) { Sync.refresh(getApplication()) }
        if (!checkedUpdate && !BuildConfig.DEBUG && settings.value.setupDone) {
            checkedUpdate = true
            viewModelScope.launch {
                runCatching { Updater.check() }.getOrNull()?.let {
                    update.value = UpdateState.Available(it)
                    showUpdateDialog.value = true
                }
            }
        }
    }

    // ---------- ימים שלא נרשמו ----------
    /** בכל פתיחה של האפליקציה: עד 3 ימי עבודה שעברו בלי רישום, מיום ההתקנה */
    fun onAppOpen(installDate: LocalDate) {
        if (!settings.value.setupDone) return
        viewModelScope.launch {
            val pending = MissedDays.pending(
                Repo.date(System.currentTimeMillis()), installDate, settings.value, repo.allShifts(), repo.allMarks(),
            )
            missedQueue.value = (missedQueue.value + pending).distinct()
        }
    }

    /** מההתראה של 20:00: לשאול על היום */
    fun askAboutDay(date: LocalDate) {
        missedQueue.value = (listOf(date) + missedQueue.value).distinct()
    }

    fun answerMissed(date: LocalDate, type: DayType) {
        missedQueue.value = missedQueue.value - date
        if (type != DayType.WORK) setDayType(date, type)
    }

    fun answerMissedWorked(date: LocalDate, start: Long, end: Long) {
        missedQueue.value = missedQueue.value - date
        addShift(date, start, end)
    }

    fun missedLater() { missedQueue.value = emptyList() }

    fun helpHintSeen() = mutate { repo.updateSettings { it.copy(helpHintShown = true) } }

    // ---------- ניווט ----------
    fun go(s: Screen) { stack.add(s) }
    fun back(): Boolean {
        if (stack.size <= 1) return false
        stack.removeAt(stack.lastIndex)
        return true
    }
    fun goHome() { while (stack.size > 1) stack.removeAt(stack.lastIndex) }

    private fun mutate(block: suspend () -> Unit) {
        viewModelScope.launch {
            block()
            now.value = System.currentTimeMillis()
            Sync.refresh(getApplication())
        }
    }

    private fun offerUndo(message: String, action: suspend () -> Unit) {
        undo.value = Undo(System.nanoTime(), message, action)
    }

    fun runUndo() {
        val u = undo.value ?: return
        undo.value = null
        mutate { u.action() }
    }

    fun clearUndo(token: Long) {
        if (undo.value?.token == token) undo.value = null
    }

    // ---------- כניסה ויציאה ----------
    fun clockIn(confirmed: Boolean) = mutate {
        when (val r = repo.clockIn(System.currentTimeMillis(), confirmed)) {
            is Repo.InResult.Opened -> offerUndo("נרשמה כניסה") { repo.deleteShift(r.id) }
            Repo.InResult.NeedsConfirm -> askExtra.value = true
            else -> Unit
        }
    }

    fun clockOut() = mutate {
        val s = repo.clockOut(System.currentTimeMillis()) ?: return@mutate
        offerUndo("נרשמה יציאה") { repo.reopen(s.id) }
    }

    fun updateShift(id: Long, start: Long, end: Long?) = mutate { repo.updateShift(id, start, end) }
    fun addShift(date: LocalDate, start: Long, end: Long?) = mutate { repo.addShift(date, start, end) }
    fun deleteShift(id: Long) = mutate { repo.deleteShift(id) }
    fun setDayType(date: LocalDate, type: DayType) = mutate { repo.setDayType(date, type) }
    fun deleteDay(date: LocalDate) = mutate { repo.deleteDay(date) }

    fun saveSettings(f: (AppSettings) -> AppSettings) = mutate { repo.updateSettings(f) }

    // ---------- גיבוי ----------
    fun requestBackup() {
        goHome()
        go(Screen.Settings)
        backupRequest.value++
    }

    suspend fun backupJson(): String = repo.exportJson(System.currentTimeMillis())

    fun backupDone() = mutate {
        repo.updateSettings { it.copy(lastBackupMillis = System.currentTimeMillis()) }
        message.value = "הגיבוי נשמר"
    }

    fun restore(text: String) = mutate {
        try {
            repo.restore(Backup.decode(text))
            message.value = "הנתונים שוחזרו מהגיבוי"
        } catch (e: Exception) {
            message.value = e.message ?: "השחזור נכשל"
        }
    }

    // ---------- עדכונים ----------
    fun checkUpdate() {
        update.value = UpdateState.Checking
        viewModelScope.launch {
            update.value = try {
                Updater.check()?.let { UpdateState.Available(it) } ?: UpdateState.UpToDate
            } catch (e: Exception) {
                UpdateState.Failed
            }
        }
    }

    fun installUpdate(info: UpdateInfo) {
        val ctx = getApplication<Application>()
        if (!Updater.canInstall(ctx)) {
            Updater.openInstallPermission(ctx)
            return
        }
        update.value = UpdateState.Downloading(info, 0f)
        viewModelScope.launch {
            try {
                Updater.downloadAndInstall(ctx, info) { p -> update.value = UpdateState.Downloading(info, p) }
                update.value = UpdateState.Available(info)
            } catch (e: Exception) {
                update.value = UpdateState.Failed
            }
        }
    }

    val hasData: StateFlow<Boolean> = repo.shifts.map { it.isNotEmpty() }.stateIn(viewModelScope, SharingStarted.Eagerly, false)
}
