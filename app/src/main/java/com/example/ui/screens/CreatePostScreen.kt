package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.PartnerGym
import com.example.data.UiState
import com.example.ui.AnjoFitUiState
import com.example.ui.theme.LocalAnjoFitColors

private val POST_CATEGORIES = listOf("Aula Experimental", "Companhia", "Superação", "Mensalidade")
private val CTA_PRESETS = listOf("Quero ir com você!", "Vou te acompanhar!", "Estou aqui com você", "Topo treinar junto!")

@Composable
fun CreatePostScreen(
    uiState: AnjoFitUiState,
    onSubmitPost: (
        title: String,
        story: String,
        category: String,
        secondaryBadge: String,
        ctaLabel: String,
        ctaStyle: String,
        gymId: String?,
        imageUri: Uri?
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalAnjoFitColors.current
    var title by remember { mutableStateOf("") }
    var story by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Aula Experimental") }
    var secondaryBadge by remember { mutableStateOf("Busco alguém mensal fixo") }
    var ctaLabel by remember { mutableStateOf("Quero ir com você!") }
    var ctaStyle by remember { mutableStateOf("purple") }
    var selectedGymId by remember { mutableStateOf<String?>(null) }
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> imageUri = uri }

    val gyms: List<PartnerGym> = (uiState.gymsState as? UiState.Success)?.data.orEmpty()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text("Compartilhar história", style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "Conte o que você busca e personalize o botão de apoio do seu post.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Photo Picker slot (zero broad permissions)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                    .testTag("create_post_photo_picker"),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, accents.cardBorder)
            ) {
                if (imageUri != null) {
                    AsyncImage(
                        model = imageUri,
                        contentDescription = "Foto selecionada para o post",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 10f)
                            .clip(RoundedCornerShape(20.dp))
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddPhotoAlternate,
                            contentDescription = "Adicionar foto",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("Adicionar foto (opcional)", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Selecione direto pela galeria segura do Android",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Título curto da história") },
                placeholder = { Text("Ex.: Quero companhia na academia") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("post_title_input")
            )
        }

        item {
            OutlinedTextField(
                value = story,
                onValueChange = { story = it },
                label = { Text("Sua história ou desabafo") },
                placeholder = { Text("Conte como um Anjo pode tornar esse começo mais leve...") },
                minLines = 4,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("post_story_input")
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Categoria (badge principal)", style = MaterialTheme.typography.titleSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(POST_CATEGORIES) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) },
                            shape = RoundedCornerShape(50)
                        )
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = secondaryBadge,
                onValueChange = { secondaryBadge = it },
                label = { Text("Badge complementar (opcional)") },
                placeholder = { Text("Ex.: Busco alguém mensal fixo") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (gyms.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Academia preferida (opcional)", style = MaterialTheme.typography.titleSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(gyms) { gym ->
                            FilterChip(
                                selected = selectedGymId == gym.id,
                                onClick = { selectedGymId = if (selectedGymId == gym.id) null else gym.id },
                                label = { Text(gym.name) },
                                shape = RoundedCornerShape(50)
                            )
                        }
                    }
                }
            }
        }

        // Custom CTA Button Section
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, accents.cardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Botão customizado do post", style = MaterialTheme.typography.titleSmall)
                    }

                    OutlinedTextField(
                        value = ctaLabel,
                        onValueChange = { ctaLabel = it.take(36) },
                        label = { Text("Texto do botão") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("post_custom_cta_input")
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CTA_PRESETS) { preset ->
                            FilterChip(
                                selected = ctaLabel == preset,
                                onClick = { ctaLabel = preset },
                                label = { Text(preset) },
                                shape = RoundedCornerShape(50)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = ctaStyle == "purple",
                            onClick = { ctaStyle = "purple" },
                            label = { Text("Estilo Violeta") },
                            shape = RoundedCornerShape(50)
                        )
                        FilterChip(
                            selected = ctaStyle == "gold",
                            onClick = { ctaStyle = "gold" },
                            label = { Text("Estilo Dourado Anjo") },
                            shape = RoundedCornerShape(50)
                        )
                    }

                    Text("Prévia ao vivo:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Button(
                        onClick = {},
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (ctaStyle == "gold") accents.gold else MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(ctaLabel.ifBlank { "Quero ir com você!" })
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        item {
            Button(
                onClick = {
                    onSubmitPost(title, story, category, secondaryBadge, ctaLabel, ctaStyle, selectedGymId, imageUri)
                },
                enabled = !uiState.isSubmitting && story.trim().length >= 10,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("publish_post_button")
            ) {
                if (uiState.isSubmitting) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
                } else {
                    Text("Publicar história no AnjoFit")
                }
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }
}
