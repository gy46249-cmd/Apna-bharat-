package com.example.data.repository

import com.example.data.local.*
import com.example.data.location.IndianCities
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

data class NearbyPersonUi(
    val user: UserEntity,
    val distanceKm: Double
)

enum class FriendRelationStatus {
    NONE,
    REQUEST_SENT,
    REQUEST_RECEIVED,
    FRIENDS
}

class ApnaBharatRepository(private val db: ApnaBharatDatabase) {

    private val userDao = db.userDao()
    private val marketplaceDao = db.marketplaceDao()
    private val propertyDao = db.propertyDao()
    private val jobServiceDao = db.jobServiceDao()
    private val newsDao = db.newsDao()
    private val matrimonyDao = db.matrimonyDao()
    private val reelDao = db.reelDao()
    private val farmerDao = db.farmerDao()
    private val rechargeDao = db.rechargeDao()
    private val chatDao = db.chatDao()
    private val followDao = db.followDao()
    private val friendDao = db.friendDao()
    private val notificationDao = db.notificationDao()
    private val socialPostDao = db.socialPostDao()

    // --- Seeding Pan-India Sample Community Data (no hardcoded admin credentials) ---
    suspend fun ensureSeedData() {
        if (userDao.countUsers() > 0) {
            ensureSeedSocialPostsIfEmpty()
            return
        }

        val now = System.currentTimeMillis()
        // Community member profiles use randomized non-login salt/hashes so they never hold guessable passwords
        fun randomUnusableHash(): Pair<String, String> {
            val salt = PasswordHasher.generateSalt()
            val hash = PasswordHasher.hashPassword(UUID.randomUUID().toString(), salt)
            return hash to salt
        }

        val (h1, s1) = randomUnusableHash()
        val aaravId = userDao.insertUser(
            UserEntity(
                fullName = "Aarav Sharma",
                phoneOrEmail = "aarav.jaipur@community.in",
                passwordHash = h1,
                passwordSalt = s1,
                city = "Jaipur",
                state = "Rajasthan",
                bio = "Handicrafts exporter & vintage bike collector in Pink City.",
                profession = "Handicraft Entrepreneur",
                latitude = 26.9124,
                longitude = 75.7873,
                isPrivateProfile = false,
                isVerified = true,
                isAdmin = false
            )
        )

        val (h2, s2) = randomUnusableHash()
        val priyaId = userDao.insertUser(
            UserEntity(
                fullName = "Priya Verma",
                phoneOrEmail = "priya.lucknow@community.in",
                passwordHash = h2,
                passwordSalt = s2,
                city = "Lucknow",
                state = "Uttar Pradesh",
                bio = "Chikankari designer, home baker & tech mentor.",
                profession = "Boutique Owner",
                latitude = 26.8467,
                longitude = 80.9462,
                isPrivateProfile = false,
                isVerified = true
            )
        )

        val (h3, s3) = randomUnusableHash()
        val rajeshId = userDao.insertUser(
            UserEntity(
                fullName = "Rajesh Patel",
                phoneOrEmail = "rajesh.indore@community.in",
                passwordHash = h3,
                passwordSalt = s3,
                city = "Indore",
                state = "Madhya Pradesh",
                bio = "Organic wheat & soybean farmer. Tractor & agri-drone rental.",
                profession = "Progressive Farmer",
                latitude = 22.7196,
                longitude = 75.8577,
                isPrivateProfile = false,
                isVerified = true
            )
        )

        val (h4, s4) = randomUnusableHash()
        val ananyaId = userDao.insertUser(
            UserEntity(
                fullName = "Ananya Iyer",
                phoneOrEmail = "ananya.bengaluru@community.in",
                passwordHash = h4,
                passwordSalt = s4,
                city = "Bengaluru",
                state = "Karnataka",
                bio = "Android & Kotlin Engineer. Building Swadeshi software.",
                profession = "Senior Software Engineer",
                latitude = 12.9716,
                longitude = 77.5946,
                isPrivateProfile = true,
                isVerified = true
            )
        )

        val (h5, s5) = randomUnusableHash()
        val vikramId = userDao.insertUser(
            UserEntity(
                fullName = "Vikram Singh",
                phoneOrEmail = "vikram.delhi@community.in",
                passwordHash = h5,
                passwordSalt = s5,
                city = "Delhi NCR",
                state = "Delhi",
                bio = "Property advisor & verified electronics reseller in South Delhi.",
                profession = "Real Estate & Retail",
                latitude = 28.6139,
                longitude = 77.2090,
                isPrivateProfile = false,
                isVerified = true
            )
        )

        val (h6, s6) = randomUnusableHash()
        val meeraId = userDao.insertUser(
            UserEntity(
                fullName = "Meera Nair",
                phoneOrEmail = "meera.mumbai@community.in",
                passwordHash = h6,
                passwordSalt = s6,
                city = "Mumbai",
                state = "Maharashtra",
                bio = "Classical dancer & regional news contributor.",
                profession = "Media & Culture",
                latitude = 19.0760,
                longitude = 72.8777,
                isPrivateProfile = true,
                isVerified = false
            )
        )

        // Marketplace Items
        marketplaceDao.insertItem(
            MarketplaceItemEntity(
                sellerId = aaravId,
                sellerName = "Aarav Sharma",
                title = "Royal Enfield Classic 350 (2022)",
                titleHi = "रॉयल एनफील्ड क्लासिक 350 (2022)",
                description = "Single owner, 14,500 km driven, Halcyon Green, full service history & insurance valid.",
                descriptionHi = "सिंगल ओनर, 14,500 किमी चली हुई, पूरा सर्विस रिकॉर्ड और बीमा वैध है।",
                priceInr = 158000,
                category = "Vehicles",
                condition = "Like New",
                city = "Jaipur",
                state = "Rajasthan",
                createdAt = now - 3600_000L
            )
        )
        marketplaceDao.insertItem(
            MarketplaceItemEntity(
                sellerId = vikramId,
                sellerName = "Vikram Singh",
                title = "iPhone 15 128GB Blue — Bill & Box",
                titleHi = "आईफोन 15 128GB नीला — बिल व बॉक्स सहित",
                description = "96% battery health, Indian unit with original USB-C cable and tempered glass.",
                descriptionHi = "96% बैटरी हेल्थ, भारतीय यूनिट, ओरिजिनल केबल और बिल के साथ।",
                priceInr = 52500,
                category = "Electronics",
                condition = "Mint",
                city = "Delhi NCR",
                state = "Delhi",
                createdAt = now - 7200_000L
            )
        )
        marketplaceDao.insertItem(
            MarketplaceItemEntity(
                sellerId = priyaId,
                sellerName = "Priya Verma",
                title = "Handcrafted Lucknowi Chikankari Kurta Set",
                titleHi = "हस्तनिर्मित लखनवी चिकनकारी कुर्ता सेट",
                description = "Pure mulmul cotton with authentic hand-embroidered shadow work. Sizes M, L, XL.",
                descriptionHi = "शुद्ध मलमल कॉटन पर असली हाथ की कढ़ाई। साइज M, L, XL उपलब्ध।",
                priceInr = 2499,
                category = "Fashion",
                condition = "New",
                city = "Lucknow",
                state = "Uttar Pradesh",
                createdAt = now - 10800_000L
            )
        )
        marketplaceDao.insertItem(
            MarketplaceItemEntity(
                sellerId = aaravId,
                sellerName = "Aarav Sharma",
                title = "Solid Sheesham Wood 6-Seater Dining Table",
                titleHi = "शीशम की लकड़ी की 6-सीटर डाइनिंग टेबल",
                description = "Jodhpur artisan crafted solid Sheesham wood dining set with 6 cushioned chairs.",
                descriptionHi = "जोधपुर कारीगरों द्वारा निर्मित मजबूत शीशम की डाइनिंग टेबल 6 कुर्सियों के साथ।",
                priceInr = 28500,
                category = "Home",
                condition = "Good",
                city = "Jaipur",
                state = "Rajasthan",
                createdAt = now - 14400_000L
            )
        )

        // Properties
        propertyDao.insertProperty(
            PropertyEntity(
                ownerId = vikramId,
                ownerName = "Vikram Singh",
                title = "3 BHK Spacious Apartment near Metro",
                titleHi = "मेट्रो के पास 3 BHK शानदार फ्लैट",
                listingType = "BUY",
                propertyType = "APARTMENT",
                priceLabel = "₹88 Lakhs",
                bhk = 3,
                areaSqFt = 1540,
                city = "Delhi NCR",
                state = "Delhi",
                description = "East-facing corner flat, modular kitchen, 24x7 power backup, covered parking.",
                isReraVerified = true,
                createdAt = now - 5000_000L
            )
        )
        propertyDao.insertProperty(
            PropertyEntity(
                ownerId = ananyaId,
                ownerName = "Ananya Iyer",
                title = "2 BHK Semi-Furnished Flat in Indiranagar",
                titleHi = "इंदिरानगर में 2 BHK सेमी-फर्निश्ड फ्लैट",
                listingType = "RENT",
                propertyType = "APARTMENT",
                priceLabel = "₹32,000 / mo",
                bhk = 2,
                areaSqFt = 1120,
                city = "Bengaluru",
                state = "Karnataka",
                description = "Walkable to Metro, airy balcony, ideal for working professionals & families.",
                isReraVerified = true,
                createdAt = now - 9000_000L
            )
        )
        propertyDao.insertProperty(
            PropertyEntity(
                ownerId = aaravId,
                ownerName = "Aarav Sharma",
                title = "200 Sq.Yd Residential Plot — Ajmer Road",
                titleHi = "अजमेर रोड पर 200 वर्ग गज आवासीय प्लॉट",
                listingType = "BUY",
                propertyType = "PLOT",
                priceLabel = "₹42 Lakhs",
                bhk = 0,
                areaSqFt = 1800,
                city = "Jaipur",
                state = "Rajasthan",
                description = "JDA approved gated township with 40ft road, park, and water connection.",
                isReraVerified = true,
                createdAt = now - 15000_000L
            )
        )

        // Jobs & Services
        jobServiceDao.insertJob(
            JobServiceEntity(
                posterId = ananyaId,
                posterName = "Ananya Iyer",
                title = "Junior Android / Kotlin Developer",
                titleHi = "जूनियर एंड्रॉयड / कोटलिन डेवलपर",
                companyOrService = "BharatPay Tech Pvt Ltd",
                kind = "JOB",
                category = "IT & Software",
                salaryOrRate = "₹6.5 - ₹9 LPA",
                city = "Bengaluru",
                state = "Karnataka",
                description = "Build Jetpack Compose mobile experiences for Tier-2 and Tier-3 Bharat users.",
                isHomeOrRemote = true
            )
        )
        jobServiceDao.insertJob(
            JobServiceEntity(
                posterId = vikramId,
                posterName = "Vikram Singh",
                title = "Certified Electrician & AC Repair Technician",
                titleHi = "प्रमाणित इलेक्ट्रीशियन व एसी रिपेयर सेवा",
                companyOrService = "Swadeshi HomeCare",
                kind = "SERVICE",
                category = "Home Repair",
                salaryOrRate = "₹299 Visit",
                city = "Delhi NCR",
                state = "Delhi",
                description = "Same-day doorstep wiring, inverter installation, and split/window AC servicing.",
                isHomeOrRemote = true
            )
        )
        jobServiceDao.insertJob(
            JobServiceEntity(
                posterId = priyaId,
                posterName = "Priya Verma",
                title = "E-Commerce Catalog & Packaging Executive",
                titleHi = "ई-कॉमर्स कैटलॉग व पैकेजिंग एग्जीक्यूटिव",
                companyOrService = "Awadh Crafts Studio",
                kind = "JOB",
                category = "Retail & Ops",
                salaryOrRate = "₹22,000 / mo",
                city = "Lucknow",
                state = "Uttar Pradesh",
                description = "Manage artisan orders, quality checks, and India Post / courier dispatch.",
                isHomeOrRemote = false
            )
        )

        // News
        newsDao.insertArticle(
            NewsArticleEntity(
                authorId = meeraId,
                authorName = "Meera Nair",
                titleEn = "UPI Crosses 16 Billion Monthly Transactions Across Tier-2 & Rural India",
                titleHi = "यूपीआई ने टियर-2 और ग्रामीण भारत में 16 बिलियन मासिक लेनदेन का आंकड़ा पार किया",
                summaryEn = "Digital payments adoption surged across kirana stores, local mandis, and small artisans in 28 states, boosting hyperlocal commerce.",
                summaryHi = "28 राज्यों के किराना स्टोर, स्थानीय मंडियों और छोटे कारीगरों में डिजिटल भुगतान में भारी उछाल आया है।",
                category = "Business",
                region = "All India",
                likesCount = 412,
                createdAt = now - 1800_000L
            )
        )
        newsDao.insertArticle(
            NewsArticleEntity(
                authorId = rajeshId,
                authorName = "Rajesh Patel",
                titleEn = "Rabi Harvest Outlook Bright as Mandi Arrivals Gain Momentum",
                titleHi = "मंडियों में नई फसल की आवक तेज, रबी की बंपर पैदावार की उम्मीद",
                summaryEn = "Farmers across MP, UP, and Rajasthan report higher wheat and mustard yields supported by timely irrigation and digital mandi advisories.",
                summaryHi = "मध्य प्रदेश, यूपी और राजस्थान में गेहूं व सरसों की अच्छी पैदावार से किसानों में उत्साह है।",
                category = "Agriculture",
                region = "Indore",
                likesCount = 268,
                createdAt = now - 5400_000L
            )
        )
        newsDao.insertArticle(
            NewsArticleEntity(
                authorId = ananyaId,
                authorName = "Ananya Iyer",
                titleEn = "India Launches Bilingual Voice-First Skills Portal for Youth",
                titleHi = "युवाओं के लिए हिंदी और क्षेत्रीय भाषाओं में कौशल विकास पोर्टल शुरू",
                summaryEn = "Over 1.2 lakh free certification modules in EV maintenance, solar tech, and mobile coding are now accessible on smartphones.",
                summaryHi = "ईवी मेंटेनेंस, सोलर टेक और मोबाइल कोडिंग के 1.2 लाख से अधिक मुफ्त कोर्स अब स्मार्टफोन पर उपलब्ध हैं।",
                category = "Tech",
                region = "Bengaluru",
                likesCount = 319,
                createdAt = now - 9000_000L
            )
        )

        // Matrimony Profiles
        matrimonyDao.insertProfile(
            MatrimonyProfileEntity(
                userId = priyaId,
                fullName = "Dr. Kavita Joshi",
                gender = "BRIDE",
                age = 27,
                height = "5'5\"",
                education = "BDS, MDS (Prosthodontics)",
                occupation = "Dental Surgeon at City Hospital",
                city = "Lucknow",
                state = "Uttar Pradesh",
                community = "Brahmin • Hindi",
                aboutEn = "Warm, family-oriented dental surgeon who loves classical music and travel.",
                aboutHi = "संस्कारी व मिलनसार डेंटल सर्जन, शास्त्रीय संगीत और यात्रा की शौकीन।"
            )
        )
        matrimonyDao.insertProfile(
            MatrimonyProfileEntity(
                userId = aaravId,
                fullName = "Rohan Rathore",
                gender = "GROOM",
                age = 29,
                height = "5'11\"",
                education = "B.Tech (IIT Roorkee), MBA",
                occupation = "Product Lead at FinTech",
                city = "Jaipur",
                state = "Rajasthan",
                community = "Rajput • Hindi / English",
                aboutEn = "Simple, grounded professional balancing modern career with traditional family values.",
                aboutHi = "आधुनिक करियर और पारिवारिक मूल्यों में संतुलन रखने वाला सरल स्वभाव का युवक।"
            )
        )
        matrimonyDao.insertProfile(
            MatrimonyProfileEntity(
                userId = meeraId,
                fullName = "Sneha Kulkarni",
                gender = "BRIDE",
                age = 26,
                height = "5'4\"",
                education = "M.Sc Data Science",
                occupation = "Analytics Consultant",
                city = "Pune",
                state = "Maharashtra",
                community = "Marathi • Vegetarian",
                aboutEn = "Enjoys trekking in Sahyadris, cooking Maharashtrian cuisine, and reading.",
                aboutHi = "सह्याद्रि ट्रेकिंग, पारंपरिक व्यंजन और किताबें पढ़ने की शौकीन।"
            )
        )

        // Reels
        reelDao.insertReel(
            ReelEntity(
                creatorId = aaravId,
                creatorName = "Aarav Sharma",
                creatorCity = "Jaipur",
                titleEn = "Inside Jaipur's 200-Year-Old Block Printing Studio",
                titleHi = "जयपुर के 200 साल पुराने हैंड ब्लॉक प्रिंटिंग स्टूडियो की झलक",
                category = "Craft",
                accentHex = 0xFFD95603,
                likesCount = 1240,
                commentsCount = 1
            )
        )
        reelDao.insertReel(
            ReelEntity(
                creatorId = rajeshId,
                creatorName = "Rajesh Patel",
                creatorCity = "Indore",
                titleEn = "How Agri-Drones Cut Fertilizer Waste by 40% in Malwa",
                titleHi = "मालवा में कृषि ड्रोन से खाद की 40% बचत कैसे हो रही है",
                category = "Kisan",
                accentHex = 0xFF0D7C66,
                likesCount = 985,
                commentsCount = 0
            )
        )
        reelDao.insertReel(
            ReelEntity(
                creatorId = priyaId,
                creatorName = "Priya Verma",
                creatorCity = "Lucknow",
                titleEn = "5-Minute Guide: Launching Your Home Boutique Online",
                titleHi = "5 मिनट में जानें: अपना होम बुटीक ऑनलाइन कैसे शुरू करें",
                category = "Business",
                accentHex = 0xFF1D3557,
                likesCount = 1520,
                commentsCount = 0
            )
        )

        // Mandi Rates
        farmerDao.insertMandiRate(
            MandiRateEntity(
                cropEn = "Wheat (Sharbati)",
                cropHi = "गेहूं (शरबती)",
                mandiName = "Indore Mandi",
                state = "Madhya Pradesh",
                minPrice = 2480,
                maxPrice = 2940,
                modalPrice = 2760,
                trend = "UP"
            )
        )
        farmerDao.insertMandiRate(
            MandiRateEntity(
                cropEn = "Mustard (Sarson)",
                cropHi = "सरसों",
                mandiName = "Jaipur Mandi",
                state = "Rajasthan",
                minPrice = 5420,
                maxPrice = 5890,
                modalPrice = 5680,
                trend = "UP"
            )
        )
        farmerDao.insertMandiRate(
            MandiRateEntity(
                cropEn = "Basmati Paddy",
                cropHi = "बासमती धान",
                mandiName = "Karnal Mandi",
                state = "Haryana",
                minPrice = 3650,
                maxPrice = 4210,
                modalPrice = 3980,
                trend = "STABLE"
            )
        )
        farmerDao.insertMandiRate(
            MandiRateEntity(
                cropEn = "Onion (Red)",
                cropHi = "लाल प्याज",
                mandiName = "Lasalgaon Mandi",
                state = "Maharashtra",
                minPrice = 1750,
                maxPrice = 2450,
                modalPrice = 2120,
                trend = "DOWN"
            )
        )

        // Farmer Services
        farmerDao.insertFarmerService(
            FarmerServiceEntity(
                sellerId = rajeshId,
                sellerName = "Rajesh Patel",
                titleEn = "Mahindra 575 Tractor + Rotavator Rental",
                titleHi = "महिंद्रा 575 ट्रैक्टर + रोटावेटर किराए पर",
                serviceType = "EQUIPMENT_RENT",
                priceLabel = "₹850 / Hour",
                city = "Indore",
                state = "Madhya Pradesh",
                description = "Available within 30 km of Indore with experienced operator."
            )
        )
        farmerDao.insertFarmerService(
            FarmerServiceEntity(
                sellerId = rajeshId,
                sellerName = "Rajesh Patel",
                titleEn = "Soil Testing & Drip Irrigation Advisory",
                titleHi = "मिट्टी जांच व ड्रिप सिंचाई सलाह सेवा",
                serviceType = "ADVISORY",
                priceLabel = "Free Kisan Camp",
                city = "Indore",
                state = "Madhya Pradesh",
                description = "Get NPK soil health report and PM-KUSUM solar pump subsidy guidance."
            )
        )

        // Community Social Posts
        ensureSeedSocialPostsIfEmpty(aaravId, rajeshId)
    }

    private suspend fun ensureSeedSocialPostsIfEmpty(
        preferredAaravId: Long? = null,
        preferredRajeshId: Long? = null
    ) {
        if (socialPostDao.countPosts() > 0) return
        val aarav = if (preferredAaravId != null) userDao.getUserById(preferredAaravId) else userDao.getUserByIdentifier("aarav.jaipur@community.in")
        val rajesh = if (preferredRajeshId != null) userDao.getUserById(preferredRajeshId) else userDao.getUserByIdentifier("rajesh.indore@community.in")
        if (aarav != null) {
            socialPostDao.insertPost(
                SocialPostEntity(
                    authorId = aarav.id,
                    authorName = aarav.fullName,
                    authorCity = aarav.city,
                    authorState = aarav.state,
                    caption = "Namaste Bharat! Finished a fresh batch of natural indigo block-printed cotton stoles in Jaipur today. Happy to connect with textile lovers and boutique owners across India!",
                    likesCount = 0,
                    commentsCount = 0
                )
            )
        }
        if (rajesh != null) {
            socialPostDao.insertPost(
                SocialPostEntity(
                    authorId = rajesh.id,
                    authorName = rajesh.fullName,
                    authorCity = rajesh.city,
                    authorState = rajesh.state,
                    caption = "Morning field inspection in Malwa! Organic wheat crop looking healthy with zero chemical spray this season. Farmers can message me anytime for soil & agri-drone tips.",
                    likesCount = 0,
                    commentsCount = 0
                )
            )
        }
    }

    // --- Authentication ---
    suspend fun hasAnyAdmin(): Boolean = userDao.countAdmins() > 0

    suspend fun registerUser(
        fullName: String,
        phoneOrEmail: String,
        password: String,
        city: String,
        profession: String,
        isPrivate: Boolean,
        claimAdmin: Boolean
    ): Result<UserEntity> {
        return try {
            val cleanIdentifier = phoneOrEmail.trim()
            require(fullName.trim().length >= 2) { "Name must be at least 2 characters" }
            require(cleanIdentifier.length >= 4) { "Enter a valid phone number or email" }
            require(password.length >= 6) { "Password must be at least 6 characters" }
            if (userDao.getUserByIdentifier(cleanIdentifier) != null) {
                return Result.failure(IllegalStateException("Account already exists for $cleanIdentifier"))
            }
            val cityObj = IndianCities.findByName(city) ?: IndianCities.all.first()
            val salt = PasswordHasher.generateSalt()
            val hash = PasswordHasher.hashPassword(password, salt)
            // First-run admin claim is permitted ONLY if no admin exists yet (prevents privilege escalation)
            val grantAdmin = claimAdmin && userDao.countAdmins() == 0
            val newUser = UserEntity(
                fullName = fullName.trim(),
                phoneOrEmail = cleanIdentifier,
                passwordHash = hash,
                passwordSalt = salt,
                city = cityObj.nameEn,
                state = cityObj.state,
                profession = profession.trim().ifBlank { "Community Member" },
                bio = "Namaste! Active member on Apna Bharat from ${cityObj.nameEn}.",
                latitude = cityObj.latitude,
                longitude = cityObj.longitude,
                isPrivateProfile = isPrivate,
                isVerified = grantAdmin,
                isAdmin = grantAdmin
            )
            val id = userDao.insertUser(newUser)
            Result.success(newUser.copy(id = id))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(phoneOrEmail: String, password: String): Result<UserEntity> {
        return try {
            val user = userDao.getUserByIdentifier(phoneOrEmail.trim())
                ?: return Result.failure(IllegalArgumentException("No account found for this phone/email"))
            if (user.isSuspended) {
                return Result.failure(IllegalStateException("Account is suspended by moderator"))
            }
            if (!PasswordHasher.verifyPassword(password, user.passwordSalt, user.passwordHash)) {
                return Result.failure(IllegalArgumentException("Invalid password"))
            }
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun claimAdminIfUnclaimed(userId: Long): Result<Boolean> {
        return try {
            if (userDao.countAdmins() > 0) {
                Result.failure(IllegalStateException("An admin account is already configured"))
            } else {
                userDao.setAdmin(userId, true)
                userDao.setVerified(userId, true)
                Result.success(true)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Users & Profiles ---
    fun observeCurrentUser(userId: Long): Flow<UserEntity?> = userDao.observeUserById(userId)

    fun observeAllUsers(): Flow<List<UserEntity>> = userDao.observeAllUsers()

    fun observeNearbyPeople(
        currentUserId: Long,
        refLat: Double,
        refLon: Double
    ): Flow<List<NearbyPersonUi>> = userDao.observeAllUsers().map { users ->
        users.filter { it.id != currentUserId && !it.isSuspended }
            .map { u ->
                NearbyPersonUi(
                    user = u,
                    distanceKm = IndianCities.haversineKm(refLat, refLon, u.latitude, u.longitude)
                )
            }
            .sortedBy { it.distanceKm }
    }

    suspend fun updatePrivacy(userId: Long, isPrivate: Boolean) = userDao.updatePrivacy(userId, isPrivate)

    suspend fun updateProfile(userId: Long, fullName: String, city: String, profession: String, bio: String) {
        val existing = userDao.getUserById(userId) ?: return
        val cityObj = IndianCities.findByName(city) ?: IndianCities.all.first()
        userDao.updateUser(
            existing.copy(
                fullName = fullName.trim().ifBlank { existing.fullName },
                city = cityObj.nameEn,
                state = cityObj.state,
                latitude = cityObj.latitude,
                longitude = cityObj.longitude,
                profession = profession.trim(),
                bio = bio.trim()
            )
        )
    }

    suspend fun updateUserLocation(userId: Long, city: String, state: String, lat: Double, lon: Double) {
        userDao.updateLocation(userId, city, state, lat, lon)
    }

    suspend fun updateProfilePhoto(userId: Long, photoUri: String?) {
        userDao.updateProfilePhoto(userId, photoUri)
    }

    // --- Marketplace ---
    fun observeMarketplace(): Flow<List<MarketplaceItemEntity>> = marketplaceDao.observeItems()
    fun observeAllMarketplaceAdmin(): Flow<List<MarketplaceItemEntity>> = marketplaceDao.observeAllItemsForAdmin()
    suspend fun addMarketplaceItem(item: MarketplaceItemEntity) = marketplaceDao.insertItem(item)
    suspend fun updateMarketplaceStatus(id: Long, status: String) = marketplaceDao.updateStatus(id, status)

    // --- Property ---
    fun observeProperties(): Flow<List<PropertyEntity>> = propertyDao.observeProperties()
    fun observeAllPropertiesAdmin(): Flow<List<PropertyEntity>> = propertyDao.observeAllPropertiesForAdmin()
    suspend fun addProperty(property: PropertyEntity) = propertyDao.insertProperty(property)
    suspend fun updatePropertyStatus(id: Long, status: String) = propertyDao.updateStatus(id, status)

    // --- Jobs & Services ---
    fun observeJobs(): Flow<List<JobServiceEntity>> = jobServiceDao.observeJobs()
    fun observeAllJobsAdmin(): Flow<List<JobServiceEntity>> = jobServiceDao.observeAllJobsForAdmin()
    fun observeMyApplications(userId: Long): Flow<List<JobApplicationEntity>> = jobServiceDao.observeMyApplications(userId)
    suspend fun addJob(job: JobServiceEntity) = jobServiceDao.insertJob(job)
    suspend fun applyForJob(jobId: Long, applicantId: Long, applicantName: String, note: String) {
        jobServiceDao.insertApplication(
            JobApplicationEntity(jobId = jobId, applicantId = applicantId, applicantName = applicantName, note = note)
        )
    }
    suspend fun updateJobStatus(id: Long, status: String) = jobServiceDao.updateStatus(id, status)

    // --- News ---
    fun observeNews(): Flow<List<NewsArticleEntity>> = newsDao.observeNews()
    fun observeAllNewsAdmin(): Flow<List<NewsArticleEntity>> = newsDao.observeAllNewsForAdmin()
    suspend fun publishNews(article: NewsArticleEntity) = newsDao.insertArticle(article)
    suspend fun likeNews(id: Long) = newsDao.incrementLike(id)
    suspend fun toggleNewsBookmark(id: Long, bookmarked: Boolean) = newsDao.setBookmarked(id, bookmarked)
    suspend fun updateNewsStatus(id: Long, status: String) = newsDao.updateStatus(id, status)

    // --- Matrimony ---
    fun observeMatrimonyProfiles(): Flow<List<MatrimonyProfileEntity>> = matrimonyDao.observeProfiles()
    fun observeSentInterests(userId: Long): Flow<List<MatrimonyInterestEntity>> = matrimonyDao.observeSentInterests(userId)
    suspend fun addMatrimonyProfile(profile: MatrimonyProfileEntity) = matrimonyDao.insertProfile(profile)
    suspend fun updateMatrimonyPhotos(profileId: Long, photoUri: String?, galleryUris: String) =
        matrimonyDao.updateProfilePhotos(profileId, photoUri, galleryUris)
    suspend fun sendMatrimonyInterest(profileId: Long, fromUserId: Long, toUserId: Long) {
        matrimonyDao.insertInterest(
            MatrimonyInterestEntity(profileId = profileId, fromUserId = fromUserId, toUserId = toUserId)
        )
    }

    // --- Reels ---
    fun observeReels(): Flow<List<ReelEntity>> = reelDao.observeReels()
    fun observeAllReelsAdmin(): Flow<List<ReelEntity>> = reelDao.observeAllReelsForAdmin()
    fun observeReelComments(reelId: Long): Flow<List<ReelCommentEntity>> = reelDao.observeComments(reelId)
    suspend fun uploadReel(reel: ReelEntity) = reelDao.insertReel(reel)
    suspend fun toggleReelLike(reelId: Long) = reelDao.toggleLike(reelId)
    suspend fun addReelComment(reelId: Long, authorId: Long, authorName: String, text: String) {
        reelDao.insertComment(ReelCommentEntity(reelId = reelId, authorId = authorId, authorName = authorName, text = text))
        reelDao.incrementCommentsCount(reelId)
    }
    suspend fun updateReelStatus(id: Long, status: String) = reelDao.updateStatus(id, status)

    // --- Farmer Services & Mandi ---
    fun observeMandiRates(): Flow<List<MandiRateEntity>> = farmerDao.observeMandiRates()
    fun observeFarmerServices(): Flow<List<FarmerServiceEntity>> = farmerDao.observeFarmerServices()
    suspend fun addFarmerService(service: FarmerServiceEntity) = farmerDao.insertFarmerService(service)
    suspend fun updateMandiRate(id: Long, modalPrice: Int, trend: String) =
        farmerDao.updateMandiRate(id, modalPrice, trend, System.currentTimeMillis())

    // --- Recharge ---
    fun observeUserRecharges(userId: Long): Flow<List<RechargeHistoryEntity>> = rechargeDao.observeUserRecharges(userId)
    fun observeAllRecharges(): Flow<List<RechargeHistoryEntity>> = rechargeDao.observeAllRecharges()
    suspend fun processRecharge(record: RechargeHistoryEntity): Long = rechargeDao.insertRecharge(record)

    // --- Chat & Messaging ---
    fun observeConversations(userId: Long): Flow<List<ConversationEntity>> = chatDao.observeUserConversations(userId)
    fun observeMessages(conversationId: Long): Flow<List<ChatMessageEntity>> = chatDao.observeMessages(conversationId)

    suspend fun openOrCreateConversation(
        currentUser: UserEntity,
        otherUserId: Long,
        otherUserName: String,
        contextTag: String,
        initialGreeting: String? = null
    ): Long {
        val existing = chatDao.findConversationBetween(currentUser.id, otherUserId)
        if (existing != null) {
            if (!initialGreeting.isNullOrBlank()) {
                sendMessage(existing.id, currentUser, initialGreeting, contextTag)
            }
            return existing.id
        }
        val firstMsg = initialGreeting?.takeIf { it.isNotBlank() } ?: "Namaste! Interested in $contextTag."
        val convId = chatDao.insertConversation(
            ConversationEntity(
                participantAId = currentUser.id,
                participantBId = otherUserId,
                participantAName = currentUser.fullName,
                participantBName = otherUserName,
                contextTag = contextTag,
                lastMessage = firstMsg
            )
        )
        chatDao.insertMessage(
            ChatMessageEntity(
                conversationId = convId,
                senderId = currentUser.id,
                senderName = currentUser.fullName,
                text = firstMsg
            )
        )
        return convId
    }

    suspend fun sendMessage(conversationId: Long, sender: UserEntity, text: String, contextTag: String? = null) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val now = System.currentTimeMillis()
        chatDao.insertMessage(
            ChatMessageEntity(
                conversationId = conversationId,
                senderId = sender.id,
                senderName = sender.fullName,
                text = clean,
                createdAt = now
            )
        )
        chatDao.updateConversationPreview(conversationId, clean, now, contextTag ?: "Chat")
    }

    // --- Social Follow / Unfollow ---
    fun observeAllFollows(): Flow<List<UserFollowEntity>> = followDao.observeAllFollows()

    suspend fun toggleFollow(followerId: Long, targetUserId: Long): Boolean {
        if (followerId == targetUserId) return false
        return if (followDao.isFollowing(followerId, targetUserId)) {
            followDao.deleteFollow(followerId, targetUserId)
            false
        } else {
            followDao.insertFollow(UserFollowEntity(followerId = followerId, followingId = targetUserId))
            val actor = userDao.getUserById(followerId)
            val actorName = actor?.fullName ?: "Member"
            notificationDao.insertNotification(
                NotificationEntity(
                    userId = targetUserId,
                    actorId = followerId,
                    actorName = actorName,
                    type = "NEW_FOLLOWER",
                    referenceId = followerId,
                    messageEn = "$actorName started following you",
                    messageHi = "$actorName ने आपको फ़ॉलो करना शुरू किया"
                )
            )
            true
        }
    }

    // --- Facebook-style Friends & Requests ---
    fun observeAllFriendRelations(): Flow<List<FriendRequestEntity>> = friendDao.observeAllFriendRelations()

    suspend fun sendFriendRequest(senderId: Long, receiverId: Long): String {
        if (senderId == receiverId) return "NONE"
        val existing = friendDao.findRelationBetween(senderId, receiverId)
        val sender = userDao.getUserById(senderId)
        val senderName = sender?.fullName ?: "Member"
        return when {
            existing == null -> {
                friendDao.insertRelation(
                    FriendRequestEntity(senderId = senderId, receiverId = receiverId, status = "PENDING")
                )
                notificationDao.insertNotification(
                    NotificationEntity(
                        userId = receiverId,
                        actorId = senderId,
                        actorName = senderName,
                        type = "FRIEND_REQUEST",
                        referenceId = senderId,
                        messageEn = "$senderName sent you a friend request",
                        messageHi = "$senderName ने आपको मित्र अनुरोध भेजा है"
                    )
                )
                "SENT"
            }
            existing.status == "PENDING" && existing.receiverId == senderId -> {
                friendDao.updateStatus(existing.id, "ACCEPTED")
                notificationDao.insertNotification(
                    NotificationEntity(
                        userId = receiverId,
                        actorId = senderId,
                        actorName = senderName,
                        type = "FRIEND_ACCEPTED",
                        referenceId = senderId,
                        messageEn = "$senderName accepted your friend request",
                        messageHi = "$senderName ने आपका मित्र अनुरोध स्वीकार कर लिया"
                    )
                )
                "ACCEPTED"
            }
            else -> existing.status
        }
    }

    suspend fun acceptFriendRequest(currentUserId: Long, senderUserId: Long): Boolean {
        val existing = friendDao.findRelationBetween(currentUserId, senderUserId) ?: return false
        if (existing.status == "PENDING" && existing.receiverId == currentUserId) {
            friendDao.updateStatus(existing.id, "ACCEPTED")
            val acceptor = userDao.getUserById(currentUserId)
            val acceptorName = acceptor?.fullName ?: "Member"
            notificationDao.insertNotification(
                NotificationEntity(
                    userId = senderUserId,
                    actorId = currentUserId,
                    actorName = acceptorName,
                    type = "FRIEND_ACCEPTED",
                    referenceId = currentUserId,
                    messageEn = "$acceptorName accepted your friend request",
                    messageHi = "$acceptorName ने आपका मित्र अनुरोध स्वीकार कर लिया"
                )
            )
            return true
        }
        return false
    }

    suspend fun removeOrDeclineFriend(userId: Long, otherUserId: Long): Boolean {
        val existing = friendDao.findRelationBetween(userId, otherUserId) ?: return false
        friendDao.deleteRelationById(existing.id)
        return true
    }

    // --- Notifications ---
    fun observeNotifications(userId: Long): Flow<List<NotificationEntity>> =
        notificationDao.observeNotificationsForUser(userId)

    fun observeUnreadNotificationCount(userId: Long): Flow<Int> =
        notificationDao.observeUnreadCount(userId)

    suspend fun markNotificationRead(notificationId: Long) =
        notificationDao.markAsRead(notificationId)

    suspend fun markAllNotificationsRead(userId: Long) =
        notificationDao.markAllAsRead(userId)

    // --- Community Social Posts (Create, Edit, Delete, Like, Comment) ---
    fun observeSocialPosts(): Flow<List<SocialPostEntity>> = socialPostDao.observeAllPosts()

    fun observeUserLikedPostIds(userId: Long): Flow<Set<Long>> =
        socialPostDao.observeLikesByUser(userId).map { list -> list.map { it.postId }.toSet() }

    fun observePostComments(postId: Long): Flow<List<SocialPostCommentEntity>> =
        socialPostDao.observeCommentsForPost(postId)

    suspend fun createSocialPost(post: SocialPostEntity): Long = socialPostDao.insertPost(post)

    suspend fun updateSocialPost(
        postId: Long,
        requesterId: Long,
        caption: String,
        photoUri: String?,
        galleryUris: String
    ): Boolean {
        val existing = socialPostDao.getPostById(postId) ?: return false
        if (existing.authorId != requesterId) return false
        socialPostDao.updatePost(postId, caption.trim(), photoUri, galleryUris, System.currentTimeMillis())
        return true
    }

    suspend fun deleteSocialPost(postId: Long, requesterId: Long): Boolean {
        val existing = socialPostDao.getPostById(postId) ?: return false
        val requester = userDao.getUserById(requesterId)
        if (existing.authorId != requesterId && requester?.isAdmin != true) return false
        socialPostDao.deleteLikesForPost(postId)
        socialPostDao.deleteCommentsForPost(postId)
        socialPostDao.deletePostById(postId)
        return true
    }

    suspend fun toggleSocialPostLike(postId: Long, userId: Long): Boolean {
        val post = socialPostDao.getPostById(postId) ?: return false
        val alreadyLiked = socialPostDao.hasUserLiked(postId, userId)
        return if (alreadyLiked) {
            socialPostDao.deleteLike(postId, userId)
            socialPostDao.syncLikesCount(postId)
            false
        } else {
            socialPostDao.insertLike(SocialPostLikeEntity(postId = postId, userId = userId))
            socialPostDao.syncLikesCount(postId)
            if (post.authorId != userId) {
                val actor = userDao.getUserById(userId)
                val actorName = actor?.fullName ?: "Member"
                notificationDao.insertNotification(
                    NotificationEntity(
                        userId = post.authorId,
                        actorId = userId,
                        actorName = actorName,
                        type = "POST_LIKE",
                        referenceId = postId,
                        messageEn = "$actorName liked your post",
                        messageHi = "$actorName ने आपकी पोस्ट को पसंद किया"
                    )
                )
            }
            true
        }
    }

    suspend fun addSocialPostComment(postId: Long, authorId: Long, authorName: String, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val post = socialPostDao.getPostById(postId) ?: return
        socialPostDao.insertComment(
            SocialPostCommentEntity(
                postId = postId,
                authorId = authorId,
                authorName = authorName,
                text = clean
            )
        )
        socialPostDao.syncCommentsCount(postId)
        if (post.authorId != authorId) {
            notificationDao.insertNotification(
                NotificationEntity(
                    userId = post.authorId,
                    actorId = authorId,
                    actorName = authorName,
                    type = "POST_COMMENT",
                    referenceId = postId,
                    messageEn = "$authorName commented on your post: \"$clean\"",
                    messageHi = "$authorName ने आपकी पोस्ट पर टिप्पणी की: \"$clean\""
                )
            )
        }
    }

    // --- Admin Actions (enforces caller isAdmin) ---
    suspend fun adminToggleUserVerified(adminId: Long, targetUserId: Long, verified: Boolean) {
        val admin = userDao.getUserById(adminId) ?: return
        if (!admin.isAdmin) return
        userDao.setVerified(targetUserId, verified)
    }

    suspend fun adminToggleUserSuspended(adminId: Long, targetUserId: Long, suspended: Boolean) {
        val admin = userDao.getUserById(adminId) ?: return
        if (!admin.isAdmin || adminId == targetUserId) return
        userDao.setSuspended(targetUserId, suspended)
    }
}
