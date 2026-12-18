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

    @Test
    fun `ui register language toggle and full navigation across all tabs works without crash`() {
        composeRule.waitForIdle()

        // Toggle language EN -> HI -> EN on Auth screen
        composeRule.onNodeWithTag("language_toggle_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("अपना भारत").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("अपना भारत").assertIsDisplayed()

        composeRule.onNodeWithTag("language_toggle_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Apna Bharat").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Apna Bharat").assertIsDisplayed()

        // Register a new user with Admin claim
        composeRule.onNodeWithTag("auth_name_input").performScrollTo().performTextInput("Test Bharat User")
        composeRule.onNodeWithTag("auth_identifier_input").performScrollTo().performTextInput("9988776655")
        composeRule.onNodeWithTag("auth_password_input").performScrollTo().performTextInput("Bharat@2026")
        composeRule.onNodeWithTag("auth_claim_admin_switch").performScrollTo().performClick()
        composeRule.onNodeWithTag("auth_submit_button").performScrollTo().performClick()

        composeRule.waitUntil(timeoutMillis = 10_000) {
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
}
