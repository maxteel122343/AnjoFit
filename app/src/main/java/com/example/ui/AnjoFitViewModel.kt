package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Achievement
import com.example.data.AnjoFitRepository
import com.example.data.AppNotification
import com.example.data.ChatMessage
import com.example.data.ConfigMissingException
import com.example.data.Conversation
import com.example.data.DigitalGift
import com.example.data.DonationRecord
import com.example.data.GalleryPhoto
import com.example.data.GeneratePassResponse
import com.example.data.GymPassRedemption
import com.example.data.GymStaffRole
import com.example.data.HelpTestimonial
import com.example.data.Institution
import com.example.data.Meetup
import com.example.data.MeetupCreate
import com.example.data.PartnerGym
import com.example.data.PixPaymentRequest
import com.example.data.PixPaymentResponse
import com.example.data.Post
import com.example.data.PostComment
import com.example.data.Profile
import com.example.data.ProfileUpdate
import com.example.data.SessionPreferences
import com.example.data.Subscription
import com.example.data.SubscriptionPlan
import com.example.data.SubscriptionResponse
import com.example.data.UiState
import com.example.data.UserAchievement
import com.example.data.UserSession
import com.example.data.ValidatePassResponse
import com.example.util.AnjoFitFormatters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AnjoFitUiState(
    val isSupabaseConfigured: Boolean = false,
    val session: UserSession? = null,
    val darkTheme: Boolean = false,
    val onboardingDone: Boolean = true,
    val selectedCity: String = "São Paulo, SP",
    val activeRole: String = "solicitante",
    val selectedFeedCategory: String = "Todos",
    val currentProfile: Profile? = null,
    val postsState: UiState<List<Post>> = UiState.Loading,
    val gymsState: UiState<List<PartnerGym>> = UiState.Loading,
    val rankingState: UiState<List<Profile>> = UiState.Loading,
    val gifts: List<DigitalGift> = emptyList(),
    val institutions: List<Institution> = emptyList(),
    val plans: List<SubscriptionPlan> = emptyList(),
    val achievements: List<Achievement> = emptyList(),
    val userAchievements: List<UserAchievement> = emptyList(),
    val gallery: List<GalleryPhoto> = emptyList(),
    val testimonials: List<HelpTestimonial> = emptyList(),
    val highlightedMessages: List<PostComment> = emptyList(),
    val myDonations: List<DonationRecord> = emptyList(),
    val mySubscriptions: List<Subscription> = emptyList(),
    val myRedemptions: List<GymPassRedemption> = emptyList(),
    val staffRoles: List<GymStaffRole> = emptyList(),
    val conversations: List<Conversation> = emptyList(),
    val activeConversationMessages: List<ChatMessage> = emptyList(),
    val meetups: List<Meetup> = emptyList(),
    val notifications: List<AppNotification> = emptyList(),
    val postComments: Map<String, List<PostComment>> = emptyMap(),
    val likedPostIds: Set<String> = emptySet(),
    val showAuthSheet: Boolean = false,
    val authLoading: Boolean = false,
    val authError: String? = null,
    val isSubmitting: Boolean = false,
    val pixResult: PixPaymentResponse? = null,
    val pixError: String? = null,
    val subscriptionResult: SubscriptionResponse? = null,
    val generatedPass: GeneratePassResponse? = null,
    val passError: String? = null,
    val validationResult: ValidatePassResponse? = null,
    val validationError: String? = null,
    val feedbackMessage: String? = null
) {
    val unreadNotificationsCount: Int
        get() = notifications.count { !it.isRead }

    val isPremiumActive: Boolean
        get() = currentProfile?.isPremiumActive == true ||
            mySubscriptions.any { it.status == "authorized" }
}

class AnjoFitViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = SessionPreferences(application.applicationContext)
    private val repository = AnjoFitRepository(application.applicationContext, preferences)

    private val _uiState = MutableStateFlow(AnjoFitUiState(isSupabaseConfigured = repository.isConfigured))
    val uiState: StateFlow<AnjoFitUiState> = _uiState.asStateFlow()

    private var pendingAuthAction: (() -> Unit)? = null

    init {
        viewModelScope.launch {
            repository.hydrateToken()
            preferences.darkThemeFlow.collect { dark ->
                _uiState.update { it.copy(darkTheme = dark) }
            }
        }
        viewModelScope.launch {
            preferences.cityFlow.collect { city ->
                _uiState.update { it.copy(selectedCity = city) }
            }
        }
        viewModelScope.launch {
            preferences.activeRoleFlow.collect { role ->
                _uiState.update { it.copy(activeRole = role) }
            }
        }
        viewModelScope.launch {
            preferences.onboardingDoneFlow.collect { done ->
                _uiState.update { it.copy(onboardingDone = done) }
            }
        }
        viewModelScope.launch {
            preferences.sessionFlow.collect { session ->
                _uiState.update { it.copy(session = session) }
                if (session != null && repository.isConfigured) {
                    loadAuthenticatedData(session.userId)
                }
            }
        }
        loadPublicData()
    }

    fun requireAuth(action: () -> Unit) {
        if (_uiState.value.session != null) {
            action()
        } else {
            pendingAuthAction = action
            _uiState.update { it.copy(showAuthSheet = true, authError = null) }
        }
    }

    fun dismissAuthSheet() {
        pendingAuthAction = null
        _uiState.update { it.copy(showAuthSheet = false, authError = null, authLoading = false) }
    }

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(authLoading = true, authError = null) }
            repository.signIn(email, password)
                .onSuccess { session ->
                    _uiState.update {
                        it.copy(
                            session = session,
                            showAuthSheet = false,
                            authLoading = false,
                            feedbackMessage = "Bem-vindo(a) ao AnjoFit!"
                        )
                    }
                    loadAuthenticatedData(session.userId)
                    pendingAuthAction?.invoke()
                    pendingAuthAction = null
                }
                .onFailure { err ->
                    _uiState.update { it.copy(authLoading = false, authError = err.message) }
                }
        }
    }

    fun signUp(name: String, email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(authLoading = true, authError = null) }
            repository.signUp(name, email, password, _uiState.value.selectedCity)
                .onSuccess { session ->
                    _uiState.update {
                        it.copy(
                            session = session,
                            showAuthSheet = false,
                            authLoading = false,
                            feedbackMessage = "Conta criada com sucesso!"
                        )
                    }
                    loadAuthenticatedData(session.userId)
                    pendingAuthAction?.invoke()
                    pendingAuthAction = null
                }
                .onFailure { err ->
                    _uiState.update { it.copy(authLoading = false, authError = err.message) }
                }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            repository.signOut()
            _uiState.update {
                it.copy(
                    session = null,
                    currentProfile = null,
                    conversations = emptyList(),
                    notifications = emptyList(),
                    mySubscriptions = emptyList(),
                    myRedemptions = emptyList(),
                    staffRoles = emptyList(),
                    meetups = emptyList(),
                    feedbackMessage = "Você saiu da sua conta."
                )
            }
        }
    }

    fun toggleDarkTheme(enabled: Boolean) {
        viewModelScope.launch { preferences.setDarkTheme(enabled) }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            preferences.setOnboardingDone(true)
            _uiState.update { it.copy(onboardingDone = true) }
        }
    }

    fun updateCity(city: String) {
        viewModelScope.launch { preferences.setPreferredCity(city) }
    }

    fun switchRole(role: String) {
        viewModelScope.launch {
            preferences.setActiveRole(role)
            _uiState.update { it.copy(activeRole = role) }
            val userId = _uiState.value.session?.userId ?: return@launch
            repository.updateProfile(userId, ProfileUpdate(activeRole = role))
                .onSuccess { updated ->
                    _uiState.update {
                        it.copy(
                            currentProfile = updated,
                            feedbackMessage = if (role == "anjo") "Modo Anjo ativado" else "Modo Solicitante ativado"
                        )
                    }
                }
        }
    }

    fun loadPublicData() {
        if (!repository.isConfigured) {
            val setupMsg = "Configure SUPABASE_ANON_KEY no painel Secrets do AI Studio e execute supabase/schema.sql para ativar os dados em tempo real."
            _uiState.update {
                it.copy(
                    isSupabaseConfigured = false,
                    postsState = UiState.Error(setupMsg, isConfigMissing = true),
                    gymsState = UiState.Error(setupMsg, isConfigMissing = true),
                    rankingState = UiState.Error(setupMsg, isConfigMissing = true)
                )
            }
            return
        }
        _uiState.update { it.copy(isSupabaseConfigured = true) }
        loadPosts(_uiState.value.selectedFeedCategory)
        loadGyms()
        loadRanking()
        viewModelScope.launch {
            repository.fetchGifts().onSuccess { list -> _uiState.update { it.copy(gifts = list) } }
            repository.fetchInstitutions().onSuccess { list -> _uiState.update { it.copy(institutions = list) } }
            repository.fetchPlans().onSuccess { list -> _uiState.update { it.copy(plans = list) } }
            repository.fetchAchievements().onSuccess { list -> _uiState.update { it.copy(achievements = list) } }
            repository.fetchTestimonials().onSuccess { list -> _uiState.update { it.copy(testimonials = list) } }
            repository.fetchHighlightedMessages(onlyHighlighted = false).onSuccess { list ->
                _uiState.update { it.copy(highlightedMessages = list) }
            }
        }
    }

    fun loadPosts(category: String = "Todos") {
        _uiState.update { it.copy(selectedFeedCategory = category, postsState = UiState.Loading) }
        viewModelScope.launch {
            repository.fetchPosts(category)
                .onSuccess { posts ->
                    _uiState.update {
                        it.copy(
                            postsState = if (posts.isEmpty()) {
                                UiState.Empty("Nenhuma história publicada ainda nessa categoria. Seja o primeiro a compartilhar!")
                            } else UiState.Success(posts)
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            postsState = UiState.Error(
                                err.message ?: "Erro ao carregar o feed.",
                                isConfigMissing = err is ConfigMissingException
                            )
                        )
                    }
                }
        }
    }

    fun loadGyms() {
        _uiState.update { it.copy(gymsState = UiState.Loading) }
        viewModelScope.launch {
            repository.fetchGyms()
                .onSuccess { gyms ->
                    _uiState.update {
                        it.copy(
                            gymsState = if (gyms.isEmpty()) UiState.Empty("Nenhuma academia parceira cadastrada ainda.")
                            else UiState.Success(gyms)
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            gymsState = UiState.Error(
                                err.message ?: "Erro ao carregar academias.",
                                isConfigMissing = err is ConfigMissingException
                            )
                        )
                    }
                }
        }
    }

    fun loadRanking() {
        _uiState.update { it.copy(rankingState = UiState.Loading) }
        viewModelScope.launch {
            repository.fetchAngelRanking()
                .onSuccess { list ->
                    _uiState.update {
                        it.copy(
                            rankingState = if (list.isEmpty()) UiState.Empty("O ranking será preenchido conforme os Anjos ajudarem.")
                            else UiState.Success(list)
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            rankingState = UiState.Error(
                                err.message ?: "Erro ao carregar ranking.",
                                isConfigMissing = err is ConfigMissingException
                            )
                        )
                    }
                }
        }
    }

    fun loadAuthenticatedData(userId: String) {
        viewModelScope.launch {
            repository.fetchProfile(userId).onSuccess { profile ->
                if (profile != null) {
                    _uiState.update { it.copy(currentProfile = profile, activeRole = profile.activeRole) }
                    preferences.setActiveRole(profile.activeRole)
                }
            }
            repository.fetchGallery(userId).onSuccess { g -> _uiState.update { it.copy(gallery = g) } }
            repository.fetchUserAchievements(userId).onSuccess { a -> _uiState.update { it.copy(userAchievements = a) } }
            repository.fetchDonations(userId).onSuccess { d -> _uiState.update { it.copy(myDonations = d) } }
            repository.fetchMySubscriptions(userId).onSuccess { s -> _uiState.update { it.copy(mySubscriptions = s) } }
            repository.fetchMyRedemptions(userId, AnjoFitFormatters.currentBillingMonth())
                .onSuccess { r -> _uiState.update { it.copy(myRedemptions = r) } }
            repository.fetchStaffRoles(userId).onSuccess { st -> _uiState.update { it.copy(staffRoles = st) } }
            repository.fetchConversations(userId).onSuccess { c -> _uiState.update { it.copy(conversations = c) } }
            repository.fetchMeetups(userId).onSuccess { m -> _uiState.update { it.copy(meetups = m) } }
            repository.fetchNotifications(userId).onSuccess { n -> _uiState.update { it.copy(notifications = n) } }
        }
    }

    fun createPost(
        title: String,
        story: String,
        category: String,
        secondaryBadge: String,
        ctaLabel: String,
        ctaStyle: String,
        gymId: String?,
        imageUri: Uri?,
        onSuccess: () -> Unit
    ) {
        requireAuth {
            val userId = _uiState.value.session?.userId ?: return@requireAuth
            viewModelScope.launch {
                _uiState.update { it.copy(isSubmitting = true) }
                repository.createPost(
                    authorId = userId,
                    city = _uiState.value.selectedCity,
                    title = title,
                    story = story,
                    category = category,
                    secondaryBadge = secondaryBadge,
                    ctaLabel = ctaLabel,
                    ctaStyle = ctaStyle,
                    gymId = gymId,
                    imageUri = imageUri
                ).onSuccess {
                    _uiState.update {
                        it.copy(isSubmitting = false, feedbackMessage = "História publicada no feed!")
                    }
                    loadPosts(_uiState.value.selectedFeedCategory)
                    onSuccess()
                }.onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, feedbackMessage = err.message) }
                }
            }
        }
    }

    fun toggleReaction(postId: String) {
        requireAuth {
            val userId = _uiState.value.session?.userId ?: return@requireAuth
            val liked = _uiState.value.likedPostIds.contains(postId)
            viewModelScope.launch {
                repository.toggleReaction(postId, userId, add = !liked).onSuccess {
                    val updated = if (liked) _uiState.value.likedPostIds - postId else _uiState.value.likedPostIds + postId
                    _uiState.update { it.copy(likedPostIds = updated) }
                    loadPosts(_uiState.value.selectedFeedCategory)
                }
            }
        }
    }

    fun loadComments(postId: String) {
        viewModelScope.launch {
            repository.fetchComments(postId).onSuccess { list ->
                _uiState.update { it.copy(postComments = it.postComments + (postId to list)) }
            }
        }
    }

    fun addComment(postId: String, text: String) {
        if (text.isBlank()) return
        requireAuth {
            val userId = _uiState.value.session?.userId ?: return@requireAuth
            viewModelScope.launch {
                repository.addComment(postId, userId, text)
                    .onSuccess {
                        loadComments(postId)
                        loadPosts(_uiState.value.selectedFeedCategory)
                        _uiState.update { it.copy(feedbackMessage = "Comentário enviado!") }
                    }
                    .onFailure { err -> _uiState.update { it.copy(feedbackMessage = err.message) } }
            }
        }
    }

    fun toggleHighlightMessage(commentId: String, highlighted: Boolean) {
        requireAuth {
            viewModelScope.launch {
                repository.setCommentHighlighted(commentId, highlighted)
                    .onSuccess {
                        _uiState.update { state ->
                            state.copy(
                                highlightedMessages = state.highlightedMessages.map {
                                    if (it.id == commentId) it.copy(isHighlighted = highlighted) else it
                                },
                                feedbackMessage = if (highlighted) "Mensagem fixada em Destaque!" else "Removida dos Destaques"
                            )
                        }
                    }
                    .onFailure { err -> _uiState.update { it.copy(feedbackMessage = err.message) } }
            }
        }
    }

    fun saveProfileCustomization(
        layout: String,
        color: String,
        featuredSections: List<String>,
        avatarUri: Uri?,
        coverUri: Uri?,
        onSaved: () -> Unit
    ) {
        requireAuth {
            val userId = _uiState.value.session?.userId ?: return@requireAuth
            viewModelScope.launch {
                _uiState.update { it.copy(isSubmitting = true) }
                val avatarUrl = avatarUri?.let { repository.uploadImageFromUri("avatars", it).getOrNull() }
                val coverUrl = coverUri?.let { repository.uploadImageFromUri("covers", it).getOrNull() }
                repository.updateProfile(
                    userId,
                    ProfileUpdate(
                        themeLayout = layout,
                        themeColor = color,
                        featuredSections = featuredSections,
                        avatarUrl = avatarUrl,
                        coverUrl = coverUrl
                    )
                ).onSuccess { profile ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            currentProfile = profile,
                            feedbackMessage = "Personalização salva!"
                        )
                    }
                    onSaved()
                }.onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, feedbackMessage = err.message) }
                }
            }
        }
    }

    fun startConversationWith(otherUserId: String, onOpen: (Conversation) -> Unit) {
        requireAuth {
            val myId = _uiState.value.session?.userId ?: return@requireAuth
            viewModelScope.launch {
                repository.getOrCreateConversation(myId, otherUserId)
                    .onSuccess { conv ->
                        loadMessages(conv.id)
                        loadAuthenticatedData(myId)
                        onOpen(conv)
                    }
                    .onFailure { err -> _uiState.update { it.copy(feedbackMessage = err.message) } }
            }
        }
    }

    fun loadMessages(conversationId: String) {
        viewModelScope.launch {
            repository.fetchMessages(conversationId).onSuccess { list ->
                _uiState.update { it.copy(activeConversationMessages = list) }
            }
        }
    }

    fun sendMessage(conversationId: String, body: String) {
        if (body.isBlank()) return
        requireAuth {
            val myId = _uiState.value.session?.userId ?: return@requireAuth
            viewModelScope.launch {
                repository.sendMessage(conversationId, myId, body)
                    .onSuccess { loadMessages(conversationId) }
                    .onFailure { err -> _uiState.update { it.copy(feedbackMessage = err.message) } }
            }
        }
    }

    fun scheduleMeetup(
        otherUserId: String,
        gymId: String?,
        gymName: String,
        gymAddress: String,
        lat: Double?,
        lng: Double?,
        shareLocation: Boolean,
        scheduledIso: String,
        onDone: () -> Unit
    ) {
        requireAuth {
            val myId = _uiState.value.session?.userId ?: return@requireAuth
            val (requesterId, angelId) = if (_uiState.value.activeRole == "solicitante") {
                myId to otherUserId
            } else {
                otherUserId to myId
            }
            viewModelScope.launch {
                _uiState.update { it.copy(isSubmitting = true) }
                repository.createMeetup(
                    MeetupCreate(
                        requesterId = requesterId,
                        angelId = angelId,
                        gymId = gymId,
                        gymNameManual = gymName.trim(),
                        gymAddress = gymAddress.trim(),
                        locationLat = lat,
                        locationLng = lng,
                        shareLocation = shareLocation,
                        scheduledAt = scheduledIso
                    )
                ).onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            feedbackMessage = "Encontro agendado! Ambos receberão a notificação."
                        )
                    }
                    loadAuthenticatedData(myId)
                    onDone()
                }.onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, feedbackMessage = err.message) }
                }
            }
        }
    }

    fun createPixDonation(
        giftId: String?,
        recipientId: String?,
        institutionId: String?,
        customAmountCents: Int?,
        message: String
    ) {
        requireAuth {
            viewModelScope.launch {
                _uiState.update { it.copy(isSubmitting = true, pixError = null, pixResult = null) }
                repository.createPixPayment(
                    PixPaymentRequest(
                        giftId = giftId,
                        recipientId = recipientId,
                        institutionId = institutionId,
                        customAmountCents = customAmountCents,
                        message = message
                    )
                ).onSuccess { resp ->
                    _uiState.update { it.copy(isSubmitting = false, pixResult = resp) }
                }.onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, pixError = err.message) }
                }
            }
        }
    }

    fun clearPixResult() {
        _uiState.update { it.copy(pixResult = null, pixError = null) }
    }

    fun subscribePremium() {
        requireAuth {
            viewModelScope.launch {
                _uiState.update { it.copy(isSubmitting = true, subscriptionResult = null) }
                repository.startPremiumSubscription()
                    .onSuccess { res ->
                        _uiState.update { it.copy(isSubmitting = false, subscriptionResult = res) }
                    }
                    .onFailure { err ->
                        _uiState.update { it.copy(isSubmitting = false, feedbackMessage = err.message) }
                    }
            }
        }
    }

    fun generateGymPass(gymId: String) {
        requireAuth {
            viewModelScope.launch {
                _uiState.update { it.copy(isSubmitting = true, passError = null, generatedPass = null) }
                repository.generateGymPass(gymId)
                    .onSuccess { pass ->
                        _uiState.update { it.copy(isSubmitting = false, generatedPass = pass) }
                        _uiState.value.session?.userId?.let { loadAuthenticatedData(it) }
                    }
                    .onFailure { err ->
                        _uiState.update { it.copy(isSubmitting = false, passError = err.message) }
                    }
            }
        }
    }

    fun clearGeneratedPass() {
        _uiState.update { it.copy(generatedPass = null, passError = null) }
    }

    fun validateGymPass(gymId: String, codeOrPayload: String) {
        requireAuth {
            viewModelScope.launch {
                _uiState.update { it.copy(isSubmitting = true, validationError = null, validationResult = null) }
                repository.validateGymPass(gymId, codeOrPayload)
                    .onSuccess { result ->
                        _uiState.update {
                            it.copy(
                                isSubmitting = false,
                                validationResult = result,
                                validationError = if (!result.approved) result.error else null
                            )
                        }
                    }
                    .onFailure { err ->
                        _uiState.update { it.copy(isSubmitting = false, validationError = err.message) }
                    }
            }
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            repository.markNotificationRead(id).onSuccess {
                _uiState.update { state ->
                    state.copy(notifications = state.notifications.map { if (it.id == id) it.copy(isRead = true) else it })
                }
            }
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }
}
