package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.GalleryPhoto
import com.example.ui.AnjoFitUiState
import com.example.ui.components.AvatarRing
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.components.VerifiedBadge
import com.example.ui.theme.LocalAnjoFitColors
import com.example.util.AnjoFitFormatters

private val REQUESTER_TABS = listOf("Minha História", "Parede dos Anjos", "Galeria", "Mensagens", "Ajuda Recebida")
private val ANGEL_TABS = listOf("Visão Geral", "Pessoas que Ajudei", "Fotos", "Conquistas", "Mensagens")

@Composable
fun ProfileScreen(
    uiState: AnjoFitUiState,
    onSwitchRole: (String) -> Unit,
    onOpenCustomize: () -> Unit,
    onOpenPremium: () -> Unit,
    onOpenGifts: () -> Unit,
    onToggleTheme: (Boolean) -> Unit,
    onToggleHighlightMessage: (String, Boolean) -> Unit,
    onLoginClick: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalAnjoFitColors.current
    val isAngel = uiState.activeRole == "anjo"
    val tabs = if (isAngel) ANGEL_TABS else REQUESTER_TABS
    var selectedTab by remember(isAngel) { mutableIntStateOf(0) }
    var fullscreenPhoto by remember { mutableStateOf<GalleryPhoto?>(null) }
    val profile = uiState.currentProfile

    val displayName = profile?.fullName ?: uiState.session?.email?.substringBefore("@") ?: "Visitante AnjoFit"
    val displayCity = if (profile != null) "${profile.city}, ${profile.state}" else uiState.selectedCity
    val ringColor = if (isAngel) accents.gold else accents.rose

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Role Switcher Pill (Solicitante <-> Anjo)
        item {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, accents.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    RoleSwitchOption(
                        label = "Solicitante",
                        selected = !isAngel,
                        selectedColor = accents.rose,
                        onClick = { onSwitchRole("solicitante") },
                        modifier = Modifier.weight(1f).testTag("switch_role_requester")
                    )
                    RoleSwitchOption(
                        label = "Anjo / Ajudador",
                        selected = isAngel,
                        selectedColor = accents.gold,
                        onClick = { onSwitchRole("anjo") },
                        modifier = Modifier.weight(1f).testTag("switch_role_angel")
                    )
                }
            }
        }

        // Profile Hero Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, accents.cardBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AvatarRing(
                            imageUrl = profile?.avatarUrl,
                            fallbackInitial = displayName,
                            ringColor = ringColor,
                            size = 76.dp
                        )
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(displayName, style = MaterialTheme.typography.headlineSmall)
                                if (profile?.isVerified == true) {
                                    Spacer(Modifier.width(6.dp))
                                    VerifiedBadge(isAngel = isAngel)
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isAngel) Icons.Rounded.Favorite else Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = if (isAngel) accents.gold else accents.rose,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (isAngel) "Helper / Anjo · $displayCity" else displayCity,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (uiState.isPremiumActive) {
                                Spacer(Modifier.height(6.dp))
                                StatusPill("★ AnjoFit Premium", accents.goldContainer, accents.onGoldContainer)
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = profile?.bio?.takeIf { it.isNotBlank() }
                            ?: if (isAngel) "Ajudo com o que posso, quando posso. Cada passo importa!"
                            else "Compartilhando minha história e construindo constância na academia.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (isAngel) {
                        Spacer(Modifier.height(14.dp))
                        HorizontalDivider(color = accents.cardBorder)
                        Spacer(Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Pessoas ajudadas", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${profile?.peopleHelpedCount ?: 0}", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                                Text("Vidas impactadas", style = MaterialTheme.typography.labelSmall, color = accents.gold)
                            }
                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Avaliação", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(String.format("%.1f", profile?.ratingAvg ?: 0.0), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = accents.gold, modifier = Modifier.size(22.dp))
                                }
                                Text("${profile?.ratingCount ?: 0} avaliações", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onOpenCustomize,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("open_customize_profile_button")
                        ) {
                            Icon(Icons.Rounded.Palette, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Personalizar")
                        }
                        Button(
                            onClick = onOpenPremium,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("profile_open_premium_button")
                        ) {
                            Icon(Icons.Rounded.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Premium")
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (uiState.darkTheme) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Modo Escuro", style = MaterialTheme.typography.bodyMedium)
                        }
                        Switch(
                            checked = uiState.darkTheme,
                            onCheckedChange = onToggleTheme,
                            modifier = Modifier.testTag("profile_dark_theme_switch")
                        )
                    }

                    if (uiState.session == null) {
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = onLoginClick,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("profile_login_button")
                        ) { Text("Entrar / Criar conta Supabase") }
                    } else {
                        Spacer(Modifier.height(4.dp))
                        OutlinedButton(
                            onClick = onLogoutClick,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("profile_logout_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Sair da conta")
                        }
                    }
                }
            }
        }

        // Dynamic Tabs
        item {
            ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 0.dp, containerColor = MaterialTheme.colorScheme.background) {
                tabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(title, maxLines = 1) },
                        modifier = Modifier.testTag("profile_tab_$idx")
                    )
                }
            }
        }

        if (!isAngel) {
            when (selectedTab) {
                0 -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, accents.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Minha História", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                }
                                Text(
                                    text = profile?.storyText?.takeIf { it.isNotBlank() }
                                        ?: "Compartilhe sua jornada aqui. Pedir ajuda não é fraqueza, é coragem — cada história inspira outra pessoa a não desistir.",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = accents.roseContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "“${profile?.storyQuote?.takeIf { it.isNotBlank() } ?: "Pedir ajuda não é fraqueza, é coragem."}”",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontStyle = FontStyle.Italic,
                                        color = accents.onRoseContainer,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Enhanced Mensagens em Destaque
                    item {
                        val highlighted = uiState.highlightedMessages.filter { it.isHighlighted }
                        val listToShow = highlighted.ifEmpty { uiState.highlightedMessages.take(3) }
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, accents.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Mensagens em Destaque", style = MaterialTheme.typography.titleMedium)
                                    StatusPill("${highlighted.size} fixadas", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary)
                                }
                                if (listToShow.isEmpty()) {
                                    Text(
                                        text = "Quando alguém deixar palavras de carinho na sua história, você poderá escolher quais ficam fixadas aqui.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    listToShow.forEach { msg ->
                                        Surface(
                                            shape = RoundedCornerShape(18.dp),
                                            color = if (msg.isHighlighted) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                            else MaterialTheme.colorScheme.surfaceContainerLow,
                                            border = BorderStroke(
                                                1.dp,
                                                if (msg.isHighlighted) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f) else accents.cardBorder
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.Top
                                            ) {
                                                AvatarRing(
                                                    imageUrl = msg.profiles?.avatarUrl,
                                                    fallbackInitial = msg.profiles?.fullName ?: "A",
                                                    ringColor = if (msg.isHighlighted) MaterialTheme.colorScheme.primary else accents.gold,
                                                    size = 40.dp
                                                )
                                                Spacer(Modifier.width(10.dp))
                                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        Text(msg.profiles?.fullName ?: "Anjo", style = MaterialTheme.typography.titleSmall)
                                                        if (msg.isHighlighted) {
                                                            StatusPill("Destaque", MaterialTheme.colorScheme.primary, Color.White)
                                                        }
                                                    }
                                                    Text(text = msg.body, style = MaterialTheme.typography.bodySmall)
                                                    Text(
                                                        text = AnjoFitFormatters.friendlyDate(msg.createdAt),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                IconButton(onClick = { onToggleHighlightMessage(msg.id, !msg.isHighlighted) }) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.PushPin,
                                                        contentDescription = if (msg.isHighlighted) "Remover destaque" else "Destacar mensagem",
                                                        tint = if (msg.isHighlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Emotional Parede dos Anjos preview right inside Minha História
                    item {
                        EmotionalAngelWallSection(testimonials = uiState.testimonials)
                    }

                    // Ajuda Recebida Summary
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth().clickable { onOpenGifts() }
                        ) {
                            Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.VolunteerActivism, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("AJUDA RECEBIDA", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = AnjoFitFormatters.currencyFromCents(profile?.totalReceivedCents ?: 0),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text("Presentes →", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }

                1 -> {
                    item {
                        EmotionalAngelWallSection(testimonials = uiState.testimonials, expanded = true)
                    }
                }

                2 -> {
                    item {
                        GalleryGridSection(
                            photos = uiState.gallery,
                            onPhotoClick = { fullscreenPhoto = it }
                        )
                    }
                }

                3 -> {
                    item {
                        Text(
                            text = "${uiState.highlightedMessages.size} mensagens recebidas. Use Personalizar Perfil para escolher quais aparecem em destaque.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                4 -> {
                    item {
                        Text(
                            text = "Total recebido: ${AnjoFitFormatters.currencyFromCents(profile?.totalReceivedCents ?: 0)} (${uiState.myDonations.size} registros).",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        } else {
            // ANGEL MODE TABS
            when (selectedTab) {
                0 -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, accents.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Groups, contentDescription = null, tint = accents.gold)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Resumo de Impacto", style = MaterialTheme.typography.titleMedium)
                                }
                                Text(
                                    text = "Como Anjo, você acompanha treinos, inspira pessoas e fortalece a corrente do bem na sua cidade.",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Button(
                                    onClick = onOpenGifts,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) { Text("Enviar presente ou doação via Pix") }
                            }
                        }
                    }
                }

                1 -> {
                    if (uiState.testimonials.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "Sua primeira história de impacto vem aí",
                                subtitle = "Acompanhe alguém em um treino experimental e veja as mensagens de gratidão brilharem aqui."
                            )
                        }
                    } else {
                        items(uiState.testimonials) { item ->
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                border = BorderStroke(1.dp, accents.cardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        Text(item.requesterName, style = MaterialTheme.typography.titleSmall)
                                        StatusPill(item.tag, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary)
                                    }
                                    Text("${item.gymName} · ${AnjoFitFormatters.friendlyDate(item.createdAt)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("“${item.message}”", style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }

                2 -> {
                    item {
                        GalleryGridSection(
                            photos = uiState.gallery,
                            onPhotoClick = { fullscreenPhoto = it }
                        )
                    }
                }

                3 -> {
                    val unlockedIds = uiState.userAchievements.map { it.achievementId }.toSet()
                    items(uiState.achievements) { ach ->
                        val unlocked = unlockedIds.contains(ach.id)
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (unlocked) accents.goldContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (unlocked) Icons.Rounded.WorkspacePremium else Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = if (unlocked) accents.gold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ach.title, style = MaterialTheme.typography.titleSmall)
                                    Text(ach.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (unlocked) Icon(Icons.Rounded.CheckCircle, contentDescription = "Desbloqueada", tint = accents.success)
                            }
                        }
                    }
                }

                4 -> {
                    item {
                        Text("${uiState.highlightedMessages.size} mensagens recebidas.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }

    // Fullscreen Photo Lightbox
    val viewing = fullscreenPhoto
    if (viewing != null) {
        Dialog(
            onDismissRequest = { fullscreenPhoto = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0A0812))
                    .clickable { fullscreenPhoto = null }
            ) {
                AsyncImage(
                    model = viewing.imageUrl,
                    contentDescription = viewing.caption,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize().padding(16.dp)
                )
                IconButton(
                    onClick = { fullscreenPhoto = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(20.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Fechar foto", tint = Color.White)
                }
                if (viewing.caption.isNotBlank()) {
                    Text(
                        text = viewing.caption,
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(Color(0xFF0A0812).copy(alpha = 0.72f))
                            .padding(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmotionalAngelWallSection(
    testimonials: List<com.example.data.HelpTestimonial>,
    expanded: Boolean = false
) {
    val accents = LocalAnjoFitColors.current
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, accents.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Favorite, contentDescription = null, tint = accents.gold, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Parede dos Anjos", style = MaterialTheme.typography.titleMedium)
                }
                StatusPill("Acolhimento", accents.goldContainer, accents.onGoldContainer)
            }

            if (testimonials.isEmpty()) {
                EmptyStateCard(
                    title = "Um lugar especial espera seus Anjos",
                    subtitle = "Cada pessoa que estender a mão e treinar ao seu lado deixará uma marca de gratidão aqui."
                )
            } else if (expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    testimonials.forEach { t -> AngelWallCard(t, Modifier.fillMaxWidth()) }
                }
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(testimonials) { t -> AngelWallCard(t, Modifier.width(196.dp)) }
                }
            }
        }
    }
}

@Composable
private fun AngelWallCard(item: com.example.data.HelpTestimonial, modifier: Modifier = Modifier) {
    val accents = LocalAnjoFitColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, accents.gold.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(accents.goldContainer.copy(alpha = 0.4f), Color.Transparent)
                    )
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AvatarRing(item.photoUrl, item.requesterName, accents.gold, size = 46.dp)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.requesterName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(item.gymName, style = MaterialTheme.typography.labelSmall, color = accents.onGoldContainer, maxLines = 1)
                }
            }
            Text(
                text = "“${item.message}”",
                style = MaterialTheme.typography.bodySmall,
                fontStyle = FontStyle.Italic,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            StatusPill(item.tag, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun GalleryGridSection(
    photos: List<GalleryPhoto>,
    onPhotoClick: (GalleryPhoto) -> Unit
) {
    if (photos.isEmpty()) {
        EmptyStateCard(
            title = "Memórias de treino juntos",
            subtitle = "Em breve sua galeria vai reunir sorrisos, conquistas e momentos especiais vividos na academia."
        )
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        photos.chunked(2).forEach { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { photo ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onPhotoClick(photo) }
                    ) {
                        AsyncImage(
                            model = photo.imageUrl,
                            contentDescription = photo.caption,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (photo.caption.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .fillMaxWidth()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color(0xFF0A0812).copy(alpha = 0.78f))
                                        )
                                    )
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = photo.caption,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun RoleSwitchOption(
    label: String,
    selected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(44.dp).clickable { onClick() },
        shape = RoundedCornerShape(50),
        color = if (selected) selectedColor else Color.Transparent
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}
