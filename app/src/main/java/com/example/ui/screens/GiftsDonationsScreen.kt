package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.DigitalGift
import com.example.data.Institution
import com.example.ui.AnjoFitUiState
import com.example.util.AnjoFitFormatters

private val DarkCanvas = Color(0xFF0E0C16)
private val DarkCard = Color(0xFF181525)
private val DarkBorder = Color(0xFF2D2742)
private val GoldWarm = Color(0xFFE5BE5C)
private val LavenderGlow = Color(0xFFA78BFA)

@Composable
fun GiftsDonationsScreen(
    uiState: AnjoFitUiState,
    recipientId: String?,
    onBack: () -> Unit,
    onCreatePix: (giftId: String?, recipientId: String?, institutionId: String?, customAmountCents: Int?, message: String) -> Unit,
    onDismissPixResult: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val context = LocalContext.current

    val catalogGifts = uiState.gifts.ifEmpty {
        listOf(
            DigitalGift("buque_flores", "buque_flores", "Buquê de Flores", "Um gesto de carinho e esperança.", 3000, 10, "bouquet"),
            DigitalGift("coracao_dourado", "coracao_dourado", "Coração Dourado", "Simboliza apoio, força e luz.", 2500, 10, "golden_heart"),
            DigitalGift("mensagem_forca", "mensagem_forca", "Mensagem de Força", "Palavras que encorajam e transformam.", 2000, 10, "strength_note")
        )
    }
    val catalogInstitutions = uiState.institutions.ifEmpty {
        listOf(Institution("casa_esperanca", "Casa de Esperança", "Apoia crianças e famílias em situação de vulnerabilidade.", "São Paulo, SP"))
    }
    var selectedInstitution by remember(catalogInstitutions) { mutableStateOf(catalogInstitutions.firstOrNull()) }
    var showCustomAmountDialog by remember { mutableStateOf(false) }
    var customAmountText by remember { mutableStateOf("25") }
    var donationNote by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkCanvas)
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("gifts_back_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar", tint = Color.White)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("AnjoFit", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.ExtraBold)
                Text("Seu gesto, a força de alguém", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.65f))
            }
            IconButton(onClick = {}) {
                Icon(Icons.Rounded.FavoriteBorder, contentDescription = "Apoio", tint = GoldWarm)
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "✨ PRESENTES DIGITAIS & DOAÇÕES",
                        style = MaterialTheme.typography.labelSmall,
                        color = LavenderGlow,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Envie apoio,\nmude uma vida.",
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White
                    )
                    Text(
                        text = "Escolha um presente digital ou doe qualquer valor via Mercado Pago Pix. Sua generosidade faz a diferença.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.75f)
                    )
                }
            }

            item {
                Text("Presentes digitais", style = MaterialTheme.typography.titleMedium, color = Color.White)
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(catalogGifts) { gift ->
                        GiftDarkCard(
                            gift = gift,
                            onClick = {
                                val realId = gift.id.takeIf { it.length > 20 }
                                onCreatePix(realId, recipientId, selectedInstitution?.id?.takeIf { it.length > 20 }, gift.priceCents, "Presente: ${gift.name}")
                            }
                        )
                    }
                }
            }

            // Free Amount Gradient CTA Button ("Doar valor livre")
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showCustomAmountDialog = true }
                        .testTag("donate_free_amount_button"),
                    shape = RoundedCornerShape(22.dp),
                    color = Color.Transparent
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF9333EA), Color(0xFFB794F4), GoldWarm)
                                )
                            )
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(GoldWarm),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.FavoriteBorder, contentDescription = null, tint = Color(0xFF2B1D00))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Doar valor livre (Pix)", style = MaterialTheme.typography.titleMedium, color = Color(0xFF151221), fontWeight = FontWeight.ExtraBold)
                            Text("Você escolhe quanto deseja doar", style = MaterialTheme.typography.bodySmall, color = Color(0xFF1E1B2E).copy(alpha = 0.85f))
                        }
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = Color(0xFF1E1B2E))
                    }
                }
            }

            // Institution Selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Escolha a instituição", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text("Sua doação será direcionada com transparência.", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.65f))
                    catalogInstitutions.forEach { inst ->
                        val selected = selectedInstitution?.id == inst.id
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = DarkCard,
                            border = BorderStroke(1.dp, if (selected) GoldWarm else DarkBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedInstitution = inst }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(LavenderGlow.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Favorite, contentDescription = null, tint = LavenderGlow)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(inst.name, style = MaterialTheme.typography.titleSmall, color = Color.White)
                                    Text(inst.description, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = LavenderGlow, modifier = Modifier.size(13.dp))
                                        Spacer(Modifier.width(3.dp))
                                        Text(inst.city, style = MaterialTheme.typography.labelSmall, color = LavenderGlow)
                                    }
                                }
                                if (selected) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Selecionada", tint = GoldWarm)
                                }
                            }
                        }
                    }
                }
            }

            if (uiState.isSubmitting) {
                item {
                    Box(Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = GoldWarm)
                    }
                }
            }
            if (!uiState.pixError.isNullOrBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF450A0A),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = uiState.pixError,
                            color = Color(0xFFFECACA),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            // Trust Footer
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    TrustBadge(Icons.Rounded.Shield, "100% Seguro", "Mercado Pago Pix")
                    TrustBadge(Icons.Rounded.FavoriteBorder, "Transparente", "Diferença real")
                    TrustBadge(Icons.Rounded.AutoAwesome, "Impacto direto", "Mais esperança")
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "💜 Cada gesto seu é um anjo na vida de alguém. ♡",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showCustomAmountDialog) {
        AlertDialog(
            onDismissRequest = { showCustomAmountDialog = false },
            title = { Text("Doar valor livre via Pix") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = customAmountText,
                        onValueChange = { customAmountText = it.filter { ch -> ch.isDigit() || ch == ',' || ch == '.' } },
                        label = { Text("Valor (R$)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = donationNote,
                        onValueChange = { donationNote = it },
                        label = { Text("Mensagem de carinho (opcional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val value = customAmountText.replace(",", ".").toDoubleOrNull() ?: 0.0
                    val cents = (value * 100).toInt().coerceAtLeast(100)
                    onCreatePix(null, recipientId, selectedInstitution?.id?.takeIf { it.length > 20 }, cents, donationNote)
                    showCustomAmountDialog = false
                }) {
                    Text("Gerar Pix")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomAmountDialog = false }) { Text("Cancelar") }
            }
        )
    }

    // Pix Result Modal (Real QR Code + Copia e Cola)
    val pix = uiState.pixResult
    if (pix != null) {
        val qrBitmap = remember(pix.qrCodeBase64, pix.qrCode) {
            AnjoFitFormatters.decodeBase64Image(pix.qrCodeBase64)
                ?: pix.qrCode?.let { AnjoFitFormatters.generateQrBitmap(it, 480) }
        }
        AlertDialog(
            onDismissRequest = onDismissPixResult,
            title = { Text("Pague com Mercado Pago Pix") },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = AnjoFitFormatters.currencyFromCents(pix.amountCents),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (qrBitmap != null) {
                        Image(
                            bitmap = qrBitmap,
                            contentDescription = "QR Code Pix Mercado Pago",
                            modifier = Modifier
                                .size(200.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White)
                                .padding(8.dp)
                        )
                    }
                    if (!pix.qrCode.isNullOrBlank()) {
                        Button(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("Pix Copia e Cola", pix.qrCode))
                                Toast.makeText(context, "Código Pix copiado!", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Copiar código Pix")
                        }
                    }
                    Text(
                        text = "Assim que o pagamento for confirmado pelo banco, o webhook do Mercado Pago atualiza automaticamente seu recibo.",
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = onDismissPixResult) { Text("Concluir") }
            }
        )
    }
}

@Composable
private fun GiftDarkCard(gift: DigitalGift, onClick: () -> Unit) {
    val drawableRes = when (gift.iconKey) {
        "bouquet" -> R.drawable.img_gift_bouquet
        "golden_heart" -> R.drawable.img_gift_golden_heart
        else -> null
    }
    val previewPainter = if (LocalInspectionMode.current && drawableRes != null) painterResource(drawableRes) else null

    Surface(
        modifier = Modifier
            .width(156.dp)
            .clickable { onClick() }
            .testTag("gift_card_${gift.slug}"),
        shape = RoundedCornerShape(20.dp),
        color = DarkCard,
        border = BorderStroke(1.dp, DarkBorder)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF221D35)),
                contentAlignment = Alignment.Center
            ) {
                if (drawableRes != null) {
                    AsyncImage(
                        model = drawableRes,
                        contentDescription = gift.name,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF6EFE0),
                        modifier = Modifier.fillMaxSize(0.86f)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Rounded.Favorite, contentDescription = null, tint = GoldWarm, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Mensagem\nde Força",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF1E1B2E),
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            Text(gift.name, style = MaterialTheme.typography.titleSmall, color = Color.White, maxLines = 1)
            Text(
                gift.description,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.65f),
                maxLines = 2
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = GoldWarm,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = AnjoFitFormatters.currencyFromCents(gift.priceCents),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF2B1D00),
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = LavenderGlow.copy(alpha = 0.16f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "${gift.recipientSharePct}% vai para a pessoa",
                    style = MaterialTheme.typography.labelSmall,
                    color = LavenderGlow,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun TrustBadge(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = GoldWarm, modifier = Modifier.size(20.dp))
        Text(title, style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.6f))
    }
}
