package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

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
        ChatMessageEntity::class
    ],
    version = 1,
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

    companion object {
        @Volatile
        private var INSTANCE: ApnaBharatDatabase? = null

        fun getInstance(context: Context): ApnaBharatDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ApnaBharatDatabase::class.java,
                    "apna_bharat_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
