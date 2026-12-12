package com.ruko.app.core

/**
 * Decides what a single view on screen means.
 *
 * These rules depend on the internal view IDs of other apps. Those IDs can change with any update of
 * YouTube, Instagram or Snapchat, so this file is the first place to look when a feed is no longer caught.
 */
object Detection {

    enum class Kind {
        /** A short-video player, if it also fills the screen. */
        PLAYER,

        /** A screen that must never be stopped: camera, editor, chat. */
        SAFE,
        OTHER
    }

    private val navWords = listOf("tab", "nav", "bottom", "bar", "menu", "icon", "badge", "button")

    private val instagramSafe = listOf(
        "direct_thread", "direct_edit_text", "message_list", "chat_input",
        "camera_shutter", "capture_button", "story_compose"
    )
    // "shorts_edit" is the Shorts editor (seen in a real report: shorts_edit_container, shorts_edit_player_view).
    // Its video view looks like a player, so the whole editor must be safe, not only one button inside it.
    private val youtubeSafe = listOf("shutter", "record_button", "shorts_edit", "shorts_creation")
    private val snapchatSafe = listOf("memories", "camera_capture")

    private val instagramPlayers = listOf(
        "clips_video", "clips_viewer", "clips_post", "clips_layout", "clips_item",
        "reels_viewer", "reels_video", "reels_clip"
    )

    /** Shortest piece of a view ID the user may add; shorter pieces would match too many views. */
    const val MIN_EXTRA_ID = 4

    /** "new_pager, abc" -> ["new_pager"]. The IDs the user typed in Detection tools. */
    fun parseExtra(raw: String): List<String> =
        raw.split(',', ' ', '\n').map { it.trim().lowercase() }.filter { it.length >= MIN_EXTRA_ID }

    /**
     * [extraPlayerIds] and [extraSafeIds] (typed by the user, or from the signed rules file) are matched in addition
     * to the built-in rules. A safe screen always wins over a player.
     */
    fun classify(
        app: TargetApp,
        viewId: String,
        description: String,
        extraPlayerIds: List<String> = emptyList(),
        extraSafeIds: List<String> = emptyList()
    ): Kind {
        // "com.instagram.android:id/clips_video" -> "clips_video"
        val id = viewId.lowercase().substringAfter(":id/")
        val desc = description.lowercase()

        val safe = when (app) {
            TargetApp.YOUTUBE -> youtubeSafe
            TargetApp.INSTAGRAM -> instagramSafe
            TargetApp.SNAPCHAT -> snapchatSafe
        }
        if (safe.any { it in id } || extraSafeIds.any { it in id }) return Kind.SAFE

        if (extraPlayerIds.any { it in id }) return Kind.PLAYER

        // Bottom bars, tabs and buttons are never the player itself.
        if (navWords.any { it in id }) return Kind.OTHER

        val isPlayer = when (app) {
            TargetApp.YOUTUBE ->
                id == "reel_recycler" ||
                    ("shorts_" in id && "player" in id) ||
                    ("reel_" in id && "player" in id)

            TargetApp.INSTAGRAM ->
                instagramPlayers.any { it in id } ||
                    (("reels" in desc || "clips" in desc) && listOf("tab", "button", "tray").none { it in desc })

            TargetApp.SNAPCHAT ->
                "spotlight" in id || ("spotlight" in desc && "tab" !in desc && "button" !in desc)
        }
        return if (isPlayer) Kind.PLAYER else Kind.OTHER
    }

    /**
     * True when a scrolling container fills the screen and shows exactly one full page at a time. That is how
     * Shorts, Reels and Spotlight are built, whatever their view IDs are called. It is only used to write a
     * hint into the Detection report. It never pauses anything.
     *
     * @param childSizes width and height of each visible child of the container.
     */
    fun looksLikePager(
        containerWidth: Int,
        containerHeight: Int,
        screenWidth: Int,
        screenHeight: Int,
        childSizes: List<Pair<Int, Int>>
    ): Boolean {
        if (!fillsScreen(containerWidth, containerHeight, screenWidth, screenHeight)) return false
        fun isPage(size: Pair<Int, Int>) = size.first >= containerWidth * 0.9 && size.second >= containerHeight * 0.9
        val pages = childSizes.count { isPage(it) }
        val halfPages = childSizes.count { !isPage(it) && it.second >= containerHeight * 0.5 }
        return pages == 1 && halfPages == 0
    }

    /** Feed videos and carousels are smaller than this; a full-screen player is not. */
    fun fillsScreen(width: Int, height: Int, screenWidth: Int, screenHeight: Int): Boolean =
        screenWidth > 0 && screenHeight > 0 && width >= screenWidth * 0.75 && height >= screenHeight * 0.75
}
