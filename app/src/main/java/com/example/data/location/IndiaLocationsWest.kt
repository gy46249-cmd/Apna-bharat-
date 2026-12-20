package com.example.data.location

internal val indiaLocationsWest: List<IndianCity> by lazy {
    buildList {
        // --- Rajasthan (50 Districts) ---
        val rj = "Rajasthan"
        val rjHi = "राजस्थान"
        addAll(dist(rj, rjHi, "Ajmer", "अजमेर", 26.4499, 74.6399,
            "Ajmer" to "अजमेर", "Pushkar" to "पुष्कर", "Kishangarh" to "किशनगढ़", "Nasirabad" to "नसीराबाद"))
        addAll(dist(rj, rjHi, "Alwar", "अलवर", 27.5530, 76.6346,
            "Alwar" to "अलवर", "Bhiwadi" to "भिवाड़ी", "Rajgarh" to "राजगढ़", "Laxmangarh" to "लक्ष्मणगढ़"))
        addAll(dist(rj, rjHi, "Anupgarh", "अनूपगढ़", 29.1904, 73.2089,
            "Anupgarh" to "अनूपगढ़", "Gharsana" to "घड़साना", "Raisinghnagar" to "रायसिंहनगर"))
        addAll(dist(rj, rjHi, "Balotra", "बालोतरा", 25.8333, 72.2400,
            "Balotra" to "बालोतरा", "Siwana" to "सिवाना", "Pachpadra" to "पचपदरा"))
        addAll(dist(rj, rjHi, "Banswara", "बांसवाड़ा", 23.5461, 74.4350,
            "Banswara" to "बांसवाड़ा", "Kushalgarh" to "कुशलगढ़", "Ghatol" to "घाटोल"))
        addAll(dist(rj, rjHi, "Baran", "बारां", 25.1011, 76.5132,
            "Baran" to "बारां", "Chhabra" to "छबड़ा", "Anta" to "अंता", "Kishanganj" to "किशनगंज"))
        addAll(dist(rj, rjHi, "Barmer", "बाड़मेर", 25.7521, 71.3967,
            "Barmer" to "बाड़मेर", "Chohtan" to "चौहटन", "Baytoo" to "बायतू", "Sheo" to "शिव"))
        addAll(dist(rj, rjHi, "Beawar", "ब्यावर", 26.1012, 74.3204,
            "Beawar" to "ब्यावर", "Jaitaran" to "जैतारण", "Masuda" to "मसूदा"))
        addAll(dist(rj, rjHi, "Bharatpur", "भरतपुर", 27.2152, 77.5030,
            "Bharatpur" to "भरतपुर", "Bayana" to "बयाना", "Nadbai" to "नदबई", "Weir" to "वैर"))
        addAll(dist(rj, rjHi, "Bhilwara", "भीलवाड़ा", 25.3407, 74.6313,
            "Bhilwara" to "भीलवाड़ा", "Mandal" to "मांडल", "Asind" to "आसींद", "Jahazpur" to "जहाजपुर"))
        addAll(dist(rj, rjHi, "Bikaner", "बीकानेर", 28.0229, 73.3119,
            "Bikaner" to "बीकानेर", "Nokha" to "नोखा", "Lunkaransar" to "लूणकरणसर", "Dungargarh" to "डूंगरगढ़"))
        addAll(dist(rj, rjHi, "Bundi", "बूंदी", 25.4305, 75.6499,
            "Bundi" to "बूंदी", "Keshoraipatan" to "केशोरायपाटन", "Nainwa" to "नैनवां", "Hindoli" to "हिंडोली"))
        addAll(dist(rj, rjHi, "Chittorgarh", "चित्तौड़गढ़", 24.8887, 74.6269,
            "Chittorgarh" to "चित्तौड़गढ़", "Nimbahera" to "निम्बाहेड़ा", "Kapasan" to "कपासन", "Rawatbhata" to "रावतभाटा"))
        addAll(dist(rj, rjHi, "Churu", "चूरू", 28.2920, 74.9672,
            "Churu" to "चूरू", "Sujangarh" to "सुजानगढ़", "Ratangarh" to "रतनगढ़", "Sardarshahar" to "सरदारशहर"))
        addAll(dist(rj, rjHi, "Dausa", "दौसा", 26.8932, 76.3375,
            "Dausa" to "दौसा", "Bandikui" to "बांदीकुई", "Lalsot" to "लालसोट", "Mahwa" to "महवा"))
        addAll(dist(rj, rjHi, "Deeg", "डीग", 27.4700, 77.3264,
            "Deeg" to "डीग", "Kaman" to "कामां", "Nagar" to "नगर"))
        addAll(dist(rj, rjHi, "Dholpur", "धौलपुर", 26.7025, 77.8934,
            "Dholpur" to "धौलपुर", "Bari" to "बाड़ी", "Rajakhera" to "राजाखेड़ा", "Baseri" to "बसेड़ी"))
        addAll(dist(rj, rjHi, "Didwana-Kuchaman", "डीडवाना-कुचामन", 27.3999, 74.5736,
            "Didwana" to "डीडवाना", "Kuchaman City" to "कुचामन सिटी", "Makrana" to "मकराना", "Parbatsar" to "परबतसर"))
        addAll(dist(rj, rjHi, "Dudu", "दूदू", 26.6836, 75.2361,
            "Dudu" to "दूदू", "Phagi" to "फागी", "Mauzamabad" to "मौजमाबाद"))
        addAll(dist(rj, rjHi, "Dungarpur", "डूंगरपुर", 23.8431, 73.7147,
            "Dungarpur" to "डूंगरपुर", "Sagwara" to "सागवाड़ा", "Aspur" to "आसपुर"))
        addAll(dist(rj, rjHi, "Gangapur City", "गंगापुर सिटी", 26.4730, 76.7250,
            "Gangapur City" to "गंगापुर सिटी", "Todabhim" to "टोडाभीम", "Bamanwas" to "बामनवास"))
        addAll(dist(rj, rjHi, "Hanumangarh", "हनुमानगढ़", 29.5815, 74.3294,
            "Hanumangarh" to "हनुमानगढ़", "Nohar" to "नोहर", "Bhadra" to "भादरा", "Pilibanga" to "पीलीबंगा"))
        addAll(dist(rj, rjHi, "Jaipur", "जयपुर", 26.9124, 75.7873,
            "Jaipur" to "जयपुर", "Chomu" to "चौमूं", "Sanganer" to "सांगानेर", "Amer" to "आमेर", "Bassi" to "बस्सी"))
        addAll(dist(rj, rjHi, "Jaipur Rural", "जयपुर ग्रामीण", 27.0200, 75.8100,
            "Shahpura" to "शाहपुरा", "Chaksu" to "चाकसू", "Sambhar" to "सांभर", "Jobner" to "जोबनेर"))
        addAll(dist(rj, rjHi, "Jaisalmer", "जैसलमेर", 26.9157, 70.9083,
            "Jaisalmer" to "जैसलमेर", "Pokhran" to "पोकरण", "Fatehgarh" to "फतेहगढ़"))
        addAll(dist(rj, rjHi, "Jalore", "जालोर", 25.3456, 72.6203,
            "Jalore" to "जालोर", "Bhinmal" to "भीनमाल", "Ahore" to "आहोर"))
        addAll(dist(rj, rjHi, "Jhalawar", "झालावाड़", 24.5965, 76.1610,
            "Jhalawar" to "झालावाड़", "Bhawani Mandi" to "भवानी मंडी", "Jhalrapatan" to "झालरापाटन", "Aklera" to "अकलेरा"))
        addAll(dist(rj, rjHi, "Jhunjhunu", "झुंझुनूं", 28.1289, 75.3995,
            "Jhunjhunu" to "झुंझुनूं", "Pilani" to "पिलानी", "Chirawa" to "चिड़ावा", "Nawalgarh" to "नवलगढ़"))
        addAll(dist(rj, rjHi, "Jodhpur", "जोधपुर", 26.2389, 73.0243,
            "Jodhpur" to "जोधपुर", "Mandore" to "मंडोर", "Luni" to "लूनी"))
        addAll(dist(rj, rjHi, "Jodhpur Rural", "जोधपुर ग्रामीण", 26.3500, 73.1200,
            "Osian" to "ओसियां", "Bilara" to "बिलाड़ा", "Bhopalgarh" to "भोपालगढ़", "Pipar City" to "पीपाड़ सिटी"))
        addAll(dist(rj, rjHi, "Karauli", "करौली", 26.4987, 77.0229,
            "Karauli" to "करौली", "Hindaun" to "हिंडौन", "Sapotra" to "सपोटरा"))
        addAll(dist(rj, rjHi, "Kekri", "केकड़ी", 25.9682, 75.1497,
            "Kekri" to "केकड़ी", "Sarwar" to "सरवाड़", "Todaraisingh" to "टोडारायसिंह"))
        addAll(dist(rj, rjHi, "Khairthal-Tijara", "खैरथल-तिजारा", 27.8056, 76.6476,
            "Khairthal" to "खैरथल", "Tijara" to "तिजारा", "Kishangarh Bas" to "किशनगढ़ बास"))
        addAll(dist(rj, rjHi, "Kota", "कोटा", 25.2138, 75.8648,
            "Kota" to "कोटा", "Ramganj Mandi" to "रामगंज मंडी", "Sangod" to "सांगोद", "Pipalda" to "पीपल्दा"))
        addAll(dist(rj, rjHi, "Kotputli-Behror", "कोटपूतली-बहरोड़", 27.7043, 76.1973,
            "Kotputli" to "कोटपूतली", "Behror" to "बहरोड़", "Neemrana" to "नीमराना"))
        addAll(dist(rj, rjHi, "Nagaur", "नागौर", 27.1983, 73.7493,
            "Nagaur" to "नागौर", "Merta City" to "मेड़ता सिटी", "Degana" to "डेगाना", "Khinvsar" to "खींवसर"))
        addAll(dist(rj, rjHi, "Neem Ka Thana", "नीम का थाना", 27.7376, 75.7834,
            "Neem Ka Thana" to "नीम का थाना", "Srimadhopur" to "श्रीमाधोपुर", "Udaipurwati" to "उदयपुरवाटी", "Khetri" to "खेतड़ी"))
        addAll(dist(rj, rjHi, "Pali", "पाली", 25.7711, 73.3234,
            "Pali" to "पाली", "Sojat" to "सोजत", "Sumerpur" to "सुमेरपुर", "Bali" to "बाली"))
        addAll(dist(rj, rjHi, "Phalodi", "फलौदी", 27.1310, 72.3683,
            "Phalodi" to "फलौदी", "Lohawat" to "लोहावट", "Bap" to "बाप"))
        addAll(dist(rj, rjHi, "Pratapgarh", "प्रतापगढ़", 24.0320, 74.7810,
            "Pratapgarh" to "प्रतापगढ़", "Chhoti Sadri" to "छोटी सादड़ी", "Arnod" to "अरनोद"))
        addAll(dist(rj, rjHi, "Rajsamand", "राजसमंद", 25.0672, 73.8831,
            "Rajsamand" to "राजसमंद", "Nathdwara" to "नाथद्वारा", "Kumbhalgarh" to "कुंभलगढ़", "Bhim" to "भीम"))
        addAll(dist(rj, rjHi, "Salumbar", "सलूम्बर", 24.1364, 74.0439,
            "Salumbar" to "सलूम्बर", "Sarada" to "सराड़ा", "Lasadiya" to "लसाड़िया"))
        addAll(dist(rj, rjHi, "Sanchore", "सांचौर", 24.7554, 71.7717,
            "Sanchore" to "सांचौर", "Raniwara" to "रानीवाड़ा", "Bagora" to "बागोड़ा"))
        addAll(dist(rj, rjHi, "Sawai Madhopur", "सवाई माधोपुर", 26.0173, 76.3440,
            "Sawai Madhopur" to "सवाई माधोपुर", "Bonli" to "बौली", "Khandar" to "खंडार"))
        addAll(dist(rj, rjHi, "Shahpura", "शाहपुरा", 25.6290, 74.9225,
            "Shahpura" to "शाहपुरा", "Jahazpur" to "जहाजपुर", "Banera" to "बनेड़ा"))
        addAll(dist(rj, rjHi, "Sikar", "सीकर", 27.6094, 75.1399,
            "Sikar" to "सीकर", "Fatehpur" to "फतेहपुर", "Laxmangarh" to "लक्ष्मणगढ़", "Reengus" to "रींगस", "Khatushyamji" to "खाटूश्यामजी"))
        addAll(dist(rj, rjHi, "Sirohi", "सिरोही", 24.8826, 72.8589,
            "Sirohi" to "सिरोही", "Mount Abu" to "माउंट आबू", "Abu Road" to "आबू रोड", "Sheoganj" to "शिवगंज"))
        addAll(dist(rj, rjHi, "Sri Ganganagar", "श्रीगंगानगर", 29.9038, 73.8772,
            "Sri Ganganagar" to "श्रीगंगानगर", "Suratgarh" to "सूरतगढ़", "Sadulshahar" to "साधुलशहर", "Karanpur" to "करणपुर"))
        addAll(dist(rj, rjHi, "Tonk", "टोंक", 26.1664, 75.7885,
            "Tonk" to "टोंक", "Niwai" to "निवाई", "Malpura" to "मालपुरा", "Deoli" to "देवली"))
        addAll(dist(rj, rjHi, "Udaipur", "उदयपुर", 24.5854, 73.7125,
            "Udaipur" to "उदयपुर", "Mavli" to "मावली", "Vallabhnagar" to "वल्लभनगर", "Gogunda" to "गोगुंदा"))

        // --- Maharashtra (36 Districts) ---
        val mh = "Maharashtra"
        val mhHi = "महाराष्ट्र"
        addAll(dist(mh, mhHi, "Ahilyanagar (Ahmednagar)", "अहिल्यानगर (अहमदनगर)", 19.0948, 74.7480,
            "Ahilyanagar" to "अहिल्यानगर", "Shirdi" to "शिरडी", "Sangamner" to "संगमनेर", "Shrirampur" to "श्रीरामपुर", "Kopargaon" to "कोपरगांव"))
        addAll(dist(mh, mhHi, "Akola", "अकोला", 20.7002, 77.0082,
            "Akola" to "अकोला", "Akot" to "अकोट", "Murtizapur" to "मूर्तिजापुर", "Balapur" to "बालापुर"))
        addAll(dist(mh, mhHi, "Amravati", "अमरावती", 20.9374, 77.7796,
            "Amravati" to "अमरावती", "Achalpur" to "अचलपुर", "Warud" to "वरुड", "Daryapur" to "दर्यापुर"))
        addAll(dist(mh, mhHi, "Beed", "बीड", 18.9891, 75.7601,
            "Beed" to "बीड", "Parli Vaijnath" to "परली वैजनाथ", "Ambejogai" to "अंबाजोगाई", "Majalgaon" to "माजलगांव"))
        addAll(dist(mh, mhHi, "Bhandara", "भंडारा", 21.1702, 79.6489,
            "Bhandara" to "भंडारा", "Tumsar" to "तुमसर", "Sakoli" to "साकोली", "Pauni" to "पवनी"))
        addAll(dist(mh, mhHi, "Buldhana", "बुलढाणा", 20.5292, 76.1842,
            "Buldhana" to "बुलढाणा", "Khamgaon" to "खामगांव", "Malkapur" to "मलकापुर", "Shegaon" to "शेगांव"))
        addAll(dist(mh, mhHi, "Chandrapur", "चंद्रपुर", 19.9615, 79.2961,
            "Chandrapur" to "चंद्रपुर", "Ballarpur" to "बल्लारपुर", "Warora" to "वरोरा", "Bhadravati" to "भद्रावती"))
        addAll(dist(mh, mhHi, "Chhatrapati Sambhajinagar", "छत्रपति संभाजीनगर", 19.8762, 75.3433,
            "Chhatrapati Sambhajinagar" to "छत्रपति संभाजीनगर", "Paithan" to "पैठण", "Vaijapur" to "वैजापुर", "Kannad" to "कन्नड़"))
        addAll(dist(mh, mhHi, "Dharashiv (Osmanabad)", "धाराशिव (उस्मानाबाद)", 18.1853, 76.0419,
            "Dharashiv" to "धाराशिव", "Tuljapur" to "तुलजापुर", "Omerga" to "उमरगा", "Kalamb" to "कलंंब"))
        addAll(dist(mh, mhHi, "Dhule", "धुले", 20.9042, 74.7749,
            "Dhule" to "धुले", "Shirpur" to "शिरपुर", "Sakri" to "साक्री", "Sindkheda" to "सिंदखेड़ा"))
        addAll(dist(mh, mhHi, "Gadchiroli", "गढ़चिरौली", 20.1809, 80.0030,
            "Gadchiroli" to "गढ़चिरौली", "Armori" to "आरमोरी", "Aheri" to "अहेरी", "Desaiganj" to "देसाईगंज"))
        addAll(dist(mh, mhHi, "Gondia", "गोंदिया", 21.4624, 80.2210,
            "Gondia" to "गोंदिया", "Tirora" to "तिरोरा", "Amgaon" to "आमगांव"))
        addAll(dist(mh, mhHi, "Hingoli", "हिंगोली", 19.7173, 77.1494,
            "Hingoli" to "हिंगोली", "Basmath" to "बसमत", "Kalamnuri" to "कलमनुरी"))
        addAll(dist(mh, mhHi, "Jalgaon", "जलगांव", 21.0077, 75.5626,
            "Jalgaon" to "जलगांव", "Bhusawal" to "भुसावल", "Chalisgaon" to "चालीसगांव", "Amalner" to "अमलनेर"))
        addAll(dist(mh, mhHi, "Jalna", "जालना", 19.8347, 75.8816,
            "Jalna" to "जालना", "Ambad" to "अंबड", "Partur" to "परतूर", "Bhokardan" to "भोकरदन"))
        addAll(dist(mh, mhHi, "Kolhapur", "कोल्हापुर", 16.7050, 74.2433,
            "Kolhapur" to "कोल्हापुर", "Ichalkaranji" to "इचलकरंजी", "Jaysingpur" to "जयसिंगपुर", "Kagal" to "कागल"))
        addAll(dist(mh, mhHi, "Latur", "लातूर", 18.4088, 76.5604,
            "Latur" to "लातूर", "Udgir" to "उदगीर", "Ausa" to "औसा", "Nilanga" to "निलंगा"))
        addAll(dist(mh, mhHi, "Mumbai City", "मुंबई शहर", 18.9388, 72.8354,
            "South Mumbai" to "दक्षिण मुंबई", "Dadar" to "दादर", "Colaba" to "कोलाबा", "Lower Parel" to "लोअर परेल"))
        addAll(dist(mh, mhHi, "Mumbai Suburban", "मुंबई उपनगर", 19.0760, 72.8777,
            "Mumbai" to "मुंबई", "Andheri" to "अंधेरी", "Bandra" to "बांद्रा", "Borivali" to "बोरीवली", "Kurla" to "कुर्ला", "Malad" to "मलाड"))
        addAll(dist(mh, mhHi, "Nagpur", "नागपुर", 21.1458, 79.0882,
            "Nagpur" to "नागपुर", "Kamptee" to "कामठी", "Katol" to "काटोल", "Ramtek" to "रामटेक", "Hingna" to "हिंगना"))
        addAll(dist(mh, mhHi, "Nanded", "नांदेड़", 19.1383, 77.3210,
            "Nanded" to "नांदेड़", "Deglur" to "देगलूर", "Mukhed" to "मुखेड़", "Kinwat" to "किनवट"))
        addAll(dist(mh, mhHi, "Nandurbar", "नंदुरबार", 21.3700, 74.2400,
            "Nandurbar" to "नंदुरबार", "Shahada" to "शहादा", "Navapur" to "नवापुर"))
        addAll(dist(mh, mhHi, "Nashik", "नाशिक", 19.9975, 73.7898,
            "Nashik" to "नाशिक", "Malegaon" to "मालेगांव", "Igatpuri" to "इगतपुरी", "Sinnar" to "सिन्नर", "Trimbakeshwar" to "त्र्यंबकेश्वर"))
        addAll(dist(mh, mhHi, "Palghar", "पालघर", 19.6967, 72.7699,
            "Palghar" to "पालघर", "Vasai-Virar" to "वसई-विरार", "Dahanu" to "डहाणू", "Boisar" to "बोईसर"))
        addAll(dist(mh, mhHi, "Parbhani", "परभणी", 19.2608, 76.7748,
            "Parbhani" to "परभणी", "Gangakhed" to "गंगाखेड़", "Jintur" to "जिंतूर", "Sailu" to "सेलु"))
        addAll(dist(mh, mhHi, "Pune", "पुणे", 18.5204, 73.8567,
            "Pune" to "पुणे", "Pimpri-Chinchwad" to "पिंपरी-चिंचवड़", "Baramati" to "बारामती", "Lonavala" to "लोनावला", "Shirur" to "शिरूर", "Junnar" to "जुन्नर"))
        addAll(dist(mh, mhHi, "Raigad", "रायगढ़", 18.5158, 73.1822,
            "Alibag" to "अलीबाग", "Panvel" to "पनवेल", "Karjat" to "कर्जत", "Mahad" to "महाड़", "Pen" to "पेण"))
        addAll(dist(mh, mhHi, "Ratnagiri", "रत्नागिरी", 16.9902, 73.3120,
            "Ratnagiri" to "रत्नागिरी", "Chiplun" to "चिपलून", "Khed" to "खेड़", "Dapoli" to "दापोली"))
        addAll(dist(mh, mhHi, "Sangli", "सांगली", 16.8524, 74.5815,
            "Sangli" to "सांगली", "Miraj" to "मिरज", "Vita" to "विटा", "Islampur" to "इस्लामपुर"))
        addAll(dist(mh, mhHi, "Satara", "सातारा", 17.6805, 74.0183,
            "Satara" to "सातारा", "Karad" to "कराड", "Phaltan" to "फलटण", "Mahabaleshwar" to "महाबलेश्वर", "Wai" to "वाई"))
        addAll(dist(mh, mhHi, "Sindhudurg", "सिंधुदुर्ग", 16.1066, 73.6881,
            "Oros (Sindhudurg)" to "ओरोस (सिंधुदुर्ग)", "Sawantwadi" to "सावंतवाड़ी", "Kudal" to "कुडाल", "Malvan" to "मालवण"))
        addAll(dist(mh, mhHi, "Solapur", "सोलापुर", 17.6599, 75.9064,
            "Solapur" to "सोलापुर", "Pandharpur" to "पंढरपुर", "Barshi" to "बार्शी", "Akkalkot" to "अक्कलकोट"))
        addAll(dist(mh, mhHi, "Thane", "ठाणे", 19.2183, 72.9781,
            "Thane" to "ठाणे", "Kalyan" to "कल्याण", "Dombivli" to "डोंबिवली", "Navi Mumbai" to "नवी मुंबई", "Bhiwandi" to "भिवंडी", "Ulhasnagar" to "उल्हासनगर"))
        addAll(dist(mh, mhHi, "Wardha", "वर्धा", 20.7453, 78.6022,
            "Wardha" to "वर्धा", "Hinganghat" to "हिंगणघाट", "Arvi" to "आर्वी", "Deoli" to "देवली"))
        addAll(dist(mh, mhHi, "Washim", "वाशिम", 20.1119, 77.1313,
            "Washim" to "वाशिम", "Karanja" to "कारंजा", "Risod" to "रिसोड"))
        addAll(dist(mh, mhHi, "Yavatmal", "यवतमाल", 20.3888, 78.1204,
            "Yavatmal" to "यवतमाल", "Pusad" to "पुसद", "Wani" to "वणी", "Digras" to "दिग्रस"))

        // --- Gujarat (33 Districts) ---
        val gj = "Gujarat"
        val gjHi = "गुजरात"
        addAll(dist(gj, gjHi, "Ahmedabad", "अहमदाबाद", 23.0225, 72.5714,
            "Ahmedabad" to "अहमदाबाद", "Sanand" to "साणंद", "Dholka" to "धोलका", "Bavla" to "बावला", "Viramgam" to "विरमगाम"))
        addAll(dist(gj, gjHi, "Amreli", "अमरेली", 21.6032, 71.2221,
            "Amreli" to "अमरेली", "Savarkundla" to "सावरकुंडला", "Rajula" to "राजुला", "Dhari" to "धारी"))
        addAll(dist(gj, gjHi, "Anand", "आणंद", 22.5645, 72.9289,
            "Anand" to "आणंद", "Khambhat" to "खंभात", "Borsad" to "बोरसद", "Petlad" to "पेटलाद"))
        addAll(dist(gj, gjHi, "Aravalli", "अरावली", 23.4643, 73.2988,
            "Modasa" to "मोडासा", "Bayad" to "बायड", "Bhiloda" to "भिलोडा"))
        addAll(dist(gj, gjHi, "Banaskantha", "बनासकांठा", 24.1724, 72.4346,
            "Palanpur" to "पालनपुर", "Deesa" to "डीसा", "Dhanera" to "धानेरा", "Ambaji" to "अंबाजी"))
        addAll(dist(gj, gjHi, "Bharuch", "भरूच", 21.7051, 72.9959,
            "Bharuch" to "भरूच", "Ankleshwar" to "अंकलेश्वर", "Jambusar" to "जंबूसर", "Dahej" to "दहेज"))
        addAll(dist(gj, gjHi, "Bhavnagar", "भावनगर", 21.7645, 72.1519,
            "Bhavnagar" to "भावनगर", "Mahuva" to "महुवा", "Palitana" to "पालीताणा", "Sihor" to "सिहोर"))
        addAll(dist(gj, gjHi, "Botad", "बोटाद", 22.1704, 71.6684,
            "Botad" to "बोटाद", "Gadhada" to "गढ़ादा", "Barwala" to "बरवाला"))
        addAll(dist(gj, gjHi, "Chhota Udaipur", "छोटा उदेपुर", 22.3094, 74.0132,
            "Chhota Udaipur" to "छोटा उदेपुर", "Bodeli" to "बोडेली", "Sankheda" to "संखेड़ा"))
        addAll(dist(gj, gjHi, "Dahod", "दाहोद", 22.8374, 74.2562,
            "Dahod" to "दाहोद", "Limkheda" to "लीमखेड़ा", "Devgad Baria" to "देवगढ़ बारिया"))
        addAll(dist(gj, gjHi, "Dang", "डांग", 20.7500, 73.6833,
            "Ahwa" to "आहवा", "Saputara" to "सापुतारा", "Waghai" to "वघई"))
        addAll(dist(gj, gjHi, "Devbhoomi Dwarka", "देवभूमि द्वारका", 22.2442, 68.9685,
            "Khambhalia" to "खंभालिया", "Dwarka" to "द्वारका", "Bhanvad" to "भाणवड़"))
        addAll(dist(gj, gjHi, "Gandhinagar", "गांधीनगर", 23.2156, 72.6369,
            "Gandhinagar" to "गांधीनगर", "Kalol" to "कलोल", "Dehgam" to "देहगाम", "Mansa" to "माणसा"))
        addAll(dist(gj, gjHi, "Gir Somnath", "गिर सोमनाथ", 20.9077, 70.3679,
            "Veraval" to "वेरावल", "Somnath" to "सोमनाथ", "Una" to "ऊना", "Kodinar" to "कोडीनार"))
        addAll(dist(gj, gjHi, "Jamnagar", "जामनगर", 22.4707, 70.0577,
            "Jamnagar" to "जामनगर", "Dhrol" to "ध्रोल", "Kalavad" to "कालावड"))
        addAll(dist(gj, gjHi, "Junagadh", "जूनागढ़", 21.5222, 70.4579,
            "Junagadh" to "जूनागढ़", "Keshod" to "केशोद", "Mangrol" to "मांगरोल", "Manavadar" to "माणावदर"))
        addAll(dist(gj, gjHi, "Kheda", "खेड़ा", 22.7500, 72.6800,
            "Nadiad" to "नडियाद", "Kheda" to "खेड़ा", "Kapadvanj" to "कपड़वंज", "Dakor" to "डाकोर"))
        addAll(dist(gj, gjHi, "Kutch", "कच्छ", 23.2420, 69.6669,
            "Bhuj" to "भुज", "Gandhidham" to "गांधीधाम", "Mundra" to "मुंद्रा", "Anjar" to "अंजार", "Mandvi" to "मांडवी"))
        addAll(dist(gj, gjHi, "Mahisagar", "महीसागर", 23.1972, 73.6064,
            "Lunawada" to "लूनावाड़ा", "Balasinor" to "बालासिनोर", "Santrampur" to "संतरामपुर"))
        addAll(dist(gj, gjHi, "Mehsana", "मेहसाणा", 23.5880, 72.3693,
            "Mehsana" to "मेहसाणा", "Unjha" to "ऊंझा", "Visnagar" to "विसनगर", "Kadi" to "कड़ी"))
        addAll(dist(gj, gjHi, "Morbi", "मोरबी", 22.8173, 70.8377,
            "Morbi" to "मोरबी", "Wankaner" to "वांकानेर", "Halvad" to "हलवद"))
        addAll(dist(gj, gjHi, "Narmada", "नर्मदा", 21.8753, 73.4956,
            "Rajpipla" to "राजपीपला", "Kevadia (Ekta Nagar)" to "एकता नगर (केवड़िया)", "Dediapada" to "डेडियापाड़ा"))
        addAll(dist(gj, gjHi, "Navsari", "नवसारी", 20.9467, 72.9520,
            "Navsari" to "नवसारी", "Bilimora" to "बिलिमोरा", "Chikhli" to "चिखली"))
        addAll(dist(gj, gjHi, "Panchmahal", "पंचमहल", 22.7788, 73.6143,
            "Godhra" to "गोधरा", "Halol" to "हालोल", "Kalol" to "कालोल"))
        addAll(dist(gj, gjHi, "Patan", "पाटन", 23.8493, 72.1266,
            "Patan" to "पाटन", "Siddhpur" to "सिद्धपुर", "Radhanpur" to "राधनपुर"))
        addAll(dist(gj, gjHi, "Porbandar", "पोरबंदर", 21.6417, 69.6293,
            "Porbandar" to "पोरबंदर", "Ranavav" to "राणावाव", "Kutiyana" to "कुटियाणा"))
        addAll(dist(gj, gjHi, "Rajkot", "राजकोट", 22.3039, 70.8022,
            "Rajkot" to "राजकोट", "Gondal" to "गोंडल", "Jetpur" to "जेतपुर", "Dhoraji" to "धोराजी", "Jasdan" to "जसदण"))
        addAll(dist(gj, gjHi, "Sabarkantha", "साबरकांठा", 23.5977, 72.9698,
            "Himmatnagar" to "हिम्मतनगर", "Idar" to "इडर", "Prantij" to "प्रांतिज"))
        addAll(dist(gj, gjHi, "Surat", "सूरत", 21.1702, 72.8311,
            "Surat" to "सूरत", "Bardoli" to "बारडोली", "Kamrej" to "कामरेज", "Olpad" to "ओलपाड", "Hazira" to "हजीरा"))
        addAll(dist(gj, gjHi, "Surendranagar", "सुरेंद्रनगर", 22.7283, 71.6370,
            "Surendranagar" to "सुरेंद्रनगर", "Wadhwan" to "वधवान", "Dhrangadhra" to "ध्रांगध्रा", "Limbdi" to "लींबडी"))
        addAll(dist(gj, gjHi, "Tapi", "तापी", 21.1243, 73.3910,
            "Vyara" to "व्यारा", "Songadh" to "सोनगढ़", "Uchchhal" to "उच्छल"))
        addAll(dist(gj, gjHi, "Vadodara", "वडोदरा", 22.3072, 73.1812,
            "Vadodara" to "वडोदरा", "Padra" to "पादरा", "Dabhoi" to "डभोई", "Karjan" to "कर्जन", "Savli" to "सावली"))
        addAll(dist(gj, gjHi, "Valsad", "वलसाड", 20.5992, 72.9342,
            "Valsad" to "वलसाड", "Vapi" to "वापी", "Dharampur" to "धरमपुर", "Umargam" to "उमरगाम"))
        addAll(dist(gj, gjHi, "Vav-Tharad", "वाव-थराद", 24.3914, 71.6285,
            "Tharad" to "थराद", "Vav" to "वाव", "Suigam" to "सुईगाम", "Bhabhar" to "भाभर", "Lakhni" to "लाखनी", "Diyodar" to "दियोदर"))

        // --- Goa (3 Districts) ---
        val ga = "Goa"
        val gaHi = "गोवा"
        addAll(dist(ga, gaHi, "Kushavati", "कुशावती", 15.2121, 74.0772,
            "Quepem" to "केपेम", "Sanguem" to "संगुएम", "Dharbandora" to "धारबांदोरा", "Canacona" to "काणकोण"))
        addAll(dist(ga, gaHi, "North Goa", "उत्तरी गोवा", 15.4909, 73.8278,
            "Panaji" to "पणजी", "Mapusa" to "मापुसा", "Calangute" to "कलंगुट", "Bicholim" to "बिचोलिम"))
        addAll(dist(ga, gaHi, "South Goa", "दक्षिणी गोवा", 15.2832, 73.9862,
            "Margao" to "मडगांव", "Vasco da Gama" to "वास्को दा गामा", "Ponda" to "पोंडा", "Curchorem" to "कुर्चोरेम"))

        // --- Dadra & Nagar Haveli and Daman & Diu (3 Districts) ---
        val dn = "Dadra & Nagar Haveli and Daman & Diu"
        val dnHi = "दादरा और नगर हवेली एवं दमन और दीव"
        addAll(dist(dn, dnHi, "Dadra & Nagar Haveli", "दादरा और नगर हवेली", 20.2734, 73.0196,
            "Silvassa" to "सिलवासा", "Naroli" to "नरोली", "Khanvel" to "खानवेल"))
        addAll(dist(dn, dnHi, "Daman", "दमन", 20.3974, 72.8328,
            "Daman" to "दमन", "Nani Daman" to "नानी दमन", "Moti Daman" to "मोती दमन"))
        addAll(dist(dn, dnHi, "Diu", "दीव", 20.7144, 70.9874,
            "Diu" to "दीव", "Ghoghla" to "घोघला"))
    }
}
