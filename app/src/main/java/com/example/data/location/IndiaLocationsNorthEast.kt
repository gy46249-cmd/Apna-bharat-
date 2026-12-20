package com.example.data.location

internal val indiaLocationsNorthEast: List<IndianCity> by lazy {
    buildList {
        // --- Assam (35 Districts) ---
        val asEn = "Assam"
        val asHi = "असम"
        addAll(dist(asEn, asHi, "Bajali", "बाजाली", 26.5269, 91.1904, "Pathsala" to "पाठशाला", "Sarupeta" to "सरुपेटा"))
        addAll(dist(asEn, asHi, "Baksa", "बक्सा", 26.6494, 91.4306, "Mushalpur" to "मुसलपुर", "Tamulpur" to "तामुलपुर"))
        addAll(dist(asEn, asHi, "Barpeta", "बारपेटा", 26.3229, 91.0063, "Barpeta" to "बारपेटा", "Barpeta Road" to "बारपेटा रोड", "Howly" to "हाउली"))
        addAll(dist(asEn, asHi, "Biswanath", "विश्वनाथ", 26.7277, 93.1496, "Biswanath Chariali" to "विश्वनाथ चारियाली", "Gohpur" to "गोहपुर"))
        addAll(dist(asEn, asHi, "Bongaigaon", "बोंगाईगांव", 26.4765, 90.5582, "Bongaigaon" to "बोंगाईगांव", "Abhayapuri" to "अभयापुरी"))
        addAll(dist(asEn, asHi, "Cachar", "कछार", 24.8333, 92.7789, "Silchar" to "सिलचर", "Lakhipur" to "लखीपुर", "Sonai" to "सोनाई"))
        addAll(dist(asEn, asHi, "Charaideo", "चराईदेव", 27.0226, 95.0195, "Sonari" to "सोनारी", "Moranhat" to "मोरनहाट"))
        addAll(dist(asEn, asHi, "Chirang", "चिरांग", 26.5210, 90.4714, "Kajalgaon" to "काजलगांव", "Bijni" to "बिजनी"))
        addAll(dist(asEn, asHi, "Darrang", "दरांग", 26.4437, 92.0273, "Mangaldoi" to "मंगलदोई", "Kharupetia" to "खारूपेटिया"))
        addAll(dist(asEn, asHi, "Dhemaji", "धेमाजी", 27.4820, 94.5571, "Dhemaji" to "धेमाजी", "Silapathar" to "सिलापथार"))
        addAll(dist(asEn, asHi, "Dhubri", "धुबरी", 26.0185, 89.9856, "Dhubri" to "धुबरी", "Bilasipara" to "बिलासीपारा", "Gauripur" to "गौरीपुर"))
        addAll(dist(asEn, asHi, "Dibrugarh", "डिब्रूगढ़", 27.4728, 94.9120, "Dibrugarh" to "डिब्रूगढ़", "Naharkatiya" to "नाहरकटिया", "Moran" to "मोरान"))
        addAll(dist(asEn, asHi, "Dima Hasao", "दीमा हसाओ", 25.1670, 93.0160, "Haflong" to "हाफलोंग", "Maibang" to "माईबांग"))
        addAll(dist(asEn, asHi, "Goalpara", "गोलपारा", 26.1710, 90.6210, "Goalpara" to "गोलपारा", "Dudhnoi" to "दुधनोई"))
        addAll(dist(asEn, asHi, "Golaghat", "गोलाघाट", 26.5239, 93.9623, "Golaghat" to "गोलाघाट", "Bokakhat" to "बोकाखात", "Dergaon" to "डेरगांव"))
        addAll(dist(asEn, asHi, "Hailakandi", "हैलाकांडी", 24.6850, 92.5644, "Hailakandi" to "हैलाकांडी", "Lala" to "लाला"))
        addAll(dist(asEn, asHi, "Hojai", "होजाई", 26.0044, 92.8520, "Hojai" to "होजाई", "Lumding" to "लमडिंग", "Lanka" to "लंका"))
        addAll(dist(asEn, asHi, "Jorhat", "जोरहाट", 26.7509, 94.2037, "Jorhat" to "जोरहाट", "Mariani" to "मरियानी", "Teok" to "टियोक"))
        addAll(dist(asEn, asHi, "Kamrup", "कामरूप", 26.3100, 91.5900, "Amingaon" to "अमीनगांव", "Rangia" to "रंगिया", "Hajo" to "हाजो"))
        addAll(dist(asEn, asHi, "Kamrup Metropolitan", "कामरूप महानगर", 26.1445, 91.7362, "Guwahati" to "गुवाहाटी", "Dispur" to "दिसपुर", "Beltola" to "बेलटोला"))
        addAll(dist(asEn, asHi, "Karbi Anglong", "कार्बी आंगलोंग", 25.8400, 93.4300, "Diphu" to "दीफू", "Bokajan" to "बोकाजान"))
        addAll(dist(asEn, asHi, "Karimganj", "करीमगंज", 24.8693, 92.3554, "Karimganj" to "करीमगंज", "Badarpur" to "बदरपुर"))
        addAll(dist(asEn, asHi, "Kokrajhar", "कोकराझार", 26.4014, 90.2667, "Kokrajhar" to "कोकराझार", "Gossaigaon" to "गोसाईगांव"))
        addAll(dist(asEn, asHi, "Lakhimpur", "लखीमपुर", 27.2360, 94.1036, "North Lakhimpur" to "उत्तर लखीमपुर", "Dhakuakhana" to "धाकुआखाना"))
        addAll(dist(asEn, asHi, "Majuli", "माजुली", 26.9500, 94.1667, "Garamur" to "गरमूर", "Kamalabari" to "कमलाबाड़ी"))
        addAll(dist(asEn, asHi, "Morigaon", "मोरीगांव", 26.2500, 92.3500, "Morigaon" to "मोरीगांव", "Jagiroad" to "जागीरोड"))
        addAll(dist(asEn, asHi, "Nagaon", "नगांव", 26.3500, 92.6833, "Nagaon" to "नगांव", "Dhing" to "धींग", "Kaliabor" to "कलियाबोर"))
        addAll(dist(asEn, asHi, "Nalbari", "नलबाड़ी", 26.4445, 91.4347, "Nalbari" to "नलबाड़ी", "Tihu" to "तिहू"))
        addAll(dist(asEn, asHi, "Sivasagar", "शिवसागर", 26.9826, 94.6425, "Sivasagar" to "शिवसागर", "Nazira" to "नजीरा"))
        addAll(dist(asEn, asHi, "Sonitpur", "सोनितपुर", 26.6338, 92.8000, "Tezpur" to "तेजपुर", "Dhekiajuli" to "ढेकियाजुली"))
        addAll(dist(asEn, asHi, "South Salmara-Mankachar", "दक्षिण सलमारा-मनकाचर", 25.5345, 89.8655, "Hatsingimari" to "हाटसिंगिमारी", "Mankachar" to "मनकाचर"))
        addAll(dist(asEn, asHi, "Tamulpur", "तामुलपुर", 26.6365, 91.5718, "Tamulpur" to "तामुलपुर", "Goreswar" to "गोरेश्वर"))
        addAll(dist(asEn, asHi, "Tinsukia", "तिनसुकिया", 27.4886, 95.3558, "Tinsukia" to "तिनसुकिया", "Digboi" to "डिगबोई", "Margherita" to "मार्घेरिटा"))
        addAll(dist(asEn, asHi, "Udalguri", "उदालगुरी", 26.7453, 92.0962, "Udalguri" to "उदालगुरी", "Tangla" to "टांगला"))
        addAll(dist(asEn, asHi, "West Karbi Anglong", "पश्चिम कार्बी आंगलोंग", 25.9500, 92.6000, "Hamren" to "हमरेन", "Donka" to "डोंका"))

        // --- Arunachal Pradesh (28 Districts) ---
        val ar = "Arunachal Pradesh"
        val arHi = "अरुणाचल प्रदेश"
        addAll(dist(ar, arHi, "Anjaw", "अंजॉ", 27.9212, 96.8170, "Hawai" to "हवाई", "Hayuliang" to "हयूलियांग"))
        addAll(dist(ar, arHi, "Bichom", "बिचोम", 27.3100, 92.7600, "Napangphung" to "नापांगफुंग", "Nafra" to "नाफरा", "Lada" to "लादा"))
        addAll(dist(ar, arHi, "Capital Complex (Itanagar)", "कैपिटल कॉम्प्लेक्स (ईटानगर)", 27.0844, 93.6053, "Itanagar" to "ईटानगर", "Naharlagun" to "नाहरलागुन", "Banderdewa" to "बंदरदेवा"))
        addAll(dist(ar, arHi, "Changlang", "चांगलांग", 27.1368, 95.7364, "Changlang" to "चांगलांग", "Miao" to "मियाओ"))
        addAll(dist(ar, arHi, "Dibang Valley", "दिबांग घाटी", 28.8037, 95.8400, "Anini" to "अनिनी"))
        addAll(dist(ar, arHi, "East Kameng", "पूर्वी कामेंग", 27.3248, 93.0468, "Seppa" to "सेप्पा"))
        addAll(dist(ar, arHi, "East Siang", "पूर्वी सियांग", 28.0619, 95.3260, "Pasighat" to "पासीघाट", "Mebo" to "मेबो"))
        addAll(dist(ar, arHi, "Kamle", "कामले", 27.6000, 94.0000, "Raga" to "रागा"))
        addAll(dist(ar, arHi, "Keyi Panyor", "केई पन्योर", 27.4500, 93.7500, "Yachuli" to "याचुली"))
        addAll(dist(ar, arHi, "Kra Daadi", "क्रा दादी", 27.8000, 93.5000, "Jamin" to "जामिन", "Palin" to "पालिन"))
        addAll(dist(ar, arHi, "Kurung Kumey", "कुरुंग कुमे", 27.8900, 93.3600, "Koloriang" to "कोलोरियांग"))
        addAll(dist(ar, arHi, "Lepa Rada", "लेपा राडा", 27.9800, 94.6800, "Basar" to "बसार"))
        addAll(dist(ar, arHi, "Lohit", "लोहित", 27.9210, 96.1660, "Tezu" to "तेजू", "Wakro" to "वाक्रो"))
        addAll(dist(ar, arHi, "Longding", "लोंगडिंग", 26.8600, 95.3200, "Longding" to "लोंगडिंग"))
        addAll(dist(ar, arHi, "Lower Dibang Valley", "निचली दिबांग घाटी", 28.1400, 95.8300, "Roing" to "रोइंग"))
        addAll(dist(ar, arHi, "Lower Siang", "निचली सियांग", 27.8700, 94.7500, "Likabali" to "लिकाबली"))
        addAll(dist(ar, arHi, "Lower Subansiri", "निचली सुबनसिरी", 27.5449, 93.8196, "Ziro" to "जीरो"))
        addAll(dist(ar, arHi, "Namsai", "नामसाई", 27.6694, 95.8628, "Namsai" to "नामसाई", "Mahadevpur" to "महादेवपुर"))
        addAll(dist(ar, arHi, "Pakke-Kessang", "पक्के-केसांग", 27.1800, 93.2000, "Lemmi" to "लेम्मी"))
        addAll(dist(ar, arHi, "Papum Pare", "पापुम पारे", 27.1450, 93.7200, "Yupia" to "यूपिया", "Doimukh" to "दोईमुख", "Sagalee" to "सगाली"))
        addAll(dist(ar, arHi, "Shi Yomi", "शी योमी", 28.5900, 94.1500, "Tato" to "टाटो", "Mechuka" to "मेचुका"))
        addAll(dist(ar, arHi, "Siang", "सियांग", 28.2000, 95.0000, "Boleng" to "बोलेंग", "Pangin" to "पांगिन"))
        addAll(dist(ar, arHi, "Tawang", "तवांग", 27.5861, 91.8594, "Tawang" to "तवांग", "Lumla" to "लुमला"))
        addAll(dist(ar, arHi, "Tirap", "तिरप", 27.0200, 95.5000, "Khonsa" to "खोंसा", "Deomali" to "देवमाली"))
        addAll(dist(ar, arHi, "Upper Siang", "ऊपरी सियांग", 28.6000, 95.0500, "Yingkiong" to "यिंगकिओंग"))
        addAll(dist(ar, arHi, "Upper Subansiri", "ऊपरी सुबनसिरी", 27.9900, 94.2200, "Daporijo" to "दापोरिजो"))
        addAll(dist(ar, arHi, "West Kameng", "पश्चिम कामेंग", 27.2645, 92.4241, "Bomdila" to "बोमडिला", "Dirang" to "दिरांग", "Bhalukpong" to "भालुकपोंग"))
        addAll(dist(ar, arHi, "West Siang", "पश्चिम सियांग", 28.1700, 94.8000, "Aalo (Along)" to "आलो"))

        // --- Manipur (16 Districts) ---
        val mn = "Manipur"
        val mnHi = "मणिपुर"
        addAll(dist(mn, mnHi, "Bishnupur", "बिष्णुपुर", 24.6300, 93.7700, "Bishnupur" to "बिष्णुपुर", "Moirang" to "मोइरांग"))
        addAll(dist(mn, mnHi, "Chandel", "चंदेल", 24.3300, 94.0000, "Chandel" to "चंदेल"))
        addAll(dist(mn, mnHi, "Churachandpur", "चुराचांदपुर", 24.3333, 93.6833, "Churachandpur" to "चुराचांदपुर"))
        addAll(dist(mn, mnHi, "Imphal East", "इम्फाल पूर्व", 24.8200, 93.9600, "Porompat" to "पोरोमपात", "Jiribam Road" to "लैमलोंग"))
        addAll(dist(mn, mnHi, "Imphal West", "इम्फाल पश्चिम", 24.8170, 93.9368, "Imphal" to "इम्फाल", "Lamphelpat" to "लैमफेलपात"))
        addAll(dist(mn, mnHi, "Jiribam", "जिरीबाम", 24.8000, 93.1200, "Jiribam" to "जिरीबाम"))
        addAll(dist(mn, mnHi, "Kakching", "काकचिंग", 24.4962, 93.9800, "Kakching" to "काकचिंग", "Sugnu" to "सुगनू"))
        addAll(dist(mn, mnHi, "Kamjong", "कमजोंग", 24.8600, 94.5000, "Kamjong" to "कमजोंग"))
        addAll(dist(mn, mnHi, "Kangpokpi", "कांगपोकपी", 25.1500, 93.9700, "Kangpokpi" to "कांगपोकपी"))
        addAll(dist(mn, mnHi, "Noney", "नोनी", 24.8500, 93.6000, "Longmai (Noney)" to "नोनी"))
        addAll(dist(mn, mnHi, "Pherzawl", "फेरजोल", 24.2500, 93.3500, "Pherzawl" to "फेरजोल"))
        addAll(dist(mn, mnHi, "Senapati", "सेनापति", 25.2700, 94.0200, "Senapati" to "सेनापति", "Mao" to "माओ"))
        addAll(dist(mn, mnHi, "Tamenglong", "तामेंगलोंग", 24.9900, 93.5000, "Tamenglong" to "तामेंगलोंग"))
        addAll(dist(mn, mnHi, "Tengnoupal", "टेंग्नौपाल", 24.3800, 94.1500, "Tengnoupal" to "टेंग्नौपाल", "Moreh" to "मोरेह"))
        addAll(dist(mn, mnHi, "Thoubal", "थौबल", 24.6300, 94.0000, "Thoubal" to "थौबल", "Lilong" to "लिलोंग"))
        addAll(dist(mn, mnHi, "Ukhrul", "उखरुल", 25.1000, 94.3700, "Ukhrul" to "उखरुल"))

        // --- Meghalaya (12 Districts) ---
        val ml = "Meghalaya"
        val mlHi = "मेघालय"
        addAll(dist(ml, mlHi, "East Garo Hills", "पूर्वी गारो हिल्स", 25.5600, 90.6100, "Williamnagar" to "विलियमनगर"))
        addAll(dist(ml, mlHi, "East Jaintia Hills", "पूर्वी जयंतिया हिल्स", 25.3500, 92.3600, "Khliehriat" to "खलीहरियाट"))
        addAll(dist(ml, mlHi, "East Khasi Hills", "पूर्वी खासी हिल्स", 25.5788, 91.8933, "Shillong" to "शिलांग", "Cherrapunji (Sohra)" to "चेरापूंजी", "Mawsynram" to "मौसिनराम"))
        addAll(dist(ml, mlHi, "Eastern West Khasi Hills", "पूर्वी पश्चिम खासी हिल्स", 25.5500, 91.5600, "Mairang" to "मैरांग"))
        addAll(dist(ml, mlHi, "North Garo Hills", "उत्तरी गारो हिल्स", 25.9000, 90.6000, "Resubelpara" to "रेसुबेलपारा"))
        addAll(dist(ml, mlHi, "Ri Bhoi", "री भोई", 25.9000, 91.8800, "Nongpoh" to "नोंगपोह", "Byrnihat" to "बर्नीहाट"))
        addAll(dist(ml, mlHi, "South Garo Hills", "दक्षिणी गारो हिल्स", 25.2000, 90.6300, "Baghmara" to "बाघमारा"))
        addAll(dist(ml, mlHi, "South West Garo Hills", "दक्षिण पश्चिम गारो हिल्स", 25.4600, 89.9400, "Ampati" to "अम्पाती"))
        addAll(dist(ml, mlHi, "South West Khasi Hills", "दक्षिण पश्चिम खासी हिल्स", 25.3700, 91.4500, "Mawkyrwat" to "मॉकिर्वत"))
        addAll(dist(ml, mlHi, "West Garo Hills", "पश्चिम गारो हिल्स", 25.5141, 90.2032, "Tura" to "तुरा"))
        addAll(dist(ml, mlHi, "West Jaintia Hills", "पश्चिम जयंतिया हिल्स", 25.4500, 92.2000, "Jowai" to "जोवाई", "Dawki" to "डावकी"))
        addAll(dist(ml, mlHi, "West Khasi Hills", "पश्चिम खासी हिल्स", 25.5200, 91.2600, "Nongstoin" to "नोंगस्टोइन"))

        // --- Nagaland (17 Districts) ---
        val nl = "Nagaland"
        val nlHi = "नागालैंड"
        addAll(dist(nl, nlHi, "Chumoukedima", "चुमूकेदिमा", 25.7900, 93.7700, "Chumoukedima" to "चुमूकेदिमा"))
        addAll(dist(nl, nlHi, "Dimapur", "दीमापुर", 25.9091, 93.7266, "Dimapur" to "दीमापुर"))
        addAll(dist(nl, nlHi, "Kiphire", "किफिर", 25.8900, 94.7800, "Kiphire" to "किफिर"))
        addAll(dist(nl, nlHi, "Kohima", "कोहिमा", 25.6751, 94.1086, "Kohima" to "कोहिमा", "Jotsoma" to "जोत्सोमा"))
        addAll(dist(nl, nlHi, "Longleng", "लोंगलेंग", 26.4800, 94.8100, "Longleng" to "लोंगलेंग"))
        addAll(dist(nl, nlHi, "Meluri", "मेलुरी", 25.6914, 94.6464, "Meluri" to "मेलुरी", "Phokhungri" to "फोखुंग्री", "Akhegwo" to "अखेग्वो"))
        addAll(dist(nl, nlHi, "Mokokchung", "मोकोकचुंग", 26.3228, 94.5138, "Mokokchung" to "मोकोकचुंग"))
        addAll(dist(nl, nlHi, "Mon", "मोन", 26.7300, 95.0700, "Mon" to "मोन"))
        addAll(dist(nl, nlHi, "Niuland", "न्यूलैंड", 25.9300, 93.8600, "Niuland" to "न्यूलैंड"))
        addAll(dist(nl, nlHi, "Noklak", "नोकलाक", 26.2000, 95.0100, "Noklak" to "नोकलाक"))
        addAll(dist(nl, nlHi, "Peren", "पेरेन", 25.5100, 93.7400, "Peren" to "पेरेन", "Jalukie" to "जलुकी"))
        addAll(dist(nl, nlHi, "Phek", "फेक", 25.6600, 94.4700, "Phek" to "फेक", "Pfutsero" to "फुत्सेरो"))
        addAll(dist(nl, nlHi, "Shamator", "शामटोर", 26.0600, 94.8400, "Shamator" to "शामटोर"))
        addAll(dist(nl, nlHi, "Tseminyu", "त्सेमिन्यू", 25.9300, 94.2200, "Tseminyu" to "त्सेमिन्यू"))
        addAll(dist(nl, nlHi, "Tuensang", "तुएनसांग", 26.2700, 94.8200, "Tuensang" to "तुएनसांग"))
        addAll(dist(nl, nlHi, "Wokha", "वोखा", 26.0900, 94.2700, "Wokha" to "वोखा"))
        addAll(dist(nl, nlHi, "Zunheboto", "जुनहेबोतो", 25.9700, 94.5200, "Zunheboto" to "जुनहेबोतो"))

        // --- Tripura (8 Districts) ---
        val tr = "Tripura"
        val trHi = "त्रिपुरा"
        addAll(dist(tr, trHi, "Dhalai", "धलाई", 23.9200, 91.9000, "Ambassa" to "अंबासा", "Kamalpur" to "कमलपुर"))
        addAll(dist(tr, trHi, "Gomati", "गोमती", 23.5300, 91.4900, "Udaipur" to "उदयपुर", "Amarpur" to "अमरपुर"))
        addAll(dist(tr, trHi, "Khowai", "खोवाई", 24.0600, 91.6000, "Khowai" to "खोवाई", "Teliamura" to "तेलियामुरा"))
        addAll(dist(tr, trHi, "North Tripura", "उत्तरी त्रिपुरा", 24.3700, 92.1700, "Dharmanagar" to "धर्मनगर", "Panisagar" to "पानीसागर"))
        addAll(dist(tr, trHi, "Sepahijala", "सिपाहीजाला", 23.6200, 91.3600, "Bishramganj" to "विश्रामगंज", "Sonamura" to "सोनामुरा"))
        addAll(dist(tr, trHi, "South Tripura", "दक्षिणी त्रिपुरा", 23.2500, 91.4500, "Belonia" to "बेलोनिया", "Sabroom" to "सबरूम"))
        addAll(dist(tr, trHi, "Unakoti", "उनाकोटी", 24.3200, 92.0100, "Kailashahar" to "कैलाशहर", "Kumarghat" to "कुमारघाट"))
        addAll(dist(tr, trHi, "West Tripura", "पश्चिम त्रिपुरा", 23.8315, 91.2868, "Agartala" to "अगरतला", "Mohanpur" to "मोहनपुर", "Jirania" to "जीरानिया"))

        // --- Mizoram (11 Districts) ---
        val mz = "Mizoram"
        val mzHi = "मिजोरम"
        addAll(dist(mz, mzHi, "Aizawl", "आइजोल", 23.7271, 92.7176, "Aizawl" to "आइजोल", "Sairang" to "सैरंग"))
        addAll(dist(mz, mzHi, "Champhai", "चम्फाई", 23.4600, 93.3300, "Champhai" to "चम्फाई"))
        addAll(dist(mz, mzHi, "Hnahthial", "हनथियाल", 22.9700, 92.9300, "Hnahthial" to "हनथियाल"))
        addAll(dist(mz, mzHi, "Khawzawl", "खॉजोल", 23.5300, 93.1800, "Khawzawl" to "खॉजोल"))
        addAll(dist(mz, mzHi, "Kolasib", "कोलासिब", 24.2200, 92.6800, "Kolasib" to "कोलासिब", "Vairengte" to "वैरेंगटे"))
        addAll(dist(mz, mzHi, "Lawngtlai", "लोंगतलाई", 22.5300, 92.8900, "Lawngtlai" to "लोंगतलाई"))
        addAll(dist(mz, mzHi, "Lunglei", "लुंगलेई", 22.8900, 92.7300, "Lunglei" to "लुंगलेई"))
        addAll(dist(mz, mzHi, "Mamit", "मामित", 23.9300, 92.4900, "Mamit" to "मामित"))
        addAll(dist(mz, mzHi, "Saiha", "सियाहा", 22.4900, 92.9800, "Saiha" to "सियाहा"))
        addAll(dist(mz, mzHi, "Saitual", "सैतुअल", 23.6800, 92.9600, "Saitual" to "सैतुअल"))
        addAll(dist(mz, mzHi, "Serchhip", "सेरछिप", 23.3000, 92.8600, "Serchhip" to "सेरछिप"))

        // --- Sikkim (6 Districts) ---
        val sk = "Sikkim"
        val skHi = "सिक्किम"
        addAll(dist(sk, skHi, "Gangtok", "गंगटोक", 27.3314, 88.6138, "Gangtok" to "गंगटोक", "Singtam" to "सिंगताम"))
        addAll(dist(sk, skHi, "Gyalshing", "ग्यालशिंग", 27.2895, 88.2572, "Gyalshing" to "ग्यालशिंग", "Pelling" to "पेलिंग"))
        addAll(dist(sk, skHi, "Mangan", "मंगन", 27.5096, 88.5320, "Mangan" to "मंगन", "Lachung" to "लाचुंग"))
        addAll(dist(sk, skHi, "Namchi", "नामची", 27.1650, 88.3639, "Namchi" to "नामची", "Ravangla" to "रवंगला"))
        addAll(dist(sk, skHi, "Pakyong", "पाकयोंग", 27.2320, 88.5960, "Pakyong" to "पाकयोंग", "Rangpo" to "रंगपो"))
        addAll(dist(sk, skHi, "Soreng", "सोरेंग", 27.1667, 88.2000, "Soreng" to "सोरेंग", "Jorethang" to "जोरेथांग"))
    }
}
