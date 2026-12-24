package com.example.data

import android.content.Context
import android.net.Uri
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.UUID
import java.util.concurrent.TimeUnit

class AnjoFitRepository(
    private val context: Context,
    val preferences: SessionPreferences
) {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    @Volatile
    private var currentAccessToken: String? = null

    private val okHttp = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val anonKey = SupabaseConfig.anonKey
            val bearer = currentAccessToken?.takeIf { it.isNotBlank() } ?: anonKey
            val req = chain.request().newBuilder()
                .apply {
                    if (anonKey.isNotBlank()) {
                        header("apikey", anonKey)
                        header("Authorization", "Bearer $bearer")
                    }
                    header("Accept", "application/json")
                }
                .build()
            chain.proceed(req)
        }
        .build()

    private val api: SupabaseApi by lazy {
        Retrofit.Builder()
            .baseUrl("${SupabaseConfig.baseUrl}/")
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(SupabaseApi::class.java)
    }

    suspend fun hydrateToken() {
        currentAccessToken = preferences.sessionFlow.first()?.accessToken
    }

    val isConfigured: Boolean
        get() = SupabaseConfig.isConfigured

    private fun requireConfigured() {
        if (!SupabaseConfig.isConfigured) {
            throw ConfigMissingException(
                "Configure SUPABASE_ANON_KEY no painel Secrets do AI Studio e execute supabase/schema.sql no seu projeto Supabase."
            )
        }
    }

    // --- Auth ---
    suspend fun signIn(email: String, password: String): Result<UserSession> = runCatching {
        requireConfigured()
        val resp = api.signIn(AuthCredentials(email.trim(), password))
        if (!resp.isSuccessful) {
            throw IllegalStateException("E-mail ou senha inválidos. Verifique seus dados.")
        }
        val body = resp.body() ?: throw IllegalStateException("Resposta vazia do Supabase Auth.")
        val session = UserSession(
            accessToken = body.accessToken ?: throw IllegalStateException("Sessão não retornada."),
            refreshToken = body.refreshToken.orEmpty(),
            userId = body.user?.id ?: throw IllegalStateException("Usuário não retornado."),
            email = body.user.email.ifBlank { email.trim() }
        )
        currentAccessToken = session.accessToken
        preferences.saveSession(session)
        session
    }

    suspend fun signUp(name: String, email: String, password: String, city: String): Result<UserSession> = runCatching {
        requireConfigured()
        val resp = api.signUp(
            AuthCredentials(
                email = email.trim(),
                password = password,
                data = mapOf("full_name" to name.trim(), "city" to city.substringBefore(",").trim())
            )
        )
        if (!resp.isSuccessful) {
            val errText = resp.errorBody()?.string().orEmpty()
            val friendly = when {
                errText.contains("already", ignoreCase = true) -> "Este e-mail já está cadastrado."
                else -> "Não foi possível criar a conta. Verifique os dados."
            }
            throw IllegalStateException(friendly)
        }
        val body = resp.body() ?: throw IllegalStateException("Resposta vazia ao criar conta.")
        val token = body.accessToken
            ?: throw IllegalStateException("Conta criada! Confirme seu e-mail para entrar.")
        val session = UserSession(
            accessToken = token,
            refreshToken = body.refreshToken.orEmpty(),
            userId = body.user?.id ?: "",
            email = body.user?.email ?: email.trim()
        )
        currentAccessToken = session.accessToken
        preferences.saveSession(session)
        session
    }

    suspend fun signOut() {
        runCatching {
            currentAccessToken?.let { api.signOut("Bearer $it") }
        }
        currentAccessToken = null
        preferences.clearSession()
    }

    // --- Feed & Comments ---
    suspend fun fetchPosts(category: String? = null): Result<List<Post>> = runCatching {
        requireConfigured()
        val filter = category?.takeIf { it != "Todos" }?.let { "eq.$it" }
        api.getPosts(categoryFilter = filter)
    }

    suspend fun createPost(
        authorId: String,
        city: String,
        title: String,
        story: String,
        category: String,
        secondaryBadge: String?,
        ctaLabel: String,
        ctaStyle: String,
        gymId: String?,
        imageUri: Uri?
    ): Result<Post> = runCatching {
        requireConfigured()
        val uploadedUrl = imageUri?.let { uploadImageFromUri("posts", it).getOrThrow() }
        api.createPost(
            PostCreate(
                authorId = authorId,
                city = city,
                title = title.trim(),
                story = story.trim(),
                imageUrl = uploadedUrl,
                categoryBadge = category,
                secondaryBadge = secondaryBadge?.trim()?.takeIf { it.isNotBlank() },
                ctaLabel = ctaLabel.trim().ifBlank { "Quero ir com você!" },
                ctaStyle = ctaStyle,
                gymId = gymId
            )
        ).first()
    }

    suspend fun toggleReaction(postId: String, userId: String, add: Boolean): Result<Unit> = runCatching {
        requireConfigured()
        if (add) {
            api.addReaction(mapOf("post_id" to postId, "user_id" to userId, "reaction_type" to "heart"))
        } else {
            api.removeReaction("eq.$postId", "eq.$userId")
        }
    }

    suspend fun fetchComments(postId: String): Result<List<PostComment>> = runCatching {
        requireConfigured()
        api.getComments(postFilter = "eq.$postId")
    }

    suspend fun fetchHighlightedMessages(onlyHighlighted: Boolean = false): Result<List<PostComment>> = runCatching {
        requireConfigured()
        api.getComments(highlightedFilter = if (onlyHighlighted) "eq.true" else null, limit = 30)
    }

    suspend fun setCommentHighlighted(commentId: String, highlighted: Boolean): Result<Unit> = runCatching {
        requireConfigured()
        api.setCommentHighlighted("eq.$commentId", mapOf("is_highlighted" to highlighted))
    }

    suspend fun addComment(postId: String, authorId: String, body: String): Result<PostComment> = runCatching {
        requireConfigured()
        api.createComment(PostCommentCreate(postId, authorId, body.trim())).first()
    }

    // --- Gyms & Staff ---
    suspend fun fetchGyms(): Result<List<PartnerGym>> = runCatching {
        requireConfigured()
        api.getPartnerGyms(activeFilter = null)
    }

    suspend fun fetchStaffRoles(userId: String): Result<List<GymStaffRole>> = runCatching {
        requireConfigured()
        api.getStaffRoles("eq.$userId")
    }

    // --- Profiles & Ranking ---
    suspend fun fetchProfile(userId: String): Result<Profile?> = runCatching {
        requireConfigured()
        api.getProfiles(idFilter = "eq.$userId", limit = 1).firstOrNull()
    }

    suspend fun fetchAngelRanking(): Result<List<Profile>> = runCatching {
        requireConfigured()
        api.getProfiles(order = "people_helped_count.desc,rating_avg.desc", limit = 30)
    }

    suspend fun updateProfile(userId: String, update: ProfileUpdate): Result<Profile> = runCatching {
        requireConfigured()
        api.updateProfile("eq.$userId", update).first()
    }

    suspend fun fetchGallery(userId: String): Result<List<GalleryPhoto>> = runCatching {
        requireConfigured()
        api.getGallery("eq.$userId")
    }

    suspend fun fetchTestimonials(angelId: String? = null): Result<List<HelpTestimonial>> = runCatching {
        requireConfigured()
        api.getTestimonials(angelFilter = angelId?.let { "eq.$it" })
    }

    suspend fun fetchAchievements(): Result<List<Achievement>> = runCatching {
        requireConfigured()
        api.getAchievements()
    }

    suspend fun fetchUserAchievements(userId: String): Result<List<UserAchievement>> = runCatching {
        requireConfigured()
        api.getUserAchievements("eq.$userId")
    }

    // --- Conversations, Messages & Meetups ---
    suspend fun fetchConversations(userId: String): Result<List<Conversation>> = runCatching {
        requireConfigured()
        api.getConversations("or(participant_a.eq.$userId,participant_b.eq.$userId)")
    }

    suspend fun getOrCreateConversation(myId: String, otherId: String): Result<Conversation> = runCatching {
        requireConfigured()
        val (a, b) = if (myId < otherId) myId to otherId else otherId to myId
        val existing = api.getConversations("and(participant_a.eq.$a,participant_b.eq.$b)")
        if (existing.isNotEmpty()) existing.first()
        else api.createConversation(mapOf("participant_a" to a, "participant_b" to b)).first()
    }

    suspend fun fetchMessages(conversationId: String): Result<List<ChatMessage>> = runCatching {
        requireConfigured()
        api.getMessages("eq.$conversationId")
    }

    suspend fun sendMessage(conversationId: String, senderId: String, body: String, type: String = "text"): Result<ChatMessage> = runCatching {
        requireConfigured()
        api.sendMessage(ChatMessageCreate(conversationId, senderId, body.trim(), type)).first()
    }

    suspend fun fetchMeetups(userId: String): Result<List<Meetup>> = runCatching {
        requireConfigured()
        api.getMeetups("or(requester_id.eq.$userId,angel_id.eq.$userId)")
    }

    suspend fun createMeetup(create: MeetupCreate): Result<Meetup> = runCatching {
        requireConfigured()
        api.createMeetup(create).first()
    }

    // --- Gifts, Institutions & Pix Donations ---
    suspend fun fetchGifts(): Result<List<DigitalGift>> = runCatching {
        requireConfigured()
        api.getGifts()
    }

    suspend fun fetchInstitutions(): Result<List<Institution>> = runCatching {
        requireConfigured()
        api.getInstitutions()
    }

    suspend fun fetchDonations(userId: String): Result<List<DonationRecord>> = runCatching {
        requireConfigured()
        api.getDonations("or(donor_id.eq.$userId,recipient_id.eq.$userId)")
    }

    suspend fun createPixPayment(request: PixPaymentRequest): Result<PixPaymentResponse> = runCatching {
        requireConfigured()
        val resp = api.createPixPayment(request)
        if (!resp.isSuccessful) {
            throw IllegalStateException("Não foi possível gerar o Pix. Verifique se a Edge Function create-pix-payment está publicada no Supabase.")
        }
        val body = resp.body() ?: throw IllegalStateException("Resposta vazia do Mercado Pago Pix.")
        if (!body.error.isNullOrBlank()) throw IllegalStateException(body.error)
        body
    }

    // --- Premium Subscriptions & QR Passes ---
    suspend fun fetchPlans(): Result<List<SubscriptionPlan>> = runCatching {
        requireConfigured()
        api.getPlans()
    }

    suspend fun fetchMySubscriptions(userId: String): Result<List<Subscription>> = runCatching {
        requireConfigured()
        api.getMySubscriptions("eq.$userId")
    }

    suspend fun fetchMyRedemptions(userId: String, billingMonth: String): Result<List<GymPassRedemption>> = runCatching {
        requireConfigured()
        api.getMyRedemptions("eq.$userId", "eq.$billingMonth")
    }

    suspend fun startPremiumSubscription(): Result<SubscriptionResponse> = runCatching {
        requireConfigured()
        val resp = api.createSubscription()
        if (!resp.isSuccessful) {
            throw IllegalStateException("Não foi possível iniciar a assinatura. Verifique a Edge Function create-subscription no Supabase.")
        }
        val body = resp.body() ?: throw IllegalStateException("Resposta vazia da assinatura.")
        if (!body.error.isNullOrBlank()) throw IllegalStateException(body.error)
        body
    }

    suspend fun generateGymPass(gymId: String): Result<GeneratePassResponse> = runCatching {
        requireConfigured()
        val resp = api.generateGymPass(GeneratePassRequest(gymId))
        val body = resp.body()
        if (!resp.isSuccessful || body == null || !body.error.isNullOrBlank()) {
            throw IllegalStateException(body?.error ?: "Assinatura Premium ativa necessária ou benefício já utilizado neste mês.")
        }
        body
    }

    suspend fun validateGymPass(gymId: String, codeOrPayload: String): Result<ValidatePassResponse> = runCatching {
        requireConfigured()
        val cleaned = codeOrPayload.trim()
        val req = if (cleaned.startsWith("AF1.")) {
            ValidatePassRequest(gymId = gymId, qrPayload = cleaned)
        } else {
            ValidatePassRequest(gymId = gymId, shortCode = cleaned.uppercase())
        }
        val resp = api.validateGymPass(req)
        val body = resp.body()
        if (!resp.isSuccessful || body == null) {
            throw IllegalStateException(body?.error ?: "Não foi possível validar o bilhete nesta academia.")
        }
        body
    }

    // --- Notifications ---
    suspend fun fetchNotifications(userId: String): Result<List<AppNotification>> = runCatching {
        requireConfigured()
        api.getNotifications("eq.$userId")
    }

    suspend fun markNotificationRead(id: String): Result<Unit> = runCatching {
        requireConfigured()
        api.markNotificationRead("eq.$id", mapOf("is_read" to true))
    }

    // --- Storage Upload ---
    suspend fun uploadImageFromUri(bucket: String, uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            requireConfigured()
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: throw IllegalStateException("Não foi possível ler a imagem selecionada.")
            val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
            val ext = if (mime.contains("png")) "png" else "jpg"
            val path = "${UUID.randomUUID()}.$ext"
            val resp = api.uploadImage(bucket, path, mime, bytes.toRequestBody(mime.toMediaType()))
            if (!resp.isSuccessful) {
                throw IllegalStateException("Falha no envio da imagem para o Storage.")
            }
            "${SupabaseConfig.baseUrl}/storage/v1/object/public/$bucket/$path"
        }
    }
}

class ConfigMissingException(message: String) : IllegalStateException(message)
