package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.Conversation
import com.example.ui.AnjoFitUiState
import com.example.ui.components.AvatarRing
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.LocalAnjoFitColors
import com.example.util.AnjoFitFormatters
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessagesScreen(
    uiState: AnjoFitUiState,
    activeConversation: Conversation?,
    onSelectConversation: (Conversation?) -> Unit,
    onLoadMessages: (String) -> Unit,
    onSendMessage: (String, String) -> Unit,
    onOpenGiftsForUser: (String) -> Unit,
    onScheduleMeetup: (
        otherUserId: String,
        gymName: String,
        gymAddress: String,
        lat: Double?,
        lng: Double?,
        shareLocation: Boolean,
        isoDate: String
    ) -> Unit,
    onLoginClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalAnjoFitColors.current
    var draft by remember { mutableStateOf("") }
    var showMeetupSheet by remember { mutableStateOf(false) }

    if (activeConversation != null) {
        BackHandler { onSelectConversation(null) }
        LaunchedEffect(activeConversation.id) {
            onLoadMessages(activeConversation.id)
        }
        val myId = uiState.session?.userId.orEmpty()
        val otherId = if (activeConversation.participantA == myId) activeConversation.participantB else activeConversation.participantA

        Column(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Surface(
                tonalElevation = 2.dp,
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { onSelectConversation(null) }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar")
                    }
                    AvatarRing(null, "A", MaterialTheme.colorScheme.primary, size = 40.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Parceiro de treino", style = MaterialTheme.typography.titleMedium)
                        Text("💜 Companhia & apoio", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(
                        onClick = { showMeetupSheet = true },
                        modifier = Modifier.testTag("chat_schedule_meetup_button")
                    ) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = "Agendar encontro", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { onOpenGiftsForUser(otherId) }) {
                        Icon(Icons.Rounded.CardGiftcard, contentDescription = "Enviar presente", tint = accents.gold)
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(uiState.activeConversationMessages) { msg ->
                    val isMine = msg.senderId == myId
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                    ) {
                        Column(horizontalAlignment = if (isMine) Alignment.End else Alignment.Start) {
                            Surface(
                                shape = RoundedCornerShape(
                                    topStart = 20.dp,
                                    topEnd = 20.dp,
                                    bottomStart = if (isMine) 20.dp else 4.dp,
                                    bottomEnd = if (isMine) 4.dp else 20.dp
                                ),
                                color = if (isMine) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.widthIn(max = 280.dp)
                            ) {
                                Text(
                                    text = msg.body,
                                    color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(top = 3.dp, start = 4.dp, end = 4.dp)
                            ) {
                                Text(
                                    text = AnjoFitFormatters.friendlyDate(msg.createdAt),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (isMine) {
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.Rounded.DoneAll, contentDescription = "Enviada", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }

                // Inspirational quote banner matching mockup
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.FavoriteBorder, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "Você não está sozinho(a) nessa jornada.\nEstamos juntos nessa! 💜",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            // Input Bar
            Surface(
                tonalElevation = 2.dp,
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = { Text("Digite uma mensagem...") },
                        singleLine = true,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_message_input")
                    )
                    Spacer(Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (draft.isNotBlank()) {
                                onSendMessage(activeConversation.id, draft)
                                draft = ""
                            }
                        },
                        modifier = Modifier.testTag("chat_send_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Enviar", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        if (showMeetupSheet) {
            ScheduleMeetupSheet(
                onDismiss = { showMeetupSheet = false },
                onConfirm = { gymName, address, lat, lng, shareLoc, iso ->
                    onScheduleMeetup(otherId, gymName, address, lat, lng, shareLoc, iso)
                    showMeetupSheet = false
                }
            )
        }
        return
    }

    // Conversation List + Upcoming Meetups
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text("Mensagens", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Combine horários, compartilhe o endereço da academia e incentive seu parceiro.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (uiState.session == null) {
            item {
                EmptyStateCard(
                    title = "Entre para conversar",
                    subtitle = "Suas conversas privadas e encontros agendados ficam salvos com segurança na sua conta.",
                    actionLabel = "Entrar no AnjoFit",
                    onAction = onLoginClick
                )
            }
        } else {
            if (uiState.meetups.isNotEmpty()) {
                item {
                    Text("Próximos Encontros", style = MaterialTheme.typography.titleSmall)
                }
                items(uiState.meetups) { meetup ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = accents.goldContainer.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, accents.gold.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = accents.gold)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(meetup.gymNameManual.ifBlank { "Academia parceira" }, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${meetup.gymAddress.ifBlank { "Endereço no chat" }} · ${AnjoFitFormatters.friendlyDate(meetup.scheduledAt)}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    "Código check-in: ${meetup.checkinCode}${if (meetup.shareLocation) " · 📍 Localização compartilhada" else ""}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accents.onGoldContainer
                                )
                            }
                        }
                    }
                }
            }

            if (uiState.conversations.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "Nenhuma conversa ainda",
                        subtitle = "Toque no botão de apoio em qualquer história do Feed para iniciar uma conversa com alguém."
                    )
                }
            } else {
                items(uiState.conversations) { conv ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, accents.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectConversation(conv) }
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            AvatarRing(null, "A", MaterialTheme.colorScheme.primary, size = 46.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Conversa AnjoFit", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = conv.lastMessage.ifBlank { "Toque para enviar uma mensagem" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                            Text(
                                text = AnjoFitFormatters.friendlyDate(conv.lastMessageAt),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(80.dp)) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScheduleMeetupSheet(
    onDismiss: () -> Unit,
    onConfirm: (gymName: String, address: String, lat: Double?, lng: Double?, shareLoc: Boolean, isoDate: String) -> Unit
) {
    val context = LocalContext.current
    var gymName by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var dateTimeText by remember { mutableStateOf("2026-12-26 18:30") }
    var shareLocation by remember { mutableStateOf(false) }
    var lat by remember { mutableStateOf<Double?>(null) }
    var lng by remember { mutableStateOf<Double?>(null) }
    var locationNote by remember { mutableStateOf("") }

    @SuppressLint("MissingPermission")
    fun captureLastLocation() {
        val manager = context.getSystemService(LocationManager::class.java)
        val loc = manager?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            ?: manager?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
        if (loc != null) {
            lat = loc.latitude
            lng = loc.longitude
            locationNote = "Localização capturada (${String.format("%.4f", loc.latitude)}, ${String.format("%.4f", loc.longitude)})"
        } else {
            locationNote = "GPS indisponível no momento — use o endereço escrito."
        }
    }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) captureLastLocation() else shareLocation = false
    }

    ModalBottomSheet(onDismissRequest = onDismiss, shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Agendar Encontro na Academia", style = MaterialTheme.typography.titleLarge)
            Text(
                "Ambas as pessoas recebem notificação com horário e endereço. O Anjo também recebe lembrete próximo da hora!",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = gymName,
                onValueChange = { gymName = it },
                label = { Text("Nome da academia") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Endereço completo da academia") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = dateTimeText,
                onValueChange = { dateTimeText = it },
                label = { Text("Data e horário (AAAA-MM-DD HH:MM)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.MyLocation, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("Compartilhar localização (opcional)", style = MaterialTheme.typography.bodyMedium)
                }
                Switch(
                    checked = shareLocation,
                    onCheckedChange = { checked ->
                        shareLocation = checked
                        if (checked) {
                            val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                            if (hasFine) captureLastLocation()
                            else locationLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                        } else {
                            lat = null; lng = null; locationNote = ""
                        }
                    }
                )
            }
            if (locationNote.isNotBlank()) {
                Text(locationNote, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) { Text("Cancelar") }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        val iso = runCatching {
                            val parser = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
                            parser.timeZone = TimeZone.getTimeZone("America/Sao_Paulo")
                            val date: Date = parser.parse(dateTimeText.trim()) ?: Date()
                            val out = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
                            out.timeZone = TimeZone.getTimeZone("UTC")
                            out.format(date)
                        }.getOrDefault("2026-12-26T21:30:00Z")
                        onConfirm(gymName, address, lat, lng, shareLocation, iso)
                    },
                    enabled = gymName.isNotBlank() && address.isNotBlank()
                ) {
                    Text("Confirmar encontro")
                }
            }
        }
    }
}
