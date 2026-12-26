package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ConfidenceLevel
import com.example.data.local.LangCode
import com.example.data.local.ValidationStatus
import com.example.ui.theme.ReferenceBgDark
import com.example.ui.theme.ReferenceBgLight
import com.example.ui.theme.ReferenceBlue
import com.example.ui.theme.VerifiedBgDark
import com.example.ui.theme.VerifiedBgLight
import com.example.ui.theme.VerifiedTeal
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberBright
import com.example.ui.theme.WarningBgDark
import com.example.ui.theme.WarningBgLight

@Composable
fun ConfidenceBadge(
    confidenceLevel: String,
    needsVerification: Boolean,
    modifier: Modifier = Modifier
) {
    val dark = isSystemInDarkTheme()
    val (bg, fg, icon, label) = when {
        needsVerification || confidenceLevel == ConfidenceLevel.VERIFICAR -> Quad(
            if (dark) WarningBgDark else WarningBgLight,
            if (dark) WarningAmberBright else WarningAmber,
            Icons.Filled.Warning,
            "Verificar con hablante nativo"
        )
        confidenceLevel == ConfidenceLevel.ALTA -> Quad(
            if (dark) VerifiedBgDark else VerifiedBgLight,
            if (dark) MaterialTheme.colorScheme.secondary else VerifiedTeal,
            Icons.Filled.CheckCircle,
            "Confianza alta"
        )
        else -> Quad(
            if (dark) ReferenceBgDark else ReferenceBgLight,
            if (dark) MaterialTheme.colorScheme.tertiary else ReferenceBlue,
            Icons.Filled.MenuBook,
            "Confianza media"
        )
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun ValidationStatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val dark = isSystemInDarkTheme()
    val (bg, fg, icon, label) = when (status) {
        ValidationStatus.VERIFICADO_NATIVO -> Quad(
            if (dark) VerifiedBgDark else VerifiedBgLight,
            if (dark) MaterialTheme.colorScheme.secondary else VerifiedTeal,
            Icons.Filled.Verified,
            "Validado nativo"
        )
        ValidationStatus.REFERENCIA_DOCUMENTAL -> Quad(
            if (dark) ReferenceBgDark else ReferenceBgLight,
            if (dark) MaterialTheme.colorScheme.tertiary else ReferenceBlue,
            Icons.Filled.MenuBook,
            "Referencia documental"
        )
        else -> Quad(
            if (dark) WarningBgDark else WarningBgLight,
            if (dark) WarningAmberBright else WarningAmber,
            Icons.Filled.Warning,
            "Pendiente revisión"
        )
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun LanguageDirectionPill(
    sourceLang: String,
    targetLang: String,
    modifier: Modifier = Modifier
) {
    val from = if (sourceLang == LangCode.SPANISH) "ES" else "MIQ"
    val to = if (targetLang == LangCode.SPANISH) "ES" else "MIQ"
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = from,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Spacer(modifier = Modifier.width(3.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = to,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
fun SectionDotHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.secondary)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

fun copyTextToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
}

@Composable
fun AudioPlayButton(
    clipId: String,
    speechState: com.example.data.ai.SpeechPlaybackState,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.secondary
) {
    val isGenerating = speechState is com.example.data.ai.SpeechPlaybackState.Generating && speechState.clipId == clipId
    val isPlaying = speechState is com.example.data.ai.SpeechPlaybackState.Playing && speechState.clipId == clipId

    IconButton(
        onClick = onClick,
        modifier = modifier
    ) {
        when {
            isGenerating -> {
                CircularProgressIndicator(
                    color = tint,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(19.dp)
                )
            }
            isPlaying -> {
                Icon(
                    imageVector = Icons.Filled.Stop,
                    contentDescription = "Detener audio",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
            else -> {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = contentDescription,
                    tint = tint,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

fun shareTranslation(context: Context, sourceText: String, translatedText: String, sourceLang: String) {
    val direction = if (sourceLang == LangCode.SPANISH) "Español → Miskito" else "Miskito → Español"
    val body = "MISKITO AI ($direction)\n\n$sourceText\n→ $translatedText"
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, body)
    }
    context.startActivity(Intent.createChooser(intent, "Compartir traducción"))
}

private data class Quad<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
