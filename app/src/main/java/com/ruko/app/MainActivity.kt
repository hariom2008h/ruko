package com.ruko.app

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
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
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.ruko.app.core.ColorChoice
import com.ruko.app.core.DebugInfo
import com.ruko.app.core.HistoryEvent
import com.ruko.app.core.Installed
import com.ruko.app.core.Licenses
import com.ruko.app.core.Logo
import com.ruko.app.core.Nav
import com.ruko.app.core.Oem
import com.ruko.app.core.Page
import com.ruko.app.core.Relief
import com.ruko.app.core.Rules
import com.ruko.app.core.SetupPlan
import com.ruko.app.service.Reminder
import com.ruko.app.core.Strings
import com.ruko.app.core.TargetApp
import com.ruko.app.data.AppInfo
import com.ruko.app.data.CrashLog
import com.ruko.app.data.DetectionReport
import com.ruko.app.data.HistoryStore
import com.ruko.app.data.InstalledApps
import com.ruko.app.data.LauncherIcon
import com.ruko.app.data.OemScreens
import com.ruko.app.data.PhoneInfo
import com.ruko.app.data.Store
import com.ruko.app.service.ServiceState
import com.ruko.app.ui.AboutScreen
import com.ruko.app.ui.AnalyticsScreen
import com.ruko.app.ui.AppearanceScreen
import com.ruko.app.ui.DetectionScreen
import com.ruko.app.ui.DebugScreen
import com.ruko.app.ui.HomeScreen
import com.ruko.app.ui.HowScreen
import com.ruko.app.ui.LicenseTextScreen
import com.ruko.app.ui.LicensesScreen
import com.ruko.app.ui.PauseFlow
import com.ruko.app.ui.PermissionsScreen
import com.ruko.app.ui.PrivacyScreen
import com.ruko.app.ui.RukoTheme
import com.ruko.app.ui.RulesScreen
import com.ruko.app.ui.SettingsScreen
import com.ruko.app.ui.SetupScreen
import com.ruko.app.ui.XiaomiHelpScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalTime
import java.time.ZoneId

class MainActivity : ComponentActivity() {

    /** Goes up every time the app comes back to the front, so permissions and numbers are read again. */
    private var resumes by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        val store = Store(this)
        val phoneDark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        showSystemBars(store.colorChoice.isDark(phoneDark))
        super.onCreate(savedInstanceState)
        setContent {
            var colorChoice by remember { mutableStateOf(store.colorChoice) }
            var logo by remember { mutableStateOf(store.logo) }
            val dark = colorChoice.isDark(isSystemInDarkTheme())

            // Dark bars need light icons and the other way round.
            DisposableEffect(dark) {
                showSystemBars(dark)
                onDispose { }
            }
            // The launcher icon follows the logo and the look. It is changed only while the app is open.
            LaunchedEffect(logo, dark) {
                withContext(Dispatchers.IO) { LauncherIcon.apply(applicationContext, logo, dark) }
            }

            RukoTheme(colorChoice) {
                RukoApp(
                    store = store,
                    resumes = resumes,
                    colorChoice = colorChoice,
                    onColorChoice = {
                        store.colorChoice = it
                        colorChoice = it
                    },
                    logo = logo,
                    onLogo = {
                        store.logo = it
                        logo = it
                    }
                )
            }
        }
    }

    private fun showSystemBars(dark: Boolean) {
        val bars = if (dark) {
            SystemBarStyle.dark(Color.TRANSPARENT)
        } else {
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        }
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
    }

    override fun onResume() {
        super.onResume()
        resumes++
    }
}

@Composable
private fun RukoApp(
    store: Store,
    resumes: Int,
    colorChoice: ColorChoice,
    onColorChoice: (ColorChoice) -> Unit,
    logo: Logo,
    onLogo: (Logo) -> Unit
) {
    val context = LocalContext.current
    var page by rememberSaveable { mutableStateOf(Page.HOME) }
    var licenseIndex by rememberSaveable { mutableIntStateOf(0) }
    var xiaomiHelp by rememberSaveable { mutableStateOf(false) }
    var language by remember { mutableStateOf(store.language) }
    var settings by remember { mutableStateOf(store.settings()) }
    var setupDone by remember { mutableStateOf(store.setupDone) }
    var blocked by remember { mutableStateOf(TargetApp.entries.associateWith { store.isBlocked(it) }) }
    val strings = Strings.of(language)
    val appInfo = remember { AppInfo.read(context) }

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

    BackHandler(enabled = page != Page.HOME) { page = Nav.parent(page) }

    when (page) {
        Page.HOME -> HomeScreen(
            strings = strings,
            stats = stats,
            dailyPasses = settings.dailyPasses,
            blocked = blocked,
            installed = installed,
            reliefLeftMinutes = reliefLeftMinutes,
            onToggle = { app, on ->
                store.setBlocked(app, on)
                blocked = blocked + (app to on)
            },
            onRules = { page = Page.RULES },
            onSettings = { page = Page.SETTINGS },
            onTryPause = { page = Page.DEMO },
            onAnalytics = { page = Page.ANALYTICS },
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
            settings = settings,
            onChange = {
                store.save(it)
                settings = it
            },
            onBack = { page = Nav.parent(Page.RULES) }
        )

        Page.SETTINGS -> SettingsScreen(
            strings = strings,
            // Accessibility, Overlay, Notification and the battery exemption are all on.
            permissionsAllOn = accessibilityOn && overlayAllowed && notificationsOn && batteryOk,
            notificationsOn = notificationsOn,
            onNotificationsChange = onNotificationsChange,
            resumes = resumes,
            versionName = appInfo.versionName,
            onOpen = { page = it },
            onBack = { page = Nav.parent(Page.SETTINGS) }
        )

        Page.APPEARANCE -> AppearanceScreen(
            strings = strings,
            colorChoice = colorChoice,
            onColorChoice = onColorChoice,
            language = language,
            onLanguage = onLanguage,
            logo = logo,
            onLogo = onLogo,
            onBack = { page = Nav.parent(Page.APPEARANCE) }
        )

        Page.PERMISSIONS -> PermissionsScreen(
            strings = strings,
            accessibilityOn = accessibilityOn,
            overlayAllowed = overlayAllowed,
            notificationsOn = notificationsOn,
            onNotificationsChange = onNotificationsChange,
            resumes = resumes,
            batteryOk = batteryOk,
            onOpenAccessibility = { context.open(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
            onOpenAppInfo = {
                context.open(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, context.packageUri()))
            },
            onOpenOverlay = {
                context.open(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, context.packageUri()))
            },
            onRequestBattery = {
                context.openOrAppInfo(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, context.packageUri()))
            },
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
            },
            showXiaomiHelp = isXiaomi,
            onXiaomiHelp = { xiaomiHelp = true },
            onBack = { page = Nav.parent(Page.PERMISSIONS) }
        )

        Page.ABOUT -> AboutScreen(
            strings = strings,
            logo = logo,
            versionName = appInfo.versionName,
            versionCode = appInfo.versionCode,
            packageName = context.packageName,
            onLicenses = { page = Page.LICENSES },
            onPrivacy = { page = Page.PRIVACY },
            onBack = { page = Nav.parent(Page.ABOUT) }
        )

        Page.HOW -> HowScreen(strings = strings, onBack = { page = Nav.parent(Page.HOW) })

        Page.DEBUG -> {
            // The small notes file is read off the main thread, like the history file.
            var notes by remember { mutableStateOf("") }
            LaunchedEffect(resumes) { notes = withContext(Dispatchers.IO) { CrashLog.read(context) } }
            val debugText = DebugInfo.text(
                versionName = appInfo.versionName,
                versionCode = appInfo.versionCode,
                packageName = context.packageName,
                phoneLine = phoneLine,
                language = language,
                accessibilityOn = accessibilityOn,
                overlayAllowed = overlayAllowed,
                batteryOk = batteryOk,
                notificationsOn = notificationsOn,
                recentNotes = notes
            )
            DebugScreen(
                strings = strings,
                text = debugText,
                onCopy = {
                    context.getSystemService(ClipboardManager::class.java)
                        .setPrimaryClip(ClipData.newPlainText("ruko", debugText))
                },
                onBack = { page = Nav.parent(Page.DEBUG) }
            )
        }

        Page.LICENSES -> LicensesScreen(
            strings = strings,
            onOpen = {
                licenseIndex = it
                page = Page.LICENSE_TEXT
            },
            onBack = { page = Nav.parent(Page.LICENSES) }
        )

        Page.LICENSE_TEXT -> LicenseTextScreen(
            strings = strings,
            entry = Licenses.all.getOrElse(licenseIndex) { Licenses.all.first() },
            onBack = { page = Nav.parent(Page.LICENSE_TEXT) }
        )

        Page.PRIVACY -> PrivacyScreen(strings = strings, onBack = { page = Nav.parent(Page.PRIVACY) })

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
            onBack = { page = Nav.parent(Page.DETECTION) }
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

        Page.ANALYTICS -> AnalyticsScreen(
            strings = strings,
            events = history,
            zone = zone,
            onClear = {
                HistoryStore.clear(context)
                history = emptyList()
                historyVersion++
            },
            onBack = { page = Page.HOME }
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
