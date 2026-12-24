package com.example.data

import com.squareup.moshi.Json

sealed class UiState<out T> {
    data object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Empty(val message: String) : UiState<Nothing>()
    data class Error(val message: String, val isConfigMissing: Boolean = false) : UiState<Nothing>()
}

data class UserSession(
    val accessToken: String,
    val refreshToken: String,
    val userId: String,
    val email: String
)

data class AuthResponse(
    @Json(name = "access_token") val accessToken: String? = null,
    @Json(name = "refresh_token") val refreshToken: String? = null,
    val user: AuthUser? = null,
    val msg: String? = null,
    @Json(name = "error_description") val errorDescription: String? = null
)

data class AuthUser(
    val id: String = "",
    val email: String = ""
)

data class AuthCredentials(
    val email: String,
    val password: String,
    val data: Map<String, String>? = null
)

data class Profile(
    val id: String = "",
    @Json(name = "full_name") val fullName: String = "Membro AnjoFit",
    val bio: String = "",
    val city: String = "São Paulo",
    val state: String = "SP",
    @Json(name = "avatar_url") val avatarUrl: String? = null,
    @Json(name = "cover_url") val coverUrl: String? = null,
    @Json(name = "active_role") val activeRole: String = "solicitante",
    @Json(name = "is_verified") val isVerified: Boolean = false,
    @Json(name = "story_text") val storyText: String = "",
    @Json(name = "story_quote") val storyQuote: String = "",
    @Json(name = "theme_layout") val themeLayout: String = "classic",
    @Json(name = "theme_color") val themeColor: String = "purple",
    @Json(name = "featured_sections") val featuredSections: List<String> = listOf("sobre_mim", "especialidades", "servicos", "formacoes"),
    @Json(name = "is_premium_active") val isPremiumActive: Boolean = false,
    @Json(name = "people_helped_count") val peopleHelpedCount: Int = 0,
    @Json(name = "rating_avg") val ratingAvg: Double = 0.0,
    @Json(name = "rating_count") val ratingCount: Int = 0,
    @Json(name = "total_received_cents") val totalReceivedCents: Int = 0
)

data class ProfileUpdate(
    @Json(name = "full_name") val fullName: String? = null,
    val bio: String? = null,
    val city: String? = null,
    @Json(name = "active_role") val activeRole: String? = null,
    @Json(name = "story_text") val storyText: String? = null,
    @Json(name = "story_quote") val storyQuote: String? = null,
    @Json(name = "theme_layout") val themeLayout: String? = null,
    @Json(name = "theme_color") val themeColor: String? = null,
    @Json(name = "featured_sections") val featuredSections: List<String>? = null,
    @Json(name = "avatar_url") val avatarUrl: String? = null,
    @Json(name = "cover_url") val coverUrl: String? = null
)

data class PartnerGym(
    val id: String = "",
    val name: String = "",
    @Json(name = "logo_url") val logoUrl: String? = null,
    val neighborhood: String = "",
    val city: String = "São Paulo",
    val state: String = "SP",
    val address: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    @Json(name = "rating_avg") val ratingAvg: Double = 4.8,
    @Json(name = "review_count") val reviewCount: Int = 0,
    @Json(name = "has_free_trial") val hasFreeTrial: Boolean = true,
    @Json(name = "is_featured") val isFeatured: Boolean = false,
    @Json(name = "is_active") val isActive: Boolean = true,
    val amenities: List<String> = emptyList()
)

data class GymStaffRole(
    val id: String = "",
    @Json(name = "gym_id") val gymId: String = "",
    @Json(name = "user_id") val userId: String = "",
    val role: String = "receptionist",
    @Json(name = "is_active") val isActive: Boolean = true
)

data class PostAuthorSummary(
    val id: String = "",
    @Json(name = "full_name") val fullName: String = "Membro",
    @Json(name = "avatar_url") val avatarUrl: String? = null,
    @Json(name = "is_verified") val isVerified: Boolean = false,
    @Json(name = "active_role") val activeRole: String = "solicitante"
)

data class Post(
    val id: String = "",
    @Json(name = "author_id") val authorId: String = "",
    val city: String = "São Paulo, SP",
    val title: String = "",
    val story: String = "",
    @Json(name = "image_url") val imageUrl: String? = null,
    @Json(name = "category_badge") val categoryBadge: String = "Aula Experimental",
    @Json(name = "secondary_badge") val secondaryBadge: String? = null,
    @Json(name = "cta_label") val ctaLabel: String = "Quero ir com você!",
    @Json(name = "cta_style") val ctaStyle: String = "purple",
    @Json(name = "gym_id") val gymId: String? = null,
    @Json(name = "is_featured") val isFeatured: Boolean = false,
    @Json(name = "reactions_count") val reactionsCount: Int = 0,
    @Json(name = "comments_count") val commentsCount: Int = 0,
    @Json(name = "created_at") val createdAt: String = "",
    val profiles: PostAuthorSummary? = null
)

data class PostCreate(
    @Json(name = "author_id") val authorId: String,
    val city: String,
    val title: String,
    val story: String,
    @Json(name = "image_url") val imageUrl: String? = null,
    @Json(name = "category_badge") val categoryBadge: String,
    @Json(name = "secondary_badge") val secondaryBadge: String? = null,
    @Json(name = "cta_label") val ctaLabel: String,
    @Json(name = "cta_style") val ctaStyle: String,
    @Json(name = "gym_id") val gymId: String? = null
)

data class PostComment(
    val id: String = "",
    @Json(name = "post_id") val postId: String = "",
    @Json(name = "author_id") val authorId: String = "",
    val body: String = "",
    @Json(name = "likes_count") val likesCount: Int = 0,
    @Json(name = "is_highlighted") val isHighlighted: Boolean = false,
    @Json(name = "created_at") val createdAt: String = "",
    val profiles: PostAuthorSummary? = null
)

data class PostCommentCreate(
    @Json(name = "post_id") val postId: String,
    @Json(name = "author_id") val authorId: String,
    val body: String
)

data class GalleryPhoto(
    val id: String = "",
    @Json(name = "user_id") val userId: String = "",
    @Json(name = "image_url") val imageUrl: String = "",
    val caption: String = ""
)

data class HelpTestimonial(
    val id: String = "",
    @Json(name = "angel_id") val angelId: String = "",
    @Json(name = "requester_name") val requesterName: String = "",
    val tag: String = "Treino & Suporte",
    @Json(name = "gym_name") val gymName: String = "Academia Parceira",
    @Json(name = "photo_url") val photoUrl: String? = null,
    val message: String = "",
    val rating: Int = 5,
    @Json(name = "likes_count") val likesCount: Int = 0,
    @Json(name = "is_highlighted") val isHighlighted: Boolean = false,
    @Json(name = "created_at") val createdAt: String = ""
)

data class Achievement(
    val id: String = "",
    val slug: String = "",
    val title: String = "",
    val description: String = "",
    @Json(name = "icon_key") val iconKey: String = "star",
    val points: Int = 10
)

data class UserAchievement(
    @Json(name = "user_id") val userId: String = "",
    @Json(name = "achievement_id") val achievementId: String = "",
    @Json(name = "unlocked_at") val unlockedAt: String = ""
)

data class Conversation(
    val id: String = "",
    @Json(name = "participant_a") val participantA: String = "",
    @Json(name = "participant_b") val participantB: String = "",
    @Json(name = "last_message") val lastMessage: String = "",
    @Json(name = "last_message_at") val lastMessageAt: String = ""
)

data class ChatMessage(
    val id: String = "",
    @Json(name = "conversation_id") val conversationId: String = "",
    @Json(name = "sender_id") val senderId: String = "",
    val body: String = "",
    @Json(name = "message_type") val messageType: String = "text",
    @Json(name = "is_read") val isRead: Boolean = false,
    @Json(name = "created_at") val createdAt: String = ""
)

data class ChatMessageCreate(
    @Json(name = "conversation_id") val conversationId: String,
    @Json(name = "sender_id") val senderId: String,
    val body: String,
    @Json(name = "message_type") val messageType: String = "text"
)

data class Meetup(
    val id: String = "",
    @Json(name = "requester_id") val requesterId: String = "",
    @Json(name = "angel_id") val angelId: String = "",
    @Json(name = "gym_id") val gymId: String? = null,
    @Json(name = "gym_name_manual") val gymNameManual: String = "",
    @Json(name = "gym_address") val gymAddress: String = "",
    @Json(name = "location_lat") val locationLat: Double? = null,
    @Json(name = "location_lng") val locationLng: Double? = null,
    @Json(name = "share_location") val shareLocation: Boolean = false,
    @Json(name = "scheduled_at") val scheduledAt: String = "",
    @Json(name = "checkin_code") val checkinCode: String = "",
    val status: String = "scheduled"
)

data class MeetupCreate(
    @Json(name = "requester_id") val requesterId: String,
    @Json(name = "angel_id") val angelId: String,
    @Json(name = "gym_id") val gymId: String? = null,
    @Json(name = "gym_name_manual") val gymNameManual: String,
    @Json(name = "gym_address") val gymAddress: String,
    @Json(name = "location_lat") val locationLat: Double? = null,
    @Json(name = "location_lng") val locationLng: Double? = null,
    @Json(name = "share_location") val shareLocation: Boolean = false,
    @Json(name = "scheduled_at") val scheduledAt: String
)

data class DigitalGift(
    val id: String = "",
    val slug: String = "",
    val name: String = "",
    val description: String = "",
    @Json(name = "price_cents") val priceCents: Int = 2000,
    @Json(name = "recipient_share_pct") val recipientSharePct: Int = 10,
    @Json(name = "icon_key") val iconKey: String = "bouquet"
)

data class Institution(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val city: String = "São Paulo, SP"
)

data class DonationRecord(
    val id: String = "",
    @Json(name = "donor_id") val donorId: String = "",
    @Json(name = "recipient_id") val recipientId: String? = null,
    @Json(name = "amount_cents") val amountCents: Int = 0,
    @Json(name = "recipient_share_cents") val recipientShareCents: Int = 0,
    val message: String = "",
    @Json(name = "mp_status") val mpStatus: String = "pending",
    @Json(name = "created_at") val createdAt: String = ""
)

data class PixPaymentRequest(
    @Json(name = "gift_id") val giftId: String? = null,
    @Json(name = "recipient_id") val recipientId: String? = null,
    @Json(name = "institution_id") val institutionId: String? = null,
    @Json(name = "custom_amount_cents") val customAmountCents: Int? = null,
    val message: String = ""
)

data class PixPaymentResponse(
    @Json(name = "donation_id") val donationId: String = "",
    @Json(name = "mp_payment_id") val mpPaymentId: String = "",
    val status: String = "pending",
    @Json(name = "amount_cents") val amountCents: Int = 0,
    @Json(name = "qr_code") val qrCode: String? = null,
    @Json(name = "qr_code_base64") val qrCodeBase64: String? = null,
    @Json(name = "expires_at") val expiresAt: String? = null,
    val error: String? = null
)

data class SubscriptionPlan(
    val id: String = "",
    val slug: String = "premium_monthly",
    val name: String = "AnjoFit Premium",
    @Json(name = "price_cents") val priceCents: Int = 990,
    @Json(name = "billing_interval") val billingInterval: String = "month",
    val description: String = "",
    val benefits: List<String> = emptyList()
)

data class Subscription(
    val id: String = "",
    @Json(name = "user_id") val userId: String = "",
    @Json(name = "mp_preapproval_id") val mpPreapprovalId: String? = null,
    val status: String = "pending",
    @Json(name = "current_period_end") val currentPeriodEnd: String? = null,
    @Json(name = "next_billing_date") val nextBillingDate: String? = null,
    @Json(name = "auto_renew") val autoRenew: Boolean = true
)

data class SubscriptionResponse(
    @Json(name = "subscription_id") val subscriptionId: String = "",
    @Json(name = "mp_preapproval_id") val mpPreapprovalId: String = "",
    val status: String = "pending",
    @Json(name = "init_point") val initPoint: String? = null,
    val error: String? = null
)

data class GymPassRedemption(
    val id: String = "",
    @Json(name = "user_id") val userId: String = "",
    @Json(name = "gym_id") val gymId: String = "",
    @Json(name = "billing_month") val billingMonth: String = "",
    @Json(name = "short_code") val shortCode: String = "",
    val status: String = "issued",
    @Json(name = "expires_at") val expiresAt: String = "",
    @Json(name = "redeemed_at") val redeemedAt: String? = null
)

data class GeneratePassRequest(
    @Json(name = "gym_id") val gymId: String
)

data class GeneratePassResponse(
    @Json(name = "pass_id") val passId: String = "",
    @Json(name = "gym_name") val gymName: String = "",
    @Json(name = "billing_month") val billingMonth: String = "",
    @Json(name = "qr_payload") val qrPayload: String = "",
    @Json(name = "short_code") val shortCode: String = "",
    @Json(name = "expires_at") val expiresAt: String = "",
    val error: String? = null
)

data class ValidatePassRequest(
    @Json(name = "gym_id") val gymId: String,
    @Json(name = "qr_payload") val qrPayload: String? = null,
    @Json(name = "short_code") val shortCode: String? = null
)

data class ValidatePassResponse(
    val approved: Boolean = false,
    @Json(name = "member_name") val memberName: String? = null,
    @Json(name = "gym_name") val gymName: String? = null,
    @Json(name = "billing_month") val billingMonth: String? = null,
    val error: String? = null
)

data class AppNotification(
    val id: String = "",
    @Json(name = "user_id") val userId: String = "",
    val type: String = "",
    val title: String = "",
    val body: String = "",
    @Json(name = "is_read") val isRead: Boolean = false,
    @Json(name = "created_at") val createdAt: String = ""
)
