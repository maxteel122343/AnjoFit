package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.DigitalGift
import com.example.data.Post
import com.example.data.PostComment
import com.example.data.UiState
import com.example.ui.AnjoFitUiState
import com.example.ui.components.AnjoFitWordmark
import com.example.ui.components.AvatarRing
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorRetryCard
import com.example.ui.components.ShimmerFeedCardSkeleton
import com.example.ui.components.StatusPill
import com.example.ui.components.VerifiedBadge
import com.example.ui.theme.LocalAnjoFitColors
import com.example.util.AnjoFitFormatters

private val FEED_CATEGORIES = listOf("Todos", "Aula Experimental", "Companhia", "Superação", "Mensalidade")
private val CITIES = listOf("São Paulo, SP", "Rio de Janeiro, RJ", "Belo Horizonte, MG", "Curitiba, PR", "Porto Alegre, RS")

@Composable
fun FeedScreen(
    uiState: AnjoFitUiState,
    onSelectCategory: (String) -> Unit,
    onSelectCity: (String) -> Unit,
    onToggleTheme: (Boolean) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenExploreGyms: () -> Unit,
    onOpenPremium: () -> Unit,
    onOpenCreatePost: () -> Unit,
    onRetry: () -> Unit,
    onToggleReaction: (String) -> Unit,
    onLoadComments: (String) -> Unit,
    onSendComment: (String, String) -> Unit,
    onCtaOfferHelp: (Post) -> Unit,
    onOpenGiftForPost: (Post, DigitalGift?) -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalAnjoFitColors.current
    var showCityMenu by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AnjoFitWordmark()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, accents.cardBorder),
                            modifier = Modifier
                                .clickable { showCityMenu = true }
                                .testTag("city_selector_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.LocationOn,
                                    contentDescription = "Cidade",
                                    tint = accents.gold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = uiState.selectedCity.substringBefore(","),
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = showCityMenu,
                            onDismissRequest = { showCityMenu = false }
                        ) {
                            CITIES.forEach { city ->
                                DropdownMenuItem(
                                    text = { Text(city) },
                                    onClick = {
                                        onSelectCity(city)
                                        showCityMenu = false
                                    }
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = { onToggleTheme(!uiState.darkTheme) },
                        modifier = Modifier.testTag("theme_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (uiState.darkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = "Alternar tema claro/escuro",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.testTag("notifications_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (uiState.unreadNotificationsCount > 0) {
                                    Badge { Text("${uiState.unreadNotificationsCount}") }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Notifications,
                                contentDescription = "Notificações",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Category chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(FEED_CATEGORIES) { category ->
                    val selected = category == uiState.selectedFeedCategory
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectCategory(category) },
                        label = { Text(category) },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("feed_filter_$category")
                    )
                }
            }
        }

        // Partner Gym + Premium Hook Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenExploreGyms() }
                    .testTag("feed_gyms_hook_card"),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, accents.cardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (uiState.darkTheme) 0.45f else 0.7f),
                                    accents.goldContainer.copy(alpha = if (uiState.darkTheme) 0.35f else 0.5f)
                                )
                            )
                        )
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FitnessCenter,
                            contentDescription = "Academias parceiras",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Academias Parceiras & Premium", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "1 aula grátis/mês em cada unidade com QR Code Digital",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(
                        onClick = onOpenPremium,
                        modifier = Modifier.testTag("feed_open_premium_button")
                    ) {
                        Text("Ver")
                    }
                }
            }
        }

        when (val state = uiState.postsState) {
            is UiState.Loading -> {
                items(2) {
                    ShimmerFeedCardSkeleton()
                }
            }

            is UiState.Error -> {
                item {
                    ErrorRetryCard(
                        message = state.message,
                        isConfigMissing = state.isConfigMissing,
                        onRetry = onRetry
                    )
                }
            }

            is UiState.Empty -> {
                item {
                    EmptyStateCard(
                        title = "Sua história pode iluminar o dia de alguém",
                        subtitle = "Ainda não há publicações nessa categoria. Que tal dar o primeiro passo e contar como podemos treinar juntos?",
                        actionLabel = "Compartilhar minha história",
                        onAction = onOpenCreatePost
                    )
                }
            }

            is UiState.Success -> {
                items(state.data, key = { it.id }) { post ->
                    FeedStoryCard(
                        post = post,
                        isDark = uiState.darkTheme,
                        isLiked = uiState.likedPostIds.contains(post.id),
                        gifts = uiState.gifts,
                        comments = uiState.postComments[post.id].orEmpty(),
                        onToggleReaction = { onToggleReaction(post.id) },
                        onLoadComments = { onLoadComments(post.id) },
                        onSendComment = { text -> onSendComment(post.id, text) },
                        onCtaClick = { onCtaOfferHelp(post) },
                        onGiftClick = { gift -> onOpenGiftForPost(post, gift) }
                    )
                }
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
private fun FeedStoryCard(
    post: Post,
    isDark: Boolean,
    isLiked: Boolean,
    gifts: List<DigitalGift>,
    comments: List<PostComment>,
    onToggleReaction: () -> Unit,
    onLoadComments: () -> Unit,
    onSendComment: (String) -> Unit,
    onCtaClick: () -> Unit,
    onGiftClick: (DigitalGift?) -> Unit
) {
    val accents = LocalAnjoFitColors.current
    var expandedStory by remember { mutableStateOf(false) }
    var showComposer by remember { mutableStateOf(false) }
    var commentDraft by remember { mutableStateOf("") }

    // Preload comments so the horizontal engagement rail shines immediately
    LaunchedEffect(post.id) {
        if (post.commentsCount > 0 && comments.isEmpty()) {
            onLoadComments()
        }
    }

    val authorName = post.profiles?.fullName ?: "Membro AnjoFit"
    val isAuthorAngel = post.profiles?.activeRole == "anjo"
    val defaultGifts = if (gifts.isNotEmpty()) gifts else listOf(
        DigitalGift(slug = "buque_flores", name = "Flores", priceCents = 3000, iconKey = "bouquet"),
        DigitalGift(slug = "coracao_dourado", name = "Coração", priceCents = 2500, iconKey = "golden_heart"),
        DigitalGift(slug = "mensagem_forca", name = "Presentes", priceCents = 2000, iconKey = "strength_note")
    )

    val cardColor = if (isDark) Color(0xFF161324) else MaterialTheme.colorScheme.surfaceContainerLowest
    val cardBorder = if (isDark) Color(0xFF342C52) else accents.cardBorder

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = spring()),
        shape = RoundedCornerShape(26.dp),
        color = cardColor,
        border = BorderStroke(1.dp, cardBorder),
        shadowElevation = if (isDark) 8.dp else 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Author Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AvatarRing(
                    imageUrl = post.profiles?.avatarUrl,
                    fallbackInitial = authorName,
                    ringColor = if (isAuthorAngel) accents.gold else MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = authorName,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (post.profiles?.isVerified == true) {
                            Spacer(Modifier.width(4.dp))
                            VerifiedBadge(isAngel = isAuthorAngel)
                        }
                    }
                    Text(
                        text = "${post.city} · ${AnjoFitFormatters.friendlyDate(post.createdAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (post.isFeatured) {
                    StatusPill(
                        label = "★ Destaque",
                        containerColor = accents.goldContainer,
                        contentColor = accents.onGoldContainer
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Category badges row
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    StatusPill(
                        label = "★ ${post.categoryBadge}",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                }
                if (!post.secondaryBadge.isNullOrBlank()) {
                    item {
                        StatusPill(
                            label = "♡ ${post.secondaryBadge}",
                            containerColor = accents.goldContainer,
                            contentColor = accents.onGoldContainer
                        )
                    }
                }
            }

            if (!post.imageUrl.isNullOrBlank()) {
                Spacer(Modifier.height(12.dp))
                Box(modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(
                        model = post.imageUrl,
                        contentDescription = post.title.ifBlank { "Foto da história de $authorName" },
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 10f)
                            .clip(RoundedCornerShape(20.dp))
                    )
                    if (isDark) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color(0xFF161324).copy(alpha = 0.55f))
                                    )
                                )
                        )
                    }
                }
            }

            if (post.title.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = post.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = post.story,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = if (expandedStory) Int.MAX_VALUE else 3,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Prominent curiosity-hook story expansion pill
            if (post.story.length > 100) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    modifier = Modifier
                        .clickable { expandedStory = !expandedStory }
                        .testTag("post_expand_button_${post.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (expandedStory) "Ver menos" else "Ler história completa",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = if (expandedStory) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Reactions & comments stats row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleReaction,
                        modifier = Modifier.testTag("post_like_button_${post.id}")
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Reagir",
                            tint = if (isLiked) accents.rose else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "${post.reactionsCount} reações",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            showComposer = !showComposer
                            onLoadComments()
                        }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChatBubbleOutline,
                        contentDescription = "Comentários",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "${post.commentsCount} comentários",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Horizontal scrolling comment cards (engagement hook matching mockup!)
            if (comments.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(comments) { c ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (isDark) Color(0xFF211C35) else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, cardBorder),
                            modifier = Modifier.width(248.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    AvatarRing(
                                        imageUrl = c.profiles?.avatarUrl,
                                        fallbackInitial = c.profiles?.fullName ?: "A",
                                        ringColor = MaterialTheme.colorScheme.primary,
                                        size = 30.dp
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = c.profiles?.fullName ?: "Apoiador",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = AnjoFitFormatters.friendlyDate(c.createdAt),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Text(
                                    text = c.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("♡ ${c.likesCount}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = "Responder",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable { showComposer = true }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Inline comment composer
            AnimatedVisibility(visible = showComposer) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = commentDraft,
                        onValueChange = { commentDraft = it },
                        placeholder = { Text("Escreva uma palavra de apoio...") },
                        singleLine = true,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(6.dp))
                    IconButton(
                        onClick = {
                            if (commentDraft.isNotBlank()) {
                                onSendComment(commentDraft)
                                commentDraft = ""
                                showComposer = false
                            }
                        },
                        modifier = Modifier.testTag("post_send_comment_button_${post.id}")
                    ) {
                        Icon(Icons.Rounded.Send, contentDescription = "Enviar comentário", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // High-Impact Glowing Gradient CTA Button
            val isGoldCta = post.ctaStyle == "gold"
            val ctaBrush = if (isGoldCta) {
                Brush.horizontalGradient(listOf(Color(0xFFF2CE6D), Color(0xFFC9931B)))
            } else {
                Brush.horizontalGradient(listOf(Color(0xFF8B5CF6), Color(0xFF5B21B6)))
            }
            val glowColor = if (isGoldCta) Color(0xFFE5BE5C) else Color(0xFF7C3AED)
            val contentTint = if (isGoldCta) Color(0xFF2B1D00) else Color.White

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .shadow(
                        elevation = 10.dp,
                        shape = RoundedCornerShape(50),
                        ambientColor = glowColor,
                        spotColor = glowColor
                    )
                    .clip(RoundedCornerShape(50))
                    .background(ctaBrush)
                    .clickable { onCtaClick() }
                    .testTag("post_cta_button_${post.id}"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 20.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = contentTint,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = post.ctaLabel.ifBlank { "Quero ir com você!" },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = contentTint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = contentTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Horizontal Gift Gallery inside every post
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.CardGiftcard,
                        contentDescription = null,
                        tint = accents.gold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Presentear", style = MaterialTheme.typography.titleSmall)
                }
                Text(
                    text = "Mostre que você se importa",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(defaultGifts) { gift ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isDark) Color(0xFF211C35) else MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, cardBorder),
                        modifier = Modifier
                            .clickable { onGiftClick(gift.takeIf { it.id.isNotBlank() }) }
                            .testTag("post_gift_chip_${gift.slug}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = when (gift.iconKey) {
                                    "bouquet" -> Icons.Rounded.LocalFlorist
                                    "golden_heart" -> Icons.Rounded.Favorite
                                    else -> Icons.Rounded.AutoAwesome
                                },
                                contentDescription = gift.name,
                                tint = when (gift.iconKey) {
                                    "bouquet" -> accents.rose
                                    "golden_heart" -> accents.gold
                                    else -> MaterialTheme.colorScheme.primary
                                },
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(gift.name, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}
