package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeminiGuideSheet(
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Icon(
                        imageVector = Icons.Filled.Security,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier
                            .padding(10.dp)
                            .size(24.dp)
                    )
                }
                Column {
                    Text(
                        text = "Configuración y Guía",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "MISKITO AI · Seguridad y precisión lingüística",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            GuideInfoCard(
                icon = Icons.Filled.CheckCircle,
                title = "Gemini conectado con seguridad (sin API Key en el APK)",
                body = "Esta app utiliza Firebase AI Logic junto con Firebase App Check. " +
                    "Las solicitudes a Gemini (gemini-4-hydrogen con respaldo automático en " +
                    "gemini-3.5-flash-lite) se verifican con atestación de la app, por lo que " +
                    "no hay claves secretas expuestas ni necesitas guardar GEMINI_API_KEY en el código."
            )

            GuideInfoCard(
                icon = Icons.Filled.Translate,
                title = "¿Exportas el proyecto para tu propio entorno?",
                body = "En tu proyecto de Firebase, habilita Firebase AI Logic y registra el " +
                    "certificado SHA-1/SHA-256 de firma de Android y tu clave de reCAPTCHA Enterprise " +
                    "en App Check. Nunca escribas claves privadas directamente en archivos Kotlin o Git."
            )

            GuideInfoCard(
                icon = Icons.Filled.VerifiedUser,
                title = "Respeto y no invención del Miskito",
                body = "La IA tiene prohibido inventar palabras Miskitas. Cuando falta vocabulario o " +
                    "una expresión presenta variaciones dialectales, se marca explícitamente como " +
                    "\"Verificar con hablante nativo\". El diccionario permite validar términos con " +
                    "hablantes nativos de Nicaragua e importar o exportar diccionarios en formato JSON."
            )

            GuideInfoCard(
                icon = Icons.Filled.RecordVoiceOver,
                title = "Pronunciación en Miskito con voz IA",
                body = "Al presionar Escuchar sobre una traducción o palabra en Miskito, la app genera " +
                    "audio natural con Gemini TTS (gemini-3.1-flash-tts-preview) respetando la guía " +
                    "fonética silábica y lo guarda en caché para escucharlo al instante. Si no hay " +
                    "conexión, usa una lectura fonética local aproximada (voz es-NI). Recuerda que " +
                    "una persona hablante nativa siempre es la mejor referencia de entonación."
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("close_guide_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("Entendido", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun GuideInfoCard(
    icon: ImageVector,
    title: String,
    body: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(20.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
