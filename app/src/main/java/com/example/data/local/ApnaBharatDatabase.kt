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
        FriendRequestEntity::class,
        NotificationEntity::class,
        SocialPostEntity::class,
        SocialPostLikeEntity::class,
        SocialPostCommentEntity::class,
        ReportEntity::class,
        BlockedUserEntity::class,
        WishlistItemEntity::class,
        CartItemEntity::class,
        ProductReviewEntity::class,
        MarketplaceOrderEntity::class,
        NewsCommentEntity::class,
        SavedReelEntity::class,
        ReferralRecordEntity::class,
        AffiliateLinkEntity::class,
        WithdrawalRequestEntity::class,
        AppSettingEntity::class
    ],
    version = 6,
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
    abstract fun notificationDao(): NotificationDao
    abstract fun socialPostDao(): SocialPostDao
    abstract fun safetyDao(): SafetyDao
    abstract fun commerceDao(): CommerceDao
    abstract fun engagementDao(): EngagementDao
    abstract fun growthDao(): GrowthDao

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

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE users ADD COLUMN profilePhotoUri TEXT DEFAULT NULL")
                db.execSQL("ALTER TABLE marketplace_items ADD COLUMN galleryUris TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS notifications (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        userId INTEGER NOT NULL,
                        actorId INTEGER NOT NULL,
                        actorName TEXT NOT NULL,
                        type TEXT NOT NULL,
                        referenceId INTEGER NOT NULL,
                        messageEn TEXT NOT NULL,
                        messageHi TEXT NOT NULL,
                        isRead INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_notifications_userId ON notifications (userId)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS social_posts (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        authorId INTEGER NOT NULL,
                        authorName TEXT NOT NULL,
                        authorCity TEXT NOT NULL,
                        authorState TEXT NOT NULL,
                        caption TEXT NOT NULL,
                        photoUri TEXT DEFAULT NULL,
                        galleryUris TEXT NOT NULL,
                        likesCount INTEGER NOT NULL,
                        commentsCount INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS social_post_likes (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        postId INTEGER NOT NULL,
                        userId INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE UNIQUE INDEX IF NOT EXISTS index_social_post_likes_postId_userId
                    ON social_post_likes (postId, userId)
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS social_post_comments (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        postId INTEGER NOT NULL,
                        authorId INTEGER NOT NULL,
                        authorName TEXT NOT NULL,
                        text TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_social_post_comments_postId ON social_post_comments (postId)"
                )
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE users ADD COLUMN hideExactLocation INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE job_applications ADD COLUMN resumeUri TEXT DEFAULT NULL")
                db.execSQL("ALTER TABLE job_applications ADD COLUMN resumeName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE news_articles ADD COLUMN mediaUri TEXT DEFAULT NULL")
                db.execSQL("ALTER TABLE news_articles ADD COLUMN mediaType TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE matrimony_profiles ADD COLUMN partnerPreference TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE properties ADD COLUMN imageUri TEXT DEFAULT NULL")
                db.execSQL("ALTER TABLE properties ADD COLUMN galleryUris TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE chat_messages ADD COLUMN imageUri TEXT DEFAULT NULL")
                db.execSQL("ALTER TABLE chat_messages ADD COLUMN voiceUri TEXT DEFAULT NULL")
                db.execSQL("ALTER TABLE chat_messages ADD COLUMN isRead INTEGER NOT NULL DEFAULT 0")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS reports (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        reporterId INTEGER NOT NULL,
                        targetType TEXT NOT NULL,
                        targetId INTEGER NOT NULL,
                        targetLabel TEXT NOT NULL,
                        reason TEXT NOT NULL,
                        status TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS blocked_users (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        blockerId INTEGER NOT NULL,
                        blockedId INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_blocked_users_blockerId_blockedId ON blocked_users (blockerId, blockedId)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS wishlist_items (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        userId INTEGER NOT NULL,
                        itemId INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_wishlist_items_userId_itemId ON wishlist_items (userId, itemId)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS cart_items (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        userId INTEGER NOT NULL,
                        itemId INTEGER NOT NULL,
                        quantity INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_cart_items_userId_itemId ON cart_items (userId, itemId)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS product_reviews (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        itemId INTEGER NOT NULL,
                        sellerId INTEGER NOT NULL,
                        reviewerId INTEGER NOT NULL,
                        reviewerName TEXT NOT NULL,
                        rating INTEGER NOT NULL,
                        comment TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_product_reviews_itemId ON product_reviews (itemId)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS marketplace_orders (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        buyerId INTEGER NOT NULL,
                        buyerName TEXT NOT NULL,
                        sellerId INTEGER NOT NULL,
                        sellerName TEXT NOT NULL,
                        itemId INTEGER NOT NULL,
                        itemTitle TEXT NOT NULL,
                        quantity INTEGER NOT NULL,
                        totalInr INTEGER NOT NULL,
                        paymentMethod TEXT NOT NULL,
                        deliveryAddress TEXT NOT NULL,
                        status TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS news_comments (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        articleId INTEGER NOT NULL,
                        authorId INTEGER NOT NULL,
                        authorName TEXT NOT NULL,
                        text TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_news_comments_articleId ON news_comments (articleId)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS saved_reels (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        userId INTEGER NOT NULL,
                        reelId INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_saved_reels_userId_reelId ON saved_reels (userId, reelId)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS referral_records (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        referrerId INTEGER NOT NULL,
                        referralCode TEXT NOT NULL,
                        referredName TEXT NOT NULL,
                        status TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS affiliate_links (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        userId INTEGER NOT NULL,
                        title TEXT NOT NULL,
                        targetUrl TEXT NOT NULL,
                        tagCode TEXT NOT NULL,
                        clicksCount INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS withdrawal_requests (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        userId INTEGER NOT NULL,
                        userName TEXT NOT NULL,
                        amountInr INTEGER NOT NULL,
                        payoutMethod TEXT NOT NULL,
                        accountHint TEXT NOT NULL,
                        status TEXT NOT NULL,
                        note TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS app_settings (
                        settingKey TEXT PRIMARY KEY NOT NULL,
                        settingValue TEXT NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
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
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
