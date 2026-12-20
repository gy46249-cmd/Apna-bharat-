package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.*
import com.example.data.repository.ApnaBharatExtendedRepository
import com.example.data.repository.ApnaBharatRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ApnaBharatV6UpgradeTest {

    private var db: ApnaBharatDatabase? = null

    @After
    fun tearDown() {
        db?.close()
        db = null
    }

    private fun createRepos(): Pair<ApnaBharatRepository, ApnaBharatExtendedRepository> {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, ApnaBharatDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        db = database
        return ApnaBharatRepository(database) to ApnaBharatExtendedRepository(database)
    }

    @Test
    fun `migration 5 to 6 preserves existing v5 user data and creates v6 columns and tables`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "v5_migration_test.db"
        context.deleteDatabase(dbName)

        // Create a minimal v5 schema directly with SQLite
        val rawDb = context.openOrCreateDatabase(dbName, Context.MODE_PRIVATE, null)
        rawDb.execSQL(
            """
            CREATE TABLE users (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                fullName TEXT NOT NULL,
                phoneOrEmail TEXT NOT NULL,
                passwordHash TEXT NOT NULL,
                city TEXT NOT NULL,
                state TEXT NOT NULL,
                profession TEXT NOT NULL,
                bio TEXT NOT NULL,
                isPrivateProfile INTEGER NOT NULL,
                isVerified INTEGER NOT NULL,
                isAdmin INTEGER NOT NULL,
                isSuspended INTEGER NOT NULL,
                latitude REAL NOT NULL,
                longitude REAL NOT NULL,
                profilePhotoUri TEXT,
                createdAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        rawDb.execSQL(
            """
            CREATE TABLE properties (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                ownerId INTEGER NOT NULL,
                ownerName TEXT NOT NULL,
                title TEXT NOT NULL,
                titleHi TEXT NOT NULL,
                listingType TEXT NOT NULL,
                propertyType TEXT NOT NULL,
                priceLabel TEXT NOT NULL,
                bhk INTEGER NOT NULL,
                areaSqFt INTEGER NOT NULL,
                city TEXT NOT NULL,
                state TEXT NOT NULL,
                description TEXT NOT NULL,
                isReraVerified INTEGER NOT NULL,
                status TEXT NOT NULL,
                createdAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        rawDb.execSQL(
            """
            CREATE TABLE job_applications (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                jobId INTEGER NOT NULL,
                applicantId INTEGER NOT NULL,
                applicantName TEXT NOT NULL,
                note TEXT NOT NULL,
                status TEXT NOT NULL,
                appliedAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        rawDb.execSQL(
            """
            CREATE TABLE news_articles (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                authorId INTEGER NOT NULL,
                authorName TEXT NOT NULL,
                titleEn TEXT NOT NULL,
                titleHi TEXT NOT NULL,
                summaryEn TEXT NOT NULL,
                summaryHi TEXT NOT NULL,
                category TEXT NOT NULL,
                region TEXT NOT NULL,
                likesCount INTEGER NOT NULL,
                isBookmarked INTEGER NOT NULL,
                status TEXT NOT NULL,
                publishedAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        rawDb.execSQL(
            """
            CREATE TABLE matrimony_profiles (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                userId INTEGER NOT NULL,
                fullName TEXT NOT NULL,
                gender TEXT NOT NULL,
                age INTEGER NOT NULL,
                height TEXT NOT NULL,
                education TEXT NOT NULL,
                occupation TEXT NOT NULL,
                city TEXT NOT NULL,
                state TEXT NOT NULL,
                community TEXT NOT NULL,
                aboutEn TEXT NOT NULL,
                aboutHi TEXT NOT NULL,
                photoUri TEXT,
                galleryUris TEXT NOT NULL,
                isVerified INTEGER NOT NULL,
                status TEXT NOT NULL,
                createdAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        rawDb.execSQL(
            """
            CREATE TABLE chat_messages (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                conversationId INTEGER NOT NULL,
                senderId INTEGER NOT NULL,
                senderName TEXT NOT NULL,
                text TEXT NOT NULL,
                createdAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        rawDb.execSQL(
            "INSERT INTO users (fullName, phoneOrEmail, passwordHash, city, state, profession, bio, isPrivateProfile, isVerified, isAdmin, isSuspended, latitude, longitude, createdAt) " +
                "VALUES ('Govind Yadav', '9999900001', 'hash', 'Bhopal', 'Madhya Pradesh', 'Trader', 'Hello', 0, 0, 0, 0, 23.2599, 77.4126, 1000)"
        )
        rawDb.version = 5
        rawDb.close()

        val config = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(dbName)
            .callback(object : SupportSQLiteOpenHelper.Callback(6) {
                override fun onCreate(db: SupportSQLiteDatabase) {}
                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {
                    if (oldVersion == 5 && newVersion == 6) {
                        ApnaBharatDatabase.MIGRATION_5_6.migrate(db)
                    }
                }
            })
            .build()
        val migratedDb = FrameworkSQLiteOpenHelperFactory().create(config).writableDatabase

        // Existing user row preserved with default hideExactLocation = 0
        migratedDb.query("SELECT fullName, hideExactLocation FROM users WHERE phoneOrEmail = '9999900001'").use { cursor ->
            assertTrue("Expected migrated v5 user row", cursor.moveToFirst())
            assertEquals("Govind Yadav", cursor.getString(0))
            assertEquals(0, cursor.getInt(1))
        }

        // Verify v6 tables exist
        val expectedTables = listOf(
            "reports", "blocked_users", "wishlist_items", "cart_items",
            "product_reviews", "marketplace_orders", "news_comments",
            "saved_reels", "referral_records", "affiliate_links",
            "withdrawal_requests", "app_settings"
        )
        expectedTables.forEach { table ->
            migratedDb.query("SELECT name FROM sqlite_master WHERE type='table' AND name='$table'").use { c ->
                assertTrue("Expected table $table to exist after MIGRATION_5_6", c.moveToFirst())
            }
        }
        migratedDb.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun `recharge default status is PROVIDER_REQUIRED and never claims fake success`() {
        val entry = RechargeHistoryEntity(
            userId = 1L,
            mobileNumber = "9876543210",
            operator = "Jio",
            circle = "MP",
            planName = "Reference Plan",
            amountInr = 299,
            validity = "28 Days"
        )
        assertEquals("PROVIDER_REQUIRED", entry.status)
    }

    @Test
    fun `extended commerce safety jobs matrimony growth and admin rbac flows work`() = runTest {
        val (repo, ext) = createRepos()

        val admin = repo.registerUser("Admin User", "9000000001", "Pass@123", "Bhopal", "Admin", false, claimAdmin = true).getOrThrow()
        val buyer = repo.registerUser("Buyer User", "9000000002", "Pass@123", "Indore", "Shopper", false, claimAdmin = false).getOrThrow()
        assertTrue(admin.isAdmin)
        assertFalse(buyer.isAdmin)

        // Privacy location flag + deletion later
        ext.updateHideExactLocation(buyer.id, true)
        assertTrue(repo.observeCurrentUser(buyer.id).first()!!.hideExactLocation)

        // Marketplace edit RBAC + wishlist + cart + review + COD order request
        val itemId = repo.addMarketplaceItem(
            MarketplaceItemEntity(
                sellerId = admin.id,
                sellerName = admin.fullName,
                title = "Organic Honey",
                titleHi = "जैविक शहद",
                description = "Pure forest honey",
                descriptionHi = "शुद्ध शहद",
                priceInr = 450,
                category = "Home",
                condition = "New",
                city = "Bhopal",
                state = "Madhya Pradesh"
            )
        )
        val item = repo.observeMarketplace().first().first { it.id == itemId }
        assertFalse(ext.updateMarketplaceItem(item.copy(priceInr = 100), requesterId = buyer.id))
        assertTrue(ext.updateMarketplaceItem(item.copy(priceInr = 499), requesterId = admin.id))

        ext.toggleWishlist(buyer.id, itemId, currentlySaved = false)
        assertTrue(itemId in ext.observeWishlistIds(buyer.id).first())
        ext.addToCart(buyer.id, itemId, quantity = 2)
        assertEquals(1, ext.observeCart(buyer.id).first().size)
        ext.addProductReview(itemId, admin.id, buyer.id, buyer.fullName, rating = 5, comment = "Great quality")
        assertEquals(5, ext.observeAllProductReviews().first().first().rating)

        val orderId = ext.placeOrderRequest(buyer, item, 2, "COD", "Indore Main Road")
        assertEquals("REQUESTED", ext.observeOrdersForUser(buyer.id).first().first { it.id == orderId }.status)
        ext.updateOrderStatus(orderId, "ACCEPTED")
        assertEquals("ACCEPTED", ext.observeOrdersForUser(buyer.id).first().first { it.id == orderId }.status)

        // Job application with resume + status update
        val jobId = repo.addJob(
            JobServiceEntity(
                posterId = admin.id,
                posterName = admin.fullName,
                title = "Android Intern",
                titleHi = "एंड्रॉइड इंटर्न",
                companyOrService = "Bharat Tech",
                kind = "JOB",
                category = "Tech",
                salaryOrRate = "15000/mo",
                city = "Bhopal",
                state = "Madhya Pradesh",
                description = "Compose work",
                isHomeOrRemote = true
            )
        )
        ext.applyForJobWithResume(jobId, buyer.id, buyer.fullName, "Interested", "content://resume/cv.pdf", "cv.pdf")
        val app = ext.observeAllJobApplications().first().first()
        assertEquals("cv.pdf", app.resumeName)
        ext.updateJobApplicationStatus(app.id, "SHORTLISTED")
        assertEquals("SHORTLISTED", ext.observeAllJobApplications().first().first().status)

        // Matrimony incoming interest accept -> mutual match notification
        val profileId = repo.addMatrimonyProfile(
            MatrimonyProfileEntity(
                userId = admin.id,
                fullName = admin.fullName,
                gender = "GROOM",
                age = 28,
                height = "5'9\"",
                education = "B.Tech",
                occupation = "Engineer",
                city = "Bhopal",
                state = "Madhya Pradesh",
                community = "Hindi",
                aboutEn = "Simple family",
                aboutHi = "साधारण परिवार"
            )
        )
        repo.sendMatrimonyInterest(profileId, buyer.id, admin.id)
        val received = ext.observeReceivedInterests(admin.id).first().first()
        ext.respondToMatrimonyInterest(received.id, admin.id, buyer.id, "ACCEPTED")
        assertEquals("ACCEPTED", ext.observeReceivedInterests(admin.id).first().first().status)
        assertTrue(repo.observeNotifications(buyer.id).first().any { it.type == "MATRIMONY_MATCH" })

        // News comment & saved reel
        val newsId = repo.publishNews(
            NewsArticleEntity(
                authorId = buyer.id,
                authorName = buyer.fullName,
                titleEn = "Local Update",
                titleHi = "स्थानीय समाचार",
                summaryEn = "Summary",
                summaryHi = "सारांश",
                category = "Business",
                region = "Madhya Pradesh",
                status = "PENDING"
            )
        )
        ext.addNewsComment(newsId, buyer.id, buyer.fullName, "Helpful!")
        assertEquals(1, ext.observeNewsComments(newsId).first().size)
        val reelId = repo.uploadReel(
            ReelEntity(creatorId = admin.id, creatorName = admin.fullName, creatorCity = "Bhopal", titleEn = "Craft", titleHi = "कला", category = "Craft", videoUri = null, accentHex = 0xFFD95603)
        )
        ext.toggleSaveReel(buyer.id, reelId, currentlySaved = false)
        assertTrue(reelId in ext.observeSavedReelIds(buyer.id).first())

        // Safety report + block + Admin RBAC guard
        val reportId = ext.submitReport(buyer.id, "MARKETPLACE", itemId, "Organic Honey", "Spam")
        ext.adminResolveReport(buyer.id, reportId, "RESOLVED") // non-admin must be blocked
        assertEquals("OPEN", ext.observeAllReports().first().first { it.id == reportId }.status)
        ext.adminResolveReport(admin.id, reportId, "RESOLVED")
        assertEquals("RESOLVED", ext.observeAllReports().first().first { it.id == reportId }.status)

        assertTrue(ext.toggleBlockUser(buyer.id, admin.id))
        assertTrue(admin.id in ext.observeBlockedUserIds(buyer.id).first())
        assertFalse(ext.toggleBlockUser(buyer.id, admin.id))
        assertFalse(admin.id in ext.observeBlockedUserIds(buyer.id).first())

        // Growth module: Referral, Affiliate click, Withdrawal REQUIRES_PROVIDER
        ext.recordReferral(buyer.id, "APNA-1002", "Rohan")
        assertEquals(1, ext.observeReferralsForUser(buyer.id).first().size)
        ext.addAffiliateLink(buyer.id, "Diwali Offer", "https://example.org", "APNA-1002")
        val linkId = ext.observeAffiliateLinksForUser(buyer.id).first().first().id
        ext.trackAffiliateClick(linkId)
        assertEquals(1, ext.observeAffiliateLinksForUser(buyer.id).first().first().clicksCount)
        ext.submitWithdrawalRequest(buyer, 500, "UPI", "buyer@upi")
        assertEquals("REQUIRES_PROVIDER", ext.observeWithdrawalsForUser(buyer.id).first().first().status)

        // Admin settings RBAC
        ext.adminSetAppSetting(buyer.id, "maintenance_mode", "true")
        assertTrue(ext.observeAppSettings().first().isEmpty())
        ext.adminSetAppSetting(admin.id, "maintenance_mode", "true")
        assertEquals("true", ext.observeAppSettings().first().first { it.settingKey == "maintenance_mode" }.settingValue)

        // Account deletion
        ext.deleteUserAccount(buyer.id)
        assertNull(repo.observeCurrentUser(buyer.id).first())
    }
}
