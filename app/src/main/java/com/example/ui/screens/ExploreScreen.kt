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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.PartnerGym
import com.example.data.Profile
import com.example.data.UiState
import com.example.ui.AnjoFitUiState
import com.example.ui.components.AvatarRing
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorRetryCard
import com.example.ui.components.StatusPill
import com.example.ui.components.VerifiedBadge
import com.example.ui.theme.LocalAnjoFitColors

@Composable
fun ExploreScreen(
    uiState: AnjoFitUiState,
    onOpenPremium: () -> Unit,
    onOpenValidator: () -> Unit,
    onSelectGymForPass: (PartnerGym) -> Unit,
    onRetryGyms: () -> Unit,
    onRetryRanking: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalAnjoFitColors.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_premium_hero) else null

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Olá,",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Vamos treinar hoje?",
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
                StatusPill(
                    label = "📍 ${uiState.selectedCity.substringBefore(",")}",
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // AnjoFit Premium Hero Banner (R$ 9,90/mês)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenPremium() }
                    .testTag("explore_premium_banner"),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF181525)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                ) {
                    AsyncImage(
                        model = R.drawable.img_premium_hero,
                        contentDescription = "Banner AnjoFit Premium",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0xFF0E0C16).copy(alpha = 0.25f),
                                        Color(0xFF0E0C16).copy(alpha = 0.92f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatusPill(
                            label = if (uiState.isPremiumActive) "★ Premium Ativo" else "★ R$ 9,90 / mês",
                            containerColor = accents.gold,
                            contentColor = Color(0xFF2B1D00)
                        )
                        Text(
                            text = "AnjoFit Premium",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White
                        )
                        Text(
                            text = "1 aula grátis por mês em cada academia parceira com Bilhete Digital QR Code.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                        Spacer(Modifier.height(4.dp))
                        Button(
                            onClick = onOpenPremium,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(if (uiState.isPremiumActive) "Gerar Bilhete QR Code" else "Conhecer Premium")
                        }
                    }
                }
            }
        }

        // Staff QR Validator quick card
        item {
            OutlinedButton(
                onClick = onOpenValidator,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("open_qr_validator_button")
            ) {
                Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Modo Recepção: Validar QR Code de Academia")
            }
        }

        // Tabs: Academias Parceiras / Ranking de Anjos
        item {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.background
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Academias Parceiras") },
                    icon = { Icon(Icons.Rounded.FitnessCenter, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("explore_tab_gyms")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Ranking de Anjos") },
                    icon = { Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("explore_tab_ranking")
                )
            }
        }

        if (selectedTab == 0) {
            when (val gymsState = uiState.gymsState) {
                is UiState.Loading -> {
                    item {
                        Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                }

                is UiState.Error -> {
                    item {
                        ErrorRetryCard(
                            message = gymsState.message,
                            isConfigMissing = gymsState.isConfigMissing,
                            onRetry = onRetryGyms
                        )
                    }
                }

                is UiState.Empty -> {
                    item {
                        EmptyStateCard(
                            title = "Sem academias nesta cidade",
                            subtitle = gymsState.message
                        )
                    }
                }

                is UiState.Success -> {
                    val usedGymIds = uiState.myRedemptions.filter { it.status == "redeemed" }.map { it.gymId }.toSet()
                    itemsIndexed(gymsState.data.chunked(2)) { _, pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { gym ->
                                PartnerGymCard(
                                    gym = gym,
                                    usedThisMonth = usedGymIds.contains(gym.id),
                                    onClick = { onSelectGymForPass(gym) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        } else {
            when (val rankState = uiState.rankingState) {
                is UiState.Loading -> {
                    item {
                        Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                }

                is UiState.Error -> {
                    item {
                        ErrorRetryCard(
                            message = rankState.message,
                            isConfigMissing = rankState.isConfigMissing,
                            onRetry = onRetryRanking
                        )
                    }
                }

                is UiState.Empty -> {
                    item {
                        EmptyStateCard(
                            title = "Ranking em formação",
                            subtitle = rankState.message
                        )
                    }
                }

                is UiState.Success -> {
                    itemsIndexed(rankState.data) { index, angel ->
                        AngelRankRow(rank = index + 1, angel = angel)
                    }
                }
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
private fun PartnerGymCard(
    gym: PartnerGym,
    usedThisMonth: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalAnjoFitColors.current
    Surface(
        modifier = modifier
            .clickable { onClick() }
            .testTag("gym_card_${gym.id}"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, accents.cardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FitnessCenter,
                        contentDescription = gym.name,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                if (gym.isActive && gym.hasFreeTrial) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (usedThisMonth) accents.successContainer else accents.goldContainer
                    ) {
                        Icon(
                            imageVector = if (usedThisMonth) Icons.Rounded.CheckCircle else Icons.Rounded.CardGiftcard,
                            contentDescription = if (usedThisMonth) "Utilizado este mês" else "Aula grátis disponível",
                            tint = if (usedThisMonth) accents.onSuccessContainer else accents.onGoldContainer,
                            modifier = Modifier.padding(6.dp).size(16.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = gym.name,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Star, contentDescription = null, tint = accents.gold, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(3.dp))
                Text(
                    text = "${gym.ratingAvg} (${gym.reviewCount})",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(2.dp))
                Text(
                    text = gym.neighborhood,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = when {
                    !gym.isActive -> MaterialTheme.colorScheme.errorContainer
                    usedThisMonth -> accents.successContainer
                    else -> MaterialTheme.colorScheme.primaryContainer
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = when {
                        !gym.isActive -> "Saiu da rede"
                        usedThisMonth -> "Usado este mês"
                        else -> "1 aula grátis/mês"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        !gym.isActive -> MaterialTheme.colorScheme.onErrorContainer
                        usedThisMonth -> accents.onSuccessContainer
                        else -> MaterialTheme.colorScheme.primary
                    },
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun AngelRankRow(rank: Int, angel: Profile) {
    val accents = LocalAnjoFitColors.current
    val badgeColor = when (rank) {
        1 -> accents.gold
        2 -> Color(0xFF9CA3AF)
        3 -> Color(0xFFB45309)
        else -> MaterialTheme.colorScheme.primaryContainer
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, accents.cardBorder)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(badgeColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "#$rank",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (rank <= 3) Color.White else MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(12.dp))
            AvatarRing(
                imageUrl = angel.avatarUrl,
                fallbackInitial = angel.fullName,
                ringColor = if (rank == 1) accents.gold else MaterialTheme.colorScheme.primary,
                size = 44.dp
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(angel.fullName, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                    if (angel.isVerified) {
                        Spacer(Modifier.width(4.dp))
                        VerifiedBadge(isAngel = true)
                    }
                }
                Text(
                    text = "${angel.peopleHelpedCount} pessoas ajudadas · ${angel.city}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Star, contentDescription = null, tint = accents.gold, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(3.dp))
                Text(
                    text = String.format("%.1f", angel.ratingAvg),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
