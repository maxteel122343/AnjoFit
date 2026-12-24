package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.WorkspacePremium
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.AnjoFitUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.LocalAnjoFitColors
import com.example.util.AnjoFitFormatters

private val NOTIF_FILTERS = listOf("Todas", "Academias", "Encontros", "Premium", "Presentes")

@Composable
fun NotificationsScreen(
    uiState: AnjoFitUiState,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val accents = LocalAnjoFitColors.current
    var filter by remember { mutableStateOf("Todas") }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* handled gracefully */ }

    val filtered = remember(uiState.notifications, filter) {
        when (filter) {
            "Academias" -> uiState.notifications.filter { it.type == "gym_added" || it.type == "gym_removed" }
            "Encontros" -> uiState.notifications.filter { it.type == "meetup_scheduled" || it.type == "meetup_reminder" }
            "Premium" -> uiState.notifications.filter { it.type == "subscription_renewed" || it.type == "pass_redeemed" }
            "Presentes" -> uiState.notifications.filter { it.type == "gift_received" }
            else -> uiState.notifications
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("notifications_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar")
            }
            Text("Notificações", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                OutlinedButton(
                    onClick = { notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                    modifier = Modifier.padding(end = 12.dp)
                ) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Ativar push")
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(NOTIF_FILTERS) { label ->
                        FilterChip(
                            selected = filter == label,
                            onClick = { filter = label },
                            label = { Text(label) },
                            shape = RoundedCornerShape(50)
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "Tudo tranquilo por aqui",
                        subtitle = "Você será avisado quando academias parceiras entrarem ou saírem, quando um encontro for agendado e próximo ao horário de treino."
                    )
                }
            } else {
                items(filtered, key = { it.id }) { notif ->
                    val icon = when (notif.type) {
                        "gym_added", "gym_removed" -> Icons.Rounded.FitnessCenter
                        "meetup_scheduled", "meetup_reminder" -> Icons.Rounded.CalendarMonth
                        "gift_received" -> Icons.Rounded.CardGiftcard
                        else -> Icons.Rounded.WorkspacePremium
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (notif.isRead) MaterialTheme.colorScheme.surfaceContainerLowest
                        else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, accents.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { if (!notif.isRead) onMarkRead(notif.id) }
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (notif.type == "gym_removed") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 2.dp).size(22.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(notif.title, style = MaterialTheme.typography.titleSmall)
                                Spacer(Modifier.height(2.dp))
                                Text(notif.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(4.dp))
                                Text(AnjoFitFormatters.friendlyDate(notif.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}
