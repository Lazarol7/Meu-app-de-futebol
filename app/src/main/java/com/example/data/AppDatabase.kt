package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ClubEntity::class,
        PlayerEntity::class,
        MatchEntity::class,
        MatchLineupPlayerEntity::class,
        MatchEventEntity::class,
        MatchPhotoEntity::class,
        NoticeEntity::class,
        AdEntity::class,
        UserProfileEntity::class,
        UserLicenseEntity::class,
        LeagueLicenseEntity::class,
        PaymentProofEntity::class,
        SupportTicketEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun clubDao(): ClubDao
    abstract fun playerDao(): PlayerDao
    abstract fun matchDao(): MatchDao
    abstract fun matchLineupDao(): MatchLineupDao
    abstract fun matchEventDao(): MatchEventDao
    abstract fun matchPhotoDao(): MatchPhotoDao
    abstract fun noticeDao(): NoticeDao
    abstract fun adDao(): AdDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun userLicenseDao(): UserLicenseDao
    abstract fun leagueLicenseDao(): LeagueLicenseDao
    abstract fun paymentProofDao(): PaymentProofDao
    abstract fun supportTicketDao(): SupportTicketDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "belwezer_local.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
