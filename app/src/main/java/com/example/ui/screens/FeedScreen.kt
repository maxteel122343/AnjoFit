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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
        verticalArrangement = Arrangement.spacedBy(16.dp)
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
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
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
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, accents.cardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                    accents.goldContainer.copy(alpha = 0.45f)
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
                        Text(
                            text = "Academias Parceiras & Premium",
                            style = MaterialTheme.typography.titleSmall
                        )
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
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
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
                        title = "O feed está esperando sua história",
                        subtitle = state.message,
                        actionLabel = "Compartilhar história",
                        onAction = onOpenCreatePost
                    )
                }
            }

            is UiState.Success -> {
                items(state.data, key = { it.id }) { post ->
                    FeedStoryCard(
                        post = post,
                        isLiked = uiState.likedPostIds.contains(post.id),
                        gifts = uiState.gifts,
                        comments = uiState.postComments[post.id].orEmpty(),
                        onToggleReaction = { onToggleReaction(post.id) },
                        onExpandComments = { onLoadComments(post.id) },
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
    isLiked: Boolean,
    gifts: List<DigitalGift>,
    comments: List<PostComment>,
    onToggleReaction: () -> Unit,
    onExpandComments: () -> Unit,
    onSendComment: (String) -> Unit,
    onCtaClick: () -> Unit,
    onGiftClick: (DigitalGift?) -> Unit
) {
    val accents = LocalAnjoFitColors.current
    var expandedStory by remember { mutableStateOf(false) }
    var showComments by remember { mutableStateOf(false) }
    var commentDraft by remember { mutableStateOf("") }

    val authorName = post.profiles?.fullName ?: "Membro AnjoFit"
    val isAuthorAngel = post.profiles?.activeRole == "anjo"
    val defaultGifts = if (gifts.isNotEmpty()) gifts else listOf(
        DigitalGift(slug = "buque_flores", name = "Flores", priceCents = 3000, iconKey = "bouquet"),
        DigitalGift(slug = "coracao_dourado", name = "Coração", priceCents = 2500, iconKey = "golden_heart"),
        DigitalGift(slug = "mensagem_forca", name = "Presentes", priceCents = 2000, iconKey = "strength_note")
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = spring()),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, accents.cardBorder),
        tonalElevation = 1.dp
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
                        label = "Destaque",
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
                AsyncImage(
                    model = post.imageUrl,
                    contentDescription = post.title.ifBlank { "Foto da história de $authorName" },
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10f)
                        .clip(RoundedCornerShape(18.dp))
                )
            }

            if (post.title.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = post.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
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
            if (post.story.length > 130) {
                TextButton(
                    onClick = { expandedStory = !expandedStory },
                    contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("post_expand_button_${post.id}")
                ) {
                    Text(if (expandedStory) "Ver menos" else "Ler história completa")
                }
            }

            Spacer(Modifier.height(6.dp))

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
                            showComments = !showComments
                            if (showComments) onExpandComments()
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

            // Expandable inline comments
            AnimatedVisibility(visible = showComments) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = accents.cardBorder)
                    comments.take(4).forEach { c ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = c.profiles?.fullName ?: "Apoiador",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(text = c.body, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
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
                                }
                            },
                            modifier = Modifier.testTag("post_send_comment_button_${post.id}")
                        ) {
                            Icon(Icons.Rounded.Send, contentDescription = "Enviar comentário", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Custom CTA button defined by post author
            val isGoldCta = post.ctaStyle == "gold"
            Button(
                onClick = onCtaClick,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isGoldCta) accents.gold else MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("post_cta_button_${post.id}")
            ) {
                Text(
                    text = post.ctaLabel.ifBlank { "Quero ir com você!" },
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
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
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, accents.cardBorder),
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
