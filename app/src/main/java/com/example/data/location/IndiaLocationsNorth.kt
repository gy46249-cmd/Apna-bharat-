package com.example.data.location

internal val indiaLocationsNorth: List<IndianCity> by lazy {
    buildList {
        // --- Delhi (14 entries: all 13 MCD-aligned 2026 districts + Shahdara) ---
        val dl = "Delhi"
        val dlHi = "दिल्ली"
        addAll(dist(dl, dlHi, "Central Delhi", "मध्य दिल्ली", 28.6519, 77.2315,
            "Karol Bagh" to "करोल बाग", "Civil Lines" to "सिविल लाइंस", "Daryaganj" to "दरियागंज", "Paharganj" to "पहाड़गंज"))
        addAll(dist(dl, dlHi, "Central North Delhi", "मध्य उत्तर दिल्ली", 28.7050, 77.2020,
            "Model Town" to "मॉडल टाउन", "Adarsh Nagar" to "आदर्श नगर", "Shalimar Bagh" to "शालीमार बाग", "Wazirpur" to "वजीरपुर"))
        addAll(dist(dl, dlHi, "East Delhi", "पूर्वी दिल्ली", 28.6279, 77.2994,
            "Preet Vihar" to "प्रीत विहार", "Laxmi Nagar" to "लक्ष्मी नगर", "Mayur Vihar" to "मयूर विहार", "Patparganj" to "पटपड़गंज"))
        addAll(dist(dl, dlHi, "New Delhi", "नई दिल्ली", 28.6139, 77.2090,
            "Delhi NCR" to "दिल्ली एनसीआर", "Connaught Place" to "कनॉट प्लेस", "Chanakyapuri" to "चाणक्यपुरी", "Vasant Vihar" to "वसंत विहार"))
        addAll(dist(dl, dlHi, "North Delhi", "उत्तर दिल्ली", 28.7041, 77.1525,
            "Alipur" to "अलीपुर", "Narela" to "नरेला", "Burari" to "बुराड़ी", "Mukherjee Nagar" to "मुखर्जी नगर"))
        addAll(dist(dl, dlHi, "North East Delhi", "उत्तर पूर्वी दिल्ली", 28.6980, 77.2720,
            "Seelampur" to "सीलमपुर", "Yamuna Vihar" to "यमुना विहार", "Karawal Nagar" to "करावल नगर", "Bhajanpura" to "भजनपुरा"))
        addAll(dist(dl, dlHi, "North West Delhi", "उत्तर पश्चिम दिल्ली", 28.7495, 77.0565,
            "Rohini" to "रोहिणी", "Pitampura" to "पीतमपुरा", "Kanjhawala" to "कंझावला", "Bawana" to "बवाना"))
        addAll(dist(dl, dlHi, "Old Delhi", "पुरानी दिल्ली", 28.6562, 77.2300,
            "Chandni Chowk" to "चांदनी चौक", "Sadar Bazar" to "सदर बाज़ार", "Kashmere Gate" to "कश्मीरी गेट", "Chawri Bazar" to "चावड़ी बाज़ार"))
        addAll(dist(dl, dlHi, "Outer North Delhi", "बाहरी उत्तर दिल्ली", 28.7950, 77.0900,
            "Narela Industrial Area" to "नरेला औद्योगिक क्षेत्र", "Bawana Sector 1" to "बवाना सेक्टर 1", "Holambi Kalan" to "होलंबी कलां", "Bakhtawarpur" to "बख्तावरपुर"))
        addAll(dist(dl, dlHi, "Shahdara", "शाहदरा", 28.6731, 77.2891,
            "Shahdara" to "शाहदरा", "Dilshad Garden" to "दिलशाद गार्डन", "Vivek Vihar" to "विवेक विहार", "Seemapuri" to "सीमापुरी"))
        addAll(dist(dl, dlHi, "South Delhi", "दक्षिण दिल्ली", 28.5245, 77.2066,
            "Saket" to "साकेत", "Hauz Khas" to "हौज खास", "Mehrauli" to "महरौली", "Malviya Nagar" to "मालवीय नगर"))
        addAll(dist(dl, dlHi, "South East Delhi", "दक्षिण पूर्वी दिल्ली", 28.5494, 77.2653,
            "Defence Colony" to "डिफेंस कॉलोनी", "Kalkaji" to "कालकाजी", "Sarita Vihar" to "सरिता विहार", "Okhla" to "ओखला"))
        addAll(dist(dl, dlHi, "South West Delhi", "दक्षिण पश्चिम दिल्ली", 28.5921, 77.0460,
            "Dwarka" to "द्वारका", "Najafgarh" to "नजफगढ़", "Kapashera" to "कापसहेड़ा", "Janakpuri" to "जनकपुरी"))
        addAll(dist(dl, dlHi, "West Delhi", "पश्चिम दिल्ली", 28.6517, 77.1010,
            "Rajouri Garden" to "राजौरी गार्डन", "Punjabi Bagh" to "पंजाबी बाग", "Patel Nagar" to "पटेल नगर", "Uttam Nagar" to "उत्तम नगर"))

        // --- Haryana (23 Districts) ---
        val hr = "Haryana"
        val hrHi = "हरियाणा"
        addAll(dist(hr, hrHi, "Ambala", "अंबाला", 30.3782, 76.7767,
            "Ambala City" to "अंबाला शहर", "Ambala Cantt" to "अंबाला कैंट", "Barara" to "बराड़ा", "Naraingarh" to "नारायणगढ़"))
        addAll(dist(hr, hrHi, "Bhiwani", "भिवानी", 28.7975, 76.1322,
            "Bhiwani" to "भिवानी", "Loharu" to "लोहारू", "Tosham" to "तोशाम", "Siwani" to "सिवानी"))
        addAll(dist(hr, hrHi, "Charkhi Dadri", "चरखी दादरी", 28.5921, 76.2653,
            "Charkhi Dadri" to "चरखी दादरी", "Badhra" to "बाढड़ा", "Bond Kalan" to "बौंद कलां"))
        addAll(dist(hr, hrHi, "Faridabad", "फरीदाबाद", 28.4089, 77.3178,
            "Faridabad" to "फरीदाबाद", "Ballabgarh" to "बल्लभगढ़", "Badkhal" to "बड़खल", "Tigaon" to "तिगांव"))
        addAll(dist(hr, hrHi, "Fatehabad", "फतेहाबाद", 29.5152, 75.4556,
            "Fatehabad" to "फतेहाबाद", "Tohana" to "टोहाना", "Ratia" to "रतिया", "Bhuna" to "भूना"))
        addAll(dist(hr, hrHi, "Gurugram", "गुरुग्राम", 28.4595, 77.0266,
            "Gurugram" to "गुरुग्राम", "Sohna" to "सोहना", "Pataudi" to "पटौदी", "Manesar" to "मानेसर", "Farrukhnagar" to "फर्रुखनगर"))
        addAll(dist(hr, hrHi, "Hansi", "हांसी", 29.0972, 75.9620,
            "Hansi" to "हांसी", "Narnaund" to "नारनौंद", "Bass" to "बास", "Sisai" to "सिसाय"))
        addAll(dist(hr, hrHi, "Hisar", "हिसार", 29.1492, 75.7217,
            "Hisar" to "हिसार", "Barwala" to "बरवाला", "Adampur" to "आदमपुर", "Uklana" to "उकलाना"))
        addAll(dist(hr, hrHi, "Jhajjar", "झज्जर", 28.6063, 76.6565,
            "Jhajjar" to "झज्जर", "Bahadurgarh" to "बहादुरगढ़", "Beri" to "बेरी", "Matanhail" to "मातनहेल"))
        addAll(dist(hr, hrHi, "Jind", "जींद", 29.3255, 76.2998,
            "Jind" to "जींद", "Narwana" to "नरवाना", "Safidon" to "सफीदों", "Julana" to "जुलाना"))
        addAll(dist(hr, hrHi, "Kaithal", "कैथल", 29.8015, 76.3996,
            "Kaithal" to "कैथल", "Pundri" to "पुंडरी", "Cheeka" to "चीका", "Kalayat" to "कलायत"))
        addAll(dist(hr, hrHi, "Karnal", "करनाल", 29.6857, 76.9905,
            "Karnal" to "करनाल", "Gharaunda" to "घरौंडा", "Assandh" to "असंध", "Nilokheri" to "नीलोखेड़ी"))
        addAll(dist(hr, hrHi, "Kurukshetra", "कुरुक्षेत्र", 29.9695, 76.8783,
            "Thanesar" to "थानेसर", "Kurukshetra" to "कुरुक्षेत्र", "Pehowa" to "पेहोवा", "Shahabad" to "शाहाबाद", "Ladwa" to "लाडवा"))
        addAll(dist(hr, hrHi, "Mahendragarh", "महेंद्रगढ़", 28.2683, 76.1536,
            "Narnaul" to "नारनौल", "Mahendragarh" to "महेंद्रगढ़", "Ateli" to "अटेली", "Kanina" to "कनीना"))
        addAll(dist(hr, hrHi, "Nuh", "नूंह", 28.1059, 77.0017,
            "Nuh" to "नूंह", "Ferozepur Jhirka" to "फिरोजपुर झिरका", "Punhana" to "पुन्हाना", "Taoru" to "तावडू"))
        addAll(dist(hr, hrHi, "Palwal", "पलवल", 28.1487, 77.3320,
            "Palwal" to "पलवल", "Hodal" to "होडल", "Hathin" to "हथीन", "Hassanpur" to "हसनपुर"))
        addAll(dist(hr, hrHi, "Panchkula", "पंचकूला", 30.6942, 76.8606,
            "Panchkula" to "पंचकूला", "Kalka" to "कालका", "Pinjore" to "पिंजौर", "Raipur Rani" to "रायपुर रानी"))
        addAll(dist(hr, hrHi, "Panipat", "पानीपत", 29.3909, 76.9635,
            "Panipat" to "पानीपत", "Samalkha" to "समालखा", "Israna" to "इसराना", "Madlauda" to "मतलौडा"))
        addAll(dist(hr, hrHi, "Rewari", "रेवाड़ी", 28.1920, 76.6191,
            "Rewari" to "रेवाड़ी", "Bawal" to "बावल", "Dharuhera" to "धारूहेड़ा", "Kosli" to "कोसली"))
        addAll(dist(hr, hrHi, "Rohtak", "रोहतक", 28.8955, 76.6066,
            "Rohtak" to "रोहतक", "Meham" to "महम", "Kalanaur" to "कलानौर", "Sampla" to "सांपला"))
        addAll(dist(hr, hrHi, "Sirsa", "सिरसा", 29.5349, 75.0280,
            "Sirsa" to "सिरसा", "Dabwali" to "डबवाली", "Ellenabad" to "ऐलनाबाद", "Rania" to "रानियां"))
        addAll(dist(hr, hrHi, "Sonipat", "सोनीपत", 28.9931, 77.0151,
            "Sonipat" to "सोनीपत", "Gohana" to "गोहाना", "Ganaur" to "गन्नौर", "Kharkhoda" to "खरखौदा"))
        addAll(dist(hr, hrHi, "Yamunanagar", "यमुनानगर", 30.1290, 77.2674,
            "Yamunanagar" to "यमुनानगर", "Jagadhri" to "जगाधरी", "Radaur" to "रादौर", "Chhachhrauli" to "छछरौली"))

        // --- Punjab (23 Districts) ---
        val pb = "Punjab"
        val pbHi = "पंजाब"
        addAll(dist(pb, pbHi, "Amritsar", "अमृतसर", 31.6340, 74.8723,
            "Amritsar" to "अमृतसर", "Ajnala" to "अजनाला", "Baba Bakala" to "बाबा बकाला", "Majitha" to "मजीठा"))
        addAll(dist(pb, pbHi, "Barnala", "बरनाला", 30.3819, 75.5468,
            "Barnala" to "बरनाला", "Tapa" to "तपा", "Dhanaula" to "धनौला"))
        addAll(dist(pb, pbHi, "Bathinda", "बठिंडा", 30.2110, 74.9455,
            "Bathinda" to "बठिंडा", "Rampura Phul" to "रामपुरा फूल", "Talwandi Sabo" to "तलवंडी साबो", "Maur" to "मौर"))
        addAll(dist(pb, pbHi, "Faridkot", "फरीदकोट", 30.6774, 74.7583,
            "Faridkot" to "फरीदकोट", "Kotkapura" to "कोटकपूरा", "Jaito" to "जैतो"))
        addAll(dist(pb, pbHi, "Fatehgarh Sahib", "फतेहगढ़ साहिब", 30.6435, 76.3970,
            "Sirhind" to "सरहिंद", "Mandi Gobindgarh" to "मंडी गोबिंदगढ़", "Bassi Pathana" to "बस्सी पठाना", "Khamanon" to "खमाणों"))
        addAll(dist(pb, pbHi, "Fazilka", "फाजिल्का", 30.4036, 74.0281,
            "Fazilka" to "फाजिल्का", "Abohar" to "अबोहर", "Jalalabad" to "जलालाबाद"))
        addAll(dist(pb, pbHi, "Ferozepur", "फिरोजपुर", 30.9230, 74.6140,
            "Ferozepur" to "फिरोजपुर", "Zira" to "जीरा", "Guru Har Sahai" to "गुरु हर सहाय", "Makhu" to "मक्खू"))
        addAll(dist(pb, pbHi, "Gurdaspur", "गुरदासपुर", 32.0419, 75.4053,
            "Gurdaspur" to "गुरदासपुर", "Batala" to "बटाला", "Dera Baba Nanak" to "डेरा बाबा नानक", "Dhariwal" to "धारीवाल"))
        addAll(dist(pb, pbHi, "Hoshiarpur", "होशियारपुर", 31.5143, 75.9115,
            "Hoshiarpur" to "होशियारपुर", "Dasuya" to "दसूया", "Garhshankar" to "गढ़शंकर", "Mukerian" to "मुकेरियां"))
        addAll(dist(pb, pbHi, "Jalandhar", "जालंधर", 31.3260, 75.5762,
            "Jalandhar" to "जालंधर", "Nakodar" to "नकोदर", "Phillaur" to "फिल्लौर", "Adampur" to "आदमपुर", "Shahkot" to "शाहकोट"))
        addAll(dist(pb, pbHi, "Kapurthala", "कपूरथला", 31.3790, 75.3840,
            "Kapurthala" to "कपूरथला", "Phagwara" to "फगवाड़ा", "Sultanpur Lodhi" to "सुल्तानपुर लोधी", "Bholath" to "भोलथ"))
        addAll(dist(pb, pbHi, "Ludhiana", "लुधियाना", 30.9010, 75.8573,
            "Ludhiana" to "लुधियाना", "Khanna" to "खन्ना", "Jagraon" to "जगराओं", "Samrala" to "समराला", "Raikot" to "रायकोट"))
        addAll(dist(pb, pbHi, "Malerkotla", "मलेरकोटला", 30.5256, 75.8797,
            "Malerkotla" to "मलेरकोटला", "Ahmedgarh" to "अहमदगढ़", "Amargarh" to "अमरगढ़"))
        addAll(dist(pb, pbHi, "Mansa", "मानसा", 29.9886, 75.4017,
            "Mansa" to "मानसा", "Budhlada" to "बुढलाडा", "Sardulgarh" to "सरदूलगढ़"))
        addAll(dist(pb, pbHi, "Moga", "मोगा", 30.8165, 75.1717,
            "Moga" to "मोगा", "Bagha Purana" to "बाघा पुराना", "Nihal Singh Wala" to "निहाल सिंह वाला", "Dharamkot" to "धर्मकोट"))
        addAll(dist(pb, pbHi, "Pathankot", "पठानकोट", 32.2643, 75.6421,
            "Pathankot" to "पठानकोट", "Sujanpur" to "सुजानपुर", "Dhar Kalan" to "धार कलां"))
        addAll(dist(pb, pbHi, "Patiala", "पटियाला", 30.3398, 76.3869,
            "Patiala" to "पटियाला", "Rajpura" to "राजपुरा", "Nabha" to "नाभा", "Samana" to "समाना", "Patran" to "पातड़ां"))
        addAll(dist(pb, pbHi, "Rupnagar", "रूपनगर", 30.9661, 76.5331,
            "Rupnagar (Ropar)" to "रूपनगर (रोपड़)", "Anandpur Sahib" to "आनंदपुर साहिब", "Nangal" to "नंगल", "Chamkaur Sahib" to "चमकौर साहिब"))
        addAll(dist(pb, pbHi, "SAS Nagar (Mohali)", "एसएएस नगर (मोहाली)", 30.7046, 76.7179,
            "Mohali" to "मोहाली", "Zirakpur" to "जीरकपुर", "Kharar" to "खरड़", "Dera Bassi" to "डेराबस्सी", "Kurali" to "कुराली"))
        addAll(dist(pb, pbHi, "Sangrur", "संगरूर", 30.2458, 75.8421,
            "Sangrur" to "संगरूर", "Sunam" to "सुनाम", "Dhuri" to "धूरी", "Moonak" to "मूनक", "Lehragaga" to "लहरागागा"))
        addAll(dist(pb, pbHi, "SBS Nagar (Nawanshahr)", "शहीद भगत सिंह नगर", 31.1256, 76.1186,
            "Nawanshahr" to "नवांशहर", "Banga" to "बंगा", "Balachaur" to "बलाचौर"))
        addAll(dist(pb, pbHi, "Sri Muktsar Sahib", "श्री मुक्तसर साहिब", 30.4762, 74.5122,
            "Muktsar" to "मुक्तसर", "Malout" to "मलोट", "Gidderbaha" to "गिद्दड़बाहा"))
        addAll(dist(pb, pbHi, "Tarn Taran", "तरन तारन", 31.4517, 74.9277,
            "Tarn Taran" to "तरन तारन", "Patti" to "पट्टी", "Khadur Sahib" to "खडूर साहिब", "Bhikhiwind" to "भिखीविंड"))

        // --- Himachal Pradesh (12 Districts) ---
        val hp = "Himachal Pradesh"
        val hpHi = "हिमाचल प्रदेश"
        addAll(dist(hp, hpHi, "Bilaspur", "बिलासपुर", 31.3408, 76.7623,
            "Bilaspur" to "बिलासपुर", "Ghumarwin" to "घुमारवीं", "Jhanduta" to "झंडूता", "Sri Naina Devi Ji" to "श्री नैना देवी जी"))
        addAll(dist(hp, hpHi, "Chamba", "चंबा", 32.5534, 76.1258,
            "Chamba" to "चंबा", "Dalhousie" to "डलहौजी", "Bharmour" to "भरमौर", "Bhattiyat" to "भटियात"))
        addAll(dist(hp, hpHi, "Hamirpur", "हमीरपुर", 31.6862, 76.5213,
            "Hamirpur" to "हमीरपुर", "Nadaun" to "नादौन", "Sujanpur Tihra" to "सुजानपुर टिहरा", "Barsar" to "बड़सर"))
        addAll(dist(hp, hpHi, "Kangra", "कांगड़ा", 32.2190, 76.3234,
            "Dharamshala" to "धर्मशाला", "Palampur" to "पालमपुर", "Kangra" to "कांगड़ा", "Nurpur" to "नूरपुर", "McLeod Ganj" to "मैक्लोडगंज"))
        addAll(dist(hp, hpHi, "Kinnaur", "किन्नौर", 31.5892, 78.2707,
            "Reckong Peo" to "रिकांग पियो", "Kalpa" to "कल्पा", "Sangla" to "सांगला", "Pooh" to "पूह"))
        addAll(dist(hp, hpHi, "Kullu", "कुल्लू", 31.9579, 77.1095,
            "Kullu" to "कुल्लू", "Manali" to "मनाली", "Bhuntar" to "भुंतर", "Banjar" to "बंजार"))
        addAll(dist(hp, hpHi, "Lahaul and Spiti", "लाहौल और स्पीति", 32.5700, 77.0320,
            "Keylong" to "केलांग", "Kaza" to "काजा", "Udaipur" to "उदयपुर"))
        addAll(dist(hp, hpHi, "Mandi", "मंडी", 31.7087, 76.9320,
            "Mandi" to "मंडी", "Sundernagar" to "सुंदरनगर", "Joginder Nagar" to "जोगिंदर नगर", "Sarkaghat" to "सरकाघाट"))
        addAll(dist(hp, hpHi, "Shimla", "शिमला", 31.1048, 77.1734,
            "Shimla" to "शिमला", "Rampur Bushahr" to "रामपुर बुशहर", "Rohru" to "रोहड़ू", "Theog" to "ठियोग", "Chopal" to "चौपाल"))
        addAll(dist(hp, hpHi, "Sirmaur", "सिरमौर", 30.5628, 77.2959,
            "Nahan" to "नाहन", "Paonta Sahib" to "पांवटा साहिब", "Rajgarh" to "राजगढ़", "Shillai" to "शिलाई"))
        addAll(dist(hp, hpHi, "Solan", "सोलन", 30.9045, 77.0967,
            "Solan" to "सोलन", "Baddi" to "बद्दी", "Nalagarh" to "नालागढ़", "Parwanoo" to "परवाणू", "Kasauli" to "कसौली"))
        addAll(dist(hp, hpHi, "Una", "ऊना", 31.4685, 76.2708,
            "Una" to "ऊना", "Amb" to "अंब", "Santokhgarh" to "संतोषगढ़", "Bangana" to "बंगाणा"))

        // --- Uttarakhand (13 Districts) ---
        val uk = "Uttarakhand"
        val ukHi = "उत्तराखंड"
        addAll(dist(uk, ukHi, "Almora", "अल्मोड़ा", 29.5892, 79.6467,
            "Almora" to "अल्मोड़ा", "Ranikhet" to "रानीखेत", "Bhikiyasain" to "भिकियासैंण", "Dwarahat" to "द्वाराहाट"))
        addAll(dist(uk, ukHi, "Bageshwar", "बागेश्वर", 29.8370, 79.7719,
            "Bageshwar" to "बागेश्वर", "Kapkot" to "कपकोट", "Garur" to "गरुड़"))
        addAll(dist(uk, ukHi, "Chamoli", "चमोली", 30.4090, 79.3220,
            "Gopeshwar" to "गोपेश्वर", "Chamoli" to "चमोली", "Joshimath" to "जोशीमठ", "Karnaprayag" to "कर्णप्रयाग", "Badrinath" to "बद्रीनाथ"))
        addAll(dist(uk, ukHi, "Champawat", "चंपावत", 29.3360, 80.0910,
            "Champawat" to "चंपावत", "Tanakpur" to "टनकपुर", "Lohaghat" to "लोहाघाट", "Banbasa" to "बनबसा"))
        addAll(dist(uk, ukHi, "Dehradun", "देहरादून", 30.3165, 78.0322,
            "Dehradun" to "देहरादून", "Rishikesh" to "ऋषिकेश", "Mussoorie" to "मसूरी", "Vikasnagar" to "विकासनगर", "Doiwala" to "डोईवाला"))
        addAll(dist(uk, ukHi, "Haridwar", "हरिद्वार", 29.9457, 78.1642,
            "Haridwar" to "हरिद्वार", "Roorkee" to "रुड़की", "Laksar" to "लक्सर", "Manglaur" to "मंगलौर"))
        addAll(dist(uk, ukHi, "Nainital", "नैनीताल", 29.2183, 79.5130,
            "Haldwani" to "हल्द्वानी", "Nainital" to "नैनीताल", "Ramnagar" to "रामनगर", "Bhimtal" to "भीमताल", "Lalkuan" to "लालकुआं"))
        addAll(dist(uk, ukHi, "Pauri Garhwal", "पौड़ी गढ़वाल", 30.1469, 78.7808,
            "Pauri" to "पौड़ी", "Kotdwar" to "कोटद्वार", "Srinagar" to "श्रीनगर", "Lansdowne" to "लैंसडाउन"))
        addAll(dist(uk, ukHi, "Pithoragarh", "पिथौरागढ़", 29.5829, 80.2182,
            "Pithoragarh" to "पिथौरागढ़", "Dharchula" to "धारचूला", "Munsyari" to "मुनस्यारी", "Didihat" to "डीडीहाट"))
        addAll(dist(uk, ukHi, "Rudraprayag", "रुद्रप्रयाग", 30.2844, 78.9811,
            "Rudraprayag" to "रुद्रप्रयाग", "Ukhimath" to "ऊखीमठ", "Augustmuni" to "अगस्त्यमुनि", "Kedarnath" to "केदारनाथ"))
        addAll(dist(uk, ukHi, "Tehri Garhwal", "टिहरी गढ़वाल", 30.3753, 78.4337,
            "New Tehri" to "नई टिहरी", "Chamba" to "चंबा", "Narendra Nagar" to "नरेंद्र नगर", "Devprayag" to "देवप्रयाग"))
        addAll(dist(uk, ukHi, "Udham Singh Nagar", "उधम सिंह नगर", 28.9790, 79.3990,
            "Rudrapur" to "रुद्रपुर", "Kashipur" to "काशीपुर", "Haldwani Bypass (Kichha)" to "किच्छा", "Sitarganj" to "सितारगंज", "Khatima" to "खटीमा"))
        addAll(dist(uk, ukHi, "Uttarkashi", "उत्तरकाशी", 30.7268, 78.4354,
            "Uttarkashi" to "उत्तरकाशी", "Barkot" to "बड़कोट", "Purola" to "पुरोला", "Gangotri" to "गंगोत्री"))

        // --- Jammu & Kashmir (20 Districts) ---
        val jk = "Jammu & Kashmir"
        val jkHi = "जम्मू और कश्मीर"
        addAll(dist(jk, jkHi, "Anantnag", "अनंतनाग", 33.7311, 75.1487,
            "Anantnag" to "अनंतनाग", "Pahalgam" to "पहलगाम", "Bijbehara" to "बिजबेहरा"))
        addAll(dist(jk, jkHi, "Bandipora", "बांदीपोरा", 34.4225, 74.6431,
            "Bandipora" to "बांदीपोरा", "Sumbal" to "सुंबल", "Gurez" to "गुरेज"))
        addAll(dist(jk, jkHi, "Baramulla", "बारामूला", 34.2090, 74.3429,
            "Baramulla" to "बारामूला", "Sopore" to "सोपोर", "Gulmarg" to "गुलमर्ग", "Uri" to "उरी"))
        addAll(dist(jk, jkHi, "Budgam", "बडगाम", 34.0170, 74.7230,
            "Budgam" to "बडगाम", "Chadoora" to "चादूरा", "Beerwah" to "बीरवाह"))
        addAll(dist(jk, jkHi, "Doda", "डोडा", 33.1494, 75.5471,
            "Doda" to "डोडा", "Bhaderwah" to "भद्रवाह", "Thathri" to "थाथरी"))
        addAll(dist(jk, jkHi, "Ganderbal", "गांदरबल", 34.2165, 74.7719,
            "Ganderbal" to "गांदरबल", "Kangan" to "कंगन", "Sonamarg" to "सोनमर्ग"))
        addAll(dist(jk, jkHi, "Jammu", "जम्मू", 32.7266, 74.8570,
            "Jammu" to "जम्मू", "Akhnoor" to "अखनूर", "R.S. Pura" to "आरएस पुरा", "Bishnah" to "बिश्नाह"))
        addAll(dist(jk, jkHi, "Kathua", "कठुआ", 32.3865, 75.5173,
            "Kathua" to "कठुआ", "Hiranagar" to "हीरानगर", "Basohli" to "बसोहली", "Billawar" to "बिलावर"))
        addAll(dist(jk, jkHi, "Kishtwar", "किश्तवाड़", 33.3116, 75.7662,
            "Kishtwar" to "किश्तवाड़", "Paddar" to "पद्दर", "Chatroo" to "चतरू"))
        addAll(dist(jk, jkHi, "Kulgam", "कुलगाम", 33.6451, 75.0169,
            "Kulgam" to "कुलगाम", "Qazigund" to "काजीगुंड", "Yaripora" to "यारीपोरा"))
        addAll(dist(jk, jkHi, "Kupwara", "कुपवाड़ा", 34.5262, 74.2546,
            "Kupwara" to "कुपवाड़ा", "Handwara" to "हंदवाड़ा", "Karnah" to "करनाह"))
        addAll(dist(jk, jkHi, "Poonch", "पुंछ", 33.7700, 74.0920,
            "Poonch" to "पुंछ", "Surankote" to "सुरनकोट", "Mendhar" to "मेंढर"))
        addAll(dist(jk, jkHi, "Pulwama", "पुलवामा", 33.8716, 74.8946,
            "Pulwama" to "पुलवामा", "Awantipora" to "अवंतीपोरा", "Tral" to "त्राल", "Pampore" to "पंपोर"))
        addAll(dist(jk, jkHi, "Rajouri", "राजौरी", 33.3770, 74.3121,
            "Rajouri" to "राजौरी", "Nowshera" to "नौशेरा", "Sunderbani" to "सुंदरबनी"))
        addAll(dist(jk, jkHi, "Ramban", "रामबन", 33.2442, 75.2420,
            "Ramban" to "रामबन", "Banihal" to "बनिहाल", "Batote" to "बटोट"))
        addAll(dist(jk, jkHi, "Reasi", "रियासी", 33.0819, 74.8364,
            "Reasi" to "रियासी", "Katra" to "कटरा", "Mahore" to "माहौर"))
        addAll(dist(jk, jkHi, "Samba", "सांबा", 32.5535, 75.1135,
            "Samba" to "सांबा", "Vijaypur" to "विजयपुर", "Ghagwal" to "घगवाल"))
        addAll(dist(jk, jkHi, "Shopian", "शोपियां", 33.7176, 74.8318,
            "Shopian" to "शोपियां", "Zainapora" to "जैनपोरा", "Keegam" to "कीगाम"))
        addAll(dist(jk, jkHi, "Srinagar", "श्रीनगर", 34.0837, 74.7973,
            "Srinagar" to "श्रीनगर", "Hazratbal" to "हजरतबल", "Lal Chowk" to "लाल चौक", "Bemina" to "बेमिना"))
        addAll(dist(jk, jkHi, "Udhampur", "उधमपुर", 32.9160, 75.1416,
            "Udhampur" to "उधमपुर", "Ramnagar" to "रामनगर", "Chenani" to "चेनानी", "Majalta" to "मजालता"))

        // --- Ladakh (7 Districts) ---
        val la = "Ladakh"
        val laHi = "लद्दाख"
        addAll(dist(la, laHi, "Changthang", "चांगथांग", 33.2044, 78.6476,
            "Nyoma" to "न्योमा", "Chushul" to "चुशुल", "Hanle" to "हानले", "Durbuk" to "दुरबुक"))
        addAll(dist(la, laHi, "Drass", "द्रास", 34.4309, 75.7623,
            "Drass" to "द्रास", "Bhimbet" to "भीमबेट", "Matayan" to "मतायन"))
        addAll(dist(la, laHi, "Kargil", "कारगिल", 34.5539, 76.1349,
            "Kargil" to "कारगिल", "Sankoo" to "संकू", "Batalik" to "बटालिक"))
        addAll(dist(la, laHi, "Leh", "लेह", 34.1526, 77.5771,
            "Leh" to "लेह", "Choglamsar" to "चोगलामसर", "Shey" to "शे", "Hemis" to "हेमिस"))
        addAll(dist(la, laHi, "Nubra", "नुब्रा", 34.5553, 77.5624,
            "Diskit" to "डिस्किट", "Hunder" to "हुंडर", "Panamik" to "पनामिक", "Turtuk" to "तुरतुक"))
        addAll(dist(la, laHi, "Sham", "शाम", 34.3247, 76.9936,
            "Khaltse" to "खालत्से", "Lamayuru" to "लामायुरू", "Alchi" to "अलची", "Nimmu" to "निम्मू"))
        addAll(dist(la, laHi, "Zanskar", "ज़ांस्कर", 33.4893, 76.8777,
            "Padum" to "पदुम", "Karsha" to "करशा", "Rangdum" to "रंगदुम"))

        // --- Chandigarh (1 District) ---
        addAll(dist("Chandigarh", "चंडीगढ़", "Chandigarh", "चंडीगढ़", 30.7333, 76.7794,
            "Chandigarh" to "चंडीगढ़", "Manimajra" to "मनीमाजरा", "Sector 17" to "सेक्टर 17", "Sector 35" to "सेक्टर 35"))
    }
}
