package com.example.data

import android.util.Log
import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BeLwezerRepository(private val db: AppDatabase) {
    private val clubDao = db.clubDao()
    private val playerDao = db.playerDao()
    private val matchDao = db.matchDao()
    private val matchLineupDao = db.matchLineupDao()
    private val matchEventDao = db.matchEventDao()
    private val matchPhotoDao = db.matchPhotoDao()
    private val noticeDao = db.noticeDao()
    private val adDao = db.adDao()
    private val profileDao = db.userProfileDao()
    private val userLicenseDao = db.userLicenseDao()
    private val leagueLicenseDao = db.leagueLicenseDao()
    private val paymentProofDao = db.paymentProofDao()
    private val supportTicketDao = db.supportTicketDao()

    val clubs: Flow<List<ClubEntity>> = clubDao.observeAllClubs()
    val players: Flow<List<PlayerEntity>> = playerDao.observeAllPlayers()
    val matches: Flow<List<MatchEntity>> = matchDao.observeAllMatches()
    val notices: Flow<List<NoticeEntity>> = noticeDao.observeAllNotices()
    val ads: Flow<List<AdEntity>> = adDao.observeAllAds()
    val profile: Flow<UserProfileEntity> = profileDao.observeProfile().map { it ?: UserProfileEntity() }
    val userLicenses: Flow<List<UserLicenseEntity>> = userLicenseDao.observeAll()
    val leagueLicenses: Flow<List<LeagueLicenseEntity>> = leagueLicenseDao.observeAll()
    val paymentProofs: Flow<List<PaymentProofEntity>> = paymentProofDao.observeAll()
    val supportTickets: Flow<List<SupportTicketEntity>> = supportTicketDao.observeAll()

    suspend fun ensureSeeded() {
        runSeedStep("profile") { if (profileDao.count() == 0) profileDao.save(UserProfileEntity()) }
        runSeedStep("clubs") { if (clubDao.count() == 0) clubDao.insertAll(seedClubs()) }
        runSeedStep("players") { if (playerDao.count() == 0) playerDao.insertAll(seedPlayers()) }
        runSeedStep("matches") { if (matchDao.count() == 0) matchDao.insertAll(seedMatches()) }
        runSeedStep("notices") { if (noticeDao.count() == 0) noticeDao.insertAll(seedNotices()) }
        runSeedStep("ads") { if (adDao.count() == 0) adDao.insertAll(seedAds()) }
        runSeedStep("userLicenses") { if (userLicenseDao.count() == 0) userLicenseDao.insertAll(seedUserLicenses()) }
        runSeedStep("leagueLicenses") { if (leagueLicenseDao.count() == 0) leagueLicenseDao.insertAll(seedLeagueLicenses()) }
        runSeedStep("paymentProofs") { if (paymentProofDao.count() == 0) paymentProofDao.insertAll(seedPaymentProofs()) }
        runSeedStep("supportTickets") { if (supportTicketDao.count() == 0) supportTicketDao.insertAll(seedSupportTickets()) }
    }

    private suspend inline fun runSeedStep(label: String, block: () -> Unit) {
        try {
            block()
        } catch (t: Throwable) {
            Log.e("BeLwezerRepository", "Falha ao inicializar tabela local ($label)", t)
        }
    }

    // Profile
    suspend fun saveProfile(profile: UserProfileEntity) = profileDao.save(profile.copy(id = 1))

    // Matches
    suspend fun saveMatch(match: MatchEntity): Long {
        return if (match.id == 0L) matchDao.insert(match) else {
            matchDao.update(match)
            match.id
        }
    }

    suspend fun toggleEnrollment(match: MatchEntity) {
        if (match.status == MatchStatus.FINISHED) return
        val newEnrolledState = !match.isUserEnrolled
        val newCount = if (newEnrolledState) {
            (match.enrolledPlayers + 1).coerceAtMost(match.maxPlayers)
        } else {
            (match.enrolledPlayers - 1).coerceAtLeast(0)
        }
        matchDao.update(match.copy(isUserEnrolled = newEnrolledState, enrolledPlayers = newCount))
    }

    suspend fun recordMatchResult(
        match: MatchEntity,
        homeScore: Int,
        awayScore: Int,
        mvpPlayerName: String
    ) {
        val wasAlreadyFinished = match.status == MatchStatus.FINISHED
        matchDao.update(
            match.copy(
                status = MatchStatus.FINISHED,
                periodLabel = "Finalizada",
                isLiveBroadcast = false,
                homeScore = homeScore,
                awayScore = awayScore,
                mvpPlayerName = mvpPlayerName.trim()
            )
        )
        if (!wasAlreadyFinished) {
            val homeClub = clubDao.findByName(match.homeClubName)
            val awayClub = clubDao.findByName(match.awayClubName)
            if (homeClub != null) {
                clubDao.update(
                    homeClub.copy(
                        wins = homeClub.wins + if (homeScore > awayScore) 1 else 0,
                        draws = homeClub.draws + if (homeScore == awayScore) 1 else 0,
                        losses = homeClub.losses + if (homeScore < awayScore) 1 else 0,
                        goalsFor = homeClub.goalsFor + homeScore,
                        goalsAgainst = homeClub.goalsAgainst + awayScore
                    )
                )
            }
            if (awayClub != null) {
                clubDao.update(
                    awayClub.copy(
                        wins = awayClub.wins + if (awayScore > homeScore) 1 else 0,
                        draws = awayClub.draws + if (awayScore == homeScore) 1 else 0,
                        losses = awayClub.losses + if (awayScore < homeScore) 1 else 0,
                        goalsFor = awayClub.goalsFor + awayScore,
                        goalsAgainst = awayClub.goalsAgainst + homeScore
                    )
                )
            }
        }
    }

    suspend fun deleteMatch(match: MatchEntity) {
        matchLineupDao.deleteForMatch(match.id)
        matchEventDao.deleteForMatch(match.id)
        matchPhotoDao.deleteForMatch(match.id)
        matchDao.delete(match)
    }

    // Live Match Lineup, Events & Photos
    fun observeMatchLineup(matchId: Long): Flow<List<MatchLineupPlayerEntity>> =
        matchLineupDao.observeForMatch(matchId)

    fun observeMatchEvents(matchId: Long): Flow<List<MatchEventEntity>> =
        matchEventDao.observeForMatch(matchId)

    fun observeMatchPhotos(matchId: Long): Flow<List<MatchPhotoEntity>> =
        matchPhotoDao.observeForMatch(matchId)

    suspend fun insertMatchLineup(players: List<MatchLineupPlayerEntity>) {
        if (players.isNotEmpty()) matchLineupDao.insertAll(players)
    }

    suspend fun ensureLineupForMatch(match: MatchEntity, allRegisteredPlayers: List<PlayerEntity>) {
        if (matchLineupDao.countForMatch(match.id) > 0) return
        val spec = TacticsConfig.byName(match.formation)
        val homeRegistered = allRegisteredPlayers.filter { it.clubName.equals(match.homeClubName, ignoreCase = true) }
        val awayRegistered = allRegisteredPlayers.filter { it.clubName.equals(match.awayClubName, ignoreCase = true) }

        val generated = mutableListOf<MatchLineupPlayerEntity>()
        spec.slots.forEachIndexed { idx, slot ->
            val hName = homeRegistered.getOrNull(idx)?.name ?: "Camisa #${slot.defaultNumber}"
            val hNum = homeRegistered.getOrNull(idx)?.shirtNumber ?: slot.defaultNumber
            generated.add(
                MatchLineupPlayerEntity(
                    matchId = match.id,
                    teamSide = "A",
                    slotIndex = idx,
                    isStarter = true,
                    shirtNumber = hNum,
                    name = hName,
                    shortCode = slot.shortCode,
                    fullPosition = slot.fullPosition,
                    hasPaidFee = idx < 7
                )
            )
            val aName = awayRegistered.getOrNull(idx)?.name ?: "Camisa #${slot.defaultNumber}"
            val aNum = awayRegistered.getOrNull(idx)?.shirtNumber ?: slot.defaultNumber
            generated.add(
                MatchLineupPlayerEntity(
                    matchId = match.id,
                    teamSide = "B",
                    slotIndex = idx,
                    isStarter = true,
                    shirtNumber = aNum,
                    name = aName,
                    shortCode = slot.shortCode,
                    fullPosition = slot.fullPosition,
                    hasPaidFee = idx < 6
                )
            )
        }
        // Add 4 substitutes per team on the bench
        val benchSubs = listOf(
            Triple(12, "GR", "Guarda-Redes (GR)"),
            Triple(14, "DC", "Defesa Central (DC)"),
            Triple(16, "MC", "Médio Centro (MC)"),
            Triple(19, "AV", "Avançado (AV)")
        )
        benchSubs.forEachIndexed { i, (num, code, fullPos) ->
            generated.add(
                MatchLineupPlayerEntity(
                    matchId = match.id,
                    teamSide = "A",
                    slotIndex = -1,
                    isStarter = false,
                    shirtNumber = num,
                    name = "Suplente #$num",
                    shortCode = code,
                    fullPosition = fullPos,
                    hasPaidFee = i == 0
                )
            )
            generated.add(
                MatchLineupPlayerEntity(
                    matchId = match.id,
                    teamSide = "B",
                    slotIndex = -1,
                    isStarter = false,
                    shirtNumber = num,
                    name = "Suplente #$num",
                    shortCode = code,
                    fullPosition = fullPos,
                    hasPaidFee = false
                )
            )
        }
        matchLineupDao.insertAll(generated)
    }

    suspend fun updateLineupPlayer(player: MatchLineupPlayerEntity) {
        matchLineupDao.update(player)
    }

    suspend fun addManualLineupPlayer(player: MatchLineupPlayerEntity) {
        matchLineupDao.insert(player)
    }

    suspend fun swapStarterAndSub(
        match: MatchEntity,
        starter: MatchLineupPlayerEntity,
        sub: MatchLineupPlayerEntity,
        minuteLabel: String
    ) {
        matchLineupDao.update(
            starter.copy(
                isStarter = false,
                slotIndex = -1
            )
        )
        matchLineupDao.update(
            sub.copy(
                isStarter = true,
                slotIndex = starter.slotIndex,
                shortCode = starter.shortCode,
                fullPosition = starter.fullPosition
            )
        )
        matchEventDao.insert(
            MatchEventEntity(
                matchId = match.id,
                minuteLabel = minuteLabel,
                teamSide = starter.teamSide,
                eventType = "SUBSTITUICAO",
                playerName = "${sub.name} ↔ ${starter.name}",
                detail = "Entra #${sub.shirtNumber} no lugar de #${starter.shirtNumber} (${starter.shortCode})"
            )
        )
    }

    suspend fun moveStarterToBench(
        match: MatchEntity,
        starter: MatchLineupPlayerEntity,
        minuteLabel: String
    ) {
        matchLineupDao.update(
            starter.copy(
                isStarter = false,
                slotIndex = -1
            )
        )
        matchEventDao.insert(
            MatchEventEntity(
                matchId = match.id,
                minuteLabel = minuteLabel,
                teamSide = starter.teamSide,
                eventType = "SUBSTITUICAO",
                playerName = starter.name,
                detail = "Movido para o banco de suplentes (#${starter.shirtNumber})"
            )
        )
    }

    suspend fun promoteSubToEmptySlot(
        match: MatchEntity,
        sub: MatchLineupPlayerEntity,
        slot: TacticalSlot,
        minuteLabel: String
    ) {
        matchLineupDao.update(
            sub.copy(
                isStarter = true,
                slotIndex = slot.slotIndex,
                shortCode = slot.shortCode,
                fullPosition = slot.fullPosition
            )
        )
        matchEventDao.insert(
            MatchEventEntity(
                matchId = match.id,
                minuteLabel = minuteLabel,
                teamSide = sub.teamSide,
                eventType = "SUBSTITUICAO",
                playerName = sub.name,
                detail = "Entrou em campo como ${slot.shortCode} (#${sub.shirtNumber})"
            )
        )
    }

    suspend fun addMatchEvent(event: MatchEventEntity) {
        matchEventDao.insert(event)
    }

    suspend fun syncPlayerStatToGlobalRanking(
        playerName: String,
        clubName: String,
        championship: String,
        shirtNumber: Int,
        position: String,
        goalsDelta: Int = 0,
        assistsDelta: Int = 0,
        existingPlayers: List<PlayerEntity>
    ) {
        val clean = playerName.trim()
        if (clean.isEmpty()) return
        val existing = existingPlayers.firstOrNull {
            it.name.equals(clean, ignoreCase = true) || it.nickname.equals(clean, ignoreCase = true)
        }
        if (existing != null) {
            playerDao.update(
                existing.copy(
                    goals = (existing.goals + goalsDelta).coerceAtLeast(0),
                    assists = (existing.assists + assistsDelta).coerceAtLeast(0)
                )
            )
        } else if (!clean.startsWith("Camisa #") && !clean.startsWith("Suplente #")) {
            val club = clubDao.findByName(clubName)
            playerDao.insert(
                PlayerEntity(
                    name = clean,
                    nickname = clean.substringBefore(" "),
                    position = position,
                    clubId = club?.id ?: 0,
                    clubName = clubName,
                    clubShortCode = club?.shortCode ?: clubName.take(3).uppercase(),
                    emblemPreset = club?.emblemPreset ?: EmblemPresets.ESMERALDA,
                    championship = championship,
                    shirtNumber = shirtNumber,
                    matchesPlayed = 1,
                    goals = goalsDelta.coerceAtLeast(0),
                    assists = assistsDelta.coerceAtLeast(0)
                )
            )
        }
    }

    suspend fun addMatchPhoto(photo: MatchPhotoEntity) {
        matchPhotoDao.insert(photo)
    }

    suspend fun deleteMatchPhoto(photo: MatchPhotoEntity) {
        matchPhotoDao.delete(photo)
    }

    // Players
    suspend fun savePlayer(player: PlayerEntity) {
        if (player.id == 0L) playerDao.insert(player) else playerDao.update(player)
    }

    suspend fun adjustPlayerStat(
        player: PlayerEntity,
        goalsDelta: Int = 0,
        assistsDelta: Int = 0,
        drawsDelta: Int = 0,
        mvpDelta: Int = 0,
        matchesDelta: Int = 0
    ) {
        playerDao.update(
            player.copy(
                goals = (player.goals + goalsDelta).coerceAtLeast(0),
                assists = (player.assists + assistsDelta).coerceAtLeast(0),
                draws = (player.draws + drawsDelta).coerceAtLeast(0),
                mvpCount = (player.mvpCount + mvpDelta).coerceAtLeast(0),
                matchesPlayed = (player.matchesPlayed + matchesDelta).coerceAtLeast(1)
            )
        )
    }

    suspend fun deletePlayer(player: PlayerEntity) = playerDao.delete(player)

    // Clubs
    suspend fun saveClub(club: ClubEntity) {
        if (club.id == 0L) clubDao.insert(club) else clubDao.update(club)
    }

    suspend fun toggleJoinClub(club: ClubEntity) {
        val joining = !club.isUserMember
        clubDao.update(
            club.copy(
                isUserMember = joining,
                membersCount = (club.membersCount + if (joining) 1 else -1).coerceAtLeast(1)
            )
        )
    }

    suspend fun deleteClub(club: ClubEntity) = clubDao.delete(club)

    // Notices
    suspend fun saveNotice(notice: NoticeEntity) {
        if (notice.id == 0L) noticeDao.insert(notice) else noticeDao.update(notice)
    }

    suspend fun toggleNoticeRead(notice: NoticeEntity) {
        noticeDao.update(notice.copy(isRead = !notice.isRead))
    }

    suspend fun deleteNotice(notice: NoticeEntity) = noticeDao.delete(notice)

    // Ads
    suspend fun saveAd(ad: AdEntity) {
        adDao.insert(ad)
    }

    suspend fun deleteAd(ad: AdEntity) = adDao.delete(ad)

    // Admin: User Licenses
    suspend fun grantOrSuspendUser(email: String, grant: Boolean) {
        val clean = email.trim().lowercase()
        if (clean.isEmpty()) return
        val existing = userLicenseDao.findByEmail(clean)
        val newExpiry = DateUtils.dateIsoWithOffset(30)
        if (existing != null) {
            userLicenseDao.update(
                existing.copy(
                    status = if (grant) "ATIVA" else "SUSPENSA",
                    expiresAtIso = if (grant) DateUtils.addDaysToIso(existing.expiresAtIso, 30) else existing.expiresAtIso
                )
            )
        } else {
            userLicenseDao.insert(
                UserLicenseEntity(
                    email = clean,
                    status = if (grant) "ATIVA" else "SUSPENSA",
                    expiresAtIso = newExpiry,
                    note = "Licença de 1 mês (30 dias)"
                )
            )
        }
    }

    suspend fun toggleUserLicense(license: UserLicenseEntity) {
        val nextActive = license.status != "ATIVA"
        userLicenseDao.update(
            license.copy(
                status = if (nextActive) "ATIVA" else "SUSPENSA",
                expiresAtIso = if (nextActive) DateUtils.addDaysToIso(license.expiresAtIso, 30) else license.expiresAtIso
            )
        )
    }

    suspend fun deleteUserLicense(license: UserLicenseEntity) = userLicenseDao.delete(license)

    // Admin: League Licenses
    suspend fun renewLeague(league: LeagueLicenseEntity) {
        leagueLicenseDao.update(
            league.copy(
                status = "ATIVA",
                expiresAtIso = DateUtils.addDaysToIso(league.expiresAtIso, 30)
            )
        )
    }

    suspend fun addLeague(name: String, location: String, teamsCount: Int) {
        leagueLicenseDao.insert(
            LeagueLicenseEntity(
                name = name.trim(),
                location = location.trim().ifEmpty { "Maputo" },
                teamsCount = teamsCount.coerceIn(4, 32),
                status = "ATIVA",
                expiresAtIso = DateUtils.dateIsoWithOffset(30),
                monthlyFeeMt = 600
            )
        )
    }

    // Payment Proofs
    suspend fun submitPaymentProof(proof: PaymentProofEntity) {
        paymentProofDao.insert(proof)
    }

    suspend fun updateProofStatus(proof: PaymentProofEntity, newStatus: String) {
        paymentProofDao.update(proof.copy(status = newStatus))
    }

    // Support Tickets (Ouvidoria)
    suspend fun submitTicket(ticket: SupportTicketEntity) {
        supportTicketDao.insert(ticket)
    }

    suspend fun replyTicket(ticket: SupportTicketEntity, reply: String) {
        supportTicketDao.update(
            ticket.copy(
                status = "RESPONDIDA",
                adminReply = reply.trim(),
                repliedAtLabel = DateUtils.nowShortLabel()
            )
        )
    }

    suspend fun deleteTicket(ticket: SupportTicketEntity) = supportTicketDao.delete(ticket)

    // Google Sheets Online Sync Snapshot Helpers
    suspend fun exportSnapshot(): SheetsSyncSnapshot {
        return SheetsSyncSnapshot(
            matches = matchDao.getAllOnce(),
            players = playerDao.getAllOnce(),
            clubs = clubDao.getAllOnce(),
            notices = noticeDao.getAllOnce(),
            ads = adDao.getAllOnce(),
            lineups = matchLineupDao.getAllOnce(),
            events = matchEventDao.getAllOnce(),
            updatedAt = DateUtils.nowShortLabel()
        )
    }

    /**
     * Replaces local cached tables with the latest Google Sheets snapshot.
     * If the remote spreadsheet is completely empty (brand-new sheet), keeps local data intact.
     */
    suspend fun applyRemoteSnapshot(snapshot: SheetsSyncSnapshot): Boolean {
        val hasAnyRemoteData = snapshot.matches.isNotEmpty() ||
            snapshot.players.isNotEmpty() ||
            snapshot.clubs.isNotEmpty() ||
            snapshot.notices.isNotEmpty() ||
            snapshot.ads.isNotEmpty()
        if (!hasAnyRemoteData) return false

        return try {
            db.withTransaction {
                if (snapshot.clubs.isNotEmpty()) {
                    clubDao.deleteAll()
                    clubDao.insertAll(snapshot.clubs)
                }
                if (snapshot.players.isNotEmpty()) {
                    playerDao.deleteAll()
                    playerDao.insertAll(snapshot.players)
                }
                if (snapshot.matches.isNotEmpty()) {
                    matchDao.deleteAll()
                    matchDao.insertAll(snapshot.matches)
                }
                if (snapshot.notices.isNotEmpty()) {
                    noticeDao.deleteAll()
                    noticeDao.insertAll(snapshot.notices)
                }
                if (snapshot.ads.isNotEmpty()) {
                    adDao.deleteAll()
                    adDao.insertAll(snapshot.ads)
                }
                if (snapshot.lineups.isNotEmpty()) {
                    matchLineupDao.deleteAll()
                    matchLineupDao.insertAll(snapshot.lineups)
                }
                if (snapshot.events.isNotEmpty()) {
                    matchEventDao.deleteAll()
                    matchEventDao.insertAll(snapshot.events)
                }
            }
            true
        } catch (t: Throwable) {
            Log.e("BeLwezerRepository", "Falha ao gravar snapshot remoto no banco local", t)
            false
        }
    }

    // --- Initial realistic seed data ---

    private fun seedClubs(): List<ClubEntity> = listOf(
        ClubEntity(
            name = "Esmeralda FC",
            shortCode = "ESM",
            neighborhood = "Polana Cimento",
            championship = "Liga BE-Lwezer",
            presidentName = "Carlos Nhantumbo",
            coachName = "Mister Sérgio",
            captainName = "Lucas Rocha",
            foundedYear = 2021,
            accentColorIndex = 0,
            emblemPreset = EmblemPresets.ESMERALDA,
            wins = 9,
            draws = 3,
            losses = 1,
            goalsFor = 34,
            goalsAgainst = 14,
            membersCount = 19,
            isUserMember = true
        ),
        ClubEntity(
            name = "Águia Dourada",
            shortCode = "AGD",
            neighborhood = "Matola Rio",
            championship = "Liga BE-Lwezer",
            presidentName = "Armando Sitoe",
            coachName = "Mister Hélder",
            captainName = "Rafael Mendes",
            foundedYear = 2020,
            accentColorIndex = 1,
            emblemPreset = EmblemPresets.AGUIA_DOURADA,
            wins = 8,
            draws = 2,
            losses = 3,
            goalsFor = 29,
            goalsAgainst = 17,
            membersCount = 17,
            isUserMember = false
        ),
        ClubEntity(
            name = "Estrela Vermelha",
            shortCode = "EST",
            neighborhood = "Alto Maé",
            championship = "Copa do Bairro",
            presidentName = "Filipe Mabjaia",
            coachName = "Mister Rui",
            captainName = "Matheus Costa",
            foundedYear = 2022,
            accentColorIndex = 2,
            emblemPreset = EmblemPresets.ESTRELA_VERMELHA,
            wins = 6,
            draws = 4,
            losses = 3,
            goalsFor = 24,
            goalsAgainst = 19,
            membersCount = 16,
            isUserMember = false
        ),
        ClubEntity(
            name = "Pantera Negra",
            shortCode = "PAN",
            neighborhood = "Zimpeto",
            championship = "Copa do Bairro",
            presidentName = "Nelson Cossa",
            coachName = "Mister Edson",
            captainName = "Gabriel Silva",
            foundedYear = 2019,
            accentColorIndex = 3,
            emblemPreset = EmblemPresets.PANTERA_NEGRA,
            wins = 5,
            draws = 3,
            losses = 5,
            goalsFor = 21,
            goalsAgainst = 22,
            membersCount = 18,
            isUserMember = false
        ),
        ClubEntity(
            name = "Leões do Sul",
            shortCode = "LEO",
            neighborhood = "Costa do Sol",
            championship = "Taça Esmeralda",
            presidentName = "João Mondlane",
            coachName = "Mister Dário",
            captainName = "Bruno Alves",
            foundedYear = 2023,
            accentColorIndex = 4,
            emblemPreset = EmblemPresets.LEOES_DO_SUL,
            wins = 4,
            draws = 2,
            losses = 7,
            goalsFor = 18,
            goalsAgainst = 26,
            membersCount = 15,
            isUserMember = false
        )
    )

    private fun seedPlayers(): List<PlayerEntity> = listOf(
        PlayerEntity(
            name = "Lucas Rocha",
            nickname = "Lucão",
            position = "Avançado",
            clubId = 1,
            clubName = "Esmeralda FC",
            clubShortCode = "ESM",
            emblemPreset = EmblemPresets.ESMERALDA,
            championship = "Liga BE-Lwezer",
            shirtNumber = 9,
            matchesPlayed = 12,
            goals = 16,
            assists = 6,
            draws = 3,
            mvpCount = 5
        ),
        PlayerEntity(
            name = "Rafael Mendes",
            nickname = "Rafa M.",
            position = "Avançado",
            clubId = 2,
            clubName = "Águia Dourada",
            clubShortCode = "AGD",
            emblemPreset = EmblemPresets.AGUIA_DOURADA,
            championship = "Liga BE-Lwezer",
            shirtNumber = 11,
            matchesPlayed = 11,
            goals = 13,
            assists = 5,
            draws = 2,
            mvpCount = 3
        ),
        PlayerEntity(
            name = "Gabriel Silva",
            nickname = "Biel",
            position = "Extremo",
            clubId = 4,
            clubName = "Pantera Negra",
            clubShortCode = "PAN",
            emblemPreset = EmblemPresets.PANTERA_NEGRA,
            championship = "Copa do Bairro",
            shirtNumber = 7,
            matchesPlayed = 10,
            goals = 11,
            assists = 4,
            draws = 3,
            mvpCount = 2
        ),
        PlayerEntity(
            name = "Matheus Costa",
            nickname = "Teteu",
            position = "Médio Centro",
            clubId = 3,
            clubName = "Estrela Vermelha",
            clubShortCode = "EST",
            emblemPreset = EmblemPresets.ESTRELA_VERMELHA,
            championship = "Copa do Bairro",
            shirtNumber = 10,
            matchesPlayed = 12,
            goals = 8,
            assists = 13,
            draws = 4,
            mvpCount = 4
        ),
        PlayerEntity(
            name = "Cauã Ferreira",
            nickname = "Cauã",
            position = "Médio Centro",
            clubId = 1,
            clubName = "Esmeralda FC",
            clubShortCode = "ESM",
            emblemPreset = EmblemPresets.ESMERALDA,
            championship = "Liga BE-Lwezer",
            shirtNumber = 8,
            matchesPlayed = 12,
            goals = 6,
            assists = 10,
            draws = 3,
            mvpCount = 2
        ),
        PlayerEntity(
            name = "Pedro Nhaca",
            nickname = "Pedrinho",
            position = "Lateral",
            clubId = 2,
            clubName = "Águia Dourada",
            clubShortCode = "AGD",
            emblemPreset = EmblemPresets.AGUIA_DOURADA,
            championship = "Liga BE-Lwezer",
            shirtNumber = 6,
            matchesPlayed = 11,
            goals = 4,
            assists = 8,
            draws = 2,
            mvpCount = 1
        ),
        PlayerEntity(
            name = "Thiago Tembe",
            nickname = "Thiagão",
            position = "Defesa Central",
            clubId = 3,
            clubName = "Estrela Vermelha",
            clubShortCode = "EST",
            emblemPreset = EmblemPresets.ESTRELA_VERMELHA,
            championship = "Taça Esmeralda",
            shirtNumber = 4,
            matchesPlayed = 10,
            goals = 3,
            assists = 2,
            draws = 5,
            mvpCount = 2
        ),
        PlayerEntity(
            name = "Bruno Macuácua",
            nickname = "Bruninho",
            position = "Guarda-Redes",
            clubId = 5,
            clubName = "Leões do Sul",
            clubShortCode = "LEO",
            emblemPreset = EmblemPresets.LEOES_DO_SUL,
            championship = "Taça Esmeralda",
            shirtNumber = 1,
            matchesPlayed = 11,
            goals = 0,
            assists = 1,
            draws = 2,
            mvpCount = 3
        )
    )

    private fun seedMatches(): List<MatchEntity> = listOf(
        MatchEntity(
            title = "Jornada 13 • Clássico Ouro",
            championship = "Liga BE-Lwezer",
            homeClubName = "Esmeralda FC",
            homeShortCode = "ESM",
            homeEmblemPreset = EmblemPresets.ESMERALDA,
            awayClubName = "Águia Dourada",
            awayShortCode = "AGD",
            awayEmblemPreset = EmblemPresets.AGUIA_DOURADA,
            fieldName = "Arena Lwezer Society",
            neighborhood = "Polana Cimento",
            dateIso = DateUtils.dateIsoWithOffset(0),
            timeLabel = "19:30",
            format = "Society 7x7",
            feePerPlayer = "150 MT",
            maxPlayers = 14,
            enrolledPlayers = 11,
            isUserEnrolled = true,
            status = MatchStatus.OPEN,
            notes = "Levar colete reserva. Arbitragem confirmada."
        ),
        MatchEntity(
            title = "Pelada Nocturna do Bairro",
            championship = "Copa do Bairro",
            homeClubName = "Estrela Vermelha",
            homeShortCode = "EST",
            homeEmblemPreset = EmblemPresets.ESTRELA_VERMELHA,
            awayClubName = "Pantera Negra",
            awayShortCode = "PAN",
            awayEmblemPreset = EmblemPresets.PANTERA_NEGRA,
            fieldName = "Campo Alto Maé",
            neighborhood = "Alto Maé",
            dateIso = DateUtils.dateIsoWithOffset(0),
            timeLabel = "21:00",
            format = "Futsal 5x5",
            feePerPlayer = "100 MT",
            maxPlayers = 10,
            enrolledPlayers = 7,
            isUserEnrolled = false,
            status = MatchStatus.OPEN,
            notes = "Quadra iluminada com LED."
        ),
        MatchEntity(
            title = "Amistoso de Domingo",
            championship = "Taça Esmeralda",
            homeClubName = "Leões do Sul",
            homeShortCode = "LEO",
            homeEmblemPreset = EmblemPresets.LEOES_DO_SUL,
            awayClubName = "Esmeralda FC",
            awayShortCode = "ESM",
            awayEmblemPreset = EmblemPresets.ESMERALDA,
            fieldName = "Arena Costa do Sol",
            neighborhood = "Costa do Sol",
            dateIso = DateUtils.dateIsoWithOffset(1),
            timeLabel = "16:30",
            format = "Society 7x7",
            feePerPlayer = "150 MT",
            maxPlayers = 14,
            enrolledPlayers = 9,
            isUserEnrolled = false,
            status = MatchStatus.OPEN,
            notes = "Vagas abertas para guarda-redes e médio."
        ),
        MatchEntity(
            title = "Quartos de Final • Taça",
            championship = "Liga BE-Lwezer",
            homeClubName = "Águia Dourada",
            homeShortCode = "AGD",
            homeEmblemPreset = EmblemPresets.AGUIA_DOURADA,
            awayClubName = "Estrela Vermelha",
            awayShortCode = "EST",
            awayEmblemPreset = EmblemPresets.ESTRELA_VERMELHA,
            fieldName = "Estádio Municipal Matola",
            neighborhood = "Matola Rio",
            dateIso = DateUtils.dateIsoWithOffset(2),
            timeLabel = "18:00",
            format = "Campo 11x11",
            feePerPlayer = "200 MT",
            maxPlayers = 22,
            enrolledPlayers = 22,
            isUserEnrolled = true,
            status = MatchStatus.SCHEDULED,
            notes = "Jogo único eliminatório. Em caso de empate, grandes penalidades."
        ),
        MatchEntity(
            title = "Jornada 12 • Liga BE-Lwezer",
            championship = "Liga BE-Lwezer",
            homeClubName = "Esmeralda FC",
            homeShortCode = "ESM",
            homeEmblemPreset = EmblemPresets.ESMERALDA,
            awayClubName = "Estrela Vermelha",
            awayShortCode = "EST",
            awayEmblemPreset = EmblemPresets.ESTRELA_VERMELHA,
            fieldName = "Arena Lwezer Society",
            neighborhood = "Polana Cimento",
            dateIso = DateUtils.dateIsoWithOffset(-1),
            timeLabel = "20:00",
            format = "Society 7x7",
            feePerPlayer = "150 MT",
            maxPlayers = 14,
            enrolledPlayers = 14,
            isUserEnrolled = true,
            status = MatchStatus.FINISHED,
            homeScore = 4,
            awayScore = 2,
            mvpPlayerName = "Lucas Rocha",
            notes = "Hat-trick do Lucão e duas assistências do Cauã."
        ),
        MatchEntity(
            title = "Jornada 11 • Copa do Bairro",
            championship = "Copa do Bairro",
            homeClubName = "Águia Dourada",
            homeShortCode = "AGD",
            homeEmblemPreset = EmblemPresets.AGUIA_DOURADA,
            awayClubName = "Pantera Negra",
            awayShortCode = "PAN",
            awayEmblemPreset = EmblemPresets.PANTERA_NEGRA,
            fieldName = "Campo Zimpeto Sul",
            neighborhood = "Zimpeto",
            dateIso = DateUtils.dateIsoWithOffset(-2),
            timeLabel = "19:00",
            format = "Society 7x7",
            feePerPlayer = "120 MT",
            maxPlayers = 14,
            enrolledPlayers = 14,
            isUserEnrolled = false,
            status = MatchStatus.FINISHED,
            homeScore = 3,
            awayScore = 3,
            mvpPlayerName = "Matheus Costa",
            notes = "Empate vibrante nos descontos."
        )
    )

    private fun seedNotices(): List<NoticeEntity> = listOf(
        NoticeEntity(
            title = "Novo regulamento de desempate no Torneio",
            body = "Em caso de igualdade na tabela de artilharia ou G+, o primeiro critério passa a ser o maior número de prémios MVP.",
            category = "TORNEIO",
            author = "Comissão BE-Lwezer",
            dateLabel = "Hoje • 14:20",
            isPinned = true,
            isRead = false
        ),
        NoticeEntity(
            title = "Refletores LED inaugurados na Arena Lwezer",
            body = "Os jogos nocturnos da Polana Cimento já contam com nova iluminação. Cheguem 15 minutos antes para aquecimento.",
            category = "AVISOS GERAIS",
            author = "Administração",
            dateLabel = "Ontem • 18:45",
            isPinned = true,
            isRead = false
        ),
        NoticeEntity(
            title = "Prazo de inscrição para a Taça Esmeralda",
            body = "Os presidentes dos clubes devem confirmar o plantel até sexta-feira às 20h00.",
            category = "TORNEIO",
            author = "Direção de Provas",
            dateLabel = "Há 2 dias",
            isPinned = false,
            isRead = true
        ),
        NoticeEntity(
            title = "Confirmação de presença até 2h antes",
            body = "Atletas inscritos que não possam comparecer devem libertar a vaga para os suplentes.",
            category = "AVISOS GERAIS",
            author = "Lázaro Atália",
            dateLabel = "Há 3 dias",
            isPinned = false,
            isRead = true
        )
    )

    private fun seedAds(): List<AdEntity> = listOf(
        AdEntity(
            title = "Copa Ouro BE-Lwezer 2026",
            subtitle = "Torneio oficial dos bairros com 16 equipas, troféu dourado, medalhas e prémio para artilheiro e MVP.",
            sponsorName = "Liga BE-Lwezer Oficial",
            category = "OUTROS",
            offerBadge = "INSCRIÇÕES ABERTAS",
            contactInfo = "84 420 8810 • copa@belwezer.mz",
            address = "Polana Cimento, Maputo",
            isFeatured = true
        ),
        AdEntity(
            title = "Churrasqueira Golo de Ouro",
            subtitle = "Frango na brasa, petiscos e bebidas frescas para a equipa depois da pelada. 15% de desconto com camisola do clube.",
            sponsorName = "Restaurante Golo de Ouro",
            category = "RESTAURANTES",
            offerBadge = "15% OFF PÓS-JOGO",
            contactInfo = "84 312 4590",
            address = "Av. Julius Nyerere, 412",
            isFeatured = false
        ),
        AdEntity(
            title = "Barbearia Corte do Craque",
            subtitle = "Degradê, barba e sobrancelha com estilo antes do jogo de fim de semana. Atendimento por marcação.",
            sponsorName = "Barbearia Craque",
            category = "BARBEARIAS",
            offerBadge = "CORTE 250 MT",
            contactInfo = "86 709 1122 • @cortedocraque",
            address = "Alto Maé, Rua da Resistência",
            isFeatured = false
        ),
        AdEntity(
            title = "Auto Oficina Turbo Bairro",
            subtitle = "Revisão rápida, travões, alinhamento e mudança de óleo para membros da liga com diagnóstico gratuito.",
            sponsorName = "Oficina Turbo",
            category = "OFICINAS",
            offerBadge = "DIAGNÓSTICO GRÁTIS",
            contactInfo = "84 998 3341",
            address = "Matola Rio, EN4 Km 11",
            isFeatured = false
        )
    )

    private fun seedUserLicenses(): List<UserLicenseEntity> = listOf(
        UserLicenseEntity(
            email = "carlos.nhantumbo@esmeralda.mz",
            status = "ATIVA",
            expiresAtIso = DateUtils.dateIsoWithOffset(24),
            note = "Presidente • Esmeralda FC"
        ),
        UserLicenseEntity(
            email = "armando.sitoe@aguia.mz",
            status = "ATIVA",
            expiresAtIso = DateUtils.dateIsoWithOffset(12),
            note = "Presidente • Águia Dourada"
        ),
        UserLicenseEntity(
            email = "nelson.cossa@pantera.mz",
            status = "SUSPENSA",
            expiresAtIso = DateUtils.dateIsoWithOffset(-5),
            note = "Aguardando renovação 600 MT"
        )
    )

    private fun seedLeagueLicenses(): List<LeagueLicenseEntity> = listOf(
        LeagueLicenseEntity(
            name = "Liga BE-Lwezer",
            location = "Maputo • Polana",
            teamsCount = 12,
            status = "ATIVA",
            expiresAtIso = DateUtils.dateIsoWithOffset(28),
            monthlyFeeMt = 600
        ),
        LeagueLicenseEntity(
            name = "Copa do Bairro",
            location = "Alto Maé & Zimpeto",
            teamsCount = 10,
            status = "ATIVA",
            expiresAtIso = DateUtils.dateIsoWithOffset(9),
            monthlyFeeMt = 600
        ),
        LeagueLicenseEntity(
            name = "Taça Esmeralda",
            location = "Costa do Sol",
            teamsCount = 8,
            status = "EXPIRADA",
            expiresAtIso = DateUtils.dateIsoWithOffset(-4),
            monthlyFeeMt = 600
        )
    )

    private fun seedPaymentProofs(): List<PaymentProofEntity> = listOf(
        PaymentProofEntity(
            payerEmail = "carlos.nhantumbo@esmeralda.mz",
            leagueName = "Liga BE-Lwezer",
            method = "M-Pesa",
            referenceCode = "MP261205.1422.A9182",
            amountMt = 600,
            submittedAtLabel = "Hoje • 11:30",
            status = "APROVADO"
        ),
        PaymentProofEntity(
            payerEmail = "joao.mondlane@leoes.mz",
            leagueName = "Taça Esmeralda",
            method = "e-Mola",
            referenceCode = "EM261205.1610.X4421",
            amountMt = 600,
            submittedAtLabel = "Hoje • 16:12",
            status = "PENDENTE"
        )
    )

    private fun seedSupportTickets(): List<SupportTicketEntity> = listOf(
        SupportTicketEntity(
            senderName = "Armando Sitoe",
            senderEmail = "armando.sitoe@aguia.mz",
            type = "SUGESTÃO",
            subject = "Horários de domingo mais cedo",
            message = "Seria ótimo agendar os jogos da Matola às 15h30 para aproveitar melhor a luz natural.",
            createdAtLabel = "Hoje • 09:40",
            status = "PENDENTE"
        ),
        SupportTicketEntity(
            senderName = "Filipe Mabjaia",
            senderEmail = "filipe@estrela.mz",
            type = "RECLAMAÇÃO",
            subject = "Atualização de golo da Jornada 11",
            message = "No jogo contra a Pantera Negra faltou contabilizar uma assistência do Teteu.",
            createdAtLabel = "Ontem • 20:15",
            status = "RESPONDIDA",
            adminReply = "Assistência verificada na súmula e atualizada no ranking de líderes!",
            repliedAtLabel = "Hoje • 08:10"
        )
    )
}
