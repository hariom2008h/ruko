package com.ruko.app.data

import android.content.Context
import com.ruko.app.core.RuleSet
import com.ruko.app.core.RulesVerifier
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * The only place where Ruko uses the internet. Once a day it downloads two small files from the public repository:
 * `rules/rules.txt` (extra view IDs) and `rules/rules.txt.sig` (its signature). The file is used only if the
 * signature matches [PUBLIC_KEY], so nobody else can change what Ruko pauses.
 *
 * Nothing about the person or the screen is sent. The request carries no ID, no cookie and a plain user agent;
 * like any request, it shows the phone's network address to the server (GitHub).
 */
object RemoteRules {

    /**
     * Public half of the key that signs `rules/rules.txt`, X.509 DER as Base64. While it is empty (no key made yet)
     * Ruko downloads nothing at all.
     */
    const val PUBLIC_KEY = ""

    private const val BASE_URL = "https://raw.githubusercontent.com/hariom2008h/ruko/main/rules/"
    private const val RULES_FILE = "rules.txt"
    private const val SIGNATURE_FILE = "rules.txt.sig"
    private const val CACHE_RULES = "rules_cache.txt"
    private const val CACHE_SIGNATURE = "rules_cache.sig"
    private const val PREFS = "ruko_rules"
    private const val NEXT_CHECK = "next_check"
    private const val CHECK_EVERY_MS = 24L * 60 * 60 * 1000
    private const val RETRY_AFTER_MS = 60L * 60 * 1000
    private const val MAX_BYTES = 32 * 1024
    private const val TIMEOUT_MS = 10_000

    /** The rules in use right now. [RuleSet.EMPTY] when there is no valid saved copy. */
    @Volatile
    var current: RuleSet = RuleSet.EMPTY
        private set

    /** Reads the saved copy and checks its signature again. Cheap; call when the service starts. */
    fun load(context: Context) {
        current = readCache(context.applicationContext) ?: RuleSet.EMPTY
        if (current.version > 0) CrashLog.note(context, "rules: using saved version ${current.version}")
    }

    /** Downloads in the background if a day has passed. Never throws; the result goes to [CrashLog]. */
    fun refreshIfDue(context: Context) {
        if (PUBLIC_KEY.isBlank()) return
        val app = context.applicationContext
        val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        if (now < prefs.getLong(NEXT_CHECK, 0)) return
        // Say "try again in an hour" first, so two calls never start two downloads. A success moves it to a day.
        prefs.edit().putLong(NEXT_CHECK, now + RETRY_AFTER_MS).apply()
        Thread({
            try {
                val text = download(BASE_URL + RULES_FILE)
                val signature = String(download(BASE_URL + SIGNATURE_FILE), Charsets.UTF_8)
                if (!RulesVerifier.verify(text, signature, PUBLIC_KEY)) {
                    CrashLog.note(app, "rules: downloaded file has a wrong signature, ignored")
                    return@Thread
                }
                val parsed = RuleSet.parse(String(text, Charsets.UTF_8))
                if (parsed == null) {
                    CrashLog.note(app, "rules: file is signed but not valid, ignored")
                    return@Thread
                }
                if (parsed.version > current.version) {
                    File(app.filesDir, CACHE_RULES).writeBytes(text)
                    File(app.filesDir, CACHE_SIGNATURE).writeText(signature)
                    current = parsed
                    CrashLog.note(app, "rules: updated to version ${parsed.version}")
                } else {
                    CrashLog.note(app, "rules: already up to date (version ${current.version})")
                }
                prefs.edit().putLong(NEXT_CHECK, System.currentTimeMillis() + CHECK_EVERY_MS).apply()
            } catch (e: Exception) {
                CrashLog.note(app, "rules: could not download (${e.javaClass.simpleName}), will try again later")
            }
        }, "ruko-rules").start()
    }

    private fun readCache(context: Context): RuleSet? = runCatching {
        val rules = File(context.filesDir, CACHE_RULES)
        val signature = File(context.filesDir, CACHE_SIGNATURE)
        if (!rules.exists() || !signature.exists()) return@runCatching null
        val bytes = rules.readBytes()
        if (!RulesVerifier.verify(bytes, signature.readText(), PUBLIC_KEY)) return@runCatching null
        RuleSet.parse(String(bytes, Charsets.UTF_8))
    }.getOrNull()

    private fun download(address: String): ByteArray {
        val connection = URL(address).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = TIMEOUT_MS
            connection.readTimeout = TIMEOUT_MS
            connection.instanceFollowRedirects = false
            // The default user agent would tell the server the phone's model and Android version.
            connection.setRequestProperty("User-Agent", "Ruko")
            if (connection.responseCode != HttpURLConnection.HTTP_OK) error("HTTP ${connection.responseCode}")
            val out = ByteArrayOutputStream()
            connection.inputStream.use { input ->
                val buffer = ByteArray(4096)
                while (true) {
                    val n = input.read(buffer)
                    if (n < 0) break
                    if (out.size() + n > MAX_BYTES) error("file too big")
                    out.write(buffer, 0, n)
                }
            }
            return out.toByteArray()
        } finally {
            connection.disconnect()
        }
    }
}
