package com.example.data.location

internal val indiaLocationsEast: List<IndianCity> by lazy {
    buildList {
        // --- Bihar (38 Districts) ---
        val br = "Bihar"
        val brHi = "बिहार"
        addAll(dist(br, brHi, "Araria", "अररिया", 26.1489, 87.4563,
            "Araria" to "अररिया", "Forbesganj" to "फारबिसगंज", "Jogbani" to "जोगबनी", "Raniganj" to "रानीगंज"))
        addAll(dist(br, brHi, "Arwal", "अरवल", 25.2529, 84.6775,
            "Arwal" to "अरवल", "Kurtha" to "कुर्था", "Karpi" to "करपी"))
        addAll(dist(br, brHi, "Aurangabad", "औरंगाबाद", 24.7536, 84.3742,
            "Aurangabad" to "औरंगाबाद", "Daudnagar" to "दाउदनगर", "Nabinagar" to "नबीनगर", "Rafiganj" to "रफीगंज"))
        addAll(dist(br, brHi, "Banka", "बांका", 24.8879, 86.9242,
            "Banka" to "बांका", "Amarpur" to "अमरपुर", "Katoria" to "कटोरिया", "Barahat" to "बाराहाट"))
        addAll(dist(br, brHi, "Begusarai", "बेगूसराय", 25.4182, 86.1272,
            "Begusarai" to "बेगूसराय", "Barauni" to "बरौनी", "Teghra" to "तेघड़ा", "Bakhri" to "बखरी"))
        addAll(dist(br, brHi, "Bhagalpur", "भागलपुर", 25.2425, 86.9842,
            "Bhagalpur" to "भागलपुर", "Naugachhia" to "नवगछिया", "Kahalgaon" to "कहलगांव", "Sultanganj" to "सुल्तानगंज"))
        addAll(dist(br, brHi, "Bhojpur", "भोजपुर", 25.5560, 84.6603,
            "Arrah (Ara)" to "आरा", "Jagdishpur" to "जगदीशपुर", "Piro" to "पीरो", "Koilwar" to "कोइलवर"))
        addAll(dist(br, brHi, "Buxar", "बक्सर", 25.5647, 83.9777,
            "Buxar" to "बक्सर", "Dumraon" to "डुमरांव", "Rajpur" to "राजपुर", "Itarhi" to "इटाढ़ी"))
        addAll(dist(br, brHi, "Darbhanga", "दरभंगा", 26.1542, 85.8918,
            "Darbhanga" to "दरभंगा", "Benipur" to "बेनीपुर", "Biraul" to "बिरौल", "Baheri" to "बहेड़ी"))
        addAll(dist(br, brHi, "East Champaran", "पूर्वी चंपारण", 26.6470, 84.9096,
            "Motihari" to "मोतिहारी", "Raxaul" to "रक्सौल", "Chakia" to "चकिया", "Areraj" to "अरेराज"))
        addAll(dist(br, brHi, "Gaya", "गया", 24.7914, 85.0002,
            "Gaya" to "गया", "Bodh Gaya" to "बोधगया", "Sherghati" to "शेरघाटी", "Tekari" to "टेकारी", "Wazirganj" to "वजीरगंज"))
        addAll(dist(br, brHi, "Gopalganj", "गोपालगंज", 26.4673, 84.4366,
            "Gopalganj" to "गोपालगंज", "Hathua" to "हथुआ", "Mirganj" to "मीरगंज", "Barauli" to "बरौली"))
        addAll(dist(br, brHi, "Jamui", "जमुई", 24.9225, 86.2244,
            "Jamui" to "जमुई", "Jhajha" to "झाझा", "Sikandra" to "सिकंदरा", "Chakai" to "चकाई"))
        addAll(dist(br, brHi, "Jehanabad", "जहानाबाद", 25.2131, 84.9877,
            "Jehanabad" to "जहानाबाद", "Makhdumpur" to "मखदुमपुर", "Ghosi" to "घोसी"))
        addAll(dist(br, brHi, "Kaimur (Bhabua)", "कैमूर (भभुआ)", 25.0419, 83.6079,
            "Bhabua" to "भभुआ", "Mohania" to "मोहनिया", "Ramgarh" to "रामगढ़", "Chainpur" to "चैनपुर"))
        addAll(dist(br, brHi, "Katihar", "कटिहार", 25.5540, 87.5675,
            "Katihar" to "कटिहार", "Barsoi" to "बारसोई", "Manihari" to "मनिहारी", "Kursela" to "कुर्सेला"))
        addAll(dist(br, brHi, "Khagaria", "खगड़िया", 25.5030, 86.4730,
            "Khagaria" to "खगड़िया", "Gogri Jamalpur" to "गोगरी जमालपुर", "Parbatta" to "परबत्ता"))
        addAll(dist(br, brHi, "Kishanganj", "किशनगंज", 26.0982, 87.9481,
            "Kishanganj" to "किशनगंज", "Thakurganj" to "ठाकुरगंज", "Bahadurganj" to "बहादुरगंज"))
        addAll(dist(br, brHi, "Lakhisarai", "लखीसराय", 25.1741, 86.0928,
            "Lakhisarai" to "लखीसराय", "Barahiya" to "बड़हिया", "Surajgarha" to "सूर्यगढ़ा"))
        addAll(dist(br, brHi, "Madhepura", "मधेपुरा", 25.9225, 86.7945,
            "Madhepura" to "मधेपुरा", "Udakishunganj" to "उदाकिशुनगंज", "Murliganj" to "मुरलीगंज"))
        addAll(dist(br, brHi, "Madhubani", "मधुबनी", 26.3484, 86.0713,
            "Madhubani" to "मधुबनी", "Jhanjharpur" to "झंझारपुर", "Jaynagar" to "जयनगर", "Benipatti" to "बेनीपट्टी"))
        addAll(dist(br, brHi, "Munger", "मुंगेर", 25.3708, 86.4734,
            "Munger" to "मुंगेर", "Jamalpur" to "जमालपुर", "Kharagpur" to "खड़गपुर", "Tarapur" to "तारापुर"))
        addAll(dist(br, brHi, "Muzaffarpur", "मुजफ्फरपुर", 26.1209, 85.3647,
            "Muzaffarpur" to "मुजफ्फरपुर", "Motipur" to "मोतीपुर", "Kanti" to "कांटी", "Saraiya" to "सरैया"))
        addAll(dist(br, brHi, "Nalanda", "नालंदा", 25.1357, 85.4436,
            "Bihar Sharif" to "बिहार शरीफ", "Rajgir" to "राजगीर", "Hilsa" to "हिलसा", "Islampur" to "इस्लामपुर"))
        addAll(dist(br, brHi, "Nawada", "नवादा", 24.8886, 85.5432,
            "Nawada" to "नवादा", "Hisua" to "हिसुआ", "Rajauli" to "रजौली", "Warisaliganj" to "वारिसलीगंज"))
        addAll(dist(br, brHi, "Patna", "पटना", 25.5941, 85.1376,
            "Patna" to "पटना", "Danapur" to "दानापुर", "Barh" to "बाढ़", "Masaurhi" to "मसौढ़ी", "Mokama" to "मोकामा", "Bihta" to "बिहटा", "Fatuha" to "फतुहा"))
        addAll(dist(br, brHi, "Purnia", "पूर्णिया", 25.7771, 87.4753,
            "Purnia" to "पूर्णिया", "Banmankhi" to "बनमनखी", "Kasba" to "कसबा", "Dhamdaha" to "धमदाहा"))
        addAll(dist(br, brHi, "Rohtas", "रोहतास", 24.9486, 84.0315,
            "Sasaram" to "सासाराम", "Dehri-on-Sone" to "डेहरी-ऑन-सोन", "Bikramganj" to "बिक्रमगंज", "Nokha" to "नोखा"))
        addAll(dist(br, brHi, "Saharsa", "सहरसा", 25.8806, 86.5974,
            "Saharsa" to "सहरसा", "Simri Bakhtiyarpur" to "सिमरी बख्तियारपुर", "Sonbarsa" to "सोनबरसा"))
        addAll(dist(br, brHi, "Samastipur", "समस्तीपुर", 25.8629, 85.7811,
            "Samastipur" to "समस्तीपुर", "Dalsinghsarai" to "दलसिंहसराय", "Rosera" to "रोसड़ा", "Patori" to "पटोरी"))
        addAll(dist(br, brHi, "Saran", "सारण", 25.7815, 84.7499,
            "Chhapra" to "छपरा", "Sonepur" to "सोनपुर", "Marhaura" to "मढ़ौरा", "Dighwara" to "दिघवारा"))
        addAll(dist(br, brHi, "Sheikhpura", "शेखपुरा", 25.1404, 85.8548,
            "Sheikhpura" to "शेखपुरा", "Barbigha" to "बरबीघा", "Chewara" to "चेवाड़ा"))
        addAll(dist(br, brHi, "Sheohar", "शिवहर", 26.5173, 85.2916,
            "Sheohar" to "शिवहर", "Tariyani" to "तरियानी", "Piprahi" to "पिपराही"))
        addAll(dist(br, brHi, "Sitamarhi", "सीतामढ़ी", 26.5887, 85.4900,
            "Sitamarhi" to "सीतामढ़ी", "Bairgania" to "बैरगनिया", "Pupri" to "पुपरी", "Belsand" to "बेलसंड"))
        addAll(dist(br, brHi, "Siwan", "सीवान", 26.2244, 84.3600,
            "Siwan" to "सीवान", "Maharajganj" to "महाराजगंज", "Mairwa" to "मैरवा", "Ziradei" to "जीरादेई"))
        addAll(dist(br, brHi, "Supaul", "सुपौल", 26.1225, 86.6050,
            "Supaul" to "सुपौल", "Birpur" to "बीरपुर", "Nirmali" to "निर्मली", "Triveniganj" to "त्रिवेणीगंज"))
        addAll(dist(br, brHi, "Vaishali", "वैशाली", 25.6890, 85.2179,
            "Hajipur" to "हाजीपुर", "Mahnar" to "महनार", "Lalganj" to "लालगंज", "Mahua" to "महुआ"))
        addAll(dist(br, brHi, "West Champaran", "पश्चिम चंपारण", 26.8016, 84.5029,
            "Bettiah" to "बेतिया", "Bagaha" to "बगहा", "Narkatiaganj" to "नरकटियागंज", "Ramnagar" to "रामनगर"))

        // --- Jharkhand (24 Districts) ---
        val jh = "Jharkhand"
        val jhHi = "झारखंड"
        addAll(dist(jh, jhHi, "Bokaro", "बोकारो", 23.6693, 86.1511,
            "Bokaro Steel City" to "बोकारो स्टील सिटी", "Chas" to "चास", "Phusro" to "फुसरो", "Bermo" to "बेरमो"))
        addAll(dist(jh, jhHi, "Chatra", "चतरा", 24.2059, 84.8722,
            "Chatra" to "चतरा", "Simaria" to "सिमरिया", "Itkhori" to "इटखोरी"))
        addAll(dist(jh, jhHi, "Deoghar", "देवघर", 24.4852, 86.6948,
            "Deoghar" to "देवघर", "Madhupur" to "मधुपुर", "Jasidih" to "जसीडीह", "Sarath" to "सारठ"))
        addAll(dist(jh, jhHi, "Dhanbad", "धनबाद", 23.7957, 86.4304,
            "Dhanbad" to "धनबाद", "Jharia" to "झरिया", "Sindri" to "सिंदरी", "Katras" to "कतरास"))
        addAll(dist(jh, jhHi, "Dumka", "दुमका", 24.2683, 87.2485,
            "Dumka" to "दुमका", "Basukinath" to "बासुकीनाथ", "Jarmundi" to "जरमुंडी"))
        addAll(dist(jh, jhHi, "East Singhbhum", "पूर्वी सिंहभूम", 22.8046, 86.2029,
            "Jamshedpur" to "जमशेदपुर", "Ghatshila" to "घाटशिला", "Chakulia" to "चाकुलिया", "Baharagora" to "बहरागोड़ा"))
        addAll(dist(jh, jhHi, "Garhwa", "गढ़वा", 24.1614, 83.8065,
            "Garhwa" to "गढ़वा", "Nagar Untari" to "नगर उंटारी", "Ranka" to "रंका"))
        addAll(dist(jh, jhHi, "Giridih", "गिरिडीह", 24.1870, 86.3082,
            "Giridih" to "गिरिडीह", "Isri" to "इसरी", "Sariya" to "सरिया", "Dhanwar" to "धनवार"))
        addAll(dist(jh, jhHi, "Godda", "गोड्डा", 24.8255, 87.2130,
            "Godda" to "गोड्डा", "Mahagama" to "महागामा", "Poreyahat" to "पोड़ैयाहाट"))
        addAll(dist(jh, jhHi, "Gumla", "गुमला", 23.0439, 84.5390,
            "Gumla" to "गुमला", "Sisai" to "सिसई", "Basia" to "बसिया"))
        addAll(dist(jh, jhHi, "Hazaribagh", "हज़ारीबाग", 23.9925, 85.3637,
            "Hazaribagh" to "हज़ारीबाग", "Barhi" to "बरही", "Bishnugarh" to "बिष्णुगढ़", "Ichak" to "इचाक"))
        addAll(dist(jh, jhHi, "Jamtara", "जामताड़ा", 23.9633, 86.8037,
            "Jamtara" to "जामताड़ा", "Mihijam" to "मिहिजाम", "Nala" to "नाला"))
        addAll(dist(jh, jhHi, "Khunti", "खूंटी", 23.0772, 85.2782,
            "Khunti" to "खूंटी", "Torpa" to "तोरपा", "Murhu" to "मुरहू"))
        addAll(dist(jh, jhHi, "Koderma", "कोडरमा", 24.4676, 85.5936,
            "Koderma" to "कोडरमा", "Jhumri Telaiya" to "झुमरी तिलैया", "Domchanch" to "डोमचांच"))
        addAll(dist(jh, jhHi, "Latehar", "लातेहार", 23.7440, 84.4968,
            "Latehar" to "लातेहार", "Netarhat" to "नेतरहाट", "Chandwa" to "चंदवा"))
        addAll(dist(jh, jhHi, "Lohardaga", "लोहरदगा", 23.4337, 84.6824,
            "Lohardaga" to "लोहरदगा", "Kuru" to "कुरू", "Senha" to "सेन्हा"))
        addAll(dist(jh, jhHi, "Pakur", "पाकुड़", 24.6330, 87.8490,
            "Pakur" to "पाकुड़", "Maheshpur" to "महेशपुर", "Hiranpur" to "हिरणपुर"))
        addAll(dist(jh, jhHi, "Palamu", "पलामू", 24.0419, 84.0725,
            "Medininagar (Daltonganj)" to "मेदिनीनगर (डाल्टनगंज)", "Hussainabad" to "हुसैनाबाद", "Chhatarpur" to "छतरपुर"))
        addAll(dist(jh, jhHi, "Ramgarh", "रामगढ़", 23.6305, 85.5194,
            "Ramgarh" to "रामगढ़", "Patratu" to "पतरातू", "Gola" to "गोला"))
        addAll(dist(jh, jhHi, "Ranchi", "रांची", 23.3441, 85.3096,
            "Ranchi" to "रांची", "Bundu" to "बुंडू", "Kanke" to "कांके", "Tamar" to "तमाड़", "Ormanjhi" to "ओरमांझी"))
        addAll(dist(jh, jhHi, "Sahibganj", "साहिबगंज", 25.2383, 87.6468,
            "Sahibganj" to "साहिबगंज", "Rajmahal" to "राजमहल", "Barharwa" to "बरहरवा"))
        addAll(dist(jh, jhHi, "Seraikela Kharsawan", "सरायकेला खरसावां", 22.7000, 85.9300,
            "Seraikela" to "सरायकेला", "Adityapur" to "आदित्यपुर", "Chandil" to "चांडिल"))
        addAll(dist(jh, jhHi, "Simdega", "सिमडेगा", 22.6167, 84.5000,
            "Simdega" to "सिमडेगा", "Kolebira" to "कोलेबिरा", "Thethaitangar" to "ठेठईटांगर"))
        addAll(dist(jh, jhHi, "West Singhbhum", "पश्चिम सिंहभूम", 22.5515, 85.8047,
            "Chaibasa" to "चाईबासा", "Chakradharpur" to "चक्रधरपुर", "Noamundi" to "नोआमुंडी"))

        // --- West Bengal (23 Districts) ---
        val wb = "West Bengal"
        val wbHi = "पश्चिम बंगाल"
        addAll(dist(wb, wbHi, "Alipurduar", "अलीपुरद्वार", 26.4919, 89.5271,
            "Alipurduar" to "अलीपुरद्वार", "Jaigaon" to "जयगांव", "Falakata" to "फलाकाटा"))
        addAll(dist(wb, wbHi, "Bankura", "बांकुड़ा", 23.2313, 87.0784,
            "Bankura" to "बांकुड़ा", "Bishnupur" to "बिष्णुपुर", "Khatra" to "खतरा"))
        addAll(dist(wb, wbHi, "Birbhum", "बीरभूम", 23.8402, 87.6186,
            "Suri" to "सिउड़ी", "Bolpur (Shantiniketan)" to "बोलपुर (शांतिनिकेतन)", "Rampurhat" to "रामपुरहाट"))
        addAll(dist(wb, wbHi, "Cooch Behar", "कूचबिहार", 26.3452, 89.4482,
            "Cooch Behar" to "कूचबिहार", "Dinhata" to "दिनहाटा", "Mathabhanga" to "माथाभांगा"))
        addAll(dist(wb, wbHi, "Dakshin Dinajpur", "दक्षिण दिनाजपुर", 25.2289, 88.7866,
            "Balurghat" to "बालुरघाट", "Gangarampur" to "गंगारामपुर", "Buniadpur" to "बुनियादपुर"))
        addAll(dist(wb, wbHi, "Darjeeling", "दार्जिलिंग", 26.7271, 88.3953,
            "Siliguri" to "सिलीगुड़ी", "Darjeeling" to "दार्जिलिंग", "Kurseong" to "कुर्सियांग", "Mirik" to "मिरिक"))
        addAll(dist(wb, wbHi, "Hooghly", "हुगली", 22.8963, 88.2461,
            "Chinsurah" to "चिनसुरा", "Serampore" to "श्रीरामपुर", "Chandannagar" to "चंदननगर", "Arambagh" to "आरामबाग"))
        addAll(dist(wb, wbHi, "Howrah", "हावड़ा", 22.5958, 88.2636,
            "Howrah" to "हावड़ा", "Uluberia" to "उलुबेड़िया", "Bally" to "बाली", "Domjur" to "डोमजूर"))
        addAll(dist(wb, wbHi, "Jalpaiguri", "जलपाईगुड़ी", 26.5435, 88.7196,
            "Jalpaiguri" to "जलपाईगुड़ी", "Malbazar" to "मालबाजार", "Dhupguri" to "धूपगुड़ी"))
        addAll(dist(wb, wbHi, "Jhargram", "झाड़ग्राम", 22.4550, 86.9974,
            "Jhargram" to "झाड़ग्राम", "Gopiballavpur" to "गोपीबल्लभपुर", "Belpahari" to "बेलपहाड़ी"))
        addAll(dist(wb, wbHi, "Kalimpong", "कलिम्पोंग", 27.0594, 88.4695,
            "Kalimpong" to "कलिम्पोंग", "Pedong" to "पेडोंग", "Lava" to "लावा"))
        addAll(dist(wb, wbHi, "Kolkata", "कोलकाता", 22.5726, 88.3639,
            "Kolkata" to "कोलकाता", "Salt Lake" to "साल्ट लेक", "Jadavpur" to "जादवपुर", "Behala" to "बेहाला"))
        addAll(dist(wb, wbHi, "Malda", "मालदा", 25.0108, 88.1411,
            "English Bazar (Malda)" to "इंग्लिश बाज़ार (मालदा)", "Chanchal" to "चांचल", "Gazole" to "गजोल"))
        addAll(dist(wb, wbHi, "Murshidabad", "मुर्शिदाबाद", 24.0984, 88.2515,
            "Baharampur" to "बहरमपुर", "Jangipur" to "जंगीपुर", "Lalbagh" to "लालबाग", "Kandi" to "कांदी"))
        addAll(dist(wb, wbHi, "Nadia", "नदिया", 23.4710, 88.5565,
            "Krishnanagar" to "कृष्णनगर", "Kalyani" to "कल्याणी", "Ranaghat" to "रानाघाट", "Nabadwip" to "नवद्वीप"))
        addAll(dist(wb, wbHi, "North 24 Parganas", "उत्तर 24 परगना", 22.7200, 88.4850,
            "Barasat" to "बारासात", "Barrackpore" to "बैरकपुर", "Bangaon" to "बनगांव", "Basirhat" to "बशीरहाट"))
        addAll(dist(wb, wbHi, "Paschim Bardhaman", "पश्चिम बर्धमान", 23.5204, 87.3119,
            "Durgapur" to "दुर्गापुर", "Asansol" to "आसनसोल", "Raniganj" to "रानीगंज", "Andal" to "अंडाल"))
        addAll(dist(wb, wbHi, "Paschim Medinipur", "पश्चिम मेदिनीपुर", 22.4257, 87.3199,
            "Midnapore" to "मेदिनीपुर", "Kharagpur" to "खड़गपुर", "Ghatal" to "घाटल"))
        addAll(dist(wb, wbHi, "Purba Bardhaman", "पूर्व बर्धमान", 23.2324, 87.8615,
            "Bardhaman" to "बर्धमान", "Kalna" to "कालना", "Katwa" to "कटवा", "Memari" to "मेमारी"))
        addAll(dist(wb, wbHi, "Purba Medinipur", "पूर्व मेदिनीपुर", 22.2833, 87.9219,
            "Tamluk" to "तमलुक", "Haldia" to "हल्दिया", "Contai (Kanthi)" to "कांथी", "Digha" to "दीघा"))
        addAll(dist(wb, wbHi, "Purulia", "पुरुलिया", 23.3322, 86.3616,
            "Purulia" to "पुरुलिया", "Raghunathpur" to "रघुनाथपुर", "Jhalda" to "झालदा"))
        addAll(dist(wb, wbHi, "South 24 Parganas", "दक्षिण 24 परगना", 22.1352, 88.4016,
            "Baruipur" to "बारुईपुर", "Diamond Harbour" to "डायमंड हार्बर", "Canning" to "कैनिंग", "Kakdwip" to "काकद्वीप"))
        addAll(dist(wb, wbHi, "Uttar Dinajpur", "उत्तर दिनाजपुर", 25.6329, 88.1317,
            "Raiganj" to "रायगंज", "Islampur" to "इस्लामपुर", "Kaliyaganj" to "कलियागंज"))

        // --- Odisha (30 Districts) ---
        val od = "Odisha"
        val odHi = "ओडिशा"
        addAll(dist(od, odHi, "Angul", "अंगुल", 20.8400, 85.1000,
            "Angul" to "अंगुल", "Talcher" to "तालचेर", "Athmallik" to "अथमल्लिक"))
        addAll(dist(od, odHi, "Balangir", "बलांगीर", 20.7011, 83.4846,
            "Balangir" to "बलांगीर", "Titlagarh" to "टिटलागढ़", "Kantabanji" to "कांटाबांजी"))
        addAll(dist(od, odHi, "Balasore", "बालासोर", 21.4934, 86.9135,
            "Balasore" to "बालासोर", "Jaleswar" to "जलेश्वर", "Soro" to "सोरो"))
        addAll(dist(od, odHi, "Bargarh", "बरगढ़", 21.3359, 83.6213,
            "Bargarh" to "बरगढ़", "Padampur" to "पदमपुर", "Barpali" to "बरपाली"))
        addAll(dist(od, odHi, "Bhadrak", "भद्रक", 21.0574, 86.4963,
            "Bhadrak" to "भद्रक", "Dhamnagar" to "धामनगर", "Chandbali" to "चांदबाली"))
        addAll(dist(od, odHi, "Boudh", "बौध", 20.8364, 84.3248,
            "Boudh" to "बौध", "Kantamal" to "कंटामाल", "Harabhanga" to "हरभंगा"))
        addAll(dist(od, odHi, "Cuttack", "कटक", 20.4625, 85.8830,
            "Cuttack" to "कटक", "Choudwar" to "चौद्वार", "Athagarh" to "अथागढ़", "Banki" to "बांकी"))
        addAll(dist(od, odHi, "Deogarh", "देवगढ़", 21.5396, 84.7263,
            "Deogarh" to "देवगढ़", "Barkote" to "बारकोट", "Reamal" to "रीमाल"))
        addAll(dist(od, odHi, "Dhenkanal", "ढेंकनाल", 20.6593, 85.5981,
            "Dhenkanal" to "ढेंकनाल", "Kamakhyanagar" to "कामाख्यानगर", "Hindol" to "हिंदोल"))
        addAll(dist(od, odHi, "Gajapati", "गजपति", 18.7757, 84.0888,
            "Paralakhemundi" to "पारलाखेमुंडी", "Kashinagar" to "काशीपुर", "Mohana" to "मोहना"))
        addAll(dist(od, odHi, "Ganjam", "गंजम", 19.3149, 84.7941,
            "Berhampur (Brahmapur)" to "बरहमपुर", "Chhatrapur" to "छत्रपुर", "Bhanjanagar" to "भंजनगर", "Aska" to "अस्का"))
        addAll(dist(od, odHi, "Jagatsinghpur", "जगतसिंहपुर", 20.2564, 86.1710,
            "Jagatsinghpur" to "जगतसिंहपुर", "Paradeep" to "पारादीप", "Tirtol" to "तिरटोल"))
        addAll(dist(od, odHi, "Jajpur", "जाजपुर", 20.8482, 86.3372,
            "Jajpur" to "जाजपुर", "Jajpur Road (Byasanagar)" to "ब्यासनगर", "Chandikhole" to "चांदीखोल"))
        addAll(dist(od, odHi, "Jharsuguda", "झारसुगुड़ा", 21.8554, 84.0062,
            "Jharsuguda" to "झारसुगुड़ा", "Brajarajnagar" to "ब्रजराजनगर", "Belpahar" to "बेलपहाड़"))
        addAll(dist(od, odHi, "Kalahandi", "कालाहांडी", 19.9137, 83.1649,
            "Bhawanipatna" to "भवानीपटना", "Kesinga" to "केसिंगा", "Junagarh" to "जूनागढ़"))
        addAll(dist(od, odHi, "Kandhamal", "कंधमाल", 20.4660, 84.2345,
            "Phulbani" to "फूलबनी", "Baliguda" to "बालीगुड़ा", "G. Udayagiri" to "जी. उदयगिरि"))
        addAll(dist(od, odHi, "Kendrapara", "केंद्रपाड़ा", 20.5015, 86.4220,
            "Kendrapara" to "केंद्रपाड़ा", "Pattamundai" to "पट्टामुंडई", "Aul" to "औल"))
        addAll(dist(od, odHi, "Kendujhar (Keonjhar)", "क्योंझर", 21.6289, 85.5817,
            "Keonjhar" to "क्योंझर", "Barbil" to "बड़बिल", "Joda" to "जोड़ा", "Anandapur" to "आनंदपुर"))
        addAll(dist(od, odHi, "Khordha", "खोर्धा", 20.2961, 85.8245,
            "Bhubaneswar" to "भुवनेश्वर", "Khordha" to "खोर्धा", "Jatni" to "जटनी", "Balugaon" to "बालुगांव"))
        addAll(dist(od, odHi, "Koraput", "कोरापुट", 18.8135, 82.7123,
            "Koraput" to "कोरापुट", "Jeypore" to "जयपुर", "Sunabeda" to "सुनाबेड़ा"))
        addAll(dist(od, odHi, "Malkangiri", "मलकानगिरी", 18.3474, 81.8940,
            "Malkangiri" to "मलकानगिरी", "Chitrakonda" to "चित्रकोंडा", "Kalimela" to "कालीमेला"))
        addAll(dist(od, odHi, "Mayurbhanj", "मयूरभंज", 21.9317, 86.7270,
            "Baripada" to "बारीपदा", "Rairangpur" to "रायरंगपुर", "Karanjia" to "करंजिया"))
        addAll(dist(od, odHi, "Nabarangpur", "नबरंगपुर", 19.2314, 82.5487,
            "Nabarangpur" to "नबरंगपुर", "Umerkote" to "उमरकोट", "Jharigaon" to "झरीगांव"))
        addAll(dist(od, odHi, "Nayagarh", "नयागढ़", 20.1288, 85.0985,
            "Nayagarh" to "नयागढ़", "Odagaon" to "ओड़गांव", "Khandapada" to "खंडापाड़ा"))
        addAll(dist(od, odHi, "Nuapada", "नुआपाड़ा", 20.8027, 82.5364,
            "Nuapada" to "नुआपाड़ा", "Khariar Road" to "खरियार रोड", "Sinapali" to "सिनापाली"))
        addAll(dist(od, odHi, "Puri", "पुरी", 19.8135, 85.8312,
            "Puri" to "पुरी", "Konark" to "कोणार्क", "Pipili" to "पीपली", "Nimapada" to "निमापाड़ा"))
        addAll(dist(od, odHi, "Rayagada", "रायगढ़ा", 19.1679, 83.4167,
            "Rayagada" to "रायगढ़ा", "Gunupur" to "गुनुपुर", "Bissam Cuttack" to "बिसम कटक"))
        addAll(dist(od, odHi, "Sambalpur", "संबलपुर", 21.4669, 83.9812,
            "Sambalpur" to "संबलपुर", "Burla" to "बुर्ला", "Hirakud" to "हीराकुंड", "Rairakhol" to "रायराखोल"))
        addAll(dist(od, odHi, "Subarnapur (Sonepur)", "सुवर्णपुर (सोनपुर)", 20.8342, 83.9135,
            "Sonepur" to "सोनपुर", "Binka" to "बिनका", "Tarbha" to "तरभा"))
        addAll(dist(od, odHi, "Sundargarh", "सुंदरगढ़", 22.1167, 84.0333,
            "Rourkela" to "राउरकेला", "Sundargarh" to "सुंदरगढ़", "Rajgangpur" to "राजगांगपुर", "Biramitrapur" to "बीरमित्रपुर"))
    }
}
