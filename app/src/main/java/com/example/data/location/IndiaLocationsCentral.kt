package com.example.data.location

internal val indiaLocationsCentral: List<IndianCity> by lazy {
    buildList {
        // --- Madhya Pradesh (55 Districts) ---
        val mp = "Madhya Pradesh"
        val mpHi = "मध्य प्रदेश"
        addAll(dist(mp, mpHi, "Agar Malwa", "आगर मालवा", 23.7115, 76.0149,
            "Agar" to "आगर", "Susner" to "सुसनेर", "Nalkheda" to "नलखेड़ा", "Badod" to "बड़ौद", "Soyat Kalan" to "सोयत कलां"))
        addAll(dist(mp, mpHi, "Alirajpur", "अलीराजपुर", 22.3033, 74.3550,
            "Alirajpur" to "अलीराजपुर", "Jobat" to "जोबट", "Bhavra (Chandrashekhar Azad Nagar)" to "भाभरा", "Sondwa" to "सोंडवा", "Katthiwada" to "कट्टीवाड़ा"))
        addAll(dist(mp, mpHi, "Anuppur", "अनूपपुर", 23.1030, 81.6900,
            "Anuppur" to "अनूपपुर", "Kotma" to "कोतमा", "Jaithari" to "जैतहरी", "Pushprajgarh" to "पुष्पराजगढ़", "Amarkantak" to "अमरकंटक", "Bijuri" to "बिजुरी"))
        addAll(dist(mp, mpHi, "Ashoknagar", "अशोकनगर", 24.5776, 77.7289,
            "Ashoknagar" to "अशोकनगर", "Chanderi" to "चंदेरी", "Mungaoli" to "मुंगावली", "Isagarh" to "ईसागढ़", "Shadora" to "शाढौरा"))
        addAll(dist(mp, mpHi, "Balaghat", "बालाघाट", 21.8047, 80.1847,
            "Balaghat" to "बालाघाट", "Waraseoni" to "वारासिवनी", "Katangi" to "कटंगी", "Baihar" to "बैहर", "Lanji" to "लांजी", "Kirnapur" to "किरनापुर", "Malajkhand" to "मलाजखंड"))
        addAll(dist(mp, mpHi, "Barwani", "बड़वानी", 22.0355, 74.9016,
            "Barwani" to "बड़वानी", "Sendhwa" to "सेंधवा", "Anjad" to "अंजड़", "Rajpur" to "राजपुर", "Pansemal" to "पानसेमल", "Khetia" to "खेतिया", "Thikri" to "ठीकरी"))
        addAll(dist(mp, mpHi, "Betul", "बैतूल", 21.9010, 77.8961,
            "Betul" to "बैतूल", "Multai" to "मुलताई", "Sarni" to "सारणी", "Amla" to "आमला", "Shahpur" to "शाहपुर", "Bhainsdehi" to "भैंसदेही", "Chicholi" to "चिचोली"))
        addAll(dist(mp, mpHi, "Bhind", "भिंड", 26.5647, 78.7873,
            "Bhind" to "भिंड", "Lahar" to "लहार", "Gohad" to "गोहद", "Mehgaon" to "मेहगांव", "Ater" to "अटेर", "Mihona" to "मिहोना", "Mau" to "मऊ"))
        addAll(dist(mp, mpHi, "Bhopal", "भोपाल", 23.2599, 77.4126,
            "Bhopal" to "भोपाल", "Berasia" to "बैरसिया", "Kolar Road" to "कोलार रोड", "Bairagarh (Sant Hirdaram Nagar)" to "बैरागढ़", "Mandideep" to "मंडीदीप", "Misrod" to "मिसरोद", "Govindpura" to "गोविंदपुरा"))
        addAll(dist(mp, mpHi, "Burhanpur", "बुरहानपुर", 21.3095, 76.2286,
            "Burhanpur" to "बुरहानपुर", "Nepanagar" to "नेपानगर", "Shahpur" to "शाहपुर", "Khaknar" to "खकनार"))
        addAll(dist(mp, mpHi, "Chhatarpur", "छतरपुर", 24.9168, 79.5812,
            "Chhatarpur" to "छतरपुर", "Khajuraho" to "खजुराहो", "Nowgong" to "नौगांव", "Bijawar" to "बिजावर", "Rajnagar" to "राजनगर", "Laundi" to "लवकुशनगर", "Bada Malhera" to "बड़ा मलहरा"))
        addAll(dist(mp, mpHi, "Chhindwara", "छिंदवाड़ा", 22.0574, 78.9382,
            "Chhindwara" to "छिंदवाड़ा", "Parasia" to "परासिया", "Junnardeo" to "जुन्नारदेव", "Amarwara" to "अमरवाड़ा", "Chourai" to "चौरई", "Tamia" to "तामिया", "Harrai" to "हर्रई"))
        addAll(dist(mp, mpHi, "Damoh", "दमोह", 23.8323, 79.4387,
            "Damoh" to "दमोह", "Hatta" to "हटा", "Patharia" to "पथरिया", "Tendukheda" to "तेंदूखेड़ा", "Jabera" to "जबेरा", "Patera" to "पटेरा", "Batiagarh" to "बटियागढ़"))
        addAll(dist(mp, mpHi, "Datia", "दतिया", 25.6653, 78.4609,
            "Datia" to "दतिया", "Seondha" to "सेवढ़ा", "Bhander" to "भांडेर", "Indergarh" to "इंदरगढ़", "Badoni" to "बड़ौनी"))
        addAll(dist(mp, mpHi, "Dewas", "देवास", 22.9676, 76.0534,
            "Dewas" to "देवास", "Sonkatch" to "सोनकच्छ", "Bagli" to "बागली", "Kannod" to "कन्नौद", "Khategaon" to "खातेगांव", "Tonk Khurd" to "टोंक खुर्द", "Hatpipliya" to "हाटपीपल्या"))
        addAll(dist(mp, mpHi, "Dhar", "धार", 22.6013, 75.3025,
            "Dhar" to "धार", "Pithampur" to "पीथमपुर", "Badnawar" to "बदनावर", "Manawar" to "मनावर", "Kukshi" to "कुक्षी", "Dharampuri" to "धरमपुरी", "Sardarpur" to "सरदारपुर", "Mandu" to "मांडू"))
        addAll(dist(mp, mpHi, "Dindori", "डिंडोरी", 22.9430, 81.0785,
            "Dindori" to "डिंडोरी", "Shahpura" to "शाहपुरा", "Mehandwani" to "मेहंदवानी", "Samnapur" to "समनापुर", "Karanjia" to "करंजिया", "Bajag" to "बजाग"))
        addAll(dist(mp, mpHi, "Guna", "गुना", 24.6468, 77.3114,
            "Guna" to "गुना", "Raghogarh" to "राघोगढ़", "Chachoura" to "चाचौड़ा", "Aron" to "आरोन", "Kumbhraj" to "कुंभराज", "Binaganj" to "बीनागंज"))
        addAll(dist(mp, mpHi, "Gwalior", "ग्वालियर", 26.2183, 78.1828,
            "Gwalior" to "ग्वालियर", "Dabra" to "डबरा", "Bhitarwar" to "भितरवार", "Morar" to "मुरार", "Tekanpur" to "टेकनपुर", "Antri" to "आंतरी", "Bilaua" to "बिलौआ"))
        addAll(dist(mp, mpHi, "Harda", "हरदा", 22.3396, 77.0956,
            "Harda" to "हरदा", "Timarni" to "टिमरनी", "Khirkiya" to "खिरकिया", "Handia" to "हंडिया", "Sirali" to "सिराली"))
        addAll(dist(mp, mpHi, "Indore", "इंदौर", 22.7196, 75.8577,
            "Indore" to "इंदौर", "Mhow" to "महू", "Sanwer" to "सांवेर", "Depalpur" to "देपालपुर", "Hatod" to "हातोद", "Rau" to "राऊ", "Betma" to "बेटमा", "Manpur" to "मानपुर"))
        addAll(dist(mp, mpHi, "Jabalpur", "जबलपुर", 23.1815, 79.9864,
            "Jabalpur" to "जबलपुर", "Sihora" to "सिहोरा", "Panagar" to "पनागर", "Patan" to "पाटन", "Shahpura" to "शाहपुरा", "Barela" to "बरेला", "Majholi" to "मझौली", "Katangi" to "कटंगी", "Kundam" to "कुंडम", "Bhedaghat" to "भेड़ाघाट"))
        addAll(dist(mp, mpHi, "Jhabua", "झाबुआ", 22.7676, 74.5906,
            "Jhabua" to "झाबुआ", "Thandla" to "थांदला", "Petlawad" to "पेटलावद", "Meghnagar" to "मेघनगर", "Ranapur" to "रानापुर"))
        addAll(dist(mp, mpHi, "Katni", "कटनी", 23.8343, 80.3894,
            "Katni" to "कटनी", "Vijayraghavgarh" to "विजयराघवगढ़", "Barhi" to "बरही", "Kymore" to "कैमोर", "Bahoriband" to "बहोरीबंद", "Sleemanabad" to "स्लीमनाबाद", "Rithi" to "रीठी"))
        addAll(dist(mp, mpHi, "Khandwa", "खंडवा", 21.8314, 76.3498,
            "Khandwa" to "खंडवा", "Omkareshwar" to "ओंकारेश्वर", "Pandhana" to "पंधाना", "Harsud" to "हरसूद", "Punasa" to "पुनासा", "Mundi" to "मूंदी"))
        addAll(dist(mp, mpHi, "Khargone", "खरगोन", 21.8235, 75.6102,
            "Khargone" to "खरगोन", "Maheshwar" to "महेश्वर", "Sanawad" to "सनावद", "Barwaha" to "बड़वाह", "Bhikangaon" to "भीकनगांव", "Kasrawad" to "कसरावद", "Mandleshwar" to "मंडलेश्वर"))
        addAll(dist(mp, mpHi, "Maihar", "मैहर", 24.2654, 80.7584,
            "Maihar" to "मैहर", "Amarpatan" to "अमरपाटन", "Ramnagar" to "रामनगर", "Uchehara" to "उचेहरा"))
        addAll(dist(mp, mpHi, "Mandla", "मंडला", 22.5980, 80.3711,
            "Mandla" to "मंडला", "Nainpur" to "नैनपुर", "Bichhiya" to "बिछिया", "Niwas" to "निवास", "Bamhani" to "बम्हनी", "Ghughri" to "घुघरी"))
        addAll(dist(mp, mpHi, "Mandsaur", "मंदसौर", 24.0734, 75.0679,
            "Mandsaur" to "मंदसौर", "Garoth" to "गरोठ", "Bhanpura" to "भानपुरा", "Sitamau" to "सीतामऊ", "Malhargarh" to "मल्हारगढ़", "Daloda" to "दलोदा", "Shamgarh" to "शामगढ़"))
        addAll(dist(mp, mpHi, "Mauganj", "मऊगंज", 24.6682, 81.8745,
            "Mauganj" to "मऊगंज", "Hanumana" to "हनुमना", "Naigarhi" to "नईगढ़ी", "Deotalab" to "देवतालाब"))
        addAll(dist(mp, mpHi, "Morena", "मुरैना", 26.4947, 78.0005,
            "Morena" to "मुरैना", "Ambah" to "अंबाह", "Porsa" to "पोरसा", "Joura" to "जौरा", "Sabalgarh" to "सबलगढ़", "Kailaras" to "कैलारस", "Bamor" to "बामोर"))
        addAll(dist(mp, mpHi, "Narmadapuram", "नर्मदापुरम", 22.7519, 77.7289,
            "Narmadapuram (Hoshangabad)" to "नर्मदापुरम (होशंगाबाद)", "Itarsi" to "इटारसी", "Pipariya" to "पिपरिया", "Pachmarhi" to "पचमढ़ी", "Sohagpur" to "सोहागपुर", "Seoni Malwa" to "सिवनी मालवा", "Babai" to "बाबई"))
        addAll(dist(mp, mpHi, "Narsinghpur", "नरसिंहपुर", 22.9442, 79.1932,
            "Narsinghpur" to "नरसिंहपुर", "Gadarwara" to "गाडरवारा", "Gotegaon" to "गोटेगांव", "Kareli" to "करेली", "Tendukheda" to "तेंदूखेड़ा", "Saikheda" to "साईंखेड़ा"))
        addAll(dist(mp, mpHi, "Neemuch", "नीमच", 24.4764, 74.8726,
            "Neemuch" to "नीमच", "Manasa" to "मनासा", "Jawad" to "जावद", "Rampura" to "रामपुरा", "Singoli" to "सिंगोली"))
        addAll(dist(mp, mpHi, "Niwari", "निवाड़ी", 25.3672, 78.8037,
            "Niwari" to "निवाड़ी", "Orchha" to "ओरछा", "Prithvipur" to "पृथ्वीपुर", "Tarichar Kalan" to "तारीचर कलां"))
        addAll(dist(mp, mpHi, "Pandhurna", "पांढुर्णा", 21.5947, 78.5255,
            "Pandhurna" to "पांढुर्णा", "Sausar" to "सौंसर", "Lodhikheda" to "लोधीखेड़ा", "Mohgaon" to "मोहगांव"))
        addAll(dist(mp, mpHi, "Panna", "पन्ना", 24.7213, 80.1886,
            "Panna" to "पन्ना", "Pawai" to "पवई", "Ajaygarh" to "अजयगढ़", "Gunnor" to "गुनौर", "Devendranagar" to "देवेंद्रनगर", "Amanganj" to "अमानगंज"))
        addAll(dist(mp, mpHi, "Raisen", "रायसेन", 23.3315, 77.7875,
            "Raisen" to "रायसेन", "Sanchi" to "सांची", "Mandideep" to "मंडीदीप", "Bareli" to "बरेली", "Begumganj" to "बेगमगंज", "Udaipura" to "उदयपुरा", "Obedullaganj" to "ओबेदुल्लागंज", "Gairatganj" to "गैरतगंज"))
        addAll(dist(mp, mpHi, "Rajgarh", "राजगढ़", 24.0063, 76.7267,
            "Rajgarh" to "राजगढ़", "Biaora" to "ब्यावरा", "Narsinghgarh" to "नरसिंहगढ़", "Sarangpur" to "सारंगपुर", "Khilchipur" to "खिलचीपुर", "Jirapur" to "जीरापुर", "Pachore" to "पचोर"))
        addAll(dist(mp, mpHi, "Ratlam", "रतलाम", 23.3315, 75.0367,
            "Ratlam" to "रतलाम", "Jaora" to "जावरा", "Alot" to "आलोट", "Sailana" to "सैलाना", "Namli" to "नामली", "Tal" to "ताल"))
        addAll(dist(mp, mpHi, "Rewa", "रीवा", 24.5362, 81.3037,
            "Rewa" to "रीवा", "Sirmour" to "सिरमौर", "Mangawan" to "मनगवां", "Teonthar" to "त्योंथर", "Semaria" to "सेमरिया", "Govindgarh" to "गोविंदगढ़", "Gurh" to "गुढ़", "Baikunthpur" to "बैकुंठपुर"))
        addAll(dist(mp, mpHi, "Sagar", "सागर", 23.8388, 78.7378,
            "Sagar" to "सागर", "Bina" to "बीना", "Khurai" to "खुरई", "Rehli" to "रहली", "Deori" to "देवरी", "Banda" to "बंडा", "Garhakota" to "गढ़ाकोटा", "Rahatgarh" to "राहतगढ़"))
        addAll(dist(mp, mpHi, "Satna", "सतना", 24.6005, 80.8322,
            "Satna" to "सतना", "Chitrakoot" to "चित्रकूट", "Nagod" to "नागौद", "Rampur Baghelan" to "रामपुर बाघेलान", "Kotar" to "कोटर", "Birsinghpur" to "बिरसिंहपुर", "Unchehara" to "उचेहरा"))
        addAll(dist(mp, mpHi, "Sehore", "सीहोर", 23.2032, 77.0844,
            "Sehore" to "सीहोर", "Ashta" to "आष्टा", "Budhni" to "बुदनी", "Nasrullaganj" to "भैरुंदा", "Ichhawar" to "इछावर", "Rehti" to "रेहटी", "Jawar" to "जावर"))
        addAll(dist(mp, mpHi, "Seoni", "सिवनी", 22.0869, 79.5435,
            "Seoni" to "सिवनी", "Lakhnadon" to "लखनादौन", "Keolari" to "केवलारी", "Barghat" to "बरघाट", "Ghansor" to "घंसौर", "Chhapara" to "छपारा", "Kurai" to "कुरई"))
        addAll(dist(mp, mpHi, "Shahdol", "शहडोल", 23.2968, 81.3610,
            "Shahdol" to "शहडोल", "Beohari" to "ब्योहारी", "Burhar" to "बुढ़ार", "Dhanpuri" to "धनपुरी", "Jaisinghnagar" to "जयसिंहनगर", "Sohagpur" to "सोहागपुर"))
        addAll(dist(mp, mpHi, "Shajapur", "शाजापुर", 23.4273, 76.2730,
            "Shajapur" to "शाजापुर", "Shujalpur" to "शुजालपुर", "Kalapipal" to "कालापीपल", "Akodia" to "अकोदिया", "Maksi" to "मक्सी", "Polay Kalan" to "पोलाय कलां"))
        addAll(dist(mp, mpHi, "Sheopur", "श्योपुर", 25.6672, 76.6952,
            "Sheopur" to "श्योपुर", "Vijaypur" to "विजयपुर", "Karahal" to "कराहल", "Baroda" to "बड़ौदा", "Badoda" to "बड़ोदा"))
        addAll(dist(mp, mpHi, "Shivpuri", "शिवपुरी", 25.4320, 77.6644,
            "Shivpuri" to "शिवपुरी", "Karera" to "करैरा", "Kolaras" to "कोलारस", "Pichhore" to "पिछोर", "Pohri" to "पोहरी", "Narwar" to "नरवर", "Badarwas" to "बदरवास", "Khaniadhana" to "खनियाधाना"))
        addAll(dist(mp, mpHi, "Sidhi", "सीधी", 24.4071, 81.8794,
            "Sidhi" to "सीधी", "Churhat" to "चुरहट", "Majhauli" to "मझौली", "Rampur Naikin" to "रामपुर नैकिन", "Sihawal" to "सिहावल", "Kusmi" to "कुसमी"))
        addAll(dist(mp, mpHi, "Singrauli", "सिंगरौली", 24.1992, 82.6645,
            "Waidhan" to "बैढ़न", "Singrauli" to "सिंगरौली", "Deosar" to "देवसर", "Chitrangi" to "चितरंगी", "Mada" to "माड़ा", "Jayant" to "जयंत"))
        addAll(dist(mp, mpHi, "Tikamgarh", "टीकमगढ़", 24.7418, 78.8318,
            "Tikamgarh" to "टीकमगढ़", "Jatara" to "जतारा", "Baldeogarh" to "बल्देवगढ़", "Palera" to "पलेरा", "Khargapur" to "खरगापुर"))
        addAll(dist(mp, mpHi, "Ujjain", "उज्जैन", 23.1765, 75.7885,
            "Ujjain" to "उज्जैन", "Nagda" to "नागदा", "Barnagar" to "बड़नगर", "Mahidpur" to "महिदपुर", "Khachrod" to "खाचरोद", "Tarana" to "तराना", "Ghatiya" to "घटिया", "Unhel" to "उन्हेल"))
        addAll(dist(mp, mpHi, "Umaria", "उमरिया", 23.5245, 80.8365,
            "Umaria" to "उमरिया", "Pali" to "पाली", "Bandhavgarh" to "बांधवगढ़", "Nowrozabad" to "नौरोजाबाद", "Chandia" to "चंदिया", "Manpur" to "मानपुर"))
        addAll(dist(mp, mpHi, "Vidisha", "विदिशा", 23.5251, 77.8081,
            "Vidisha" to "विदिशा", "Ganj Basoda" to "गंज बासौदा", "Sironj" to "सिरोंज", "Kurwai" to "कुरवाई", "Lateri" to "लटेरी", "Shamshabad" to "शमशाबाद", "Gyaraspur" to "ग्यारसपुर"))

        // --- Chhattisgarh (33 Districts) ---
        val cg = "Chhattisgarh"
        val cgHi = "छत्तीसगढ़"
        addAll(dist(cg, cgHi, "Balod", "बालोद", 20.7302, 81.2054,
            "Balod" to "बालोद", "Dalli Rajhara" to "दल्ली राजहरा", "Gunderdehi" to "गुंडरदेही", "Dondi Lohara" to "डोंडी लोहारा"))
        addAll(dist(cg, cgHi, "Baloda Bazar-Bhatapara", "बलौदाबाज़ार-भाटापारा", 21.6562, 82.1601,
            "Baloda Bazar" to "बलौदाबाज़ार", "Bhatapara" to "भाटापारा", "Kasdol" to "कसडोल", "Simga" to "सिमगा"))
        addAll(dist(cg, cgHi, "Balrampur", "बलरामपुर", 23.6119, 83.6061,
            "Balrampur" to "बलरामपुर", "Ramanujganj" to "रामानुजगंज", "Wadrafnagar" to "वाड्रफनगर", "Rajpur" to "राजपुर"))
        addAll(dist(cg, cgHi, "Bastar", "बस्तर", 19.0823, 82.0209,
            "Jagdalpur" to "जगदलपुर", "Bastar" to "बस्तर", "Lohandiguda" to "लोहंडीगुड़ा", "Bakawand" to "बकावंड"))
        addAll(dist(cg, cgHi, "Bemetara", "बेमेतरा", 21.7037, 81.5313,
            "Bemetara" to "बेमेतरा", "Saja" to "साजा", "Berla" to "बेरला", "Nawagarh" to "नवागढ़"))
        addAll(dist(cg, cgHi, "Bijapur", "बीजापुर", 18.8141, 80.8087,
            "Bijapur" to "बीजापुर", "Bhairamgarh" to "भैरमगढ़", "Bhopalpatnam" to "भोपालपट्टनम"))
        addAll(dist(cg, cgHi, "Bilaspur", "बिलासपुर", 22.0797, 82.1409,
            "Bilaspur" to "बिलासपुर", "Takhatpur" to "तखतपुर", "Kota" to "कोटा", "Bilha" to "बिल्हा", "Ratanpur" to "रतनपुर"))
        addAll(dist(cg, cgHi, "Dantewada", "दंतेवाड़ा", 18.8943, 81.3522,
            "Dantewada" to "दंतेवाड़ा", "Kirandul" to "किरंदुल", "Bacheli" to "बचेली", "Geedam" to "गीदम"))
        addAll(dist(cg, cgHi, "Dhamtari", "धमतरी", 20.7072, 81.5481,
            "Dhamtari" to "धमतरी", "Kurud" to "कुरुद", "Nagri" to "नगरी", "Magarlod" to "मगरलोड"))
        addAll(dist(cg, cgHi, "Durg", "दुर्ग", 21.1904, 81.2849,
            "Durg" to "दुर्ग", "Bhilai" to "भिलाई", "Patan" to "पाटन", "Dhamdha" to "धमधा", "Kumhari" to "कुम्हारी"))
        addAll(dist(cg, cgHi, "Gariaband", "गरियाबंद", 20.6350, 82.0604,
            "Gariaband" to "गरियाबंद", "Rajim" to "राजिम", "Fingeshwar" to "फिंगेश्वर", "Deobhog" to "देवभोग"))
        addAll(dist(cg, cgHi, "Gaurela-Pendra-Marwahi", "गौरेला-पेंड्रा-मरवाही", 22.7524, 81.9114,
            "Gaurela" to "गौरेला", "Pendra" to "पेंड्रा", "Marwahi" to "मरवाही"))
        addAll(dist(cg, cgHi, "Janjgir-Champa", "जांजगीर-चांपा", 22.0085, 82.5737,
            "Janjgir" to "जांजगीर", "Champa" to "चांपा", "Akaltara" to "अकलतरा", "Pamgarh" to "पामगढ़"))
        addAll(dist(cg, cgHi, "Jashpur", "जशपुर", 22.8886, 84.1391,
            "Jashpur Nagar" to "जशपुर नगर", "Kunkuri" to "कुनकुरी", "Pathalgaon" to "पत्थलगांव", "Bagicha" to "बगीचा"))
        addAll(dist(cg, cgHi, "Kabirdham", "कबीरधाम", 22.0128, 81.2414,
            "Kawardha" to "कवर्धा", "Pandariya" to "पंडरिया", "Bodla" to "बोड़ला", "Sahaspur Lohara" to "सहसपुर लोहारा"))
        addAll(dist(cg, cgHi, "Kanker", "कांकेर", 20.2719, 81.4932,
            "Kanker" to "कांकेर", "Bhanupratappur" to "भानुप्रतापपुर", "Antagarh" to "अंतागढ़", "Charama" to "चारामा"))
        addAll(dist(cg, cgHi, "Khairagarh-Chhuikhadan-Gandai", "खैरागढ़-छुईखदान-गंडई", 21.4222, 80.9806,
            "Khairagarh" to "खैरागढ़", "Chhuikhadan" to "छुईखदान", "Gandai" to "गंडई"))
        addAll(dist(cg, cgHi, "Kondagaon", "कोंडागांव", 19.5913, 81.6626,
            "Kondagaon" to "कोंडागांव", "Keshkal" to "केशकाल", "Farasgaon" to "फरसगांव"))
        addAll(dist(cg, cgHi, "Korba", "कोरबा", 22.3595, 82.7501,
            "Korba" to "कोरबा", "Katghora" to "कटघोरा", "Dipka" to "दीपका", "Pali" to "पाली"))
        addAll(dist(cg, cgHi, "Koriya", "कोरिया", 23.2554, 82.5593,
            "Baikunthpur" to "बैकुंठपुर", "Sonhat" to "सोनहत", "Patna" to "पटना"))
        addAll(dist(cg, cgHi, "Mahasamund", "महासमुंद", 21.1086, 82.0991,
            "Mahasamund" to "महासमुंद", "Saraipali" to "सरायपाली", "Basna" to "बसना", "Bagbahara" to "बागबाहरा"))
        addAll(dist(cg, cgHi, "Manendragarh-Chirmiri-Bharatpur", "मनेंद्रगढ़-चिरमिरी-भरतपुर", 23.2102, 82.1997,
            "Manendragarh" to "मनेंद्रगढ़", "Chirmiri" to "चिरमिरी", "Bharatpur" to "भरतपुर"))
        addAll(dist(cg, cgHi, "Mohla-Manpur-Ambagarh Chowki", "मोहला-मानपुर-अंबागढ़ चौकी", 20.6710, 80.7450,
            "Mohla" to "मोहला", "Manpur" to "मानपुर", "Ambagarh Chowki" to "अंबागढ़ चौकी"))
        addAll(dist(cg, cgHi, "Mungeli", "मुंगेली", 22.0663, 81.6820,
            "Mungeli" to "मुंगेली", "Lormi" to "लोरमी", "Patharia" to "पथरिया"))
        addAll(dist(cg, cgHi, "Narayanpur", "नारायणपुर", 19.7235, 81.2496,
            "Narayanpur" to "नारायणपुर", "Orchha" to "ओरछा"))
        addAll(dist(cg, cgHi, "Raigarh", "रायगढ़", 21.8974, 83.3950,
            "Raigarh" to "रायगढ़", "Kharsia" to "खरसिया", "Dharamjaigarh" to "धरमजयगढ़", "Gharghoda" to "घरघोड़ा"))
        addAll(dist(cg, cgHi, "Raipur", "रायपुर", 21.2514, 81.6296,
            "Raipur" to "रायपुर", "Nava Raipur" to "नवा रायपुर", "Arang" to "आरंग", "Abhanpur" to "अभनपुर", "Tilda" to "तिल्दा"))
        addAll(dist(cg, cgHi, "Rajnandgaon", "राजनांदगांव", 21.0970, 81.0310,
            "Rajnandgaon" to "राजनांदगांव", "Dongargarh" to "डोंगरगढ़", "Dongargaon" to "डोंगरगांव", "Chhuria" to "छुरिया"))
        addAll(dist(cg, cgHi, "Sakti", "सक्ती", 22.0258, 82.9614,
            "Sakti" to "सक्ती", "Dabhra" to "डभरा", "Jaijaipur" to "जैजैपुर", "Malkharoda" to "मालखरौदा"))
        addAll(dist(cg, cgHi, "Sarangarh-Bilaigarh", "सारंगढ़-बिलाईगढ़", 21.5892, 83.0764,
            "Sarangarh" to "सारंगढ़", "Bilaigarh" to "बिलाईगढ़", "Baramkela" to "बरमकेला"))
        addAll(dist(cg, cgHi, "Sukma", "सुकमा", 18.3879, 81.6606,
            "Sukma" to "सुकमा", "Konta" to "कोंटा", "Chhindgarh" to "छिंदगढ़"))
        addAll(dist(cg, cgHi, "Surajpur", "सूरजपुर", 23.2225, 82.8705,
            "Surajpur" to "सूरजपुर", "Bishrampur" to "बिश्रामपुर", "Pratappur" to "प्रतापपुर", "Premnagar" to "प्रेमनगर"))
        addAll(dist(cg, cgHi, "Surguja", "सरगुजा", 23.1186, 83.1950,
            "Ambikapur" to "अंबिकापुर", "Sitapur" to "सीतापुर", "Lundra" to "लुंड्रा", "Mainpat" to "मैनपाट"))

        // --- Uttar Pradesh (75 Districts) ---
        val up = "Uttar Pradesh"
        val upHi = "उत्तर प्रदेश"
        addAll(dist(up, upHi, "Agra", "आगरा", 27.1767, 78.0081,
            "Agra" to "आगरा", "Fatehpur Sikri" to "फतेहपुर सीकरी", "Etmadpur" to "एत्मादपुर", "Kiraoli" to "किरावली", "Bah" to "बाह", "Kheragarh" to "खेरागढ़"))
        addAll(dist(up, upHi, "Aligarh", "अलीगढ़", 27.8974, 78.0880,
            "Aligarh" to "अलीगढ़", "Khair" to "खैर", "Atrauli" to "अतरौली", "Iglas" to "इगलास", "Gabhana" to "गभाना"))
        addAll(dist(up, upHi, "Ambedkar Nagar", "अंबेडकर नगर", 26.4050, 82.6584,
            "Akbarpur" to "अकबरपुर", "Tanda" to "टांडा", "Jalalpur" to "जलालपुर", "Baskhari" to "बसखारी"))
        addAll(dist(up, upHi, "Amethi", "अमेठी", 26.1544, 81.8140,
            "Gauriganj" to "गौरीगंज", "Amethi" to "अमेठी", "Jagdishpur" to "जगदीशपुर", "Musafirkhana" to "मुसाफिरखाना"))
        addAll(dist(up, upHi, "Amroha", "अमरोहा", 28.9044, 78.4673,
            "Amroha" to "अमरोहा", "Gajraula" to "गजरौला", "Hasanpur" to "हसनपुर", "Dhanaura" to "धनौरा"))
        addAll(dist(up, upHi, "Auraiya", "औरैया", 26.4631, 79.5067,
            "Auraiya" to "औरैया", "Bidhuna" to "बिधूना", "Dibiyapur" to "दिबियापुर", "Ajitmal" to "अजीतमल"))
        addAll(dist(up, upHi, "Ayodhya", "अयोध्या", 26.7922, 82.1998,
            "Ayodhya" to "अयोध्या", "Faizabad" to "फैजाबाद", "Rudauli" to "रुदौली", "Bikapur" to "बीकापुर", "Sohawal" to "सोहावल"))
        addAll(dist(up, upHi, "Azamgarh", "आजमगढ़", 26.0739, 83.1859,
            "Azamgarh" to "आजमगढ़", "Mubarakpur" to "मुबारकपुर", "Lalganj" to "लालगंज", "Phulpur" to "फूलपुर", "Sagri" to "सगड़ी"))
        addAll(dist(up, upHi, "Baghpat", "बागपत", 28.9447, 77.2188,
            "Baghpat" to "बागपत", "Baraut" to "बड़ौत", "Khekra" to "खेकड़ा"))
        addAll(dist(up, upHi, "Bahraich", "बहराइच", 27.5744, 81.5948,
            "Bahraich" to "बहराइच", "Nanpara" to "नानपारा", "Kaiserganj" to "कैसरगंज", "Payagpur" to "पयागपुर"))
        addAll(dist(up, upHi, "Ballia", "बलिया", 25.7584, 84.1489,
            "Ballia" to "बलिया", "Rasra" to "रसड़ा", "Bansdih" to "बांसडीह", "Sikanderpur" to "सिकंदरपुर"))
        addAll(dist(up, upHi, "Balrampur", "बलरामपुर", 27.4290, 82.1855,
            "Balrampur" to "बलरामपुर", "Tulsipur" to "तुलसीपुर", "Utraula" to "उतरौला"))
        addAll(dist(up, upHi, "Banda", "बांदा", 25.4750, 80.3360,
            "Banda" to "बांदा", "Atarra" to "अतर्रा", "Baberu" to "बबेरू", "Naraini" to "नरैनी"))
        addAll(dist(up, upHi, "Barabanki", "बाराबंकी", 26.9268, 81.1834,
            "Barabanki" to "बाराबंकी", "Fatehpur" to "फतेहपुर", "Ram Nagar" to "रामनगर", "Haidergarh" to "हैदरगढ़"))
        addAll(dist(up, upHi, "Bareilly", "बरेली", 28.3670, 79.4304,
            "Bareilly" to "बरेली", "Aonla" to "आंवला", "Baheri" to "बहेड़ी", "Faridpur" to "फरीदपुर", "Nawabganj" to "नवाबगंज"))
        addAll(dist(up, upHi, "Basti", "बस्ती", 26.8140, 82.7630,
            "Basti" to "बस्ती", "Harraiya" to "हर्रैया", "Rudhauli" to "रुधौली", "Bhanpur" to "भानपुर"))
        addAll(dist(up, upHi, "Bhadohi", "भदोही", 25.3941, 82.5707,
            "Gyanpur" to "ज्ञानपुर", "Bhadohi" to "भदोही", "Aurai" to "औराई", "Gopiganj" to "गोपीगंज"))
        addAll(dist(up, upHi, "Bijnor", "बिजनौर", 29.3732, 78.1351,
            "Bijnor" to "बिजनौर", "Najibabad" to "नजीबाबाद", "Dhampur" to "धामपुर", "Nagina" to "नगीना", "Chandpur" to "चांदपुर"))
        addAll(dist(up, upHi, "Budaun", "बदायूं", 28.0362, 79.1262,
            "Budaun" to "बदायूं", "Sahaswan" to "सहसवान", "Ujhani" to "उझानी", "Bisauli" to "बिसौली", "Dataganj" to "दातागंज"))
        addAll(dist(up, upHi, "Bulandshahr", "बुलंदशहर", 28.4069, 77.8498,
            "Bulandshahr" to "बुलंदशहर", "Khurja" to "खुर्जा", "Sikandrabad" to "सिकंदराबाद", "Anupshahr" to "अनूपशहर", "Siyana" to "स्याना"))
        addAll(dist(up, upHi, "Chandauli", "चंदौली", 25.2602, 83.2712,
            "Chandauli" to "चंदौली", "Mughalsarai (Pt. DDU Nagar)" to "मुगलसराय (डीडीयू नगर)", "Sakaldiha" to "सकलडीहा", "Chakia" to "चकिया"))
        addAll(dist(up, upHi, "Chitrakoot", "चित्रकूट", 25.2028, 80.9163,
            "Karwi" to "कर्वी", "Chitrakoot Dham" to "चित्रकूट धाम", "Mau" to "मऊ", "Rajapur" to "राजापुर"))
        addAll(dist(up, upHi, "Deoria", "देवरिया", 26.5024, 83.7791,
            "Deoria" to "देवरिया", "Rudrapur" to "रुद्रपुर", "Barhaj" to "बरहज", "Salempur" to "सलेमपुर"))
        addAll(dist(up, upHi, "Etah", "एटा", 27.5588, 78.6647,
            "Etah" to "एटा", "Jalesar" to "जलेसर", "Aliganj" to "अलीगंज", "Awagarh" to "अवागढ़"))
        addAll(dist(up, upHi, "Etawah", "इटावा", 26.7769, 79.0211,
            "Etawah" to "इटावा", "Saifai" to "सैफई", "Bharthana" to "भरथना", "Jaswantnagar" to "जसवंतनगर"))
        addAll(dist(up, upHi, "Farrukhabad", "फर्रुखाबाद", 27.3826, 79.5840,
            "Fatehgarh" to "फतेहगढ़", "Farrukhabad" to "फर्रुखाबाद", "Kaimganj" to "कायमगंज", "Amritpur" to "अमृतपुर"))
        addAll(dist(up, upHi, "Fatehpur", "फतेहपुर", 25.9255, 80.8124,
            "Fatehpur" to "फतेहपुर", "Bindki" to "बिंदकी", "Khaga" to "खागा"))
        addAll(dist(up, upHi, "Firozabad", "फिरोजाबाद", 27.1591, 78.3957,
            "Firozabad" to "फिरोजाबाद", "Shikohabad" to "शिकोहाबाद", "Tundla" to "टूंडला", "Jasrana" to "जसराना"))
        addAll(dist(up, upHi, "Gautam Buddha Nagar", "गौतम बुद्ध नगर", 28.5355, 77.3910,
            "Noida" to "नोएडा", "Greater Noida" to "ग्रेटर नोएडा", "Dadri" to "दादरी", "Jewar" to "जेवर", "Dankaur" to "दनकौर"))
        addAll(dist(up, upHi, "Ghaziabad", "गाज़ियाबाद", 28.6692, 77.4538,
            "Ghaziabad" to "गाज़ियाबाद", "Modinagar" to "मोदीनगर", "Loni" to "लोनी", "Muradnagar" to "मुरादनगर", "Indirapuram" to "इंदिरापुरम"))
        addAll(dist(up, upHi, "Ghazipur", "गाजीपुर", 25.5840, 83.5770,
            "Ghazipur" to "गाजीपुर", "Saidpur" to "सैदपुर", "Zamania" to "जमानिया", "Mohammadabad" to "मोहम्मदाबाद"))
        addAll(dist(up, upHi, "Gonda", "गोंडा", 27.1339, 81.9619,
            "Gonda" to "गोंडा", "Colonelganj" to "कर्नलगंज", "Mankapur" to "मनकापुर", "Tarabganj" to "तरबगंज"))
        addAll(dist(up, upHi, "Gorakhpur", "गोरखपुर", 26.7606, 83.3732,
            "Gorakhpur" to "गोरखपुर", "Sahjanwa" to "सहजनवां", "Chauri Chaura" to "चौरी चौरा", "Bansgaon" to "बांसगांव", "Campierganj" to "कैंपियरगंज"))
        addAll(dist(up, upHi, "Hamirpur", "हमीरपुर", 25.9554, 80.1497,
            "Hamirpur" to "हमीरपुर", "Rath" to "राठ", "Maudaha" to "मौदहा", "Sarila" to "सरीला"))
        addAll(dist(up, upHi, "Hapur", "हापुड़", 28.7306, 77.7759,
            "Hapur" to "हापुड़", "Pilkhuwa" to "पिलखुवा", "Garhmukteshwar" to "गढ़मुक्तेश्वर", "Dhaulana" to "धौलाना"))
        addAll(dist(up, upHi, "Hardoi", "हरदोई", 27.3944, 80.1286,
            "Hardoi" to "हरदोई", "Sandila" to "संडीला", "Shahabad" to "शाहाबाद", "Bilgram" to "बिलग्राम"))
        addAll(dist(up, upHi, "Hathras", "हाथरस", 27.5960, 78.0522,
            "Hathras" to "हाथरस", "Sikandra Rao" to "सिकंदरा राऊ", "Sadabad" to "सादाबाद", "Sasni" to "सासनी"))
        addAll(dist(up, upHi, "Jalaun", "जालौन", 26.1436, 79.3360,
            "Orai" to "उरई", "Jalaun" to "जालौन", "Kalpi" to "कालपी", "Konch" to "कोंच"))
        addAll(dist(up, upHi, "Jaunpur", "जौनपुर", 25.7464, 82.6837,
            "Jaunpur" to "जौनपुर", "Machhlishahr" to "मछलीशहर", "Shahganj" to "शाहगंज", "Mariahu" to "मड़ियाहूं", "Kerakat" to "केराकत"))
        addAll(dist(up, upHi, "Jhansi", "झांसी", 25.4484, 78.5685,
            "Jhansi" to "झांसी", "Mauranipur" to "मऊरानीपुर", "Babina" to "बबीना", "Garautha" to "गरौठा", "Moth" to "मोंठ"))
        addAll(dist(up, upHi, "Kannauj", "कन्नौज", 27.0514, 79.9137,
            "Kannauj" to "कन्नौज", "Chhibramau" to "छिबरामऊ", "Tirwa" to "तिर्वा", "Gursahaiganj" to "गुरसहायगंज"))
        addAll(dist(up, upHi, "Kanpur Dehat", "कानपुर देहात", 26.3646, 79.9478,
            "Akbarpur" to "अकबरपुर", "Pukhrayan" to "पुखरायां", "Rura" to "रूरा", "Sikandra" to "सिकंदरा"))
        addAll(dist(up, upHi, "Kanpur Nagar", "कानपुर नगर", 26.4499, 80.3319,
            "Kanpur" to "कानपुर", "Bilhaur" to "बिल्हौर", "Ghatampur" to "घाटमपुर", "Bithoor" to "बिठूर"))
        addAll(dist(up, upHi, "Kasganj", "कासगंज", 27.8047, 78.6459,
            "Kasganj" to "कासगंज", "Soron" to "सोरों", "Ganj Dundwara" to "गंजडुंडवारा", "Sahawar" to "सहावर"))
        addAll(dist(up, upHi, "Kaushambi", "कौशाम्बी", 25.5313, 81.3770,
            "Manjhanpur" to "मंझनपुर", "Sirathu" to "सिराथू", "Chail" to "चायल", "Bharwari" to "भरवारी"))
        addAll(dist(up, upHi, "Kushinagar", "कुशीनगर", 26.7405, 83.8886,
            "Padrauna" to "पडरौना", "Kushinagar" to "कुशीनगर", "Kasia" to "कसया", "Hata" to "हाटा", "Tamkuhi Raj" to "तमकुही राज"))
        addAll(dist(up, upHi, "Lakhimpur Kheri", "लखीमपुर खीरी", 27.9462, 80.7784,
            "Lakhimpur" to "लखीमपुर", "Gola Gokarannath" to "गोला गोकर्णनाथ", "Palia Kalan" to "पलिया कलां", "Mohammadi" to "मोहम्मदी"))
        addAll(dist(up, upHi, "Lalitpur", "ललितपुर", 24.6914, 78.4139,
            "Lalitpur" to "ललितपुर", "Talbehat" to "तालबेहट", "Mehroni" to "महरौनी", "Mahrauni" to "मड़ावरा"))
        addAll(dist(up, upHi, "Lucknow", "लखनऊ", 26.8467, 80.9462,
            "Lucknow" to "लखनऊ", "Gomti Nagar" to "गोमती नगर", "Malihabad" to "मलिहाबाद", "Bakshi Ka Talab" to "बख्शी का तालाब", "Mohanlalganj" to "मोहनलालगंज", "Sarojini Nagar" to "सरोजिनी नगर"))
        addAll(dist(up, upHi, "Maharajganj", "महराजगंज", 27.1438, 83.5620,
            "Maharajganj" to "महराजगंज", "Nautanwa" to "नौतनवा", "Pharenda" to "फरेंदा", "Nichlaul" to "निचलौल"))
        addAll(dist(up, upHi, "Mahoba", "महोबा", 25.2917, 79.8726,
            "Mahoba" to "महोबा", "Charkhari" to "चरखारी", "Kulpahar" to "कुलपहाड़", "Kabrai" to "कबरई"))
        addAll(dist(up, upHi, "Mainpuri", "मैनपुरी", 27.2294, 79.0297,
            "Mainpuri" to "मैनपुरी", "Bhogaon" to "भोगांव", "Karhal" to "करहल", "Kishni" to "किशनी"))
        addAll(dist(up, upHi, "Mathura", "मथुरा", 27.4924, 77.6737,
            "Mathura" to "मथुरा", "Vrindavan" to "वृंदावन", "Govardhan" to "गोवर्धन", "Barsana" to "बरसाना", "Chhata" to "छाता", "Mant" to "मांट"))
        addAll(dist(up, upHi, "Mau", "मऊ", 25.9417, 83.5611,
            "Mau" to "मऊ", "Ghosi" to "घोसी", "Muhammadabad Gohna" to "मुहम्मदाबाद गोहना", "Madhuban" to "मधुबन"))
        addAll(dist(up, upHi, "Meerut", "मेरठ", 28.9845, 77.7064,
            "Meerut" to "मेरठ", "Sardhana" to "सरधना", "Mawana" to "मवाना", "Hastinapur" to "हस्तिनापुर", "Kithore" to "किठौर"))
        addAll(dist(up, upHi, "Mirzapur", "मिर्ज़ापुर", 25.1337, 82.5644,
            "Mirzapur" to "मिर्ज़ापुर", "Vindhyachal" to "विंध्याचल", "Chunar" to "चुनार", "Marihan" to "मड़िहान"))
        addAll(dist(up, upHi, "Moradabad", "मुरादाबाद", 28.8386, 78.7733,
            "Moradabad" to "मुरादाबाद", "Thakurdwara" to "ठाकुरद्वारा", "Bilari" to "बिलारी", "Kanth" to "कांठ"))
        addAll(dist(up, upHi, "Muzaffarnagar", "मुज़फ्फरनगर", 29.4727, 77.7085,
            "Muzaffarnagar" to "मुज़फ्फरनगर", "Khatauli" to "खतौली", "Budhana" to "बुढ़ाना", "Jansath" to "जानसठ"))
        addAll(dist(up, upHi, "Pilibhit", "पीलीभीत", 28.6312, 79.8044,
            "Pilibhit" to "पीलीभीत", "Puranpur" to "पूरनपुर", "Bisalpur" to "बीसलपुर", "Barkhera" to "बरखेड़ा"))
        addAll(dist(up, upHi, "Pratapgarh", "प्रतापगढ़", 25.8972, 81.9460,
            "Pratapgarh" to "प्रतापगढ़", "Kunda" to "कुंडा", "Patti" to "पट्टी", "Lalganj" to "लालगंज", "Raniganj" to "रानीगंज"))
        addAll(dist(up, upHi, "Prayagraj", "प्रयागराज", 25.4358, 81.8463,
            "Prayagraj" to "प्रयागराज", "Phulpur" to "फूलपुर", "Naini" to "नैनी", "Soraon" to "सोरांव", "Handia" to "हंडिया", "Koraon" to "कोरांव", "Meja" to "मेजा"))
        addAll(dist(up, upHi, "Raebareli", "रायबरेली", 26.2145, 81.2528,
            "Raebareli" to "रायबरेली", "Lalganj" to "लालगंज", "Salon" to "सलोन", "Unchahar" to "ऊंचाहार", "Maharajganj" to "महराजगंज"))
        addAll(dist(up, upHi, "Rampur", "रामपुर", 28.8048, 79.0270,
            "Rampur" to "रामपुर", "Bilaspur" to "बिलासपुर", "Suar" to "स्वार", "Milak" to "मिलक"))
        addAll(dist(up, upHi, "Saharanpur", "सहारनपुर", 29.9680, 77.5552,
            "Saharanpur" to "सहारनपुर", "Deoband" to "देवबंद", "Nakur" to "नकुड़", "Behat" to "बेहट", "Gangoh" to "गंगोह"))
        addAll(dist(up, upHi, "Sambhal", "संभल", 28.5844, 78.5718,
            "Sambhal" to "संभल", "Chandausi" to "चंदौसी", "Gunnaur" to "गुन्नौर", "Bahjoi" to "बहजोई"))
        addAll(dist(up, upHi, "Sant Kabir Nagar", "संत कबीर नगर", 26.7685, 83.0736,
            "Khalilabad" to "खलीलाबाद", "Mehdawal" to "मेहदावल", "Dhanghata" to "धनघटा", "Maghar" to "मगहर"))
        addAll(dist(up, upHi, "Shahjahanpur", "शाहजहांपुर", 27.8794, 79.9120,
            "Shahjahanpur" to "शाहजहांपुर", "Tilhar" to "तिलहर", "Jalalabad" to "जलालाबाद", "Powayan" to "पुवायां"))
        addAll(dist(up, upHi, "Shamli", "शामली", 29.4494, 77.3118,
            "Shamli" to "शामली", "Kairana" to "कैराना", "Thana Bhawan" to "थानाभवन", "Un" to "ऊन"))
        addAll(dist(up, upHi, "Shravasti", "श्रावस्ती", 27.5150, 82.0493,
            "Bhinga" to "भिनगा", "Ikauna" to "इकौना", "Shravasti" to "श्रावस्ती"))
        addAll(dist(up, upHi, "Siddharthnagar", "सिद्धार्थनगर", 27.2747, 83.0699,
            "Naugarh" to "नौगढ़", "Bansi" to "बांसी", "Itwa" to "इटवा", "Shohratgarh" to "शोहरतगढ़", "Domariyaganj" to "डुमरियागंज"))
        addAll(dist(up, upHi, "Sitapur", "सीतापुर", 27.5619, 80.6820,
            "Sitapur" to "सीतापुर", "Misrikh" to "मिश्रिख", "Biswan" to "बिसवां", "Laharpur" to "लहरपुर", "Sidhauli" to "सिधौली"))
        addAll(dist(up, upHi, "Sonbhadra", "सोनभद्र", 24.6850, 83.0684,
            "Robertsganj" to "रॉबर्ट्सगंज", "Renukoot" to "रेणुकूट", "Obra" to "ओबरा", "Anpara" to "अनपरा", "Dudhi" to "दुद्धी"))
        addAll(dist(up, upHi, "Sultanpur", "सुल्तानपुर", 26.2648, 82.0727,
            "Sultanpur" to "सुल्तानपुर", "Kadipur" to "कादीपुर", "Lambhua" to "लंभुआ", "Jaisinghpur" to "जयसिंहपुर"))
        addAll(dist(up, upHi, "Unnao", "उन्नाव", 26.5393, 80.4878,
            "Unnao" to "उन्नाव", "Shuklaganj" to "शुक्लागंज", "Bangarmau" to "बांगरमऊ", "Purwa" to "पुरवा", "Safipur" to "सफीपुर"))
        addAll(dist(up, upHi, "Varanasi", "वाराणसी", 25.3176, 82.9739,
            "Varanasi" to "वाराणसी", "Ramnagar" to "रामनगर", "Sarnath" to "सारनाथ", "Pindra" to "पिंडरा", "Rohania" to "रोहनिया", "Kashi Vidyapeeth" to "काशी विद्यापीठ"))
    }
}
