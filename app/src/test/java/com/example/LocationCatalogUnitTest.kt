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
        assertTrue(IndianCities.states.size >= 20)
        assertTrue(IndianCities.all.size >= 80)

        val upDistricts = IndianCities.districtsForState("Uttar Pradesh")
        assertTrue(upDistricts.any { it.nameEn == "Lucknow" && it.nameHi == "लखनऊ" })
        assertTrue(upDistricts.any { it.nameEn == "Varanasi" && it.nameHi == "वाराणसी" })
        assertTrue(upDistricts.any { it.nameEn == "Prayagraj" && it.nameHi == "प्रयागराज" })

        val lucknowCities = IndianCities.citiesForDistrict("Uttar Pradesh", "Lucknow")
        assertTrue(lucknowCities.any { it.nameEn == "Lucknow" })
        assertTrue(lucknowCities.any { it.nameEn == "Gomti Nagar" })
        assertTrue(lucknowCities.any { it.nameEn == "Malihabad" })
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
