package com.ruko.app

import android.app.NotificationManager
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.ruko.app.core.Installed
import com.ruko.app.core.Rules
import com.ruko.app.core.Strings
import com.ruko.app.core.TargetApp
import com.ruko.app.data.CrashLog
import com.ruko.app.data.DetectionReport
import com.ruko.app.data.InstalledApps
import com.ruko.app.data.Store
import com.ruko.app.service.ServiceState
import com.ruko.app.ui.DetectionScreen
import com.ruko.app.ui.HomeScreen
import com.ruko.app.ui.PauseFlow
import com.ruko.app.ui.RukoTheme
import com.ruko.app.ui.RulesScreen
import com.ruko.app.ui.SetupScreen

private enum class Page { HOME, RULES, DETECTION, DEMO }

class MainActivity : ComponentActivity() {

    /** Goes up every time the app comes back to the front, so permissions and numbers are read again. */
    private var resumes by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        val bars = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        super.onCreate(savedInstanceState)
        val store = Store(this)
        setContent { RukoTheme { RukoApp(store, resumes) } }
    }

    override fun onResume() {
        super.onResume()
        resumes++
    }
}

@Composable
private fun RukoApp(store: Store, resumes: Int) {
    val context = LocalContext.current
    var page by rememberSaveable { mutableStateOf(Page.HOME) }
    var language by remember { mutableStateOf(store.language) }
    var settings by remember { mutableStateOf(store.settings()) }
    var setupDone by remember { mutableStateOf(store.setupDone) }
    var blocked by remember { mutableStateOf(TargetApp.entries.associateWith { store.isBlocked(it) }) }
    val strings = Strings.of(language)

    // Read again each time the app comes to the front, so an app installed or removed meanwhile shows up.
    val installed = remember(resumes) { InstalledApps.read(context) }
    val accessibilityOn = remember(resumes) { isServiceEnabled(context) }
    val overlayAllowed = remember(resumes) { Settings.canDrawOverlays(context) }
    val batteryOk = remember(resumes) {
        context.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(context.packageName)
    }
    val notificationsOk = remember(resumes) {
        context.getSystemService(NotificationManager::class.java).areNotificationsEnabled()
    }
    var detectionOn by remember { mutableStateOf(store.detectionReport) }
    var extraIds by remember { mutableStateOf(TargetApp.entries.associateWith { store.extraIds(it) }) }
    var report by remember(resumes, page) { mutableStateOf(DetectionReport.read(context)) }
    val stats = remember(resumes) { store.today() }
    val lastReason = remember(resumes) { store.lastReason }
    var errorLog by remember(resumes) { mutableStateOf(CrashLog.read(context)) }

    val onLanguage = { choice: com.ruko.app.core.Language ->
        store.language = choice
        language = choice
    }

    if (!setupDone || !accessibilityOn || !overlayAllowed || !notificationsOk) {
        SetupScreen(
            strings = strings,
            language = language,
            onLanguage = onLanguage,
            accessibilityOn = accessibilityOn,
            overlayAllowed = overlayAllowed,
            onOpenAccessibility = { context.open(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
            onOpenAppInfo = {
                context.open(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, context.packageUri()))
            },
            onOpenOverlay = {
                context.open(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, context.packageUri()))
            },
            onStart = {
                store.setupDone = true
                setupDone = true
            },
            batteryOk = batteryOk,
            notificationsOk = notificationsOk,
            onOpenNotifications = {
                context.openOrAppInfo(
                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                )
            },
            onRequestBattery = {
                context.openOrAppInfo(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, context.packageUri()))
            },
            // These two screens belong to Xiaomi (MIUI / HyperOS). Other phones get App info instead.
            onOpenAutostart = {
                context.openOrAppInfo(
                    Intent().setComponent(
                        ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity")
                    )
                )
            },
            onOpenBatterySaver = {
                context.openOrAppInfo(
                    Intent()
                        .setComponent(ComponentName("com.miui.powerkeeper", "com.miui.powerkeeper.ui.HiddenAppsConfigActivity"))
                        .putExtra("package_name", context.packageName)
                        .putExtra("package_label", "Ruko")
                )
            },
            errorLog = errorLog,
            onClearError = {
                CrashLog.clear(context)
                errorLog = ""
            }
        )
        return
    }

    BackHandler(enabled = page != Page.HOME) { page = if (page == Page.DETECTION) Page.RULES else Page.HOME }

    when (page) {
        Page.HOME -> HomeScreen(
            strings = strings,
            stats = stats,
            dailyPasses = settings.dailyPasses,
            lastReason = lastReason,
            blocked = blocked,
            installed = installed,
            onToggle = { app, on ->
                store.setBlocked(app, on)
                blocked = blocked + (app to on)
            },
            onRules = { page = Page.RULES },
            onTryPause = { page = Page.DEMO }
        )

        Page.RULES -> RulesScreen(
            strings = strings,
            language = language,
            onLanguage = onLanguage,
            settings = settings,
            onChange = {
                store.save(it)
                settings = it
            },
            onDetection = { page = Page.DETECTION },
            onBack = { page = Page.HOME }
        )

        Page.DETECTION -> DetectionScreen(
            strings = strings,
            reportOn = detectionOn,
            onReportOn = {
                store.detectionReport = it
                detectionOn = it
            },
            report = report,
            onCopy = {
                context.getSystemService(ClipboardManager::class.java)
                    .setPrimaryClip(ClipData.newPlainText("ruko", report))
            },
            onClear = {
                DetectionReport.clear(context)
                report = ""
            },
            apps = Installed.shown(installed),
            extraIds = extraIds,
            onExtraIds = { app, text ->
                store.setExtraIds(app, text)
                extraIds = extraIds + (app to text)
            },
            onBack = { page = Page.RULES }
        )

        // A practice run: nothing is counted.
        Page.DEMO -> PauseFlow(
            strings = strings,
            app = Installed.practiceApp(installed),
            timesToday = stats.shown + 1,
            waitSeconds = Rules.waitSeconds(0, settings.growingWait),
            passesLeft = (settings.dailyPasses - stats.passesUsed).coerceAtLeast(1),
            onGoBack = { page = Page.HOME },
            onWatch = { _, _ -> page = Page.HOME }
        )
    }
}

private fun Context.packageUri(): Uri = Uri.fromParts("package", packageName, null)

/** Tries the screen; if the phone does not have it, opens App info instead. */
private fun Context.openOrAppInfo(intent: Intent) {
    try {
        startActivity(intent)
    } catch (e: Exception) {
        startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri()))
    }
}

private fun Context.open(intent: Intent) {
    try {
        startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        startActivity(Intent(Settings.ACTION_SETTINGS))
    }
}

private fun isServiceEnabled(context: Context): Boolean = ServiceState.isEnabled(context)
