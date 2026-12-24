package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.AnjoFitUiState
import com.example.ui.theme.AngelGold
import com.example.ui.theme.EmotionalRose
import com.example.ui.theme.LocalAnjoFitColors
import com.example.ui.theme.VioletPrimary

private data class LayoutOption(val id: String, val label: String, val subtitle: String, val colors: List<Color>)

private val LAYOUT_OPTIONS = listOf(
    LayoutOption("classic", "Layout Clássico", "Supere seus limites", listOf(Color(0xFF6D28D9), Color(0xFFA78BFA))),
    LayoutOption("emotional", "Layout Emocional", "Sua jornada é única", listOf(Color(0xFFEC4899), Color(0xFFF9A8D4))),
    LayoutOption("angel", "Layout Anjo", "Inspirar & cuidar", listOf(Color(0xFFC9931B), Color(0xFFFDE68A))),
    LayoutOption("minimalist", "Layout Minimalista", "Limpo e sereno", listOf(Color(0xFFE5E7EB), Color(0xFFF9FAFB)))
)

private val ALL_SECTIONS = listOf(
    "sobre_mim" to "Sobre Mim",
    "depoimentos" to "Depoimentos",
    "formacoes" to "Formações",
    "especialidades" to "Especialidades",
    "servicos" to "Serviços",
    "contato" to "Contato"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomizeProfileScreen(
    uiState: AnjoFitUiState,
    onBack: () -> Unit,
    onToggleHighlightMessage: (String, Boolean) -> Unit,
    onSave: (
        layout: String,
        color: String,
        featuredSections: List<String>,
        avatarUri: Uri?,
        coverUri: Uri?
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val accents = LocalAnjoFitColors.current
    val current = uiState.currentProfile

    var selectedLayout by remember { mutableStateOf(current?.themeLayout ?: "classic") }
    var selectedColor by remember { mutableStateOf(current?.themeColor ?: "purple") }
    var selectedSections by remember {
        mutableStateOf(current?.featuredSections?.toSet() ?: setOf("sobre_mim", "especialidades", "servicos", "formacoes"))
    }
    var avatarUri by remember { mutableStateOf<Uri?>(null) }
    var coverUri by remember { mutableStateOf<Uri?>(null) }

    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { avatarUri = it }
    val coverPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { coverUri = it }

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
            IconButton(onClick = onBack, modifier = Modifier.testTag("customize_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar")
            }
            Text("Personalizar Perfil", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Escolha o layout e personalize sua identidade no AnjoFit.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // 2x2 Layout Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Escolha seu Layout", style = MaterialTheme.typography.titleMedium)
                    LAYOUT_OPTIONS.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { opt ->
                                val isSelected = selectedLayout == opt.id
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectedLayout = opt.id }
                                        .testTag("layout_option_${opt.id}"),
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else accents.cardBorder
                                    )
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                                    .border(1.5.dp, if (isSelected) MaterialTheme.colorScheme.primary else accents.cardBorder, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (isSelected) Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                            }
                                            Spacer(Modifier.width(6.dp))
                                            Text(opt.label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(74.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Brush.linearGradient(opt.colors)),
                                            contentAlignment = Alignment.BottomStart
                                        ) {
                                            Text(
                                                text = opt.subtitle,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (opt.id == "minimalist") Color(0xFF1F2937) else Color.White,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(8.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Cover & Avatar Photo Picker
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Personalização Visual", style = MaterialTheme.typography.titleMedium)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, accents.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Image, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Foto de Capa", style = MaterialTheme.typography.titleSmall)
                                Text(if (coverUri != null) "Nova imagem selecionada" else "Representa você e seu propósito", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            OutlinedButton(onClick = {
                                coverPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }) {
                                Text("Alterar")
                            }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, accents.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Image, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Foto de Perfil", style = MaterialTheme.typography.titleSmall)
                                Text(if (avatarUri != null) "Nova foto selecionada" else "Transmita sua essência", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            OutlinedButton(onClick = {
                                avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }) {
                                Text("Alterar")
                            }
                        }
                    }
                }
            }

            // Theme Accent Color Dots
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, accents.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Cor do Tema", style = MaterialTheme.typography.titleSmall)
                            Text("Cor principal do seu perfil", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf("purple" to VioletPrimary, "pink" to EmotionalRose, "gold" to AngelGold).forEach { (id, color) ->
                                val active = selectedColor == id
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                        .border(if (active) 3.dp else 0.dp, MaterialTheme.colorScheme.onBackground, CircleShape)
                                        .clickable { selectedColor = id }
                                        .testTag("color_dot_$id"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (active) Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Featured Sections chips
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, accents.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Seções em Destaque", style = MaterialTheme.typography.titleSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ALL_SECTIONS.forEach { (id, label) ->
                                val active = selectedSections.contains(id)
                                FilterChip(
                                    selected = active,
                                    onClick = {
                                        selectedSections = if (active) selectedSections - id else selectedSections + id
                                    },
                                    label = { Text(label) },
                                    shape = RoundedCornerShape(50)
                                )
                            }
                        }
                    }
                }
            }

            // Picker for Mensagens em Destaque
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, accents.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.PushPin, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Escolher Mensagens em Destaque", style = MaterialTheme.typography.titleSmall)
                        }
                        if (uiState.highlightedMessages.isEmpty()) {
                            Text(
                                "As mensagens e comentários recebidos nos seus posts aparecerão aqui para você escolher quais fixar.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            uiState.highlightedMessages.take(8).forEach { msg ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (msg.isHighlighted) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surfaceContainerLowest,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(msg.profiles?.fullName ?: "Membro", style = MaterialTheme.typography.labelMedium)
                                            Text(msg.body, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                                        }
                                        IconButton(onClick = { onToggleHighlightMessage(msg.id, !msg.isHighlighted) }) {
                                            Icon(
                                                Icons.Rounded.PushPin,
                                                contentDescription = "Alternar destaque",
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
        }

        Surface(
            tonalElevation = 3.dp,
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = {
                    onSave(selectedLayout, selectedColor, selectedSections.toList(), avatarUri, coverUri)
                },
                enabled = !uiState.isSubmitting,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(52.dp)
                    .testTag("save_customization_button")
            ) {
                if (uiState.isSubmitting) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                } else {
                    Text("Salvar Personalização")
                }
            }
        }
    }
}
