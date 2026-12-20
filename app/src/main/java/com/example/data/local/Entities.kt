package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["phoneOrEmail"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val phoneOrEmail: String,
    val passwordHash: String,
    val passwordSalt: String,
    val city: String,
    val state: String,
    val bio: String = "",
    val profession: String = "",
    val latitude: Double = 28.6139,
    val longitude: Double = 77.2090,
    val isPrivateProfile: Boolean = false,
    val isVerified: Boolean = false,
    val isAdmin: Boolean = false,
    val isSuspended: Boolean = false,
    val profilePhotoUri: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val hideExactLocation: Boolean = false
)

@Entity(tableName = "marketplace_items")
data class MarketplaceItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sellerId: Long,
    val sellerName: String,
    val title: String,
    val titleHi: String,
    val description: String,
    val descriptionHi: String,
    val priceInr: Long,
    val category: String,
    val condition: String,
    val city: String,
    val state: String,
    val imageUri: String? = null,
    val galleryUris: String = "",
    val status: String = "ACTIVE", // ACTIVE, SOLD, FLAGGED, REMOVED
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "properties")
data class PropertyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerId: Long,
    val ownerName: String,
    val title: String,
    val titleHi: String,
    val listingType: String, // BUY, SELL, RENT
    val propertyType: String, // APARTMENT, INDEPENDENT_HOUSE, SHOP, LAND, PLOT, COMMERCIAL
    val priceLabel: String,
    val bhk: Int,
    val areaSqFt: Int,
    val city: String,
    val state: String,
    val description: String,
    val isReraVerified: Boolean = true,
    val status: String = "ACTIVE",
    val createdAt: Long = System.currentTimeMillis(),
    val imageUri: String? = null,
    val galleryUris: String = ""
)

@Entity(tableName = "jobs_services")
data class JobServiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val posterId: Long,
    val posterName: String,
    val title: String,
    val titleHi: String,
    val companyOrService: String,
    val kind: String, // JOB, SERVICE
    val category: String,
    val salaryOrRate: String,
    val city: String,
    val state: String,
    val description: String,
    val isHomeOrRemote: Boolean = false,
    val status: String = "ACTIVE",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "job_applications")
data class JobApplicationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val jobId: Long,
    val applicantId: Long,
    val applicantName: String,
    val note: String,
    val status: String = "APPLIED", // APPLIED, SHORTLISTED, REJECTED, HIRED
    val createdAt: Long = System.currentTimeMillis(),
    val resumeUri: String? = null,
    val resumeName: String = ""
)

@Entity(tableName = "news_articles")
data class NewsArticleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val authorId: Long,
    val authorName: String,
    val titleEn: String,
    val titleHi: String,
    val summaryEn: String,
    val summaryHi: String,
    val category: String, // National, Business, Agriculture, Tech, Sports
    val region: String,
    val likesCount: Int = 0,
    val isBookmarked: Boolean = false,
    val status: String = "PUBLISHED", // PENDING, PUBLISHED, REJECTED, REMOVED
    val createdAt: Long = System.currentTimeMillis(),
    val mediaUri: String? = null,
    val mediaType: String = ""
)

@Entity(tableName = "matrimony_profiles")
data class MatrimonyProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val fullName: String,
    val gender: String, // BRIDE, GROOM
    val age: Int,
    val height: String,
    val education: String,
    val occupation: String,
    val city: String,
    val state: String,
    val community: String,
    val aboutEn: String,
    val aboutHi: String,
    val photoUri: String? = null,
    val galleryUris: String = "",
    val isVerified: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val partnerPreference: String = ""
)

@Entity(tableName = "matrimony_interests")
data class MatrimonyInterestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val fromUserId: Long,
    val toUserId: Long,
    val status: String = "SENT", // SENT, ACCEPTED, REJECTED
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reels")
data class ReelEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val creatorId: Long,
    val creatorName: String,
    val creatorCity: String,
    val titleEn: String,
    val titleHi: String,
    val category: String,
    val videoUri: String? = null,
    val accentHex: Long = 0xFFD95603,
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val isLiked: Boolean = false,
    val status: String = "ACTIVE", // ACTIVE, REPORTED, REMOVED
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reel_comments")
data class ReelCommentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val reelId: Long,
    val authorId: Long,
    val authorName: String,
    val text: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "mandi_rates")
data class MandiRateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cropEn: String,
    val cropHi: String,
    val mandiName: String,
    val state: String,
    val minPrice: Int,
    val maxPrice: Int,
    val modalPrice: Int,
    val unit: String = "Quintal",
    val trend: String = "UP", // UP, DOWN, STABLE
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "farmer_services")
data class FarmerServiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sellerId: Long,
    val sellerName: String,
    val titleEn: String,
    val titleHi: String,
    val serviceType: String, // CROP_SELL, EQUIPMENT_RENT, TRACTOR_RENT, SEEDS_FERTILIZER, ADVISORY
    val priceLabel: String,
    val city: String,
    val state: String,
    val description: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "recharge_history")
data class RechargeHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val mobileNumber: String,
    val operator: String,
    val circle: String,
    val planName: String,
    val amountInr: Int,
    val validity: String,
    val isPostpaid: Boolean = false,
    val status: String = "PROVIDER_REQUIRED",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val participantAId: Long,
    val participantBId: Long,
    val participantAName: String,
    val participantBName: String,
    val contextTag: String,
    val lastMessage: String,
    val lastUpdatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val conversationId: Long,
    val senderId: Long,
    val senderName: String,
    val text: String,
    val createdAt: Long = System.currentTimeMillis(),
    val imageUri: String? = null,
    val voiceUri: String? = null,
    val isRead: Boolean = false
)

@Entity(
    tableName = "user_follows",
    indices = [Index(value = ["followerId", "followingId"], unique = true)]
)
data class UserFollowEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val followerId: Long,
    val followingId: Long,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "friend_requests",
    indices = [Index(value = ["senderId", "receiverId"], unique = true)]
)
data class FriendRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val senderId: Long,
    val receiverId: Long,
    val status: String = "PENDING", // PENDING, ACCEPTED
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "notifications",
    indices = [Index(value = ["userId"])]
)
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val actorId: Long,
    val actorName: String,
    val type: String, // FRIEND_REQUEST, FRIEND_ACCEPTED, NEW_FOLLOWER, POST_LIKE, POST_COMMENT, ORDER_UPDATE, REPORT_UPDATE
    val referenceId: Long = 0L,
    val messageEn: String,
    val messageHi: String,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "social_posts")
data class SocialPostEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val authorId: Long,
    val authorName: String,
    val authorCity: String,
    val authorState: String,
    val caption: String,
    val photoUri: String? = null,
    val galleryUris: String = "",
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "social_post_likes",
    indices = [Index(value = ["postId", "userId"], unique = true)]
)
data class SocialPostLikeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val postId: Long,
    val userId: Long,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "social_post_comments",
    indices = [Index(value = ["postId"])]
)
data class SocialPostCommentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val postId: Long,
    val authorId: Long,
    val authorName: String,
    val text: String,
    val createdAt: Long = System.currentTimeMillis()
)

// --- V6 Entities (Safety, Marketplace Commerce, News Comments, Saved Reels, Wallet/Affiliate, App Settings) ---

@Entity(tableName = "reports")
data class ReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val reporterId: Long,
    val targetType: String, // NEWS, REEL, MATRIMONY, CHAT, MARKETPLACE, JOB, PROPERTY, USER, COMPLAINT
    val targetId: Long,
    val targetLabel: String,
    val reason: String,
    val status: String = "OPEN", // OPEN, RESOLVED, DISMISSED
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "blocked_users",
    indices = [Index(value = ["blockerId", "blockedId"], unique = true)]
)
data class BlockedUserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val blockerId: Long,
    val blockedId: Long,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "wishlist_items",
    indices = [Index(value = ["userId", "itemId"], unique = true)]
)
data class WishlistItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val itemId: Long,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "cart_items",
    indices = [Index(value = ["userId", "itemId"], unique = true)]
)
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val itemId: Long,
    val quantity: Int = 1,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "product_reviews",
    indices = [Index(value = ["itemId"])]
)
data class ProductReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemId: Long,
    val sellerId: Long,
    val reviewerId: Long,
    val reviewerName: String,
    val rating: Int,
    val comment: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "marketplace_orders")
data class MarketplaceOrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val buyerId: Long,
    val buyerName: String,
    val sellerId: Long,
    val sellerName: String,
    val itemId: Long,
    val itemTitle: String,
    val quantity: Int = 1,
    val totalInr: Long,
    val paymentMethod: String = "DIRECT_CONTACT", // DIRECT_CONTACT, COD_REQUEST
    val deliveryAddress: String = "",
    val status: String = "REQUESTED", // REQUESTED, CONFIRMED, DELIVERED, CANCELLED
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "news_comments",
    indices = [Index(value = ["articleId"])]
)
data class NewsCommentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val articleId: Long,
    val authorId: Long,
    val authorName: String,
    val text: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "saved_reels",
    indices = [Index(value = ["userId", "reelId"], unique = true)]
)
data class SavedReelEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val reelId: Long,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "referral_records")
data class ReferralRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val referrerId: Long,
    val referralCode: String,
    val referredName: String,
    val status: String = "PENDING_VERIFICATION",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "affiliate_links")
data class AffiliateLinkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val title: String,
    val targetUrl: String,
    val tagCode: String,
    val clicksCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "withdrawal_requests")
data class WithdrawalRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val userName: String,
    val amountInr: Int,
    val payoutMethod: String = "UPI", // UPI, BANK
    val accountHint: String = "",
    val status: String = "REQUIRES_PROVIDER", // REQUIRES_PROVIDER, ADMIN_REVIEW, REJECTED
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_settings")
data class AppSettingEntity(
    @PrimaryKey val settingKey: String,
    val settingValue: String,
    val updatedAt: Long = System.currentTimeMillis()
)
