package com.ruko.app.core

/**
 * Extra view-ID pieces that came from the signed rules file (`rules/rules.txt` in the repository).
 * They only ever add to the built-in rules; they cannot remove or change one.
 */
data class RuleSet(
    val version: Int,
    val playerIds: Map<TargetApp, List<String>>,
    val safeIds: Map<TargetApp, List<String>>
) {
    companion object {
        val EMPTY = RuleSet(0, emptyMap(), emptyMap())

        const val MAX_PER_LIST = 40
        const val MAX_ID_LENGTH = 60

        private val validId = Regex("[a-z0-9_.]+")

        /**
         * One rule per line, easy to edit on a phone:
         *
         *     version 3
         *     youtube player reel_recycler
         *     instagram safe direct_thread
         *
         * Blank lines and lines starting with # are ignored. If anything is wrong (unknown app, an ID that is too
         * short or has odd characters, too many IDs, no or double version line) the whole file is refused
         * and null is returned, so a half-broken file is never used.
         */
        fun parse(text: String): RuleSet? {
            var version = 0
            var versionSeen = false
            val player = mutableMapOf<TargetApp, MutableList<String>>()
            val safe = mutableMapOf<TargetApp, MutableList<String>>()

            for (raw in text.lines()) {
                val line = raw.trim()
                if (line.isEmpty() || line.startsWith("#")) continue
                val parts = line.split(Regex("\\s+"))

                if (parts[0] == "version") {
                    if (versionSeen || parts.size != 2) return null
                    version = parts[1].toIntOrNull()?.takeIf { it > 0 } ?: return null
                    versionSeen = true
                    continue
                }

                if (parts.size != 3) return null
                val app = TargetApp.entries.firstOrNull { it.name.lowercase() == parts[0] } ?: return null
                val target = when (parts[1]) {
                    "player" -> player
                    "safe" -> safe
                    else -> return null
                }
                val id = parts[2]
                if (id.length < Detection.MIN_EXTRA_ID || id.length > MAX_ID_LENGTH || !validId.matches(id)) return null
                val list = target.getOrPut(app) { mutableListOf() }
                if (id !in list) list.add(id)
                if (list.size > MAX_PER_LIST) return null
            }
            if (!versionSeen) return null
            return RuleSet(version, player, safe)
        }
    }
}
