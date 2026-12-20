package com.example.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.UserEntity
import com.example.ui.components.BilingualToggleChip
import com.example.ui.components.LocationSelectorChip
import com.example.ui.components.NotificationsDialog
import com.example.ui.components.PostCommentsBottomSheet
import com.example.ui.components.PosterContactDialog
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.*
import com.example.ui.theme.ApnaBharatTheme
import com.example.ui.viewmodel.ApnaBharatViewModel
import com.example.ui.viewmodel.AuthUiState
import com.example.ui.viewmodel.BazaarSection

object ApnaRoutes {
    const val HOME = "home"
    const val BAZAAR = "bazaar"
    const val REELS = "reels"
    const val CHAT = "chat"
    const val PROFILE = "profile"
    const val ADMIN = "admin"
}

private data class NavTabItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

@Composable
fun ApnaBharatApp(viewModel: ApnaBharatViewModel = viewModel()) {
    val language by viewModel.language.collectAsStateWithLifecycle()
    val darkTheme by viewModel.darkTheme.collectAsStateWithLifecycle()
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val hasExistingAdmin by viewModel.hasExistingAdmin.collectAsStateWithLifecycle()
    val authBusy by viewModel.authBusy.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()

    val strings = remember(language) { stringsFor(language) }

    ApnaBharatTheme(darkTheme = darkTheme) {
        CompositionLocalProvider(LocalStrings provides strings) {
            when (val state = authState) {
                AuthUiState.Loading -> {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        Box(contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                }

                AuthUiState.Unauthenticated -> {
                    AuthScreen(
                        language = language,
                        hasExistingAdmin = hasExistingAdmin,
                        authBusy = authBusy,
                        authError = authError,
                        onToggleLanguage = { viewModel.toggleLanguage() },
                        onSignIn = { id, pass -> viewModel.signIn(id, pass) },
                        onRegister = { name, id, pass, city, prof, priv, admin ->
                            viewModel.register(name, id, pass, city, prof, priv, admin)
                        },
                        onClearError = { viewModel.clearAuthError() }
                    )
                }

                is AuthUiState.Authenticated -> {
                    AuthenticatedShell(
                        currentUser = state.user,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedShell(
    currentUser: UserEntity,
    viewModel: ApnaBharatViewModel
) {
    val strings = LocalStrings.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ApnaRoutes.HOME

    val language by viewModel.language.collectAsStateWithLifecycle()
    val locationFilter by viewModel.locationFilter.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val activeBazaarSection by viewModel.activeBazaarSection.collectAsStateWithLifecycle()
    val darkTheme by viewModel.darkTheme.collectAsStateWithLifecycle()
    val hasExistingAdmin by viewModel.hasExistingAdmin.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val inspectedUser by viewModel.inspectedProfileUser.collectAsStateWithLifecycle()
    val inspectedPoster by viewModel.inspectedPosterTarget.collectAsStateWithLifecycle()
    val usersById by viewModel.usersById.collectAsStateWithLifecycle()
    val followingUserIds by viewModel.followingUserIds.collectAsStateWithLifecycle()
    val followerCounts by viewModel.followerCounts.collectAsStateWithLifecycle()
    val followingCounts by viewModel.followingCounts.collectAsStateWithLifecycle()
    val friendStatusByUserId by viewModel.friendStatusByUserId.collectAsStateWithLifecycle()
    val friendCounts by viewModel.friendCounts.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val unreadNotificationCount by viewModel.unreadNotificationCount.collectAsStateWithLifecycle()
    val socialPosts by viewModel.socialPosts.collectAsStateWithLifecycle()
    val likedPostIds by viewModel.likedPostIds.collectAsStateWithLifecycle()
    val activePostIdForComments by viewModel.activePostForComments.collectAsStateWithLifecycle()
    val activePostComments by viewModel.activePostComments.collectAsStateWithLifecycle()
    val gpsCoords by viewModel.deviceGpsCoords.collectAsStateWithLifecycle()
    var showNotifications by remember { mutableStateOf(false) }

    val marketplaceItems by viewModel.marketplaceItems.collectAsStateWithLifecycle()
    val properties by viewModel.properties.collectAsStateWithLifecycle()
    val jobs by viewModel.jobs.collectAsStateWithLifecycle()
    val myApplications by viewModel.myJobApplications.collectAsStateWithLifecycle()
    val news by viewModel.newsArticles.collectAsStateWithLifecycle()
    val matrimonyProfiles by viewModel.matrimonyProfiles.collectAsStateWithLifecycle()
    val sentInterests by viewModel.sentInterests.collectAsStateWithLifecycle()
    val reels by viewModel.reels.collectAsStateWithLifecycle()
    val activeReelIdForComments by viewModel.activeReelForComments.collectAsStateWithLifecycle()
    val activeReelComments by viewModel.activeReelComments.collectAsStateWithLifecycle()
    val mandiRates by viewModel.mandiRates.collectAsStateWithLifecycle()
    val farmerServices by viewModel.farmerServices.collectAsStateWithLifecycle()
    val rechargeHistory by viewModel.rechargeHistory.collectAsStateWithLifecycle()
    val conversations by viewModel.conversations.collectAsStateWithLifecycle()
    val activeConvId by viewModel.activeChatConversationId.collectAsStateWithLifecycle()
    val activeMessages by viewModel.activeMessages.collectAsStateWithLifecycle()
    val nearbyPeople by viewModel.nearbyPeople.collectAsStateWithLifecycle()

    // Admin streams
    val allUsersAdmin by viewModel.allUsersAdmin.collectAsStateWithLifecycle()
    val allMarketplaceAdmin by viewModel.allMarketplaceAdmin.collectAsStateWithLifecycle()
    val allPropertiesAdmin by viewModel.allPropertiesAdmin.collectAsStateWithLifecycle()
    val allJobsAdmin by viewModel.allJobsAdmin.collectAsStateWithLifecycle()
    val allReelsAdmin by viewModel.allReelsAdmin.collectAsStateWithLifecycle()
    val allNewsAdmin by viewModel.allNewsAdmin.collectAsStateWithLifecycle()
    val allRechargesAdmin by viewModel.allRechargesAdmin.collectAsStateWithLifecycle()

    // v6 extended streams
    val allJobApplications by viewModel.allJobApplications.collectAsStateWithLifecycle()
    val receivedInterests by viewModel.receivedInterests.collectAsStateWithLifecycle()
    val wishlistIds by viewModel.wishlistIds.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val productReviews by viewModel.productReviews.collectAsStateWithLifecycle()
    val myOrders by viewModel.myOrders.collectAsStateWithLifecycle()
    val allOrdersAdmin by viewModel.allOrdersAdmin.collectAsStateWithLifecycle()
    val activeNewsComments by viewModel.activeNewsComments.collectAsStateWithLifecycle()
    val savedReelIds by viewModel.savedReelIds.collectAsStateWithLifecycle()
    val blockedUserIds by viewModel.blockedUserIds.collectAsStateWithLifecycle()
    val allReportsAdmin by viewModel.allReportsAdmin.collectAsStateWithLifecycle()
    val myReferrals by viewModel.myReferrals.collectAsStateWithLifecycle()
    val allReferralsAdmin by viewModel.allReferralsAdmin.collectAsStateWithLifecycle()
    val myAffiliateLinks by viewModel.myAffiliateLinks.collectAsStateWithLifecycle()
    val allAffiliateLinksAdmin by viewModel.allAffiliateLinksAdmin.collectAsStateWithLifecycle()
    val myWithdrawals by viewModel.myWithdrawals.collectAsStateWithLifecycle()
    val allWithdrawalsAdmin by viewModel.allWithdrawalsAdmin.collectAsStateWithLifecycle()
    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()
    var showWalletDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusBanner) {
        statusBanner?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    val navItems = listOf(
        NavTabItem(ApnaRoutes.HOME, strings.navHome, Icons.Filled.Home, "nav_home"),
        NavTabItem(ApnaRoutes.BAZAAR, strings.navBazaar, Icons.Filled.Explore, "nav_bazaar"),
        NavTabItem(ApnaRoutes.REELS, strings.navReels, Icons.Filled.PlayCircleFilled, "nav_reels"),
        NavTabItem(ApnaRoutes.CHAT, strings.navChat, Icons.AutoMirrored.Filled.Chat, "nav_chat"),
        NavTabItem(ApnaRoutes.PROFILE, strings.navProfile, Icons.Filled.Person, "nav_profile")
    )

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openChat(otherId: Long, otherName: String, tag: String) {
        viewModel.startChatWith(otherId, otherName, tag) {
            navigateTab(ApnaRoutes.CHAT)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 720.dp
        val showChrome = currentRoute != ApnaRoutes.ADMIN

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail && showChrome) {
                NavigationRail(
                    modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.Start))
                ) {
                    Spacer(Modifier.height(12.dp))
                    navItems.forEach { item ->
                        NavigationRailItem(
                            selected = currentRoute == item.route,
                            onClick = { navigateTab(item.route) },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            modifier = Modifier.testTag(item.testTag)
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    if (showChrome) {
                        TopAppBar(
                            title = {
                                Text(
                                    text = strings.appTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            },
                            actions = {
                                IconButton(
                                    onClick = { showNotifications = true },
                                    modifier = Modifier.testTag("notifications_bell_button")
                                ) {
                                    if (unreadNotificationCount > 0) {
                                        BadgedBox(badge = { Badge { Text("$unreadNotificationCount") } }) {
                                            Icon(Icons.Filled.Notifications, contentDescription = strings.notificationsTitle)
                                        }
                                    } else {
                                        Icon(Icons.Filled.NotificationsNone, contentDescription = strings.notificationsTitle)
                                    }
                                }
                                LocationSelectorChip(
                                    locationFilter = locationFilter,
                                    language = language,
                                    onFilterSelected = { viewModel.setLocationFilter(it) }
                                )
                                Spacer(Modifier.width(6.dp))
                                BilingualToggleChip(
                                    language = language,
                                    onToggle = { viewModel.toggleLanguage() }
                                )
                                Spacer(Modifier.width(8.dp))
                            }
                        )
                    }
                },
                bottomBar = {
                    if (!useRail && showChrome) {
                        NavigationBar {
                            navItems.forEach { item ->
                                NavigationBarItem(
                                    selected = currentRoute == item.route,
                                    onClick = { navigateTab(item.route) },
                                    icon = {
                                        if (item.route == ApnaRoutes.CHAT && conversations.isNotEmpty()) {
                                            BadgedBox(badge = { Badge { Text("${conversations.size}") } }) {
                                                Icon(item.icon, contentDescription = item.label)
                                            }
                                        } else {
                                            Icon(item.icon, contentDescription = item.label)
                                        }
                                    },
                                    label = { Text(item.label, maxLines = 1) },
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding)
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = ApnaRoutes.HOME
                    ) {
                        composable(ApnaRoutes.HOME) {
                            HomeScreen(
                                currentUser = currentUser,
                                language = language,
                                locationFilter = locationFilter,
                                searchQuery = searchQuery,
                                marketplaceItems = marketplaceItems,
                                newsArticles = news,
                                nearbyPeople = nearbyPeople,
                                socialPosts = socialPosts,
                                likedPostIds = likedPostIds,
                                usersById = usersById,
                                onSearchChange = { viewModel.setSearchQuery(it) },
                                onCreatePost = viewModel::createSocialPost,
                                onUpdatePost = viewModel::updateSocialPost,
                                onDeletePost = viewModel::deleteSocialPost,
                                onTogglePostLike = viewModel::toggleSocialPostLike,
                                onOpenPostComments = viewModel::openPostComments,
                                onOpenBazaarSection = { section ->
                                    viewModel.selectBazaarSection(section)
                                    navigateTab(ApnaRoutes.BAZAAR)
                                },
                                onOpenReels = { navigateTab(ApnaRoutes.REELS) },
                                onOpenChatTab = { navigateTab(ApnaRoutes.CHAT) },
                                onOpenProfileTab = { navigateTab(ApnaRoutes.PROFILE) },
                                onOpenAdmin = { navController.navigate(ApnaRoutes.ADMIN) },
                                onInspectPoster = viewModel::inspectPoster,
                                onMessageSeller = { id, name, tag -> openChat(id, name, tag) }
                            )
                        }

                        composable(ApnaRoutes.BAZAAR) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                val sections = listOf(
                                    BazaarSection.MARKETPLACE to strings.marketplace,
                                    BazaarSection.PROPERTY to strings.property,
                                    BazaarSection.JOBS to strings.jobsServices,
                                    BazaarSection.FARMER to strings.farmerServices,
                                    BazaarSection.NEWS to strings.news,
                                    BazaarSection.MATRIMONY to strings.matrimony,
                                    BazaarSection.NEARBY to strings.nearbyPeople,
                                    BazaarSection.RECHARGE to strings.mobileRecharge
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    sections.forEach { (sec, label) ->
                                        FilterChip(
                                            selected = activeBazaarSection == sec,
                                            onClick = { viewModel.selectBazaarSection(sec) },
                                            label = { Text(label) },
                                            modifier = Modifier.testTag("bazaar_tab_${sec.name.lowercase()}")
                                        )
                                    }
                                }

                                Box(modifier = Modifier.weight(1f)) {
                                    when (activeBazaarSection) {
                                        BazaarSection.MARKETPLACE -> MarketplaceScreen(
                                            currentUser = currentUser,
                                            language = language,
                                            locationFilter = locationFilter,
                                            searchQuery = searchQuery,
                                            items = marketplaceItems,
                                            usersById = usersById,
                                            wishlistIds = wishlistIds,
                                            cartItems = cartItems,
                                            reviews = productReviews,
                                            myOrders = myOrders,
                                            onCreateItem = viewModel::createMarketplaceItem,
                                            onUpdateItem = viewModel::updateMarketplaceItem,
                                            onDeleteItem = viewModel::deleteMarketplaceItem,
                                            onMarkSold = viewModel::markMarketplaceSold,
                                            onToggleWishlist = viewModel::toggleWishlist,
                                            onAddToCart = viewModel::addToCart,
                                            onRemoveFromCart = viewModel::removeFromCart,
                                            onPlaceOrderRequest = viewModel::placeOrderRequest,
                                            onUpdateOrderStatus = viewModel::updateOrderStatus,
                                            onAddReview = viewModel::addProductReview,
                                            onReportItem = { id, label, reason -> viewModel.submitReport("MARKETPLACE", id, label, reason) },
                                            onInspectPoster = viewModel::inspectPoster,
                                            onMessageSeller = { id, name, tag -> openChat(id, name, tag) }
                                        )

                                        BazaarSection.PROPERTY -> PropertyScreen(
                                            currentUser = currentUser,
                                            language = language,
                                            locationFilter = locationFilter,
                                            searchQuery = searchQuery,
                                            properties = properties,
                                            usersById = usersById,
                                            onCreateProperty = viewModel::createProperty,
                                            onDeleteProperty = viewModel::deleteProperty,
                                            onReportProperty = { id, label, reason -> viewModel.submitReport("PROPERTY", id, label, reason) },
                                            onInspectPoster = viewModel::inspectPoster,
                                            onMessageOwner = { id, name, tag -> openChat(id, name, tag) }
                                        )

                                        BazaarSection.JOBS -> JobsScreen(
                                            currentUser = currentUser,
                                            language = language,
                                            locationFilter = locationFilter,
                                            searchQuery = searchQuery,
                                            jobs = jobs,
                                            myApplications = myApplications,
                                            allApplications = allJobApplications,
                                            usersById = usersById,
                                            onCreateJob = viewModel::createJobOrService,
                                            onApplyJob = viewModel::applyForJob,
                                            onUpdateApplicationStatus = viewModel::updateJobApplicationStatus,
                                            onInspectPoster = viewModel::inspectPoster,
                                            onMessagePoster = { id, name, tag -> openChat(id, name, tag) }
                                        )

                                        BazaarSection.FARMER -> FarmerScreen(
                                            currentUser = currentUser,
                                            language = language,
                                            locationFilter = locationFilter,
                                            mandiRates = mandiRates,
                                            services = farmerServices,
                                            usersById = usersById,
                                            onCreateService = viewModel::createFarmerService,
                                            onInspectPoster = viewModel::inspectPoster,
                                            onMessageSeller = { id, name, tag -> openChat(id, name, tag) }
                                        )

                                        BazaarSection.NEWS -> NewsScreen(
                                            currentUser = currentUser,
                                            language = language,
                                            locationFilter = locationFilter,
                                            searchQuery = searchQuery,
                                            articles = news,
                                            usersById = usersById,
                                            activeComments = activeNewsComments,
                                            onOpenComments = viewModel::openNewsComments,
                                            onAddComment = viewModel::addNewsComment,
                                            onLikeNews = viewModel::likeNews,
                                            onToggleBookmark = viewModel::toggleNewsBookmark,
                                            onReportNews = { id, label, reason -> viewModel.submitReport("NEWS", id, label, reason) },
                                            onInspectPoster = viewModel::inspectPoster,
                                            onPublishNews = viewModel::publishNews
                                        )

                                        BazaarSection.MATRIMONY -> MatrimonyScreen(
                                            currentUser = currentUser,
                                            language = language,
                                            locationFilter = locationFilter,
                                            profiles = matrimonyProfiles,
                                            sentInterests = sentInterests,
                                            receivedInterests = receivedInterests,
                                            usersById = usersById,
                                            onSendInterest = viewModel::sendMatrimonyInterest,
                                            onRespondInterest = viewModel::respondToMatrimonyInterest,
                                            onReportProfile = { id, label, reason -> viewModel.submitReport("MATRIMONY", id, label, reason) },
                                            onCreateProfile = viewModel::createMatrimonyProfile,
                                            onUpdateProfilePhotos = viewModel::updateMatrimonyPhotos,
                                            onInspectPoster = viewModel::inspectPoster,
                                            onMessageFamily = { id, name, tag -> openChat(id, name, tag) }
                                        )

                                        BazaarSection.NEARBY -> NearbyScreen(
                                            language = language,
                                            nearbyPeople = nearbyPeople,
                                            hasGpsCoords = gpsCoords != null,
                                            friendStatusByUserId = friendStatusByUserId,
                                            friendCounts = friendCounts,
                                            blockedUserIds = blockedUserIds,
                                            onRefreshLocation = { viewModel.refreshDeviceLocation() },
                                            onSendFriendRequest = viewModel::sendFriendRequest,
                                            onAcceptFriendRequest = viewModel::acceptFriendRequest,
                                            onCancelOrUnfriend = viewModel::cancelOrUnfriend,
                                            onInspectUser = { viewModel.inspectProfile(it) },
                                            onMessagePerson = { id, name, tag -> openChat(id, name, tag) }
                                        )

                                        BazaarSection.RECHARGE -> RechargeScreen(
                                            language = language,
                                            history = rechargeHistory,
                                            onPerformRecharge = viewModel::performRecharge
                                        )
                                    }
                                }
                            }
                        }

                        composable(ApnaRoutes.REELS) {
                            ReelsScreen(
                                currentUser = currentUser,
                                language = language,
                                reels = reels,
                                activeReelComments = activeReelComments,
                                activeReelIdForComments = activeReelIdForComments,
                                usersById = usersById,
                                followingUserIds = followingUserIds,
                                followerCounts = followerCounts,
                                savedReelIds = savedReelIds,
                                onToggleLike = viewModel::toggleReelLike,
                                onToggleSaveReel = viewModel::toggleSaveReel,
                                onReportReel = { id, label, reason -> viewModel.submitReport("REEL", id, label, reason) },
                                onOpenComments = viewModel::openReelComments,
                                onAddComment = viewModel::addReelComment,
                                onUploadReel = viewModel::uploadReel,
                                onToggleFollow = viewModel::toggleFollow,
                                onInspectPoster = viewModel::inspectPoster,
                                onMessageCreator = { id, name, tag -> openChat(id, name, tag) }
                            )
                        }

                        composable(ApnaRoutes.CHAT) {
                            ChatScreen(
                                currentUser = currentUser,
                                language = language,
                                conversations = conversations,
                                activeConversationId = activeConvId,
                                activeMessages = activeMessages,
                                usersById = usersById,
                                blockedUserIds = blockedUserIds,
                                onSelectConversation = viewModel::selectChatConversation,
                                onSendMessage = viewModel::sendChatMessage,
                                onSendRichMessage = viewModel::sendRichChatMessage,
                                onToggleBlockUser = viewModel::toggleBlockUser,
                                onReportUser = { id, label, reason -> viewModel.submitReport("CHAT_USER", id, label, reason) },
                                onInspectUser = { viewModel.inspectProfile(it) }
                            )
                        }

                        composable(ApnaRoutes.PROFILE) {
                            val myPosts = remember(socialPosts, currentUser.id) {
                                socialPosts.filter { it.authorId == currentUser.id }
                            }
                            ProfileScreen(
                                currentUser = currentUser,
                                language = language,
                                darkTheme = darkTheme,
                                hasExistingAdmin = hasExistingAdmin,
                                friendCount = friendCounts[currentUser.id] ?: 0,
                                followerCount = followerCounts[currentUser.id] ?: 0,
                                followingCount = followingCounts[currentUser.id] ?: 0,
                                myPosts = myPosts,
                                likedPostIds = likedPostIds,
                                wishlistCount = wishlistIds.size,
                                ordersCount = myOrders.size,
                                savedReelsCount = savedReelIds.size,
                                applicationsCount = myApplications.size,
                                usersById = usersById,
                                onTogglePrivacy = viewModel::togglePrivacy,
                                onToggleHideExactLocation = viewModel::toggleHideExactLocation,
                                onOpenWalletAffiliate = { showWalletDialog = true },
                                onDeleteAccount = viewModel::deleteAccount,
                                onUpdateProfile = viewModel::updateProfile,
                                onUpdateProfilePhoto = viewModel::updateProfilePhoto,
                                onCreatePost = viewModel::createSocialPost,
                                onUpdatePost = viewModel::updateSocialPost,
                                onDeletePost = viewModel::deleteSocialPost,
                                onTogglePostLike = viewModel::toggleSocialPostLike,
                                onOpenPostComments = viewModel::openPostComments,
                                onToggleLanguage = viewModel::toggleLanguage,
                                onToggleDarkTheme = viewModel::setDarkTheme,
                                onOpenAdminDashboard = { navController.navigate(ApnaRoutes.ADMIN) },
                                onClaimFirstRunAdmin = viewModel::claimFirstRunAdmin,
                                onSignOut = viewModel::signOut
                            )
                        }

                        composable(ApnaRoutes.ADMIN) {
                            AdminScreen(
                                currentUser = currentUser,
                                language = language,
                                users = allUsersAdmin,
                                marketplaceItems = allMarketplaceAdmin,
                                properties = allPropertiesAdmin,
                                jobs = allJobsAdmin,
                                reels = allReelsAdmin,
                                news = allNewsAdmin,
                                mandiRates = mandiRates,
                                recharges = allRechargesAdmin,
                                reports = allReportsAdmin,
                                orders = allOrdersAdmin,
                                referrals = allReferralsAdmin,
                                affiliateLinks = allAffiliateLinksAdmin,
                                withdrawals = allWithdrawalsAdmin,
                                appSettings = appSettings,
                                onBack = { navController.popBackStack() },
                                onSetUserVerified = viewModel::adminSetUserVerified,
                                onSetUserSuspended = viewModel::adminSetUserSuspended,
                                onUpdateMarketplaceStatus = viewModel::adminUpdateMarketplaceStatus,
                                onUpdatePropertyStatus = viewModel::adminUpdatePropertyStatus,
                                onUpdateJobStatus = viewModel::adminUpdateJobStatus,
                                onUpdateReelStatus = viewModel::adminUpdateReelStatus,
                                onUpdateNewsStatus = viewModel::adminUpdateNewsStatus,
                                onResolveReport = viewModel::adminResolveReport,
                                onUpdateWithdrawalStatus = viewModel::adminUpdateWithdrawalStatus,
                                onUpdateSetting = viewModel::adminUpdateSetting,
                                onUpdateMandiPrice = viewModel::adminUpdateMandiPrice
                            )
                        }
                    }
                }
            }
        }
    }

    inspectedUser?.let { target ->
        val targetPosts = remember(socialPosts, target.id) {
            socialPosts.filter { it.authorId == target.id }
        }
        PosterContactDialog(
            posterUser = target,
            fallbackName = target.fullName,
            contextTag = "Profile (${target.city})",
            currentUserId = currentUser.id,
            isFollowing = target.id in followingUserIds,
            followerCount = followerCounts[target.id] ?: 0,
            followingCount = followingCounts[target.id] ?: 0,
            friendCount = friendCounts[target.id] ?: 0,
            friendStatus = friendStatusByUserId[target.id] ?: com.example.data.repository.FriendRelationStatus.NONE,
            userPosts = targetPosts,
            language = language,
            onToggleFollow = { viewModel.toggleFollow(target.id, target.fullName) },
            onSendFriendRequest = { viewModel.sendFriendRequest(target.id, target.fullName) },
            onAcceptFriendRequest = { viewModel.acceptFriendRequest(target.id, target.fullName) },
            onCancelOrUnfriend = { viewModel.cancelOrUnfriend(target.id, target.fullName) },
            onDismiss = { viewModel.inspectProfile(null) },
            onStartChat = {
                viewModel.inspectProfile(null)
                openChat(target.id, target.fullName, "Profile (${target.city})")
            }
        )
    }

    inspectedPoster?.let { target ->
        val resolvedUser = usersById[target.userId]
        val displayName = resolvedUser?.fullName ?: target.fallbackName
        val targetPosts = remember(socialPosts, target.userId) {
            socialPosts.filter { it.authorId == target.userId }
        }
        PosterContactDialog(
            posterUser = resolvedUser,
            fallbackName = target.fallbackName,
            contextTag = target.contextTag,
            currentUserId = currentUser.id,
            isFollowing = target.userId in followingUserIds,
            followerCount = followerCounts[target.userId] ?: 0,
            followingCount = followingCounts[target.userId] ?: 0,
            friendCount = friendCounts[target.userId] ?: 0,
            friendStatus = friendStatusByUserId[target.userId] ?: com.example.data.repository.FriendRelationStatus.NONE,
            userPosts = targetPosts,
            language = language,
            onToggleFollow = { viewModel.toggleFollow(target.userId, displayName) },
            onSendFriendRequest = { viewModel.sendFriendRequest(target.userId, displayName) },
            onAcceptFriendRequest = { viewModel.acceptFriendRequest(target.userId, displayName) },
            onCancelOrUnfriend = { viewModel.cancelOrUnfriend(target.userId, displayName) },
            onDismiss = { viewModel.clearInspectedPoster() },
            onStartChat = {
                viewModel.clearInspectedPoster()
                openChat(target.userId, displayName, target.contextTag)
            }
        )
    }

    if (showNotifications) {
        NotificationsDialog(
            notifications = notifications,
            usersById = usersById,
            friendStatusByUserId = friendStatusByUserId,
            language = language,
            onMarkRead = viewModel::markNotificationRead,
            onMarkAllRead = viewModel::markAllNotificationsRead,
            onAcceptFriend = viewModel::acceptFriendRequest,
            onDeclineFriend = viewModel::cancelOrUnfriend,
            onOpenActorProfile = { actorId, actorName ->
                showNotifications = false
                viewModel.inspectPoster(actorId, actorName, strings.notificationsTitle)
            },
            onDismiss = { showNotifications = false }
        )
    }

    activePostIdForComments?.let { postId ->
        PostCommentsBottomSheet(
            comments = activePostComments,
            usersById = usersById,
            language = language,
            onDismiss = { viewModel.openPostComments(null) },
            onAddComment = { text -> viewModel.addSocialPostComment(postId, text) }
        )
    }

    if (showWalletDialog) {
        WalletAffiliateDialog(
            currentUser = currentUser,
            language = language,
            referrals = myReferrals,
            affiliateLinks = myAffiliateLinks,
            withdrawals = myWithdrawals,
            onRecordReferral = viewModel::recordReferral,
            onAddAffiliateLink = viewModel::addAffiliateLink,
            onTrackAffiliateClick = viewModel::trackAffiliateClick,
            onSubmitWithdrawal = viewModel::submitWithdrawalRequest,
            onDismiss = { showWalletDialog = false }
        )
    }
}
