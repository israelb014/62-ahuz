package com.ibfix.sixtytwo

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.ibfix.sixtytwo.notify.Notifier
import com.ibfix.sixtytwo.ui.AppRoot
import com.ibfix.sixtytwo.ui.MainVm
import com.ibfix.sixtytwo.ui.SixtyTwoTheme
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val vm: MainVm by viewModels()

    /** הממשק תמיד בעברית ומימין לשמאל, בלי קשר לשפת המכשיר */
    override fun attachBaseContext(newBase: Context) {
        val he = Locale.forLanguageTag("he")
        Locale.setDefault(he)
        val cfg = Configuration(newBase.resources.configuration)
        cfg.setLocale(he)
        cfg.setLayoutDirection(he)
        super.attachBaseContext(newBase.createConfigurationContext(cfg))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) handle(intent)
        setContent {
            SixtyTwoTheme { AppRoot(vm) }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handle(intent)
    }

    override fun onStart() {
        super.onStart()
        vm.onAppOpen(installDate())
    }

    private fun installDate(): java.time.LocalDate {
        val t = runCatching { packageManager.getPackageInfo(packageName, 0).firstInstallTime }.getOrNull()
            ?: System.currentTimeMillis()
        return com.ibfix.sixtytwo.data.Repo.date(t)
    }

    override fun onResume() {
        super.onResume()
        vm.onResume()
    }

    private fun handle(intent: Intent?) {
        if (intent == null) return
        if (intent.getStringExtra(Notifier.EXTRA_OPEN) == Notifier.OPEN_BACKUP) {
            intent.removeExtra(Notifier.EXTRA_OPEN)
            vm.requestBackup()
        }
        if (intent.getStringExtra(Notifier.EXTRA_OPEN) == Notifier.OPEN_TODAY) {
            intent.removeExtra(Notifier.EXTRA_OPEN)
            vm.goHome()
            vm.askAboutDay(java.time.LocalDate.now())
        }
        if (intent.getBooleanExtra(EXTRA_CONFIRM_EXTRA, false)) {
            intent.removeExtra(EXTRA_CONFIRM_EXTRA)
            vm.goHome()
            vm.clockIn(confirmed = false)
        }
    }

    companion object {
        const val EXTRA_CONFIRM_EXTRA = "confirm_extra"
    }
}
