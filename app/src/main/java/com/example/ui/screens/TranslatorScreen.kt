package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ai.SpeechPlaybackState
import com.example.data.local.LangCode
import com.example.data.local.TranslationHistoryEntity
import com.example.ui.ConversationTurn
import com.example.ui.TranslationUiState
import com.example.ui.TranslatorMode
import com.example.ui.components.AudioPlayButton
import com.example.ui.components.ConfidenceBadge
import com.example.ui.components.LanguageDirectionPill
import com.example.ui.components.SectionDotHeader
import com.example.ui.components.ValidationStatusBadge
import com.example.ui.components.copyTextToClipboard
import com.example.ui.components.shareTranslation
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyMedium
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.TurquoisePrimary
import com.example.ui.theme.TurquoiseVibrant
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberBright
import com.example.ui.theme.WarningBgDark
import com.example.ui.theme.WarningBgLight

private data class QuickPhrase(val text: String, val lang: String, val label: String)

private val quickPhrases = listOf(
    QuickPhrase("Hola, ¿cómo estás?", LangCode.SPANISH, "Hola, ¿cómo estás?"),
    QuickPhrase(
        "Ana: Hola, ¿cómo estás hoy?\nCarlos: Estoy bien, muchas gracias. ¿Vamos al río?",
        LangCode.SPANISH,
        "Diálogo ejemplo"
    ),
    QuickPhrase("Muchas gracias", LangCode.SPANISH, "Muchas gracias"),
    QuickPhrase("Naksa, man pain sa?", LangCode.MISKITO, "Naksa, man pain sa?"),
    QuickPhrase("Tingki pali", LangCode.MISKITO, "Tingki pali")
)

@Composable
fun TranslatorScreen(
    mode: TranslatorMode,
    sourceText: String,
    sourceLang: String,
    targetLang: String,
    translationState: TranslationUiState,
    recentTranslations: List<TranslationHistoryEntity>,
    conversationTurns: List<ConversationTurn>,
    conversationInput: String,
    conversationSpeakerLang: String,
    speechState: SpeechPlaybackState,
    onModeChange: (TranslatorMode) -> Unit,
    onSourceTextChange: (String) -> Unit,
    onClearText: () -> Unit,
    onSwapLanguages: () -> Unit,
    onTranslate: () -> Unit,
    onToggleFavorite: () -> Unit,
    onQuickExample: (String, String) -> Unit,
    onLoadHistory: (TranslationHistoryEntity) -> Unit,
    onConversationInputChange: (String) -> Unit,
    onConversationSpeakerChange: (String) -> Unit,
    onSendConversationTurn: () -> Unit,
    onClearConversation: () -> Unit,
    onLoadSampleConversation: () -> Unit,
    onToggleTurnFavorite: (ConversationTurn) -> Unit,
    onSpeak: (clipId: String, text: String, phoneticGuide: String, isMiskito: Boolean) -> Unit,
    onOpenGuide: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var swapRotation by remember { mutableStateOf(0f) }
    val animatedRotation by animateFloatAsState(
        targetValue = swapRotation,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 360f),
        label = "swap_rotation"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Coastal Navy Hero Header + Mode Toggle
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(colors = listOf(NavyDeep, NavyPrimary, NavyMedium)))
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .align(Alignment.CenterHorizontally)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(TurquoiseVibrant)
                            )
                            Text(
                                text = "MISKITO AI",
                                style = MaterialTheme.typography.headlineMedium,
                                color = CrispWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "Palabras, textos largos y conversaciones · Voz IA",
                            style = MaterialTheme.typography.bodySmall,
                            color = CrispWhite.copy(alpha = 0.82f)
                        )
                    }

                    IconButton(
                        onClick = onOpenGuide,
                        modifier = Modifier.testTag("open_guide_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = "Configuración de Gemini y guía lingüística",
                            tint = Color(0xFF7BE8E8),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Mode Switch: Texto | Conversación
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = mode == TranslatorMode.TEXTO,
                        onClick = { onModeChange(TranslatorMode.TEXTO) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Translate,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text("Texto largo") },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.White.copy(alpha = 0.10f),
                            labelColor = CrispWhite.copy(alpha = 0.85f),
                            iconColor = CrispWhite.copy(alpha = 0.85f),
                            selectedContainerColor = TurquoisePrimary,
                            selectedLabelColor = CrispWhite,
                            selectedLeadingIconColor = CrispWhite
                        ),
                        border = null,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("mode_text_chip")
                    )
                    FilterChip(
                        selected = mode == TranslatorMode.CONVERSACION,
                        onClick = { onModeChange(TranslatorMode.CONVERSACION) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Forum,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text("Conversación") },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.White.copy(alpha = 0.10f),
                            labelColor = CrispWhite.copy(alpha = 0.85f),
                            iconColor = CrispWhite.copy(alpha = 0.85f),
                            selectedContainerColor = TurquoisePrimary,
                            selectedLabelColor = CrispWhite,
                            selectedLeadingIconColor = CrispWhite
                        ),
                        border = null,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("mode_conversation_chip")
                    )
                }
            }
        }

        if (mode == TranslatorMode.CONVERSACION) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.TopCenter
            ) {
                ConversationPanel(
                    turns = conversationTurns,
                    inputText = conversationInput,
                    speakerLang = conversationSpeakerLang,
                    speechState = speechState,
                    onInputChange = onConversationInputChange,
                    onSelectSpeakerLang = onConversationSpeakerChange,
                    onSendTurn = onSendConversationTurn,
                    onClearConversation = onClearConversation,
                    onLoadSampleConversation = onLoadSampleConversation,
                    onToggleFavorite = onToggleTurnFavorite,
                    onSpeak = onSpeak,
                    onNotify = onNotify
                )
            }
        } else {
            val scrollState = rememberScrollState()
            val wordCount = remember(sourceText) {
                sourceText.trim().split(Regex("\\s+")).count { it.isNotEmpty() }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(scrollState)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                        .align(Alignment.CenterHorizontally)
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Language Selector Bar
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            LanguageLabelBox(
                                label = if (sourceLang == LangCode.SPANISH) "Español" else "Miskito",
                                sublabel = if (sourceLang == LangCode.SPANISH) "Idioma origen" else "Costa Caribe",
                                isAccent = sourceLang == LangCode.MISKITO,
                                modifier = Modifier.weight(1f)
                            )

                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        swapRotation += 180f
                                        onSwapLanguages()
                                    }
                                    .testTag("swap_languages_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.SwapHoriz,
                                        contentDescription = "Intercambiar idiomas",
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier
                                            .size(24.dp)
                                            .rotate(animatedRotation)
                                    )
                                }
                            }

                            LanguageLabelBox(
                                label = if (targetLang == LangCode.SPANISH) "Español" else "Miskito",
                                sublabel = if (targetLang == LangCode.SPANISH) "Traducción" else "Nicaragua",
                                isAccent = targetLang == LangCode.MISKITO,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Input Card (expanded for long words, paragraphs, and pasted dialogues)
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (sourceLang == LangCode.SPANISH) "Escribe en español" else "Escribe en miskito",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (sourceText.isNotBlank()) {
                                        AudioPlayButton(
                                            clipId = "source_input",
                                            speechState = speechState,
                                            contentDescription = "Escuchar texto de entrada",
                                            onClick = {
                                                onSpeak(
                                                    "source_input",
                                                    sourceText,
                                                    "",
                                                    sourceLang == LangCode.MISKITO
                                                )
                                            },
                                            modifier = Modifier.testTag("listen_source_button")
                                        )
                                        IconButton(
                                            onClick = onClearText,
                                            modifier = Modifier.testTag("clear_text_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Close,
                                                contentDescription = "Borrar texto",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(21.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = sourceText,
                                onValueChange = onSourceTextChange,
                                placeholder = {
                                    Text(
                                        text = if (sourceLang == LangCode.SPANISH) {
                                            "Palabras largas, frases, párrafos o una conversación completa (ej. Ana: Hola… / Carlos: …)"
                                        } else {
                                            "Pisi tara, aisaia nani ba o conversación en Miskito…"
                                        },
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                                    )
                                },
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color.Transparent,
                                    unfocusedBorderColor = Color.Transparent,
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent
                                ),
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 126.dp, max = 320.dp)
                                    .testTag("translator_input_field")
                            )

                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "$wordCount palabras · ${sourceText.length} caract.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Button(
                                    onClick = onTranslate,
                                    enabled = translationState !is TranslationUiState.Loading &&
                                        translationState !is TranslationUiState.Streaming,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = TurquoisePrimary,
                                        contentColor = CrispWhite
                                    ),
                                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("translate_button")
                                ) {
                                    if (translationState is TranslationUiState.Loading ||
                                        translationState is TranslationUiState.Streaming
                                    ) {
                                        CircularProgressIndicator(
                                            color = CrispWhite,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (translationState is TranslationUiState.Streaming) "Analizando…" else "Traduciendo…",
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.AutoAwesome,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Traducir con IA", fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }

                    // Quick Example Chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp)
                    ) {
                        items(quickPhrases) { phrase ->
                            SuggestionChip(
                                onClick = { onQuickExample(phrase.text, phrase.lang) },
                                label = {
                                    Text(
                                        text = phrase.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1
                                    )
                                },
                                shape = RoundedCornerShape(50),
                                colors = SuggestionChipDefaults.suggestionChipColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    labelColor = MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }

                    // Translation Result / Loading / Error Area
                    AnimatedContent(
                        targetState = translationState,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "translation_result_transition"
                    ) { state ->
                        when (state) {
                            is TranslationUiState.Idle -> {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.MenuBook,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Text(
                                            text = "Pega textos largos o conversaciones enteras, o cambia a la pestaña Conversación. Presiona el botón de altavoz para escuchar la pronunciación en Miskito con voz IA.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            is TranslationUiState.Loading, is TranslationUiState.Streaming -> {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 2.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(28.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            color = MaterialTheme.colorScheme.secondary,
                                            strokeWidth = 3.dp,
                                            modifier = Modifier.size(32.dp)
                                        )
                                        Text(
                                            text = if (state is TranslationUiState.Streaming) {
                                                "Construyendo traducción y análisis gramatical…"
                                            } else {
                                                "Consultando Gemini y el glosario local…"
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            is TranslationUiState.Error -> {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ErrorOutline,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(
                                                text = "No se pudo traducir",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onErrorContainer,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = state.message,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onErrorContainer
                                            )
                                        }
                                    }
                                }
                            }

                            is TranslationUiState.Success -> {
                                TranslationResultCard(
                                    state = state,
                                    speechState = speechState,
                                    onSpeak = onSpeak,
                                    onCopy = {
                                        copyTextToClipboard(
                                            context,
                                            "Traducción MISKITO AI",
                                            state.result.translation
                                        )
                                        onNotify("Traducción copiada al portapapeles.")
                                    },
                                    onShare = {
                                        shareTranslation(
                                            context,
                                            state.sourceText,
                                            state.result.translation,
                                            state.sourceLang
                                        )
                                    },
                                    onToggleFavorite = onToggleFavorite
                                )
                            }
                        }
                    }

                    // Recent History Strip
                    if (recentTranslations.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        SectionDotHeader(title = "Recientes")
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            recentTranslations.take(3).forEach { item ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 1.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onLoadHistory(item) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        LanguageDirectionPill(item.sourceLang, item.targetLang)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.sourceText,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Text(
                                                text = item.translatedText,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.secondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun LanguageLabelBox(
    label: String,
    sublabel: String,
    isAccent: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = if (isAccent) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = sublabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TranslationResultCard(
    state: TranslationUiState.Success,
    speechState: SpeechPlaybackState,
    onSpeak: (clipId: String, text: String, phoneticGuide: String, isMiskito: Boolean) -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val result = state.result
    val dark = isSystemInDarkTheme()
    var showDetails by remember(state.historyId) { mutableStateOf(true) }
    val isMiqOutput = state.targetLang == LangCode.MISKITO
    val clipId = "result_${state.historyId}"
    val isSpeakingThis = speechState is SpeechPlaybackState.Playing && speechState.clipId == clipId
    val isGeneratingThis = speechState is SpeechPlaybackState.Generating && speechState.clipId == clipId

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("translation_result_card")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isMiqOutput) "Miskito · Voz IA" else "Español",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold
                )
                ConfidenceBadge(
                    confidenceLevel = result.confidenceLevel,
                    needsVerification = result.needsNativeVerification
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = result.translation.ifBlank { "Sin traducción disponible." },
                style = if (result.translation.length > 140) {
                    MaterialTheme.typography.titleMedium
                } else {
                    MaterialTheme.typography.headlineSmall
                },
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.testTag("translated_text_output")
            )

            if (result.pronunciationGuide.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Pronunciación aprox.: /${result.pronunciationGuide}/",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontStyle = FontStyle.Italic
                )
            }

            if (isGeneratingThis || isSpeakingThis) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                ) {
                    Text(
                        text = if (isGeneratingThis) {
                            "Generando voz en Miskito con Gemini…"
                        } else {
                            "Reproduciendo audio en Miskito (toca detener para pausar)"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            // Honest Verification Callout when needed
            if (result.needsNativeVerification && result.verificationReason.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (dark) WarningBgDark else WarningBgLight,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = null,
                            tint = if (dark) WarningAmberBright else WarningAmber,
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(18.dp)
                        )
                        Text(
                            text = result.verificationReason,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (dark) Color(0xFFFDE68A) else Color(0xFF78350F)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Action Toolbar (48dp touch targets preserved)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    AudioPlayButton(
                        clipId = clipId,
                        speechState = speechState,
                        contentDescription = if (isMiqOutput) "Escuchar traducción en Miskito" else "Escuchar traducción",
                        onClick = {
                            onSpeak(
                                clipId,
                                result.translation,
                                result.pronunciationGuide,
                                isMiqOutput
                            )
                        },
                        modifier = Modifier.testTag("listen_result_button")
                    )
                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier.testTag("copy_result_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Copiar traducción",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("favorite_result_button")
                    ) {
                        Icon(
                            imageVector = if (state.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = if (state.isFavorite) "Quitar de favoritos" else "Guardar en favoritos",
                            tint = if (state.isFavorite) Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(
                        onClick = onShare,
                        modifier = Modifier.testTag("share_result_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = "Compartir traducción",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                TextButton(
                    onClick = { showDetails = !showDetails },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        text = if (showDetails) "Ocultar notas" else "Ver notas",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Icon(
                        imageVector = if (showDetails) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            AnimatedVisibility(visible = showDetails) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (result.literalBreakdown.isNotBlank()) {
                        DetailRow(title = "Desglose literal", body = result.literalBreakdown)
                    }
                    if (result.culturalNote.isNotBlank()) {
                        DetailRow(title = "Nota gramatical y cultural", body = result.culturalNote)
                    }
                    if (result.alternatives.isNotEmpty()) {
                        DetailRow(
                            title = "Formas alternativas",
                            body = result.alternatives.joinToString(" • ")
                        )
                    }
                    if (state.localMatches.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Coincidencias en diccionario local",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                state.localMatches.forEach { entry ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${entry.miskitoWord} — ${entry.spanishTranslation}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        ValidationStatusBadge(entry.validationStatus)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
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
