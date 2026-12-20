package com.example.data.repository

import com.example.data.local.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ApnaBharatExtendedRepository(private val db: ApnaBharatDatabase) {
    private val userDao = db.userDao()
    private val marketplaceDao = db.marketplaceDao()
    private val propertyDao = db.propertyDao()
    private val jobServiceDao = db.jobServiceDao()
    private val matrimonyDao = db.matrimonyDao()
    private val chatDao = db.chatDao()
    private val safetyDao = db.safetyDao()
    private val commerceDao = db.commerceDao()
    private val engagementDao = db.engagementDao()
    private val growthDao = db.growthDao()
    private val notificationDao = db.notificationDao()

    // --- Account Privacy & Deletion ---
    suspend fun updateHideExactLocation(userId: Long, hide: Boolean) {
        userDao.updateHideExactLocation(userId, hide)
    }

    suspend fun deleteUserAccount(userId: Long) {
        userDao.deleteUserById(userId)
    }

    // --- Marketplace Edit / Delete ---
    suspend fun updateMarketplaceItem(item: MarketplaceItemEntity, requesterId: Long): Boolean {
        val requester = userDao.getUserById(requesterId) ?: return false
        if (item.sellerId != requesterId && !requester.isAdmin) return false
        marketplaceDao.updateItem(item)
        return true
    }

    suspend fun deleteMarketplaceItem(itemId: Long, sellerId: Long, requesterId: Long): Boolean {
        val requester = userDao.getUserById(requesterId) ?: return false
        if (sellerId != requesterId && !requester.isAdmin) return false
        marketplaceDao.deleteItem(itemId)
        return true
    }

    suspend fun deleteProperty(propertyId: Long, ownerId: Long, requesterId: Long): Boolean {
        val requester = userDao.getUserById(requesterId) ?: return false
        if (ownerId != requesterId && !requester.isAdmin) return false
        propertyDao.deleteProperty(propertyId)
        return true
    }

    // --- Jobs Employer Dashboard ---
    fun observeAllJobApplications(): Flow<List<JobApplicationEntity>> = jobServiceDao.observeAllApplications()

    suspend fun applyForJobWithResume(
        jobId: Long,
        applicantId: Long,
        applicantName: String,
        note: String,
        resumeUri: String?,
        resumeName: String
    ) {
        jobServiceDao.insertApplication(
            JobApplicationEntity(
                jobId = jobId,
                applicantId = applicantId,
                applicantName = applicantName,
                note = note.trim(),
                resumeUri = resumeUri,
                resumeName = resumeName
            )
        )
    }

    suspend fun updateJobApplicationStatus(applicationId: Long, status: String) {
        jobServiceDao.updateApplicationStatus(applicationId, status)
    }

    // --- Matrimony Incoming Interests (Accept / Reject) ---
    fun observeReceivedInterests(userId: Long): Flow<List<MatrimonyInterestEntity>> =
        matrimonyDao.observeReceivedInterests(userId)

    fun observeAllInterests(): Flow<List<MatrimonyInterestEntity>> =
        matrimonyDao.observeAllInterests()

    suspend fun respondToMatrimonyInterest(
        interestId: Long,
        responderId: Long,
        fromUserId: Long,
        status: String
    ) {
        matrimonyDao.updateInterestStatus(interestId, status)
        val responder = userDao.getUserById(responderId)
        val responderName = responder?.fullName ?: "Member"
        if (status == "ACCEPTED") {
            notificationDao.insertNotification(
                NotificationEntity(
                    userId = fromUserId,
                    actorId = responderId,
                    actorName = responderName,
                    type = "MATRIMONY_MATCH",
                    referenceId = interestId,
                    messageEn = "$responderName accepted your matrimony interest! You can now chat.",
                    messageHi = "$responderName ने आपका विवाह अनुरोध स्वीकार कर लिया! अब आप चैट कर सकते हैं।"
                )
            )
        }
    }

    // --- Chat Media & Read Receipts ---
    suspend fun sendRichMessage(
        conversationId: Long,
        sender: UserEntity,
        text: String,
        imageUri: String? = null,
        voiceUri: String? = null
    ) {
        val clean = text.trim()
        if (clean.isEmpty() && imageUri.isNullOrBlank() && voiceUri.isNullOrBlank()) return
        val preview = when {
            clean.isNotEmpty() -> clean
            !imageUri.isNullOrBlank() -> "Photo"
            else -> "Voice message"
        }
        val now = System.currentTimeMillis()
        chatDao.insertMessage(
            ChatMessageEntity(
                conversationId = conversationId,
                senderId = sender.id,
                senderName = sender.fullName,
                text = clean,
                imageUri = imageUri,
                voiceUri = voiceUri,
                createdAt = now
            )
        )
        chatDao.updateConversationPreview(conversationId, preview, now, "Chat")
    }

    suspend fun markConversationRead(conversationId: Long, readerId: Long) {
        chatDao.markConversationRead(conversationId, readerId)
    }

    // --- Safety: Reports & Blocks ---
    fun observeAllReports(): Flow<List<ReportEntity>> = safetyDao.observeAllReports()

    suspend fun submitReport(
        reporterId: Long,
        targetType: String,
        targetId: Long,
        targetLabel: String,
        reason: String
    ): Long {
        return safetyDao.insertReport(
            ReportEntity(
                reporterId = reporterId,
                targetType = targetType,
                targetId = targetId,
                targetLabel = targetLabel.take(120),
                reason = reason.trim().ifBlank { "Inappropriate content" }
            )
        )
    }

    suspend fun adminResolveReport(adminId: Long, reportId: Long, status: String) {
        val admin = userDao.getUserById(adminId) ?: return
        if (!admin.isAdmin) return
        safetyDao.updateReportStatus(reportId, status)
    }

    fun observeBlockedUserIds(userId: Long): Flow<Set<Long>> =
        safetyDao.observeBlockedByUser(userId).map { list -> list.map { it.blockedId }.toSet() }

    suspend fun toggleBlockUser(blockerId: Long, targetUserId: Long): Boolean {
        if (blockerId == targetUserId) return false
        return if (safetyDao.isBlocked(blockerId, targetUserId)) {
            safetyDao.unblockUser(blockerId, targetUserId)
            false
        } else {
            safetyDao.blockUser(BlockedUserEntity(blockerId = blockerId, blockedId = targetUserId))
            true
        }
    }

    // --- Commerce: Wishlist, Cart, Reviews, Local Order Requests ---
    fun observeWishlistIds(userId: Long): Flow<Set<Long>> =
        commerceDao.observeWishlist(userId).map { list -> list.map { it.itemId }.toSet() }

    suspend fun toggleWishlist(userId: Long, itemId: Long, currentlySaved: Boolean) {
        if (currentlySaved) commerceDao.removeWishlist(userId, itemId)
        else commerceDao.addWishlist(WishlistItemEntity(userId = userId, itemId = itemId))
    }

    fun observeCart(userId: Long): Flow<List<CartItemEntity>> = commerceDao.observeCart(userId)

    suspend fun addToCart(userId: Long, itemId: Long, quantity: Int = 1) {
        commerceDao.upsertCartItem(CartItemEntity(userId = userId, itemId = itemId, quantity = quantity.coerceAtLeast(1)))
    }

    suspend fun removeFromCart(userId: Long, itemId: Long) = commerceDao.removeCartItem(userId, itemId)

    suspend fun clearCart(userId: Long) = commerceDao.clearCart(userId)

    fun observeAllProductReviews(): Flow<List<ProductReviewEntity>> = commerceDao.observeAllReviews()

    suspend fun addProductReview(
        itemId: Long,
        sellerId: Long,
        reviewerId: Long,
        reviewerName: String,
        rating: Int,
        comment: String
    ) {
        commerceDao.insertReview(
            ProductReviewEntity(
                itemId = itemId,
                sellerId = sellerId,
                reviewerId = reviewerId,
                reviewerName = reviewerName,
                rating = rating.coerceIn(1, 5),
                comment = comment.trim()
            )
        )
    }

    fun observeOrdersForUser(userId: Long): Flow<List<MarketplaceOrderEntity>> =
        commerceDao.observeOrdersForUser(userId)

    fun observeAllOrders(): Flow<List<MarketplaceOrderEntity>> = commerceDao.observeAllOrders()

    suspend fun placeOrderRequest(
        buyer: UserEntity,
        item: MarketplaceItemEntity,
        quantity: Int,
        paymentMethod: String,
        deliveryAddress: String
    ): Long {
        val qty = quantity.coerceAtLeast(1)
        val id = commerceDao.insertOrder(
            MarketplaceOrderEntity(
                buyerId = buyer.id,
                buyerName = buyer.fullName,
                sellerId = item.sellerId,
                sellerName = item.sellerName,
                itemId = item.id,
                itemTitle = item.title,
                quantity = qty,
                totalInr = item.priceInr * qty,
                paymentMethod = paymentMethod,
                deliveryAddress = deliveryAddress.trim(),
                status = "REQUESTED"
            )
        )
        notificationDao.insertNotification(
            NotificationEntity(
                userId = item.sellerId,
                actorId = buyer.id,
                actorName = buyer.fullName,
                type = "ORDER_UPDATE",
                referenceId = id,
                messageEn = "${buyer.fullName} requested ${qty}x ${item.title} ($paymentMethod)",
                messageHi = "${buyer.fullName} ने ${qty}x ${item.title} का ऑर्डर अनुरोध भेजा ($paymentMethod)"
            )
        )
        return id
    }

    suspend fun updateOrderStatus(orderId: Long, status: String) {
        commerceDao.updateOrderStatus(orderId, status)
    }

    // --- News Comments & Saved Reels ---
    fun observeNewsComments(articleId: Long): Flow<List<NewsCommentEntity>> =
        engagementDao.observeNewsComments(articleId)

    suspend fun addNewsComment(articleId: Long, authorId: Long, authorName: String, text: String) {
        if (text.isBlank()) return
        engagementDao.insertNewsComment(
            NewsCommentEntity(
                articleId = articleId,
                authorId = authorId,
                authorName = authorName,
                text = text.trim()
            )
        )
    }

    fun observeSavedReelIds(userId: Long): Flow<Set<Long>> =
        engagementDao.observeSavedReels(userId).map { list -> list.map { it.reelId }.toSet() }

    suspend fun toggleSaveReel(userId: Long, reelId: Long, currentlySaved: Boolean) {
        if (currentlySaved) engagementDao.unsaveReel(userId, reelId)
        else engagementDao.saveReel(SavedReelEntity(userId = userId, reelId = reelId))
    }

    // --- Wallet / Referrals / Affiliate / Withdrawals (Strictly ZERO FAKE MONEY) ---
    fun observeReferralsForUser(userId: Long): Flow<List<ReferralRecordEntity>> =
        growthDao.observeReferralsForUser(userId)

    fun observeAllReferrals(): Flow<List<ReferralRecordEntity>> = growthDao.observeAllReferrals()

    suspend fun recordReferral(referrerId: Long, referralCode: String, referredName: String) {
        if (referredName.isBlank()) return
        growthDao.insertReferral(
            ReferralRecordEntity(
                referrerId = referrerId,
                referralCode = referralCode,
                referredName = referredName.trim(),
                status = "PENDING_VERIFICATION"
            )
        )
    }

    fun observeAffiliateLinksForUser(userId: Long): Flow<List<AffiliateLinkEntity>> =
        growthDao.observeAffiliateLinksForUser(userId)

    fun observeAllAffiliateLinks(): Flow<List<AffiliateLinkEntity>> = growthDao.observeAllAffiliateLinks()

    suspend fun addAffiliateLink(userId: Long, title: String, targetUrl: String, tagCode: String) {
        if (title.isBlank() || targetUrl.isBlank()) return
        growthDao.insertAffiliateLink(
            AffiliateLinkEntity(
                userId = userId,
                title = title.trim(),
                targetUrl = targetUrl.trim(),
                tagCode = tagCode.trim().ifBlank { "AB-${userId}" }
            )
        )
    }

    suspend fun trackAffiliateClick(linkId: Long) = growthDao.incrementAffiliateClick(linkId)

    fun observeWithdrawalsForUser(userId: Long): Flow<List<WithdrawalRequestEntity>> =
        growthDao.observeWithdrawalsForUser(userId)

    fun observeAllWithdrawals(): Flow<List<WithdrawalRequestEntity>> = growthDao.observeAllWithdrawals()

    suspend fun submitWithdrawalRequest(
        user: UserEntity,
        amountInr: Int,
        payoutMethod: String,
        accountHint: String
    ) {
        growthDao.insertWithdrawal(
            WithdrawalRequestEntity(
                userId = user.id,
                userName = user.fullName,
                amountInr = amountInr.coerceAtLeast(0),
                payoutMethod = payoutMethod,
                accountHint = accountHint.trim(),
                status = "REQUIRES_PROVIDER",
                note = "No payout gateway connected — request logged for future provider integration."
            )
        )
    }

    suspend fun adminUpdateWithdrawalStatus(adminId: Long, id: Long, status: String) {
        val admin = userDao.getUserById(adminId) ?: return
        if (!admin.isAdmin) return
        growthDao.updateWithdrawalStatus(id, status)
    }

    // --- App Settings (Admin) ---
    fun observeAppSettings(): Flow<List<AppSettingEntity>> = growthDao.observeAppSettings()

    suspend fun adminSetAppSetting(adminId: Long, key: String, value: String) {
        val admin = userDao.getUserById(adminId) ?: return
        if (!admin.isAdmin) return
        growthDao.upsertAppSetting(AppSettingEntity(settingKey = key, settingValue = value))
    }
}
