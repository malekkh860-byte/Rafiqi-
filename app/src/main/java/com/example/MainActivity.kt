package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.CloudUserViewModel
import com.example.ui.RafeeqiUiState
import com.example.ui.RafeeqiViewModel
import com.example.ui.components.GlassNavTab
import com.example.ui.components.GovernoratePickerSheet
import com.example.ui.components.LiquidGlassBackdrop
import com.example.ui.components.LiquidGlassNavBar
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CalendarHubScreen
import com.example.ui.screens.GamesArenaScreen
import com.example.ui.screens.PinLockOverlayScreen
import com.example.ui.screens.QuranAndTajweedHubScreen
import com.example.ui.screens.ToolsHubScreen
import com.example.ui.screens.WorshipHubScreen
import com.example.ui.theme.RafeeqiTheme
import com.example.ui.theme.localize
import com.example.ui.theme.tr
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

const val ROUTE_CALENDAR = "calendar"
const val ROUTE_QURAN = "quran"
const val ROUTE_WORSHIP = "worship"
const val ROUTE_GAMES = "games"
const val ROUTE_TOOLS = "tools"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: RafeeqiViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            val auth = remember { Firebase.auth }
            var currentUser by remember { mutableStateOf(auth.currentUser) }
            DisposableEffect(auth) {
                val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                    currentUser = firebaseAuth.currentUser
                }
                auth.addAuthStateListener(listener)
                onDispose { auth.removeAuthStateListener(listener) }
            }

            RafeeqiTheme(
                themeMode = uiState.preferences.themeMode,
                appLanguage = uiState.preferences.language
            ) {
                val activeUser = currentUser
                if (!uiState.preferencesLoaded) {
                    LiquidGlassBackdrop(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                } else if (activeUser == null) {
                    AuthScreen(
                        currentLanguage = uiState.preferences.language,
                        onToggleLanguage = viewModel::setLanguage,
                        onSignedIn = { currentUser = auth.currentUser }
                    )
                } else {
                    key(activeUser.uid) {
                        var unlockedThisSession by remember(activeUser.uid) {
                            mutableStateOf(!uiState.preferences.pinLockEnabled)
                        }

                        LaunchedEffect(uiState.preferences.pinLockEnabled) {
                            if (!uiState.preferences.pinLockEnabled) {
                                unlockedThisSession = true
                            }
                        }

                        if (uiState.preferences.pinLockEnabled && !unlockedThisSession) {
                            PinLockOverlayScreen(
                                onVerifyPin = viewModel::verifyPin,
                                onUnlocked = { unlockedThisSession = true }
                            )
                        } else {
                            val app = LocalContext.current.applicationContext as Application
                            val defaultUserName = localize(
                                uiState.preferences.language,
                                "مستخدم رفيقي",
                                "Rafeeqi User"
                            )
                            val cloudViewModel: CloudUserViewModel = viewModel(
                                key = activeUser.uid,
                                factory = CloudUserViewModel.provideFactory(
                                    application = app,
                                    uid = activeUser.uid,
                                    displayName = activeUser.displayName ?: defaultUserName,
                                    photoUrl = activeUser.photoUrl?.toString() ?: ""
                                )
                            )
                            val scope = rememberCoroutineScope()
                            val context = LocalContext.current

                            RafeeqiAppShell(
                                viewModel = viewModel,
                                cloudViewModel = cloudViewModel,
                                uiState = uiState,
                                fallbackDisplayName = activeUser.displayName ?: defaultUserName,
                                accountEmail = activeUser.email ?: "",
                                onLockNow = { unlockedThisSession = false },
                                onSignOut = {
                                    scope.launch {
                                        withContext(NonCancellable) {
                                            runCatching {
                                                CredentialManager.create(context)
                                                    .clearCredentialState(ClearCredentialStateRequest())
                                            }
                                            auth.signOut()
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RafeeqiAppShell(
    viewModel: RafeeqiViewModel,
    cloudViewModel: CloudUserViewModel,
    uiState: RafeeqiUiState,
    fallbackDisplayName: String,
    accountEmail: String,
    onLockNow: () -> Unit,
    onSignOut: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val snackbarHostState = remember { SnackbarHostState() }

    val quranState by viewModel.quranUiState.collectAsStateWithLifecycle()
    val onThisDayState by viewModel.onThisDayState.collectAsStateWithLifecycle()
    val weatherState by viewModel.weatherState.collectAsStateWithLifecycle()
    val homeTelemetry by viewModel.homeFenceTelemetry.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val morseState by viewModel.morseState.collectAsStateWithLifecycle()
    val compassReading by viewModel.compassReading.collectAsStateWithLifecycle()
    val metalReading by viewModel.metalReading.collectAsStateWithLifecycle()
    val lightReading by viewModel.lightReading.collectAsStateWithLifecycle()

    val cloudAccount by cloudViewModel.userAccount.collectAsStateWithLifecycle()
    val todayPrayerLog by cloudViewModel.todayPrayerLog.collectAsStateWithLifecycle()
    val recentPrayerLogs by cloudViewModel.recentPrayerLogs.collectAsStateWithLifecycle()
    val friendRequests by cloudViewModel.friendRequests.collectAsStateWithLifecycle()
    val friendSearchState by cloudViewModel.friendSearchState.collectAsStateWithLifecycle()
    val gameMatches by cloudViewModel.gameMatches.collectAsStateWithLifecycle()
    val feedbackMessage by cloudViewModel.feedbackMessage.collectAsStateWithLifecycle()

    LaunchedEffect(cloudAccount?.totalTasbeeh) {
        val cloudTotal = cloudAccount?.totalTasbeeh ?: 0
        if (cloudTotal > uiState.preferences.tasbeehTotal) {
            viewModel.syncTasbeehFromCloud(cloudTotal)
        }
    }

    LaunchedEffect(feedbackMessage) {
        val msg = feedbackMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        cloudViewModel.clearFeedback()
    }

    val navTabs = listOf(
        GlassNavTab(ROUTE_CALENDAR, tr("الرزنامة", "Almanac"), Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_calendar_tab"),
        GlassNavTab(ROUTE_QURAN, tr("القرآن", "Quran"), Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "nav_quran_tab"),
        GlassNavTab(ROUTE_WORSHIP, tr("العبادات", "Worship"), Icons.Filled.Mosque, Icons.Outlined.Mosque, "nav_worship_tab"),
        GlassNavTab(ROUTE_GAMES, tr("الألعاب", "Games"), Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports, "nav_games_tab"),
        GlassNavTab(ROUTE_TOOLS, tr("الأدوات", "Tools"), Icons.Filled.Build, Icons.Outlined.Build, "nav_tools_tab")
    )

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val resolvedName = cloudAccount?.displayName?.ifBlank { fallbackDisplayName } ?: fallbackDisplayName

    if (uiState.preferencesLoaded && !uiState.preferences.hasSelectedGovernorate) {
        GovernoratePickerSheet(
            selectedGovernorate = uiState.preferences.governorate,
            onSelect = { gov -> viewModel.setGovernorate(gov) },
            onDismiss = { viewModel.setGovernorate(uiState.preferences.governorate) }
        )
    }

    LiquidGlassBackdrop(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                containerColor = Color.Transparent,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        if (useRail) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
                            ) {
                                navTabs.forEach { tab ->
                                    val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateToTab(tab.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = tab.label,
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        },
                                        modifier = Modifier.testTag(tab.testTag)
                                    )
                                }
                            }
                        }

                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_CALENDAR,
                            modifier = Modifier.weight(1f)
                        ) {
                            composable(ROUTE_CALENDAR) {
                                CalendarHubScreen(
                                    uiState = uiState,
                                    onThisDayState = onThisDayState,
                                    weatherState = weatherState,
                                    todayPrayerLog = todayPrayerLog,
                                    userDisplayName = resolvedName,
                                    onRefreshFeed = viewModel::refreshTodayFeed,
                                    onRefreshWeather = { viewModel.refreshWeather(true) },
                                    onOpenWorshipTab = { navigateToTab(ROUTE_WORSHIP) },
                                    onLockAppNow = onLockNow,
                                    onStepDay = viewModel::stepDay,
                                    onGoToToday = viewModel::goToToday,
                                    onSelectGovernorate = viewModel::setGovernorate,
                                    onStepMonth = viewModel::stepMonth,
                                    onJumpMonthToToday = viewModel::jumpMonthToToday,
                                    onSelectDate = viewModel::selectDate
                                )
                            }
                            composable(ROUTE_QURAN) {
                                QuranAndTajweedHubScreen(
                                    quranState = quranState,
                                    audioState = audioState,
                                    lastReadSurah = uiState.preferences.lastReadSurah,
                                    numeralStyle = uiState.preferences.numeralStyle,
                                    onOpenSurah = viewModel::openSurah,
                                    onCloseSurah = viewModel::closeSurahReader,
                                    onToggleInlineTafsir = viewModel::toggleInlineTafsir,
                                    onAdjustFontSize = viewModel::adjustQuranFontSize,
                                    onTogglePlaySurah = viewModel::togglePlaySurah,
                                    onSelectReciter = viewModel::selectReciter,
                                    onSeekAudio = viewModel::seekAudio
                                )
                            }
                            composable(ROUTE_WORSHIP) {
                                WorshipHubScreen(
                                    numeralStyle = uiState.preferences.numeralStyle,
                                    todayPrayerLog = todayPrayerLog,
                                    recentPrayerLogs = recentPrayerLogs,
                                    tasbeehTotal = uiState.preferences.tasbeehTotal,
                                    tasbeehSession = uiState.preferences.tasbeehSession,
                                    tasbeehPresetIndex = uiState.preferences.tasbeehPresetIndex,
                                    onSetPrayerStatus = cloudViewModel::setPrayerStatus,
                                    onIncrementTasbeeh = {
                                        viewModel.incrementTasbeeh { newTotal ->
                                            cloudViewModel.syncTasbeehTotal(newTotal)
                                        }
                                    },
                                    onResetTasbeehSession = viewModel::resetTasbeehSession,
                                    onSelectTasbeehPreset = viewModel::selectTasbeehPreset
                                )
                            }
                            composable(ROUTE_GAMES) {
                                GamesArenaScreen(
                                    myUid = cloudViewModel.uid,
                                    myFriendCode = cloudAccount?.friendCode?.ifBlank { cloudViewModel.myFriendCode }
                                        ?: cloudViewModel.myFriendCode,
                                    friendRequests = friendRequests,
                                    friendSearchState = friendSearchState,
                                    matches = gameMatches,
                                    onSearchFriendByCode = cloudViewModel::searchFriendByCode,
                                    onSendFriendRequest = cloudViewModel::sendFriendRequest,
                                    onRespondFriendRequest = cloudViewModel::respondFriendRequest,
                                    onRemoveFriend = cloudViewModel::removeFriend,
                                    onChallengeFriend = cloudViewModel::challengeFriend,
                                    onSubmitMove = cloudViewModel::submitGameMove,
                                    onResignMatch = cloudViewModel::resignGameMatch,
                                    onDeleteMatch = cloudViewModel::deleteFinishedMatch
                                )
                            }
                            composable(ROUTE_TOOLS) {
                                ToolsHubScreen(
                                    uiState = uiState,
                                    weatherState = weatherState,
                                    homeTelemetry = homeTelemetry,
                                    userDisplayName = resolvedName,
                                    userFriendCode = cloudAccount?.friendCode ?: cloudViewModel.myFriendCode,
                                    accountUid = cloudViewModel.uid,
                                    accountEmail = accountEmail,
                                    compassReading = compassReading,
                                    metalReading = metalReading,
                                    lightReading = lightReading,
                                    morseState = morseState,
                                    onRefreshWeather = { viewModel.refreshWeather(true) },
                                    onSetCompassActive = viewModel::setCompassActive,
                                    onSetMetalActive = viewModel::setMetalActive,
                                    onCalibrateMetal = viewModel::calibrateMetal,
                                    onSetLightActive = viewModel::setLightActive,
                                    onRefreshLocation = viewModel::refreshDeviceLocation,
                                    onClearCustomLocation = viewModel::clearCustomCoordinates,
                                    onEncodeMorsePreview = viewModel::encodeMorsePreview,
                                    onStartMorse = viewModel::startMorse,
                                    onStopMorse = viewModel::stopMorse,
                                    onSaveHomeLocation = {
                                        viewModel.saveCurrentLocationAsHome { lat, lng ->
                                            cloudViewModel.syncHomeLocation(lat, lng, true)
                                        }
                                    },
                                    onToggleHomeAlerts = viewModel::toggleHomeAlerts,
                                    onCheckHomeNow = viewModel::checkHomeProximityNow,
                                    onClearHomeLocation = {
                                        viewModel.clearHomeLocation {
                                            cloudViewModel.syncHomeLocation(0.0, 0.0, false)
                                        }
                                    },
                                    onEnablePinLock = viewModel::enableAppPin,
                                    onDisablePinLock = viewModel::disableAppPin,
                                    onSignOut = onSignOut,
                                    onSetLanguage = viewModel::setLanguage,
                                    onSetConverterDirection = viewModel::setConverterDirection,
                                    onStepGregorianConverter = viewModel::updateGregorianConverter,
                                    onSetGregorianMonth = viewModel::setGregorianConverterMonth,
                                    onStepHijriConverter = viewModel::updateHijriConverter,
                                    onSetHijriMonth = viewModel::setHijriConverterMonth,
                                    onOpenDateInAlmanac = { date ->
                                        viewModel.selectDate(date)
                                        navigateToTab(ROUTE_CALENDAR)
                                    },
                                    onSelectGovernorate = viewModel::setGovernorate,
                                    onSetHijriOffset = viewModel::setHijriOffset,
                                    onSetWeekStartDay = viewModel::setWeekStartDay,
                                    onSetNumeralStyle = viewModel::setNumeralStyle,
                                    onSetThemeMode = viewModel::setThemeMode
                                )
                            }
                        }
                    }

                    if (!useRail) {
                        val selectedRoute = navTabs.firstOrNull { tab ->
                            currentDestination?.hierarchy?.any { it.route == tab.route } == true
                        }?.route
                        LiquidGlassNavBar(
                            tabs = navTabs,
                            selectedRoute = selectedRoute,
                            onSelectRoute = navigateToTab,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .windowInsetsPadding(WindowInsets(0))
                        )
                    }
                }
            }
        }
    }
}
