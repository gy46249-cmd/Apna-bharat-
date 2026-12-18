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
import com.example.ui.components.CitySelectorChip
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
    val selectedCity by viewModel.selectedCity.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val activeBazaarSection by viewModel.activeBazaarSection.collectAsStateWithLifecycle()
    val darkTheme by viewModel.darkTheme.collectAsStateWithLifecycle()
    val hasExistingAdmin by viewModel.hasExistingAdmin.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val inspectedUser by viewModel.inspectedProfileUser.collectAsStateWithLifecycle()
    val gpsCoords by viewModel.deviceGpsCoords.collectAsStateWithLifecycle()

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
                                CitySelectorChip(
                                    selectedCity = selectedCity,
                                    language = language,
                                    onCitySelected = { viewModel.setSelectedCity(it) }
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
                                selectedCity = selectedCity,
                                searchQuery = searchQuery,
                                marketplaceItems = marketplaceItems,
                                newsArticles = news,
                                nearbyPeople = nearbyPeople,
                                onSearchChange = { viewModel.setSearchQuery(it) },
                                onOpenBazaarSection = { section ->
                                    viewModel.selectBazaarSection(section)
                                    navigateTab(ApnaRoutes.BAZAAR)
                                },
                                onOpenReels = { navigateTab(ApnaRoutes.REELS) },
                                onOpenChatTab = { navigateTab(ApnaRoutes.CHAT) },
                                onOpenProfileTab = { navigateTab(ApnaRoutes.PROFILE) },
                                onOpenAdmin = { navController.navigate(ApnaRoutes.ADMIN) },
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
                                            selectedCity = selectedCity,
                                            searchQuery = searchQuery,
                                            items = marketplaceItems,
                                            onCreateItem = viewModel::createMarketplaceItem,
                                            onMarkSold = viewModel::markMarketplaceSold,
                                            onMessageSeller = { id, name, tag -> openChat(id, name, tag) }
                                        )

                                        BazaarSection.PROPERTY -> PropertyScreen(
                                            currentUser = currentUser,
                                            language = language,
                                            selectedCity = selectedCity,
                                            searchQuery = searchQuery,
                                            properties = properties,
                                            onCreateProperty = viewModel::createProperty,
                                            onMessageOwner = { id, name, tag -> openChat(id, name, tag) }
                                        )

                                        BazaarSection.JOBS -> JobsScreen(
                                            currentUser = currentUser,
                                            language = language,
                                            selectedCity = selectedCity,
                                            searchQuery = searchQuery,
                                            jobs = jobs,
                                            myApplications = myApplications,
                                            onCreateJob = viewModel::createJobOrService,
                                            onApplyJob = viewModel::applyForJob,
                                            onMessagePoster = { id, name, tag -> openChat(id, name, tag) }
                                        )

                                        BazaarSection.FARMER -> FarmerScreen(
                                            currentUser = currentUser,
                                            language = language,
                                            mandiRates = mandiRates,
                                            services = farmerServices,
                                            onCreateService = viewModel::createFarmerService,
                                            onMessageSeller = { id, name, tag -> openChat(id, name, tag) }
                                        )

                                        BazaarSection.NEWS -> NewsScreen(
                                            language = language,
                                            searchQuery = searchQuery,
                                            articles = news,
                                            onLikeNews = viewModel::likeNews,
                                            onToggleBookmark = viewModel::toggleNewsBookmark,
                                            onPublishNews = viewModel::publishNews
                                        )

                                        BazaarSection.MATRIMONY -> MatrimonyScreen(
                                            currentUser = currentUser,
                                            language = language,
                                            selectedCity = selectedCity,
                                            profiles = matrimonyProfiles,
                                            sentInterests = sentInterests,
                                            onSendInterest = viewModel::sendMatrimonyInterest,
                                            onCreateProfile = viewModel::createMatrimonyProfile,
                                            onMessageFamily = { id, name, tag -> openChat(id, name, tag) }
                                        )

                                        BazaarSection.NEARBY -> NearbyScreen(
                                            language = language,
                                            nearbyPeople = nearbyPeople,
                                            hasGpsCoords = gpsCoords != null,
                                            onRefreshLocation = { viewModel.refreshDeviceLocation() },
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
                                onToggleLike = viewModel::toggleReelLike,
                                onOpenComments = viewModel::openReelComments,
                                onAddComment = viewModel::addReelComment,
                                onUploadReel = viewModel::uploadReel,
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
                                onSelectConversation = viewModel::selectChatConversation,
                                onSendMessage = viewModel::sendChatMessage
                            )
                        }

                        composable(ApnaRoutes.PROFILE) {
                            ProfileScreen(
                                currentUser = currentUser,
                                language = language,
                                darkTheme = darkTheme,
                                hasExistingAdmin = hasExistingAdmin,
                                onTogglePrivacy = viewModel::togglePrivacy,
                                onUpdateProfile = viewModel::updateProfile,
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
                                onBack = { navController.popBackStack() },
                                onSetUserVerified = viewModel::adminSetUserVerified,
                                onSetUserSuspended = viewModel::adminSetUserSuspended,
                                onUpdateMarketplaceStatus = viewModel::adminUpdateMarketplaceStatus,
                                onUpdateReelStatus = viewModel::adminUpdateReelStatus,
                                onUpdateMandiPrice = viewModel::adminUpdateMandiPrice
                            )
                        }
                    }
                }
            }
        }
    }

    inspectedUser?.let { target ->
        InspectedProfileDialog(
            user = target,
            onDismiss = { viewModel.inspectProfile(null) },
            onStartChat = {
                viewModel.inspectProfile(null)
                openChat(target.id, target.fullName, "Profile (${target.city})")
            }
        )
    }
}
