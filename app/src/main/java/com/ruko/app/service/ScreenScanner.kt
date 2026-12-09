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
     * The app whose short-video player fills the screen, or null. Reads view IDs, descriptions and sizes only.
     *
     * @param extraIds view-ID pieces the user added, per app.
     * @param report when not null, gets a line for each large or recognised view: class, ID, size and what it was
     *   taken for. The text and descriptions of views are never written.
     */
    fun playerOnScreen(
        root: AccessibilityNodeInfo,
        extraIds: Map<TargetApp, List<String>> = emptyMap(),
        report: StringBuilder? = null
    ): TargetApp? {
        val app = TargetApp.fromPackage(root.packageName?.toString().orEmpty()) ?: return null
        val extra = extraIds[app].orEmpty()
        val screen = Rect().also { root.getBoundsInScreen(it) }
        val screenArea = screen.width().toLong() * screen.height()
        val bounds = Rect()
        val queue = ArrayDeque<AccessibilityNodeInfo>()
        queue.add(root)
        var visited = 0
        var found = false

        report?.append("${LocalTime.now().withNano(0)} ${app.label} screen ${screen.width()}x${screen.height()}\n")

        while (queue.isNotEmpty() && visited < MAX_NODES) {
            val node = queue.removeFirst()
            visited++
            if (!node.isVisibleToUser) continue

            val id = node.viewIdResourceName.orEmpty()
            val kind = Detection.classify(app, id, node.contentDescription?.toString().orEmpty(), extra)
            if (report != null && report.length < MAX_REPORT_CHARS) {
                node.getBoundsInScreen(bounds)
                val big = bounds.width().toLong() * bounds.height() * 4 >= screenArea
                if (big || kind != Detection.Kind.OTHER) {
                    val cls = node.className?.toString().orEmpty().substringAfterLast('.')
                    val shortId = id.substringAfter(":id/").ifEmpty { "-" }
                    report.append("  $cls | id=$shortId | ${bounds.width()}x${bounds.height()} | $kind\n")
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
        return if (found) app else null
    }
}
