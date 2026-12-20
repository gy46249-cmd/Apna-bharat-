package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun observeAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun observeUserById(id: Long): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Long): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(phoneOrEmail) = LOWER(:identifier) LIMIT 1")
    suspend fun getUserByIdentifier(identifier: String): UserEntity?

    @Query("SELECT COUNT(*) FROM users WHERE isAdmin = 1")
    suspend fun countAdmins(): Int

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("UPDATE users SET isPrivateProfile = :isPrivate WHERE id = :userId")
    suspend fun updatePrivacy(userId: Long, isPrivate: Boolean)

    @Query("UPDATE users SET isVerified = :verified WHERE id = :userId")
    suspend fun setVerified(userId: Long, verified: Boolean)

    @Query("UPDATE users SET isSuspended = :suspended WHERE id = :userId")
    suspend fun setSuspended(userId: Long, suspended: Boolean)

    @Query("UPDATE users SET isAdmin = :isAdmin WHERE id = :userId")
    suspend fun setAdmin(userId: Long, isAdmin: Boolean)

    @Query("UPDATE users SET city = :city, state = :state, latitude = :lat, longitude = :lon WHERE id = :userId")
    suspend fun updateLocation(userId: Long, city: String, state: String, lat: Double, lon: Double)

    @Query("UPDATE users SET profilePhotoUri = :photoUri WHERE id = :userId")
    suspend fun updateProfilePhoto(userId: Long, photoUri: String?)
}

@Dao
interface MarketplaceDao {
    @Query("SELECT * FROM marketplace_items WHERE status != 'REMOVED' ORDER BY createdAt DESC")
    fun observeItems(): Flow<List<MarketplaceItemEntity>>

    @Query("SELECT * FROM marketplace_items ORDER BY createdAt DESC")
    fun observeAllItemsForAdmin(): Flow<List<MarketplaceItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: MarketplaceItemEntity): Long

    @Query("UPDATE marketplace_items SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)

    @Query("DELETE FROM marketplace_items WHERE id = :id")
    suspend fun deleteItem(id: Long)
}

@Dao
interface PropertyDao {
    @Query("SELECT * FROM properties WHERE status != 'REMOVED' ORDER BY createdAt DESC")
    fun observeProperties(): Flow<List<PropertyEntity>>

    @Query("SELECT * FROM properties ORDER BY createdAt DESC")
    fun observeAllPropertiesForAdmin(): Flow<List<PropertyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProperty(property: PropertyEntity): Long

    @Query("UPDATE properties SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)
}

@Dao
interface JobServiceDao {
    @Query("SELECT * FROM jobs_services WHERE status != 'REMOVED' ORDER BY createdAt DESC")
    fun observeJobs(): Flow<List<JobServiceEntity>>

    @Query("SELECT * FROM jobs_services ORDER BY createdAt DESC")
    fun observeAllJobsForAdmin(): Flow<List<JobServiceEntity>>

    @Query("SELECT * FROM job_applications WHERE applicantId = :userId ORDER BY createdAt DESC")
    fun observeMyApplications(userId: Long): Flow<List<JobApplicationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJob(job: JobServiceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApplication(application: JobApplicationEntity): Long

    @Query("UPDATE jobs_services SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)
}

@Dao
interface NewsDao {
    @Query("SELECT * FROM news_articles WHERE status = 'PUBLISHED' ORDER BY createdAt DESC")
    fun observeNews(): Flow<List<NewsArticleEntity>>

    @Query("SELECT * FROM news_articles ORDER BY createdAt DESC")
    fun observeAllNewsForAdmin(): Flow<List<NewsArticleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArticle(article: NewsArticleEntity): Long

    @Query("UPDATE news_articles SET likesCount = likesCount + 1 WHERE id = :id")
    suspend fun incrementLike(id: Long)

    @Query("UPDATE news_articles SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setBookmarked(id: Long, bookmarked: Boolean)

    @Query("UPDATE news_articles SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)
}

@Dao
interface MatrimonyDao {
    @Query("SELECT * FROM matrimony_profiles ORDER BY createdAt DESC")
    fun observeProfiles(): Flow<List<MatrimonyProfileEntity>>

    @Query("SELECT * FROM matrimony_interests WHERE fromUserId = :userId ORDER BY createdAt DESC")
    fun observeSentInterests(userId: Long): Flow<List<MatrimonyInterestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: MatrimonyProfileEntity): Long

    @Query("UPDATE matrimony_profiles SET photoUri = :photoUri, galleryUris = :galleryUris WHERE id = :profileId")
    suspend fun updateProfilePhotos(profileId: Long, photoUri: String?, galleryUris: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInterest(interest: MatrimonyInterestEntity): Long
}

@Dao
interface ReelDao {
    @Query("SELECT * FROM reels WHERE status = 'ACTIVE' ORDER BY createdAt DESC")
    fun observeReels(): Flow<List<ReelEntity>>

    @Query("SELECT * FROM reels ORDER BY createdAt DESC")
    fun observeAllReelsForAdmin(): Flow<List<ReelEntity>>

    @Query("SELECT * FROM reel_comments WHERE reelId = :reelId ORDER BY createdAt ASC")
    fun observeComments(reelId: Long): Flow<List<ReelCommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReel(reel: ReelEntity): Long

    @Query("UPDATE reels SET isLiked = NOT isLiked, likesCount = CASE WHEN isLiked = 1 THEN likesCount - 1 ELSE likesCount + 1 END WHERE id = :reelId")
    suspend fun toggleLike(reelId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: ReelCommentEntity): Long

    @Query("UPDATE reels SET commentsCount = commentsCount + 1 WHERE id = :reelId")
    suspend fun incrementCommentsCount(reelId: Long)

    @Query("UPDATE reels SET status = :status WHERE id = :reelId")
    suspend fun updateStatus(reelId: Long, status: String)
}

@Dao
interface FarmerDao {
    @Query("SELECT * FROM mandi_rates ORDER BY updatedAt DESC")
    fun observeMandiRates(): Flow<List<MandiRateEntity>>

    @Query("SELECT * FROM farmer_services ORDER BY createdAt DESC")
    fun observeFarmerServices(): Flow<List<FarmerServiceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMandiRate(rate: MandiRateEntity): Long

    @Query("UPDATE mandi_rates SET modalPrice = :modalPrice, trend = :trend, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateMandiRate(id: Long, modalPrice: Int, trend: String, updatedAt: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFarmerService(service: FarmerServiceEntity): Long
}

@Dao
interface RechargeDao {
    @Query("SELECT * FROM recharge_history WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeUserRecharges(userId: Long): Flow<List<RechargeHistoryEntity>>

    @Query("SELECT * FROM recharge_history ORDER BY createdAt DESC")
    fun observeAllRecharges(): Flow<List<RechargeHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecharge(record: RechargeHistoryEntity): Long
}

@Dao
interface ChatDao {
    @Query("SELECT * FROM conversations WHERE participantAId = :userId OR participantBId = :userId ORDER BY lastUpdatedAt DESC")
    fun observeUserConversations(userId: Long): Flow<List<ConversationEntity>>

    @Query(
        """
        SELECT * FROM conversations 
        WHERE ((participantAId = :userA AND participantBId = :userB) 
            OR (participantAId = :userB AND participantBId = :userA))
        LIMIT 1
        """
    )
    suspend fun findConversationBetween(userA: Long, userB: Long): ConversationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversation(conversation: ConversationEntity): Long

    @Query("UPDATE conversations SET lastMessage = :lastMessage, lastUpdatedAt = :timestamp, contextTag = :contextTag WHERE id = :id")
    suspend fun updateConversationPreview(id: Long, lastMessage: String, timestamp: Long, contextTag: String)

    @Query("SELECT * FROM chat_messages WHERE conversationId = :conversationId ORDER BY createdAt ASC")
    fun observeMessages(conversationId: Long): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity): Long
}

@Dao
interface FollowDao {
    @Query("SELECT * FROM user_follows ORDER BY createdAt DESC")
    fun observeAllFollows(): Flow<List<UserFollowEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM user_follows WHERE followerId = :followerId AND followingId = :followingId)")
    suspend fun isFollowing(followerId: Long, followingId: Long): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFollow(follow: UserFollowEntity): Long

    @Query("DELETE FROM user_follows WHERE followerId = :followerId AND followingId = :followingId")
    suspend fun deleteFollow(followerId: Long, followingId: Long)
}

@Dao
interface FriendDao {
    @Query("SELECT * FROM friend_requests ORDER BY createdAt DESC")
    fun observeAllFriendRelations(): Flow<List<FriendRequestEntity>>

    @Query(
        """
        SELECT * FROM friend_requests 
        WHERE (senderId = :userA AND receiverId = :userB) 
           OR (senderId = :userB AND receiverId = :userA)
        LIMIT 1
        """
    )
    suspend fun findRelationBetween(userA: Long, userB: Long): FriendRequestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRelation(request: FriendRequestEntity): Long

    @Query("UPDATE friend_requests SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)

    @Query("DELETE FROM friend_requests WHERE id = :id")
    suspend fun deleteRelationById(id: Long)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeNotificationsForUser(userId: Long): Flow<List<NotificationEntity>>

    @Query("SELECT COUNT(*) FROM notifications WHERE userId = :userId AND isRead = 0")
    fun observeUnreadCount(userId: Long): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity): Long

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :notificationId")
    suspend fun markAsRead(notificationId: Long)

    @Query("UPDATE notifications SET isRead = 1 WHERE userId = :userId")
    suspend fun markAllAsRead(userId: Long)
}

@Dao
interface SocialPostDao {
    @Query("SELECT * FROM social_posts ORDER BY createdAt DESC")
    fun observeAllPosts(): Flow<List<SocialPostEntity>>

    @Query("SELECT * FROM social_post_likes WHERE userId = :userId")
    fun observeLikesByUser(userId: Long): Flow<List<SocialPostLikeEntity>>

    @Query("SELECT * FROM social_post_comments WHERE postId = :postId ORDER BY createdAt ASC")
    fun observeCommentsForPost(postId: Long): Flow<List<SocialPostCommentEntity>>

    @Query("SELECT COUNT(*) FROM social_posts")
    suspend fun countPosts(): Int

    @Query("SELECT * FROM social_posts WHERE id = :postId LIMIT 1")
    suspend fun getPostById(postId: Long): SocialPostEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: SocialPostEntity): Long

    @Query("UPDATE social_posts SET caption = :caption, photoUri = :photoUri, galleryUris = :galleryUris, updatedAt = :updatedAt WHERE id = :postId")
    suspend fun updatePost(postId: Long, caption: String, photoUri: String?, galleryUris: String, updatedAt: Long)

    @Query("DELETE FROM social_posts WHERE id = :postId")
    suspend fun deletePostById(postId: Long)

    @Query("SELECT EXISTS(SELECT 1 FROM social_post_likes WHERE postId = :postId AND userId = :userId)")
    suspend fun hasUserLiked(postId: Long, userId: Long): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLike(like: SocialPostLikeEntity): Long

    @Query("DELETE FROM social_post_likes WHERE postId = :postId AND userId = :userId")
    suspend fun deleteLike(postId: Long, userId: Long)

    @Query("DELETE FROM social_post_likes WHERE postId = :postId")
    suspend fun deleteLikesForPost(postId: Long)

    @Query("UPDATE social_posts SET likesCount = (SELECT COUNT(*) FROM social_post_likes WHERE postId = :postId) WHERE id = :postId")
    suspend fun syncLikesCount(postId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: SocialPostCommentEntity): Long

    @Query("DELETE FROM social_post_comments WHERE postId = :postId")
    suspend fun deleteCommentsForPost(postId: Long)

    @Query("UPDATE social_posts SET commentsCount = (SELECT COUNT(*) FROM social_post_comments WHERE postId = :postId) WHERE id = :postId")
    suspend fun syncCommentsCount(postId: Long)
}
