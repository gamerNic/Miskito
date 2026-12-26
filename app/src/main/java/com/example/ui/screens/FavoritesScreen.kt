package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.ai.SpeechPlaybackState
import com.example.data.local.DictionaryEntryEntity
import com.example.data.local.LangCode
import com.example.data.local.TranslationHistoryEntity
import com.example.ui.components.AudioPlayButton
import com.example.ui.components.ConfidenceBadge
import com.example.ui.components.LanguageDirectionPill
import com.example.ui.components.copyTextToClipboard
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyMedium
import com.example.ui.theme.NavyPrimary

@Composable
fun FavoritesScreen(
    favoriteTranslations: List<TranslationHistoryEntity>,
    favoriteWords: List<DictionaryEntryEntity>,
    speechState: SpeechPlaybackState,
    onSpeak: (clipId: String, text: String, phoneticGuide: String, isMiskito: Boolean) -> Unit,
    onOpenTranslation: (TranslationHistoryEntity) -> Unit,
    onToggleTranslationFav: (TranslationHistoryEntity) -> Unit,
    onToggleWordFav: (DictionaryEntryEntity) -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(NavyDeep, NavyPrimary, NavyMedium)))
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .align(Alignment.CenterHorizontally)
            ) {
                Text(
                    text = "Favoritos",
                    style = MaterialTheme.typography.headlineMedium,
                    color = CrispWhite,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Tus palabras y traducciones guardadas para estudiar",
                    style = MaterialTheme.typography.bodySmall,
                    color = CrispWhite.copy(alpha = 0.82f)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            PrimaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.secondary
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Palabras (${favoriteWords.size})") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Traducciones (${favoriteTranslations.size})") }
                )
            }

            if (selectedTab == 0) {
                if (favoriteWords.isEmpty()) {
                    EmptyFavoritesState(
                        title = "Sin palabras favoritas",
                        subtitle = "Explora el Diccionario y toca el corazón en las palabras que quieras repasar."
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(favoriteWords, key = { it.id }) { word ->
                            DictionaryEntryCard(
                                entry = word,
                                clipId = "fav_word_${word.id}",
                                speechState = speechState,
                                onListen = {
                                    onSpeak(
                                        "fav_word_${word.id}",
                                        word.miskitoWord,
                                        word.pronunciationGuide,
                                        true
                                    )
                                },
                                onCopy = {
                                    copyTextToClipboard(
                                        context,
                                        word.miskitoWord,
                                        "${word.miskitoWord} — ${word.spanishTranslation}"
                                    )
                                    onNotify("Entrada copiada.")
                                },
                                onToggleFavorite = { onToggleWordFav(word) }
                            )
                        }
                    }
                }
            } else {
                if (favoriteTranslations.isEmpty()) {
                    EmptyFavoritesState(
                        title = "Sin traducciones favoritas",
                        subtitle = "Después de traducir una frase, toca el corazón para guardarla aquí."
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(favoriteTranslations, key = { it.id }) { item ->
                            SavedTranslationCard(
                                item = item,
                                speechState = speechState,
                                onSpeak = onSpeak,
                                onOpen = { onOpenTranslation(item) },
                                onToggleFav = { onToggleTranslationFav(item) },
                                onCopy = {
                                    copyTextToClipboard(context, "MISKITO AI", item.translatedText)
                                    onNotify("Traducción copiada.")
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyFavoritesState(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Filled.FavoriteBorder,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f),
            modifier = Modifier.size(56.dp)
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun SavedTranslationCard(
    item: TranslationHistoryEntity,
    speechState: SpeechPlaybackState,
    onSpeak: (clipId: String, text: String, phoneticGuide: String, isMiskito: Boolean) -> Unit,
    onOpen: () -> Unit,
    onToggleFav: () -> Unit,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clipId = "fav_t_${item.id}"
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onOpen)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LanguageDirectionPill(item.sourceLang, item.targetLang)
                ConfidenceBadge(item.confidenceLevel, item.needsNativeVerification)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = item.sourceText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = item.translatedText,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row {
                    AudioPlayButton(
                        clipId = clipId,
                        speechState = speechState,
                        contentDescription = "Escuchar",
                        onClick = {
                            onSpeak(
                                clipId,
                                item.translatedText,
                                item.pronunciationGuide,
                                item.targetLang == LangCode.MISKITO
                            )
                        }
                    )
                    IconButton(onClick = onCopy) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Copiar",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
                IconButton(onClick = onToggleFav) {
                    Icon(
                        imageVector = if (item.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = if (item.isFavorite) "Quitar de favoritos" else "Guardar en favoritos",
                        tint = if (item.isFavorite) Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
