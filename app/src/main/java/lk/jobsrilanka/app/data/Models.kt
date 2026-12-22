package lk.jobsrilanka.app.data

data class Ad(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val mainCategory: String = "JOBS",
    val subCategory: String = "Driver",
    val province: String = "Western (බස්නාහිර)",
    val city: String = "Colombo (කොළඹ)",
    val priceText: String = "Negotiable",
    val condition: String = "New",
    val contactPhone: String = "",
    val userName: String = "Seller",
    val images: List<String> = emptyList(),
    val packageType: String = "free",
    val status: String = "active",
    val expiresAt: Long = System.currentTimeMillis() + 7L * 24 * 3600 * 1000,
    val viewCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

data class PaymentRecord(
    val id: String = "", val adId: String = "", val adTitle: String = "",
    val userName: String = "", val packageType: String = "basic",
    val amount: Int = 300, val status: String = "pending",
    val reference: String = "", val createdAt: Long = System.currentTimeMillis()
)

data class ReportRecord(
    val id: String = "", val adId: String = "", val adTitle: String = "",
    val reason: String = "", val resolved: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class InboxMessage(
    val id: String = "",
    val adId: String = "",
    val adTitle: String = "",
    val fromName: String = "Guest",
    val fromContact: String = "",
    val message: String = "",
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class UserProfile(
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val isLoggedIn: Boolean = false,
    val isOwner: Boolean = false
)

data class BankSettings(
    val bankName: String = "Bank of Ceylon (BOC)",
    val accountName: String = "LK Market & Jobs (Pvt) Ltd",
    val accountNumber: String = "0011223344",
    val branch: String = "Colombo"
)

data class JobPackage(val id: String, val name: String, val price: Int, val days: Int, val desc: String)
data class MainCategory(val id: String, val title: String, val emoji: String)

val MAIN_CATEGORIES = listOf(
    MainCategory("JOBS", "රැකියා", "💼"),
    MainCategory("VEHICLES", "වාහන", "🚗"),
    MainCategory("PROPERTY", "ඉඩම්/නිවාස", "🏠"),
    MainCategory("HOME_GOODS", "ගෙදර බඩු", "🛋️"),
    MainCategory("PHONES", "පෝන්/ගැජට්", "📱"),
    MainCategory("OTHERS", "වෙනත්", "📦")
)

val SUB_CATEGORIES: Map<String, List<String>> = mapOf(
    "JOBS" to listOf("Driver", "Office / Admin", "Retail / Shop", "Hotel / Restaurant", "Construction", "IT / Tech", "Teaching", "Security", "Sales", "Other"),
    "VEHICLES" to listOf("Cars", "Motorbikes", "Three Wheelers", "Vans", "Lorries / Trucks", "Buses", "Spare Parts", "Other Vehicles"),
    "PROPERTY" to listOf("Houses for Sale", "Land for Sale", "House Rent", "Annex / Room", "Commercial Property", "Apartment"),
    "HOME_GOODS" to listOf("Furniture", "Fridge / Freezer", "Washing Machine", "TV / Audio", "Kitchen Items", "Beds / Mattress", "Home Decor"),
    "PHONES" to listOf("Smartphones", "Feature Phones", "Laptops / Computers", "TVs", "Accessories", "Cameras", "Smart Watches"),
    "OTHERS" to listOf("Services", "Pets", "Education", "Events", "Fashion", "Other")
)

val PACKAGES = listOf(
    JobPackage("free", "Free", 0, 7, "දින 7 සඳහා නොමිලේ පෙන්වීම"),
    JobPackage("basic", "Basic", 300, 30, "දින 30 සඳහා විශේෂ පෙන්වීම"),
    JobPackage("premium", "Premium", 1000, 60, "දින 60 + ඉහළටම පෙන්වීම")
)

val PROVINCES = listOf(
    "Western (බස්නාහිර)", "Central (මධ්‍යම)", "Southern (දකුණු)",
    "Northern (උතුරු)", "Eastern (නැගෙනහිර)", "North Western (වයඹ)",
    "North Central (උතුරු මැද)", "Uva (ඌව)", "Sabaragamuwa (සබරගමුව)"
)

val PROVINCE_CITIES: Map<String, List<String>> = mapOf(
    "Western (බස්නාහිර)" to listOf("Colombo (කොළඹ)", "Negombo (මීගමුව)", "Gampaha (ගම්පහ)", "Kalutara (කළුතර)", "Moratuwa (මොරටුව)", "Panadura (පානදුර)", "Wattala (වත්තල)", "Ja-Ela (ජා-ඇල)", "Maharagama (මහරගම)", "Homagama (හෝමාගම)", "Horana (හොරණ)", "Beruwala (බේරුවල)"),
    "Central (මධ්‍යම)" to listOf("Kandy (මහනුවර)", "Matale (මාතලේ)", "Nuwara Eliya (නුවරඑළිය)", "Gampola (ගම්පොල)", "Nawalapitiya (නාවලපිටිය)", "Peradeniya (පේරාදෙණිය)", "Dambulla (දඹුල්ල)", "Hatton (හැටන්)", "Kundasale (කුණ්ඩසාලේ)", "Digana (දිගන)"),
    "Southern (දකුණු)" to listOf("Galle (ගාල්ල)", "Matara (මාතර)", "Hambantota (හම්බන්තොට)", "Tangalle (තංගල්ල)", "Weligama (වැලිගම)", "Hikkaduwa (හික්කඩුව)", "Ambalangoda (අම්බලන්ගොඩ)", "Elpitiya (ඇල්පිටිය)", "Tissamaharama (තිස්සමහාරාමය)", "Dikwella (දික්වැල්ල)"),
    "Northern (උතුරු)" to listOf("Jaffna (යාපනය)", "Kilinochchi (කිලිනොච්චිය)", "Mannar (මන්නාරම)", "Vavuniya (වවුනියාව)", "Mullaitivu (මුලතිව්)", "Point Pedro (පේදුරුතුඩුව)", "Chavakachcheri (චාවකච්චේරි)", "Kankesanthurai (කන්කසන්තුරේ)"),
    "Eastern (නැගෙනහිර)" to listOf("Trincomalee (ත්‍රිකුණාමලය)", "Batticaloa (මඩකලපුව)", "Ampara (අම්පාර)", "Kalmunai (කල්මුනේ)", "Kattankudy (කාත්තාන්කුඩි)", "Eravur (ඒරාවූර්)", "Kinniya (කින්නියා)", "Akkaraipattu (අක්කරෙයිපත්තු)", "Pottuvil (පොතුවිල්)"),
    "North Western (වයඹ)" to listOf("Kurunegala (කුරුණෑගල)", "Puttalam (පුත්තලම)", "Chilaw (හලාවත)", "Kuliyapitiya (කුලියාපිටිය)", "Nikaweratiya (නිකවැරටිය)", "Maho (මහව)", "Wennappuwa (වෙන්නප්පුව)", "Marawila (මාරවිල)", "Kalpitiya (කල්පිටිය)"),
    "North Central (උතුරු මැද)" to listOf("Anuradhapura (අනුරාධපුරය)", "Polonnaruwa (පොළොන්නරුව)", "Medawachchiya (මැදවච්චිය)", "Kekirawa (කැකිරාව)", "Thambuttegama (තඹුත්තේගම)", "Habarana (හබරණ)", "Hingurakgoda (හිඟුරක්ගොඩ)"),
    "Uva (ඌව)" to listOf("Badulla (බදුල්ල)", "Bandarawela (බණ්ඩාරවෙල)", "Haputale (හපුතලේ)", "Welimada (වැලිමඩ)", "Ella (ඇල්ල)", "Mahiyanganaya (මහියංගණය)", "Passara (පස්සර)", "Diyatalawa (දියතලාව)"),
    "Sabaragamuwa (සබරගමුව)" to listOf("Ratnapura (රත්නපුර)", "Kegalle (කෑගල්ල)", "Embilipitiya (ඇඹිලිපිටිය)", "Balangoda (බලංගොඩ)", "Pelmadulla (පැල්මඩුල්ල)", "Mawanella (මාවනැල්ල)", "Warakapola (වරකාපොල)", "Ruwanwella (රුවන්වැල්ල)")
)
