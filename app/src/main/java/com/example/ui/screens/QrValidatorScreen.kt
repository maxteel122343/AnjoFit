package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.PartnerGym
import com.example.data.UiState
import com.example.ui.AnjoFitUiState
import com.example.ui.theme.LocalAnjoFitColors

@Composable
fun QrValidatorScreen(
    uiState: AnjoFitUiState,
    onBack: () -> Unit,
    onValidate: (gymId: String, codeOrPayload: String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val accents = LocalAnjoFitColors.current
    val gyms: List<PartnerGym> = (uiState.gymsState as? UiState.Success)?.data.orEmpty()
    var selectedGymId by remember(gyms) { mutableStateOf(gyms.firstOrNull()?.id.orEmpty()) }
    var codeInput by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("validator_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar")
            }
            Text("Validador da Academia", style = MaterialTheme.typography.titleLarge)
        }

        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Área exclusiva para funcionários autorizados (gym_staff_roles). Digite o código de 8 caracteres ou cole o conteúdo lido do QR Code.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            if (gyms.isNotEmpty()) {
                Text("Selecione sua academia", style = MaterialTheme.typography.titleSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(gyms) { gym ->
                        FilterChip(
                            selected = selectedGymId == gym.id,
                            onClick = { selectedGymId = gym.id },
                            label = { Text(gym.name) },
                            shape = RoundedCornerShape(50)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = codeInput,
                onValueChange = { codeInput = it },
                label = { Text("Código do Bilhete (ex.: A9K4P2M7) ou QR Payload") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("validator_code_input")
            )

            Button(
                onClick = { onValidate(selectedGymId, codeInput) },
                enabled = !uiState.isSubmitting && selectedGymId.isNotBlank() && codeInput.trim().length >= 6,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("validator_submit_button")
            ) {
                if (uiState.isSubmitting) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                } else {
                    Text("Validar e Liberar Entrada")
                }
            }

            val res = uiState.validationResult
            if (res != null && res.approved) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = accents.successContainer,
                    border = BorderStroke(1.dp, accents.success),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = accents.success, modifier = Modifier.size(34.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Entrada Liberada!", style = MaterialTheme.typography.titleMedium, color = accents.onSuccessContainer)
                            Text(
                                "${res.memberName ?: "Assinante"} · ${res.gymName ?: ""} (${res.billingMonth ?: ""})",
                                style = MaterialTheme.typography.bodySmall,
                                color = accents.onSuccessContainer
                            )
                        }
                    }
                }
            }

            if (!uiState.validationError.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(30.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(uiState.validationError, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onErrorContainer)
                    }
                }
            }
        }
    }
}
