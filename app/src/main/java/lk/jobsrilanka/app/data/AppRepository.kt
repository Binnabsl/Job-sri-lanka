
// ── Remote Config & Owner Settings Extension ──
data class RemoteAppConfig(
    val notice: String = "සාදරයෙන් පිළිගනිමු! රැකියා, වාහන, බඩු සහ ඉඩම් එකම තැනකින්.",
    val latestVersionCode: Int = 2,
    val apkUrl: String = "https://github.com/Binnabsl/Job-sri-lanka/actions",
    val forceUpdate: Boolean = false
)

object RemoteConfigFetcher {
    private const val CONFIG_URL = "https://raw.githubusercontent.com/Binnabsl/Job-sri-lanka/main/config.json"

    fun fetch(): RemoteAppConfig {
        return try {
            val url = java.net.URL(CONFIG_URL)
            val conn = url.openConnection()
            conn.connectTimeout = 4000
            conn.readTimeout = 4000
            val text = conn.getInputStream().bufferedReader().use { it.readText() }
            val o = org.json.JSONObject(text)
            RemoteAppConfig(
                notice = o.optString("notice", "සාදරයෙන් පිළිගනිමු!"),
                latestVersionCode = o.optInt("latestVersionCode", 2),
                apkUrl = o.optString("apkUrl", ""),
                forceUpdate = o.optBoolean("forceUpdate", false)
            )
        } catch (e: Exception) {
            RemoteAppConfig()
        }
    }
}
