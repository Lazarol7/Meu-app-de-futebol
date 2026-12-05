package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

/**
 * URL do Web App do Google Apps Script ligado à sua Folha de Cálculo do Google.
 * Substitua "COLE_AQUI_SUA_URL" pela URL publicada (ex: https://script.google.com/macros/s/SEU_ID/exec)
 * ou configure diretamente nas Configurações do app (em modo Admin).
 */
const val GOOGLE_SCRIPT_URL = "https://script.google.com/macros/s/AKfycbw_MTTsIRyqcfVyz3B3eQarKWgPMY7RHv4FfNBpA-_2R7v03XwxuEcIZBt-TCZN2ATn4A/exec"

data class SheetsSyncSnapshot(
    val matches: List<MatchEntity>,
    val players: List<PlayerEntity>,
    val clubs: List<ClubEntity>,
    val notices: List<NoticeEntity>,
    val ads: List<AdEntity>,
    val lineups: List<MatchLineupPlayerEntity>,
    val events: List<MatchEventEntity>,
    val updatedAt: String = ""
)

sealed class SyncResult {
    data class Success(val message: String, val snapshot: SheetsSyncSnapshot? = null) : SyncResult()
    data class NotConfigured(val message: String = "URL do Google Sheets ainda não configurada.") : SyncResult()
    data class Error(val message: String) : SyncResult()
}

class GoogleSheetsSyncService(context: Context) {
    private val prefs = runCatching {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }.getOrNull()

    fun getActiveScriptUrl(): String {
        return try {
            val saved = prefs?.getString(KEY_CUSTOM_URL, null)?.trim().orEmpty()
            val candidate = if (saved.isNotEmpty()) saved else GOOGLE_SCRIPT_URL.trim()
            sanitizeUrl(candidate)
        } catch (_: Throwable) {
            sanitizeUrl(GOOGLE_SCRIPT_URL)
        }
    }

    fun setCustomScriptUrl(url: String) {
        try {
            prefs?.edit()?.putString(KEY_CUSTOM_URL, sanitizeUrl(url))?.apply()
        } catch (_: Throwable) {
            // Ignore local storage write failure gracefully
        }
    }

    fun isConfigured(): Boolean {
        val url = getActiveScriptUrl()
        return url.startsWith("https://", ignoreCase = true) &&
            !url.equals("COLE_AQUI_SUA_URL", ignoreCase = true)
    }

    private fun sanitizeUrl(raw: String): String {
        return raw.trim()
            .replace("[", "")
            .replace("]", "")
            .trim()
    }

    suspend fun fetchSnapshot(): SyncResult = withContext(Dispatchers.IO) {
        val endpoint = getActiveScriptUrl()
        if (!isConfigured()) return@withContext SyncResult.NotConfigured()

        try {
            val raw = executeGetWithRedirects(endpoint).trim()
            if (raw.isEmpty() || raw == "{}" || raw == "[]") {
                return@withContext SyncResult.Success(
                    message = "Planilha vazia. A usar dados locais.",
                    snapshot = SheetsSyncSnapshot(
                        matches = emptyList(),
                        players = emptyList(),
                        clubs = emptyList(),
                        notices = emptyList(),
                        ads = emptyList(),
                        lineups = emptyList(),
                        events = emptyList(),
                        updatedAt = DateUtils.nowShortLabel()
                    )
                )
            }
            if (!raw.startsWith("{")) {
                return@withContext SyncResult.Error(
                    "Resposta inválida do Google Sheets (verifique se o Apps Script está público para 'Qualquer pessoa')."
                )
            }
            val root = JSONObject(raw)
            if (root.has("error") && !root.isNull("error")) {
                val errMsg = root.optString("error", "").trim()
                if (errMsg.isNotEmpty()) {
                    return@withContext SyncResult.Error(errMsg)
                }
            }
            if (root.optString("status").equals("error", ignoreCase = true)) {
                return@withContext SyncResult.Error(
                    root.optString("message", "Erro na planilha.").ifBlank { "Erro na planilha." }
                )
            }
            val data = root.optJSONObject("data") ?: root
            val snapshot = SheetsSyncSnapshot(
                matches = parseMatches(data.optJSONArray("matches")),
                players = parsePlayers(data.optJSONArray("players")),
                clubs = parseClubs(data.optJSONArray("clubs")),
                notices = parseNotices(data.optJSONArray("notices")),
                ads = parseAds(data.optJSONArray("ads")),
                lineups = parseLineups(data.optJSONArray("lineups")),
                events = parseEvents(data.optJSONArray("events")),
                updatedAt = root.optString("updatedAt", "").ifBlank { DateUtils.nowShortLabel() }
            )
            SyncResult.Success("Dados atualizados da planilha!", snapshot)
        } catch (t: Throwable) {
            SyncResult.Error("Falha ao buscar Google Sheets: ${t.localizedMessage ?: "verifique a ligação"}")
        }
    }

    suspend fun pushSnapshot(snapshot: SheetsSyncSnapshot): SyncResult = withContext(Dispatchers.IO) {
        val endpoint = getActiveScriptUrl()
        if (!isConfigured()) return@withContext SyncResult.NotConfigured()

        try {
            val payload = JSONObject().apply {
                put("action", "sync_all")
                put("updatedAt", DateUtils.nowShortLabel())
                put("matches", serializeMatches(snapshot.matches))
                put("players", serializePlayers(snapshot.players))
                put("clubs", serializeClubs(snapshot.clubs))
                put("notices", serializeNotices(snapshot.notices))
                put("ads", serializeAds(snapshot.ads))
                put("lineups", serializeLineups(snapshot.lineups))
                put("events", serializeEvents(snapshot.events))
            }.toString()

            val response = executePostForAppsScript(endpoint, payload).trim()
            if (response.startsWith("{")) {
                val obj = JSONObject(response)
                if (obj.optString("status").equals("error", ignoreCase = true)) {
                    return@withContext SyncResult.Error(obj.optString("message", "Erro ao gravar na planilha."))
                }
            }
            SyncResult.Success("Alterações gravadas no Google Sheets!")
        } catch (t: Throwable) {
            SyncResult.Error("Erro ao enviar para Google Sheets: ${t.localizedMessage ?: "tente novamente"}")
        }
    }

    private fun executeGetWithRedirects(urlString: String, depth: Int = 0): String {
        if (depth > 5) throw IllegalStateException("Muitos redirecionamentos.")
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            instanceFollowRedirects = false
            setRequestProperty("Accept", "application/json")
        }
        return try {
            val code = conn.responseCode
            if (code in listOf(301, 302, 303, 307, 308)) {
                val location = conn.getHeaderField("Location")
                    ?: throw IllegalStateException("Redirecionamento sem destino.")
                conn.disconnect()
                return executeGetWithRedirects(location, depth + 1)
            }
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = if (stream != null) {
                BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
            } else {
                ""
            }
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code: ${body.take(120)}")
            }
            body
        } finally {
            conn.disconnect()
        }
    }

    /**
     * Google Apps Script executes doPost() on the initial POST request and returns
     * HTTP 302 redirecting to script.googleusercontent.com, where the JSON response
     * must be read with a GET request.
     */
    private fun executePostForAppsScript(urlString: String, jsonBody: String): String {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            instanceFollowRedirects = false
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            setRequestProperty("Accept", "application/json")
        }
        return try {
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(jsonBody)
                writer.flush()
            }
            val code = conn.responseCode
            if (code in listOf(301, 302, 303)) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (!location.isNullOrBlank()) {
                    return executeGetWithRedirects(location, 1)
                }
                return """{"status":"ok"}"""
            }
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = if (stream != null) {
                BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
            } else {
                ""
            }
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code: ${body.take(120)}")
            }
            body
        } finally {
            conn.disconnect()
        }
    }

    // ---- Serialization ----

    private fun serializeMatches(list: List<MatchEntity>) = JSONArray().apply {
        list.forEach { m ->
            put(JSONObject().apply {
                put("id", m.id)
                put("title", m.title)
                put("championship", m.championship)
                put("homeClubName", m.homeClubName)
                put("homeShortCode", m.homeShortCode)
                put("homeEmblemPreset", m.homeEmblemPreset)
                put("awayClubName", m.awayClubName)
                put("awayShortCode", m.awayShortCode)
                put("awayEmblemPreset", m.awayEmblemPreset)
                put("visitorMode", m.visitorMode)
                put("formation", m.formation)
                put("fieldName", m.fieldName)
                put("neighborhood", m.neighborhood)
                put("dateIso", m.dateIso)
                put("timeLabel", m.timeLabel)
                put("format", m.format)
                put("feePerPlayer", m.feePerPlayer)
                put("feeAmountMzn", m.feeAmountMzn)
                put("maxPlayers", m.maxPlayers)
                put("enrolledPlayers", m.enrolledPlayers)
                put("isUserEnrolled", m.isUserEnrolled)
                put("status", m.status)
                put("homeScore", m.homeScore ?: JSONObject.NULL)
                put("awayScore", m.awayScore ?: JSONObject.NULL)
                put("elapsedSeconds", m.elapsedSeconds)
                put("addedMinutes", m.addedMinutes)
                put("periodLabel", m.periodLabel)
                put("isLiveBroadcast", m.isLiveBroadcast)
                put("mvpPlayerName", m.mvpPlayerName)
                put("notes", m.notes)
            })
        }
    }

    private fun serializePlayers(list: List<PlayerEntity>) = JSONArray().apply {
        list.forEach { p ->
            put(JSONObject().apply {
                put("id", p.id)
                put("name", p.name)
                put("nickname", p.nickname)
                put("position", p.position)
                put("clubId", p.clubId)
                put("clubName", p.clubName)
                put("clubShortCode", p.clubShortCode)
                put("emblemPreset", p.emblemPreset)
                put("championship", p.championship)
                put("shirtNumber", p.shirtNumber)
                put("matchesPlayed", p.matchesPlayed)
                put("goals", p.goals)
                put("assists", p.assists)
                put("draws", p.draws)
                put("mvpCount", p.mvpCount)
            })
        }
    }

    private fun serializeClubs(list: List<ClubEntity>) = JSONArray().apply {
        list.forEach { c ->
            put(JSONObject().apply {
                put("id", c.id)
                put("name", c.name)
                put("shortCode", c.shortCode)
                put("neighborhood", c.neighborhood)
                put("championship", c.championship)
                put("presidentName", c.presidentName)
                put("coachName", c.coachName)
                put("captainName", c.captainName)
                put("foundedYear", c.foundedYear)
                put("accentColorIndex", c.accentColorIndex)
                put("emblemPreset", c.emblemPreset)
                put("wins", c.wins)
                put("draws", c.draws)
                put("losses", c.losses)
                put("goalsFor", c.goalsFor)
                put("goalsAgainst", c.goalsAgainst)
                put("membersCount", c.membersCount)
                put("isUserMember", c.isUserMember)
            })
        }
    }

    private fun serializeNotices(list: List<NoticeEntity>) = JSONArray().apply {
        list.forEach { n ->
            put(JSONObject().apply {
                put("id", n.id)
                put("title", n.title)
                put("body", n.body)
                put("category", n.category)
                put("author", n.author)
                put("dateLabel", n.dateLabel)
                put("isPinned", n.isPinned)
                put("isRead", n.isRead)
            })
        }
    }

    private fun serializeAds(list: List<AdEntity>) = JSONArray().apply {
        list.forEach { a ->
            put(JSONObject().apply {
                put("id", a.id)
                put("title", a.title)
                put("subtitle", a.subtitle)
                put("sponsorName", a.sponsorName)
                put("category", a.category)
                put("offerBadge", a.offerBadge)
                put("contactInfo", a.contactInfo)
                put("address", a.address)
                put("isFeatured", a.isFeatured)
            })
        }
    }

    private fun serializeLineups(list: List<MatchLineupPlayerEntity>) = JSONArray().apply {
        list.forEach { l ->
            put(JSONObject().apply {
                put("id", l.id)
                put("matchId", l.matchId)
                put("teamSide", l.teamSide)
                put("slotIndex", l.slotIndex)
                put("isStarter", l.isStarter)
                put("shirtNumber", l.shirtNumber)
                put("name", l.name)
                put("shortCode", l.shortCode)
                put("fullPosition", l.fullPosition)
                put("goalsInMatch", l.goalsInMatch)
                put("assistsInMatch", l.assistsInMatch)
                put("yellowCards", l.yellowCards)
                put("redCards", l.redCards)
                put("hasPaidFee", l.hasPaidFee)
            })
        }
    }

    private fun serializeEvents(list: List<MatchEventEntity>) = JSONArray().apply {
        list.forEach { e ->
            put(JSONObject().apply {
                put("id", e.id)
                put("matchId", e.matchId)
                put("minuteLabel", e.minuteLabel)
                put("teamSide", e.teamSide)
                put("eventType", e.eventType)
                put("playerName", e.playerName)
                put("detail", e.detail)
            })
        }
    }

    // ---- Deserialization ----

    private fun JSONObject.optNullableInt(key: String): Int? {
        if (!has(key) || isNull(key)) return null
        val raw = opt(key)?.toString()?.trim().orEmpty()
        if (raw.isEmpty() || raw.equals("null", ignoreCase = true)) return null
        return raw.toDoubleOrNull()?.toInt()
    }

    private fun JSONObject.optFlexibleBool(key: String, default: Boolean = false): Boolean {
        if (!has(key) || isNull(key)) return default
        return when (val v = opt(key)) {
            is Boolean -> v
            is Number -> v.toInt() != 0
            is String -> v.equals("true", ignoreCase = true) || v == "1" || v.equals("sim", ignoreCase = true)
            else -> default
        }
    }

    private fun JSONObject.optFlexibleLong(key: String, default: Long = 0L): Long {
        if (!has(key) || isNull(key)) return default
        return opt(key)?.toString()?.trim()?.toDoubleOrNull()?.toLong() ?: default
    }

    private fun JSONObject.optFlexibleInt(key: String, default: Int = 0): Int {
        if (!has(key) || isNull(key)) return default
        return opt(key)?.toString()?.trim()?.toDoubleOrNull()?.toInt() ?: default
    }

    private fun parseMatches(arr: JSONArray?): List<MatchEntity> {
        if (arr == null || arr.length() == 0) return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            runCatching {
                val o = arr.optJSONObject(i) ?: return@runCatching null
                val home = o.optString("homeClubName").trim()
                val away = o.optString("awayClubName").trim()
                if (home.isEmpty() && away.isEmpty()) return@runCatching null
                MatchEntity(
                    id = o.optFlexibleLong("id"),
                    title = o.optString("title", "$home vs $away").ifBlank { "$home vs $away" },
                    championship = o.optString("championship", "Liga BE-Lwezer").ifBlank { "Liga BE-Lwezer" },
                    homeClubName = home.ifEmpty { "Equipa A" },
                    homeShortCode = o.optString("homeShortCode", home.take(3).uppercase()).ifBlank { "EQA" },
                    homeEmblemPreset = o.optString("homeEmblemPreset", EmblemPresets.ESMERALDA).ifBlank { EmblemPresets.ESMERALDA },
                    awayClubName = away.ifEmpty { "Equipa B" },
                    awayShortCode = o.optString("awayShortCode", away.take(3).uppercase()).ifBlank { "EQB" },
                    awayEmblemPreset = o.optString("awayEmblemPreset", EmblemPresets.AGUIA_DOURADA).ifBlank { EmblemPresets.AGUIA_DOURADA },
                    visitorMode = o.optString("visitorMode", "CLUBE").ifBlank { "CLUBE" },
                    formation = o.optString("formation", "4-3-3 Ofensivo Clássico").ifBlank { "4-3-3 Ofensivo Clássico" },
                    fieldName = o.optString("fieldName", "Arena Lwezer").ifBlank { "Arena Lwezer" },
                    neighborhood = o.optString("neighborhood", "Maputo").ifBlank { "Maputo" },
                    dateIso = o.optString("dateIso", DateUtils.dateIsoWithOffset(0)).ifBlank { DateUtils.dateIsoWithOffset(0) },
                    timeLabel = o.optString("timeLabel", "19:00").ifBlank { "19:00" },
                    format = o.optString("format", "Campo 11x11").ifBlank { "Campo 11x11" },
                    feePerPlayer = o.optString("feePerPlayer", "150 MT").ifBlank { "150 MT" },
                    feeAmountMzn = o.optFlexibleInt("feeAmountMzn", 150).coerceAtLeast(0),
                    maxPlayers = o.optFlexibleInt("maxPlayers", 22).coerceIn(2, 50),
                    enrolledPlayers = o.optFlexibleInt("enrolledPlayers", 0).coerceAtLeast(0),
                    isUserEnrolled = o.optFlexibleBool("isUserEnrolled", false),
                    status = o.optString("status", MatchStatus.OPEN).ifBlank { MatchStatus.OPEN },
                    homeScore = o.optNullableInt("homeScore"),
                    awayScore = o.optNullableInt("awayScore"),
                    elapsedSeconds = o.optFlexibleInt("elapsedSeconds", 0).coerceAtLeast(0),
                    addedMinutes = o.optFlexibleInt("addedMinutes", 0).coerceAtLeast(0),
                    periodLabel = o.optString("periodLabel", "1º Tempo").ifBlank { "1º Tempo" },
                    isLiveBroadcast = o.optFlexibleBool("isLiveBroadcast", false),
                    mvpPlayerName = o.optString("mvpPlayerName", ""),
                    notes = o.optString("notes", "")
                )
            }.getOrNull()
        }
    }

    private fun parsePlayers(arr: JSONArray?): List<PlayerEntity> {
        if (arr == null || arr.length() == 0) return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            runCatching {
                val o = arr.optJSONObject(i) ?: return@runCatching null
                val name = o.optString("name").trim()
                if (name.isEmpty()) return@runCatching null
                PlayerEntity(
                    id = o.optFlexibleLong("id"),
                    name = name,
                    nickname = o.optString("nickname", name).ifBlank { name },
                    position = o.optString("position", "Avançado").ifBlank { "Avançado" },
                    clubId = o.optFlexibleLong("clubId", 0L),
                    clubName = o.optString("clubName", "Esmeralda FC").ifBlank { "Esmeralda FC" },
                    clubShortCode = o.optString("clubShortCode", "BLW").ifBlank { "BLW" },
                    emblemPreset = o.optString("emblemPreset", EmblemPresets.ESMERALDA).ifBlank { EmblemPresets.ESMERALDA },
                    championship = o.optString("championship", "Liga BE-Lwezer").ifBlank { "Liga BE-Lwezer" },
                    shirtNumber = o.optFlexibleInt("shirtNumber", 9).coerceIn(1, 99),
                    matchesPlayed = o.optFlexibleInt("matchesPlayed", 1).coerceAtLeast(0),
                    goals = o.optFlexibleInt("goals", 0).coerceAtLeast(0),
                    assists = o.optFlexibleInt("assists", 0).coerceAtLeast(0),
                    draws = o.optFlexibleInt("draws", 0).coerceAtLeast(0),
                    mvpCount = o.optFlexibleInt("mvpCount", 0).coerceAtLeast(0)
                )
            }.getOrNull()
        }
    }

    private fun parseClubs(arr: JSONArray?): List<ClubEntity> {
        if (arr == null || arr.length() == 0) return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            runCatching {
                val o = arr.optJSONObject(i) ?: return@runCatching null
                val name = o.optString("name").trim()
                if (name.isEmpty()) return@runCatching null
                ClubEntity(
                    id = o.optFlexibleLong("id"),
                    name = name,
                    shortCode = o.optString("shortCode", name.take(3).uppercase()).ifBlank { "CLB" },
                    neighborhood = o.optString("neighborhood", "Maputo").ifBlank { "Maputo" },
                    championship = o.optString("championship", "Liga BE-Lwezer").ifBlank { "Liga BE-Lwezer" },
                    presidentName = o.optString("presidentName", "Direção Local"),
                    coachName = o.optString("coachName", "Mister Principal"),
                    captainName = o.optString("captainName", "Capitão"),
                    foundedYear = o.optFlexibleInt("foundedYear", 2023),
                    accentColorIndex = o.optFlexibleInt("accentColorIndex", 0),
                    emblemPreset = o.optString("emblemPreset", EmblemPresets.ESMERALDA).ifBlank { EmblemPresets.ESMERALDA },
                    wins = o.optFlexibleInt("wins", 0).coerceAtLeast(0),
                    draws = o.optFlexibleInt("draws", 0).coerceAtLeast(0),
                    losses = o.optFlexibleInt("losses", 0).coerceAtLeast(0),
                    goalsFor = o.optFlexibleInt("goalsFor", 0).coerceAtLeast(0),
                    goalsAgainst = o.optFlexibleInt("goalsAgainst", 0).coerceAtLeast(0),
                    membersCount = o.optFlexibleInt("membersCount", 16).coerceAtLeast(1),
                    isUserMember = o.optFlexibleBool("isUserMember", false)
                )
            }.getOrNull()
        }
    }

    private fun parseNotices(arr: JSONArray?): List<NoticeEntity> {
        if (arr == null || arr.length() == 0) return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            runCatching {
                val o = arr.optJSONObject(i) ?: return@runCatching null
                val title = o.optString("title").trim()
                if (title.isEmpty()) return@runCatching null
                NoticeEntity(
                    id = o.optFlexibleLong("id"),
                    title = title,
                    body = o.optString("body", ""),
                    category = o.optString("category", "AVISOS GERAIS").ifBlank { "AVISOS GERAIS" },
                    author = o.optString("author", "Administração"),
                    dateLabel = o.optString("dateLabel", DateUtils.nowShortLabel()),
                    isPinned = o.optFlexibleBool("isPinned", false),
                    isRead = o.optFlexibleBool("isRead", false)
                )
            }.getOrNull()
        }
    }

    private fun parseAds(arr: JSONArray?): List<AdEntity> {
        if (arr == null || arr.length() == 0) return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            runCatching {
                val o = arr.optJSONObject(i) ?: return@runCatching null
                val title = o.optString("title").trim()
                if (title.isEmpty()) return@runCatching null
                AdEntity(
                    id = o.optFlexibleLong("id"),
                    title = title,
                    subtitle = o.optString("subtitle", ""),
                    sponsorName = o.optString("sponsorName", ""),
                    category = o.optString("category", "OUTROS").ifBlank { "OUTROS" },
                    offerBadge = o.optString("offerBadge", "DESTAQUE"),
                    contactInfo = o.optString("contactInfo", ""),
                    address = o.optString("address", ""),
                    isFeatured = o.optFlexibleBool("isFeatured", false)
                )
            }.getOrNull()
        }
    }

    private fun parseLineups(arr: JSONArray?): List<MatchLineupPlayerEntity> {
        if (arr == null || arr.length() == 0) return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            runCatching {
                val o = arr.optJSONObject(i) ?: return@runCatching null
                val matchId = o.optFlexibleLong("matchId", -1L)
                if (matchId <= 0L) return@runCatching null
                MatchLineupPlayerEntity(
                    id = o.optFlexibleLong("id"),
                    matchId = matchId,
                    teamSide = o.optString("teamSide", "A").ifBlank { "A" },
                    slotIndex = o.optFlexibleInt("slotIndex", -1),
                    isStarter = o.optFlexibleBool("isStarter", true),
                    shirtNumber = o.optFlexibleInt("shirtNumber", 1).coerceIn(1, 99),
                    name = o.optString("name", "Atleta").ifBlank { "Atleta" },
                    shortCode = o.optString("shortCode", "MC").ifBlank { "MC" },
                    fullPosition = o.optString("fullPosition", "Médio Centro (MC)").ifBlank { "Médio Centro (MC)" },
                    goalsInMatch = o.optFlexibleInt("goalsInMatch", 0).coerceAtLeast(0),
                    assistsInMatch = o.optFlexibleInt("assistsInMatch", 0).coerceAtLeast(0),
                    yellowCards = o.optFlexibleInt("yellowCards", 0).coerceAtLeast(0),
                    redCards = o.optFlexibleInt("redCards", 0).coerceAtLeast(0),
                    hasPaidFee = o.optFlexibleBool("hasPaidFee", false)
                )
            }.getOrNull()
        }
    }

    private fun parseEvents(arr: JSONArray?): List<MatchEventEntity> {
        if (arr == null || arr.length() == 0) return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            runCatching {
                val o = arr.optJSONObject(i) ?: return@runCatching null
                val matchId = o.optFlexibleLong("matchId", -1L)
                if (matchId <= 0L) return@runCatching null
                MatchEventEntity(
                    id = o.optFlexibleLong("id"),
                    matchId = matchId,
                    minuteLabel = o.optString("minuteLabel", "1'"),
                    teamSide = o.optString("teamSide", "A").ifBlank { "A" },
                    eventType = o.optString("eventType", "SISTEMA").ifBlank { "SISTEMA" },
                    playerName = o.optString("playerName", ""),
                    detail = o.optString("detail", "")
                )
            }.getOrNull()
        }
    }

    companion object {
        private const val PREFS_NAME = "belwezer_sheets_sync"
        private const val KEY_CUSTOM_URL = "custom_google_script_url"
        private const val TIMEOUT_MS = 18_000
    }
}
