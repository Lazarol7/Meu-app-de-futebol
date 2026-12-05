package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdEntity
import com.example.data.AdminAuthManager
import com.example.data.AppDatabase
import com.example.data.BeLwezerRepository
import com.example.data.CalendarDayItem
import com.example.data.ClubEntity
import com.example.data.DateUtils
import com.example.data.EmblemPresets
import com.example.data.GoogleSheetsSyncService
import com.example.data.ImageStorage
import com.example.data.SyncResult
import com.example.data.LeagueLicenseEntity
import com.example.data.MatchEntity
import com.example.data.MatchEventEntity
import com.example.data.MatchLineupPlayerEntity
import com.example.data.MatchPhotoEntity
import com.example.data.MatchStatus
import com.example.data.NoticeEntity
import com.example.data.PaymentProofEntity
import com.example.data.PlayerEntity
import com.example.data.SupportTicketEntity
import com.example.data.TacticalSlot
import com.example.data.TacticsConfig
import com.example.data.UserLicenseEntity
import com.example.data.UserProfileEntity
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainTab(val label: String, val fullLabel: String, val route: String) {
    HOME("Início", "Início", "route_home"),
    MATCHES("Partidas", "Partidas", "route_matches"),
    STATS("Estatíst.", "Estatísticas", "route_stats"),
    CLUBS("Clubes", "Clubes", "route_clubs"),
    NOTICES("Avisos", "Avisos", "route_notices"),
    ADS("Anúncios", "Anúncios", "route_ads")
}

enum class SecondaryScreen(val title: String) {
    NONE(""),
    ADMIN("Gestão & Mensalidades"),
    SUPPORT("Ouvidoria & Suporte"),
    PROFILE("Perfil do Jogador"),
    LIVE_MATCH("Gestão da Partida")
}

data class DraftLineupSlot(
    val slotIndex: Int,
    val shirtNumber: Int,
    val name: String,
    val shortCode: String,
    val fullPosition: String
)

enum class HomeMatchSubTab(val label: String) {
    ALL("Todos os Jogos"),
    OPEN("Inscrições Abertas"),
    TODAY("Hoje")
}

enum class RankingCategory(val shortLabel: String, val title: String, val metricLabel: String) {
    GOALS("Golos", "Artilharia • Golos", "Golos"),
    ASSISTS("Assist.", "Garçons • Assistências", "Assist."),
    G_PLUS("G+", "Participações (G+)", "G+"),
    DRAWS("E", "Empates (E)", "E"),
    MVP("MVP", "Melhor em Campo", "MVP")
}

data class MonthlyPerfPoint(
    val monthLabel: String,
    val goals: Int,
    val assists: Int
)

data class BeLwezerUiState(
    val currentTab: MainTab = MainTab.HOME,
    val secondaryScreen: SecondaryScreen = SecondaryScreen.NONE,
    val weekDays: List<CalendarDayItem> = DateUtils.buildCenteredWeek(2, 4),
    val todayIso: String = DateUtils.dateIsoWithOffset(0),
    val selectedDateIso: String? = null,
    val homeSubTab: HomeMatchSubTab = HomeMatchSubTab.ALL,
    val matchesStatusFilter: String = "ALL",
    val matchesSearchQuery: String = "",
    // Stats filters
    val statsChampionshipFilter: String = "TODOS",
    val statsSearchQuery: String = "",
    val selectedRanking: RankingCategory = RankingCategory.GOALS,
    // Clubs filters
    val clubChampionshipFilter: String = "TODOS",
    val clubLocationFilter: String = "TODOS",
    // Notices & Ads filters
    val noticeCategoryFilter: String = "TODAS",
    val adCategoryFilter: String = "TODOS",
    // Support filter
    val supportStatusFilter: String = "TODAS",
    // Persisted Room data
    val profile: UserProfileEntity = UserProfileEntity(),
    val matches: List<MatchEntity> = emptyList(),
    val players: List<PlayerEntity> = emptyList(),
    val clubs: List<ClubEntity> = emptyList(),
    val notices: List<NoticeEntity> = emptyList(),
    val ads: List<AdEntity> = emptyList(),
    val userLicenses: List<UserLicenseEntity> = emptyList(),
    val leagueLicenses: List<LeagueLicenseEntity> = emptyList(),
    val paymentProofs: List<PaymentProofEntity> = emptyList(),
    val supportTickets: List<SupportTicketEntity> = emptyList(),
    val isAdminAuthenticated: Boolean = false,
    val hasAdminPasswordConfigured: Boolean = false,
    val isSheetsConfigured: Boolean = false,
    val sheetsScriptUrl: String = "",
    val isSyncing: Boolean = false,
    val lastSyncLabel: String = "",
    val isLoading: Boolean = true,
    val snackbarMessage: String? = null
) {
    val unreadNoticesCount: Int get() = notices.count { !it.isRead }
    val pendingTicketsCount: Int get() = supportTickets.count { it.status == "PENDENTE" }
    val pendingProofsCount: Int get() = paymentProofs.count { it.status == "PENDENTE" }
    val openMatchesCount: Int get() = matches.count { it.status == MatchStatus.OPEN }
    val finishedMatchesCount: Int get() = matches.count { it.status == MatchStatus.FINISHED }
    val todayMatchesCount: Int get() = matches.count { it.dateIso == todayIso }

    val availableChampionships: List<String>
        get() = (clubs.map { it.championship } + players.map { it.championship } + leagueLicenses.map { it.name })
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .sorted()

    val availableLocations: List<String>
        get() = clubs.map { it.neighborhood.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .sorted()

    val topScorer: PlayerEntity? get() = players.maxByOrNull { it.goals * 100 + it.assists }
    val topAssister: PlayerEntity? get() = players.maxByOrNull { it.assists * 100 + it.goals }
    val topGPlus: PlayerEntity? get() = players.maxByOrNull { it.gPlus * 100 + it.mvpCount }
    val topDraws: PlayerEntity? get() = players.maxByOrNull { it.draws * 100 + it.matchesPlayed }
    val topMvp: PlayerEntity? get() = players.maxByOrNull { it.mvpCount * 100 + it.gPlus }

    val filteredHomeMatches: List<MatchEntity>
        get() = matches.filter { match ->
            val matchesDate = when {
                homeSubTab == HomeMatchSubTab.TODAY -> match.dateIso == todayIso
                selectedDateIso != null -> match.dateIso == selectedDateIso
                else -> true
            }
            val matchesSubTab = when (homeSubTab) {
                HomeMatchSubTab.ALL -> true
                HomeMatchSubTab.OPEN -> match.status == MatchStatus.OPEN
                HomeMatchSubTab.TODAY -> match.dateIso == todayIso
            }
            matchesDate && matchesSubTab
        }.sortedWith(
            compareBy<MatchEntity> {
                when (it.status) {
                    MatchStatus.OPEN -> 0
                    MatchStatus.SCHEDULED -> 1
                    else -> 2
                }
            }.thenBy { it.dateIso }.thenBy { it.timeLabel }
        )

    val filteredMatchesTab: List<MatchEntity>
        get() = matches.filter { match ->
            val statusOk = matchesStatusFilter == "ALL" || match.status == matchesStatusFilter
            val q = matchesSearchQuery.trim().lowercase()
            val queryOk = q.isEmpty() ||
                match.title.lowercase().contains(q) ||
                match.homeClubName.lowercase().contains(q) ||
                match.awayClubName.lowercase().contains(q) ||
                match.fieldName.lowercase().contains(q) ||
                match.championship.lowercase().contains(q) ||
                match.format.lowercase().contains(q)
            statusOk && queryOk
        }.sortedWith(
            compareBy<MatchEntity> {
                when (it.status) {
                    MatchStatus.OPEN -> 0
                    MatchStatus.SCHEDULED -> 1
                    else -> 2
                }
            }.thenBy { it.dateIso }.thenBy { it.timeLabel }
        )

    // Stats computed by championship filter
    val statsFilteredPlayersBase: List<PlayerEntity>
        get() = if (statsChampionshipFilter == "TODOS") players
        else players.filter { it.championship.equals(statsChampionshipFilter, ignoreCase = true) }

    val statsTotalGoals: Int get() = statsFilteredPlayersBase.sumOf { it.goals }
    val statsTotalAssists: Int get() = statsFilteredPlayersBase.sumOf { it.assists }
    val statsMatchesCount: Int
        get() {
            val fromMatches = matches.count {
                it.status == MatchStatus.FINISHED &&
                    (statsChampionshipFilter == "TODOS" || it.championship.equals(statsChampionshipFilter, ignoreCase = true))
            }
            val fromPlayers = statsFilteredPlayersBase.maxOfOrNull { it.matchesPlayed } ?: 0
            return maxOf(fromMatches, fromPlayers)
        }

    val statsGoalsPerMatch: Float
        get() = if (statsMatchesCount > 0) statsTotalGoals.toFloat() / statsMatchesCount.toFloat() else 0f

    val podiumTopThree: List<PlayerEntity>
        get() = statsFilteredPlayersBase
            .sortedWith(compareByDescending<PlayerEntity> { it.goals }.thenByDescending { it.assists })
            .take(3)

    val rankedPlayers: List<PlayerEntity>
        get() {
            val q = statsSearchQuery.trim().lowercase()
            val searched = statsFilteredPlayersBase.filter { p ->
                q.isEmpty() ||
                    p.name.lowercase().contains(q) ||
                    p.nickname.lowercase().contains(q) ||
                    p.clubName.lowercase().contains(q) ||
                    p.position.lowercase().contains(q)
            }
            return when (selectedRanking) {
                RankingCategory.GOALS -> searched.sortedWith(
                    compareByDescending<PlayerEntity> { it.goals }.thenByDescending { it.assists }
                )
                RankingCategory.ASSISTS -> searched.sortedWith(
                    compareByDescending<PlayerEntity> { it.assists }.thenByDescending { it.goals }
                )
                RankingCategory.G_PLUS -> searched.sortedWith(
                    compareByDescending<PlayerEntity> { it.gPlus }.thenByDescending { it.mvpCount }
                )
                RankingCategory.DRAWS -> searched.sortedWith(
                    compareByDescending<PlayerEntity> { it.draws }.thenByDescending { it.gPlus }
                )
                RankingCategory.MVP -> searched.sortedWith(
                    compareByDescending<PlayerEntity> { it.mvpCount }.thenByDescending { it.gPlus }
                )
            }
        }

    val monthlyPerformance: List<MonthlyPerfPoint>
        get() {
            val totalG = statsTotalGoals.coerceAtLeast(6)
            val totalA = statsTotalAssists.coerceAtLeast(4)
            val weightsG = listOf(0.11f, 0.14f, 0.17f, 0.16f, 0.20f, 0.22f)
            val weightsA = listOf(0.12f, 0.13f, 0.18f, 0.15f, 0.19f, 0.23f)
            val months = listOf("Jul", "Ago", "Set", "Out", "Nov", "Dez")
            return months.indices.map { i ->
                MonthlyPerfPoint(
                    monthLabel = months[i],
                    goals = (totalG * weightsG[i]).toInt().coerceAtLeast(1),
                    assists = (totalA * weightsA[i]).toInt().coerceAtLeast(1)
                )
            }
        }

    val filteredClubs: List<ClubEntity>
        get() = clubs.filter { c ->
            val champOk = clubChampionshipFilter == "TODOS" ||
                c.championship.equals(clubChampionshipFilter, ignoreCase = true)
            val locOk = clubLocationFilter == "TODOS" ||
                c.neighborhood.equals(clubLocationFilter, ignoreCase = true)
            champOk && locOk
        }

    val filteredNotices: List<NoticeEntity>
        get() = when (noticeCategoryFilter) {
            "TODAS" -> notices
            else -> notices.filter { it.category.equals(noticeCategoryFilter, ignoreCase = true) }
        }

    val filteredAds: List<AdEntity>
        get() = if (adCategoryFilter == "TODOS") ads
        else ads.filter { it.category.equals(adCategoryFilter, ignoreCase = true) }

    val filteredSupportTickets: List<SupportTicketEntity>
        get() = when (supportStatusFilter) {
            "PENDENTES" -> supportTickets.filter { it.status == "PENDENTE" }
            "RESPONDIDAS" -> supportTickets.filter { it.status == "RESPONDIDA" }
            else -> supportTickets
        }

    fun matchCountForDate(dateIso: String): Int = matches.count { it.dateIso == dateIso }
}

private data class UiFilters(
    val currentTab: MainTab = MainTab.HOME,
    val secondaryScreen: SecondaryScreen = SecondaryScreen.NONE,
    val selectedDateIso: String? = null,
    val homeSubTab: HomeMatchSubTab = HomeMatchSubTab.ALL,
    val matchesStatusFilter: String = "ALL",
    val matchesSearchQuery: String = "",
    val statsChampionshipFilter: String = "TODOS",
    val statsSearchQuery: String = "",
    val selectedRanking: RankingCategory = RankingCategory.GOALS,
    val clubChampionshipFilter: String = "TODOS",
    val clubLocationFilter: String = "TODOS",
    val noticeCategoryFilter: String = "TODAS",
    val adCategoryFilter: String = "TODOS",
    val supportStatusFilter: String = "TODAS",
    val isAdminAuthenticated: Boolean = false,
    val hasAdminPasswordConfigured: Boolean = false,
    val isSheetsConfigured: Boolean = false,
    val sheetsScriptUrl: String = "",
    val isSyncing: Boolean = false,
    val lastSyncLabel: String = "",
    val isReady: Boolean = false,
    val snackbarMessage: String? = null
)

class BeLwezerViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BeLwezerRepository(AppDatabase.getInstance(application))
    private val adminAuth = AdminAuthManager(application)
    private val sheetsSync = GoogleSheetsSyncService(application)
    private var autoPushJob: Job? = null
    @Volatile
    private var isApplyingRemoteSnapshot = false

    private val initialHasPassword = runCatching { adminAuth.hasPasswordConfigured() }.getOrDefault(false)
    private val initialSheetsConfigured = runCatching { sheetsSync.isConfigured() }.getOrDefault(false)
    private val initialSheetsUrl = runCatching { sheetsSync.getActiveScriptUrl() }.getOrDefault("")

    private val filters = MutableStateFlow(
        UiFilters(
            isAdminAuthenticated = false,
            hasAdminPasswordConfigured = initialHasPassword,
            isSheetsConfigured = initialSheetsConfigured,
            sheetsScriptUrl = initialSheetsUrl
        )
    )
    private val weekDays = DateUtils.buildCenteredWeek(2, 4)
    private val todayIso = DateUtils.dateIsoWithOffset(0)

    private val coreDataFlow = combine(
        repository.matches,
        repository.players,
        repository.clubs,
        repository.notices,
        repository.ads
    ) { matches, players, clubs, notices, ads ->
        CoreDataBundle(matches, players, clubs, notices, ads)
    }.catch { t ->
        Log.e("BeLwezerViewModel", "Erro ao observar dados principais", t)
        emit(CoreDataBundle(emptyList(), emptyList(), emptyList(), emptyList(), emptyList()))
    }

    private val extraDataFlow = combine(
        repository.profile,
        repository.userLicenses,
        repository.leagueLicenses,
        repository.paymentProofs,
        repository.supportTickets
    ) { profile, userLic, leagueLic, proofs, tickets ->
        ExtraDataBundle(profile, userLic, leagueLic, proofs, tickets)
    }.catch { t ->
        Log.e("BeLwezerViewModel", "Erro ao observar dados secundários", t)
        emit(ExtraDataBundle(UserProfileEntity(), emptyList(), emptyList(), emptyList(), emptyList()))
    }

    val uiState: StateFlow<BeLwezerUiState> = combine(
        filters,
        coreDataFlow,
        extraDataFlow
    ) { f, core, extra ->
        BeLwezerUiState(
            currentTab = f.currentTab,
            secondaryScreen = f.secondaryScreen,
            weekDays = weekDays,
            todayIso = todayIso,
            selectedDateIso = f.selectedDateIso,
            homeSubTab = f.homeSubTab,
            matchesStatusFilter = f.matchesStatusFilter,
            matchesSearchQuery = f.matchesSearchQuery,
            statsChampionshipFilter = f.statsChampionshipFilter,
            statsSearchQuery = f.statsSearchQuery,
            selectedRanking = f.selectedRanking,
            clubChampionshipFilter = f.clubChampionshipFilter,
            clubLocationFilter = f.clubLocationFilter,
            noticeCategoryFilter = f.noticeCategoryFilter,
            adCategoryFilter = f.adCategoryFilter,
            supportStatusFilter = f.supportStatusFilter,
            profile = extra.profile,
            matches = core.matches,
            players = core.players,
            clubs = core.clubs,
            notices = core.notices,
            ads = core.ads,
            userLicenses = extra.userLicenses,
            leagueLicenses = extra.leagueLicenses,
            paymentProofs = extra.paymentProofs,
            supportTickets = extra.supportTickets,
            isAdminAuthenticated = f.isAdminAuthenticated,
            hasAdminPasswordConfigured = f.hasAdminPasswordConfigured,
            isSheetsConfigured = f.isSheetsConfigured,
            sheetsScriptUrl = f.sheetsScriptUrl,
            isSyncing = f.isSyncing,
            lastSyncLabel = f.lastSyncLabel,
            isLoading = !f.isReady,
            snackbarMessage = f.snackbarMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BeLwezerUiState(
            weekDays = weekDays,
            todayIso = todayIso,
            isAdminAuthenticated = false,
            hasAdminPasswordConfigured = initialHasPassword,
            isSheetsConfigured = initialSheetsConfigured,
            sheetsScriptUrl = initialSheetsUrl
        )
    )

    private val _activeMatchId = MutableStateFlow<Long?>(null)
    val activeMatchId: StateFlow<Long?> = _activeMatchId.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeMatchLineup: StateFlow<List<MatchLineupPlayerEntity>> = _activeMatchId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.observeMatchLineup(id)
        }
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeMatchEvents: StateFlow<List<MatchEventEntity>> = _activeMatchId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.observeMatchEvents(id)
        }
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeMatchPhotos: StateFlow<List<MatchPhotoEntity>> = _activeMatchId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.observeMatchPhotos(id)
        }
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.ensureSeeded()
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                Log.e("BeLwezerViewModel", "Erro ao inicializar dados locais", t)
            } finally {
                filters.value = filters.value.copy(isReady = true)
            }

            try {
                if (sheetsSync.isConfigured()) {
                    pullFromGoogleSheetsInternal(showToast = false)
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                Log.e("BeLwezerViewModel", "Erro na sincronização inicial Google Sheets", t)
                filters.value = filters.value.copy(isSyncing = false)
            }
        }
        // Auto-push whenever the authenticated Admin modifies any public table or active live match
        viewModelScope.launch(Dispatchers.IO) {
            try {
                combine(
                    repository.matches,
                    repository.players,
                    repository.clubs,
                    repository.notices,
                    repository.ads
                ) { m, p, c, n, a -> listOf(m.hashCode(), p.hashCode(), c.hashCode(), n.hashCode(), a.hashCode()) }
                    .drop(1)
                    .collect {
                        scheduleAutoPushIfAdmin()
                    }
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                Log.e("BeLwezerViewModel", "Erro no observador de auto-sync", t)
            }
        }
        viewModelScope.launch(Dispatchers.IO) {
            try {
                combine(activeMatchLineup, activeMatchEvents) { l, e -> l.hashCode() to e.hashCode() }
                    .drop(1)
                    .collect {
                        scheduleAutoPushIfAdmin()
                    }
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                Log.e("BeLwezerViewModel", "Erro no observador de auto-sync da partida", t)
            }
        }
    }

    fun openLiveMatch(match: MatchEntity) {
        _activeMatchId.value = match.id
        filters.value = filters.value.copy(secondaryScreen = SecondaryScreen.LIVE_MATCH)
        viewModelScope.launch(Dispatchers.IO) {
            repository.ensureLineupForMatch(match, uiState.value.players)
        }
    }

    // Navigation & filters
    fun selectTab(tab: MainTab) {
        _activeMatchId.value = null
        filters.value = filters.value.copy(currentTab = tab, secondaryScreen = SecondaryScreen.NONE)
    }

    fun openSecondary(screen: SecondaryScreen) {
        if (screen == SecondaryScreen.ADMIN && !filters.value.isAdminAuthenticated) {
            showMessage("Acesso restrito ao Administrador.")
            return
        }
        filters.value = filters.value.copy(secondaryScreen = screen)
    }

    fun closeSecondary() {
        _activeMatchId.value = null
        filters.value = filters.value.copy(secondaryScreen = SecondaryScreen.NONE)
    }

    // Secret-password Admin Authentication (starts in Spectator Mode by default)
    fun setupAdminPassword(newPassword: String): Boolean {
        val ok = adminAuth.setupInitialPassword(newPassword)
        if (ok) {
            filters.value = filters.value.copy(
                isAdminAuthenticated = true,
                hasAdminPasswordConfigured = true
            )
            showMessage("Senha secreta guardada! Modo Administrador Único ativado.")
        }
        return ok
    }

    fun loginAsAdmin(password: String): Boolean {
        val ok = adminAuth.verifyPassword(password)
        if (ok) {
            filters.value = filters.value.copy(isAdminAuthenticated = true)
            showMessage("Bem-vindo, Administrador Único!")
        }
        return ok
    }

    fun changeAdminPassword(currentPassword: String, newPassword: String): Boolean {
        val ok = adminAuth.changePassword(currentPassword, newPassword)
        if (ok) {
            showMessage("Senha de administrador atualizada com sucesso!")
        }
        return ok
    }

    fun logoutAdmin() {
        val nextSecondary = if (filters.value.secondaryScreen == SecondaryScreen.ADMIN) {
            SecondaryScreen.NONE
        } else {
            filters.value.secondaryScreen
        }
        filters.value = filters.value.copy(
            isAdminAuthenticated = false,
            secondaryScreen = nextSecondary
        )
        showMessage("Modo Espectador ativado.")
    }

    // Google Sheets Online Real-Time Sync
    fun refreshFromGoogleSheets(showToast: Boolean = true) {
        viewModelScope.launch(Dispatchers.IO) {
            pullFromGoogleSheetsInternal(showToast)
        }
    }

    fun pushToGoogleSheetsNow() {
        if (!filters.value.isAdminAuthenticated) return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                if (!sheetsSync.isConfigured()) {
                    showMessage("Cole a URL do Google Apps Script primeiro.")
                    return@launch
                }
                filters.value = filters.value.copy(isSyncing = true)
                val snapshot = repository.exportSnapshot()
                when (val res = sheetsSync.pushSnapshot(snapshot)) {
                    is SyncResult.Success -> {
                        filters.value = filters.value.copy(
                            isSyncing = false,
                            lastSyncLabel = DateUtils.nowShortLabel()
                        )
                        showMessage(res.message)
                    }
                    is SyncResult.NotConfigured -> {
                        filters.value = filters.value.copy(isSyncing = false)
                        showMessage(res.message)
                    }
                    is SyncResult.Error -> {
                        filters.value = filters.value.copy(isSyncing = false)
                        showMessage(res.message)
                    }
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                Log.e("BeLwezerViewModel", "Erro ao enviar para Google Sheets", t)
                filters.value = filters.value.copy(isSyncing = false)
                showMessage("Não foi possível enviar para a planilha agora.")
            }
        }
    }

    fun updateGoogleScriptUrl(url: String) {
        if (!filters.value.isAdminAuthenticated) return
        try {
            sheetsSync.setCustomScriptUrl(url)
            val configured = sheetsSync.isConfigured()
            filters.value = filters.value.copy(
                sheetsScriptUrl = sheetsSync.getActiveScriptUrl(),
                isSheetsConfigured = configured
            )
            if (configured) {
                showMessage("URL do Google Sheets guardada! A sincronizar...")
                refreshFromGoogleSheets(showToast = true)
            } else {
                showMessage("URL removida ou inválida. Deve começar por https://")
            }
        } catch (t: Throwable) {
            Log.e("BeLwezerViewModel", "Erro ao guardar URL do Google Sheets", t)
            showMessage("Não foi possível guardar a URL.")
        }
    }

    private suspend fun pullFromGoogleSheetsInternal(showToast: Boolean) {
        try {
            if (!sheetsSync.isConfigured()) {
                if (showToast) {
                    showMessage("Planilha ainda não ligada. Configure GOOGLE_SCRIPT_URL.")
                }
                return
            }
            filters.value = filters.value.copy(isSyncing = true)
            when (val res = sheetsSync.fetchSnapshot()) {
                is SyncResult.Success -> {
                    val snap = res.snapshot
                    var applied = false
                    if (snap != null) {
                        isApplyingRemoteSnapshot = true
                        try {
                            applied = repository.applyRemoteSnapshot(snap)
                        } catch (ce: CancellationException) {
                            throw ce
                        } catch (t: Throwable) {
                            Log.e("BeLwezerViewModel", "Erro ao aplicar dados do Google Sheets", t)
                            applied = false
                        } finally {
                            isApplyingRemoteSnapshot = false
                        }
                    }
                    filters.value = filters.value.copy(
                        isSyncing = false,
                        lastSyncLabel = snap?.updatedAt?.ifBlank { DateUtils.nowShortLabel() } ?: DateUtils.nowShortLabel()
                    )
                    if (showToast) {
                        showMessage(
                            if (applied) "Dados atualizados da planilha!"
                            else "Planilha conectada (vazia). A mostrar dados locais."
                        )
                    }
                }
                is SyncResult.NotConfigured -> {
                    filters.value = filters.value.copy(isSyncing = false)
                    if (showToast) showMessage(res.message)
                }
                is SyncResult.Error -> {
                    filters.value = filters.value.copy(isSyncing = false)
                    if (showToast) showMessage(res.message)
                }
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            Log.e("BeLwezerViewModel", "Erro inesperado ao ler Google Sheets", t)
            filters.value = filters.value.copy(isSyncing = false)
            if (showToast) showMessage("Offline ou planilha indisponível. A usar dados locais.")
        }
    }

    private fun scheduleAutoPushIfAdmin() {
        if (!filters.value.isAdminAuthenticated || isApplyingRemoteSnapshot || !sheetsSync.isConfigured()) {
            return
        }
        autoPushJob?.cancel()
        autoPushJob = viewModelScope.launch(Dispatchers.IO) {
            try {
                delay(500)
                if (!filters.value.isAdminAuthenticated || isApplyingRemoteSnapshot) return@launch
                filters.value = filters.value.copy(isSyncing = true)
                val snapshot = repository.exportSnapshot()
                val res = sheetsSync.pushSnapshot(snapshot)
                filters.value = filters.value.copy(
                    isSyncing = false,
                    lastSyncLabel = if (res is SyncResult.Success) DateUtils.nowShortLabel() else filters.value.lastSyncLabel
                )
            } catch (ce: CancellationException) {
                filters.value = filters.value.copy(isSyncing = false)
                throw ce
            } catch (t: Throwable) {
                Log.e("BeLwezerViewModel", "Erro no auto-push Google Sheets", t)
                filters.value = filters.value.copy(isSyncing = false)
            }
        }
    }

    fun selectDate(dateIso: String?) {
        val next = if (filters.value.selectedDateIso == dateIso) null else dateIso
        val nextSubTab = if (next != null && filters.value.homeSubTab == HomeMatchSubTab.TODAY && next != todayIso) {
            HomeMatchSubTab.ALL
        } else {
            filters.value.homeSubTab
        }
        filters.value = filters.value.copy(selectedDateIso = next, homeSubTab = nextSubTab)
    }

    fun selectHomeSubTab(subTab: HomeMatchSubTab) {
        val dateIso = if (subTab == HomeMatchSubTab.TODAY) todayIso else filters.value.selectedDateIso
        filters.value = filters.value.copy(homeSubTab = subTab, selectedDateIso = dateIso)
    }

    fun setMatchesStatusFilter(status: String) {
        filters.value = filters.value.copy(matchesStatusFilter = status)
    }

    fun setMatchesSearchQuery(query: String) {
        filters.value = filters.value.copy(matchesSearchQuery = query)
    }

    fun setStatsChampionshipFilter(champ: String) {
        filters.value = filters.value.copy(statsChampionshipFilter = champ)
    }

    fun setStatsSearchQuery(query: String) {
        filters.value = filters.value.copy(statsSearchQuery = query)
    }

    fun selectRanking(category: RankingCategory) {
        filters.value = filters.value.copy(selectedRanking = category)
    }

    fun setClubChampionshipFilter(champ: String) {
        filters.value = filters.value.copy(clubChampionshipFilter = champ)
    }

    fun setClubLocationFilter(location: String) {
        filters.value = filters.value.copy(clubLocationFilter = location)
    }

    fun setNoticeFilter(category: String) {
        filters.value = filters.value.copy(noticeCategoryFilter = category)
    }

    fun setAdFilter(category: String) {
        filters.value = filters.value.copy(adCategoryFilter = category)
    }

    fun setSupportFilter(status: String) {
        filters.value = filters.value.copy(supportStatusFilter = status)
    }

    fun showMessage(msg: String) {
        filters.value = filters.value.copy(snackbarMessage = msg)
    }

    fun clearSnackbar() {
        filters.value = filters.value.copy(snackbarMessage = null)
    }

    // Matches CRUD
    fun createMatch(
        title: String,
        championship: String,
        homeClubName: String,
        awayClubName: String,
        fieldName: String,
        neighborhood: String,
        dateIso: String,
        timeLabel: String,
        format: String,
        feePerPlayer: String,
        maxPlayers: Int,
        isOpenForRegistration: Boolean,
        notes: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val clubs = uiState.value.clubs
            val homeMatch = clubs.firstOrNull { it.name.equals(homeClubName.trim(), ignoreCase = true) }
            val awayMatch = clubs.firstOrNull { it.name.equals(awayClubName.trim(), ignoreCase = true) }
            repository.saveMatch(
                MatchEntity(
                    title = title.trim().ifEmpty { "Jogo BE-Lwezer" },
                    championship = championship.trim().ifEmpty { "Liga BE-Lwezer" },
                    homeClubName = homeClubName.trim(),
                    homeShortCode = homeMatch?.shortCode ?: buildShortCode(homeClubName),
                    homeEmblemPreset = homeMatch?.emblemPreset ?: EmblemPresets.ESMERALDA,
                    awayClubName = awayClubName.trim(),
                    awayShortCode = awayMatch?.shortCode ?: buildShortCode(awayClubName),
                    awayEmblemPreset = awayMatch?.emblemPreset ?: EmblemPresets.AGUIA_DOURADA,
                    fieldName = fieldName.trim().ifEmpty { "Arena Lwezer" },
                    neighborhood = neighborhood.trim().ifEmpty { "Polana Cimento" },
                    dateIso = dateIso,
                    timeLabel = timeLabel.trim().ifEmpty { "19:30" },
                    format = format,
                    feePerPlayer = feePerPlayer.trim().ifEmpty { "150 MT" },
                    maxPlayers = maxPlayers.coerceIn(6, 30),
                    enrolledPlayers = 1,
                    isUserEnrolled = true,
                    status = if (isOpenForRegistration) MatchStatus.OPEN else MatchStatus.SCHEDULED,
                    notes = notes.trim()
                )
            )
            showMessage("Jogo criado e guardado localmente!")
        }
    }

    fun toggleEnrollment(match: MatchEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val enrolling = !match.isUserEnrolled
            repository.toggleEnrollment(match)
            showMessage(
                if (enrolling) "Inscrição confirmada em ${match.title}!"
                else "Vaga libertada em ${match.title}."
            )
        }
    }

    fun saveMatchResult(match: MatchEntity, homeScore: Int, awayScore: Int, mvpPlayerName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.recordMatchResult(match, homeScore, awayScore, mvpPlayerName)
            showMessage("Resultado guardado: $homeScore × $awayScore")
        }
    }

    fun deleteMatch(match: MatchEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteMatch(match)
            showMessage("Partida removida.")
        }
    }

    // Players CRUD
    fun createPlayer(
        name: String,
        nickname: String,
        position: String,
        clubName: String,
        championship: String,
        shirtNumber: Int,
        matchesPlayed: Int,
        goals: Int,
        assists: Int,
        draws: Int,
        mvpCount: Int
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val club = uiState.value.clubs.firstOrNull { it.name.equals(clubName.trim(), ignoreCase = true) }
            repository.savePlayer(
                PlayerEntity(
                    name = name.trim(),
                    nickname = nickname.trim().ifEmpty { name.trim().substringBefore(" ") },
                    position = position,
                    clubId = club?.id ?: 0,
                    clubName = clubName.trim().ifEmpty { "Sem Clube" },
                    clubShortCode = club?.shortCode ?: buildShortCode(clubName),
                    emblemPreset = club?.emblemPreset ?: EmblemPresets.ESMERALDA,
                    championship = championship.trim().ifEmpty { club?.championship ?: "Liga BE-Lwezer" },
                    shirtNumber = shirtNumber.coerceIn(1, 99),
                    matchesPlayed = matchesPlayed.coerceAtLeast(1),
                    goals = goals.coerceAtLeast(0),
                    assists = assists.coerceAtLeast(0),
                    draws = draws.coerceAtLeast(0),
                    mvpCount = mvpCount.coerceAtLeast(0)
                )
            )
            showMessage("Artilheiro registado nas estatísticas!")
        }
    }

    fun adjustPlayerStat(
        player: PlayerEntity,
        goalsDelta: Int = 0,
        assistsDelta: Int = 0,
        drawsDelta: Int = 0,
        mvpDelta: Int = 0,
        matchesDelta: Int = 0
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.adjustPlayerStat(player, goalsDelta, assistsDelta, drawsDelta, mvpDelta, matchesDelta)
        }
    }

    fun deletePlayer(player: PlayerEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deletePlayer(player)
            showMessage("Jogador removido.")
        }
    }

    // Clubs CRUD
    fun createClub(
        name: String,
        shortCode: String,
        neighborhood: String,
        championship: String,
        presidentName: String,
        coachName: String,
        emblemPreset: String,
        membersCount: Int
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveClub(
                ClubEntity(
                    name = name.trim(),
                    shortCode = shortCode.trim().uppercase().take(3).ifEmpty { buildShortCode(name) },
                    neighborhood = neighborhood.trim().ifEmpty { "Bairro Central" },
                    championship = championship.trim().ifEmpty { "Liga BE-Lwezer" },
                    presidentName = presidentName.trim().ifEmpty { "Direção" },
                    coachName = coachName.trim().ifEmpty { "Treinador" },
                    captainName = uiState.value.profile.name,
                    foundedYear = 2026,
                    accentColorIndex = uiState.value.clubs.size,
                    emblemPreset = emblemPreset,
                    membersCount = membersCount.coerceIn(5, 45),
                    isUserMember = true
                )
            )
            showMessage("Clube ${name.trim()} adicionado!")
        }
    }

    fun toggleJoinClub(club: ClubEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val joining = !club.isUserMember
            repository.toggleJoinClub(club)
            if (joining) {
                val p = uiState.value.profile
                repository.saveProfile(p.copy(clubName = club.name, emblemPreset = club.emblemPreset))
            }
            showMessage(if (joining) "Juntou-se ao ${club.name}!" else "Saiu do plantel do ${club.name}.")
        }
    }

    fun deleteClub(club: ClubEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteClub(club)
            showMessage("Clube removido.")
        }
    }

    // Notices & Ads
    fun createNotice(title: String, body: String, category: String, author: String, isPinned: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveNotice(
                NoticeEntity(
                    title = title.trim(),
                    body = body.trim(),
                    category = category,
                    author = author.trim().ifEmpty { uiState.value.profile.name },
                    dateLabel = DateUtils.nowShortLabel(),
                    isPinned = isPinned,
                    isRead = false
                )
            )
            showMessage("Notificação publicada no mural!")
        }
    }

    fun toggleNoticeRead(notice: NoticeEntity) {
        viewModelScope.launch(Dispatchers.IO) { repository.toggleNoticeRead(notice) }
    }

    fun deleteNotice(notice: NoticeEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteNotice(notice)
            showMessage("Notificação removida.")
        }
    }

    fun createAd(
        title: String,
        subtitle: String,
        sponsorName: String,
        category: String,
        offerBadge: String,
        contactInfo: String,
        address: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveAd(
                AdEntity(
                    title = title.trim(),
                    subtitle = subtitle.trim(),
                    sponsorName = sponsorName.trim().ifEmpty { "Negócio Local" },
                    category = category,
                    offerBadge = offerBadge.trim().uppercase().ifEmpty { "PROMOÇÃO" },
                    contactInfo = contactInfo.trim(),
                    address = address.trim(),
                    isFeatured = false
                )
            )
            showMessage("Anúncio local publicado!")
        }
    }

    fun deleteAd(ad: AdEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteAd(ad)
            showMessage("Anúncio removido.")
        }
    }

    // Admin: User Licenses & League Licenses & Proofs
    fun grantOrSuspendUserByEmail(email: String, grant: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.grantOrSuspendUser(email, grant)
            showMessage(
                if (grant) "Acesso de 1 mês liberado para $email!"
                else "Acesso suspenso para $email."
            )
        }
    }

    fun toggleUserLicense(license: UserLicenseEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val nextActive = license.status != "ATIVA"
            repository.toggleUserLicense(license)
            showMessage(if (nextActive) "Licença reativada (+30 dias)." else "Licença suspensa.")
        }
    }

    fun deleteUserLicense(license: UserLicenseEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteUserLicense(license)
            showMessage("Utilizador removido da lista.")
        }
    }

    fun renewLeague(league: LeagueLicenseEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.renewLeague(league)
            showMessage("${league.name} renovada por +30 dias!")
        }
    }

    fun addLeague(name: String, location: String, teamsCount: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addLeague(name, location, teamsCount)
            showMessage("Liga registada com licença de 30 dias!")
        }
    }

    fun submitPaymentProof(leagueName: String, method: String, referenceCode: String, payerEmail: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.submitPaymentProof(
                PaymentProofEntity(
                    payerEmail = payerEmail.trim().ifEmpty { uiState.value.profile.email },
                    leagueName = leagueName.trim().ifEmpty { "Liga BE-Lwezer" },
                    method = method,
                    referenceCode = referenceCode.trim().uppercase(),
                    amountMt = 600,
                    submittedAtLabel = DateUtils.nowShortLabel(),
                    status = "PENDENTE"
                )
            )
            showMessage("Comprovativo submetido para validação!")
        }
    }

    fun updateProofStatus(proof: PaymentProofEntity, newStatus: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateProofStatus(proof, newStatus)
            if (newStatus == "APROVADO") {
                repository.grantOrSuspendUser(proof.payerEmail, grant = true)
            }
            showMessage("Comprovativo marcado como $newStatus.")
        }
    }

    // Ouvidoria & Suporte
    fun submitSupportTicket(type: String, subject: String, message: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val p = uiState.value.profile
            repository.submitTicket(
                SupportTicketEntity(
                    senderName = p.name,
                    senderEmail = p.email,
                    type = type,
                    subject = subject.trim(),
                    message = message.trim(),
                    createdAtLabel = DateUtils.nowShortLabel(),
                    status = "PENDENTE"
                )
            )
            showMessage("Mensagem enviada à Ouvidoria!")
        }
    }

    fun replySupportTicket(ticket: SupportTicketEntity, reply: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.replyTicket(ticket, reply)
            showMessage("Resposta enviada ao utilizador!")
        }
    }

    fun deleteSupportTicket(ticket: SupportTicketEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteTicket(ticket)
            showMessage("Registo removido.")
        }
    }

    // Profile & Media
    fun updateProfile(profile: UserProfileEntity, notify: Boolean = true) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveProfile(profile)
            if (notify) showMessage("Perfil atualizado! OVR: ${profile.ovr}")
        }
    }

    fun saveAvatarFromUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val path = ImageStorage.saveUriToInternal(
                getApplication(),
                uri,
                "avatar_${System.currentTimeMillis()}.png"
            )
            if (path != null) {
                repository.saveProfile(uiState.value.profile.copy(avatarPath = path))
                showMessage("Foto de perfil atualizada!")
            } else {
                showMessage("Não foi possível carregar a imagem.")
            }
        }
    }

    fun saveAvatarFromBitmap(bitmap: Bitmap) {
        viewModelScope.launch(Dispatchers.IO) {
            val path = ImageStorage.saveBitmapToInternal(
                getApplication(),
                bitmap,
                "avatar_${System.currentTimeMillis()}.png"
            )
            if (path != null) {
                repository.saveProfile(uiState.value.profile.copy(avatarPath = path))
                showMessage("Foto capturada e guardada!")
            }
        }
    }

    fun saveCustomEmblemFromUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val path = ImageStorage.saveUriToInternal(
                getApplication(),
                uri,
                "emblem_${System.currentTimeMillis()}.png"
            )
            if (path != null) {
                repository.saveProfile(uiState.value.profile.copy(customEmblemPath = path))
                showMessage("Emblema personalizado guardado!")
            }
        }
    }

    // Official Match Creation with Tactics & Custom 1..11 Lineup
    fun createOfficialMatch(
        championship: String,
        homeClubName: String,
        homeEmblemPreset: String,
        awayClubName: String,
        awayEmblemPreset: String,
        visitorMode: String,
        formation: String,
        homeLineup: List<DraftLineupSlot>,
        awayLineup: List<DraftLineupSlot>,
        dateIso: String,
        timeLabel: String,
        fieldName: String,
        neighborhood: String,
        priceMzn: Int,
        maxPlayers: Int,
        notes: String,
        openImmediately: Boolean = true
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val clubs = uiState.value.clubs
            val hClub = clubs.firstOrNull { it.name.equals(homeClubName.trim(), ignoreCase = true) }
            val aClub = clubs.firstOrNull { it.name.equals(awayClubName.trim(), ignoreCase = true) }
            val cleanHome = homeClubName.trim().ifEmpty { "Equipa A" }
            val cleanAway = awayClubName.trim().ifEmpty { "Equipa B" }
            val formatLabel = when {
                maxPlayers <= 10 -> "Futsal 5x5"
                maxPlayers <= 14 -> "Society 7x7"
                else -> "Campo 11x11"
            }
            val newMatch = MatchEntity(
                title = "$cleanHome vs $cleanAway",
                championship = championship.trim().ifEmpty { "Liga BE-Lwezer" },
                homeClubName = cleanHome,
                homeShortCode = hClub?.shortCode ?: buildShortCode(cleanHome),
                homeEmblemPreset = hClub?.emblemPreset ?: homeEmblemPreset,
                awayClubName = cleanAway,
                awayShortCode = aClub?.shortCode ?: buildShortCode(cleanAway),
                awayEmblemPreset = aClub?.emblemPreset ?: awayEmblemPreset,
                visitorMode = visitorMode,
                formation = formation,
                fieldName = fieldName.trim().ifEmpty { "Arena Lwezer" },
                neighborhood = neighborhood.trim().ifEmpty { "Polana Cimento" },
                dateIso = dateIso,
                timeLabel = timeLabel.trim().ifEmpty { "19:30" },
                format = formatLabel,
                feePerPlayer = "$priceMzn MT",
                feeAmountMzn = priceMzn.coerceAtLeast(0),
                maxPlayers = maxPlayers.coerceIn(6, 40),
                enrolledPlayers = homeLineup.size.coerceAtMost(maxPlayers),
                isUserEnrolled = true,
                status = MatchStatus.OPEN,
                homeScore = 0,
                awayScore = 0,
                periodLabel = "1º Tempo",
                notes = notes.trim()
            )
            val newId = repository.saveMatch(newMatch)
            val rows = mutableListOf<MatchLineupPlayerEntity>()
            homeLineup.forEach { slot ->
                rows.add(
                    MatchLineupPlayerEntity(
                        matchId = newId,
                        teamSide = "A",
                        slotIndex = slot.slotIndex,
                        isStarter = true,
                        shirtNumber = slot.shirtNumber,
                        name = slot.name.trim().ifEmpty { "Camisa #${slot.shirtNumber}" },
                        shortCode = slot.shortCode,
                        fullPosition = slot.fullPosition,
                        hasPaidFee = false
                    )
                )
            }
            awayLineup.forEach { slot ->
                rows.add(
                    MatchLineupPlayerEntity(
                        matchId = newId,
                        teamSide = "B",
                        slotIndex = slot.slotIndex,
                        isStarter = true,
                        shirtNumber = slot.shirtNumber,
                        name = slot.name.trim().ifEmpty { "Camisa #${slot.shirtNumber}" },
                        shortCode = slot.shortCode,
                        fullPosition = slot.fullPosition,
                        hasPaidFee = false
                    )
                )
            }
            // Add default bench substitutes for both teams
            val defaultBench = listOf(
                Triple(12, "GR", "Guarda-Redes (GR)"),
                Triple(14, "DC", "Defesa Central (DC)"),
                Triple(16, "MC", "Médio Centro (MC)"),
                Triple(19, "AV", "Avançado (AV)")
            )
            defaultBench.forEach { (num, code, pos) ->
                rows.add(
                    MatchLineupPlayerEntity(
                        matchId = newId, teamSide = "A", slotIndex = -1, isStarter = false,
                        shirtNumber = num, name = "Suplente #$num", shortCode = code, fullPosition = pos
                    )
                )
                rows.add(
                    MatchLineupPlayerEntity(
                        matchId = newId, teamSide = "B", slotIndex = -1, isStarter = false,
                        shirtNumber = num, name = "Suplente #$num", shortCode = code, fullPosition = pos
                    )
                )
            }
            repository.insertMatchLineup(rows)
            showMessage("Partida oficial criada com sucesso!")
            if (openImmediately) {
                _activeMatchId.value = newId
                filters.value = filters.value.copy(secondaryScreen = SecondaryScreen.LIVE_MATCH)
            }
        }
    }

    // Live Match Controls
    fun updateMatchClockState(
        match: MatchEntity,
        elapsedSeconds: Int,
        addedMinutes: Int = match.addedMinutes,
        periodLabel: String = match.periodLabel,
        isLiveBroadcast: Boolean = match.isLiveBroadcast
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveMatch(
                match.copy(
                    elapsedSeconds = elapsedSeconds.coerceAtLeast(0),
                    addedMinutes = addedMinutes.coerceAtLeast(0),
                    periodLabel = periodLabel,
                    isLiveBroadcast = isLiveBroadcast
                )
            )
        }
    }

    fun toggleLiveBroadcast(match: MatchEntity) {
        val next = !match.isLiveBroadcast
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveMatch(match.copy(isLiveBroadcast = next))
            repository.addMatchEvent(
                MatchEventEntity(
                    matchId = match.id,
                    minuteLabel = formatMinute(match.elapsedSeconds),
                    teamSide = "A",
                    eventType = "SISTEMA",
                    playerName = "Transmissão",
                    detail = if (next) "Live do jogo iniciada!" else "Live do jogo encerrada."
                )
            )
            showMessage(if (next) "Live do jogo iniciada! ● AO VIVO" else "Live pausada.")
        }
    }

    fun addQuickMatchEvent(
        match: MatchEntity,
        teamSide: String,
        eventType: String,
        playerName: String,
        detail: String,
        incrementScore: Boolean = false,
        elapsedSeconds: Int = match.elapsedSeconds
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val minLabel = formatMinute(elapsedSeconds)
            if (incrementScore) {
                val h = (match.homeScore ?: 0) + if (teamSide == "A") 1 else 0
                val a = (match.awayScore ?: 0) + if (teamSide == "B") 1 else 0
                repository.saveMatch(match.copy(homeScore = h, awayScore = a, elapsedSeconds = elapsedSeconds))
                val club = if (teamSide == "A") match.homeClubName else match.awayClubName
                repository.syncPlayerStatToGlobalRanking(
                    playerName = playerName,
                    clubName = club,
                    championship = match.championship,
                    shirtNumber = 9,
                    position = "Avançado",
                    goalsDelta = 1,
                    existingPlayers = uiState.value.players
                )
            }
            repository.addMatchEvent(
                MatchEventEntity(
                    matchId = match.id,
                    minuteLabel = minLabel,
                    teamSide = teamSide,
                    eventType = eventType,
                    playerName = playerName.ifBlank { if (teamSide == "A") match.homeClubName else match.awayClubName },
                    detail = detail
                )
            )
            showMessage("Evento registado: $detail")
        }
    }

    // Player Actions Modal Handlers
    fun giveYellowCard(match: MatchEntity, player: MatchLineupPlayerEntity, elapsedSeconds: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val newYellow = player.yellowCards + 1
            val expelledBySecond = newYellow >= 2
            val newRed = if (expelledBySecond) player.redCards + 1 else player.redCards
            repository.updateLineupPlayer(player.copy(yellowCards = newYellow, redCards = newRed))
            repository.addMatchEvent(
                MatchEventEntity(
                    matchId = match.id,
                    minuteLabel = formatMinute(elapsedSeconds),
                    teamSide = player.teamSide,
                    eventType = if (expelledBySecond) "VERMELHO" else "AMARELO",
                    playerName = "${player.name} (#${player.shirtNumber})",
                    detail = if (expelledBySecond) "2º Amarelo → Expulsão!" else "Cartão Amarelo (1º Amarelo)"
                )
            )
            showMessage(
                if (expelledBySecond) "2º Amarelo! ${player.name} expulso!"
                else "Cartão amarelo aplicado a ${player.name}."
            )
        }
    }

    fun giveRedCard(match: MatchEntity, player: MatchLineupPlayerEntity, elapsedSeconds: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateLineupPlayer(player.copy(redCards = player.redCards + 1))
            repository.addMatchEvent(
                MatchEventEntity(
                    matchId = match.id,
                    minuteLabel = formatMinute(elapsedSeconds),
                    teamSide = player.teamSide,
                    eventType = "VERMELHO",
                    playerName = "${player.name} (#${player.shirtNumber})",
                    detail = "Cartão Vermelho (Expulsão Direta)"
                )
            )
            showMessage("Cartão vermelho direto para ${player.name}!")
        }
    }

    fun addGoalForLineupPlayer(match: MatchEntity, player: MatchLineupPlayerEntity, elapsedSeconds: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateLineupPlayer(player.copy(goalsInMatch = player.goalsInMatch + 1))
            val newHome = (match.homeScore ?: 0) + if (player.teamSide == "A") 1 else 0
            val newAway = (match.awayScore ?: 0) + if (player.teamSide == "B") 1 else 0
            repository.saveMatch(match.copy(homeScore = newHome, awayScore = newAway, elapsedSeconds = elapsedSeconds))
            repository.addMatchEvent(
                MatchEventEntity(
                    matchId = match.id,
                    minuteLabel = formatMinute(elapsedSeconds),
                    teamSide = player.teamSide,
                    eventType = "GOLO",
                    playerName = "${player.name} (#${player.shirtNumber})",
                    detail = "GOLO! Placar: $newHome × $newAway"
                )
            )
            val club = if (player.teamSide == "A") match.homeClubName else match.awayClubName
            repository.syncPlayerStatToGlobalRanking(
                playerName = player.name,
                clubName = club,
                championship = match.championship,
                shirtNumber = player.shirtNumber,
                position = player.fullPosition.substringBefore(" ("),
                goalsDelta = 1,
                existingPlayers = uiState.value.players
            )
            showMessage("GOLO de ${player.name}! ($newHome × $newAway)")
        }
    }

    fun addAssistForLineupPlayer(match: MatchEntity, player: MatchLineupPlayerEntity, elapsedSeconds: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateLineupPlayer(player.copy(assistsInMatch = player.assistsInMatch + 1))
            repository.addMatchEvent(
                MatchEventEntity(
                    matchId = match.id,
                    minuteLabel = formatMinute(elapsedSeconds),
                    teamSide = player.teamSide,
                    eventType = "ASSISTENCIA",
                    playerName = "${player.name} (#${player.shirtNumber})",
                    detail = "Assistência registada (+1)"
                )
            )
            val club = if (player.teamSide == "A") match.homeClubName else match.awayClubName
            repository.syncPlayerStatToGlobalRanking(
                playerName = player.name,
                clubName = club,
                championship = match.championship,
                shirtNumber = player.shirtNumber,
                position = player.fullPosition.substringBefore(" ("),
                assistsDelta = 1,
                existingPlayers = uiState.value.players
            )
            showMessage("+1 Assistência para ${player.name}!")
        }
    }

    fun swapStarterWithSub(
        match: MatchEntity,
        starter: MatchLineupPlayerEntity,
        sub: MatchLineupPlayerEntity,
        elapsedSeconds: Int
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.swapStarterAndSub(match, starter, sub, formatMinute(elapsedSeconds))
            showMessage("Substituição: ${sub.name} entrou por ${starter.name}!")
        }
    }

    fun movePlayerToBench(match: MatchEntity, starter: MatchLineupPlayerEntity, elapsedSeconds: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.moveStarterToBench(match, starter, formatMinute(elapsedSeconds))
            showMessage("${starter.name} movido para o banco de suplentes.")
        }
    }

    fun promoteSubToSlot(match: MatchEntity, sub: MatchLineupPlayerEntity, slot: TacticalSlot, elapsedSeconds: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.promoteSubToEmptySlot(match, sub, slot, formatMinute(elapsedSeconds))
            showMessage("${sub.name} entrou como ${slot.shortCode}!")
        }
    }

    fun addManualSubToMatch(matchId: Long, teamSide: String, name: String, shirtNumber: Int, position: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val short = com.example.data.PlayerPositions.shortLabel(position)
            repository.addManualLineupPlayer(
                MatchLineupPlayerEntity(
                    matchId = matchId,
                    teamSide = teamSide,
                    slotIndex = -1,
                    isStarter = false,
                    shirtNumber = shirtNumber.coerceIn(1, 99),
                    name = name.trim().ifEmpty { "Suplente #$shirtNumber" },
                    shortCode = short,
                    fullPosition = "$position ($short)"
                )
            )
            showMessage("Atleta adicionado ao banco!")
        }
    }

    fun toggleLineupPlayerFeePaid(player: MatchLineupPlayerEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateLineupPlayer(player.copy(hasPaidFee = !player.hasPaidFee))
        }
    }

    fun addMatchSnapshotFromUri(matchId: Long, uri: Uri, caption: String = "") {
        viewModelScope.launch(Dispatchers.IO) {
            val path = ImageStorage.saveUriToInternal(
                getApplication(),
                uri,
                "snapshot_${matchId}_${System.currentTimeMillis()}.png"
            )
            if (path != null) {
                repository.addMatchPhoto(
                    MatchPhotoEntity(
                        matchId = matchId,
                        filePath = path,
                        caption = caption.trim().ifEmpty { "Momento do jogo" },
                        addedAtLabel = DateUtils.nowShortLabel()
                    )
                )
                showMessage("Foto adicionada à galeria do jogo!")
            } else {
                showMessage("Não foi possível guardar a foto.")
            }
        }
    }

    fun deleteMatchSnapshot(photo: MatchPhotoEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteMatchPhoto(photo)
            showMessage("Foto removida.")
        }
    }

    fun finalizeLiveMatch(match: MatchEntity, elapsedSeconds: Int, mvpName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val h = match.homeScore ?: 0
            val a = match.awayScore ?: 0
            repository.saveMatch(match.copy(elapsedSeconds = elapsedSeconds))
            repository.recordMatchResult(match.copy(elapsedSeconds = elapsedSeconds), h, a, mvpName)
            repository.addMatchEvent(
                MatchEventEntity(
                    matchId = match.id,
                    minuteLabel = formatMinute(elapsedSeconds),
                    teamSide = "A",
                    eventType = "SISTEMA",
                    playerName = "Árbitro",
                    detail = "Apito final! Resultado oficial: $h × $a"
                )
            )
            showMessage("Partida finalizada! Placar oficial: $h × $a")
        }
    }

    private fun formatMinute(elapsedSeconds: Int): String {
        val m = (elapsedSeconds / 60).coerceAtLeast(1)
        return "${m}'"
    }

    private fun buildShortCode(name: String): String {
        val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        return when {
            parts.isEmpty() -> "BLW"
            parts.size == 1 -> parts[0].take(3).uppercase()
            parts.size == 2 -> (parts[0].take(2) + parts[1].take(1)).uppercase()
            else -> (parts[0].take(1) + parts[1].take(1) + parts[2].take(1)).uppercase()
        }
    }

    private data class CoreDataBundle(
        val matches: List<MatchEntity>,
        val players: List<PlayerEntity>,
        val clubs: List<ClubEntity>,
        val notices: List<NoticeEntity>,
        val ads: List<AdEntity>
    )

    private data class ExtraDataBundle(
        val profile: UserProfileEntity,
        val userLicenses: List<UserLicenseEntity>,
        val leagueLicenses: List<LeagueLicenseEntity>,
        val paymentProofs: List<PaymentProofEntity>,
        val supportTickets: List<SupportTicketEntity>
    )
}
