package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ClubDao {
    @Query("SELECT * FROM clubs ORDER BY (wins * 3 + draws) DESC, (goalsFor - goalsAgainst) DESC, goalsFor DESC")
    fun observeAllClubs(): Flow<List<ClubEntity>>

    @Query("SELECT COUNT(*) FROM clubs")
    suspend fun count(): Int

    @Query("SELECT * FROM clubs WHERE name = :name LIMIT 1")
    suspend fun findByName(name: String): ClubEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(club: ClubEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(clubs: List<ClubEntity>)

    @Update
    suspend fun update(club: ClubEntity)

    @Delete
    suspend fun delete(club: ClubEntity)

    @Query("SELECT * FROM clubs ORDER BY id ASC")
    suspend fun getAllOnce(): List<ClubEntity>

    @Query("DELETE FROM clubs")
    suspend fun deleteAll()
}

@Dao
interface PlayerDao {
    @Query("SELECT * FROM players ORDER BY goals DESC, assists DESC, mvpCount DESC")
    fun observeAllPlayers(): Flow<List<PlayerEntity>>

    @Query("SELECT COUNT(*) FROM players")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(player: PlayerEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(players: List<PlayerEntity>)

    @Update
    suspend fun update(player: PlayerEntity)

    @Delete
    suspend fun delete(player: PlayerEntity)

    @Query("SELECT * FROM players ORDER BY id ASC")
    suspend fun getAllOnce(): List<PlayerEntity>

    @Query("DELETE FROM players")
    suspend fun deleteAll()
}

@Dao
interface MatchDao {
    @Query("SELECT * FROM matches ORDER BY dateIso ASC, timeLabel ASC")
    fun observeAllMatches(): Flow<List<MatchEntity>>

    @Query("SELECT COUNT(*) FROM matches")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(match: MatchEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(matches: List<MatchEntity>)

    @Update
    suspend fun update(match: MatchEntity)

    @Delete
    suspend fun delete(match: MatchEntity)

    @Query("SELECT * FROM matches ORDER BY id ASC")
    suspend fun getAllOnce(): List<MatchEntity>

    @Query("DELETE FROM matches")
    suspend fun deleteAll()
}

@Dao
interface NoticeDao {
    @Query("SELECT * FROM notices ORDER BY isPinned DESC, id DESC")
    fun observeAllNotices(): Flow<List<NoticeEntity>>

    @Query("SELECT COUNT(*) FROM notices")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(notice: NoticeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notices: List<NoticeEntity>)

    @Update
    suspend fun update(notice: NoticeEntity)

    @Delete
    suspend fun delete(notice: NoticeEntity)

    @Query("SELECT * FROM notices ORDER BY id ASC")
    suspend fun getAllOnce(): List<NoticeEntity>

    @Query("DELETE FROM notices")
    suspend fun deleteAll()
}

@Dao
interface AdDao {
    @Query("SELECT * FROM ads ORDER BY isFeatured DESC, id DESC")
    fun observeAllAds(): Flow<List<AdEntity>>

    @Query("SELECT COUNT(*) FROM ads")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(ad: AdEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(ads: List<AdEntity>)

    @Delete
    suspend fun delete(ad: AdEntity)

    @Query("SELECT * FROM ads ORDER BY id ASC")
    suspend fun getAllOnce(): List<AdEntity>

    @Query("DELETE FROM ads")
    suspend fun deleteAll()
}

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT COUNT(*) FROM user_profile")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(profile: UserProfileEntity)
}

@Dao
interface UserLicenseDao {
    @Query("SELECT * FROM user_licenses ORDER BY id DESC")
    fun observeAll(): Flow<List<UserLicenseEntity>>

    @Query("SELECT * FROM user_licenses WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun findByEmail(email: String): UserLicenseEntity?

    @Query("SELECT COUNT(*) FROM user_licenses")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: UserLicenseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<UserLicenseEntity>)

    @Update
    suspend fun update(item: UserLicenseEntity)

    @Delete
    suspend fun delete(item: UserLicenseEntity)
}

@Dao
interface LeagueLicenseDao {
    @Query("SELECT * FROM league_licenses ORDER BY status ASC, id ASC")
    fun observeAll(): Flow<List<LeagueLicenseEntity>>

    @Query("SELECT COUNT(*) FROM league_licenses")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: LeagueLicenseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<LeagueLicenseEntity>)

    @Update
    suspend fun update(item: LeagueLicenseEntity)
}

@Dao
interface PaymentProofDao {
    @Query("SELECT * FROM payment_proofs ORDER BY id DESC")
    fun observeAll(): Flow<List<PaymentProofEntity>>

    @Query("SELECT COUNT(*) FROM payment_proofs")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: PaymentProofEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<PaymentProofEntity>)

    @Update
    suspend fun update(item: PaymentProofEntity)
}

@Dao
interface SupportTicketDao {
    @Query("SELECT * FROM support_tickets ORDER BY CASE WHEN status = 'PENDENTE' THEN 0 ELSE 1 END, id DESC")
    fun observeAll(): Flow<List<SupportTicketEntity>>

    @Query("SELECT COUNT(*) FROM support_tickets")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: SupportTicketEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<SupportTicketEntity>)

    @Update
    suspend fun update(item: SupportTicketEntity)

    @Delete
    suspend fun delete(item: SupportTicketEntity)
}

@Dao
interface MatchLineupDao {
    @Query("SELECT * FROM match_lineup_players WHERE matchId = :matchId ORDER BY isStarter DESC, slotIndex ASC, shirtNumber ASC")
    fun observeForMatch(matchId: Long): Flow<List<MatchLineupPlayerEntity>>

    @Query("SELECT COUNT(*) FROM match_lineup_players WHERE matchId = :matchId")
    suspend fun countForMatch(matchId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(player: MatchLineupPlayerEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(players: List<MatchLineupPlayerEntity>)

    @Update
    suspend fun update(player: MatchLineupPlayerEntity)

    @Query("DELETE FROM match_lineup_players WHERE matchId = :matchId")
    suspend fun deleteForMatch(matchId: Long)

    @Query("SELECT * FROM match_lineup_players ORDER BY id ASC")
    suspend fun getAllOnce(): List<MatchLineupPlayerEntity>

    @Query("DELETE FROM match_lineup_players")
    suspend fun deleteAll()
}

@Dao
interface MatchEventDao {
    @Query("SELECT * FROM match_events WHERE matchId = :matchId ORDER BY id DESC")
    fun observeForMatch(matchId: Long): Flow<List<MatchEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: MatchEventEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(events: List<MatchEventEntity>)

    @Query("DELETE FROM match_events WHERE matchId = :matchId")
    suspend fun deleteForMatch(matchId: Long)

    @Query("SELECT * FROM match_events ORDER BY id ASC")
    suspend fun getAllOnce(): List<MatchEventEntity>

    @Query("DELETE FROM match_events")
    suspend fun deleteAll()
}

@Dao
interface MatchPhotoDao {
    @Query("SELECT * FROM match_photos WHERE matchId = :matchId ORDER BY id DESC")
    fun observeForMatch(matchId: Long): Flow<List<MatchPhotoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(photo: MatchPhotoEntity): Long

    @Delete
    suspend fun delete(photo: MatchPhotoEntity)

    @Query("DELETE FROM match_photos WHERE matchId = :matchId")
    suspend fun deleteForMatch(matchId: Long)
}

