package com.blastlabs.qrio.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.net.HttpURLConnection
import java.net.URL

data class ReleaseInfo(
    val version: String,
    val title: String,
    val notes: String,
    val pageUrl: String,
    val assetUrl: String?,
    val publishedAt: String,
)

object UpdateChecker {

    private class RateLimited(code: Int) : Exception("update service returned $code")

    fun isOnWifi(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    }

    fun isOnline(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        return cm.getNetworkCapabilities(network) != null
    }

    suspend fun latest(owner: String, repo: String): ReleaseInfo = withContext(Dispatchers.IO) {
        try {
            fromApi(owner, repo)
        } catch (e: RateLimited) {
            // Shared IPs often exhaust GitHub's unauthenticated API quota. The public
            // releases feed is not rate limited and still gives version, notes and date.
            fromFeed(owner, repo)
        }
    }

    private fun connect(endpoint: String): HttpURLConnection {
        val connection = URL(endpoint).openConnection() as HttpURLConnection
        return connection.apply {
            requestMethod = "GET"
            connectTimeout = 12_000
            readTimeout = 12_000
            setRequestProperty("Accept", "application/vnd.github+json, application/atom+xml")
            setRequestProperty("User-Agent", "Qrio-Updater")
        }
    }

    private fun fromApi(owner: String, repo: String): ReleaseInfo {
        val connection = connect("https://api.github.com/repos/$owner/$repo/releases/latest")
        try {
            val code = connection.responseCode
            if (code == HttpURLConnection.HTTP_FORBIDDEN || code == 429) throw RateLimited(code)
            if (code != HttpURLConnection.HTTP_OK) {
                throw IllegalStateException("update service returned $code")
            }
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val assets = json.optJSONArray("assets")
            var apkUrl: String? = null
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.getJSONObject(i)
                    if (asset.optString("name", "").endsWith(".apk")) {
                        apkUrl = asset.optString("browser_download_url")
                        break
                    }
                }
            }
            return ReleaseInfo(
                version = json.optString("tag_name", "").trim().removePrefix("v"),
                title = json.optString("name", "").ifBlank { "New release" },
                notes = json.optString("body", "").ifBlank { "No release notes were included." },
                pageUrl = json.optString("html_url", "https://github.com/$owner/$repo/releases"),
                assetUrl = apkUrl,
                publishedAt = json.optString("published_at", "").take(10),
            )
        } finally {
            connection.disconnect()
        }
    }

    private fun fromFeed(owner: String, repo: String): ReleaseInfo {
        val connection = connect("https://github.com/$owner/$repo/releases.atom")
        try {
            val code = connection.responseCode
            if (code != HttpURLConnection.HTTP_OK) {
                throw IllegalStateException("release feed returned $code")
            }
            val xml = connection.inputStream.bufferedReader().use { it.readText() }
            return parseFeed(xml, owner, repo)
        } finally {
            connection.disconnect()
        }
    }

    private data class FeedEntry(
        val title: String,
        val updated: String,
        val page: String,
        val content: String,
    )

    private fun parseFeed(xml: String, owner: String, repo: String): ReleaseInfo {
        val parser = XmlPullParserFactory.newInstance().newPullParser()
        parser.setInput(StringReader(xml))
        val entries = mutableListOf<FeedEntry>()
        var inEntry = false
        var title = ""
        var updated = ""
        var page = ""
        var content = ""

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when {
                event == XmlPullParser.START_TAG && parser.name == "entry" -> {
                    inEntry = true
                    title = ""
                    updated = ""
                    page = ""
                    content = ""
                }
                event == XmlPullParser.START_TAG && inEntry && parser.name == "title" -> title = parser.nextText()
                event == XmlPullParser.START_TAG && inEntry && parser.name == "updated" && updated.isBlank() ->
                    updated = parser.nextText()
                event == XmlPullParser.START_TAG && inEntry && parser.name == "link" &&
                    parser.getAttributeValue(null, "rel") == "alternate" && page.isBlank() ->
                    page = parser.getAttributeValue(null, "href") ?: ""
                event == XmlPullParser.START_TAG && inEntry && parser.name == "content" ->
                    content = parser.nextText()
                event == XmlPullParser.END_TAG && parser.name == "entry" -> {
                    entries += FeedEntry(title, updated, page, content)
                    inEntry = false
                }
            }
            event = parser.next()
        }

        // GitHub's Atom feed has appeared oldest-first for this repository.
        // Choose by timestamp instead of relying on entry order.
        val newest = entries.maxByOrNull { it.updated }
            ?: throw IllegalStateException("release feed contained no releases")
        val cleanTitle = newest.title.trim().ifBlank { "New release" }
        val version = Regex("(\\d+(?:\\.\\d+){1,3})").find(cleanTitle)?.value
            ?: cleanTitle.removePrefix("v").trim()
        val notes = newest.content
            .replace(Regex("<[^>]+>"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
            .ifBlank { "No release notes were included." }

        return ReleaseInfo(
            version = version,
            title = cleanTitle,
            notes = notes,
            pageUrl = newest.page.ifBlank { "https://github.com/$owner/$repo/releases" },
            assetUrl = null,
            publishedAt = newest.updated.take(10),
        )
    }

    /** Qrio is versioned by animal, not by number. Order matters for update checks. */
    private val animalOrder = listOf(
        "hamster", "otter", "fox", "lynx", "falcon", "orca", "comet",
    )

    fun displayName(raw: String): String {
        val value = raw.trim().removePrefix("v")
        return animalOrder.firstOrNull { it.equals(value, ignoreCase = true) }
            ?.replaceFirstChar { it.uppercaseChar() }
            ?: value.ifBlank { "Hamster" }
    }

    fun isNewer(candidate: String, current: String): Boolean {
        val c = candidate.trim().removePrefix("v").lowercase()
        val cur = current.trim().removePrefix("v").lowercase()
        val ci = animalOrder.indexOf(c)
        val ui = animalOrder.indexOf(cur)
        if (ci >= 0 || ui >= 0) {
            if (ci < 0) return false
            if (ui < 0) return true
            return ci > ui
        }
        val a = c.split(".").map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val b = cur.split(".").map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val size = maxOf(a.size, b.size)
        for (i in 0 until size) {
            val av = a.getOrElse(i) { 0 }
            val bv = b.getOrElse(i) { 0 }
            if (av != bv) return av > bv
        }
        return false
    }
}
