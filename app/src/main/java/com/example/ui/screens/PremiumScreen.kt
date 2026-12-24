package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.PartnerGym
import com.example.data.UiState
import com.example.ui.AnjoFitUiState
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalAnjoFitColors
import com.example.util.AnjoFitFormatters

@Composable
fun PremiumScreen(
    uiState: AnjoFitUiState,
    onBack: () -> Unit,
    onSubscribe: () -> Unit,
    onGeneratePass: (String) -> Unit,
    onDismissPass: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val accents = LocalAnjoFitColors.current
    val context = LocalContext.current
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_premium_hero) else null
    val plan = uiState.plans.firstOrNull()
    val billingMonth = AnjoFitFormatters.currentBillingMonth()
    val gyms: List<PartnerGym> = (uiState.gymsState as? UiState.Success)?.data.orEmpty()
    val usedGymIds = uiState.myRedemptions.filter { it.status == "redeemed" }.map { it.gymId }.toSet()

    // Launch Mercado Pago checkout link if returned by Edge Function
    val initPoint = uiState.subscriptionResult?.initPoint
    LaunchedEffect(initPoint) {
        if (!initPoint.isNullOrBlank() && initPoint.startsWith("https://")) {
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(initPoint)))
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("premium_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar")
            }
            Text("AnjoFit Premium", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            if (uiState.isPremiumActive) {
                StatusPill("Ativo", accents.successContainer, accents.onSuccessContainer, Modifier.padding(end = 12.dp))
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF181525),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)) {
                        AsyncImage(
                            model = R.drawable.img_premium_hero,
                            contentDescription = "AnjoFit Premium",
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
                                        listOf(Color(0xFF0E0C16).copy(alpha = 0.2f), Color(0xFF0E0C16).copy(alpha = 0.92f))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier.align(Alignment.BottomStart).padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = accents.gold)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = plan?.name ?: "AnjoFit Premium",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White
                                )
                            }
                            Text(
                                text = "${AnjoFitFormatters.currencyFromCents(plan?.priceCents ?: 990)} / mês · Renovação automática Mercado Pago",
                                style = MaterialTheme.typography.bodyMedium,
                                color = accents.gold
                            )
                        }
                    }
                }
            }

            // Benefits
            item {
                val benefits = plan?.benefits?.takeIf { it.isNotEmpty() } ?: listOf(
                    "1 aula gratuita por mês em cada academia parceira cadastrada",
                    "Bilhete Digital com QR Code validado na recepção da academia",
                    "Renovação automática mensal enquanto a assinatura estiver ativa",
                    "Notificações prioritárias quando novas academias entram ou saem"
                )
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, accents.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Benefícios do Plano", style = MaterialTheme.typography.titleMedium)
                        benefits.forEach { b ->
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = accents.success, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(b, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        if (!uiState.isPremiumActive) {
                            Spacer(Modifier.height(6.dp))
                            Button(
                                onClick = onSubscribe,
                                enabled = !uiState.isSubmitting,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("subscribe_premium_button")
                            ) {
                                if (uiState.isSubmitting) {
                                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                                } else {
                                    Text("Assinar por ${AnjoFitFormatters.currencyFromCents(plan?.priceCents ?: 990)}/mês")
                                }
                            }
                        }
                    }
                }
            }

            // Monthly Quota Explanation
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Seus Bilhetes Digitais", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Ciclo atual: $billingMonth · 1 uso por academia",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (!uiState.passError.isNullOrBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = uiState.passError,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            items(gyms.filter { it.isActive }) { gym ->
                val used = usedGymIds.contains(gym.id)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, accents.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(gym.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${gym.neighborhood} · ${if (used) "Já utilizado em $billingMonth" else "Disponível este mês"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (used) accents.success else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = { onGeneratePass(gym.id) },
                            enabled = !used && !uiState.isSubmitting,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.height(44.dp)
                        ) {
                            Icon(Icons.Rounded.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (used) "Usado" else "QR Code")
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(40.dp)) }
        }
    }

    // Digital QR Code Pass Modal
    val pass = uiState.generatedPass
    if (pass != null) {
        val qrBitmap = remember(pass.qrPayload) {
            AnjoFitFormatters.generateQrBitmap(pass.qrPayload, 520)
        }
        AlertDialog(
            onDismissRequest = onDismissPass,
            title = { Text("Bilhete Digital — ${pass.gymName}") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Apresente este QR Code na recepção da academia para liberar sua aula gratuita do mês ${pass.billingMonth}.",
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                    if (qrBitmap != null) {
                        Image(
                            bitmap = qrBitmap,
                            contentDescription = "QR Code do Bilhete Digital",
                            modifier = Modifier
                                .size(220.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White)
                                .padding(10.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = pass.shortCode,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                        )
                    }
                    Text(
                        text = "Válido até: ${AnjoFitFormatters.friendlyDate(pass.expiresAt)}\nUso único · Não pode ser reutilizado nesta academia no mesmo mês.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = onDismissPass) { Text("Fechar") }
            }
        )
    }
}
