package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.*
import com.example.data.location.IndianCities
import com.example.data.location.LocationFilter
import com.example.data.location.LocationHelper
import com.example.data.repository.ApnaBharatExtendedRepository
import com.example.data.repository.ApnaBharatRepository
import com.example.data.repository.FriendRelationStatus
import com.example.data.repository.NearbyPersonUi
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class BazaarSection {
    MARKETPLACE, PROPERTY, JOBS, FARMER, NEWS, MATRIMONY, NEARBY, RECHARGE
}

sealed interface AuthUiState {
    data object Loading : AuthUiState
    data object Unauthenticated : AuthUiState
    data class Authenticated(val user: UserEntity) : AuthUiState
}

data class InspectedPosterTarget(
    val userId: Long,
    val fallbackName: String,
    val contextTag: String
)

@OptIn(ExperimentalCoroutinesApi::class)
class ApnaBharatViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val db = ApnaBharatDatabase.getInstance(application)
    private val repository = ApnaBharatRepository(db)
    private val extendedRepository = ApnaBharatExtendedRepository(db)
    private val sessionManager = SessionManager(application)
    private val locationHelper = LocationHelper(application)

    val language: StateFlow<AppLanguage> = sessionManager.languageFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppLanguage.ENGLISH)

    val locationFilter: StateFlow<LocationFilter> = sessionManager.locationFilterFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LocationFilter())

    val selectedCity: StateFlow<String> = sessionManager.selectedCityFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "All India")

    val darkTheme: StateFlow<Boolean> = sessionManager.darkThemeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _hasExistingAdmin = MutableStateFlow(true)
    val hasExistingAdmin: StateFlow<Boolean> = _hasExistingAdmin.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _authBusy = MutableStateFlow(false)
    val authBusy: StateFlow<Boolean> = _authBusy.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _activeBazaarSection = MutableStateFlow(BazaarSection.MARKETPLACE)
    val activeBazaarSection: StateFlow<BazaarSection> = _activeBazaarSection.asStateFlow()

    private val _deviceGpsCoords = MutableStateFlow<Pair<Double, Double>?>(null)
    val deviceGpsCoords: StateFlow<Pair<Double, Double>?> = _deviceGpsCoords.asStateFlow()

    private val _activeChatConversationId = MutableStateFlow<Long?>(null)
    val activeChatConversationId: StateFlow<Long?> = _activeChatConversationId.asStateFlow()

    private val _activePostForComments = MutableStateFlow<Long?>(null)
    val activePostForComments: StateFlow<Long?> = _activePostForComments.asStateFlow()

    private val _activeReelForComments = MutableStateFlow<Long?>(null)
    val activeReelForComments: StateFlow<Long?> = _activeReelForComments.asStateFlow()

    private val _activeNewsForComments = MutableStateFlow<Long?>(null)
    val activeNewsForComments: StateFlow<Long?> = _activeNewsForComments.asStateFlow()

    private val _inspectedProfileUser = MutableStateFlow<UserEntity?>(null)
    val inspectedProfileUser: StateFlow<UserEntity?> = _inspectedProfileUser.asStateFlow()

    private val _inspectedPosterTarget = MutableStateFlow<InspectedPosterTarget?>(null)
    val inspectedPosterTarget: StateFlow<InspectedPosterTarget?> = _inspectedPosterTarget.asStateFlow()

    val authState: StateFlow<AuthUiState> = sessionManager.currentUserIdFlow
        .flatMapLatest { userId ->
            if (userId == null) {
                flowOf(AuthUiState.Unauthenticated)
            } else {
                repository.observeCurrentUser(userId).map { user ->
                    if (user == null || user.isSuspended) AuthUiState.Unauthenticated
                    else AuthUiState.Authenticated(user)
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AuthUiState.Loading)

    val currentUser: UserEntity?
        get() = (authState.value as? AuthUiState.Authenticated)?.user

    // Module data streams
    val marketplaceItems: StateFlow<List<MarketplaceItemEntity>> = repository.observeMarketplace()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val properties: StateFlow<List<PropertyEntity>> = repository.observeProperties()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val jobs: StateFlow<List<JobServiceEntity>> = repository.observeJobs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val myJobApplications: StateFlow<List<JobApplicationEntity>> = authState
        .flatMapLatest { state ->
            if (state is AuthUiState.Authenticated) repository.observeMyApplications(state.user.id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val newsArticles: StateFlow<List<NewsArticleEntity>> = repository.observeNews()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val matrimonyProfiles: StateFlow<List<MatrimonyProfileEntity>> = repository.observeMatrimonyProfiles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sentInterests: StateFlow<List<MatrimonyInterestEntity>> = authState
        .flatMapLatest { state ->
            if (state is AuthUiState.Authenticated) repository.observeSentInterests(state.user.id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reels: StateFlow<List<ReelEntity>> = repository.observeReels()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeReelComments: StateFlow<List<ReelCommentEntity>> = _activeReelForComments
        .flatMapLatest { reelId ->
            if (reelId == null) flowOf(emptyList())
            else repository.observeReelComments(reelId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mandiRates: StateFlow<List<MandiRateEntity>> = repository.observeMandiRates()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val farmerServices: StateFlow<List<FarmerServiceEntity>> = repository.observeFarmerServices()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val rechargeHistory: StateFlow<List<RechargeHistoryEntity>> = authState
        .flatMapLatest { state ->
            if (state is AuthUiState.Authenticated) repository.observeUserRecharges(state.user.id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val conversations: StateFlow<List<ConversationEntity>> = authState
        .flatMapLatest { state ->
            if (state is AuthUiState.Authenticated) repository.observeConversations(state.user.id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeMessages: StateFlow<List<ChatMessageEntity>> = _activeChatConversationId
        .flatMapLatest { convId ->
            if (convId == null) flowOf(emptyList())
            else repository.observeMessages(convId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val nearbyPeople: StateFlow<List<NearbyPersonUi>> = combine(
        authState,
        _deviceGpsCoords,
        locationFilter
    ) { auth, gps, filter ->
        Triple(auth, gps, filter)
    }.flatMapLatest { (auth, gps, filter) ->
        if (auth !is AuthUiState.Authenticated) {
            flowOf(emptyList())
        } else {
            val filterCoords = IndianCities.referenceCoordinates(filter)
            val lat = gps?.first ?: filterCoords?.first ?: auth.user.latitude
            val lon = gps?.second ?: filterCoords?.second ?: auth.user.longitude
            repository.observeNearbyPeople(auth.user.id, lat, lon)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Admin & directory streams
    val allUsersAdmin: StateFlow<List<UserEntity>> = repository.observeAllUsers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val usersById: StateFlow<Map<Long, UserEntity>> = allUsersAdmin
        .map { users -> users.associateBy { it.id } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val allFollows: StateFlow<List<UserFollowEntity>> = repository.observeAllFollows()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val followingUserIds: StateFlow<Set<Long>> = combine(authState, allFollows) { auth, follows ->
        if (auth is AuthUiState.Authenticated) {
            follows.filter { it.followerId == auth.user.id }.map { it.followingId }.toSet()
        } else {
            emptySet()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val followerCounts: StateFlow<Map<Long, Int>> = allFollows
        .map { follows -> follows.groupingBy { it.followingId }.eachCount() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val followingCounts: StateFlow<Map<Long, Int>> = allFollows
        .map { follows -> follows.groupingBy { it.followerId }.eachCount() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val allFriendRelations: StateFlow<List<FriendRequestEntity>> = repository.observeAllFriendRelations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val friendStatusByUserId: StateFlow<Map<Long, FriendRelationStatus>> = combine(authState, allFriendRelations) { auth, relations ->
        if (auth !is AuthUiState.Authenticated) {
            emptyMap()
        } else {
            val myId = auth.user.id
            buildMap {
                relations.forEach { rel ->
                    when {
                        rel.senderId == myId -> {
                            put(
                                rel.receiverId,
                                if (rel.status == "ACCEPTED") FriendRelationStatus.FRIENDS else FriendRelationStatus.REQUEST_SENT
                            )
                        }
                        rel.receiverId == myId -> {
                            put(
                                rel.senderId,
                                if (rel.status == "ACCEPTED") FriendRelationStatus.FRIENDS else FriendRelationStatus.REQUEST_RECEIVED
                            )
                        }
                    }
                }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val friendCounts: StateFlow<Map<Long, Int>> = allFriendRelations
        .map { relations ->
            buildMap<Long, Int> {
                relations.filter { it.status == "ACCEPTED" }.forEach { rel ->
                    put(rel.senderId, (get(rel.senderId) ?: 0) + 1)
                    put(rel.receiverId, (get(rel.receiverId) ?: 0) + 1)
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val notifications: StateFlow<List<NotificationEntity>> = authState
        .flatMapLatest { auth ->
            if (auth is AuthUiState.Authenticated) repository.observeNotifications(auth.user.id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadNotificationCount: StateFlow<Int> = authState
        .flatMapLatest { auth ->
            if (auth is AuthUiState.Authenticated) repository.observeUnreadNotificationCount(auth.user.id)
            else flowOf(0)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val socialPosts: StateFlow<List<SocialPostEntity>> = repository.observeSocialPosts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val likedPostIds: StateFlow<Set<Long>> = authState
        .flatMapLatest { auth ->
            if (auth is AuthUiState.Authenticated) repository.observeUserLikedPostIds(auth.user.id)
            else flowOf(emptySet())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val activePostComments: StateFlow<List<SocialPostCommentEntity>> = _activePostForComments
        .flatMapLatest { postId ->
            if (postId == null) flowOf(emptyList())
            else repository.observePostComments(postId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allMarketplaceAdmin: StateFlow<List<MarketplaceItemEntity>> = repository.observeAllMarketplaceAdmin()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allPropertiesAdmin: StateFlow<List<PropertyEntity>> = repository.observeAllPropertiesAdmin()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allJobsAdmin: StateFlow<List<JobServiceEntity>> = repository.observeAllJobsAdmin()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allReelsAdmin: StateFlow<List<ReelEntity>> = repository.observeAllReelsAdmin()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allNewsAdmin: StateFlow<List<NewsArticleEntity>> = repository.observeAllNewsAdmin()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allRechargesAdmin: StateFlow<List<RechargeHistoryEntity>> = repository.observeAllRecharges()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- v6 Extended Commerce, Safety, Engagement & Growth Flows ---
    val allJobApplications: StateFlow<List<JobApplicationEntity>> = extendedRepository.observeAllJobApplications()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val receivedInterests: StateFlow<List<MatrimonyInterestEntity>> = authState
        .flatMapLatest { state ->
            if (state is AuthUiState.Authenticated) extendedRepository.observeReceivedInterests(state.user.id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wishlistIds: StateFlow<Set<Long>> = authState
        .flatMapLatest { state ->
            if (state is AuthUiState.Authenticated) extendedRepository.observeWishlistIds(state.user.id)
            else flowOf(emptySet())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val cartItems: StateFlow<List<CartItemEntity>> = authState
        .flatMapLatest { state ->
            if (state is AuthUiState.Authenticated) extendedRepository.observeCart(state.user.id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val productReviews: StateFlow<List<ProductReviewEntity>> = extendedRepository.observeAllProductReviews()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val myOrders: StateFlow<List<MarketplaceOrderEntity>> = authState
        .flatMapLatest { state ->
            if (state is AuthUiState.Authenticated) extendedRepository.observeOrdersForUser(state.user.id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOrdersAdmin: StateFlow<List<MarketplaceOrderEntity>> = extendedRepository.observeAllOrders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeNewsComments: StateFlow<List<NewsCommentEntity>> = _activeNewsForComments
        .flatMapLatest { articleId ->
            if (articleId == null) flowOf(emptyList())
            else extendedRepository.observeNewsComments(articleId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedReelIds: StateFlow<Set<Long>> = authState
        .flatMapLatest { state ->
            if (state is AuthUiState.Authenticated) extendedRepository.observeSavedReelIds(state.user.id)
            else flowOf(emptySet())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val blockedUserIds: StateFlow<Set<Long>> = authState
        .flatMapLatest { state ->
            if (state is AuthUiState.Authenticated) extendedRepository.observeBlockedUserIds(state.user.id)
            else flowOf(emptySet())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val allReportsAdmin: StateFlow<List<ReportEntity>> = extendedRepository.observeAllReports()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val myReferrals: StateFlow<List<ReferralRecordEntity>> = authState
        .flatMapLatest { state ->
            if (state is AuthUiState.Authenticated) extendedRepository.observeReferralsForUser(state.user.id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allReferralsAdmin: StateFlow<List<ReferralRecordEntity>> = extendedRepository.observeAllReferrals()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val myAffiliateLinks: StateFlow<List<AffiliateLinkEntity>> = authState
        .flatMapLatest { state ->
            if (state is AuthUiState.Authenticated) extendedRepository.observeAffiliateLinksForUser(state.user.id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAffiliateLinksAdmin: StateFlow<List<AffiliateLinkEntity>> = extendedRepository.observeAllAffiliateLinks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val myWithdrawals: StateFlow<List<WithdrawalRequestEntity>> = authState
        .flatMapLatest { state ->
            if (state is AuthUiState.Authenticated) extendedRepository.observeWithdrawalsForUser(state.user.id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allWithdrawalsAdmin: StateFlow<List<WithdrawalRequestEntity>> = extendedRepository.observeAllWithdrawals()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val appSettings: StateFlow<Map<String, String>> = extendedRepository.observeAppSettings()
        .map { list -> list.associate { it.settingKey to it.settingValue } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    init {
        viewModelScope.launch {
            repository.ensureSeedData()
            _hasExistingAdmin.value = repository.hasAnyAdmin()
        }
    }

    // --- UI Preferences & Controls ---
    fun toggleLanguage() {
        viewModelScope.launch {
            val next = if (language.value == AppLanguage.ENGLISH) AppLanguage.HINDI else AppLanguage.ENGLISH
            sessionManager.setLanguage(next)
        }
    }

    fun setLocationFilter(filter: LocationFilter) {
        viewModelScope.launch {
            sessionManager.setLocationFilter(filter)
        }
    }

    fun setSelectedCity(city: String) {
        viewModelScope.launch {
            sessionManager.setSelectedCity(city)
        }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch {
            sessionManager.setDarkTheme(enabled)
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectBazaarSection(section: BazaarSection) {
        _activeBazaarSection.value = section
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun inspectProfile(user: UserEntity?) {
        _inspectedProfileUser.value = user
    }

    fun inspectPoster(userId: Long, fallbackName: String, contextTag: String) {
        _inspectedPosterTarget.value = InspectedPosterTarget(userId, fallbackName, contextTag)
    }

    fun clearInspectedPoster() {
        _inspectedPosterTarget.value = null
    }

    fun toggleFollow(targetUserId: Long, targetName: String) {
        val user = currentUser ?: return
        if (user.id == targetUserId) return
        viewModelScope.launch {
            val nowFollowing = repository.toggleFollow(user.id, targetUserId)
            _statusBanner.value = if (nowFollowing) {
                if (language.value == AppLanguage.HINDI) "अब आप $targetName को फ़ॉलो कर रहे हैं" else "Following $targetName"
            } else {
                if (language.value == AppLanguage.HINDI) "$targetName को अनफ़ॉलो किया गया" else "Unfollowed $targetName"
            }
        }
    }

    fun sendFriendRequest(targetUserId: Long, targetName: String) {
        val user = currentUser ?: return
        if (user.id == targetUserId) return
        viewModelScope.launch {
            val result = repository.sendFriendRequest(user.id, targetUserId)
            _statusBanner.value = when (result) {
                "ACCEPTED" -> if (language.value == AppLanguage.HINDI) "$targetName अब आपके मित्र हैं" else "You and $targetName are now friends"
                "SENT" -> if (language.value == AppLanguage.HINDI) "$targetName को मित्र अनुरोध भेजा गया" else "Friend request sent to $targetName"
                else -> null
            }
        }
    }

    fun acceptFriendRequest(targetUserId: Long, targetName: String) {
        val user = currentUser ?: return
        viewModelScope.launch {
            if (repository.acceptFriendRequest(user.id, targetUserId)) {
                _statusBanner.value = if (language.value == AppLanguage.HINDI)
                    "$targetName अब आपके मित्र हैं"
                else "You and $targetName are now friends"
            }
        }
    }

    fun cancelOrUnfriend(targetUserId: Long, targetName: String) {
        val user = currentUser ?: return
        viewModelScope.launch {
            if (repository.removeOrDeclineFriend(user.id, targetUserId)) {
                _statusBanner.value = if (language.value == AppLanguage.HINDI)
                    "$targetName के साथ मित्रता/अनुरोध हटाया गया"
                else "Friend request/connection removed with $targetName"
            }
        }
    }

    fun openReelComments(reelId: Long?) {
        _activeReelForComments.value = reelId
    }

    fun selectChatConversation(conversationId: Long?) {
        _activeChatConversationId.value = conversationId
        val user = currentUser
        if (conversationId != null && user != null) {
            viewModelScope.launch {
                extendedRepository.markConversationRead(conversationId, user.id)
            }
        }
    }

    // --- Auth ---
    fun signIn(identifier: String, password: String) {
        viewModelScope.launch {
            _authBusy.value = true
            _authError.value = null
            val res = repository.login(identifier, password)
            res.onSuccess { user ->
                sessionManager.setCurrentUserId(user.id)
                _hasExistingAdmin.value = repository.hasAnyAdmin()
            }.onFailure { err ->
                _authError.value = err.message ?: "Authentication failed"
            }
            _authBusy.value = false
        }
    }

    fun register(
        fullName: String,
        identifier: String,
        password: String,
        city: String,
        profession: String,
        isPrivate: Boolean,
        claimAdmin: Boolean
    ) {
        viewModelScope.launch {
            _authBusy.value = true
            _authError.value = null
            val res = repository.registerUser(fullName, identifier, password, city, profession, isPrivate, claimAdmin)
            res.onSuccess { user ->
                sessionManager.setCurrentUserId(user.id)
                _hasExistingAdmin.value = repository.hasAnyAdmin()
            }.onFailure { err ->
                _authError.value = err.message ?: "Registration failed"
            }
            _authBusy.value = false
        }
    }

    fun signOut() {
        viewModelScope.launch {
            _activeChatConversationId.value = null
            sessionManager.setCurrentUserId(null)
        }
    }

    fun claimFirstRunAdmin() {
        val user = currentUser ?: return
        viewModelScope.launch {
            val res = repository.claimAdminIfUnclaimed(user.id)
            _hasExistingAdmin.value = repository.hasAnyAdmin()
            res.onSuccess {
                _statusBanner.value = if (language.value == AppLanguage.HINDI)
                    "एडमिन भूमिका सफलतापूर्वक सक्रिय हो गई" else "Admin role activated"
            }.onFailure {
                _statusBanner.value = it.message
            }
        }
    }

    // --- Location ---
    fun refreshDeviceLocation() {
        val user = currentUser ?: return
        viewModelScope.launch {
            val coords = locationHelper.fetchCoarseLocation()
            if (coords != null) {
                _deviceGpsCoords.value = coords.latitude to coords.longitude
                repository.updateUserLocation(
                    userId = user.id,
                    city = coords.nearestCity.nameEn,
                    state = coords.nearestCity.state,
                    lat = coords.latitude,
                    lon = coords.longitude
                )
                sessionManager.setLocationFilter(
                    LocationFilter(
                        state = coords.nearestCity.state,
                        district = coords.nearestCity.districtEn,
                        city = coords.nearestCity.nameEn
                    )
                )
                _statusBanner.value = if (language.value == AppLanguage.HINDI)
                    "लोकेशन अपडेट: ${coords.nearestCity.nameHi} (${coords.nearestCity.districtHi}, ${coords.nearestCity.stateHi})"
                else "Location updated: ${coords.nearestCity.nameEn} (${coords.nearestCity.districtEn}, ${coords.nearestCity.state})"
            } else {
                _statusBanner.value = if (language.value == AppLanguage.HINDI)
                    "जीपीएस उपलब्ध नहीं, शहर के आधार पर दिखाया जा रहा है"
                else "Using selected city coordinates"
            }
        }
    }

    // --- Profile ---
    fun togglePrivacy(isPrivate: Boolean) {
        val user = currentUser ?: return
        viewModelScope.launch {
            repository.updatePrivacy(user.id, isPrivate)
        }
    }

    fun updateProfile(fullName: String, city: String, profession: String, bio: String) {
        val user = currentUser ?: return
        viewModelScope.launch {
            repository.updateProfile(user.id, fullName, city, profession, bio)
            _statusBanner.value = if (language.value == AppLanguage.HINDI) "प्रोफ़ाइल सहेजी गई" else "Profile updated"
        }
    }

    fun updateProfilePhoto(photoUri: String?) {
        val user = currentUser ?: return
        viewModelScope.launch {
            repository.updateProfilePhoto(user.id, photoUri)
            _statusBanner.value = if (language.value == AppLanguage.HINDI)
                "प्रोफ़ाइल फ़ोटो अपडेट हो गई"
            else "Profile photo updated"
        }
    }

    // --- Notifications ---
    fun markNotificationRead(id: Long) {
        viewModelScope.launch { repository.markNotificationRead(id) }
    }

    fun markAllNotificationsRead() {
        val user = currentUser ?: return
        viewModelScope.launch { repository.markAllNotificationsRead(user.id) }
    }

    // --- Community Social Posts ---
    fun openPostComments(postId: Long?) {
        _activePostForComments.value = postId
    }

    fun createSocialPost(caption: String, photoUris: List<String>) {
        val user = currentUser ?: return
        if (caption.isBlank() && photoUris.isEmpty()) return
        val (primaryUri, galleryJoined) = MediaStorageHelper.encodePhotoGallery(photoUris)
        viewModelScope.launch {
            repository.createSocialPost(
                SocialPostEntity(
                    authorId = user.id,
                    authorName = user.fullName,
                    authorCity = user.city,
                    authorState = user.state,
                    caption = caption.trim(),
                    photoUri = primaryUri,
                    galleryUris = galleryJoined
                )
            )
            _statusBanner.value = if (language.value == AppLanguage.HINDI) "पोस्ट प्रकाशित हो गई" else "Post published!"
        }
    }

    fun updateSocialPost(postId: Long, caption: String, photoUris: List<String>) {
        val user = currentUser ?: return
        if (caption.isBlank() && photoUris.isEmpty()) return
        val (primaryUri, galleryJoined) = MediaStorageHelper.encodePhotoGallery(photoUris)
        viewModelScope.launch {
            if (repository.updateSocialPost(postId, user.id, caption, primaryUri, galleryJoined)) {
                _statusBanner.value = if (language.value == AppLanguage.HINDI) "पोस्ट अपडेट हो गई" else "Post updated"
            }
        }
    }

    fun deleteSocialPost(postId: Long) {
        val user = currentUser ?: return
        viewModelScope.launch {
            if (repository.deleteSocialPost(postId, user.id)) {
                _statusBanner.value = if (language.value == AppLanguage.HINDI) "पोस्ट हटाई गई" else "Post deleted"
            }
        }
    }

    fun toggleSocialPostLike(postId: Long) {
        val user = currentUser ?: return
        viewModelScope.launch { repository.toggleSocialPostLike(postId, user.id) }
    }

    fun addSocialPostComment(postId: Long, text: String) {
        val user = currentUser ?: return
        if (text.isBlank()) return
        viewModelScope.launch { repository.addSocialPostComment(postId, user.id, user.fullName, text) }
    }

    // --- Marketplace ---
    fun createMarketplaceItem(
        title: String,
        description: String,
        priceInr: Long,
        category: String,
        condition: String,
        city: String,
        imageUri: String?,
        galleryPhotos: List<String> = listOfNotNull(imageUri)
    ) {
        val user = currentUser ?: return
        val cityObj = IndianCities.findByName(city) ?: IndianCities.all.first()
        val (primaryUri, galleryJoined) = MediaStorageHelper.encodePhotoGallery(galleryPhotos)
        viewModelScope.launch {
            repository.addMarketplaceItem(
                MarketplaceItemEntity(
                    sellerId = user.id,
                    sellerName = user.fullName,
                    title = title.trim(),
                    titleHi = title.trim(),
                    description = description.trim(),
                    descriptionHi = description.trim(),
                    priceInr = priceInr,
                    category = category,
                    condition = condition,
                    city = cityObj.nameEn,
                    state = cityObj.state,
                    imageUri = primaryUri ?: imageUri,
                    galleryUris = galleryJoined
                )
            )
            _statusBanner.value = if (language.value == AppLanguage.HINDI) "बाज़ार में लिस्टिंग जुड़ गई" else "Listing posted!"
        }
    }

    fun markMarketplaceSold(itemId: Long) {
        viewModelScope.launch { repository.updateMarketplaceStatus(itemId, "SOLD") }
    }

    // --- Property ---
    fun createProperty(
        title: String,
        listingType: String,
        propertyType: String,
        priceLabel: String,
        bhk: Int,
        areaSqFt: Int,
        city: String,
        description: String,
        photos: List<String> = emptyList()
    ) {
        val user = currentUser ?: return
        val cityObj = IndianCities.findByName(city) ?: IndianCities.all.first()
        val (primaryUri, galleryJoined) = MediaStorageHelper.encodePhotoGallery(photos)
        viewModelScope.launch {
            repository.addProperty(
                PropertyEntity(
                    ownerId = user.id,
                    ownerName = user.fullName,
                    title = title.trim(),
                    titleHi = title.trim(),
                    listingType = listingType,
                    propertyType = propertyType,
                    priceLabel = priceLabel.trim(),
                    bhk = bhk,
                    areaSqFt = areaSqFt,
                    city = cityObj.nameEn,
                    state = cityObj.state,
                    description = description.trim(),
                    isReraVerified = user.isVerified,
                    imageUri = primaryUri,
                    galleryUris = galleryJoined
                )
            )
            _statusBanner.value = if (language.value == AppLanguage.HINDI) "प्रॉपर्टी पोस्ट हो गई" else "Property listed!"
        }
    }

    // --- Jobs & Services ---
    fun createJobOrService(
        title: String,
        companyOrService: String,
        kind: String,
        category: String,
        salaryOrRate: String,
        city: String,
        description: String,
        isHomeOrRemote: Boolean
    ) {
        val user = currentUser ?: return
        val cityObj = IndianCities.findByName(city) ?: IndianCities.all.first()
        viewModelScope.launch {
            repository.addJob(
                JobServiceEntity(
                    posterId = user.id,
                    posterName = user.fullName,
                    title = title.trim(),
                    titleHi = title.trim(),
                    companyOrService = companyOrService.trim(),
                    kind = kind,
                    category = category,
                    salaryOrRate = salaryOrRate.trim(),
                    city = cityObj.nameEn,
                    state = cityObj.state,
                    description = description.trim(),
                    isHomeOrRemote = isHomeOrRemote
                )
            )
            _statusBanner.value = if (language.value == AppLanguage.HINDI) "पोस्ट प्रकाशित हो गई" else "Published!"
        }
    }

    fun applyForJob(jobId: Long, note: String, resumeUri: String? = null, resumeName: String = "") {
        val user = currentUser ?: return
        viewModelScope.launch {
            extendedRepository.applyForJobWithResume(jobId, user.id, user.fullName, note.trim(), resumeUri, resumeName)
            _statusBanner.value = if (language.value == AppLanguage.HINDI) "आवेदन भेजा गया" else "Application submitted!"
        }
    }

    // --- News ---
    fun publishNews(
        titleEn: String,
        titleHi: String,
        summary: String,
        category: String,
        region: String,
        mediaUri: String? = null,
        mediaType: String = "NONE"
    ) {
        val user = currentUser ?: return
        val autoPublish = user.isAdmin || appSettings.value["news_auto_publish"] == "true"
        val status = if (autoPublish) "PUBLISHED" else "PENDING"
        viewModelScope.launch {
            repository.publishNews(
                NewsArticleEntity(
                    authorId = user.id,
                    authorName = user.fullName,
                    titleEn = titleEn.trim(),
                    titleHi = titleHi.trim().ifBlank { titleEn.trim() },
                    summaryEn = summary.trim(),
                    summaryHi = summary.trim(),
                    category = category,
                    region = region,
                    status = status,
                    mediaUri = mediaUri,
                    mediaType = mediaType
                )
            )
            _statusBanner.value = if (status == "PUBLISHED") {
                if (language.value == AppLanguage.HINDI) "समाचार प्रकाशित" else "News published!"
            } else {
                if (language.value == AppLanguage.HINDI) "एडमिन स्वीकृति के लिए भेजा गया" else "Submitted for admin approval"
            }
        }
    }

    fun likeNews(id: Long) {
        viewModelScope.launch { repository.likeNews(id) }
    }

    fun toggleNewsBookmark(article: NewsArticleEntity) {
        viewModelScope.launch { repository.toggleNewsBookmark(article.id, !article.isBookmarked) }
    }

    // --- Matrimony ---
    fun createMatrimonyProfile(
        fullName: String,
        gender: String,
        age: Int,
        height: String,
        education: String,
        occupation: String,
        city: String,
        community: String,
        about: String,
        photoUris: List<String> = emptyList()
    ) {
        val user = currentUser ?: return
        val cityObj = IndianCities.findByName(city) ?: IndianCities.all.first()
        val (primaryUri, galleryJoined) = com.example.data.local.MediaStorageHelper.encodePhotoGallery(photoUris)
        viewModelScope.launch {
            repository.addMatrimonyProfile(
                MatrimonyProfileEntity(
                    userId = user.id,
                    fullName = fullName.trim(),
                    gender = gender,
                    age = age,
                    height = height.trim(),
                    education = education.trim(),
                    occupation = occupation.trim(),
                    city = cityObj.nameEn,
                    state = cityObj.state,
                    community = community.trim(),
                    aboutEn = about.trim(),
                    aboutHi = about.trim(),
                    photoUri = primaryUri,
                    galleryUris = galleryJoined,
                    isVerified = user.isVerified
                )
            )
            _statusBanner.value = if (language.value == AppLanguage.HINDI) "बायोडाटा जुड़ गया" else "Biodata added!"
        }
    }

    fun updateMatrimonyPhotos(profile: MatrimonyProfileEntity, photoUris: List<String>) {
        val user = currentUser ?: return
        if (profile.userId != user.id && !user.isAdmin) return
        val (primaryUri, galleryJoined) = com.example.data.local.MediaStorageHelper.encodePhotoGallery(photoUris)
        viewModelScope.launch {
            repository.updateMatrimonyPhotos(profile.id, primaryUri, galleryJoined)
            _statusBanner.value = if (language.value == AppLanguage.HINDI)
                "शादी प्रोफ़ाइल की फोटो अपडेट हो गईं"
            else "Matrimony photos updated!"
        }
    }

    fun sendMatrimonyInterest(profile: MatrimonyProfileEntity) {
        val user = currentUser ?: return
        viewModelScope.launch {
            repository.sendMatrimonyInterest(profile.id, user.id, profile.userId)
            _statusBanner.value = if (language.value == AppLanguage.HINDI)
                "${profile.fullName} को रुचि भेजी गई"
            else "Interest sent to ${profile.fullName}"
        }
    }

    // --- Reels ---
    fun uploadReel(title: String, category: String, videoUri: String?) {
        val user = currentUser ?: return
        viewModelScope.launch {
            repository.uploadReel(
                ReelEntity(
                    creatorId = user.id,
                    creatorName = user.fullName,
                    creatorCity = user.city,
                    titleEn = title.trim(),
                    titleHi = title.trim(),
                    category = category,
                    videoUri = videoUri,
                    accentHex = 0xFFD95603
                )
            )
            _statusBanner.value = if (language.value == AppLanguage.HINDI) "रील अपलोड हो गई" else "Reel uploaded!"
        }
    }

    fun toggleReelLike(reelId: Long) {
        viewModelScope.launch { repository.toggleReelLike(reelId) }
    }

    fun addReelComment(reelId: Long, text: String) {
        val user = currentUser ?: return
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.addReelComment(reelId, user.id, user.fullName, text.trim())
        }
    }

    // --- Farmer Services ---
    fun createFarmerService(title: String, serviceType: String, priceLabel: String, city: String, description: String) {
        val user = currentUser ?: return
        val cityObj = IndianCities.findByName(city) ?: IndianCities.all.first()
        viewModelScope.launch {
            repository.addFarmerService(
                FarmerServiceEntity(
                    sellerId = user.id,
                    sellerName = user.fullName,
                    titleEn = title.trim(),
                    titleHi = title.trim(),
                    serviceType = serviceType,
                    priceLabel = priceLabel.trim(),
                    city = cityObj.nameEn,
                    state = cityObj.state,
                    description = description.trim()
                )
            )
            _statusBanner.value = if (language.value == AppLanguage.HINDI) "किसान सेवा जुड़ गई" else "Farmer service posted!"
        }
    }

    // --- Mobile Recharge / Utility Draft Logging (Zero-Cost: No Fake Execution!) ---
    fun performRecharge(
        mobileNumber: String,
        operator: String,
        circle: String,
        planName: String,
        amountInr: Int,
        validity: String,
        isPostpaid: Boolean
    ) {
        val user = currentUser ?: return
        viewModelScope.launch {
            repository.processRecharge(
                RechargeHistoryEntity(
                    userId = user.id,
                    mobileNumber = mobileNumber,
                    operator = operator,
                    circle = circle,
                    planName = planName,
                    amountInr = amountInr,
                    validity = validity,
                    isPostpaid = isPostpaid,
                    status = "PROVIDER_REQUIRED"
                )
            )
            _statusBanner.value = if (language.value == AppLanguage.HINDI)
                "ड्राफ्ट सहेजा गया (बाहरी प्रदाता आवश्यक — भुगतान नहीं हुआ)"
            else "Request saved (external provider required — not executed)"
        }
    }

    // --- Chat ---
    fun startChatWith(
        otherUserId: Long,
        otherUserName: String,
        contextTag: String,
        greeting: String? = null,
        onOpened: (Long) -> Unit
    ) {
        val user = currentUser ?: return
        if (otherUserId == user.id) {
            _statusBanner.value = if (language.value == AppLanguage.HINDI) "यह आपकी अपनी पोस्ट है" else "This is your own listing"
            return
        }
        viewModelScope.launch {
            val convId = repository.openOrCreateConversation(user, otherUserId, otherUserName, contextTag, greeting)
            _activeChatConversationId.value = convId
            onOpened(convId)
        }
    }

    fun sendChatMessage(conversationId: Long, text: String) {
        val user = currentUser ?: return
        viewModelScope.launch {
            repository.sendMessage(conversationId, user, text)
        }
    }

    // --- Admin Actions ---
    fun adminSetUserVerified(targetUserId: Long, verified: Boolean) {
        val admin = currentUser ?: return
        viewModelScope.launch { repository.adminToggleUserVerified(admin.id, targetUserId, verified) }
    }

    fun adminSetUserSuspended(targetUserId: Long, suspended: Boolean) {
        val admin = currentUser ?: return
        viewModelScope.launch { repository.adminToggleUserSuspended(admin.id, targetUserId, suspended) }
    }

    fun adminUpdateMarketplaceStatus(id: Long, status: String) {
        val admin = currentUser ?: return
        if (!admin.isAdmin) return
        viewModelScope.launch { repository.updateMarketplaceStatus(id, status) }
    }

    fun adminUpdatePropertyStatus(id: Long, status: String) {
        val admin = currentUser ?: return
        if (!admin.isAdmin) return
        viewModelScope.launch { repository.updatePropertyStatus(id, status) }
    }

    fun adminUpdateJobStatus(id: Long, status: String) {
        val admin = currentUser ?: return
        if (!admin.isAdmin) return
        viewModelScope.launch { repository.updateJobStatus(id, status) }
    }

    fun adminUpdateReelStatus(id: Long, status: String) {
        val admin = currentUser ?: return
        if (!admin.isAdmin) return
        viewModelScope.launch { repository.updateReelStatus(id, status) }
    }

    fun adminUpdateNewsStatus(id: Long, status: String) {
        val admin = currentUser ?: return
        if (!admin.isAdmin) return
        viewModelScope.launch { repository.updateNewsStatus(id, status) }
    }

    fun adminUpdateMandiPrice(id: Long, modalPrice: Int, trend: String) {
        val admin = currentUser ?: return
        if (!admin.isAdmin) return
        viewModelScope.launch { repository.updateMandiRate(id, modalPrice, trend) }
    }

    // --- v6 Extended Actions ---
    fun toggleHideExactLocation(hide: Boolean) {
        val user = currentUser ?: return
        viewModelScope.launch {
            extendedRepository.updateHideExactLocation(user.id, hide)
            _statusBanner.value = if (hide) {
                if (language.value == AppLanguage.HINDI) "सटीक स्थान छिपाया गया" else "Exact location hidden"
            } else {
                if (language.value == AppLanguage.HINDI) "स्थान दृश्यता चालू" else "Approximate distance visible"
            }
        }
    }

    fun deleteAccount() {
        val user = currentUser ?: return
        viewModelScope.launch {
            extendedRepository.deleteUserAccount(user.id)
            _activeChatConversationId.value = null
            sessionManager.setCurrentUserId(null)
            _statusBanner.value = if (language.value == AppLanguage.HINDI) "खाता हटा दिया गया" else "Account deleted"
        }
    }

    fun updateMarketplaceItem(item: MarketplaceItemEntity) {
        val user = currentUser ?: return
        viewModelScope.launch {
            if (extendedRepository.updateMarketplaceItem(item, user.id)) {
                _statusBanner.value = if (language.value == AppLanguage.HINDI) "लिस्टिंग अपडेट हो गई" else "Listing updated"
            }
        }
    }

    fun deleteMarketplaceItem(item: MarketplaceItemEntity) {
        val user = currentUser ?: return
        viewModelScope.launch {
            if (extendedRepository.deleteMarketplaceItem(item.id, item.sellerId, user.id)) {
                _statusBanner.value = if (language.value == AppLanguage.HINDI) "लिस्टिंग हटाई गई" else "Listing deleted"
            }
        }
    }

    fun deleteProperty(property: PropertyEntity) {
        val user = currentUser ?: return
        viewModelScope.launch {
            if (extendedRepository.deleteProperty(property.id, property.ownerId, user.id)) {
                _statusBanner.value = if (language.value == AppLanguage.HINDI) "प्रॉपर्टी हटाई गई" else "Property deleted"
            }
        }
    }

    fun toggleWishlist(itemId: Long, currentlySaved: Boolean) {
        val user = currentUser ?: return
        viewModelScope.launch { extendedRepository.toggleWishlist(user.id, itemId, currentlySaved) }
    }

    fun addToCart(itemId: Long) {
        val user = currentUser ?: return
        viewModelScope.launch {
            extendedRepository.addToCart(user.id, itemId)
            _statusBanner.value = if (language.value == AppLanguage.HINDI) "कार्ट में जोड़ा गया" else "Added to cart"
        }
    }

    fun removeFromCart(itemId: Long) {
        val user = currentUser ?: return
        viewModelScope.launch { extendedRepository.removeFromCart(user.id, itemId) }
    }

    fun placeOrderRequest(item: MarketplaceItemEntity, qty: Int, method: String, address: String) {
        val user = currentUser ?: return
        viewModelScope.launch {
            extendedRepository.placeOrderRequest(user, item, qty, method, address)
            extendedRepository.removeFromCart(user.id, item.id)
            _statusBanner.value = if (language.value == AppLanguage.HINDI)
                "ऑर्डर अनुरोध सहेजा गया ($method)" else "Order request sent ($method)"
        }
    }

    fun updateOrderStatus(orderId: Long, status: String) {
        viewModelScope.launch { extendedRepository.updateOrderStatus(orderId, status) }
    }

    fun addProductReview(itemId: Long, sellerId: Long, rating: Int, comment: String) {
        val user = currentUser ?: return
        viewModelScope.launch {
            extendedRepository.addProductReview(itemId, sellerId, user.id, user.fullName, rating, comment)
            _statusBanner.value = if (language.value == AppLanguage.HINDI) "समीक्षा सहेजी गई" else "Review posted"
        }
    }

    fun updateJobApplicationStatus(applicationId: Long, status: String) {
        viewModelScope.launch {
            extendedRepository.updateJobApplicationStatus(applicationId, status)
            _statusBanner.value = "Status: $status"
        }
    }

    fun respondToMatrimonyInterest(interest: MatrimonyInterestEntity, status: String) {
        val user = currentUser ?: return
        viewModelScope.launch {
            extendedRepository.respondToMatrimonyInterest(interest.id, user.id, interest.fromUserId, status)
            _statusBanner.value = if (status == "ACCEPTED") {
                if (language.value == AppLanguage.HINDI) "विवाह अनुरोध स्वीकार किया गया!" else "Interest accepted — mutual chat unlocked!"
            } else {
                if (language.value == AppLanguage.HINDI) "अनुरोध अस्वीकार किया गया" else "Interest declined"
            }
        }
    }

    fun openNewsComments(articleId: Long?) {
        _activeNewsForComments.value = articleId
    }

    fun addNewsComment(articleId: Long, text: String) {
        val user = currentUser ?: return
        viewModelScope.launch { extendedRepository.addNewsComment(articleId, user.id, user.fullName, text) }
    }

    fun toggleSaveReel(reelId: Long, currentlySaved: Boolean) {
        val user = currentUser ?: return
        viewModelScope.launch {
            extendedRepository.toggleSaveReel(user.id, reelId, currentlySaved)
            _statusBanner.value = if (!currentlySaved) {
                if (language.value == AppLanguage.HINDI) "रील सहेजी गई" else "Reel saved"
            } else {
                if (language.value == AppLanguage.HINDI) "रील हटाई गई" else "Removed from saved"
            }
        }
    }

    fun submitReport(targetType: String, targetId: Long, targetLabel: String, reason: String) {
        val user = currentUser ?: return
        viewModelScope.launch {
            extendedRepository.submitReport(user.id, targetType, targetId, targetLabel, reason)
            _statusBanner.value = if (language.value == AppLanguage.HINDI)
                "रिपोर्ट समीक्षा के लिए दर्ज की गई" else "Report submitted for admin review"
        }
    }

    fun toggleBlockUser(targetUserId: Long, targetName: String) {
        val user = currentUser ?: return
        viewModelScope.launch {
            val blocked = extendedRepository.toggleBlockUser(user.id, targetUserId)
            _statusBanner.value = if (blocked) {
                if (language.value == AppLanguage.HINDI) "$targetName को ब्लॉक किया गया" else "Blocked $targetName"
            } else {
                if (language.value == AppLanguage.HINDI) "$targetName को अनब्लॉक किया गया" else "Unblocked $targetName"
            }
        }
    }

    fun sendRichChatMessage(conversationId: Long, text: String, imageUri: String?, voiceUri: String?) {
        val user = currentUser ?: return
        viewModelScope.launch {
            extendedRepository.sendRichMessage(conversationId, user, text, imageUri, voiceUri)
        }
    }

    fun recordReferral(referralCode: String, referredName: String) {
        val user = currentUser ?: return
        viewModelScope.launch {
            extendedRepository.recordReferral(user.id, referralCode, referredName)
            _statusBanner.value = if (language.value == AppLanguage.HINDI) "रेफरल लॉग सहेजा गया" else "Referral record saved"
        }
    }

    fun addAffiliateLink(title: String, targetUrl: String, tagCode: String) {
        val user = currentUser ?: return
        viewModelScope.launch {
            extendedRepository.addAffiliateLink(user.id, title, targetUrl, tagCode)
            _statusBanner.value = if (language.value == AppLanguage.HINDI) "एफिलिएट लिंक सहेजा गया" else "Affiliate link saved"
        }
    }

    fun trackAffiliateClick(linkId: Long) {
        viewModelScope.launch { extendedRepository.trackAffiliateClick(linkId) }
    }

    fun submitWithdrawalRequest(amountInr: Int, payoutMethod: String, accountHint: String) {
        val user = currentUser ?: return
        viewModelScope.launch {
            extendedRepository.submitWithdrawalRequest(user, amountInr, payoutMethod, accountHint)
            _statusBanner.value = if (language.value == AppLanguage.HINDI)
                "अनुरोध सहेजा गया (भुगतान प्रदाता आवश्यक)" else "Request logged (REQUIRES_PROVIDER — no payout executed)"
        }
    }

    fun adminResolveReport(reportId: Long, status: String) {
        val admin = currentUser ?: return
        viewModelScope.launch { extendedRepository.adminResolveReport(admin.id, reportId, status) }
    }

    fun adminUpdateWithdrawalStatus(id: Long, status: String) {
        val admin = currentUser ?: return
        viewModelScope.launch { extendedRepository.adminUpdateWithdrawalStatus(admin.id, id, status) }
    }

    fun adminUpdateSetting(key: String, value: String) {
        val admin = currentUser ?: return
        viewModelScope.launch { extendedRepository.adminSetAppSetting(admin.id, key, value) }
    }
}
