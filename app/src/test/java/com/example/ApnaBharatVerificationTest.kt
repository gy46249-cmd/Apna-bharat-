package com.example

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.*
import com.example.data.location.IndianCities
import com.example.data.location.LocationFilter
import com.example.data.repository.ApnaBharatRepository
import com.example.ui.i18n.StringsEn
import com.example.ui.i18n.StringsHi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ApnaBharatVerificationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private var inMemoryDb: ApnaBharatDatabase? = null

    @After
    fun tearDown() {
        inMemoryDb?.close()
        inMemoryDb = null
    }

    private fun createTestRepo(): ApnaBharatRepository {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, ApnaBharatDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        inMemoryDb = db
        return ApnaBharatRepository(db)
    }

    @Test
    fun `manifest declares coarse location and avoids broad storage permissions`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val pkgInfo = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_PERMISSIONS
        )
        val permissions = pkgInfo.requestedPermissions?.toList().orEmpty()
        assertTrue(permissions.contains(Manifest.permission.ACCESS_COARSE_LOCATION))
        assertFalse(permissions.contains(Manifest.permission.READ_EXTERNAL_STORAGE))
        assertFalse(permissions.contains(Manifest.permission.READ_MEDIA_IMAGES))
        assertFalse(permissions.contains(Manifest.permission.READ_MEDIA_VIDEO))
    }

    @Test
    fun `bilingual hindi and english strings and indian cities are complete`() {
        assertEquals("Apna Bharat", StringsEn.appTitle)
        assertEquals("अपना भारत", StringsHi.appTitle)
        assertNotEquals(StringsEn.marketplace, StringsHi.marketplace)
        assertNotEquals(StringsEn.mobileRecharge, StringsHi.mobileRecharge)
        assertTrue(IndianCities.all.size >= 15)

        val delhiToMumbai = IndianCities.haversineKm(28.6139, 77.2090, 19.0760, 72.8777)
        assertTrue("Expected ~1140km between Delhi and Mumbai, got $delhiToMumbai", delhiToMumbai in 1100.0..1200.0)
    }

    @Test
    fun `room database seeding auth pbkdf2 and all 12 modules work end to end`() = runTest {
        val repo = createTestRepo()
        repo.ensureSeedData()

        // Verify seed data across modules
        assertTrue(repo.observeMarketplace().first().size >= 4)
        assertTrue(repo.observeProperties().first().size >= 3)
        assertTrue(repo.observeJobs().first().size >= 3)
        assertTrue(repo.observeNews().first().size >= 3)
        assertTrue(repo.observeMatrimonyProfiles().first().size >= 3)
        assertTrue(repo.observeReels().first().size >= 3)
        assertTrue(repo.observeMandiRates().first().size >= 4)
        assertTrue(repo.observeFarmerServices().first().size >= 2)
        assertFalse(repo.hasAnyAdmin())

        // Verify registration with PBKDF2 hashing and first-run admin claim
        val regResult = repo.registerUser(
            fullName = "Pawan Yadav",
            phoneOrEmail = "9876543210",
            password = "StrongPass@123",
            city = "Jaipur",
            profession = "Founder",
            isPrivate = false,
            claimAdmin = true
        )
        assertTrue(regResult.isSuccess)
        val pawan = regResult.getOrThrow()
        assertTrue(pawan.isAdmin)
        assertTrue(pawan.isVerified)
        assertNotEquals("StrongPass@123", pawan.passwordHash)
        assertTrue(repo.hasAnyAdmin())

        // Verify login succeeds with correct password and fails with wrong password
        assertTrue(repo.login("9876543210", "StrongPass@123").isSuccess)
        assertTrue(repo.login("9876543210", "WrongPass").isFailure)

        // Verify duplicate registration is rejected
        assertTrue(
            repo.registerUser("Other", "9876543210", "Secret123", "Delhi NCR", "Dev", false, true).isFailure
        )

        // Verify Public/Private profile toggle
        repo.updatePrivacy(pawan.id, true)
        assertTrue(repo.observeCurrentUser(pawan.id).first()!!.isPrivateProfile)

        // Verify Nearby People distance calculation
        val nearby = repo.observeNearbyPeople(pawan.id, 26.9124, 75.7873).first()
        assertTrue(nearby.isNotEmpty())
        assertTrue(nearby.first().distanceKm <= nearby.last().distanceKm)

        // Verify Marketplace, Property, Jobs, News, Matrimony, Reels, Farmer, Recharge, Chat, Admin
        val itemId = repo.addMarketplaceItem(
            MarketplaceItemEntity(
                sellerId = pawan.id,
                sellerName = pawan.fullName,
                title = "Brass Diya Set",
                titleHi = "पीतल का दीया सेट",
                description = "Moradabad handcrafted brass set",
                descriptionHi = "मुरादाबाद हस्तनिर्मित पीतल सेट",
                priceInr = 1200,
                category = "Handicrafts",
                condition = "New",
                city = "Jaipur",
                state = "Rajasthan"
            )
        )
        assertTrue(itemId > 0)

        repo.addProperty(
            PropertyEntity(
                ownerId = pawan.id,
                ownerName = pawan.fullName,
                title = "2 BHK Flat",
                titleHi = "2 BHK फ्लैट",
                listingType = "RENT",
                propertyType = "APARTMENT",
                priceLabel = "₹18,000/mo",
                bhk = 2,
                areaSqFt = 950,
                city = "Jaipur",
                state = "Rajasthan",
                description = "Near metro"
            )
        )

        val jobId = repo.addJob(
            JobServiceEntity(
                posterId = pawan.id,
                posterName = pawan.fullName,
                title = "Store Manager",
                titleHi = "स्टोर मैनेजर",
                companyOrService = "Apna Mart",
                kind = "JOB",
                category = "Retail",
                salaryOrRate = "₹25,000/mo",
                city = "Jaipur",
                state = "Rajasthan",
                description = "Manage daily orders"
            )
        )
        repo.applyForJob(jobId, pawan.id, pawan.fullName, "5 years retail experience")
        assertEquals(1, repo.observeMyApplications(pawan.id).first().size)

        val reelId = repo.uploadReel(
            ReelEntity(
                creatorId = pawan.id,
                creatorName = pawan.fullName,
                creatorCity = "Jaipur",
                titleEn = "Jaipur Pottery",
                titleHi = "जयपुर पॉटरी",
                category = "Craft",
                videoUri = "content://media/external/video/media/99"
            )
        )
        repo.toggleReelLike(reelId)
        repo.addReelComment(reelId, pawan.id, pawan.fullName, "Bahut sundar!")
        assertEquals(1, repo.observeReelComments(reelId).first().size)

        repo.processRecharge(
            RechargeHistoryEntity(
                userId = pawan.id,
                mobileNumber = "9876543210",
                operator = "Jio",
                circle = "Rajasthan",
                planName = "Unlimited 5G",
                amountInr = 349,
                validity = "28 Days"
            )
        )
        assertEquals(1, repo.observeUserRecharges(pawan.id).first().size)

        // Chat
        val seller = nearby.first().user
        val convId = repo.openOrCreateConversation(pawan, seller.id, seller.fullName, "Marketplace", "Namaste ji")
        repo.sendMessage(convId, pawan, "Is this available?")
        assertEquals(2, repo.observeMessages(convId).first().size)

        // Admin moderation & Mandi update
        val rateId = repo.observeMandiRates().first().first().id
        repo.updateMandiRate(rateId, 2850, "UP")
        assertEquals(2850, repo.observeMandiRates().first().first { it.id == rateId }.modalPrice)
        repo.updateMarketplaceStatus(itemId, "REMOVED")
        assertFalse(repo.observeMarketplace().first().any { it.id == itemId })
    }

    private fun ensureSignedOut() {
        composeRule.waitForIdle()
        // Wait for DataStore authState to finish AuthUiState.Loading before checking signed-in vs signed-out UI
        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodesWithTag("nav_profile").fetchSemanticsNodes().isNotEmpty() ||
                composeRule.onAllNodesWithTag("auth_name_input").fetchSemanticsNodes().isNotEmpty()
        }
        if (composeRule.onAllNodesWithTag("nav_profile").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithTag("nav_profile").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("profile_signout_button").performScrollTo().performClick()
            composeRule.waitUntil(timeoutMillis = 10_000) {
                composeRule.onAllNodesWithTag("auth_name_input").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.waitForIdle()
        }
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("language_toggle_button", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty() ||
                composeRule.onAllNodesWithTag("language_toggle_button")
                    .fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun clickLanguageToggle() {
        val merged = composeRule.onAllNodesWithTag("language_toggle_button").fetchSemanticsNodes()
        if (merged.isNotEmpty()) {
            composeRule.onNodeWithTag("language_toggle_button").performClick()
        } else {
            composeRule.onNodeWithTag("language_toggle_button", useUnmergedTree = true).performClick()
        }
    }

    @Test
    fun `ui register language toggle and full navigation across all tabs works without crash`() {
        ensureSignedOut()

        // Toggle language EN -> HI -> EN on Auth screen
        val startedEnglish = composeRule.onAllNodesWithText("Apna Bharat").fetchSemanticsNodes().isNotEmpty()
        clickLanguageToggle()
        val firstExpected = if (startedEnglish) "अपना भारत" else "Apna Bharat"
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText(firstExpected).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText(firstExpected).assertIsDisplayed()

        clickLanguageToggle()
        val secondExpected = if (startedEnglish) "Apna Bharat" else "अपना भारत"
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText(secondExpected).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText(secondExpected).assertIsDisplayed()

        // Ensure English before asserting English labels below
        if (!startedEnglish) {
            clickLanguageToggle()
            composeRule.waitUntil(timeoutMillis = 10_000) {
                composeRule.onAllNodesWithText("Apna Bharat").fetchSemanticsNodes().isNotEmpty()
            }
        }

        // Register a new user with Admin claim (wait for initial DB seed check so switch appears)
        composeRule.onNodeWithTag("auth_name_input").performScrollTo().performTextInput("Test Bharat User")
        composeRule.onNodeWithTag("auth_identifier_input").performScrollTo().performTextInput("9988776655")
        composeRule.onNodeWithTag("auth_password_input").performScrollTo().performTextInput("Bharat@2026")
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("auth_claim_admin_switch").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("auth_claim_admin_switch").performScrollTo().performClick()
        composeRule.onNodeWithTag("auth_submit_button").performScrollTo().performClick()

        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodesWithTag("nav_bazaar").fetchSemanticsNodes().isNotEmpty()
        }

        // Navigate Bazaar and switch through sections
        composeRule.onNodeWithTag("nav_bazaar").performClick()
        composeRule.waitForIdle()
        listOf("property", "jobs", "farmer", "news", "matrimony", "nearby", "recharge", "marketplace").forEach { sec ->
            composeRule.onNodeWithTag("bazaar_tab_$sec").performScrollTo().performClick()
            composeRule.waitForIdle()
        }

        // Navigate Reels
        composeRule.onNodeWithTag("nav_reels").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("reels_upload_button").assertIsDisplayed()

        // Navigate Chat
        composeRule.onNodeWithTag("nav_chat").performClick()
        composeRule.waitForIdle()

        // Navigate Profile and open Admin Dashboard
        composeRule.onNodeWithTag("nav_profile").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("profile_open_admin_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Admin Panel").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").performClick()
        composeRule.waitForIdle()

        // Open Location Picker dialog, verify cascading State -> District -> City flow
        composeRule.onNodeWithTag("city_selector_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("location_picker_dialog").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("location_search_input").performTextInput("लखनऊ")
        composeRule.waitForIdle()
        composeRule.onAllNodesWithText("लखनऊ", substring = true).onFirst().performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun `pan india state district and city catalog search and filtering work correctly`() {
        assertTrue(IndianCities.states.size >= 20)
        val upDistricts = IndianCities.districtsForState("Uttar Pradesh")
        assertTrue(upDistricts.any { it.nameEn == "Lucknow" })
        assertTrue(upDistricts.any { it.nameEn == "Varanasi" })

        val lucknowCities = IndianCities.citiesForDistrict("Uttar Pradesh", "Lucknow")
        assertTrue(lucknowCities.any { it.nameEn == "Lucknow" })
        assertTrue(lucknowCities.any { it.nameEn == "Gomti Nagar" })

        // Bilingual search across Hindi and English
        val jaipurSearch = IndianCities.search("जयपुर")
        assertTrue(jaipurSearch.cities.any { it.nameEn == "Jaipur" && it.districtEn == "Jaipur" && it.state == "Rajasthan" })

        // Whole state filter matches all cities in Uttar Pradesh
        val upFilter = LocationFilter(state = "Uttar Pradesh", district = IndianCities.ALL, city = IndianCities.ALL)
        assertTrue(IndianCities.matchesLocation("Lucknow", "Uttar Pradesh", upFilter))
        assertTrue(IndianCities.matchesLocation("Varanasi", "Uttar Pradesh", upFilter))
        assertFalse(IndianCities.matchesLocation("Jaipur", "Rajasthan", upFilter))

        // District filter matches cities in that district only
        val lkoDistFilter = LocationFilter(state = "Uttar Pradesh", district = "Lucknow", city = IndianCities.ALL)
        assertTrue(IndianCities.matchesLocation("Gomti Nagar", "Uttar Pradesh", lkoDistFilter))
        assertFalse(IndianCities.matchesLocation("Varanasi", "Uttar Pradesh", lkoDistFilter))
    }

    @Test
    fun `two account friend follow notifications posts photos chat and persistence across restart work end to end`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbFile = java.io.File(context.cacheDir, "persist_test_${System.currentTimeMillis()}.db")
        dbFile.delete()

        val db1 = Room.databaseBuilder(context, ApnaBharatDatabase::class.java, dbFile.absolutePath)
            .addMigrations(
                ApnaBharatDatabase.MIGRATION_1_2,
                ApnaBharatDatabase.MIGRATION_2_3,
                ApnaBharatDatabase.MIGRATION_3_4,
                ApnaBharatDatabase.MIGRATION_4_5
            )
            .allowMainThreadQueries()
            .build()
        val repo1 = ApnaBharatRepository(db1)

        // Register two accounts
        val aarav = repo1.registerUser("Aarav Sharma", "9111111111", "Pass@123", "Jaipur", "Engineer", false, false).getOrThrow()
        val meera = repo1.registerUser("Meera Nair", "9222222222", "Pass@123", "Kochi", "Designer", false, false).getOrThrow()

        // 1. Profile photo upload + privacy toggle
        val profilePhoto = "file://${context.filesDir.absolutePath}/profile_photos/aarav.jpg"
        repo1.updateProfilePhoto(aarav.id, profilePhoto)
        assertEquals(profilePhoto, repo1.observeCurrentUser(aarav.id).first()?.profilePhotoUri)

        // 2. Friend System: Send -> Duplicate check -> Cancel -> Resend -> Accept -> Notification -> Unfriend
        assertEquals("SENT", repo1.sendFriendRequest(aarav.id, meera.id))
        assertEquals("PENDING", repo1.sendFriendRequest(aarav.id, meera.id)) // duplicate prevented
        val meeraNotifsAfterReq = repo1.observeNotifications(meera.id).first()
        assertEquals(1, meeraNotifsAfterReq.count { it.type == "FRIEND_REQUEST" && !it.isRead })
        assertEquals(1, repo1.observeUnreadNotificationCount(meera.id).first())

        // Cancel pending request
        assertTrue(repo1.removeOrDeclineFriend(aarav.id, meera.id))
        assertEquals(0, repo1.observeAllFriendRelations().first().size)

        // Resend & Accept by Meera
        assertEquals("SENT", repo1.sendFriendRequest(aarav.id, meera.id))
        assertTrue(repo1.acceptFriendRequest(meera.id, aarav.id))
        val relAfterAccept = repo1.observeAllFriendRelations().first().single()
        assertEquals("ACCEPTED", relAfterAccept.status)
        val aaravAcceptNotifs = repo1.observeNotifications(aarav.id).first()
        assertTrue(aaravAcceptNotifs.any { it.type == "FRIEND_ACCEPTED" && it.actorId == meera.id })

        // Unfriend and verify mutual simultaneous auto-accept
        assertTrue(repo1.removeOrDeclineFriend(aarav.id, meera.id))
        assertEquals("SENT", repo1.sendFriendRequest(aarav.id, meera.id))
        assertEquals("ACCEPTED", repo1.sendFriendRequest(meera.id, aarav.id))

        // 3. Follow System + duplicate prevention + unread NEW_FOLLOWER notification
        assertTrue(repo1.toggleFollow(aarav.id, meera.id))
        assertEquals(1, repo1.observeAllFollows().first().count { it.followingId == meera.id })
        assertTrue(repo1.observeNotifications(meera.id).first().any { it.type == "NEW_FOLLOWER" && it.actorId == aarav.id })
        // Toggle off -> unfollows cleanly
        assertFalse(repo1.toggleFollow(aarav.id, meera.id))
        assertEquals(0, repo1.observeAllFollows().first().count { it.followingId == meera.id })
        // Re-follow so it persists across restart
        assertTrue(repo1.toggleFollow(aarav.id, meera.id))

        // 4. Mark notification read / mark all read
        val targetNotifId = repo1.observeNotifications(meera.id).first().first().id
        repo1.markNotificationRead(targetNotifId)
        assertTrue(repo1.observeNotifications(meera.id).first().first { it.id == targetNotifId }.isRead)
        repo1.markAllNotificationsRead(meera.id)
        assertEquals(0, repo1.observeUnreadNotificationCount(meera.id).first())

        // 5. Post System: Create with multiple photos, unauthorized edit blocked, owner edit, like/comment notifications, delete
        val (primaryPhoto, joinedPhotos) = MediaStorageHelper.encodePhotoGallery(
            listOf("file:///p1.jpg", "file:///p2.jpg", "file:///p3.jpg")
        )
        val postId = repo1.createSocialPost(
            SocialPostEntity(
                authorId = aarav.id,
                authorName = aarav.fullName,
                authorCity = aarav.city,
                authorState = aarav.state,
                caption = "Initial caption from Jaipur",
                photoUri = primaryPhoto,
                galleryUris = joinedPhotos
            )
        )
        assertFalse(repo1.updateSocialPost(postId, meera.id, "Hacked", null, ""))
        assertFalse(repo1.deleteSocialPost(postId, meera.id))
        assertTrue(repo1.updateSocialPost(postId, aarav.id, "Updated caption from Jaipur", primaryPhoto, joinedPhotos))

        // Meera likes & comments on Aarav's post
        assertTrue(repo1.toggleSocialPostLike(postId, meera.id))
        assertTrue(postId in repo1.observeUserLikedPostIds(meera.id).first())
        repo1.addSocialPostComment(postId, meera.id, meera.fullName, "Amazing work!")
        val updatedPost = repo1.observeSocialPosts().first().first { it.id == postId }
        assertEquals(1, updatedPost.likesCount)
        assertEquals(1, updatedPost.commentsCount)
        assertEquals("Updated caption from Jaipur", updatedPost.caption)
        assertEquals(1, repo1.observePostComments(postId).first().size)

        // Check POST_LIKE and POST_COMMENT notifications generated for Aarav
        val aaravPostNotifs = repo1.observeNotifications(aarav.id).first()
        assertTrue(aaravPostNotifs.any { it.type == "POST_LIKE" })
        assertTrue(aaravPostNotifs.any { it.type == "POST_COMMENT" })

        // Create and delete a temporary post
        val tempPostId = repo1.createSocialPost(
            SocialPostEntity(
                authorId = meera.id,
                authorName = meera.fullName,
                authorCity = meera.city,
                authorState = meera.state,
                caption = "Temp post"
            )
        )
        assertTrue(repo1.deleteSocialPost(tempPostId, meera.id))
        assertFalse(repo1.observeSocialPosts().first().any { it.id == tempPostId })

        // 6. Two-account Chat with sender/receiver preserved
        val convId = repo1.openOrCreateConversation(aarav, meera.id, meera.fullName, "Post", "Namaste Meera!")
        repo1.sendMessage(convId, meera, "Namaste Aarav, kaise ho?")
        val messagesBeforeRestart = repo1.observeMessages(convId).first()
        assertEquals(2, messagesBeforeRestart.size)
        assertEquals(aarav.id, messagesBeforeRestart[0].senderId)
        assertEquals(meera.id, messagesBeforeRestart[1].senderId)

        db1.close()

        // 7. Reopen DB from disk (simulates app restart) and verify everything persisted
        val db2 = Room.databaseBuilder(context, ApnaBharatDatabase::class.java, dbFile.absolutePath)
            .addMigrations(
                ApnaBharatDatabase.MIGRATION_1_2,
                ApnaBharatDatabase.MIGRATION_2_3,
                ApnaBharatDatabase.MIGRATION_3_4,
                ApnaBharatDatabase.MIGRATION_4_5
            )
            .allowMainThreadQueries()
            .build()
        try {
            val repo2 = ApnaBharatRepository(db2)
            assertEquals(profilePhoto, repo2.observeCurrentUser(aarav.id).first()?.profilePhotoUri)
            assertEquals("ACCEPTED", repo2.observeAllFriendRelations().first().single().status)
            assertEquals(1, repo2.observeAllFollows().first().count { it.followingId == meera.id })
            val persistedPost = repo2.observeSocialPosts().first().first { it.id == postId }
            assertEquals("Updated caption from Jaipur", persistedPost.caption)
            assertEquals(3, MediaStorageHelper.parsePhotoGallery(persistedPost.photoUri, persistedPost.galleryUris).size)
            assertEquals(1, repo2.observePostComments(postId).first().size)
            val persistedChat = repo2.observeMessages(convId).first()
            assertEquals(2, persistedChat.size)
            assertEquals("Namaste Aarav, kaise ho?", persistedChat[1].text)
        } finally {
            db2.close()
            dbFile.delete()
        }
    }

    @Test
    fun `room migrations 1 to 5 preserve existing user and marketplace rows`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbFile = java.io.File(context.cacheDir, "migration_test_${System.currentTimeMillis()}.db")
        dbFile.delete()

        // Seed a v1 SQLite database manually with pre-existing rows before migrations
        val sqlite = android.database.sqlite.SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        sqlite.execSQL(
            """
            CREATE TABLE users (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                fullName TEXT NOT NULL,
                phoneOrEmail TEXT NOT NULL,
                passwordHash TEXT NOT NULL,
                passwordSalt TEXT NOT NULL,
                city TEXT NOT NULL,
                state TEXT NOT NULL,
                profession TEXT NOT NULL,
                bio TEXT NOT NULL,
                latitude REAL NOT NULL,
                longitude REAL NOT NULL,
                isPrivateProfile INTEGER NOT NULL,
                isVerified INTEGER NOT NULL,
                isAdmin INTEGER NOT NULL,
                isSuspended INTEGER NOT NULL,
                createdAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        sqlite.execSQL(
            """
            CREATE TABLE matrimony_profiles (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                userId INTEGER NOT NULL,
                fullName TEXT NOT NULL,
                gender TEXT NOT NULL,
                age INTEGER NOT NULL,
                height TEXT NOT NULL,
                education TEXT NOT NULL,
                profession TEXT NOT NULL,
                city TEXT NOT NULL,
                state TEXT NOT NULL,
                motherTongue TEXT NOT NULL,
                bio TEXT NOT NULL,
                createdAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        sqlite.execSQL(
            """
            CREATE TABLE marketplace_items (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                sellerId INTEGER NOT NULL,
                sellerName TEXT NOT NULL,
                title TEXT NOT NULL,
                titleHi TEXT NOT NULL,
                description TEXT NOT NULL,
                descriptionHi TEXT NOT NULL,
                priceInr INTEGER NOT NULL,
                category TEXT NOT NULL,
                condition TEXT NOT NULL,
                city TEXT NOT NULL,
                state TEXT NOT NULL,
                imageUri TEXT,
                status TEXT NOT NULL,
                createdAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        sqlite.execSQL(
            "INSERT INTO users (id, fullName, phoneOrEmail, passwordHash, passwordSalt, city, state, profession, bio, latitude, longitude, isPrivateProfile, isVerified, isAdmin, isSuspended, createdAt) VALUES (10, 'Legacy User', '9000000001', 'h', 's', 'Bhopal', 'Madhya Pradesh', 'Trader', 'Hello', 23.25, 77.41, 0, 1, 0, 0, 1000)"
        )
        sqlite.execSQL(
            "INSERT INTO marketplace_items (id, sellerId, sellerName, title, titleHi, description, descriptionHi, priceInr, category, condition, city, state, imageUri, status, createdAt) VALUES (20, 10, 'Legacy User', 'Old Radio', 'रेडियो', 'Working', 'चालू', 500, 'Electronics', 'Good', 'Bhopal', 'Madhya Pradesh', NULL, 'AVAILABLE', 1000)"
        )
        sqlite.version = 1
        sqlite.close()

        // Run all Room migrations from v1 -> v5 using SupportSQLiteDatabase wrapper
        val migratedSqlite = android.database.sqlite.SQLiteDatabase.openDatabase(dbFile.absolutePath, null, android.database.sqlite.SQLiteDatabase.OPEN_READWRITE)
        val supportDb = object : androidx.sqlite.db.SupportSQLiteDatabase {
            override fun compileStatement(sql: String) = throw UnsupportedOperationException()
            override fun beginTransaction() = migratedSqlite.beginTransaction()
            override fun beginTransactionNonExclusive() = migratedSqlite.beginTransactionNonExclusive()
            override fun beginTransactionWithListener(transactionListener: android.database.sqlite.SQLiteTransactionListener) = migratedSqlite.beginTransactionWithListener(transactionListener)
            override fun beginTransactionWithListenerNonExclusive(transactionListener: android.database.sqlite.SQLiteTransactionListener) = migratedSqlite.beginTransactionWithListenerNonExclusive(transactionListener)
            override fun endTransaction() = migratedSqlite.endTransaction()
            override fun setTransactionSuccessful() = migratedSqlite.setTransactionSuccessful()
            override fun inTransaction() = migratedSqlite.inTransaction()
            override val isDbLockedByCurrentThread get() = migratedSqlite.isDbLockedByCurrentThread
            override fun yieldIfContendedSafely() = migratedSqlite.yieldIfContendedSafely()
            override fun yieldIfContendedSafely(sleepAfterYieldDelayMillis: Long) = migratedSqlite.yieldIfContendedSafely(sleepAfterYieldDelayMillis)
            override var version: Int
                get() = migratedSqlite.version
                set(value) { migratedSqlite.version = value }
            override val maximumSize get() = migratedSqlite.maximumSize
            override fun setMaximumSize(numBytes: Long) = migratedSqlite.setMaximumSize(numBytes)
            override var pageSize: Long
                get() = migratedSqlite.pageSize
                set(value) { migratedSqlite.pageSize = value }
            override fun query(query: String) = migratedSqlite.rawQuery(query, null)
            override fun query(query: String, bindArgs: Array<out Any?>) = migratedSqlite.rawQuery(query, Array(bindArgs.size) { bindArgs[it]?.toString() })
            override fun query(query: androidx.sqlite.db.SupportSQLiteQuery) = throw UnsupportedOperationException()
            override fun query(query: androidx.sqlite.db.SupportSQLiteQuery, cancellationSignal: android.os.CancellationSignal?) = throw UnsupportedOperationException()
            override fun insert(table: String, conflictAlgorithm: Int, values: android.content.ContentValues) = migratedSqlite.insertWithOnConflict(table, null, values, conflictAlgorithm)
            override fun delete(table: String, whereClause: String?, whereArgs: Array<out Any?>?) = 0
            override fun update(table: String, conflictAlgorithm: Int, values: android.content.ContentValues, whereClause: String?, whereArgs: Array<out Any?>?) = 0
            override fun execSQL(sql: String) = migratedSqlite.execSQL(sql)
            override fun execSQL(sql: String, bindArgs: Array<out Any?>) = migratedSqlite.execSQL(sql, bindArgs)
            override val isReadOnly get() = migratedSqlite.isReadOnly
            override val isOpen get() = migratedSqlite.isOpen
            override fun needUpgrade(newVersion: Int) = migratedSqlite.needUpgrade(newVersion)
            override val path get() = migratedSqlite.path
            override fun setLocale(locale: java.util.Locale) = migratedSqlite.setLocale(locale)
            override fun setMaxSqlCacheSize(cacheSize: Int) = migratedSqlite.setMaxSqlCacheSize(cacheSize)
            override fun setForeignKeyConstraintsEnabled(enabled: Boolean) = migratedSqlite.setForeignKeyConstraintsEnabled(enabled)
            override fun enableWriteAheadLogging() = migratedSqlite.enableWriteAheadLogging()
            override fun disableWriteAheadLogging() = migratedSqlite.disableWriteAheadLogging()
            override val isWriteAheadLoggingEnabled get() = migratedSqlite.isWriteAheadLoggingEnabled
            override val attachedDbs get() = migratedSqlite.attachedDbs
            override val isDatabaseIntegrityOk get() = migratedSqlite.isDatabaseIntegrityOk
            override fun close() = migratedSqlite.close()
        }

        try {
            ApnaBharatDatabase.MIGRATION_1_2.migrate(supportDb)
            ApnaBharatDatabase.MIGRATION_2_3.migrate(supportDb)
            ApnaBharatDatabase.MIGRATION_3_4.migrate(supportDb)
            ApnaBharatDatabase.MIGRATION_4_5.migrate(supportDb)

            supportDb.query("SELECT fullName, profilePhotoUri FROM users WHERE id = 10").use { c ->
                assertTrue(c.moveToFirst())
                assertEquals("Legacy User", c.getString(0))
                assertNull(c.getString(1))
            }
            supportDb.query("SELECT title, galleryUris FROM marketplace_items WHERE id = 20").use { c ->
                assertTrue(c.moveToFirst())
                assertEquals("Old Radio", c.getString(0))
                assertEquals("", c.getString(1))
            }
            supportDb.query("SELECT name FROM sqlite_master WHERE type='table' AND name IN ('user_follows','friend_requests','notifications','social_posts','social_post_likes','social_post_comments')").use { c ->
                assertEquals(6, c.count)
            }
        } finally {
            supportDb.close()
            dbFile.delete()
        }
    }

    @Test
    fun `ui create post comment notifications dialog and nearby friend inspection work`() {
        ensureSignedOut()
        composeRule.onNodeWithTag("auth_name_input").performScrollTo().performTextInput("Social UI Tester")
        composeRule.onNodeWithTag("auth_identifier_input").performScrollTo().performTextInput("9898989898")
        composeRule.onNodeWithTag("auth_password_input").performScrollTo().performTextInput("Social@2026")
        composeRule.onNodeWithTag("auth_submit_button").performScrollTo().performClick()

        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("notifications_bell_button").fetchSemanticsNodes().isNotEmpty()
        }

        // Open Notifications dialog
        composeRule.onNodeWithTag("notifications_bell_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("notifications_dialog").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("notifications_dialog").assertIsDisplayed()
        composeRule.onNodeWithContentDescription(StringsEn.cancel).performClick()
        composeRule.waitForIdle()

        // Create a Community Post from Home screen
        composeRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("home_create_post_bar"))
        composeRule.onNodeWithTag("home_create_post_bar").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("post_caption_input").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("post_caption_input").performTextInput("Namaste from UI Test Post!")
        composeRule.onNodeWithTag("post_submit_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Namaste from UI Test Post!").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Namaste from UI Test Post!").assertIsDisplayed()

        // Open Nearby People in Bazaar and open a user's profile dialog with Follow/Add Friend/Share
        composeRule.onNodeWithTag("nav_bazaar").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("bazaar_tab_nearby").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("nearby_lazy_column").fetchSemanticsNodes().isNotEmpty()
        }
        val viewProfileMatcher = SemanticsMatcher("nearby_view_profile") { node ->
            node.config.getOrElse(androidx.compose.ui.semantics.SemanticsProperties.TestTag) { "" }
                .startsWith("nearby_view_profile_")
        }
        composeRule.onNodeWithTag("nearby_lazy_column").performScrollToNode(viewProfileMatcher)
        composeRule.onAllNodes(viewProfileMatcher).onFirst().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("poster_contact_dialog").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("poster_add_friend_button").performClick()
        composeRule.onNodeWithTag("poster_follow_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("poster_share_button").assertIsDisplayed()
    }
}
