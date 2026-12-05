package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.MatchEntity
import com.example.ui.BeLwezerViewModel
import com.example.ui.MainTab
import com.example.ui.SecondaryScreen
import com.example.ui.components.AdminAuthDialog
import com.example.ui.components.BeLwezerBottomBar
import com.example.ui.components.BeLwezerNavRail
import com.example.ui.components.ChangeAdminPasswordDialog
import com.example.ui.components.CreateAdDialog
import com.example.ui.components.CreateClubDialog
import com.example.ui.components.CreateLeagueDialog
import com.example.ui.components.CreateNoticeDialog
import com.example.ui.components.CreateOfficialMatchModal
import com.example.ui.components.CreatePlayerDialog
import com.example.ui.components.CreateSupportTicketDialog
import com.example.ui.components.EditPlayerStatsDialog
import com.example.ui.components.SubmitPaymentProofDialog
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AdsScreen
import com.example.ui.screens.ClubsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveMatchScreen
import com.example.ui.screens.MatchesScreen
import com.example.ui.screens.NoticesScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.SupportScreen
import com.example.ui.theme.BeLwezerTheme
import com.example.ui.theme.GoldBright
import com.example.ui.theme.IvoryText
import com.example.ui.theme.PitchCardElevated
import com.example.ui.theme.PitchDeep
import com.example.ui.theme.PitchObsidian

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            BeLwezerTheme {
                BeLwezerApp()
            }
        }
    }
}

@Composable
fun BeLwezerApp(
    viewModel: BeLwezerViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val activeMatchId by viewModel.activeMatchId.collectAsStateWithLifecycle()
    val activeMatchLineup by viewModel.activeMatchLineup.collectAsStateWithLifecycle()
    val activeMatchEvents by viewModel.activeMatchEvents.collectAsStateWithLifecycle()
    val activeMatchPhotos by viewModel.activeMatchPhotos.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showCreateMatch by remember { mutableStateOf(false) }
    var prefillHomeClub by remember { mutableStateOf<String?>(null) }
    var showCreatePlayer by remember { mutableStateOf(false) }
    var selectedPlayerId by remember { mutableStateOf<Long?>(null) }
    var showCreateClub by remember { mutableStateOf(false) }
    var showCreateNotice by remember { mutableStateOf(false) }
    var showCreateAd by remember { mutableStateOf(false) }
    var showSubmitProof by remember { mutableStateOf(false) }
    var showCreateLeague by remember { mutableStateOf(false) }
    var showCreateTicket by remember { mutableStateOf(false) }
    var showAdminLoginDialog by remember { mutableStateOf(false) }
    var showChangeAdminPasswordDialog by remember { mutableStateOf(false) }

    val activeMatch: MatchEntity? = remember(activeMatchId, state.matches) {
        state.matches.firstOrNull { it.id == activeMatchId }
    }
    val selectedPlayer = remember(selectedPlayerId, state.players) {
        state.players.firstOrNull { it.id == selectedPlayerId }
    }
    val availableLeagues = remember(state.leagueLicenses, state.clubs, state.matches) {
        (state.leagueLicenses.map { it.name } +
            state.clubs.map { it.championship } +
            state.matches.map { it.championship } +
            listOf("Liga BE-Lwezer"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
    }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    // Handle back navigation smoothly from secondary screens and non-Home tabs
    BackHandler(enabled = state.secondaryScreen != SecondaryScreen.NONE || state.currentTab != MainTab.HOME) {
        if (state.secondaryScreen != SecondaryScreen.NONE) {
            viewModel.closeSecondary()
        } else {
            viewModel.selectTab(MainTab.HOME)
        }
    }

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(PitchDeep, PitchObsidian, PitchObsidian)
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
    ) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = PitchCardElevated,
                        contentColor = IvoryText,
                        actionColor = GoldBright
                    )
                }
            },
            bottomBar = {
                if (!useNavRail) {
                    BeLwezerBottomBar(
                        currentTab = state.currentTab,
                        unreadNoticesCount = state.unreadNoticesCount,
                        onSelectTab = viewModel::selectTab
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    BeLwezerNavRail(
                        currentTab = state.currentTab,
                        unreadNoticesCount = state.unreadNoticesCount,
                        onSelectTab = viewModel::selectTab,
                        modifier = Modifier.statusBarsPadding()
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .statusBarsPadding(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val activeKey: Any = if (state.secondaryScreen != SecondaryScreen.NONE) {
                        state.secondaryScreen
                    } else {
                        state.currentTab
                    }

                    Crossfade(
                        targetState = activeKey,
                        label = "screenCrossfade",
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 860.dp)
                    ) { destination ->
                        when (destination) {
                            SecondaryScreen.ADMIN -> {
                                if (state.isAdminAuthenticated) {
                                    AdminPanelScreen(
                                        state = state,
                                        onBack = viewModel::closeSecondary,
                                        onGrantOrSuspendEmail = viewModel::grantOrSuspendUserByEmail,
                                        onToggleUserLicense = viewModel::toggleUserLicense,
                                        onDeleteUserLicense = viewModel::deleteUserLicense,
                                        onRenewLeague = viewModel::renewLeague,
                                        onAddLeagueClick = { showCreateLeague = true },
                                        onSubmitProofClick = { showSubmitProof = true },
                                        onUpdateProofStatus = viewModel::updateProofStatus,
                                        onCopiedMessage = viewModel::showMessage
                                    )
                                }
                            }

                            SecondaryScreen.SUPPORT -> SupportScreen(
                                state = state,
                                onBack = viewModel::closeSecondary,
                                onFilterChange = viewModel::setSupportFilter,
                                onNewTicketClick = { showCreateTicket = true },
                                onReplyTicket = viewModel::replySupportTicket,
                                onDeleteTicket = viewModel::deleteSupportTicket
                            )

                            SecondaryScreen.PROFILE -> ProfileScreen(
                                state = state,
                                onBack = viewModel::closeSecondary,
                                onSaveProfile = viewModel::updateProfile,
                                onAvatarPicked = viewModel::saveAvatarFromUri,
                                onAvatarCaptured = viewModel::saveAvatarFromBitmap,
                                onCustomEmblemPicked = viewModel::saveCustomEmblemFromUri,
                                onRequestAdminLogin = { showAdminLoginDialog = true },
                                onChangeAdminPasswordClick = { showChangeAdminPasswordDialog = true },
                                onLogoutAdmin = viewModel::logoutAdmin,
                                onOpenAdminPanel = { viewModel.openSecondary(SecondaryScreen.ADMIN) },
                                onUpdateScriptUrl = viewModel::updateGoogleScriptUrl,
                                onRefreshSheets = { viewModel.refreshFromGoogleSheets(showToast = true) },
                                onPushSheets = viewModel::pushToGoogleSheetsNow,
                                onNotify = viewModel::showMessage
                            )

                            SecondaryScreen.LIVE_MATCH -> {
                                activeMatch?.let { match ->
                                    LiveMatchScreen(
                                        match = match,
                                        lineup = activeMatchLineup,
                                        events = activeMatchEvents,
                                        photos = activeMatchPhotos,
                                        onBack = viewModel::closeSecondary,
                                        onToggleEnroll = { viewModel.toggleEnrollment(match) },
                                        onPersistClock = { secs, added, period ->
                                            viewModel.updateMatchClockState(
                                                match = match,
                                                elapsedSeconds = secs,
                                                addedMinutes = added,
                                                periodLabel = period
                                            )
                                        },
                                        onToggleLiveBroadcast = { viewModel.toggleLiveBroadcast(match) },
                                        onQuickEvent = { side, type, playerName, detail, incScore, secs ->
                                            viewModel.addQuickMatchEvent(
                                                match = match,
                                                teamSide = side,
                                                eventType = type,
                                                playerName = playerName,
                                                detail = detail,
                                                incrementScore = incScore,
                                                elapsedSeconds = secs
                                            )
                                        },
                                        onYellowCard = { player, secs ->
                                            viewModel.giveYellowCard(match, player, secs)
                                        },
                                        onRedCard = { player, secs ->
                                            viewModel.giveRedCard(match, player, secs)
                                        },
                                        onAddGoal = { player, secs ->
                                            viewModel.addGoalForLineupPlayer(match, player, secs)
                                        },
                                        onAddAssist = { player, secs ->
                                            viewModel.addAssistForLineupPlayer(match, player, secs)
                                        },
                                        onSwapStarterWithSub = { starter, sub, secs ->
                                            viewModel.swapStarterWithSub(match, starter, sub, secs)
                                        },
                                        onMoveToBench = { starter, secs ->
                                            viewModel.movePlayerToBench(match, starter, secs)
                                        },
                                        onPromoteSubToSlot = { sub, slot, secs ->
                                            viewModel.promoteSubToSlot(match, sub, slot, secs)
                                        },
                                        onAddManualSub = { side, name, number, position ->
                                            viewModel.addManualSubToMatch(match.id, side, name, number, position)
                                        },
                                        onToggleFeePaid = viewModel::toggleLineupPlayerFeePaid,
                                        onAddSnapshotUri = { uri ->
                                            viewModel.addMatchSnapshotFromUri(match.id, uri)
                                        },
                                        onDeleteSnapshot = viewModel::deleteMatchSnapshot,
                                        onFinalizeMatch = { secs, mvp ->
                                            viewModel.finalizeLiveMatch(match, secs, mvp)
                                        },
                                        onDeleteMatch = {
                                            viewModel.deleteMatch(match)
                                            viewModel.closeSecondary()
                                        },
                                        isAdmin = state.isAdminAuthenticated,
                                        isSyncing = state.isSyncing,
                                        isSheetsConfigured = state.isSheetsConfigured,
                                        onRefreshClick = { viewModel.refreshFromGoogleSheets(showToast = true) }
                                    )
                                }
                            }

                            MainTab.HOME -> HomeScreen(
                                state = state,
                                onCreateMatchClick = {
                                    prefillHomeClub = null
                                    showCreateMatch = true
                                },
                                onSelectDate = viewModel::selectDate,
                                onSelectSubTab = viewModel::selectHomeSubTab,
                                onMatchClick = viewModel::openLiveMatch,
                                onToggleEnroll = viewModel::toggleEnrollment,
                                onOpenRanking = { cat ->
                                    viewModel.selectRanking(cat)
                                    viewModel.selectTab(MainTab.STATS)
                                },
                                onOpenTab = viewModel::selectTab,
                                onOpenSecondary = viewModel::openSecondary,
                                onRefreshClick = { viewModel.refreshFromGoogleSheets(showToast = true) },
                                onRequestAdminLogin = { showAdminLoginDialog = true },
                                onLogoutAdmin = viewModel::logoutAdmin
                            )

                            MainTab.MATCHES -> MatchesScreen(
                                state = state,
                                onSearchChange = viewModel::setMatchesSearchQuery,
                                onStatusFilterChange = viewModel::setMatchesStatusFilter,
                                onCreateMatchClick = {
                                    prefillHomeClub = null
                                    showCreateMatch = true
                                },
                                onMatchClick = viewModel::openLiveMatch,
                                onToggleEnroll = viewModel::toggleEnrollment
                            )

                            MainTab.STATS -> StatsScreen(
                                state = state,
                                onChampionshipFilterChange = viewModel::setStatsChampionshipFilter,
                                onSearchChange = viewModel::setStatsSearchQuery,
                                onSelectRanking = viewModel::selectRanking,
                                onAddScorerClick = { showCreatePlayer = true },
                                onPlayerClick = { selectedPlayerId = it.id }
                            )

                            MainTab.CLUBS -> ClubsScreen(
                                state = state,
                                onChampionshipFilterChange = viewModel::setClubChampionshipFilter,
                                onLocationFilterChange = viewModel::setClubLocationFilter,
                                onAddClubClick = { showCreateClub = true },
                                onCreateMatchForClub = { club ->
                                    prefillHomeClub = club.name
                                    showCreateMatch = true
                                },
                                onToggleJoinClub = viewModel::toggleJoinClub,
                                onDeleteClub = viewModel::deleteClub
                            )

                            MainTab.NOTICES -> NoticesScreen(
                                state = state,
                                onFilterChange = viewModel::setNoticeFilter,
                                onAddNoticeClick = { showCreateNotice = true },
                                onToggleRead = viewModel::toggleNoticeRead,
                                onDeleteNotice = viewModel::deleteNotice
                            )

                            MainTab.ADS -> AdsScreen(
                                state = state,
                                onFilterChange = viewModel::setAdFilter,
                                onAddAdClick = { showCreateAd = true },
                                onDeleteAd = viewModel::deleteAd
                            )
                        }
                    }
                }
            }
        }
    }

    // Admin-only Modal Dialogs (defense-in-depth: blocked in Spectator Mode)
    if (state.isAdminAuthenticated) {
        if (showCreateMatch) {
        CreateOfficialMatchModal(
            weekDays = state.weekDays,
            clubs = state.clubs,
            registeredPlayers = state.players,
            availableLeagues = availableLeagues,
            initialHomeClub = prefillHomeClub,
            onDismiss = {
                showCreateMatch = false
                prefillHomeClub = null
            },
            onCreateNewLeague = { name, location ->
                viewModel.addLeague(name, location, 8)
            },
            onCreateOfficialMatch = { champ, home, homePreset, away, awayPreset, mode, formation, homeLineup, awayLineup, dateIso, time, field, hood, priceMzn, maxP, notes ->
                viewModel.createOfficialMatch(
                    championship = champ,
                    homeClubName = home,
                    homeEmblemPreset = homePreset,
                    awayClubName = away,
                    awayEmblemPreset = awayPreset,
                    visitorMode = mode,
                    formation = formation,
                    homeLineup = homeLineup,
                    awayLineup = awayLineup,
                    dateIso = dateIso,
                    timeLabel = time,
                    fieldName = field,
                    neighborhood = hood,
                    priceMzn = priceMzn,
                    maxPlayers = maxP,
                    notes = notes
                )
                showCreateMatch = false
                prefillHomeClub = null
            }
        )
    }

    if (showCreatePlayer) {
        CreatePlayerDialog(
            clubs = state.clubs,
            onDismiss = { showCreatePlayer = false },
            onConfirm = { name, nick, pos, club, champ, shirt, matches, goals, assists, draws, mvp ->
                viewModel.createPlayer(name, nick, pos, club, champ, shirt, matches, goals, assists, draws, mvp)
                showCreatePlayer = false
            }
        )
    }

    selectedPlayer?.let { player ->
        EditPlayerStatsDialog(
            player = player,
            onDismiss = { selectedPlayerId = null },
            onAdjust = { g, a, d, mvp, j -> viewModel.adjustPlayerStat(player, g, a, d, mvp, j) },
            onDelete = {
                viewModel.deletePlayer(player)
                selectedPlayerId = null
            }
        )
    }

    if (showCreateClub) {
        CreateClubDialog(
            onDismiss = { showCreateClub = false },
            onConfirm = { name, code, hood, champ, president, coach, preset, members ->
                viewModel.createClub(name, code, hood, champ, president, coach, preset, members)
                showCreateClub = false
            }
        )
    }

    if (showCreateNotice) {
        CreateNoticeDialog(
            defaultAuthor = state.profile.name,
            onDismiss = { showCreateNotice = false },
            onConfirm = { title, body, cat, author, pinned ->
                viewModel.createNotice(title, body, cat, author, pinned)
                showCreateNotice = false
            }
        )
    }

    if (showCreateAd) {
        CreateAdDialog(
            onDismiss = { showCreateAd = false },
            onConfirm = { title, subtitle, sponsor, cat, badge, contact, address ->
                viewModel.createAd(title, subtitle, sponsor, cat, badge, contact, address)
                showCreateAd = false
            }
        )
    }

    if (showSubmitProof) {
        SubmitPaymentProofDialog(
            defaultEmail = state.profile.email,
            leagues = state.leagueLicenses.map { it.name },
            onDismiss = { showSubmitProof = false },
            onConfirm = { league, method, ref, email ->
                viewModel.submitPaymentProof(league, method, ref, email)
                showSubmitProof = false
            }
        )
    }

    if (showCreateLeague) {
        CreateLeagueDialog(
            onDismiss = { showCreateLeague = false },
            onConfirm = { name, loc, teams ->
                viewModel.addLeague(name, loc, teams)
                showCreateLeague = false
            }
        )
    }

    if (showCreateTicket) {
        CreateSupportTicketDialog(
            onDismiss = { showCreateTicket = false },
            onConfirm = { type, subject, message ->
                viewModel.submitSupportTicket(type, subject, message)
                showCreateTicket = false
            }
        )
    }
    } // end isAdminAuthenticated

    if (showAdminLoginDialog) {
        AdminAuthDialog(
            hasPasswordConfigured = state.hasAdminPasswordConfigured,
            onDismiss = { showAdminLoginDialog = false },
            onSetupPassword = viewModel::setupAdminPassword,
            onLogin = viewModel::loginAsAdmin
        )
    }

    if (showChangeAdminPasswordDialog && state.isAdminAuthenticated) {
        ChangeAdminPasswordDialog(
            onDismiss = { showChangeAdminPasswordDialog = false },
            onChangePassword = viewModel::changeAdminPassword
        )
    }
}
