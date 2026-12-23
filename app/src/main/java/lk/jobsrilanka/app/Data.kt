package lk.jobsrilanka.app

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.net.Uri
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.NotificationCompat
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
import kotlin.concurrent.thread

object Loc { var current by mutableStateOf("si") }
fun T(si: String, ta: String, en: String): String = when (Loc.current) { "ta" -> ta; "en" -> en; else -> si }

data class Ad(
    val id: String = "", val title: String = "", val desc: String = "",
    val mainCat: String = "JOBS", val subCat: String = "Driver",
    val province: String = "Western (බස්නාහිර)", val city: String = "Colombo (කොළඹ)",
    val price: String = "Negotiable", val condition: String = "New",
    val phone: String = "", val seller: String = "Seller",
    val images: List<String> = emptyList(), val pkg: String = "free",
    val status: String = "active", val expiresAt: Long = System.currentTimeMillis() + 604800000L
)
data class PromoAlert(
    val id: String = "", val title: String = "", val desc: String = "",
    val photo: String = "", val price: String = "", val createdAt: Long = System.currentTimeMillis()
)
data class UserProfile(val name: String = "", val phone: String = "", val email: String = "", val isLoggedIn: Boolean = false, val isOwner: Boolean = false)
data class OwnerProfile(val name: String = "Owner", val photo: String = "", val pass: String = "1234", val desc: String = "Owner of LK Market & Jobs")
data class InboxMsg(val id: String = "", val title: String = "", val from: String = "", val msg: String = "", val isPromo: Boolean = false, val isRead: Boolean = false)
data class PayRec(val id: String = "", val adId: String = "", val title: String = "", val pkg: String = "basic", val amount: Int = 300, val status: String = "pending", val ref: String = "")
data class ReportRec(val id: String = "", val adId: String = "", val title: String = "", val reason: String = "")
data class BankInfo(val bank: String = "Bank of Ceylon (BOC)", val name: String = "LK Market & Jobs", val acc: String = "0011223344", val branch: String = "Colombo")
data class MainCat(val id: String, val emoji: String)
data class Pkg(val id: String, val price: Int, val days: Int)

val MAIN_CATS = listOf(MainCat("JOBS","💼"), MainCat("VEHICLES","🚗"), MainCat("PROPERTY","🏠"), MainCat("HOME_GOODS","🛋️"), MainCat("PHONES","📱"), MainCat("OTHERS","📦"))
fun mainCatTitle(id: String) = when(id) {
    "JOBS" -> T("රැකියා","வேலைகள்","Jobs"); "VEHICLES" -> T("වාහන","வாகனங்கள்","Vehicles")
    "PROPERTY" -> T("ඉඩම්/නිවාස","நிலம்/வீடுகள்","Property"); "HOME_GOODS" -> T("ගෙදර බඩු","வீட்டுப் பொருட்கள்","Home Goods")
    "PHONES" -> T("පෝන්/ගැජට්","போன்/கேஜெட்","Phones"); else -> T("වෙනත්","மற்றவை","Others")
}
val SUB_CATS = mapOf(
    "JOBS" to listOf("Driver","Office","Retail","Hotel","IT","Teaching","Sales","Other"),
    "VEHICLES" to listOf("Cars","Motorbikes","Three Wheelers","Vans","Lorries","Spare Parts"),
    "PROPERTY" to listOf("Houses for Sale","Land for Sale","House Rent","Annex","Apartment"),
    "HOME_GOODS" to listOf("Furniture","Fridge","Washing Machine","TV","Kitchen","Beds"),
    "PHONES" to listOf("Smartphones","Feature Phones","Laptops","TVs","Accessories"),
    "OTHERS" to listOf("Services","Pets","Education","Events","Fashion","Other")
)
val PKGS = listOf(Pkg("free",0,7), Pkg("basic",300,30), Pkg("premium",1000,60))
fun pkgTitle(p: Pkg) = when(p.id) { "free" -> "Free (නොමිලේ)"; "basic" -> "Basic (Rs.300)"; else -> "Premium (Rs.1000)" }

val PROVINCES = listOf("Western (බස්නාහිර)","Central (මධ්‍යම)","Southern (දකුණු)","Northern (උතුරු)","Eastern (නැගෙනහිර)","North Western (වයඹ)","North Central (උතුරු මැද)","Uva (ඌව)","Sabaragamuwa (සබරගමුව)")
fun provShort(p: String): String {
    val b = p.substringBefore(" (").trim()
    return when(b) { "Western"->T("බස්නාහිර","மேல்","Western"); "Central"->T("මධ්‍යම","மத்திய","Central"); "Southern"->T("දකුණු","தென்","Southern"); "Northern"->T("උතුරු","வட","Northern"); "Eastern"->T("නැගෙනහිර","கிழக்கு","Eastern"); "North Western"->T("වයඹ","வட மேல்","North Western"); "North Central"->T("උතුරු මැද","வட மத்திய","North Central"); "Uva"->T("ඌව","ஊவா","Uva"); "Sabaragamuwa"->T("සබරගමුව","சபரகமுவ","Sabaragamuwa"); else->b }
}
fun cityShort(c: String) = if (Loc.current == "si") c else c.substringBefore(" (").trim()
val PROVINCE_CITIES = mapOf(
    "Western (බස්නාහිර)" to listOf("Colombo (කොළඹ)","Negombo (මීගමුව)","Gampaha (ගම්පහ)","Kalutara (කළුතර)","Moratuwa (මොරටුව)","Maharagama (මහරගම)"),
    "Central (මධ්‍යම)" to listOf("Kandy (මහනුවර)","Matale (මාතලේ)","Nuwara Eliya (නුවරඑළිය)","Dambulla (දඹුල්ල)","Gampola (ගම්පොල)"),
    "Southern (දකුණු)" to listOf("Galle (ගාල්ල)","Matara (මාතර)","Hambantota (හම්බන්තොට)","Weligama (වැලිගම)","Hikkaduwa (හික්කඩුව)"),
    "Northern (උතුරු)" to listOf("Jaffna (යාපනය)","Kilinochchi (කිලිනොච්චිය)","Mannar (මන්නාරම)","Vavuniya (වවුනියාව)"),
    "Eastern (නැගෙනහිර)" to listOf("Trincomalee (ත්‍රිකුණාමලය)","Batticaloa (මඩකලපුව)","Ampara (අම්පාර)","Kalmunai (කල්මුනේ)"),
    "North Western (වයඹ)" to listOf("Kurunegala (කුරුණෑගල)","Puttalam (පුත්තලම)","Chilaw (හලාවත)"),
    "North Central (උතුරු මැද)" to listOf("Anuradhapura (අනුරාධපුරය)","Polonnaruwa (පොළොන්නරුව)","Habarana (හබරණ)"),
    "Uva (ඌව)" to listOf("Badulla (බදුල්ල)","Bandarawela (බණ්ඩාරවෙල)","Ella (ඇල්ල)"),
    "Sabaragamuwa (සබරගමුව)" to listOf("Ratnapura (රත්නපුර)","Kegalle (කෑගල්ල)","Embilipitiya (ඇඹිලිපිටිය)")
)

object NotificationHelper {
    fun show(ctx: Context, title: String, msg: String) {
        try {
            val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val chId = "lk_promo_channel"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                nm.createNotificationChannel(NotificationChannel(chId, "LK Market Alerts", NotificationManager.IMPORTANCE_HIGH))
            }
            val n = NotificationCompat.Builder(ctx, chId)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title).setContentText(msg)
                .setStyle(NotificationCompat.BigTextStyle().bigText(msg))
                .setPriority(NotificationCompat.PRIORITY_HIGH).setAutoCancel(true).build()
            nm.notify((System.currentTimeMillis() % 100000).toInt(), n)
        } catch (_: Exception) {}
    }
}

object Repo {
    private const val P = "lk_market_v12"
    private const val PROJECT_ID = "mrkaet-ef382"
    private const val API_KEY = "AIzaSyAuxq7sFo0NPgImStKVUBZCxIh6E6tN6uI"
    private const val BASE_URL = "https://firestore.googleapis.com/v1/projects/$PROJECT_ID/databases/(default)/documents"

    var syncTick by mutableStateOf(0)
    private fun sp(c: Context) = c.getSharedPreferences(P, Context.MODE_PRIVATE)

    const val OWNER_PHONE = "0761928633"
    const val OWNER_EMAIL = "binnabsl@gmail.com"

    fun isOwnerCred(s: String): Boolean {
        val cl = s.trim().lowercase().replace(" ", "").replace("-", "")
        val d = cl.removePrefix("+94").removePrefix("94").removePrefix("0")
        return cl == OWNER_EMAIL || cl == OWNER_PHONE || d == "761928633"
    }

    fun getLang(c: Context): String { val l = sp(c).getString("lang","si") ?: "si"; Loc.current = l; return l }
    fun setLang(c: Context, l: String) { Loc.current = l; sp(c).edit().putString("lang", l).apply() }
    fun isDark(c: Context) = sp(c).getBoolean("dark", false)
    fun setDark(c: Context, d: Boolean) = sp(c).edit().putBoolean("dark", d).apply()
    fun isFreeMode(c: Context) = sp(c).getBoolean("free_mode", true)
    fun setFreeMode(c: Context, f: Boolean) = sp(c).edit().putBoolean("free_mode", f).apply()
    fun newId() = UUID.randomUUID().toString().take(8)

    // --- Firestore REST helpers ---
    private fun httpGet(urlStr: String): String? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"; connectTimeout = 6000; readTimeout = 6000
            }
            if (conn.responseCode in 200..299) BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() } else null
        } catch (_: Exception) { null } finally { conn?.disconnect() }
    }

    private fun httpSend(urlStr: String, method: String, body: String? = null): Boolean {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = method; connectTimeout = 6000; readTimeout = 6000
            }
            if (body != null) {
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/json")
                OutputStreamWriter(conn.outputStream).use { it.write(body); it.flush() }
            }
            conn.responseCode in 200..299
        } catch (_: Exception) { false } finally { conn?.disconnect() }
    }

    private fun fsStr(f: JSONObject?, k: String): String = f?.optJSONObject(k)?.optString("stringValue") ?: ""
    private fun fsLong(f: JSONObject?, k: String, def: Long): Long = f?.optJSONObject(k)?.optString("integerValue")?.toLongOrNull() ?: def

    private fun adToFs(x: Ad) = JSONObject().apply {
        put("id", JSONObject().put("stringValue", x.id))
        put("title", JSONObject().put("stringValue", x.title))
        put("desc", JSONObject().put("stringValue", x.desc))
        put("mainCat", JSONObject().put("stringValue", x.mainCat))
        put("subCat", JSONObject().put("stringValue", x.subCat))
        put("province", JSONObject().put("stringValue", x.province))
        put("city", JSONObject().put("stringValue", x.city))
        put("price", JSONObject().put("stringValue", x.price))
        put("condition", JSONObject().put("stringValue", x.condition))
        put("phone", JSONObject().put("stringValue", x.phone))
        put("seller", JSONObject().put("stringValue", x.seller))
        val arr = JSONArray(); x.images.forEach { arr.put(JSONObject().put("stringValue", it)) }
        put("images", JSONObject().put("arrayValue", JSONObject().put("values", arr)))
        put("pkg", JSONObject().put("stringValue", x.pkg))
        put("status", JSONObject().put("stringValue", x.status))
        put("expiresAt", JSONObject().put("integerValue", x.expiresAt.toString()))
    }

    private fun fsToAd(doc: JSONObject): Ad? {
        val idFromName = doc.optString("name").substringAfterLast("/")
        val f = doc.optJSONObject("fields") ?: return null
        val imgs = mutableListOf<String>()
        val arr = f.optJSONObject("images")?.optJSONObject("arrayValue")?.optJSONArray("values")
        if (arr != null) for (i in 0 until arr.length()) arr.optJSONObject(i)?.optString("stringValue")?.takeIf { it.isNotBlank() }?.let { imgs.add(it) }
        return Ad(
            id = fsStr(f, "id").ifBlank { idFromName },
            title = fsStr(f, "title"),
            desc = fsStr(f, "desc"),
            mainCat = fsStr(f, "mainCat").ifBlank { "JOBS" },
            subCat = fsStr(f, "subCat").ifBlank { "Other" },
            province = fsStr(f, "province").ifBlank { PROVINCES.first() },
            city = fsStr(f, "city").ifBlank { "Colombo (කොළඹ)" },
            price = fsStr(f, "price").ifBlank { "Negotiable" },
            condition = fsStr(f, "condition").ifBlank { "New" },
            phone = fsStr(f, "phone"),
            seller = fsStr(f, "seller").ifBlank { "Seller" },
            images = imgs,
            pkg = fsStr(f, "pkg").ifBlank { "free" },
            status = fsStr(f, "status").ifBlank { "active" },
            expiresAt = fsLong(f, "expiresAt", System.currentTimeMillis() + 604800000L)
        )
    }

    private fun promoToFs(p: PromoAlert) = JSONObject().apply {
        put("id", JSONObject().put("stringValue", p.id))
        put("title", JSONObject().put("stringValue", p.title))
        put("desc", JSONObject().put("stringValue", p.desc))
        put("photo", JSONObject().put("stringValue", p.photo))
        put("price", JSONObject().put("stringValue", p.price))
        put("createdAt", JSONObject().put("integerValue", p.createdAt.toString()))
    }

    private fun fsToPromo(doc: JSONObject): PromoAlert? {
        val idFromName = doc.optString("name").substringAfterLast("/")
        val f = doc.optJSONObject("fields") ?: return null
        val t = fsStr(f, "title"); if (t.isBlank()) return null
        return PromoAlert(fsStr(f, "id").ifBlank { idFromName }, t, fsStr(f, "desc"), fsStr(f, "photo"), fsStr(f, "price"), fsLong(f, "createdAt", System.currentTimeMillis()))
    }

    private fun payToFs(p: PayRec) = JSONObject().apply {
        put("id", JSONObject().put("stringValue", p.id))
        put("adId", JSONObject().put("stringValue", p.adId))
        put("title", JSONObject().put("stringValue", p.title))
        put("pkg", JSONObject().put("stringValue", p.pkg))
        put("amount", JSONObject().put("integerValue", p.amount.toString()))
        put("status", JSONObject().put("stringValue", p.status))
        put("ref", JSONObject().put("stringValue", p.ref))
    }

    private fun fsToPay(doc: JSONObject): PayRec? {
        val idFromName = doc.optString("name").substringAfterLast("/")
        val f = doc.optJSONObject("fields") ?: return null
        return PayRec(fsStr(f, "id").ifBlank { idFromName }, fsStr(f, "adId"), fsStr(f, "title"), fsStr(f, "pkg").ifBlank { "basic" }, fsLong(f, "amount", 300L).toInt(), fsStr(f, "status").ifBlank { "pending" }, fsStr(f, "ref"))
    }

    private fun pushAd(ad: Ad) { thread { httpSend("$BASE_URL/ads/${ad.id}?key=$API_KEY", "PATCH", JSONObject().put("fields", adToFs(ad)).toString()) } }
    private fun delAdCloud(id: String) { thread { httpSend("$BASE_URL/ads/$id?key=$API_KEY", "DELETE") } }
    private fun pushPromo(p: PromoAlert) { thread { httpSend("$BASE_URL/promos/${p.id}?key=$API_KEY", "PATCH", JSONObject().put("fields", promoToFs(p)).toString()) } }
    private fun pushPay(p: PayRec) { thread { httpSend("$BASE_URL/payments/${p.id}?key=$API_KEY", "PATCH", JSONObject().put("fields", payToFs(p)).toString()) } }

    fun syncAll(c: Context) {
        thread {
            try {
                val adsJson = httpGet("$BASE_URL/ads?key=$API_KEY")
                if (adsJson != null) {
                    val arr = JSONObject(adsJson).optJSONArray("documents")
                    if (arr != null && arr.length() > 0) {
                        val cloud = mutableListOf<Ad>()
                        for (i in 0 until arr.length()) arr.optJSONObject(i)?.let { fsToAd(it) }?.let { cloud.add(it) }
                        if (cloud.isNotEmpty()) {
                            val local = getAds(c).associateBy { it.id }.toMutableMap()
                            cloud.forEach { local[it.id] = it }
                            saveAds(c, local.values.sortedByDescending { it.expiresAt })
                        }
                    } else if (arr != null && arr.length() == 0) {
                        getAds(c).forEach { pushAd(it) }
                    }
                }
                val promosJson = httpGet("$BASE_URL/promos?key=$API_KEY")
                if (promosJson != null) {
                    val arr = JSONObject(promosJson).optJSONArray("documents")
                    if (arr != null && arr.length() > 0) {
                        val cloud = mutableListOf<PromoAlert>()
                        for (i in 0 until arr.length()) arr.optJSONObject(i)?.let { fsToPromo(it) }?.let { cloud.add(it) }
                        if (cloud.isNotEmpty()) {
                            val local = getPromos(c).associateBy { it.id }.toMutableMap()
                            cloud.forEach { local[it.id] = it }
                            savePromos(c, local.values.sortedByDescending { it.createdAt })
                        }
                    }
                }
                val paysJson = httpGet("$BASE_URL/payments?key=$API_KEY")
                if (paysJson != null) {
                    val arr = JSONObject(paysJson).optJSONArray("documents")
                    if (arr != null && arr.length() > 0) {
                        val cloud = mutableListOf<PayRec>()
                        for (i in 0 until arr.length()) arr.optJSONObject(i)?.let { fsToPay(it) }?.let { cloud.add(it) }
                        if (cloud.isNotEmpty()) {
                            val local = getPayments(c).associateBy { it.id }.toMutableMap()
                            cloud.forEach { local[it.id] = it }
                            savePayments(c, local.values.sortedBy { it.id })
                        }
                    }
                }
                syncTick++
            } catch (_: Exception) {}
        }
    }

    // --- Local + Cloud CRUD ---
    fun getUser(c: Context): UserProfile {
        val r = sp(c).getString("user", null) ?: return UserProfile()
        return try {
            val o = JSONObject(r)
            val ph = o.optString("phone"); val em = o.optString("email")
            UserProfile(o.optString("name"), ph, em, o.optBoolean("isLoggedIn"), isOwnerCred(ph) || isOwnerCred(em))
        } catch (_: Exception) { UserProfile() }
    }
    fun saveUser(c: Context, u: UserProfile) {
        val owner = isOwnerCred(u.phone) || isOwnerCred(u.email)
        val f = u.copy(isOwner = owner)
        sp(c).edit().putString("user", JSONObject().apply {
            put("name",f.name); put("phone",f.phone); put("email",f.email); put("isLoggedIn",f.isLoggedIn); put("isOwner",f.isOwner)
        }.toString()).apply()
    }

    fun getOwnerProfile(c: Context): OwnerProfile {
        val r = sp(c).getString("owner_prof", null) ?: return OwnerProfile()
        return try { val o = JSONObject(r); OwnerProfile(o.optString("name","Owner"), o.optString("photo",""), o.optString("pass","1234"), o.optString("desc","")) } catch (_: Exception) { OwnerProfile() }
    }
    fun saveOwnerProfile(c: Context, p: OwnerProfile) {
        sp(c).edit().putString("owner_prof", JSONObject().apply { put("name",p.name); put("photo",p.photo); put("pass",p.pass); put("desc",p.desc) }.toString()).apply()
    }

    private fun seedAds() = listOf(
        Ad("s1","Delivery Driver","Colombo 07 අවට බඩු බෙදාහැරීමට රියදුරෙක් අවශ්‍යයි.","JOBS","Driver","Western (බස්නාහිර)","Colombo (කොළඹ)","Rs. 70,000","Full Time","0771234567","Lanka Logistics", emptyList(),"premium"),
        Ad("s2","Toyota Vitz 2016","හොඳ තත්වයේ කාර් එකක් විකිණීමට ඇත.","VEHICLES","Cars","Western (බස්නාහිර)","Maharagama (මහරගම)","Rs. 5,450,000","Used","0712345678","Kasun Perera", emptyList(),"premium"),
        Ad("s3","Galaxy S23 Ultra 256GB","Brand new sealed pack. 1 Year warranty.","PHONES","Smartphones","Western (බස්නාහිර)","Wattala (වත්තල)","Rs. 265,000","New","0779998888","MobileHub LK", emptyList(),"basic"),
        Ad("s4","3 Seater Sofa Set","ලී රාමුව සහිත ලස්සන සෝෆා සෙට් එකක්.","HOME_GOODS","Furniture","Central (මධ්‍යම)","Kandy (මහනුවර)","Rs. 85,000","New","0719876543","Kandy Furniture", emptyList(),"basic"),
        Ad("s5","House for Sale - Galle","Galle නගරයට ආසන්නව නිවසක්. Clear deeds.","PROPERTY","Houses for Sale","Southern (දකුණු)","Galle (ගාල්ල)","Rs. 18,500,000","Used","0765551234","Southern Lands", emptyList(),"free")
    )
    fun getAds(c: Context): List<Ad> {
        val r = sp(c).getString("ads", null)
        if (r.isNullOrBlank()) { val s = seedAds(); saveAds(c, s); return s }
        return try {
            val a = JSONArray(r)
            (0 until a.length()).map {
                val o = a.getJSONObject(it)
                val imgs = mutableListOf<String>()
                val ia = o.optJSONArray("images")
                if (ia != null) for (i in 0 until ia.length()) imgs.add(ia.getString(i))
                Ad(o.optString("id"),o.optString("title"),o.optString("desc"),o.optString("mainCat","JOBS"),o.optString("subCat","Other"),o.optString("province"),o.optString("city"),o.optString("price"),o.optString("condition"),o.optString("phone"),o.optString("seller"),imgs,o.optString("pkg","free"),o.optString("status","active"),o.optLong("expiresAt",System.currentTimeMillis()+604800000L))
            }
        } catch (_: Exception) { seedAds() }
    }
    fun saveAds(c: Context, list: List<Ad>) {
        val a = JSONArray()
        list.forEach { x -> a.put(JSONObject().apply {
            put("id",x.id); put("title",x.title); put("desc",x.desc); put("mainCat",x.mainCat); put("subCat",x.subCat)
            put("province",x.province); put("city",x.city); put("price",x.price); put("condition",x.condition)
            put("phone",x.phone); put("seller",x.seller); put("images",JSONArray(x.images)); put("pkg",x.pkg); put("status",x.status); put("expiresAt",x.expiresAt)
        }) }
        sp(c).edit().putString("ads", a.toString()).apply()
    }
    fun addAd(c: Context, ad: Ad) { val l = getAds(c).toMutableList(); l.add(0, ad); saveAds(c, l); pushAd(ad) }
    fun updateAd(c: Context, ad: Ad) { saveAds(c, getAds(c).map { if (it.id == ad.id) ad else it }); pushAd(ad) }
    fun deleteAd(c: Context, id: String) { saveAds(c, getAds(c).filterNot { it.id == id }); delAdCloud(id) }

    fun saveLocalImage(c: Context, uri: Uri): String {
        return try {
            val f = File(File(c.filesDir, "imgs").apply { mkdirs() }, "i_${System.currentTimeMillis()}.jpg")
            c.contentResolver.openInputStream(uri)?.use { inp -> f.outputStream().use { out -> inp.copyTo(out) } }
            f.absolutePath
        } catch (_: Exception) { uri.toString() }
    }

    fun getPromos(c: Context): List<PromoAlert> {
        val r = sp(c).getString("promos", null) ?: return emptyList()
        return try {
            val a = JSONArray(r)
            (0 until a.length()).map { val o = a.getJSONObject(it); PromoAlert(o.optString("id"), o.optString("title"), o.optString("desc"), o.optString("photo"), o.optString("price"), o.optLong("createdAt")) }
        } catch (_: Exception) { emptyList() }
    }
    fun savePromos(c: Context, list: List<PromoAlert>) {
        val a = JSONArray()
        list.forEach { p -> a.put(JSONObject().apply { put("id",p.id); put("title",p.title); put("desc",p.desc); put("photo",p.photo); put("price",p.price); put("createdAt",p.createdAt) }) }
        sp(c).edit().putString("promos", a.toString()).apply()
    }
    fun addPromoAndNotify(c: Context, p: PromoAlert) {
        val l = getPromos(c).toMutableList(); l.add(0, p); savePromos(c, l); pushPromo(p)
        NotificationHelper.show(c, "📢 ${p.title}", p.desc.ifBlank { p.price })
        addInbox(c, InboxMsg(p.id, p.title, "👑 Owner Promo", p.desc.ifBlank { p.price }, isPromo = true))
    }

    fun getInbox(c: Context): List<InboxMsg> {
        val r = sp(c).getString("inbox", null) ?: return emptyList()
        return try { val a = JSONArray(r); (0 until a.length()).map { val o = a.getJSONObject(it); InboxMsg(o.optString("id"),o.optString("title"),o.optString("from"),o.optString("msg"),o.optBoolean("isPromo"),o.optBoolean("isRead")) } } catch (_: Exception) { emptyList() }
    }
    fun saveInbox(c: Context, list: List<InboxMsg>) {
        val a = JSONArray(); list.forEach { m -> a.put(JSONObject().apply { put("id",m.id); put("title",m.title); put("from",m.from); put("msg",m.msg); put("isPromo",m.isPromo); put("isRead",m.isRead) }) }
        sp(c).edit().putString("inbox", a.toString()).apply()
    }
    fun addInbox(c: Context, m: InboxMsg) { val l = getInbox(c).toMutableList(); l.add(0, m); saveInbox(c, l) }
    fun unreadCount(c: Context) = getInbox(c).count { !it.isRead }
    fun markAllRead(c: Context) { saveInbox(c, getInbox(c).map { it.copy(isRead = true) }) }

    fun getPayments(c: Context): List<PayRec> {
        val r = sp(c).getString("pays", null) ?: return emptyList()
        return try { val a = JSONArray(r); (0 until a.length()).map { val o = a.getJSONObject(it); PayRec(o.optString("id"),o.optString("adId"),o.optString("title"),o.optString("pkg"),o.optInt("amount"),o.optString("status"),o.optString("ref")) } } catch (_: Exception) { emptyList() }
    }
    fun savePayments(c: Context, l: List<PayRec>) {
        val a = JSONArray(); l.forEach { p -> a.put(JSONObject().apply { put("id",p.id); put("adId",p.adId); put("title",p.title); put("pkg",p.pkg); put("amount",p.amount); put("status",p.status); put("ref",p.ref) }) }
        sp(c).edit().putString("pays", a.toString()).apply()
        l.forEach { pushPay(it) }
    }
    fun addPayment(c: Context, p: PayRec) { val l = getPayments(c).toMutableList(); l.add(0, p); savePayments(c, l) }

    fun addReport(c: Context, r: ReportRec) {
        val l = getReports(c).toMutableList(); l.add(0, r)
        val a = JSONArray(); l.forEach { x -> a.put(JSONObject().apply { put("id",x.id); put("adId",x.adId); put("title",x.title); put("reason",x.reason) }) }
        sp(c).edit().putString("reps", a.toString()).apply()
    }
    fun getReports(c: Context): List<ReportRec> {
        val r = sp(c).getString("reps", null) ?: return emptyList()
        return try { val a = JSONArray(r); (0 until a.length()).map { val o = a.getJSONObject(it); ReportRec(o.optString("id"),o.optString("adId"),o.optString("title"),o.optString("reason")) } } catch (_: Exception) { emptyList() }
    }

    fun getBank(c: Context): BankInfo {
        val r = sp(c).getString("bank", null) ?: return BankInfo()
        return try { val o = JSONObject(r); BankInfo(o.optString("bank","Bank of Ceylon (BOC)"),o.optString("name","LK Market & Jobs"),o.optString("acc","0011223344"),o.optString("branch","Colombo")) } catch (_: Exception) { BankInfo() }
    }
    fun saveBank(c: Context, b: BankInfo) { sp(c).edit().putString("bank", JSONObject().apply { put("bank",b.bank); put("name",b.name); put("acc",b.acc); put("branch",b.branch) }.toString()).apply() }
}
