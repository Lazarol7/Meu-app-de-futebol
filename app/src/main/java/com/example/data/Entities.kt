package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlin.math.roundToInt

object MatchStatus {
    const val OPEN = "OPEN"
    const val SCHEDULED = "SCHEDULED"
    const val FINISHED = "FINISHED"
}

object EmblemPresets {
    const val ESMERALDA = "ESMERALDA_FC"
    const val ESTRELA_VERMELHA = "ESTRELA_VERMELHA"
    const val AGUIA_DOURADA = "AGUIA_DOURADA"
    const val PANTERA_NEGRA = "PANTERA_NEGRA"
    const val LEOES_DO_SUL = "LEOES_DO_SUL"
    const val COROA_DOURADA = "COROA_DOURADA"

    data class PresetInfo(val key: String, val label: String, val shortCode: String)

    val all = listOf(
        PresetInfo(ESMERALDA, "Esmeralda FC", "ESM"),
        PresetInfo(ESTRELA_VERMELHA, "Estrela Vermelha", "EST"),
        PresetInfo(AGUIA_DOURADA, "Águia Dourada", "AGD"),
        PresetInfo(PANTERA_NEGRA, "Pantera Negra", "PAN"),
        PresetInfo(LEOES_DO_SUL, "Leões do Sul", "LEO"),
        PresetInfo(COROA_DOURADA, "Coroa Dourada", "COR")
    )
}

object PlayerPositions {
    val all = listOf(
        "Guarda-Redes",
        "Defesa Central",
        "Lateral",
        "Médio Centro",
        "Extremo",
        "Avançado"
    )

    fun shortLabel(position: String): String = when {
        position.contains("Guarda", ignoreCase = true) || position == "GR" || position == "GOL" -> "GR"
        position.contains("Defesa", ignoreCase = true) || position == "DC" || position == "ZAG" -> "DC"
        position.contains("Lateral", ignoreCase = true) || position == "LAT" -> "LAT"
        position.contains("Médio", ignoreCase = true) || position == "MC" || position == "MEI" -> "MC"
        position.contains("Extremo", ignoreCase = true) || position == "EXT" -> "EXT"
        else -> "AV"
    }
}

@Entity(tableName = "clubs")
data class ClubEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val shortCode: String,
    val neighborhood: String,
    val championship: String = "Liga BE-Lwezer",
    val presidentName: String = "Direção Local",
    val coachName: String = "Mister Principal",
    val captainName: String = "Capitão",
    val foundedYear: Int = 2023,
    val accentColorIndex: Int = 0,
    val emblemPreset: String = EmblemPresets.ESMERALDA,
    val customEmblemPath: String = "",
    val wins: Int = 0,
    val draws: Int = 0,
    val losses: Int = 0,
    val goalsFor: Int = 0,
    val goalsAgainst: Int = 0,
    val membersCount: Int = 16,
    val isUserMember: Boolean = false
) {
    val points: Int get() = (wins * 3) + draws
    val matchesPlayed: Int get() = wins + draws + losses
    val goalDifference: Int get() = goalsFor - goalsAgainst
}

@Entity(tableName = "players")
data class PlayerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val nickname: String,
    val position: String,
    val clubId: Long,
    val clubName: String,
    val clubShortCode: String = "BLW",
    val emblemPreset: String = EmblemPresets.ESMERALDA,
    val championship: String = "Liga BE-Lwezer",
    val shirtNumber: Int,
    val matchesPlayed: Int = 1,
    val goals: Int = 0,
    val assists: Int = 0,
    val draws: Int = 0,
    val mvpCount: Int = 0
) {
    val gPlus: Int get() = goals + assists
    val goalsPerMatch: Float
        get() = if (matchesPlayed > 0) goals.toFloat() / matchesPlayed.toFloat() else 0f
}

@Entity(tableName = "matches")
data class MatchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val championship: String = "Liga BE-Lwezer",
    val homeClubName: String,
    val homeShortCode: String,
    val homeEmblemPreset: String = EmblemPresets.ESMERALDA,
    val awayClubName: String,
    val awayShortCode: String,
    val awayEmblemPreset: String = EmblemPresets.AGUIA_DOURADA,
    val visitorMode: String = "CLUBE", // CLUBE, RIVAL, INTERNO
    val formation: String = "4-3-3 Ofensivo Clássico",
    val fieldName: String,
    val neighborhood: String,
    val dateIso: String,
    val timeLabel: String,
    val format: String,
    val feePerPlayer: String,
    val feeAmountMzn: Int = 150,
    val maxPlayers: Int = 22,
    val enrolledPlayers: Int = 14,
    val isUserEnrolled: Boolean = false,
    val status: String = MatchStatus.OPEN,
    val homeScore: Int? = null,
    val awayScore: Int? = null,
    val elapsedSeconds: Int = 0,
    val addedMinutes: Int = 0,
    val periodLabel: String = "1º Tempo",
    val isLiveBroadcast: Boolean = false,
    val mvpPlayerName: String = "",
    val notes: String = ""
)

@Entity(tableName = "match_lineup_players")
data class MatchLineupPlayerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val matchId: Long,
    val teamSide: String, // "A" (Mandante) ou "B" (Visitante)
    val slotIndex: Int,   // 0..10 para titulares, -1 para banco de suplentes
    val isStarter: Boolean = true,
    val shirtNumber: Int,
    val name: String,
    val shortCode: String,
    val fullPosition: String,
    val goalsInMatch: Int = 0,
    val assistsInMatch: Int = 0,
    val yellowCards: Int = 0,
    val redCards: Int = 0,
    val hasPaidFee: Boolean = false
)

@Entity(tableName = "match_events")
data class MatchEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val matchId: Long,
    val minuteLabel: String,
    val teamSide: String, // "A" ou "B"
    val eventType: String, // GOLO, ASSISTENCIA, PENALTI, LIVRE, AMARELO, VERMELHO, SUBSTITUICAO, SISTEMA
    val playerName: String,
    val detail: String
)

@Entity(tableName = "match_photos")
data class MatchPhotoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val matchId: Long,
    val filePath: String,
    val caption: String = "",
    val addedAtLabel: String = ""
)

@Entity(tableName = "notices")
data class NoticeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String,
    val category: String, // "AVISOS GERAIS" ou "TORNEIO"
    val author: String,
    val dateLabel: String,
    val isPinned: Boolean = false,
    val isRead: Boolean = false
)

@Entity(tableName = "ads")
data class AdEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subtitle: String,
    val sponsorName: String,
    val category: String, // "RESTAURANTES", "BARBEARIAS", "OFICINAS", "OUTROS"
    val offerBadge: String,
    val contactInfo: String,
    val address: String = "",
    val isFeatured: Boolean = false
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Lázaro Atália",
    val email: String = "lazaroatalia80@gmail.com",
    val isAdmin: Boolean = true,
    val clubName: String = "Esmeralda FC",
    val emblemPreset: String = EmblemPresets.ESMERALDA,
    val customEmblemPath: String = "",
    val avatarPath: String = "",
    val position: String = "Médio Centro",
    val defenseRating: Int = 4,
    val passRating: Int = 5,
    val finishingRating: Int = 4
) {
    val statusBadge: String get() = if (isAdmin) "Admin" else "Conta Ativa"

    /** Weighted OVR (40..99) calculated automatically from 1..5 attributes & position */
    val ovr: Int
        get() {
            val (wD, wP, wF) = when (position) {
                "Guarda-Redes", "Defesa Central" -> Triple(0.55f, 0.30f, 0.15f)
                "Lateral" -> Triple(0.40f, 0.40f, 0.20f)
                "Médio Centro" -> Triple(0.25f, 0.50f, 0.25f)
                "Extremo" -> Triple(0.15f, 0.40f, 0.45f)
                else -> Triple(0.10f, 0.30f, 0.60f) // Avançado
            }
            val weighted = (defenseRating * wD) + (passRating * wP) + (finishingRating * wF)
            // Scale 1.0..5.0 cleanly into realistic football OVR 55..99
            return (44f + (weighted * 11f)).roundToInt().coerceIn(55, 99)
        }

    val averageStars: Float
        get() = (defenseRating + passRating + finishingRating) / 3f
}

@Entity(tableName = "user_licenses")
data class UserLicenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val email: String,
    val status: String = "ATIVA", // "ATIVA" ou "SUSPENSA"
    val expiresAtIso: String,
    val note: String = "Licença 1 mês"
)

@Entity(tableName = "league_licenses")
data class LeagueLicenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val location: String,
    val teamsCount: Int = 8,
    val status: String = "ATIVA", // "ATIVA" ou "EXPIRADA"
    val expiresAtIso: String,
    val monthlyFeeMt: Int = 600
)

@Entity(tableName = "payment_proofs")
data class PaymentProofEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val payerEmail: String,
    val leagueName: String,
    val method: String, // "M-Pesa" ou "e-Mola"
    val referenceCode: String,
    val amountMt: Int = 600,
    val submittedAtLabel: String,
    val status: String = "PENDENTE", // "PENDENTE", "APROVADO", "REJEITADO"
    val receiptPath: String = ""
)

@Entity(tableName = "support_tickets")
data class SupportTicketEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val senderName: String,
    val senderEmail: String,
    val type: String = "SUGESTÃO", // "RECLAMAÇÃO", "SUGESTÃO", "SUPORTE"
    val subject: String,
    val message: String,
    val createdAtLabel: String,
    val status: String = "PENDENTE", // "PENDENTE" ou "RESPONDIDA"
    val adminReply: String = "",
    val repliedAtLabel: String = ""
)
