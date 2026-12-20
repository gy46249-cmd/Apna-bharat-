package com.example.data.location

internal val indiaLocationsSouth: List<IndianCity> by lazy {
    buildList {
        // --- Karnataka (31 Districts) ---
        val ka = "Karnataka"
        val kaHi = "कर्नाटक"
        addAll(dist(ka, kaHi, "Bagalkot", "बागलकोट", 16.1691, 75.6615,
            "Bagalkot" to "बागलकोट", "Jamkhandi" to "जमखंडी", "Badami" to "बादामी", "Mudhol" to "मुधोल"))
        addAll(dist(ka, kaHi, "Ballari", "बल्लारी", 15.1394, 76.9214,
            "Ballari" to "बल्लारी", "Sandur" to "संदूर", "Siruguppa" to "सिरुगुप्पा"))
        addAll(dist(ka, kaHi, "Belagavi", "बेलगावी", 15.8497, 74.4977,
            "Belagavi" to "बेलगावी", "Gokak" to "गोकक", "Chikodi" to "चिकोड़ी", "Athani" to "अथनी"))
        addAll(dist(ka, kaHi, "Bengaluru Rural", "बेंगलुरु ग्रामीण", 13.2356, 77.7106,
            "Doddaballapura" to "डोड्डाबल्लापुर", "Devanahalli" to "देवनहल्ली", "Hosakote" to "होसकोटे", "Nelamangala" to "नेलमंगला"))
        addAll(dist(ka, kaHi, "Bengaluru Urban", "बेंगलुरु शहरी", 12.9716, 77.5946,
            "Bengaluru" to "बेंगलुरु", "Yelahanka" to "येलहंका", "Whitefield" to "व्हाइटफील्ड", "Electronic City" to "इलेक्ट्रॉनिक सिटी"))
        addAll(dist(ka, kaHi, "Bidar", "बीदर", 17.9104, 77.5199,
            "Bidar" to "बीदर", "Basavakalyan" to "बसवकलयाण", "Humnabad" to "हुम्नाबाद"))
        addAll(dist(ka, kaHi, "Chamarajanagar", "चामराजनगर", 11.9261, 76.9437,
            "Chamarajanagar" to "चामराजनगर", "Kollegal" to "कोल्लेगल", "Gundlupet" to "गुंडलूपेट"))
        addAll(dist(ka, kaHi, "Chikkaballapur", "चिक्कबल्लापुर", 13.4355, 77.7315,
            "Chikkaballapur" to "चिक्कबल्लापुर", "Chintamani" to "चिंतामणि", "Gauribidanur" to "गौरीबिदनूर"))
        addAll(dist(ka, kaHi, "Chikkamagaluru", "चिक्कमगलुरु", 13.3161, 75.7720,
            "Chikkamagaluru" to "चिक्कमगलुरु", "Kadur" to "कडूर", "Tarikere" to "तरीकेरे", "Sringeri" to "श्रृंगेरी"))
        addAll(dist(ka, kaHi, "Chitradurga", "चित्रदुर्ग", 14.2251, 76.3980,
            "Chitradurga" to "चित्रदुर्ग", "Hiriyur" to "हिरियूर", "Challakere" to "चल्लाकेरे"))
        addAll(dist(ka, kaHi, "Dakshina Kannada", "दक्षिण कन्नड़", 12.9141, 74.8560,
            "Mangaluru" to "मंगलुरु", "Puttur" to "पुत्तूर", "Bantwal" to "बंटवाल", "Moodabidri" to "मूडबिद्री"))
        addAll(dist(ka, kaHi, "Davanagere", "दावणगेरे", 14.4644, 75.9218,
            "Davanagere" to "दावणगेरे", "Harihar" to "हरिहर", "Channagiri" to "चन्नगिरि"))
        addAll(dist(ka, kaHi, "Dharwad", "धारवाड़", 15.3647, 75.1240,
            "Hubballi" to "हुबली", "Dharwad" to "धारवाड़", "Kalghatgi" to "कलघाटगी"))
        addAll(dist(ka, kaHi, "Gadag", "गदग", 15.4315, 75.6355,
            "Gadag-Betageri" to "गदग-बेटगेरी", "Ron" to "रोन", "Mundargi" to "मुंडरगी"))
        addAll(dist(ka, kaHi, "Hassan", "हासन", 13.0033, 76.1004,
            "Hassan" to "हासन", "Sakleshpur" to "सकलेशपुर", "Channarayapatna" to "चन्नरायपटना", "Belur" to "बेलूर"))
        addAll(dist(ka, kaHi, "Haveri", "हावेरी", 14.7951, 75.3991,
            "Haveri" to "हावेरी", "Ranebennur" to "राणेबेन्नूर", "Byadgi" to "ब्याडगी"))
        addAll(dist(ka, kaHi, "Kalaburagi", "कलबुर्गी", 17.3297, 76.8343,
            "Kalaburagi" to "कलबुर्गी", "Sedam" to "सेडम", "Aland" to "आलंद", "Chittapur" to "चित्तपुर"))
        addAll(dist(ka, kaHi, "Kodagu", "कोडागु", 12.4244, 75.7382,
            "Madikeri" to "मडिकेरी", "Virajpet" to "विराजपेट", "Kushalnagar" to "कुशलनगर"))
        addAll(dist(ka, kaHi, "Kolar", "कोलार", 13.1367, 78.1291,
            "Kolar" to "कोलार", "KGF (Robertsonpet)" to "केजीएफ", "Bangarapet" to "बंगारपेट", "Malur" to "मालूर"))
        addAll(dist(ka, kaHi, "Koppal", "कोप्पल", 15.3547, 76.1548,
            "Koppal" to "कोप्पल", "Gangavathi" to "गंगावती", "Kushtagi" to "कुष्टगी"))
        addAll(dist(ka, kaHi, "Mandya", "मांड्या", 12.5218, 76.8951,
            "Mandya" to "मांड्या", "Maddur" to "मद्दूर", "Srirangapatna" to "श्रीरंगपटना"))
        addAll(dist(ka, kaHi, "Mysuru", "मैसूर", 12.2958, 76.6394,
            "Mysuru" to "मैसूर", "Nanjangud" to "नंजनगुड", "Hunsur" to "हुंसूर", "T. Narasipura" to "टी. नरसीपुरा"))
        addAll(dist(ka, kaHi, "Raichur", "रायचूर", 16.2076, 77.3463,
            "Raichur" to "रायचूर", "Sindhanur" to "सिंधनूर", "Manvi" to "मानवी"))
        addAll(dist(ka, kaHi, "Ramanagara", "रामनगर", 12.7159, 77.2813,
            "Ramanagara" to "रामनगर", "Channapatna" to "चन्नपटना", "Kanakapura" to "कनकपुरा", "Magadi" to "मागड़ी"))
        addAll(dist(ka, kaHi, "Shivamogga", "शिवमोग्गा", 13.9299, 75.5681,
            "Shivamogga" to "शिवमोग्गा", "Bhadravati" to "भद्रावती", "Sagar" to "सागर", "Shikaripura" to "शिकारीपुरा"))
        addAll(dist(ka, kaHi, "Tumakuru", "तुमकुरु", 13.3379, 77.1173,
            "Tumakuru" to "तुमकुरु", "Tiptur" to "तिप्तूर", "Sira" to "सीरा", "Kunigal" to "कुनिगल"))
        addAll(dist(ka, kaHi, "Udupi", "उडुपी", 13.3409, 74.7421,
            "Udupi" to "उडुपी", "Manipal" to "मणिपाल", "Kundapura" to "कुंडापुर", "Karkala" to "कारकला"))
        addAll(dist(ka, kaHi, "Uttara Kannada", "उत्तर कन्नड़", 14.8185, 74.1416,
            "Karwar" to "कारवार", "Sirsi" to "सिरसी", "Dandeli" to "दांडेली", "Bhatkal" to "भटकल"))
        addAll(dist(ka, kaHi, "Vijayanagara", "विजयनगर", 15.2689, 76.3909,
            "Hosapete (Hospet)" to "होसपेट", "Hampi" to "हम्पी", "Kudligi" to "कुडलिगी"))
        addAll(dist(ka, kaHi, "Vijayapura", "विजयपुरा", 16.8302, 75.7100,
            "Vijayapura (Bijapur)" to "विजयपुरा", "Indi" to "इंडी", "Sindagi" to "सिंदगी"))
        addAll(dist(ka, kaHi, "Yadgir", "यादगीर", 16.7626, 77.1442,
            "Yadgir" to "यादगीर", "Shahpur" to "शाहपुर", "Shorapur" to "शोरापुर"))

        // --- Tamil Nadu (38 Districts) ---
        val tn = "Tamil Nadu"
        val tnHi = "तमिलनाडु"
        addAll(dist(tn, tnHi, "Ariyalur", "अरियालुर", 11.1401, 79.0786,
            "Ariyalur" to "अरियालुर", "Jayankondam" to "जयंकोन्डम", "Sendurai" to "सेंदुरई"))
        addAll(dist(tn, tnHi, "Chengalpattu", "चेंगलपट्टू", 12.6819, 79.9888,
            "Chengalpattu" to "चेंगलपट्टू", "Tambaram" to "तांबरम", "Mahabalipuram" to "महाबलीपुरम", "Madurantakam" to "मदुरंतकम"))
        addAll(dist(tn, tnHi, "Chennai", "चेन्नई", 13.0827, 80.2707,
            "Chennai" to "चेन्नई", "T. Nagar" to "टी. नगर", "Velachery" to "वेलाचेरी", "Adyar" to "अड्यार"))
        addAll(dist(tn, tnHi, "Coimbatore", "कोयंबटूर", 11.0168, 76.9558,
            "Coimbatore" to "कोयंबटूर", "Pollachi" to "पोल्लाची", "Mettupalayam" to "मेट्टुपालयम", "Valparai" to "वालपाराई"))
        addAll(dist(tn, tnHi, "Cuddalore", "कुड्डालोर", 11.7480, 79.7714,
            "Cuddalore" to "कुड्डालोर", "Neyveli" to "नेवेली", "Chidambaram" to "चिदंबरम", "Panruti" to "पनरुटी"))
        addAll(dist(tn, tnHi, "Dharmapuri", "धर्मपुरी", 12.1211, 78.1582,
            "Dharmapuri" to "धर्मपुरी", "Harur" to "हरूर", "Palacode" to "पालाकोड"))
        addAll(dist(tn, tnHi, "Dindigul", "डिंडीगुल", 10.3624, 77.9695,
            "Dindigul" to "डिंडीगुल", "Kodaikanal" to "कोडाइकनाल", "Palani" to "पलानी", "Oddanchatram" to "ओडनछत्रम"))
        addAll(dist(tn, tnHi, "Erode", "इरोड", 11.3410, 77.7172,
            "Erode" to "इरोड", "Gobichettipalayam" to "गोबिचेट्टीपलायम", "Bhavani" to "भवानी", "Sathyamangalam" to "सत्यमंगलम"))
        addAll(dist(tn, tnHi, "Kallakurichi", "कल्लाकुरिची", 11.7383, 78.9571,
            "Kallakurichi" to "कल्लाकुरिची", "Ulundurpet" to "उलुंदुरपेट", "Sankarapuram" to "शंकरपुरम"))
        addAll(dist(tn, tnHi, "Kanchipuram", "कांचीपुरम", 12.8342, 79.7036,
            "Kanchipuram" to "कांचीपुरम", "Sriperumbudur" to "श्रीपेरंबदूर", "Uthiramerur" to "उथिरमेरूर"))
        addAll(dist(tn, tnHi, "Kanyakumari", "कन्याकुमारी", 8.0883, 77.5385,
            "Nagercoil" to "नागरकोइल", "Kanyakumari" to "कन्याकुमारी", "Marthandam" to "मार्थंडम", "Colachel" to "कोलाचल"))
        addAll(dist(tn, tnHi, "Karur", "करूर", 10.9601, 78.0766,
            "Karur" to "करूर", "Kulithalai" to "कुलिथलई", "Aravakurichi" to "अरवाकुरिची"))
        addAll(dist(tn, tnHi, "Krishnagiri", "कृष्णगिरी", 12.5186, 78.2137,
            "Krishnagiri" to "कृष्णगिरी", "Hosur" to "होसुर", "Denkanikottai" to "देनकनिकोट्टई"))
        addAll(dist(tn, tnHi, "Madurai", "मदुरै", 9.9252, 78.1198,
            "Madurai" to "मदुरै", "Melur" to "मेलुर", "Thirumangalam" to "तिरुमंगलम", "Usilampatti" to "उसिलमपट्टी"))
        addAll(dist(tn, tnHi, "Mayiladuthurai", "मयिलादुथुरई", 11.1018, 79.6524,
            "Mayiladuthurai" to "मयिलादुथुरई", "Sirkazhi" to "सीरकाज़ी", "Tharangambadi" to "तरंगमबाड़ी"))
        addAll(dist(tn, tnHi, "Nagapattinam", "नागपट्टिनम", 10.7672, 79.8449,
            "Nagapattinam" to "नागपट्टिनम", "Velankanni" to "वेलंकन्नी", "Vedaranyam" to "वेदारण्यम"))
        addAll(dist(tn, tnHi, "Namakkal", "नमक्कल", 11.2189, 78.1674,
            "Namakkal" to "नमक्कल", "Rasipuram" to "रासीपुरम", "Tiruchengode" to "तिरुचेंगोडे"))
        addAll(dist(tn, tnHi, "Nilgiris", "नीलगिरी", 11.4102, 76.6950,
            "Ooty (Udhagamandalam)" to "ऊटी", "Coonoor" to "कूनूर", "Gudalur" to "गुडालूर"))
        addAll(dist(tn, tnHi, "Perambalur", "पेरम्बलूर", 11.2342, 78.8820,
            "Perambalur" to "पेरम्बलूर", "Veppanthattai" to "वेप्पनथट्टई", "Alathur" to "अलाथुर"))
        addAll(dist(tn, tnHi, "Pudukkottai", "पुदुक्कोट्टई", 10.3833, 78.8001,
            "Pudukkottai" to "पुदुक्कोट्टई", "Aranthangi" to "अरणतांगी", "Alangudi" to "अलंगुडी"))
        addAll(dist(tn, tnHi, "Ramanathapuram", "रामनाथपुरम", 9.3639, 78.8395,
            "Ramanathapuram" to "रामनाथपुरम", "Rameswaram" to "रामेश्वरम", "Paramakudi" to "परमाकुडी"))
        addAll(dist(tn, tnHi, "Ranipet", "रानीपेट", 12.9277, 79.3330,
            "Ranipet" to "रानीपेट", "Arcot" to "आर्कोट", "Walajapet" to "वालाजापेट", "Arakkonam" to "अरक्कोनम"))
        addAll(dist(tn, tnHi, "Salem", "सेलम", 11.6643, 78.1460,
            "Salem" to "सेलम", "Mettur" to "मेट्टूर", "Attur" to "अत्तूर", "Omalur" to "ओमलुर"))
        addAll(dist(tn, tnHi, "Sivaganga", "शिवगंगा", 9.8433, 78.4809,
            "Sivaganga" to "शिवगंगा", "Karaikudi" to "कारैकुडी", "Devakottai" to "देवकोट्टई"))
        addAll(dist(tn, tnHi, "Tenkasi", "तेनकासी", 8.9594, 77.3161,
            "Tenkasi" to "तेनकासी", "Courtallam" to "कूर्तालम", "Sankarankovil" to "शंकरनकोइल"))
        addAll(dist(tn, tnHi, "Thanjavur", "तंजावुर", 10.7870, 79.1378,
            "Thanjavur" to "तंजावुर", "Kumbakonam" to "कुंभकोणम", "Pattukkottai" to "पट्टुकोट्टई"))
        addAll(dist(tn, tnHi, "Theni", "थेनी", 10.0104, 77.4768,
            "Theni" to "थेनी", "Periyakulam" to "पेरियाकुलम", "Bodinayakanur" to "बोदिनायकनूर"))
        addAll(dist(tn, tnHi, "Thoothukudi", "थूथुकुडी", 8.7642, 78.1348,
            "Thoothukudi (Tuticorin)" to "थूथुकुडी", "Kovilpatti" to "कोविलपट्टी", "Tiruchendur" to "तिरुचेंदूर"))
        addAll(dist(tn, tnHi, "Tiruchirappalli", "तिरुचिरापल्ली", 10.7905, 78.7047,
            "Tiruchirappalli" to "तिरुचिरापल्ली", "Srirangam" to "श्रीरंगम", "Manapparai" to "मनापराई", "Lalgudi" to "लालगुडी"))
        addAll(dist(tn, tnHi, "Tirunelveli", "तिरुनेलवेली", 8.7139, 77.7567,
            "Tirunelveli" to "तिरुनेलवेली", "Ambasamudram" to "अंबासमुद्रम", "Nanguneri" to "नानगुनेरी"))
        addAll(dist(tn, tnHi, "Tirupathur", "तिरुपत्तूर", 12.4950, 78.5678,
            "Tirupathur" to "तिरुपत्तूर", "Vaniyambadi" to "वाणियमबाड़ी", "Ambur" to "अंबुर"))
        addAll(dist(tn, tnHi, "Tiruppur", "तिरुपुर", 11.1085, 77.3411,
            "Tiruppur" to "तिरुपुर", "Avinashi" to "अविनाशी", "Udumalaipettai" to "उदुमलपेट"))
        addAll(dist(tn, tnHi, "Tiruvallur", "तिरुवल्लूर", 13.1438, 79.9089,
            "Tiruvallur" to "तिरुवल्लूर", "Avadi" to "अवादी", "Ponneri" to "पोन्नेरी", "Gummidipoondi" to "गुम्मिडिपूंडी"))
        addAll(dist(tn, tnHi, "Tiruvannamalai", "तिरुवन्नामलाई", 12.2253, 79.0747,
            "Tiruvannamalai" to "तिरुवन्नामलाई", "Arani" to "अरणी", "Polur" to "पोलूर"))
        addAll(dist(tn, tnHi, "Tiruvarur", "तिरुवारुर", 10.7661, 79.6344,
            "Tiruvarur" to "तिरुवारुर", "Mannargudi" to "मन्नारगुडी", "Thiruthuraipoondi" to "तिरुथुराईपूंडी"))
        addAll(dist(tn, tnHi, "Vellore", "वेल्लोर", 12.9165, 79.1325,
            "Vellore" to "वेल्लोर", "Katpadi" to "काटपाडी", "Gudiyatham" to "गुडियाथम"))
        addAll(dist(tn, tnHi, "Viluppuram", "विल्लुपुरम", 11.9401, 79.4861,
            "Viluppuram" to "विल्लुपुरम", "Tindivanam" to "तिंडिवनम", "Gingee" to "जिंजी"))
        addAll(dist(tn, tnHi, "Virudhunagar", "विरुधुनगर", 9.5680, 77.9624,
            "Virudhunagar" to "विरुधुनगर", "Sivakasi" to "शिवकाशी", "Rajapalayam" to "राजपालयम"))

        // --- Telangana (33 Districts) ---
        val ts = "Telangana"
        val tsHi = "तेलंगाना"
        addAll(dist(ts, tsHi, "Adilabad", "आदिलाबाद", 19.6641, 78.5320,
            "Adilabad" to "आदिलाबाद", "Utnoor" to "उटनूर", "Boath" to "बोथ"))
        addAll(dist(ts, tsHi, "Bhadradri Kothagudem", "भद्राद्री कोठागुडेम", 17.5515, 80.6197,
            "Kothagudem" to "कोठागुडेम", "Bhadrachalam" to "भद्राचलम", "Manuguru" to "मनुगुरु"))
        addAll(dist(ts, tsHi, "Hanumakonda", "हनुमाकोंडा", 18.0072, 79.5582,
            "Hanumakonda" to "हनुमाकोंडा", "Kazipet" to "काजीपेट", "Parkal" to "परकाल"))
        addAll(dist(ts, tsHi, "Hyderabad", "हैदराबाद", 17.3850, 78.4867,
            "Hyderabad" to "हैदराबाद", "Secunderabad" to "सिकंदराबाद", "HITEC City" to "हाईटेक सिटी", "Charminar" to "चारमीनार"))
        addAll(dist(ts, tsHi, "Jagtial", "जगित्याल", 18.7895, 78.9120,
            "Jagtial" to "जगित्याल", "Korutla" to "कोरुटला", "Metpally" to "मेटपल्ली"))
        addAll(dist(ts, tsHi, "Jangaon", "जनगांव", 17.7219, 79.1520,
            "Jangaon" to "जनगांव", "Station Ghanpur" to "स्टेशन घनपुर", "Palakurthi" to "पालाकुर्ती"))
        addAll(dist(ts, tsHi, "Jayashankar Bhupalpally", "जयशंकर भूपालपल्ली", 18.4357, 79.8658,
            "Bhupalpally" to "भूपालपल्ली", "Mahadevpur" to "महादेवपुर"))
        addAll(dist(ts, tsHi, "Jogulamba Gadwal", "जोगुलाम्बा गडवाल", 16.2333, 77.8000,
            "Gadwal" to "गडवाल", "Alampur" to "आलमपुर"))
        addAll(dist(ts, tsHi, "Kamareddy", "कामारेड्डी", 18.3204, 78.3418,
            "Kamareddy" to "कामारेड्डी", "Banswada" to "बांसवाड़ा", "Yellareddy" to "येल्लारेड्डी"))
        addAll(dist(ts, tsHi, "Karimnagar", "करीमनगर", 18.4386, 79.1288,
            "Karimnagar" to "करीमनगर", "Huzurabad" to "हुजुराबाद", "Choppadandi" to "चोप्पाडांडी"))
        addAll(dist(ts, tsHi, "Khammam", "खम्मम", 17.2473, 80.1514,
            "Khammam" to "खम्मम", "Sathupalli" to "सथुपल्ली", "Madhira" to "मधिरा"))
        addAll(dist(ts, tsHi, "Komaram Bheem Asifabad", "कोमाराम भीम आसिफाबाद", 19.3653, 79.2861,
            "Asifabad" to "आसिफाबाद", "Kagaznagar" to "कागजनगर"))
        addAll(dist(ts, tsHi, "Mahabubabad", "महबूबाबाद", 17.5974, 80.0020,
            "Mahabubabad" to "महबूबाबाद", "Thorrur" to "थोर्रूर", "Dornakal" to "डोरनाकल"))
        addAll(dist(ts, tsHi, "Mahabubnagar", "महबूबनगर", 16.7488, 78.0035,
            "Mahabubnagar" to "महबूबनगर", "Jadcherla" to "जड़चेरला", "Devarkadra" to "देवरकद्रा"))
        addAll(dist(ts, tsHi, "Mancherial", "मंचेरियल", 18.8714, 79.4443,
            "Mancherial" to "मंचेरियल", "Bellampalli" to "बेल्लमपल्ली", "Chennur" to "चेन्नूर"))
        addAll(dist(ts, tsHi, "Medak", "मेडक", 18.0468, 78.2608,
            "Medak" to "मेडक", "Toopran" to "तूप्रान", "Narsapur" to "नरसापुर"))
        addAll(dist(ts, tsHi, "Medchal-Malkajgiri", "मेडचल-मलकाजगिरि", 17.6300, 78.4810,
            "Medchal" to "मेडचल", "Kukatpally" to "कुकटपल्ली", "Uppal" to "उप्पल", "Kompally" to "कोंपल्ली"))
        addAll(dist(ts, tsHi, "Mulugu", "मुलुगु", 18.1912, 79.9389,
            "Mulugu" to "मुलुगु", "Eturnagaram" to "एटूरनगरम"))
        addAll(dist(ts, tsHi, "Nagarkurnool", "नगरकुर्नूल", 16.4893, 78.3204,
            "Nagarkurnool" to "नगरकुर्नूल", "Kalwakurthy" to "कलवाकुर्ती", "Achampet" to "अचम्पेट"))
        addAll(dist(ts, tsHi, "Nalgonda", "नलगोंडा", 17.0575, 79.2684,
            "Nalgonda" to "नलगोंडा", "Miryalaguda" to "मिर्यालगुड़ा", "Devarakonda" to "देवरकोंडा"))
        addAll(dist(ts, tsHi, "Narayanpet", "नारायणपेट", 16.7458, 77.4959,
            "Narayanpet" to "नारायणपेट", "Makthal" to "मक्थल"))
        addAll(dist(ts, tsHi, "Nirmal", "निर्मल", 19.0964, 78.3430,
            "Nirmal" to "निर्मल", "Bhainsa" to "भैंसा", "Khanapur" to "खानापुर"))
        addAll(dist(ts, tsHi, "Nizamabad", "निज़ामाबाद", 18.6725, 78.0941,
            "Nizamabad" to "निज़ामाबाद", "Armoor" to "आर्मूर", "Bodhan" to "बोधन"))
        addAll(dist(ts, tsHi, "Peddapalli", "पेड्डापल्ली", 18.6152, 79.3802,
            "Peddapalli" to "पेड्डापल्ली", "Ramagundam" to "रामागुंडम", "Manthani" to "मंथनी"))
        addAll(dist(ts, tsHi, "Rajanna Sircilla", "राजन्ना सिरसिल्ला", 18.3886, 78.8098,
            "Sircilla" to "सिरसिल्ला", "Vemulawada" to "वेमुलावाड़ा"))
        addAll(dist(ts, tsHi, "Rangareddy", "रंगारेड्डी", 17.3000, 78.4000,
            "LB Nagar" to "एलबी नगर", "Shamshabad" to "शमशाबाद", "Ibrahimpatnam" to "इब्राहिमपट्टनम", "Shadnagar" to "शादनगर"))
        addAll(dist(ts, tsHi, "Sangareddy", "संगारेड्डी", 17.6194, 78.0816,
            "Sangareddy" to "संगारेड्डी", "Patancheru" to "पाटनचेरू", "Zahirabad" to "ज़हीराबाद"))
        addAll(dist(ts, tsHi, "Siddipet", "सिद्दीपेट", 18.1018, 78.8520,
            "Siddipet" to "सिद्दीपेट", "Gajwel" to "गजवेल", "Husnabad" to "हुस्नाबाद"))
        addAll(dist(ts, tsHi, "Suryapet", "सूर्यापेट", 17.1439, 79.6239,
            "Suryapet" to "सूर्यापेट", "Kodad" to "कोडाद", "Huzurnagar" to "हुजूरनगर"))
        addAll(dist(ts, tsHi, "Vikarabad", "विकाराबाद", 17.3364, 77.9048,
            "Vikarabad" to "विकाराबाद", "Tandur" to "तंदूर", "Kodangal" to "कोडंगल"))
        addAll(dist(ts, tsHi, "Wanaparthy", "वनपर्ती", 16.3610, 78.0628,
            "Wanaparthy" to "वनपर्ती", "Pebbair" to "पेब्बैर"))
        addAll(dist(ts, tsHi, "Warangal", "वारंगल", 17.9689, 79.5941,
            "Warangal" to "वारंगल", "Narsampet" to "नरसंपेट", "Wardhannapet" to "वर्धनपेट"))
        addAll(dist(ts, tsHi, "Yadadri Bhuvanagiri", "यादाद्री भुवनगिरि", 17.5106, 78.8878,
            "Bhongir (Bhuvanagiri)" to "भोंगिर", "Choutuppal" to "चौटुप्पल", "Yadagirigutta" to "यादागिरिगुट्टा"))

        // --- Andhra Pradesh (29 Districts) ---
        val ap = "Andhra Pradesh"
        val apHi = "आंध्र प्रदेश"
        addAll(dist(ap, apHi, "Alluri Sitharama Raju", "अल्लूरी सीताराम राजू", 18.0819, 82.6606,
            "Paderu" to "पाडेरू", "Araku Valley" to "अराकू वैली", "Rampachodavaram" to "रम्पाचोड़ावरम"))
        addAll(dist(ap, apHi, "Anakapalli", "अनकापल्ली", 17.6913, 83.0039,
            "Anakapalli" to "अनकापल्ली", "Narsipatnam" to "नरसीपट्टनम", "Yelamanchili" to "येलामंचिली"))
        addAll(dist(ap, apHi, "Anantapur", "अनंतपुर", 14.6819, 77.6006,
            "Anantapur" to "अनंतपुर", "Guntakal" to "गुंतकल", "Tadipatri" to "ताड़ीपत्री"))
        addAll(dist(ap, apHi, "Annamayya", "अन्नामय्या", 14.0573, 78.7510,
            "Rayachoti" to "रायचोटी", "Madanapalle" to "मदनपल्ले", "Rajampet" to "राजमपेट"))
        addAll(dist(ap, apHi, "Bapatla", "बापटला", 15.9044, 80.4675,
            "Bapatla" to "बापटला", "Chirala" to "चिराला", "Repalle" to "रेपल्ले"))
        addAll(dist(ap, apHi, "Chittoor", "चित्तूर", 13.2172, 79.1003,
            "Chittoor" to "चित्तूर", "Palamaner" to "पलामनैर", "Kuppam" to "कुप्पम"))
        addAll(dist(ap, apHi, "Dr. B.R. Ambedkar Konaseema", "कोनसीमा", 16.5784, 82.0080,
            "Amalapuram" to "अमलापुरम", "Ravulapalem" to "रावुलापलेम", "Ramachandrapuram" to "रामचंद्रपुरम"))
        addAll(dist(ap, apHi, "East Godavari", "पूर्वी गोदावरी", 17.0005, 81.8040,
            "Rajamahendravaram (Rajahmundry)" to "राजमुंदरी", "Kovvur" to "कोव्वुर", "Nidadavole" to "निदादावोले"))
        addAll(dist(ap, apHi, "Eluru", "एलुरु", 16.7107, 81.0952,
            "Eluru" to "एलुरु", "Jangareddygudem" to "जंगारेड्डीगुडेम", "Nuzvid" to "नूजिवीड"))
        addAll(dist(ap, apHi, "Guntur", "गुंटूर", 16.3067, 80.4365,
            "Guntur" to "गुंटूर", "Tenali" to "तेनाली", "Mangalagiri" to "मंगलगिरि", "Amaravati" to "अमरावती"))
        addAll(dist(ap, apHi, "Kakinada", "काकीनाडा", 16.9891, 82.2475,
            "Kakinada" to "काकीनाडा", "Samalkota" to "समालकोटा", "Tuni" to "तुनी", "Peddapuram" to "पेद्दापुरम"))
        addAll(dist(ap, apHi, "Krishna", "कृष्णा", 16.1875, 81.1389,
            "Machilipatnam" to "मछलीपट्टनम", "Gudivada" to "गुडीवाड़ा", "Gannavaram" to "गन्नवरम"))
        addAll(dist(ap, apHi, "Kurnool", "कुरनूल", 15.8281, 78.0373,
            "Kurnool" to "कुरनूल", "Adoni" to "अदोनी", "Yemmiganur" to "येम्मिगनूर"))
        addAll(dist(ap, apHi, "Nandyal", "नंद्याल", 15.4786, 78.4836,
            "Nandyal" to "नंद्याल", "Dhone" to "धोने", "Allagadda" to "अल्लागड्डा"))
        addAll(dist(ap, apHi, "NTR", "एनटीआर", 16.5062, 80.6480,
            "Vijayawada" to "विजयवाड़ा", "Nandigama" to "नंदीगामा", "Jaggayyapeta" to "जग्गय्यापेट"))
        addAll(dist(ap, apHi, "Palnadu", "पलनाडु", 16.2359, 80.0490,
            "Narasaraopet" to "नरसारावपेट", "Piduguralla" to "पिडुगुरल्ला", "Sattenapalle" to "सत्तेनापल्ली"))
        addAll(dist(ap, apHi, "Parvathipuram Manyam", "पार्वतीपुरम मान्यम", 18.7836, 83.4281,
            "Parvathipuram" to "पार्वतीपुरम", "Salur" to "सलूर", "Palakonda" to "पालाकोंडा"))
        addAll(dist(ap, apHi, "Prakasam", "प्रकाशम", 15.5057, 80.0499,
            "Ongole" to "ओंगोल", "Markapur" to "मार्कापुर", "Kandukur" to "कंदुकुर"))
        addAll(dist(ap, apHi, "Sri Potti Sriramulu Nellore", "नेल्लोर", 14.4426, 79.9865,
            "Nellore" to "नेल्लोर", "Kavali" to "कावली", "Gudur" to "गुडूर"))
        addAll(dist(ap, apHi, "Sri Sathya Sai", "श्री सत्य साईं", 14.1652, 77.8104,
            "Puttaparthi" to "पुट्टपर्थी", "Hindupur" to "हिंदूपुर", "Dharmavaram" to "धर्मवरम"))
        addAll(dist(ap, apHi, "Srikakulam", "श्रीकाकुलम", 18.2949, 83.8938,
            "Srikakulam" to "श्रीकाकुलम", "Palasa" to "पलासा", "Amadalavalasa" to "अमदालवलासा"))
        addAll(dist(ap, apHi, "Tirupati", "तिरुपति", 13.6288, 79.4192,
            "Tirupati" to "तिरुपति", "Tirumala" to "तिरुमला", "Srikalahasti" to "श्रीकालहस्ती", "Sullurpeta" to "सुलुरपेटा"))
        addAll(dist(ap, apHi, "Visakhapatnam", "विशाखापत्तनम", 17.6868, 83.2185,
            "Visakhapatnam" to "विशाखापत्तनम", "Gajuwaka" to "गाजुवाका", "Bheemunipatnam" to "भीमुनिपट्टनम"))
        addAll(dist(ap, apHi, "Vizianagaram", "विजयनगरम", 18.1067, 83.3956,
            "Vizianagaram" to "विजयनगरम", "Bobbili" to "बोब्बिली", "Cheepurupalli" to "चीपुरुपल्ली"))
        addAll(dist(ap, apHi, "West Godavari", "पश्चिम गोदावरी", 16.5449, 81.5212,
            "Bhimavaram" to "भीमावरम", "Tanuku" to "तनुकु", "Tadepalligudem" to "ताडेपल्लीगुडेम", "Palakollu" to "पालाकोल्लु"))
        addAll(dist(ap, apHi, "Madanapalle", "मदनपल्ले", 13.5503, 78.5029,
            "Madanapalle" to "मदनपल्ले", "Punganur" to "पुंगनूर", "Tamballapalle" to "तंबल्लापल्ले"))
        addAll(dist(ap, apHi, "Markapuram", "मार्कापुरम", 15.7350, 79.2700,
            "Markapuram" to "मार्कापुरम", "Giddalur" to "गिद्दलूर", "Yerragondapalem" to "येर्रागोंडापलेम"))
        addAll(dist(ap, apHi, "Polavaram", "पोलावरम", 17.4422, 81.7775,
            "Rampachodavaram" to "रम्पाचोड़ावरम", "Polavaram" to "पोलावरम", "Chintoor" to "चिंतूर", "Bhadrachalam Road" to "येतापका"))
        addAll(dist(ap, apHi, "YSR Kadapa", "वाईएसआर कडपा", 14.4673, 78.8242,
            "Kadapa" to "कडपा", "Proddatur" to "प्रोद्दातुर", "Pulivendula" to "पुलिवेंदुला"))

        // --- Kerala (14 Districts) ---
        val kl = "Kerala"
        val klHi = "केरल"
        addAll(dist(kl, klHi, "Alappuzha", "अलाप्पुझा", 9.4981, 76.3388,
            "Alappuzha" to "अलाप्पुझा", "Cherthala" to "चेरथला", "Kayamkulam" to "कायमकुलम"))
        addAll(dist(kl, klHi, "Ernakulam", "एर्नाकुलम", 9.9312, 76.2673,
            "Kochi" to "कोच्चि", "Aluva" to "अलुवा", "Perumbavoor" to "पेरुंबावूर", "Muvattupuzha" to "मुवत्तुपुझा"))
        addAll(dist(kl, klHi, "Idukki", "इडुक्की", 9.9189, 77.1025,
            "Painavu" to "पैनवु", "Munnar" to "मुन्नार", "Thodupuzha" to "थोडुपुझा", "Kattappana" to "कट्टाप्पना"))
        addAll(dist(kl, klHi, "Kannur", "कन्नूर", 11.8745, 75.3704,
            "Kannur" to "कन्नूर", "Thalassery" to "थलसेरी", "Payyanur" to "पय्यन्नूर"))
        addAll(dist(kl, klHi, "Kasaragod", "कासरगोड", 12.4996, 74.9869,
            "Kasaragod" to "कासरगोड", "Kanhangad" to "कन्हनगढ़", "Nileshwaram" to "नीलेश्वरम"))
        addAll(dist(kl, klHi, "Kollam", "कोल्लम", 8.8932, 76.6141,
            "Kollam" to "कोल्लम", "Karunagappally" to "करुनागप्पल्ली", "Punalur" to "पुनालुर"))
        addAll(dist(kl, klHi, "Kottayam", "कोट्टायम", 9.5916, 76.5222,
            "Kottayam" to "कोट्टायम", "Changanassery" to "चंगानासेरी", "Pala" to "पाला"))
        addAll(dist(kl, klHi, "Kozhikode", "कोझिकोड", 11.2588, 75.7804,
            "Kozhikode" to "कोझिकोड", "Vadakara" to "वडकरा", "Koyilandy" to "कोयिलांडी"))
        addAll(dist(kl, klHi, "Malappuram", "मलप्पुरम", 11.0510, 76.0711,
            "Malappuram" to "मलप्पुरम", "Manjeri" to "मंजेरी", "Tirur" to "तिरूर", "Perinthalmanna" to "पेरिंथालमन्ना"))
        addAll(dist(kl, klHi, "Palakkad", "पलक्कड़", 10.7867, 76.6548,
            "Palakkad" to "पलक्कड़", "Ottapalam" to "ओट्टापलम", "Shoranur" to "शोरानूर"))
        addAll(dist(kl, klHi, "Pathanamthitta", "पथनमथिट्टा", 9.2648, 76.7870,
            "Pathanamthitta" to "पथनमथिट्टा", "Thiruvalla" to "तिरुवल्ला", "Adoor" to "अदूर"))
        addAll(dist(kl, klHi, "Thiruvananthapuram", "तिरुवनंतपुरम", 8.5241, 76.9366,
            "Thiruvananthapuram" to "तिरुवनंतपुरम", "Neyyattinkara" to "नेय्याट्टिनकरा", "Attingal" to "अट्टिंगल", "Varkala" to "वर्कला"))
        addAll(dist(kl, klHi, "Thrissur", "त्रिशूर", 10.5276, 76.2144,
            "Thrissur" to "त्रिशूर", "Guruvayur" to "गुरुवायूर", "Chalakudy" to "चालाकुडी", "Irinjalakuda" to "इरिन्जालाकुडा"))
        addAll(dist(kl, klHi, "Wayanad", "वायनाड", 11.6854, 76.1320,
            "Kalpetta" to "कलपेट्टा", "Mananthavady" to "मानंथवाडी", "Sulthan Bathery" to "सुल्तान बथेरी"))

        // --- Puducherry (4 Districts) ---
        val py = "Puducherry"
        val pyHi = "पुडुचेरी"
        addAll(dist(py, pyHi, "Karaikal", "कराइकल", 10.9254, 79.8380,
            "Karaikal" to "कराइकल", "Thirunallar" to "तिरुनल्लार"))
        addAll(dist(py, pyHi, "Mahe", "माहे", 11.7012, 75.5364,
            "Mahe" to "माहे", "Palloor" to "पल्लूर"))
        addAll(dist(py, pyHi, "Puducherry", "पुडुचेरी", 11.9416, 79.8083,
            "Puducherry" to "पुडुचेरी", "Oulgaret" to "औलगरेट", "Villianur" to "विल्लियानूर"))
        addAll(dist(py, pyHi, "Yanam", "यनम", 16.7333, 82.2167,
            "Yanam" to "यनम"))

        // --- Andaman & Nicobar Islands (3 Districts) ---
        val an = "Andaman & Nicobar Islands"
        val anHi = "अंडमान और निकोबार द्वीप समूह"
        addAll(dist(an, anHi, "Nicobar", "निकोबार", 7.0398, 93.8165,
            "Car Nicobar" to "कार निकोबार", "Campbell Bay" to "कैंपबेल बे"))
        addAll(dist(an, anHi, "North and Middle Andaman", "उत्तर और मध्य अंडमान", 12.9056, 92.8856,
            "Mayabunder" to "मायाबंदर", "Diglipur" to "दिगलीपुर", "Rangat" to "रंगत"))
        addAll(dist(an, anHi, "South Andaman", "दक्षिण अंडमान", 11.6234, 92.7265,
            "Sri Vijaya Puram (Port Blair)" to "श्री विजय पुरम (पोर्ट ब्लेयर)", "Bambooflat" to "बांसफ्लैट", "Havelock Island" to "हैवलॉक द्वीप"))

        // --- Lakshadweep (1 District) ---
        addAll(dist("Lakshadweep", "लक्षद्वीप", "Lakshadweep", "लक्षद्वीप", 10.5667, 72.6417,
            "Kavaratti" to "कावारत्ती", "Agatti" to "अगत्ती", "Minicoy" to "मिनिकॉय", "Amini" to "अमीनी"))
    }
}
