package com.ruko.app

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.ruko.app.core.HistoryEvent
import com.ruko.app.core.Insight
import com.ruko.app.core.InsightKind
import com.ruko.app.core.Insights
import com.ruko.app.core.Installed
import com.ruko.app.core.Oem
import com.ruko.app.core.Range
import com.ruko.app.core.Relief
import com.ruko.app.core.Rules
import com.ruko.app.core.SetupPlan
import com.ruko.app.service.Reminder
import com.ruko.app.core.Strings
import com.ruko.app.core.TargetApp
import com.ruko.app.data.DetectionReport
import com.ruko.app.data.HistoryStore
import com.ruko.app.data.InstalledApps
import com.ruko.app.data.OemScreens
import com.ruko.app.data.PhoneInfo
import com.ruko.app.data.Store
import com.ruko.app.service.ServiceState
import com.ruko.app.ui.DetectionScreen
import com.ruko.app.ui.HabitScreen
import com.ruko.app.ui.HomeScreen
import com.ruko.app.ui.PauseFlow
import com.ruko.app.ui.ReasonsScreen
import com.ruko.app.ui.RukoTheme
import com.ruko.app.ui.RulesScreen
import com.ruko.app.ui.SetupScreen
import com.ruko.app.ui.XiaomiHelpScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalTime
import java.time.ZoneId

private enum class Page { HOME, RULES, DETECTION, DEMO, HABIT, REASONS }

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
    // Where Back goes from the reasons screen: it can be opened from Home or from the habit screen.
    var reasonsFrom by rememberSaveable { mutableStateOf(Page.HOME) }
    var xiaomiHelp by rememberSaveable { mutableStateOf(false) }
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
    // The user's Notification toggle (saved). Not a condition for Start.
    var notificationsOn by remember { mutableStateOf(store.notificationsOn) }
    val onNotificationsChange: (Boolean) -> Unit = { on ->
        store.notificationsOn = on
        notificationsOn = on
        if (on) {
            if (accessibilityOn) runCatching { Reminder.showRunning(context) }
        } else {
            runCatching { Reminder.hideRunning(context) }
            runCatching { Reminder.clear(context) }
        }
    }
    // Maker screens (Xiaomi only for now): found out per phone. A screen that fails to open is hidden from then on.
    var failedScreens by remember { mutableIntStateOf(0) }
    val brand = remember { OemScreens.brand }
    val autostartScreen = remember(resumes, failedScreens) { OemScreens.usable(context, store, Oem.autostart(brand)) }
    val batterySaverScreen = remember(resumes, failedScreens) { OemScreens.usable(context, store, Oem.batterySaver(brand)) }
    val phoneLine = remember(autostartScreen, batterySaverScreen) {
        PhoneInfo.line(autostartScreen != null, batterySaverScreen != null)
    }
    // Xiaomi, Redmi and POCO get the extra help screen; other phones never see it.
    val isXiaomi = brand == Oem.Brand.XIAOMI
    var detectionOn by remember { mutableStateOf(store.detectionReport) }
    var extraIds by remember { mutableStateOf(TargetApp.entries.associateWith { store.extraIds(it) }) }
    var report by remember(resumes, page) { mutableStateOf(DetectionReport.read(context)) }
    val stats = remember(resumes) { store.today() }
    val reliefLeftMinutes = remember(resumes, settings) {
        Relief.homeMinutes(settings, LocalTime.now().hour, store.reliefUsedMs())
    }
    // The history file is read off the main thread. null means it is still being read.
    var historyVersion by remember { mutableIntStateOf(0) }
    var history by remember { mutableStateOf<List<HistoryEvent>?>(null) }
    LaunchedEffect(resumes, historyVersion) {
        history = withContext(Dispatchers.IO) { HistoryStore.load(context) }
    }
    val zone = remember { ZoneId.systemDefault() }
    val week = remember(history) { history?.let { Insights.summarize(it, Range.WEEK, System.currentTimeMillis(), zone) } }
    val weekInsight = remember(week) { week?.let { Insights.insight(it) } ?: Insight(InsightKind.NONE) }

    val onLanguage = { choice: com.ruko.app.core.Language ->
        store.language = choice
        language = choice
    }

    BackHandler(enabled = xiaomiHelp) { xiaomiHelp = false }

    if (xiaomiHelp) {
        XiaomiHelpScreen(
            strings = strings,
            autostartOpens = autostartScreen != null,
            batterySaverOpens = batterySaverScreen != null,
            onOpenAutostart = {
                autostartScreen?.let { screen ->
                    openMakerScreen(context, store, screen, OemScreens.autostartIntent(screen)) { failedScreens++ }
                }
            },
            onOpenBatterySaver = {
                batterySaverScreen?.let { screen ->
                    openMakerScreen(context, store, screen, OemScreens.batterySaverIntent(context, screen)) { failedScreens++ }
                }
            },
            onOpenAppInfo = {
                context.open(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, context.packageUri()))
            },
            onBack = { xiaomiHelp = false }
        )
        return
    }

    if (SetupPlan.needsSetup(setupDone, overlayAllowed)) {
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
            notificationsOn = notificationsOn,
            onNotificationsChange = onNotificationsChange,
            resumes = resumes,
            showXiaomiHelp = isXiaomi,
            onXiaomiHelp = { xiaomiHelp = true },
            onRequestBattery = {
                context.openOrAppInfo(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, context.packageUri()))
            },
            // These two screens belong to Xiaomi (MIUI / HyperOS). A button shows only if the phone has the screen.
            showAutostart = autostartScreen != null,
            onOpenAutostart = {
                autostartScreen?.let { screen ->
                    openMakerScreen(context, store, screen, OemScreens.autostartIntent(screen)) { failedScreens++ }
                }
            },
            showBatterySaver = batterySaverScreen != null,
            onOpenBatterySaver = {
                batterySaverScreen?.let { screen ->
                    openMakerScreen(context, store, screen, OemScreens.batterySaverIntent(context, screen)) { failedScreens++ }
                }
            }
        )
        return
    }

    BackHandler(enabled = page != Page.HOME) {
        page = when (page) {
            Page.DETECTION -> Page.RULES
            Page.REASONS -> reasonsFrom
            else -> Page.HOME
        }
    }

    when (page) {
        Page.HOME -> HomeScreen(
            strings = strings,
            stats = stats,
            dailyPasses = settings.dailyPasses,
            week = week,
            weekInsight = weekInsight,
            blocked = blocked,
            installed = installed,
            reliefLeftMinutes = reliefLeftMinutes,
            onToggle = { app, on ->
                store.setBlocked(app, on)
                blocked = blocked + (app to on)
            },
            onRules = { page = Page.RULES },
            onTryPause = { page = Page.DEMO },
            onHabit = { page = Page.HABIT },
            onReasons = {
                reasonsFrom = Page.HOME
                page = Page.REASONS
            },
            serviceOn = accessibilityOn,
            showXiaomiHelp = isXiaomi,
            onOpenAccessibility = { context.open(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
            onOpenAppInfo = {
                context.open(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, context.packageUri()))
            },
            onXiaomiHelp = { xiaomiHelp = true }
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
            onBack = { page = Page.HOME },
            notificationsOn = notificationsOn,
            onNotificationsChange = onNotificationsChange,
            resumes = resumes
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
                    .setPrimaryClip(ClipData.newPlainText("ruko", phoneLine + "\n\n" + report))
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
            onWatch = { _, _, _ -> page = Page.HOME }
        )

        Page.HABIT -> HabitScreen(
            strings = strings,
            events = history,
            zone = zone,
            onReasons = {
                reasonsFrom = Page.HABIT
                page = Page.REASONS
            },
            onBack = { page = Page.HOME }
        )

        Page.REASONS -> ReasonsScreen(
            strings = strings,
            events = history,
            zone = zone,
            onClear = {
                HistoryStore.clear(context)
                history = emptyList()
                historyVersion++
            },
            onBack = { page = reasonsFrom }
        )
    }
}

private fun Context.packageUri(): Uri = Uri.fromParts("package", packageName, null)

/** Opens a maker's screen. If that fails, its button is hidden from now on and App info opens instead. */
private fun openMakerScreen(context: Context, store: Store, screen: Oem.Screen, intent: Intent, onFailed: () -> Unit) {
    try {
        context.startActivity(intent)
    } catch (e: Exception) {
        store.markScreenFailed(screen.className)
        onFailed()
        context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, context.packageUri()))
    }
}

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
