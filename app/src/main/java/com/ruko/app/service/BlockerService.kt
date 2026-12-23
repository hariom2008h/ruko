package com.ruko.app.service

import android.accessibilityservice.AccessibilityService
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import com.ruko.app.core.Detection
import com.ruko.app.core.EventKind
import com.ruko.app.core.HistoryEvent
import com.ruko.app.core.ReasonChip
import com.ruko.app.core.Relief
import com.ruko.app.core.ReliefClock
import com.ruko.app.core.RuleSettings
import com.ruko.app.core.Rules
import com.ruko.app.core.Strings
import com.ruko.app.core.SwipeCounter
import com.ruko.app.core.TargetApp
import com.ruko.app.data.CrashLog
import com.ruko.app.data.DetectionReport
import com.ruko.app.data.HistoryStore
import com.ruko.app.data.RemoteRules
import com.ruko.app.data.Store
import com.ruko.app.ui.PauseFlow
import com.ruko.app.ui.RukoTheme
import java.time.LocalDate
import java.time.LocalTime

/**
 * Watches the three target apps and puts the pause screen over their short-video feeds.
 *
 * All state is read and changed on the main thread. Only the screen scan runs on [scanThread].
 */
class BlockerService : AccessibilityService() {

    private val main = Handler(Looper.getMainLooper())
    private lateinit var scanThread: HandlerThread
    private lateinit var scanner: Handler
    private lateinit var store: Store
    private lateinit var overlay: PauseOverlay
    private lateinit var silencer: MediaSilencer

    private var alive = false
    private var scanPending = false
    private var lastScanAt = 0L
    private var lastReportAt = 0L
    private var lastRulesTickAt = 0L
    private val appVersions = mutableMapOf<TargetApp, String>()

    /** The target app currently in front, or null. */
    private var foreground: TargetApp? = null

    /** The target app whose short videos were on screen at the last scan, or null. */
    private var watching: TargetApp? = null

    private val passUntil = mutableMapOf<TargetApp, Long>()
    private val swipes = mutableMapOf<TargetApp, SwipeCounter>()
    private var lastScrollAt = 0L
    private var scrollIsPager = false
    private var ignoreUntil = 0L

    // Free minutes (see core/Relief.kt). The time is counted here and written to the Store every few seconds.
    private val reliefClock = ReliefClock()
    private var reliefPendingMs = 0L
    private var reliefFlushedAt = 0L
    private var lastReliefToastAt = 0L

    // History (see core/History.kt). Which app the pause screen is for, when each running pass was granted, and
    // watching time that waits here a little while before it is written to the history file.
    private var pausedApp: TargetApp? = null
    private val passStartedAt = mutableMapOf<TargetApp, Long>()
    private val passClock = ReliefClock()
    private val watchPending = mutableMapOf<Pair<TargetApp, Long>, Long>()
    private var watchFlushedAt = 0L
    private var lastPruneDay = ""

    /** A pass can run out while the user is not touching the screen, so also look on a timer. */
    private val ticker = object : Runnable {
        override fun run() {
            guard("ticker") {
                if (foreground != null && getSystemService(PowerManager::class.java).isInteractive) requestScan()
                val now = SystemClock.elapsedRealtime()
                tickRelief(now)
                if (now - lastRulesTickAt >= RULES_TICK_MS) {
                    lastRulesTickAt = now
                    RemoteRules.refreshIfDue(this@BlockerService)
                    pruneHistoryIfNewDay()
                }
            }
            main.postDelayed(this, TICK_MS)
        }
    }

    private val screenOff = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) = guard("screenOff") { closePause() }
    }

    override fun onCreate() {
        super.onCreate()
        CrashLog.note(this, "service onCreate (Android started the service)")
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        CrashLog.note(this, "service connected")
        runCatching { Reminder.clear(this) }
        if (alive) return
        try {
            store = Store(this)
            overlay = PauseOverlay(this)
            silencer = MediaSilencer(this, store)
            silencer.restore()
            scanThread = HandlerThread("ruko-scan").apply { start() }
            scanner = Handler(scanThread.looper)
            registerReceiver(screenOff, IntentFilter(Intent.ACTION_SCREEN_OFF))
            alive = true
            main.postDelayed(ticker, TICK_MS)
            CrashLog.note(this, "service setup ok")
            runCatching { RemoteRules.load(this) }
            runCatching { Reminder.showRunning(this) }
        } catch (e: Throwable) {
            // Write down why, instead of crashing and being switched off by Android.
            CrashLog.write(this, "onServiceConnected", e)
            if (::scanThread.isInitialized) scanThread.quitSafely()
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        guard("onAccessibilityEvent") { handleEvent(event) }
    }

    private fun handleEvent(event: AccessibilityEvent?) {
        if (!alive || event == null) return
        val source = event.packageName?.toString() ?: return

        val app = TargetApp.fromPackage(source)
        if (app == null) {
            // Events from other apps arrive all the time. Only a new window means the user left, and only
            // then do we spend a call to the system (isKeyboard) on it.
            if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
            // Our own pause screen, the notification shade and the keyboard do not mean the user left.
            if (source == packageName || source == "com.android.systemui" || source == "android" || isKeyboard(source)) return
            foreground = null
            watching = null
            closePause()
            return
        }
        foreground = app
        if (event.eventType == AccessibilityEvent.TYPE_VIEW_SCROLLED) onScroll(app, event)
        requestScan()
    }

    override fun onInterrupt() {
        CrashLog.note(this, "onInterrupt")
    }

    override fun onUnbind(intent: Intent?): Boolean {
        CrashLog.note(this, "onUnbind (system disconnected the service)")
        runCatching { Reminder.hideRunning(this) }
        runCatching { Reminder.schedule(this) }
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        CrashLog.note(this, "onDestroy")
        runCatching { Reminder.hideRunning(this) }
        if (alive) {
            alive = false
            runCatching { flushRelief(SystemClock.elapsedRealtime()) }
            runCatching { flushWatch(SystemClock.elapsedRealtime()) }
            main.removeCallbacksAndMessages(null)
            scanThread.quitSafely()
            unregisterReceiver(screenOff)
            closePause()
        }
        super.onDestroy()
    }

    private fun isKeyboard(source: String): Boolean =
        getSystemService(InputMethodManager::class.java).enabledInputMethodList.any { it.packageName == source }

    private fun versionOf(app: TargetApp): String = appVersions.getOrPut(app) {
        runCatching { packageManager.getPackageInfo(app.packageName, 0).versionName }.getOrNull().orEmpty()
    }

    private fun requestScan() {
        if (scanPending || overlay.isShowing) return
        scanPending = true
        // Read the settings here on the main thread; the scan thread only gets copies.
        val remote = RemoteRules.current
        val extra = TargetApp.entries.associateWith { Detection.parseExtra(store.extraIds(it)) + remote.playerIds[it].orEmpty() }
        val extraSafe = TargetApp.entries.associateWith { remote.safeIds[it].orEmpty() }
        val now = SystemClock.elapsedRealtime()
        val reportOn = store.detectionReport && now - lastReportAt >= REPORT_GAP_MS
        if (reportOn) lastReportAt = now
        val versions = if (reportOn) TargetApp.entries.associateWith { versionOf(it) } else emptyMap()
        val wait = (lastScanAt + MIN_SCAN_GAP_MS - now).coerceAtLeast(0)
        val inFront = foreground
        scanner.postDelayed({
            val report = if (reportOn) StringBuilder() else null
            val root = runCatching { rootInActiveWindow }.getOrNull()
            val player = runCatching { root?.let { ScreenScanner.playerOnScreen(it, extra, report, extraSafe, versions, remote.version) } }.getOrNull()
            if (report != null) {
                val rootApp = root?.packageName?.toString()?.let { TargetApp.fromPackage(it) }
                if (rootApp != null && report.isNotEmpty()) {
                    DetectionReport.append(applicationContext, rootApp, report.toString())
                } else if (root == null && inFront != null) {
                    // Android gave nothing at all for the app in front. That is worth knowing, so it goes in the report.
                    DetectionReport.append(applicationContext, inFront, ScreenScanner.noContent(inFront, versions[inFront].orEmpty(), remote.version))
                }
            }
            main.post {
                scanPending = false
                lastScanAt = SystemClock.elapsedRealtime()
                guard("onScanned") { if (alive) onScanned(player) }
            }
        }, wait)
    }

    private fun onScanned(app: TargetApp?) {
        // The user may have left while the scan was running.
        if (overlay.isShowing || foreground == null) return
        val enteredFeed = watching == null && app != null
        watching = app
        val now = SystemClock.elapsedRealtime()
        if (app == null || now < ignoreUntil || !store.isBlocked(app)) return

        val settings = store.settings()
        val reliefLeft = reliefLeftMs(settings)
        val action = Rules.decide(
            settings = settings,
            hour = LocalTime.now().hour,
            passUntil = passUntil[app] ?: 0L,
            now = now,
            swipes = swipes[app]?.count ?: 0,
            reliefLeftMs = reliefLeft
        )
        when (action) {
            Rules.Action.ALLOW -> {
                // Free minutes are being used (no pass running): say how many are left, but not too often.
                val usingRelief = reliefLeft > 0L && now >= (passUntil[app] ?: 0L)
                if (usingRelief && enteredFeed && now - lastReliefToastAt >= Relief.TOAST_GAP_MS) {
                    lastReliefToastAt = now
                    toast(Strings.of(store.language).reliefToast(Relief.leftMinutes(reliefLeft)))
                }
            }
            Rules.Action.PAUSE -> showPause(app)
            Rules.Action.SEND_BACK -> sendBack(app)
        }
    }

    /**
     * Counts a swipe only when the short-video pager itself scrolled, so scrolling comments or a description
     * does not use up the limit. Who scrolled is asked once per burst of scroll events (one swipe), not for every event.
     */
    private fun onScroll(app: TargetApp, event: AccessibilityEvent) {
        val now = SystemClock.elapsedRealtime()
        if (overlay.isShowing || watching != app || now >= (passUntil[app] ?: 0L)) return
        val newBurst = now - lastScrollAt >= SwipeCounter.BURST_GAP_MS
        lastScrollAt = now
        if (newBurst) scrollIsPager = checkScrollSource(app, event)
        if (!scrollIsPager) return
        swipes.getOrPut(app) { SwipeCounter() }.onPagerScroll(now, event.fromIndex, event.toIndex)
    }

    private fun checkScrollSource(app: TargetApp, event: AccessibilityEvent): Boolean {
        val source = event.source
        val metrics = resources.displayMetrics
        val remote = RemoteRules.current
        val isPager = source != null && ScreenScanner.isPager(
            app, source, metrics.widthPixels, metrics.heightPixels,
            Detection.parseExtra(store.extraIds(app)) + remote.playerIds[app].orEmpty(),
            remote.safeIds[app].orEmpty()
        )
        if (store.detectionReport) {
            // Shows in the Detection report what scrolled and what numbers the app gave, to check the swipe count.
            val line = "${LocalTime.now().withNano(0)} ${app.label} app v${versionOf(app).ifEmpty { "?" }}, rules v${remote.version}, scroll\n" +
                "  ${event.className?.toString().orEmpty().substringAfterLast('.')} | id=" +
                "${source?.viewIdResourceName.orEmpty().substringAfter(":id/").ifEmpty { "-" }} | " +
                "from=${event.fromIndex} to=${event.toIndex} items=${event.itemCount} | " +
                (if (source == null) "no source" else if (isPager) "PAGER, counted" else "not the pager, not counted") + "\n"
            scanner.post { DetectionReport.append(applicationContext, app, line) }
        }
        return isPager
    }

    private fun reliefLeftMs(settings: RuleSettings): Long =
        Relief.leftMs(settings.reliefMinutes, store.reliefUsedMs() + reliefPendingMs)

    /**
     * Takes time off the free-minutes bank, but only while the user really is watching a blocked app's short videos:
     * screen on, no pause screen, no pass running, not at night or in strict mode, and some free time left.
     */
    private fun tickRelief(now: Long) {
        val app = watching
        val settings = store.settings()
        val interactive = getSystemService(PowerManager::class.java).isInteractive
        val counting = app != null && foreground != null && !overlay.isShowing && now >= ignoreUntil &&
            now >= (passUntil[app] ?: 0L) && store.isBlocked(app) &&
            Relief.applies(settings, LocalTime.now().hour) &&
            reliefLeftMs(settings) > 0L &&
            interactive
        val reliefMs = reliefClock.tick(now, counting)
        reliefPendingMs += reliefMs
        if (reliefPendingMs > 0L && (!counting || now - reliefFlushedAt >= RELIEF_FLUSH_MS)) flushRelief(now)

        // History: the same kind of count for a running pass, and both kinds are written down per app.
        val onPass = app != null && foreground != null && !overlay.isShowing && now < (passUntil[app] ?: 0L) &&
            store.isBlocked(app) && interactive
        val passMs = passClock.tick(now, onPass)
        if (app != null) {
            if (reliefMs > 0L) addWatch(app, 0L, reliefMs)
            val startedAt = passStartedAt[app]
            if (passMs > 0L && startedAt != null) addWatch(app, startedAt, passMs)
        }
        if (watchPending.isNotEmpty() && ((!counting && !onPass) || now - watchFlushedAt >= WATCH_FLUSH_MS)) flushWatch(now)
    }

    /** [passAt] is when the pass was granted, or 0 for free minutes. */
    private fun addWatch(app: TargetApp, passAt: Long, ms: Long) {
        val key = app to passAt
        watchPending[key] = (watchPending[key] ?: 0L) + ms
    }

    private fun flushWatch(now: Long) {
        watchFlushedAt = now
        if (watchPending.isEmpty()) return
        val at = System.currentTimeMillis()
        val events = watchPending.map { (key, ms) ->
            HistoryEvent(at, EventKind.WATCH, key.first, watchedMs = ms, passAt = key.second)
        }
        watchPending.clear()
        HistoryStore.addAll(this, events)
    }

    private fun record(event: HistoryEvent) {
        runCatching { HistoryStore.add(this, event) }
    }

    /** Old lines are dropped once a day, on the scan thread, so the main thread does not wait for it. */
    private fun pruneHistoryIfNewDay() {
        val day = LocalDate.now().toString()
        if (day == lastPruneDay) return
        lastPruneDay = day
        val context = applicationContext
        scanner.post { runCatching { HistoryStore.prune(context, System.currentTimeMillis()) } }
    }

    private fun flushRelief(now: Long) {
        if (reliefPendingMs > 0L) store.addReliefUsedMs(reliefPendingMs)
        reliefPendingMs = 0L
        reliefFlushedAt = now
    }

    private fun showPause(app: TargetApp) {
        val strings = Strings.of(store.language)
        if (!Settings.canDrawOverlays(this)) {
            toast(strings.overlayMissing)
            sendBack(app)
            return
        }
        // The pass is over (time or swipes).
        passUntil.remove(app)

        val settings = store.settings()
        val day = store.today()
        val timesToday = day.shown + 1
        val passesLeft = (settings.dailyPasses - day.passesUsed).coerceAtLeast(0)
        val waitSeconds = Rules.waitSeconds(day.passesUsed, settings.growingWait)

        silencer.silence()
        val shown = overlay.show(onBackKey = ::goBack) {
            RukoTheme {
                PauseFlow(
                    strings = strings,
                    app = app,
                    timesToday = timesToday,
                    waitSeconds = waitSeconds,
                    passesLeft = passesLeft,
                    onGoBack = ::goBack,
                    onWatch = { minutes, reason, chip -> grantPass(app, minutes, reason, chip) }
                )
            }
        }
        if (shown) {
            store.recordShown()
            pausedApp = app
        } else {
            silencer.restore()
        }
    }

    private fun grantPass(app: TargetApp, minutes: Int, reason: String, chip: ReasonChip?) {
        if (!overlay.isShowing) return
        store.recordPass(reason)
        val grantedAt = System.currentTimeMillis()
        passStartedAt[app] = grantedAt
        record(HistoryEvent(grantedAt, EventKind.PASS, app, minutes, chip, reason))
        passUntil[app] = SystemClock.elapsedRealtime() + minutes * 60_000L
        swipes.getOrPut(app) { SwipeCounter() }.reset()
        closePause()
    }

    private fun goBack() {
        if (!overlay.isShowing) return
        store.recordWentBack()
        pausedApp?.let { record(HistoryEvent(System.currentTimeMillis(), EventKind.WENT_BACK, it)) }
        ignoreUntil = SystemClock.elapsedRealtime() + AFTER_BACK_MS
        closePause()
        // Give the window a moment to go away, so Back reaches the app below.
        main.postDelayed({ performGlobalAction(GLOBAL_ACTION_BACK) }, 250)
    }

    /** Strict mode and night: no questions. */
    private fun sendBack(app: TargetApp) {
        store.recordShown()
        store.recordWentBack()
        record(HistoryEvent(System.currentTimeMillis(), EventKind.SENT_BACK, app))
        ignoreUntil = SystemClock.elapsedRealtime() + AFTER_BACK_MS
        toast(Strings.of(store.language).sentBack)
        performGlobalAction(GLOBAL_ACTION_BACK)
    }

    private fun closePause() {
        if (!overlay.isShowing) return
        pausedApp = null
        overlay.dismiss()
        silencer.restore()
    }

    /** An error here is written down and skipped, so one bad moment does not switch the service off. */
    private inline fun guard(where: String, block: () -> Unit) {
        try {
            block()
        } catch (e: Throwable) {
            CrashLog.write(this, where, e)
        }
    }

    private fun toast(text: String) = Toast.makeText(this, text, Toast.LENGTH_SHORT).show()

    private companion object {
        const val TICK_MS = 1500L
        const val MIN_SCAN_GAP_MS = 400L
        const val REPORT_GAP_MS = 1500L
        const val RELIEF_FLUSH_MS = 10_000L
        const val WATCH_FLUSH_MS = 30_000L
        const val RULES_TICK_MS = 10 * 60 * 1000L
        const val AFTER_BACK_MS = 2500L
    }
}
