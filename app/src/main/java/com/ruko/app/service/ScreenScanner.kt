package com.ruko.app.service

import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo
import com.ruko.app.core.Detection
import com.ruko.app.core.TargetApp
import java.time.LocalTime

/** Walks the screen of a target app and says whether a short-video player is open. */
object ScreenScanner {

    private const val MAX_NODES = 2000
    private const val MAX_REPORT_CHARS = 4000

    /**
     * True when [source], the view that just scrolled, is the short-video pager and not, say, a comments list:
     * it fills the screen, and it is either a player view by its ID or shows exactly one full page at a time.
     * Reads view ID, size and the sizes of its children only.
     */
    fun isPager(
        app: TargetApp,
        source: AccessibilityNodeInfo,
        screenWidth: Int,
        screenHeight: Int,
        extraIds: List<String> = emptyList(),
        extraSafeIds: List<String> = emptyList()
    ): Boolean {
        val box = Rect().also { source.getBoundsInScreen(it) }
        if (!Detection.fillsScreen(box.width(), box.height(), screenWidth, screenHeight)) return false
        when (Detection.classify(app, source.viewIdResourceName.orEmpty(), "", extraIds, extraSafeIds)) {
            Detection.Kind.SAFE -> return false
            Detection.Kind.PLAYER -> return true
            Detection.Kind.OTHER -> Unit
        }
        val sizes = (0 until source.childCount).mapNotNull { source.getChild(it) }.filter { it.isVisibleToUser }.map {
            val childBox = Rect().also { r -> it.getBoundsInScreen(r) }
            childBox.width() to childBox.height()
        }
        return Detection.looksLikePager(box.width(), box.height(), screenWidth, screenHeight, sizes)
    }

    /** A report entry for a moment when Android gave no screen content at all (the app may hide its views). */
    fun noContent(app: TargetApp, appVersion: String, rulesVersion: Int): String =
        "${LocalTime.now().withNano(0)} ${app.label} app v${appVersion.ifEmpty { "?" }}, rules v$rulesVersion, " +
            "Android gave no screen content\n"

    /**
     * The app whose short-video player fills the screen, or null. Reads view IDs, descriptions and sizes only.
     *
     * @param extraIds view-ID pieces that mean "player", per app (typed by the user, or from the signed rules).
     * @param report when not null, gets a line for each large or recognised view: class, ID, size and what it was
     *   taken for. The text and descriptions of views are never written.
     * @param extraSafeIds view-ID pieces that mean "never pause here", per app (from the signed rules).
     * @param appVersions the installed version of each target app, written in the report's first line.
     * @param rulesVersion version of the signed rules in use (0 = none), also written there.
     */
    fun playerOnScreen(
        root: AccessibilityNodeInfo,
        extraIds: Map<TargetApp, List<String>> = emptyMap(),
        report: StringBuilder? = null,
        extraSafeIds: Map<TargetApp, List<String>> = emptyMap(),
        appVersions: Map<TargetApp, String> = emptyMap(),
        rulesVersion: Int = 0
    ): TargetApp? {
        val app = TargetApp.fromPackage(root.packageName?.toString().orEmpty()) ?: return null
        val extra = extraIds[app].orEmpty()
        val extraSafe = extraSafeIds[app].orEmpty()
        val screen = Rect().also { root.getBoundsInScreen(it) }
        val screenArea = screen.width().toLong() * screen.height()
        val bounds = Rect()
        val queue = ArrayDeque<AccessibilityNodeInfo>()
        queue.add(root)
        var visited = 0
        var found = false
        var pagerHint = false

        report?.append(
            "${LocalTime.now().withNano(0)} ${app.label} app v${appVersions[app].orEmpty().ifEmpty { "?" }}, " +
                "rules v$rulesVersion, screen ${screen.width()}x${screen.height()}\n"
        )

        while (queue.isNotEmpty() && visited < MAX_NODES) {
            val node = queue.removeFirst()
            visited++
            if (!node.isVisibleToUser) continue

            val id = node.viewIdResourceName.orEmpty()
            val kind = Detection.classify(app, id, node.contentDescription?.toString().orEmpty(), extra, extraSafe)
            if (report != null && report.length < MAX_REPORT_CHARS) {
                node.getBoundsInScreen(bounds)
                val big = bounds.width().toLong() * bounds.height() * 4 >= screenArea
                if (big || kind != Detection.Kind.OTHER) {
                    val cls = node.className?.toString().orEmpty().substringAfterLast('.')
                    val shortId = id.substringAfter(":id/").ifEmpty { "-" }
                    report.append("  $cls | id=$shortId | ${bounds.width()}x${bounds.height()} | $kind\n")
                }
            }
            if (report != null && report.length < MAX_REPORT_CHARS && node.isScrollable) {
                val box = Rect().also { node.getBoundsInScreen(it) }
                if (Detection.fillsScreen(box.width(), box.height(), screen.width(), screen.height())) {
                    val sizes = (0 until node.childCount).mapNotNull { node.getChild(it) }.filter { it.isVisibleToUser }.map {
                        val childBox = Rect().also { r -> it.getBoundsInScreen(r) }
                        childBox.width() to childBox.height()
                    }
                    if (Detection.looksLikePager(box.width(), box.height(), screen.width(), screen.height(), sizes)) {
                        pagerHint = true
                        val cls = node.className?.toString().orEmpty().substringAfterLast('.')
                        report.append("  pager-like: $cls | id=${id.substringAfter(":id/").ifEmpty { "-" }} | ${box.width()}x${box.height()}\n")
                    }
                }
            }
            if (kind == Detection.Kind.SAFE) {
                report?.append("  -> safe screen, no pause\n")
                return null
            }
            if (kind == Detection.Kind.PLAYER && !found) {
                node.getBoundsInScreen(bounds)
                found = Detection.fillsScreen(bounds.width(), bounds.height(), screen.width(), screen.height())
            }

            for (i in 0 until node.childCount) {
                node.getChild(i)?.let { queue.add(it) }
            }
        }
        report?.append(if (found) "  -> PLAYER found\n" else "  -> no player\n")
        if (!found && pagerHint) report?.append("  -> a pager-like view is on screen but no PLAYER was found: maybe the ID changed\n")
        return if (found) app else null
    }
}
