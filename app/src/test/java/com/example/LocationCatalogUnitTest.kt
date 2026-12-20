package com.example

import com.example.data.local.AppLanguage
import com.example.data.location.IndianCities
import com.example.data.location.LocationFilter
import com.example.ui.i18n.StringsEn
import com.example.ui.i18n.StringsHi
import org.junit.Assert.*
import org.junit.Test

class LocationCatalogUnitTest {

    @Test
    fun `states districts and cities hierarchy is populated and bilingual`() {
        assertEquals("Expected all 28 states + 8 UTs", 36, IndianCities.states.size)
        assertTrue("Expected 2000+ cities/towns pan-India, got ${IndianCities.all.size}", IndianCities.all.size >= 2000)

        // Verify all 36 states & UTs have full 2025-2026 official district lists
        assertEquals(55, IndianCities.districtsForState("Madhya Pradesh").size)
        assertEquals(75, IndianCities.districtsForState("Uttar Pradesh").size)
        assertEquals(50, IndianCities.districtsForState("Rajasthan").size)
        assertEquals(36, IndianCities.districtsForState("Maharashtra").size)
        assertEquals(38, IndianCities.districtsForState("Bihar").size)
        assertEquals(34, IndianCities.districtsForState("Gujarat").size)
        assertEquals(33, IndianCities.districtsForState("Chhattisgarh").size)
        assertEquals(38, IndianCities.districtsForState("Tamil Nadu").size)
        assertEquals(33, IndianCities.districtsForState("Telangana").size)
        assertEquals(31, IndianCities.districtsForState("Karnataka").size)
        assertEquals(30, IndianCities.districtsForState("Odisha").size)
        assertEquals(35, IndianCities.districtsForState("Assam").size)
        assertEquals(29, IndianCities.districtsForState("Andhra Pradesh").size)
        assertEquals(28, IndianCities.districtsForState("Arunachal Pradesh").size)
        assertEquals(24, IndianCities.districtsForState("Jharkhand").size)
        assertEquals(23, IndianCities.districtsForState("West Bengal").size)
        assertEquals(23, IndianCities.districtsForState("Punjab").size)
        assertEquals(23, IndianCities.districtsForState("Haryana").size)
        assertEquals(20, IndianCities.districtsForState("Jammu & Kashmir").size)
        assertEquals(17, IndianCities.districtsForState("Nagaland").size)
        assertEquals(16, IndianCities.districtsForState("Manipur").size)
        assertEquals(14, IndianCities.districtsForState("Kerala").size)
        assertEquals(14, IndianCities.districtsForState("Delhi").size)
        assertEquals(13, IndianCities.districtsForState("Uttarakhand").size)
        assertEquals(12, IndianCities.districtsForState("Himachal Pradesh").size)
        assertEquals(12, IndianCities.districtsForState("Meghalaya").size)
        assertEquals(11, IndianCities.districtsForState("Mizoram").size)
        assertEquals(8, IndianCities.districtsForState("Tripura").size)
        assertEquals(7, IndianCities.districtsForState("Ladakh").size)
        assertEquals(6, IndianCities.districtsForState("Sikkim").size)
        assertEquals(4, IndianCities.districtsForState("Puducherry").size)
        assertEquals(3, IndianCities.districtsForState("Goa").size)
        assertEquals(3, IndianCities.districtsForState("Andaman & Nicobar Islands").size)
        assertEquals(3, IndianCities.districtsForState("Dadra & Nagar Haveli and Daman & Diu").size)
        assertEquals(1, IndianCities.districtsForState("Chandigarh").size)
        assertEquals(1, IndianCities.districtsForState("Lakshadweep").size)

        val totalDistricts = IndianCities.states.sumOf { IndianCities.districtsForState(it.nameEn).size }
        assertTrue("Expected 800+ districts across India, got $totalDistricts", totalDistricts >= 800)

        // Spot-check newly notified 2024-2026 districts
        assertTrue(IndianCities.districtsForState("Gujarat").any { it.nameEn == "Vav-Tharad" })
        assertTrue(IndianCities.districtsForState("Haryana").any { it.nameEn == "Hansi" })
        assertTrue(IndianCities.districtsForState("Goa").any { it.nameEn == "Kushavati" })
        assertTrue(IndianCities.districtsForState("Nagaland").any { it.nameEn == "Meluri" })
        assertTrue(IndianCities.districtsForState("Arunachal Pradesh").any { it.nameEn == "Bichom" })
        assertTrue(IndianCities.districtsForState("Andhra Pradesh").any { it.nameEn == "Markapuram" })
        assertTrue(IndianCities.districtsForState("Andhra Pradesh").any { it.nameEn == "Madanapalle" })
        assertTrue(IndianCities.districtsForState("Andhra Pradesh").any { it.nameEn == "Polavaram" })
        assertTrue(IndianCities.districtsForState("Ladakh").any { it.nameEn == "Zanskar" })
        assertTrue(IndianCities.districtsForState("Delhi").any { it.nameEn == "Old Delhi" })

        // Verify Madhya Pradesh -> Jabalpur district has full town/tehsil list
        val jabalpurTowns = IndianCities.citiesForDistrict("Madhya Pradesh", "Jabalpur")
        assertTrue("Expected 8+ towns in Jabalpur, got ${jabalpurTowns.size}", jabalpurTowns.size >= 8)
        assertTrue(jabalpurTowns.any { it.nameEn == "Jabalpur" && it.nameHi == "जबलपुर" })
        assertTrue(jabalpurTowns.any { it.nameEn == "Sihora" })
        assertTrue(jabalpurTowns.any { it.nameEn == "Panagar" })
        assertTrue(jabalpurTowns.any { it.nameEn == "Patan" })
        assertTrue(jabalpurTowns.any { it.nameEn == "Bhedaghat" })

        val upDistricts = IndianCities.districtsForState("Uttar Pradesh")
        assertTrue(upDistricts.any { it.nameEn == "Lucknow" && it.nameHi == "लखनऊ" })
        assertTrue(upDistricts.any { it.nameEn == "Varanasi" && it.nameHi == "वाराणसी" })
        assertTrue(upDistricts.any { it.nameEn == "Prayagraj" && it.nameHi == "प्रयागराज" })

        val lucknowCities = IndianCities.citiesForDistrict("Uttar Pradesh", "Lucknow")
        assertTrue(lucknowCities.any { it.nameEn == "Lucknow" })
        assertTrue(lucknowCities.any { it.nameEn == "Gomti Nagar" })
        assertTrue(lucknowCities.any { it.nameEn == "Malihabad" })

        // Verify every state has >=1 district and every district has >=1 city/town, and no duplicate LazyColumn keys
        val uniqueKeys = IndianCities.all.map { "${it.state.lowercase()}|${it.districtEn.lowercase()}|${it.nameEn.lowercase()}" }.toSet()
        assertEquals(IndianCities.all.size, uniqueKeys.size)
        IndianCities.states.forEach { st ->
            val districts = IndianCities.districtsForState(st.nameEn)
            assertTrue("State ${st.nameEn} has no districts", districts.isNotEmpty())
            districts.forEach { dist ->
                val towns = IndianCities.citiesForDistrict(st.nameEn, dist.nameEn)
                assertTrue("District ${dist.nameEn} (${st.nameEn}) has no cities/towns", towns.isNotEmpty())
            }
        }
        assertEquals(12, IndianCities.popularCities.size)
    }

    @Test
    fun `bilingual hindi and english search matches state district and city`() {
        val jaipurHi = IndianCities.search("जयपुर")
        assertTrue(jaipurHi.states.isEmpty())
        assertTrue(jaipurHi.districts.any { it.nameEn == "Jaipur" && it.stateEn == "Rajasthan" })
        assertTrue(jaipurHi.cities.any { it.nameEn == "Jaipur" })

        val biharEn = IndianCities.search("Bihar")
        assertTrue(biharEn.states.any { it.nameEn == "Bihar" && it.nameHi == "बिहार" })

        val patnaEn = IndianCities.search("Danapur")
        assertTrue(patnaEn.cities.any { it.nameEn == "Danapur" && it.districtEn == "Patna" })
    }

    @Test
    fun `hierarchical filtering supports all india state district and city levels`() {
        val allIndia = LocationFilter()
        assertTrue(IndianCities.matchesLocation("Jaipur", "Rajasthan", allIndia))
        assertTrue(IndianCities.matchesLocation("Lucknow", "Uttar Pradesh", allIndia))

        val stateOnly = LocationFilter(state = "Uttar Pradesh", district = IndianCities.ALL, city = IndianCities.ALL)
        assertTrue(IndianCities.matchesLocation("Lucknow", "Uttar Pradesh", stateOnly))
        assertTrue(IndianCities.matchesLocation("Varanasi", "Uttar Pradesh", stateOnly))
        assertFalse(IndianCities.matchesLocation("Jaipur", "Rajasthan", stateOnly))

        val districtOnly = LocationFilter(state = "Uttar Pradesh", district = "Lucknow", city = IndianCities.ALL)
        assertTrue(IndianCities.matchesLocation("Gomti Nagar", "Uttar Pradesh", districtOnly))
        assertTrue(IndianCities.matchesLocation("Lucknow", "Uttar Pradesh", districtOnly))
        assertFalse(IndianCities.matchesLocation("Varanasi", "Uttar Pradesh", districtOnly))

        val cityOnly = LocationFilter(state = "Uttar Pradesh", district = "Lucknow", city = "Gomti Nagar")
        assertTrue(IndianCities.matchesLocation("Gomti Nagar", "Uttar Pradesh", cityOnly))
        assertFalse(IndianCities.matchesLocation("Lucknow", "Uttar Pradesh", cityOnly))
    }

    @Test
    fun `chip and location display formatting works in hindi and english`() {
        assertEquals("All India", IndianCities.formatFilterChipLabel(LocationFilter(), AppLanguage.ENGLISH))
        assertEquals("संपूर्ण भारत", IndianCities.formatFilterChipLabel(LocationFilter(), AppLanguage.HINDI))

        val distFilter = LocationFilter(state = "Bihar", district = "Patna", city = IndianCities.ALL)
        assertEquals("Patna Dist.", IndianCities.formatFilterChipLabel(distFilter, AppLanguage.ENGLISH))
        assertEquals("पटना जिला", IndianCities.formatFilterChipLabel(distFilter, AppLanguage.HINDI))

        assertNotEquals(StringsEn.stateLabel, StringsHi.stateLabel)
        assertNotEquals(StringsEn.districtLabel, StringsHi.districtLabel)
        assertNotEquals(StringsEn.cityTownLabel, StringsHi.cityTownLabel)
        assertNotEquals(StringsEn.postedByLabel, StringsHi.postedByLabel)
        assertNotEquals(StringsEn.contactAction, StringsHi.contactAction)
        assertNotEquals(StringsEn.callNow, StringsHi.callNow)
        assertNotEquals(StringsEn.myContactPreview, StringsHi.myContactPreview)
        assertNotEquals(StringsEn.followAction, StringsHi.followAction)
        assertNotEquals(StringsEn.followingAction, StringsHi.followingAction)
        assertNotEquals(StringsEn.unfollowAction, StringsHi.unfollowAction)
        assertNotEquals(StringsEn.shareAction, StringsHi.shareAction)
        assertNotEquals(StringsEn.followersLabel, StringsHi.followersLabel)
        assertNotEquals(StringsEn.followingCountLabel, StringsHi.followingCountLabel)
        assertNotEquals(StringsEn.viewProfileLabel, StringsHi.viewProfileLabel)
        assertNotEquals(StringsEn.addPhotosAction, StringsHi.addPhotosAction)
        assertNotEquals(StringsEn.editPhotosAction, StringsHi.editPhotosAction)
        assertNotEquals(StringsEn.mainPhotoLabel, StringsHi.mainPhotoLabel)
        assertNotEquals(StringsEn.shaadiPhotosLabel, StringsHi.shaadiPhotosLabel)
        assertNotEquals(StringsEn.noPhotoYetLabel, StringsHi.noPhotoYetLabel)
        assertNotEquals(StringsEn.addFriendAction, StringsHi.addFriendAction)
        assertNotEquals(StringsEn.cancelRequestAction, StringsHi.cancelRequestAction)
        assertNotEquals(StringsEn.acceptFriendAction, StringsHi.acceptFriendAction)
        assertNotEquals(StringsEn.declineFriendAction, StringsHi.declineFriendAction)
        assertNotEquals(StringsEn.friendsLabel, StringsHi.friendsLabel)
        assertNotEquals(StringsEn.friendRequestsLabel, StringsHi.friendRequestsLabel)
        assertNotEquals(StringsEn.unfriendAction, StringsHi.unfriendAction)
        assertNotEquals(StringsEn.discoverFriendsLabel, StringsHi.discoverFriendsLabel)
        assertNotEquals(StringsEn.requestSentLabel, StringsHi.requestSentLabel)
        assertNotEquals(StringsEn.notificationsTitle, StringsHi.notificationsTitle)
        assertNotEquals(StringsEn.markAllReadAction, StringsHi.markAllReadAction)
        assertNotEquals(StringsEn.noNotificationsLabel, StringsHi.noNotificationsLabel)
        assertNotEquals(StringsEn.communityPostsTitle, StringsHi.communityPostsTitle)
        assertNotEquals(StringsEn.createPostAction, StringsHi.createPostAction)
        assertNotEquals(StringsEn.editPostAction, StringsHi.editPostAction)
        assertNotEquals(StringsEn.deletePostAction, StringsHi.deletePostAction)
        assertNotEquals(StringsEn.postPlaceholderHint, StringsHi.postPlaceholderHint)
        assertNotEquals(StringsEn.likeAction, StringsHi.likeAction)
        assertNotEquals(StringsEn.commentAction, StringsHi.commentAction)
        assertNotEquals(StringsEn.changeProfilePhoto, StringsHi.changeProfilePhoto)
        assertNotEquals(StringsEn.postsLabel, StringsHi.postsLabel)
    }

    @Test
    fun `matrimony photo gallery encoding and parsing deduplicates and caps at 4`() {
        val (primary, joined) = com.example.data.local.MediaStorageHelper.encodePhotoGallery(
            listOf("file:///a.jpg", "file:///b.jpg", "file:///a.jpg", "file:///c.jpg", "file:///d.jpg", "file:///e.jpg")
        )
        assertEquals("file:///a.jpg", primary)
        val parsed = com.example.data.local.MediaStorageHelper.parsePhotoGallery(primary, joined)
        assertEquals(listOf("file:///a.jpg", "file:///b.jpg", "file:///c.jpg", "file:///d.jpg"), parsed)
        assertTrue(com.example.data.local.MediaStorageHelper.parsePhotoGallery(null, "").isEmpty())
    }
}
