package lk.jobsrilanka.app.data

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.URL
import java.util.UUID

data class RemoteAppConfig(
    val notice: String = "සාදරයෙන් පිළිගනිමු! රැකියා, වාහන, බඩු සහ ඉඩම් එකම තැනකින්.",
    val latestVersionCode: Int = 6,
    val apkUrl: String = "https://github.com/Binnabsl/Job-sri-lanka/actions",
    val forceUpdate: Boolean = false
)

object RemoteConfigFetcher {
    private const val CONFIG_URL = "https://raw.githubusercontent.com/Binnabsl/Job-sri-lanka/main/config.json"
    fun fetch(): RemoteAppConfig {
        return try {
            val conn = URL(CONFIG_URL).openConnection()
            conn.connectTimeout = 4000
            conn.readTimeout = 4000
            val text = conn.getInputStream().bufferedReader().use { it.readText() }
            val o = JSONObject(text)
            RemoteAppConfig(
                notice = o.optString("notice", "සාදරයෙන් පිළිගනිමු!"),
                latestVersionCode = o.optInt("latestVersionCode", 6),
                apkUrl = o.optString("apkUrl", ""),
                forceUpdate = o.optBoolean("forceUpdate", false)
            )
        } catch (e: Exception) { RemoteAppConfig() }
    }
}

object AppRepository {
    private const val PREFS = "job_sl_db_v6"
    private const val K_ADS = "ads"
    private const val K_PAY = "payments"
    private const val K_REP = "reports"
    private const val K_INBOX = "inbox"
    private const val K_USER = "user"
    private const val K_BANK = "bank"
    private const val K_DARK = "dark"
    private const val K_FREE_MODE = "free_mode"

    // 🔐 ඔයාගේ Owner විස්තර පමණයි
    private const val OWNER_PHONE = "0761928633"
    private const val OWNER_EMAIL = "binnabsl@gmail.com"

    fun isOwnerCredential(phoneOrEmail: String): Boolean {
        val clean = phoneOrEmail.trim().lowercase().replace(" ", "").replace("-", "")
        val phoneDigits = clean.removePrefix("+94").removePrefix("94").removePrefix("0")
        return clean == OWNER_EMAIL ||
               clean == OWNER_PHONE ||
               phoneDigits == "761928633"
    }

    private fun prefs(c: Context) = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun seedAds(): List<Ad> = listOf(
        Ad(id="s1", title="Delivery Driver (Light Vehicle)", description="Colombo 07 අවට බඩු බෙදාහැරීමට විශ්වාසවන්ත රියදුරෙක් අවශ්‍යයි. රියදුරු බලපත්‍රය තිබිය යුතුය.", mainCategory="JOBS", subCategory="Driver", province="Western (බස්නාහිර)", city="Colombo (කොළඹ)", priceText="Rs. 65,000 - 80,000", condition="Full Time", contactPhone="0771234567", userName="Lanka Logistics", packageType="premium", status="active"),
        Ad(id="s2", title="Toyota Vitz 2016 - Push Start", description="හොඳ තත්වයේ තියෙන Toyota Vitz කාර් එකක් විකිණීමට ඇත. Mileage 45,000km. Accident-free.", mainCategory="VEHICLES", subCategory="Cars", province="Western (බස්නාහිර)", city="Maharagama (මහරගම)", priceText="Rs. 5,450,000", condition="Used", contactPhone="0712345678", userName="Kasun Perera", packageType="premium", status="active"),
        Ad(id="s3", title="Samsung Galaxy S23 Ultra 256GB", description="Brand new sealed pack. 1 Year warranty. ඕනෑම පාටකින් තිබේ.", mainCategory="PHONES", subCategory="Smartphones", province="Western (බස්නාහිර)", city="Wattala (වත්තල)", priceText="Rs. 265,000", condition="New", contactPhone="0779998888", userName="MobileHub LK", packageType="basic", status="active"),
        Ad(id="s4", title="3 Seater Sofa Set (Brand New)", description="ලී රාමුව සහිත ඉතා ලස්සන 3 ආසන සෝෆා සෙට් එකක්. Delivery available.", mainCategory="HOME_GOODS", subCategory="Furniture", province="Central (මධ්‍යම)", city="Kandy (මහනුවර)", priceText="Rs. 85,000", condition="New", contactPhone="0719876543", userName="Kandy Furniture", packageType="basic", status="active"),
        Ad(id="s5", title="House for Sale - 10 Perches (Galle)", description="Galle නගරයට ආසන්නව අක්කර 1/4ක ඉඩමක් සහිත නිවසක්. Clear deeds.", mainCategory="PROPERTY", subCategory="Houses for Sale", province="Southern (දකුණු)", city="Galle (ගාල්ල)", priceText="Rs. 18,500,000", condition="Used", contactPhone="0765551234", userName="Southern Lands", packageType="free", status="active"),
        Ad(id="s6", title="Honda Dio Scooter 2019", description="එක් අයිතිකරුවෙකු පමණක් පාවිච්චි කළ, හොඳ තත්වයේ ස්කූටරයක්.", mainCategory="VEHICLES", subCategory="Motorbikes", province="North Western (වයඹ)", city="Kurunegala (කුරුණෑගල)", priceText="Rs. 245,000", condition="Used", contactPhone="0758889999", userName="Wayamba Motors", packageType="free", status="active")
    )

    private fun adToJson(a: Ad) = JSONObject().apply {
        put("id", a.id); put("title", a.title); put("description", a.description)
        put("mainCategory", a.mainCategory); put("subCategory", a.subCategory)
        put("province", a.province); put("city", a.city)
        put("priceText", a.priceText); put("condition", a.condition)
        put("contactPhone", a.contactPhone); put("userName", a.userName)
        put("packageType", a.packageType); put("status", a.status)
        put("expiresAt", a.expiresAt); put("viewCount", a.viewCount); put("createdAt", a.createdAt)
        put("images", JSONArray(a.images))
    }

    private fun jsonToAd(o: JSONObject): Ad {
        val imgs = mutableListOf<String>()
        val arr = o.optJSONArray("images")
        if (arr != null) for (i in 0 until arr.length()) imgs.add(arr.getString(i))
        return Ad(
            id = o.optString("id"), title = o.optString("title"), description = o.optString("description"),
            mainCategory = o.optString("mainCategory", "JOBS"), subCategory = o.optString("subCategory", "Other"),
            province = o.optString("province"), city = o.optString("city"),
            priceText = o.optString("priceText", "Negotiable"), condition = o.optString("condition", "New"),
            contactPhone = o.optString("contactPhone"), userName = o.optString("userName", "Seller"),
            images = imgs, packageType = o.optString("packageType", "free"), status = o.optString("status", "active"),
            expiresAt = o.optLong("expiresAt", System.currentTimeMillis() + 7L * 24 * 3600 * 1000),
            viewCount = o.optInt("viewCount", 0), createdAt = o.optLong("createdAt")
        )
    }

    fun getAds(context: Context): List<Ad> {
        val raw = prefs(context).getString(K_ADS, null)
        if (raw.isNullOrBlank()) { val seed = seedAds(); saveAds(context, seed); return seed }
        return try { val arr = JSONArray(raw); (0 until arr.length()).map { jsonToAd(arr.getJSONObject(it)) } } catch (e: Exception) { seedAds() }
    }
    fun saveAds(context: Context, list: List<Ad>) { val arr = JSONArray(); list.forEach { arr.put(adToJson(it)) }; prefs(context).edit().putString(K_ADS, arr.toString()).apply() }
    fun addAd(context: Context, ad: Ad) { val list = getAds(context).toMutableList(); list.add(0, ad); saveAds(context, list) }
    fun updateAd(context: Context, updated: Ad) { val list = getAds(context).map { if (it.id == updated.id) updated else it }; saveAds(context, list) }
    fun deleteAd(context: Context, id: String) { val list = getAds(context).filterNot { it.id == id }; saveAds(context, list) }

    fun saveImageLocally(context: Context, uri: Uri): String {
        return try {
            val dir = File(context.filesDir, "ad_images").apply { mkdirs() }
            val file = File(dir, "img_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input -> file.outputStream().use { output -> input.copyTo(output) } }
            file.absolutePath
        } catch (e: Exception) { uri.toString() }
    }

    fun getUser(context: Context): UserProfile {
        val raw = prefs(context).getString(K_USER, null) ?: return UserProfile()
        return try {
            val o = JSONObject(raw)
            val phone = o.optString("phone")
            val email = o.optString("email")
            val realOwner = isOwnerCredential(phone) || isOwnerCredential(email)
            UserProfile(
                name = o.optString("name"),
                phone = phone,
                email = email,
                isLoggedIn = o.optBoolean("isLoggedIn"),
                isOwner = realOwner
            )
        } catch (e: Exception) { UserProfile() }
    }
    fun saveUser(context: Context, u: UserProfile) {
        val realOwner = isOwnerCredential(u.phone) || isOwnerCredential(u.email)
        val fixed = u.copy(isOwner = realOwner)
        val o = JSONObject().apply {
            put("name", fixed.name); put("phone", fixed.phone); put("email", fixed.email)
            put("isLoggedIn", fixed.isLoggedIn); put("isOwner", fixed.isOwner)
        }
        prefs(context).edit().putString(K_USER, o.toString()).apply()
    }

    fun getInbox(context: Context): List<InboxMessage> {
        val raw = prefs(context).getString(K_INBOX, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map {
                val o = arr.getJSONObject(it)
                InboxMessage(
                    id = o.optString("id"),
                    adId = o.optString("adId"),
                    adTitle = o.optString("adTitle"),
                    fromName = o.optString("fromName", "Guest"),
                    fromContact = o.optString("fromContact", ""),
                    message = o.optString("message", ""),
                    isRead = o.optBoolean("isRead", false),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis())
                )
            }
        } catch (e: Exception) { emptyList() }
    }

    fun saveInbox(context: Context, list: List<InboxMessage>) {
        val arr = JSONArray()
        list.forEach { m ->
            arr.put(JSONObject().apply {
                put("id", m.id); put("adId", m.adId); put("adTitle", m.adTitle)
                put("fromName", m.fromName); put("fromContact", m.fromContact)
                put("message", m.message); put("isRead", m.isRead); put("createdAt", m.createdAt)
            })
        }
        prefs(context).edit().putString(K_INBOX, arr.toString()).apply()
    }

    fun addInboxMessage(context: Context, msg: InboxMessage) {
        val list = getInbox(context).toMutableList()
        list.add(0, msg)
        saveInbox(context, list)
    }

    fun unreadInboxCount(context: Context): Int = getInbox(context).count { !it.isRead }

    fun markInboxRead(context: Context) {
        val updated = getInbox(context).map { it.copy(isRead = true) }
        saveInbox(context, updated)
    }

    fun getPayments(context: Context): List<PaymentRecord> {
        val raw = prefs(context).getString(K_PAY, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map {
                val o = arr.getJSONObject(it)
                PaymentRecord(o.optString("id"), o.optString("adId"), o.optString("adTitle"), o.optString("userName"), o.optString("packageType"), o.optInt("amount"), o.optString("status"), o.optString("reference"), o.optLong("createdAt"))
            }
        } catch (e: Exception) { emptyList() }
    }
    fun savePayments(context: Context, list: List<PaymentRecord>) {
        val arr = JSONArray()
        list.forEach { p -> arr.put(JSONObject().apply { put("id", p.id); put("adId", p.adId); put("adTitle", p.adTitle); put("userName", p.userName); put("packageType", p.packageType); put("amount", p.amount); put("status", p.status); put("reference", p.reference); put("createdAt", p.createdAt) }) }
        prefs(context).edit().putString(K_PAY, arr.toString()).apply()
    }
    fun addPayment(context: Context, p: PaymentRecord) { val list = getPayments(context).toMutableList(); list.add(0, p); savePayments(context, list) }

    fun getReports(context: Context): List<ReportRecord> {
        val raw = prefs(context).getString(K_REP, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { val o = arr.getJSONObject(it); ReportRecord(o.optString("id"), o.optString("adId"), o.optString("adTitle"), o.optString("reason"), o.optBoolean("resolved"), o.optLong("createdAt")) }
        } catch (e: Exception) { emptyList() }
    }
    fun saveReports(context: Context, list: List<ReportRecord>) {
        val arr = JSONArray()
        list.forEach { r -> arr.put(JSONObject().apply { put("id", r.id); put("adId", r.adId); put("adTitle", r.adTitle); put("reason", r.reason); put("resolved", r.resolved); put("createdAt", r.createdAt) }) }
        prefs(context).edit().putString(K_REP, arr.toString()).apply()
    }
    fun addReport(context: Context, r: ReportRecord) { val list = getReports(context).toMutableList(); list.add(0, r); saveReports(context, list) }

    fun getBank(context: Context): BankSettings {
        val raw = prefs(context).getString(K_BANK, null) ?: return BankSettings()
        return try {
            val o = JSONObject(raw)
            BankSettings(o.optString("bankName", "Bank of Ceylon (BOC)"), o.optString("accountName", "LK Market & Jobs (Pvt) Ltd"), o.optString("accountNumber", "0011223344"), o.optString("branch", "Colombo"))
        } catch (e: Exception) { BankSettings() }
    }
    fun saveBank(context: Context, b: BankSettings) {
        val o = JSONObject().apply { put("bankName", b.bankName); put("accountName", b.accountName); put("accountNumber", b.accountNumber); put("branch", b.branch) }
        prefs(context).edit().putString(K_BANK, o.toString()).apply()
    }

    // 🎁 Free Mode / 💰 Paid Mode
    fun isFreeMode(context: Context): Boolean = prefs(context).getBoolean(K_FREE_MODE, true)
    fun setFreeMode(context: Context, enabled: Boolean) = prefs(context).edit().putBoolean(K_FREE_MODE, enabled).apply()

    fun isDark(context: Context): Boolean = prefs(context).getBoolean(K_DARK, false)
    fun setDark(context: Context, dark: Boolean) = prefs(context).edit().putBoolean(K_DARK, dark).apply()
    fun newId(): String = UUID.randomUUID().toString().take(8)
}
