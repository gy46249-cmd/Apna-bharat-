package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UserEntity::class,
        MarketplaceItemEntity::class,
        PropertyEntity::class,
        JobServiceEntity::class,
        JobApplicationEntity::class,
        NewsArticleEntity::class,
        MatrimonyProfileEntity::class,
        MatrimonyInterestEntity::class,
        ReelEntity::class,
        ReelCommentEntity::class,
        MandiRateEntity::class,
        FarmerServiceEntity::class,
        RechargeHistoryEntity::class,
        ConversationEntity::class,
        ChatMessageEntity::class,
        UserFollowEntity::class,
        FriendRequestEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class ApnaBharatDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun marketplaceDao(): MarketplaceDao
    abstract fun propertyDao(): PropertyDao
    abstract fun jobServiceDao(): JobServiceDao
    abstract fun newsDao(): NewsDao
    abstract fun matrimonyDao(): MatrimonyDao
    abstract fun reelDao(): ReelDao
    abstract fun farmerDao(): FarmerDao
    abstract fun rechargeDao(): RechargeDao
    abstract fun chatDao(): ChatDao
    abstract fun followDao(): FollowDao
    abstract fun friendDao(): FriendDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS user_follows (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        followerId INTEGER NOT NULL,
                        followingId INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE UNIQUE INDEX IF NOT EXISTS index_user_follows_followerId_followingId
                    ON user_follows (followerId, followingId)
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE matrimony_profiles ADD COLUMN photoUri TEXT DEFAULT NULL")
                db.execSQL("ALTER TABLE matrimony_profiles ADD COLUMN galleryUris TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS friend_requests (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        senderId INTEGER NOT NULL,
                        receiverId INTEGER NOT NULL,
                        status TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE UNIQUE INDEX IF NOT EXISTS index_friend_requests_senderId_receiverId
                    ON friend_requests (senderId, receiverId)
                    """.trimIndent()
                )
            }
        }

        @Volatile
        private var INSTANCE: ApnaBharatDatabase? = null

        fun getInstance(context: Context): ApnaBharatDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ApnaBharatDatabase::class.java,
                    "apna_bharat_db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
