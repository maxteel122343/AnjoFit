package com.example.data

import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface SupabaseApi {
    // --- GoTrue Auth ---
    @POST("auth/v1/signup")
    suspend fun signUp(@Body body: AuthCredentials): Response<AuthResponse>

    @POST("auth/v1/token?grant_type=password")
    suspend fun signIn(@Body body: AuthCredentials): Response<AuthResponse>

    @POST("auth/v1/logout")
    suspend fun signOut(@Header("Authorization") bearer: String): Response<Unit>

    // --- Profiles ---
    @GET("rest/v1/profiles")
    suspend fun getProfiles(
        @Query("select") select: String = "*",
        @Query("id") idFilter: String? = null,
        @Query("order") order: String? = null,
        @Query("limit") limit: Int = 50
    ): List<Profile>

    @Headers("Prefer: return=representation")
    @PATCH("rest/v1/profiles")
    suspend fun updateProfile(
        @Query("id") idFilter: String,
        @Body update: ProfileUpdate
    ): List<Profile>

    // --- Partner Gyms & Staff ---
    @GET("rest/v1/partner_gyms")
    suspend fun getPartnerGyms(
        @Query("select") select: String = "*",
        @Query("is_active") activeFilter: String? = "eq.true",
        @Query("order") order: String = "is_featured.desc,rating_avg.desc"
    ): List<PartnerGym>

    @GET("rest/v1/gym_staff_roles")
    suspend fun getStaffRoles(
        @Query("user_id") userFilter: String,
        @Query("is_active") activeFilter: String = "eq.true"
    ): List<GymStaffRole>

    // --- Posts, Reactions & Comments ---
    @GET("rest/v1/posts")
    suspend fun getPosts(
        @Query("select") select: String = "*,profiles(id,full_name,avatar_url,is_verified,active_role)",
        @Query("category_badge") categoryFilter: String? = null,
        @Query("order") order: String = "created_at.desc",
        @Query("limit") limit: Int = 40
    ): List<Post>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/posts")
    suspend fun createPost(@Body post: PostCreate): List<Post>

    @Headers("Prefer: resolution=merge-duplicates")
    @POST("rest/v1/post_reactions")
    suspend fun addReaction(@Body reaction: Map<String, String>): Response<Unit>

    @DELETE("rest/v1/post_reactions")
    suspend fun removeReaction(
        @Query("post_id") postFilter: String,
        @Query("user_id") userFilter: String
    ): Response<Unit>

    @GET("rest/v1/post_comments")
    suspend fun getComments(
        @Query("select") select: String = "*,profiles(id,full_name,avatar_url,is_verified,active_role)",
        @Query("post_id") postFilter: String? = null,
        @Query("is_highlighted") highlightedFilter: String? = null,
        @Query("order") order: String = "created_at.desc",
        @Query("limit") limit: Int = 50
    ): List<PostComment>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/post_comments")
    suspend fun createComment(@Body comment: PostCommentCreate): List<PostComment>

    @PATCH("rest/v1/post_comments")
    suspend fun setCommentHighlighted(
        @Query("id") idFilter: String,
        @Body payload: Map<String, Boolean>
    ): Response<Unit>

    // --- Gallery, Testimonials, Achievements ---
    @GET("rest/v1/gallery_photos")
    suspend fun getGallery(@Query("user_id") userFilter: String): List<GalleryPhoto>

    @GET("rest/v1/help_testimonials")
    suspend fun getTestimonials(
        @Query("angel_id") angelFilter: String? = null,
        @Query("order") order: String = "created_at.desc"
    ): List<HelpTestimonial>

    @GET("rest/v1/achievements")
    suspend fun getAchievements(): List<Achievement>

    @GET("rest/v1/user_achievements")
    suspend fun getUserAchievements(@Query("user_id") userFilter: String): List<UserAchievement>

    // --- Conversations, Messages & Meetups ---
    @GET("rest/v1/conversations")
    suspend fun getConversations(
        @Query("or") orFilter: String,
        @Query("order") order: String = "last_message_at.desc"
    ): List<Conversation>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/conversations")
    suspend fun createConversation(@Body body: Map<String, String>): List<Conversation>

    @GET("rest/v1/messages")
    suspend fun getMessages(
        @Query("conversation_id") convFilter: String,
        @Query("order") order: String = "created_at.asc"
    ): List<ChatMessage>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/messages")
    suspend fun sendMessage(@Body message: ChatMessageCreate): List<ChatMessage>

    @GET("rest/v1/meetups")
    suspend fun getMeetups(
        @Query("or") orFilter: String,
        @Query("order") order: String = "scheduled_at.desc"
    ): List<Meetup>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/meetups")
    suspend fun createMeetup(@Body meetup: MeetupCreate): List<Meetup>

    // --- Gifts, Institutions & Donations ---
    @GET("rest/v1/digital_gifts")
    suspend fun getGifts(@Query("is_active") activeFilter: String = "eq.true"): List<DigitalGift>

    @GET("rest/v1/institutions")
    suspend fun getInstitutions(@Query("is_active") activeFilter: String = "eq.true"): List<Institution>

    @GET("rest/v1/donations")
    suspend fun getDonations(
        @Query("or") orFilter: String,
        @Query("order") order: String = "created_at.desc"
    ): List<DonationRecord>

    // --- Premium Subscriptions & Gym Passes ---
    @GET("rest/v1/subscription_plans")
    suspend fun getPlans(@Query("is_active") activeFilter: String = "eq.true"): List<SubscriptionPlan>

    @GET("rest/v1/subscriptions")
    suspend fun getMySubscriptions(
        @Query("user_id") userFilter: String,
        @Query("order") order: String = "updated_at.desc"
    ): List<Subscription>

    @GET("rest/v1/gym_pass_redemptions")
    suspend fun getMyRedemptions(
        @Query("user_id") userFilter: String,
        @Query("billing_month") monthFilter: String
    ): List<GymPassRedemption>

    // --- Notifications ---
    @GET("rest/v1/notifications")
    suspend fun getNotifications(
        @Query("user_id") userFilter: String,
        @Query("order") order: String = "created_at.desc",
        @Query("limit") limit: Int = 60
    ): List<AppNotification>

    @PATCH("rest/v1/notifications")
    suspend fun markNotificationRead(
        @Query("id") idFilter: String,
        @Body payload: Map<String, Boolean>
    ): Response<Unit>

    // --- Edge Functions (Mercado Pago Pix, Assinaturas, QR Passes) ---
    @POST("functions/v1/create-pix-payment")
    suspend fun createPixPayment(@Body request: PixPaymentRequest): Response<PixPaymentResponse>

    @POST("functions/v1/create-subscription")
    suspend fun createSubscription(@Body request: Map<String, String> = emptyMap()): Response<SubscriptionResponse>

    @POST("functions/v1/generate-gym-pass")
    suspend fun generateGymPass(@Body request: GeneratePassRequest): Response<GeneratePassResponse>

    @POST("functions/v1/validate-gym-pass")
    suspend fun validateGymPass(@Body request: ValidatePassRequest): Response<ValidatePassResponse>

    // --- Storage ---
    @POST("storage/v1/object/{bucket}/{path}")
    suspend fun uploadImage(
        @Path("bucket") bucket: String,
        @Path("path", encoded = true) path: String,
        @Header("Content-Type") contentType: String,
        @Body body: RequestBody
    ): Response<Unit>
}
