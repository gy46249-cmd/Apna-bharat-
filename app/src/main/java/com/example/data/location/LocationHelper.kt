package com.example.data.location

import android.annotation.SuppressLint
import android.content.Context
import com.example.data.local.AppLanguage
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

data class IndianState(
    val nameEn: String,
    val nameHi: String
)

data class IndianDistrict(
    val nameEn: String,
    val nameHi: String,
    val stateEn: String,
    val stateHi: String
)

data class IndianCity(
    val nameEn: String,
    val nameHi: String,
    val districtEn: String,
    val districtHi: String,
    val state: String,
    val stateHi: String,
    val latitude: Double,
    val longitude: Double
)

data class LocationFilter(
    val state: String = IndianCities.ALL_INDIA,
    val district: String = IndianCities.ALL,
    val city: String = IndianCities.ALL
) {
    val isAllIndia: Boolean get() = state == IndianCities.ALL_INDIA || state.isBlank()
}

data class LocationSearchResult(
    val states: List<IndianState>,
    val districts: List<IndianDistrict>,
    val cities: List<IndianCity>
)

object IndianCities {
    const val ALL_INDIA = "All India"
    const val ALL = "All"

    val all: List<IndianCity> = listOf(
        // --- Delhi NCR ---
        IndianCity("Delhi NCR", "दिल्ली एनसीआर", "New Delhi", "नई दिल्ली", "Delhi", "दिल्ली", 28.6139, 77.2090),
        IndianCity("Connaught Place", "कनॉट प्लेस", "New Delhi", "नई दिल्ली", "Delhi", "दिल्ली", 28.6315, 77.2167),
        IndianCity("Dwarka", "द्वारका", "South West Delhi", "दक्षिण पश्चिम दिल्ली", "Delhi", "दिल्ली", 28.5921, 77.0460),
        IndianCity("Rohini", "रोहिणी", "North West Delhi", "उत्तर पश्चिम दिल्ली", "Delhi", "दिल्ली", 28.7495, 77.0565),
        IndianCity("Saket", "साकेत", "South Delhi", "दक्षिण दिल्ली", "Delhi", "दिल्ली", 28.5245, 77.2066),
        IndianCity("Shahdara", "शाहदरा", "Shahdara", "शाहदरा", "Delhi", "दिल्ली", 28.6731, 77.2891),

        // --- Uttar Pradesh ---
        IndianCity("Lucknow", "लखनऊ", "Lucknow", "लखनऊ", "Uttar Pradesh", "उत्तर प्रदेश", 26.8467, 80.9462),
        IndianCity("Gomti Nagar", "गोमती नगर", "Lucknow", "लखनऊ", "Uttar Pradesh", "उत्तर प्रदेश", 26.8500, 81.0000),
        IndianCity("Malihabad", "मलिहाबाद", "Lucknow", "लखनऊ", "Uttar Pradesh", "उत्तर प्रदेश", 26.9182, 80.7069),
        IndianCity("Varanasi", "वाराणसी", "Varanasi", "वाराणसी", "Uttar Pradesh", "उत्तर प्रदेश", 25.3176, 82.9739),
        IndianCity("Ramnagar", "रामनगर", "Varanasi", "वाराणसी", "Uttar Pradesh", "उत्तर प्रदेश", 25.2740, 83.0258),
        IndianCity("Prayagraj", "प्रयागराज", "Prayagraj", "प्रयागराज", "Uttar Pradesh", "उत्तर प्रदेश", 25.4358, 81.8463),
        IndianCity("Phulpur", "फूलपुर", "Prayagraj", "प्रयागराज", "Uttar Pradesh", "उत्तर प्रदेश", 25.5528, 82.0940),
        IndianCity("Kanpur", "कानपुर", "Kanpur Nagar", "कानपुर नगर", "Uttar Pradesh", "उत्तर प्रदेश", 26.4499, 80.3319),
        IndianCity("Bilhaur", "बिल्हौर", "Kanpur Nagar", "कानपुर नगर", "Uttar Pradesh", "उत्तर प्रदेश", 26.8350, 80.0650),
        IndianCity("Agra", "आगरा", "Agra", "आगरा", "Uttar Pradesh", "उत्तर प्रदेश", 27.1767, 78.0081),
        IndianCity("Fatehpur Sikri", "फतेहपुर सीकरी", "Agra", "आगरा", "Uttar Pradesh", "उत्तर प्रदेश", 27.0945, 77.6679),
        IndianCity("Noida", "नोएडा", "Gautam Buddha Nagar", "गौतम बुद्ध नगर", "Uttar Pradesh", "उत्तर प्रदेश", 28.5355, 77.3910),
        IndianCity("Greater Noida", "ग्रेटर नोएडा", "Gautam Buddha Nagar", "गौतम बुद्ध नगर", "Uttar Pradesh", "उत्तर प्रदेश", 28.4744, 77.5040),
        IndianCity("Ghaziabad", "गाज़ियाबाद", "Ghaziabad", "गाज़ियाबाद", "Uttar Pradesh", "उत्तर प्रदेश", 28.6692, 77.4538),
        IndianCity("Meerut", "मेरठ", "Meerut", "मेरठ", "Uttar Pradesh", "उत्तर प्रदेश", 28.9845, 77.7064),
        IndianCity("Gorakhpur", "गोरखपुर", "Gorakhpur", "गोरखपुर", "Uttar Pradesh", "उत्तर प्रदेश", 26.7606, 83.3732),
        IndianCity("Ayodhya", "अयोध्या", "Ayodhya", "अयोध्या", "Uttar Pradesh", "उत्तर प्रदेश", 26.7922, 82.1998),
        IndianCity("Mathura", "मथुरा", "Mathura", "मथुरा", "Uttar Pradesh", "उत्तर प्रदेश", 27.4924, 77.6737),
        IndianCity("Vrindavan", "वृंदावन", "Mathura", "मथुरा", "Uttar Pradesh", "उत्तर प्रदेश", 27.5650, 77.6593),
        IndianCity("Jhansi", "झांसी", "Jhansi", "झांसी", "Uttar Pradesh", "उत्तर प्रदेश", 25.4484, 78.5685),
        IndianCity("Moradabad", "मुरादाबाद", "Moradabad", "मुरादाबाद", "Uttar Pradesh", "उत्तर प्रदेश", 28.8386, 78.7733),
        IndianCity("Bareilly", "बरेली", "Bareilly", "बरेली", "Uttar Pradesh", "उत्तर प्रदेश", 28.3670, 79.4304),

        // --- Rajasthan ---
        IndianCity("Jaipur", "जयपुर", "Jaipur", "जयपुर", "Rajasthan", "राजस्थान", 26.9124, 75.7873),
        IndianCity("Chomu", "चौमूं", "Jaipur", "जयपुर", "Rajasthan", "राजस्थान", 27.1631, 75.7244),
        IndianCity("Jodhpur", "जोधपुर", "Jodhpur", "जोधपुर", "Rajasthan", "राजस्थान", 26.2389, 73.0243),
        IndianCity("Udaipur", "उदयपुर", "Udaipur", "उदयपुर", "Rajasthan", "राजस्थान", 24.5854, 73.7125),
        IndianCity("Kota", "कोटा", "Kota", "कोटा", "Rajasthan", "राजस्थान", 25.2138, 75.8648),
        IndianCity("Ajmer", "अजमेर", "Ajmer", "अजमेर", "Rajasthan", "राजस्थान", 26.4499, 74.6399),
        IndianCity("Pushkar", "पुष्कर", "Ajmer", "अजमेर", "Rajasthan", "राजस्थान", 26.4897, 74.5511),
        IndianCity("Bikaner", "बीकानेर", "Bikaner", "बीकानेर", "Rajasthan", "राजस्थान", 28.0229, 73.3119),
        IndianCity("Alwar", "अलवर", "Alwar", "अलवर", "Rajasthan", "राजस्थान", 27.5530, 76.6346),

        // --- Maharashtra ---
        IndianCity("Mumbai", "मुंबई", "Mumbai Suburban", "मुंबई उपनगर", "Maharashtra", "महाराष्ट्र", 19.0760, 72.8777),
        IndianCity("Andheri", "अंधेरी", "Mumbai Suburban", "मुंबई उपनगर", "Maharashtra", "महाराष्ट्र", 19.1136, 72.8697),
        IndianCity("Pune", "पुणे", "Pune", "पुणे", "Maharashtra", "महाराष्ट्र", 18.5204, 73.8567),
        IndianCity("Pimpri-Chinchwad", "पिंपरी-चिंचवड़", "Pune", "पुणे", "Maharashtra", "महाराष्ट्र", 18.6298, 73.7997),
        IndianCity("Baramati", "बारामती", "Pune", "पुणे", "Maharashtra", "महाराष्ट्र", 18.1507, 74.5768),
        IndianCity("Nagpur", "नागपुर", "Nagpur", "नागपुर", "Maharashtra", "महाराष्ट्र", 21.1458, 79.0882),
        IndianCity("Nashik", "नाशिक", "Nashik", "नाशिक", "Maharashtra", "महाराष्ट्र", 19.9975, 73.7898),
        IndianCity("Thane", "ठाणे", "Thane", "ठाणे", "Maharashtra", "महाराष्ट्र", 19.2183, 72.9781),
        IndianCity("Kalyan", "कल्याण", "Thane", "ठाणे", "Maharashtra", "महाराष्ट्र", 19.2403, 73.1305),
        IndianCity("Chhatrapati Sambhajinagar", "छत्रपति संभाजीनगर", "Chhatrapati Sambhajinagar", "छत्रपति संभाजीनगर", "Maharashtra", "महाराष्ट्र", 19.8762, 75.3433),
        IndianCity("Kolhapur", "कोल्हापुर", "Kolhapur", "कोल्हापुर", "Maharashtra", "महाराष्ट्र", 16.7050, 74.2433),

        // --- Bihar ---
        IndianCity("Patna", "पटना", "Patna", "पटना", "Bihar", "बिहार", 25.5941, 85.1376),
        IndianCity("Danapur", "दानापुर", "Patna", "पटना", "Bihar", "बिहार", 25.6350, 85.0445),
        IndianCity("Gaya", "गया", "Gaya", "गया", "Bihar", "बिहार", 24.7914, 85.0002),
        IndianCity("Bodh Gaya", "बोधगया", "Gaya", "गया", "Bihar", "बिहार", 24.6961, 84.9870),
        IndianCity("Muzaffarpur", "मुजफ्फरपुर", "Muzaffarpur", "मुजफ्फरपुर", "Bihar", "बिहार", 26.1209, 85.3647),
        IndianCity("Bhagalpur", "भागलपुर", "Bhagalpur", "भागलपुर", "Bihar", "बिहार", 25.2425, 86.9842),
        IndianCity("Darbhanga", "दरभंगा", "Darbhanga", "दरभंगा", "Bihar", "बिहार", 26.1542, 85.8918),
        IndianCity("Purnia", "पूर्णिया", "Purnia", "पूर्णिया", "Bihar", "बिहार", 25.7771, 87.4753),

        // --- Madhya Pradesh ---
        IndianCity("Indore", "इंदौर", "Indore", "इंदौर", "Madhya Pradesh", "मध्य प्रदेश", 22.7196, 75.8577),
        IndianCity("Mhow", "महू", "Indore", "इंदौर", "Madhya Pradesh", "मध्य प्रदेश", 22.5524, 75.7565),
        IndianCity("Bhopal", "भोपाल", "Bhopal", "भोपाल", "Madhya Pradesh", "मध्य प्रदेश", 23.2599, 77.4126),
        IndianCity("Jabalpur", "जबलपुर", "Jabalpur", "जबलपुर", "Madhya Pradesh", "मध्य प्रदेश", 23.1815, 79.9864),
        IndianCity("Gwalior", "ग्वालियर", "Gwalior", "ग्वालियर", "Madhya Pradesh", "मध्य प्रदेश", 26.2183, 78.1828),
        IndianCity("Ujjain", "उज्जैन", "Ujjain", "उज्जैन", "Madhya Pradesh", "मध्य प्रदेश", 23.1765, 75.7885),
        IndianCity("Rewa", "रीवा", "Rewa", "रीवा", "Madhya Pradesh", "मध्य प्रदेश", 24.5362, 81.3037),

        // --- Gujarat ---
        IndianCity("Ahmedabad", "अहमदाबाद", "Ahmedabad", "अहमदाबाद", "Gujarat", "गुजरात", 23.0225, 72.5714),
        IndianCity("Sanand", "साणंद", "Ahmedabad", "अहमदाबाद", "Gujarat", "गुजरात", 22.9922, 72.3814),
        IndianCity("Surat", "सूरत", "Surat", "सूरत", "Gujarat", "गुजरात", 21.1702, 72.8311),
        IndianCity("Vadodara", "वडोदरा", "Vadodara", "वडोदरा", "Gujarat", "गुजरात", 22.3072, 73.1812),
        IndianCity("Rajkot", "राजकोट", "Rajkot", "राजकोट", "Gujarat", "गुजरात", 22.3039, 70.8022),
        IndianCity("Gandhinagar", "गांधीनगर", "Gandhinagar", "गांधीनगर", "Gujarat", "गुजरात", 23.2156, 72.6369),

        // --- Karnataka ---
        IndianCity("Bengaluru", "बेंगलुरु", "Bengaluru Urban", "बेंगलुरु शहरी", "Karnataka", "कर्नाटक", 12.9716, 77.5946),
        IndianCity("Yelahanka", "येलहंका", "Bengaluru Urban", "बेंगलुरु शहरी", "Karnataka", "कर्नाटक", 13.1007, 77.5963),
        IndianCity("Mysuru", "मैसूर", "Mysuru", "मैसूर", "Karnataka", "कर्नाटक", 12.2958, 76.6394),
        IndianCity("Mangaluru", "मंगलुरु", "Dakshina Kannada", "दक्षिण कन्नड़", "Karnataka", "कर्नाटक", 12.9141, 74.8560),
        IndianCity("Hubballi", "हुबली", "Dharwad", "धारवाड़", "Karnataka", "कर्नाटक", 15.3647, 75.1240),

        // --- Tamil Nadu ---
        IndianCity("Chennai", "चेन्नई", "Chennai", "चेन्नई", "Tamil Nadu", "तमिलनाडु", 13.0827, 80.2707),
        IndianCity("Coimbatore", "कोयंबटूर", "Coimbatore", "कोयंबटूर", "Tamil Nadu", "तमिलनाडु", 11.0168, 76.9558),
        IndianCity("Madurai", "मदुरै", "Madurai", "मदुरै", "Tamil Nadu", "तमिलनाडु", 9.9252, 78.1198),
        IndianCity("Tiruchirappalli", "तिरुचिरापल्ली", "Tiruchirappalli", "तिरुचिरापल्ली", "Tamil Nadu", "तमिलनाडु", 10.7905, 78.7047),

        // --- Telangana ---
        IndianCity("Hyderabad", "हैदराबाद", "Hyderabad", "हैदराबाद", "Telangana", "तेलंगाना", 17.3850, 78.4867),
        IndianCity("Warangal", "वारंगल", "Warangal", "वारंगल", "Telangana", "तेलंगाना", 17.9689, 79.5941),
        IndianCity("Nizamabad", "निज़ामाबाद", "Nizamabad", "निज़ामाबाद", "Telangana", "तेलंगाना", 18.6725, 78.0941),

        // --- Andhra Pradesh ---
        IndianCity("Visakhapatnam", "विशाखापत्तनम", "Visakhapatnam", "विशाखापत्तनम", "Andhra Pradesh", "आंध्र प्रदेश", 17.6868, 83.2185),
        IndianCity("Vijayawada", "विजयवाड़ा", "NTR", "एनटीआर", "Andhra Pradesh", "आंध्र प्रदेश", 16.5062, 80.6480),
        IndianCity("Tirupati", "तिरुपति", "Tirupati", "तिरुपति", "Andhra Pradesh", "आंध्र प्रदेश", 13.6288, 79.4192),

        // --- West Bengal ---
        IndianCity("Kolkata", "कोलकाता", "Kolkata", "कोलकाता", "West Bengal", "पश्चिम बंगाल", 22.5726, 88.3639),
        IndianCity("Howrah", "हावड़ा", "Howrah", "हावड़ा", "West Bengal", "पश्चिम बंगाल", 22.5958, 88.2636),
        IndianCity("Siliguri", "सिलीगुड़ी", "Darjeeling", "दार्जिलिंग", "West Bengal", "पश्चिम बंगाल", 26.7271, 88.3953),
        IndianCity("Durgapur", "दुर्गापुर", "Paschim Bardhaman", "पश्चिम बर्धमान", "West Bengal", "पश्चिम बंगाल", 23.5204, 87.3119),

        // --- Haryana ---
        IndianCity("Gurugram", "गुरुग्राम", "Gurugram", "गुरुग्राम", "Haryana", "हरियाणा", 28.4595, 77.0266),
        IndianCity("Faridabad", "फरीदाबाद", "Faridabad", "फरीदाबाद", "Haryana", "हरियाणा", 28.4089, 77.3178),
        IndianCity("Karnal", "करनाल", "Karnal", "करनाल", "Haryana", "हरियाणा", 29.6857, 76.9905),
        IndianCity("Hisar", "हिसार", "Hisar", "हिसार", "Haryana", "हरियाणा", 29.1492, 75.7217),
        IndianCity("Rohtak", "रोहतक", "Rohtak", "रोहतक", "Haryana", "हरियाणा", 28.8955, 76.6066),

        // --- Punjab & Chandigarh ---
        IndianCity("Chandigarh", "चंडीगढ़", "Chandigarh", "चंडीगढ़", "Chandigarh", "चंडीगढ़", 30.7333, 76.7794),
        IndianCity("Ludhiana", "लुधियाना", "Ludhiana", "लुधियाना", "Punjab", "पंजाब", 30.9010, 75.8573),
        IndianCity("Amritsar", "अमृतसर", "Amritsar", "अमृतसर", "Punjab", "पंजाब", 31.6340, 74.8723),
        IndianCity("Jalandhar", "जालंधर", "Jalandhar", "जालंधर", "Punjab", "पंजाब", 31.3260, 75.5762),
        IndianCity("Patiala", "पटियाला", "Patiala", "पटियाला", "Punjab", "पंजाब", 30.3398, 76.3869),

        // --- Uttarakhand & Himachal ---
        IndianCity("Dehradun", "देहरादून", "Dehradun", "देहरादून", "Uttarakhand", "उत्तराखंड", 30.3165, 78.0322),
        IndianCity("Haridwar", "हरिद्वार", "Haridwar", "हरिद्वार", "Uttarakhand", "उत्तराखंड", 29.9457, 78.1642),
        IndianCity("Haldwani", "हल्द्वानी", "Nainital", "नैनीताल", "Uttarakhand", "उत्तराखंड", 29.2183, 79.5130),
        IndianCity("Shimla", "शिमला", "Shimla", "शिमला", "Himachal Pradesh", "हिमाचल प्रदेश", 31.1048, 77.1734),
        IndianCity("Dharamshala", "धर्मशाला", "Kangra", "कांगड़ा", "Himachal Pradesh", "हिमाचल प्रदेश", 32.2190, 76.3234),

        // --- Jharkhand & Chhattisgarh ---
        IndianCity("Ranchi", "रांची", "Ranchi", "रांची", "Jharkhand", "झारखंड", 23.3441, 85.3096),
        IndianCity("Jamshedpur", "जमशेदपुर", "East Singhbhum", "पूर्वी सिंहभूम", "Jharkhand", "झारखंड", 22.8046, 86.2029),
        IndianCity("Dhanbad", "धनबाद", "Dhanbad", "धनबाद", "Jharkhand", "झारखंड", 23.7957, 86.4304),
        IndianCity("Raipur", "रायपुर", "Raipur", "रायपुर", "Chhattisgarh", "छत्तीसगढ़", 21.2514, 81.6296),
        IndianCity("Bilaspur", "बिलासपुर", "Bilaspur", "बिलासपुर", "Chhattisgarh", "छत्तीसगढ़", 22.0797, 82.1409),

        // --- Odisha & Kerala ---
        IndianCity("Bhubaneswar", "भुवनेश्वर", "Khordha", "खोर्धा", "Odisha", "ओडिशा", 20.2961, 85.8245),
        IndianCity("Cuttack", "कटक", "Cuttack", "कटक", "Odisha", "ओडिशा", 20.4625, 85.8830),
        IndianCity("Kochi", "कोच्चि", "Ernakulam", "एर्नाकुलम", "Kerala", "केरल", 9.9312, 76.2673),
        IndianCity("Thiruvananthapuram", "तिरुवनंतपुरम", "Thiruvananthapuram", "तिरुवनंतपुरम", "Kerala", "केरल", 8.5241, 76.9366),
        IndianCity("Kozhikode", "कोझिकोड", "Kozhikode", "कोझिकोड", "Kerala", "केरल", 11.2588, 75.7804),

        // --- North East, J&K, Goa ---
        IndianCity("Guwahati", "गुवाहाटी", "Kamrup Metropolitan", "कामरूप महानगर", "Assam", "असम", 26.1445, 91.7362),
        IndianCity("Dibrugarh", "डिब्रूगढ़", "Dibrugarh", "डिब्रूगढ़", "Assam", "असम", 27.4728, 94.9120),
        IndianCity("Srinagar", "श्रीनगर", "Srinagar", "श्रीनगर", "Jammu & Kashmir", "जम्मू और कश्मीर", 34.0837, 74.7973),
        IndianCity("Jammu", "जम्मू", "Jammu", "जम्मू", "Jammu & Kashmir", "जम्मू और कश्मीर", 32.7266, 74.8570),
        IndianCity("Panaji", "पणजी", "North Goa", "उत्तरी गोवा", "Goa", "गोवा", 15.4909, 73.8278),
        IndianCity("Agartala", "अगरतला", "West Tripura", "पश्चिम त्रिपुरा", "Tripura", "त्रिपुरा", 23.8315, 91.2868),
        IndianCity("Imphal", "इम्फाल", "Imphal West", "इम्फाल पश्चिम", "Manipur", "मणिपुर", 24.8170, 93.9368),
        IndianCity("Shillong", "शिलांग", "East Khasi Hills", "पूर्वी खासी हिल्स", "Meghalaya", "मेघालय", 25.5788, 91.8933),
        IndianCity("Gangtok", "गंगटोक", "Gangtok", "गंगटोक", "Sikkim", "सिक्किम", 27.3314, 88.6138),
        IndianCity("Itanagar", "ईटानगर", "Papum Pare", "पापुम पारे", "Arunachal Pradesh", "अरुणाचल प्रदेश", 27.0844, 93.6053),
        IndianCity("Kohima", "कोहिमा", "Kohima", "कोहिमा", "Nagaland", "नागालैंड", 25.6751, 94.1086),
        IndianCity("Aizawl", "आइजोल", "Aizawl", "आइजोल", "Mizoram", "मिजोरम", 23.7271, 92.7176),
        IndianCity("Puducherry", "पुडुचेरी", "Puducherry", "पुडुचेरी", "Puducherry", "पुडुचेरी", 11.9416, 79.8083)
    )

    val states: List<IndianState> by lazy {
        all.distinctBy { it.state }
            .map { IndianState(nameEn = it.state, nameHi = it.stateHi) }
            .sortedBy { it.nameEn }
    }

    val popularCities: List<IndianCity> by lazy {
        val names = listOf(
            "Delhi NCR", "Lucknow", "Jaipur", "Mumbai", "Patna",
            "Bengaluru", "Indore", "Varanasi", "Pune", "Ahmedabad", "Hyderabad", "Kolkata"
        )
        names.mapNotNull { findByName(it) }
    }

    fun findState(name: String): IndianState? =
        states.firstOrNull { it.nameEn.equals(name, ignoreCase = true) || it.nameHi == name }

    fun districtsForState(stateEn: String): List<IndianDistrict> =
        all.filter { it.state.equals(stateEn, ignoreCase = true) }
            .distinctBy { it.districtEn }
            .map { IndianDistrict(it.districtEn, it.districtHi, it.state, it.stateHi) }
            .sortedBy { it.nameEn }

    fun citiesForDistrict(stateEn: String, districtEn: String): List<IndianCity> =
        all.filter {
            it.state.equals(stateEn, ignoreCase = true) &&
                it.districtEn.equals(districtEn, ignoreCase = true)
        }

    fun citiesInState(stateEn: String): List<IndianCity> =
        all.filter { it.state.equals(stateEn, ignoreCase = true) }

    fun findByName(name: String): IndianCity? {
        if (name.isBlank() || name.equals(ALL_INDIA, ignoreCase = true) || name.equals(ALL, ignoreCase = true)) {
            return null
        }
        return all.firstOrNull { it.nameEn.equals(name, ignoreCase = true) || it.nameHi == name }
            ?: all.firstOrNull { it.districtEn.equals(name, ignoreCase = true) || it.districtHi == name }
    }

    fun search(query: String): LocationSearchResult {
        val q = query.trim()
        if (q.isBlank()) return LocationSearchResult(emptyList(), emptyList(), emptyList())
        val matchingStates = states.filter {
            it.nameEn.contains(q, ignoreCase = true) || it.nameHi.contains(q, ignoreCase = true)
        }
        val matchingDistricts = all.distinctBy { "${it.state}|${it.districtEn}" }
            .map { IndianDistrict(it.districtEn, it.districtHi, it.state, it.stateHi) }
            .filter {
                it.nameEn.contains(q, ignoreCase = true) ||
                    it.nameHi.contains(q, ignoreCase = true)
            }
        val matchingCities = all.filter {
            it.nameEn.contains(q, ignoreCase = true) ||
                it.nameHi.contains(q, ignoreCase = true) ||
                it.districtEn.contains(q, ignoreCase = true) ||
                it.districtHi.contains(q, ignoreCase = true)
        }
        return LocationSearchResult(
            states = matchingStates.take(8),
            districts = matchingDistricts.take(12),
            cities = matchingCities.take(20)
        )
    }

    fun matchesLocation(
        itemCity: String,
        itemState: String,
        filter: LocationFilter
    ): Boolean {
        if (filter.isAllIndia) return true
        if (filter.city != ALL && filter.city.isNotBlank()) {
            return itemCity.equals(filter.city, ignoreCase = true)
        }
        val resolvedCity = findByName(itemCity)
        if (filter.district != ALL && filter.district.isNotBlank()) {
            val districtMatch = resolvedCity?.districtEn.equals(filter.district, ignoreCase = true) ||
                itemCity.equals(filter.district, ignoreCase = true)
            val stateMatch = itemState.equals(filter.state, ignoreCase = true) ||
                resolvedCity?.state.equals(filter.state, ignoreCase = true)
            return districtMatch && stateMatch
        }
        return itemState.equals(filter.state, ignoreCase = true) ||
            resolvedCity?.state.equals(filter.state, ignoreCase = true)
    }

    fun formatFilterChipLabel(filter: LocationFilter, language: AppLanguage): String {
        if (filter.isAllIndia) {
            return if (language == AppLanguage.HINDI) "संपूर्ण भारत" else ALL_INDIA
        }
        if (filter.city != ALL && filter.city.isNotBlank()) {
            val cityObj = findByName(filter.city)
            return if (language == AppLanguage.HINDI) cityObj?.nameHi ?: filter.city else cityObj?.nameEn ?: filter.city
        }
        if (filter.district != ALL && filter.district.isNotBlank()) {
            val distObj = all.firstOrNull {
                it.state.equals(filter.state, ignoreCase = true) &&
                    it.districtEn.equals(filter.district, ignoreCase = true)
            }
            val distName = if (language == AppLanguage.HINDI) distObj?.districtHi ?: filter.district else distObj?.districtEn ?: filter.district
            return if (language == AppLanguage.HINDI) "$distName जिला" else "$distName Dist."
        }
        val st = findState(filter.state)
        return if (language == AppLanguage.HINDI) st?.nameHi ?: filter.state else st?.nameEn ?: filter.state
    }

    fun formatCityWithDistrictAndState(cityName: String, stateName: String, language: AppLanguage): String {
        val obj = findByName(cityName)
        return if (obj != null) {
            if (language == AppLanguage.HINDI) {
                if (obj.nameHi == obj.districtHi) "${obj.nameHi}, ${obj.stateHi}"
                else "${obj.nameHi} (${obj.districtHi}), ${obj.stateHi}"
            } else {
                if (obj.nameEn == obj.districtEn) "${obj.nameEn}, ${obj.state}"
                else "${obj.nameEn} (${obj.districtEn}), ${obj.state}"
            }
        } else {
            "$cityName, $stateName"
        }
    }

    fun referenceCoordinates(filter: LocationFilter): Pair<Double, Double>? {
        if (filter.isAllIndia) return null
        if (filter.city != ALL && filter.city.isNotBlank()) {
            findByName(filter.city)?.let { return it.latitude to it.longitude }
        }
        if (filter.district != ALL && filter.district.isNotBlank()) {
            citiesForDistrict(filter.state, filter.district).firstOrNull()?.let {
                return it.latitude to it.longitude
            }
        }
        citiesInState(filter.state).firstOrNull()?.let { return it.latitude to it.longitude }
        return null
    }

    fun nearestCity(lat: Double, lon: Double): IndianCity =
        all.minByOrNull { haversineKm(lat, lon, it.latitude, it.longitude) } ?: all.first()

    fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
}

data class DeviceCoordinates(
    val latitude: Double,
    val longitude: Double,
    val nearestCity: IndianCity
)

class LocationHelper(private val context: Context) {
    private val fusedClient = LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    suspend fun fetchCoarseLocation(): DeviceCoordinates? {
        return try {
            val tokenSource = CancellationTokenSource()
            val location = suspendCancellableCoroutine { cont ->
                cont.invokeOnCancellation { tokenSource.cancel() }
                fusedClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, tokenSource.token)
                    .addOnSuccessListener { loc ->
                        if (loc != null) {
                            cont.resume(loc)
                        } else {
                            fusedClient.lastLocation
                                .addOnSuccessListener { last -> cont.resume(last) }
                                .addOnFailureListener { cont.resume(null) }
                        }
                    }
                    .addOnFailureListener {
                        fusedClient.lastLocation
                            .addOnSuccessListener { last -> cont.resume(last) }
                            .addOnFailureListener { cont.resume(null) }
                    }
            }
            location?.let {
                DeviceCoordinates(
                    latitude = it.latitude,
                    longitude = it.longitude,
                    nearestCity = IndianCities.nearestCity(it.latitude, it.longitude)
                )
            }
        } catch (_: Exception) {
            null
        }
    }
}
