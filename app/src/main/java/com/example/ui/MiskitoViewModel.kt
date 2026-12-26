package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ai.ConversationContextTurn
import com.example.data.ai.MiskitoSpeechService
import com.example.data.ai.SpeechPlaybackState
import com.example.data.ai.TranslationResult
import com.example.data.local.DictionaryEntryEntity
import com.example.data.local.LangCode
import com.example.data.local.TranslationHistoryEntity
import com.example.data.local.ValidationStatus
import com.example.data.repository.MiskitoRepository
import com.example.ui.components.MiskitoTtsHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.util.UUID

private const val TAG = "MiskitoViewModel"

enum class TranslatorMode {
    TEXTO,
    CONVERSACION
}

data class ConversationTurn(
    val id: String = UUID.randomUUID().toString(),
    val speakerLang: String,
    val originalText: String,
    val translatedText: String = "",
    val pronunciationGuide: String = "",
    val confidenceLevel: String = "VERIFICAR",
    val needsNativeVerification: Boolean = false,
    val verificationReason: String = "",
    val historyId: Long? = null,
    val isFavorite: Boolean = false,
    val isTranslating: Boolean = false,
    val errorMessage: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

sealed interface TranslationUiState {
    data object Idle : TranslationUiState
    data object Loading : TranslationUiState
    data object Streaming : TranslationUiState
    data class Success(
        val result: TranslationResult,
        val historyId: Long,
        val sourceText: String,
        val sourceLang: String,
        val targetLang: String,
        val isFavorite: Boolean,
        val localMatches: List<DictionaryEntryEntity>
    ) : TranslationUiState
    data class Error(val message: String) : TranslationUiState
}

data class DictionaryUiState(
    val entries: List<DictionaryEntryEntity> = emptyList(),
    val totalCount: Int = 0,
    val verifiedCount: Int = 0,
    val documentaryCount: Int = 0,
    val pendingCount: Int = 0,
    val searchQuery: String = "",
    val selectedCategory: String = "Todos",
    val verifiedOnly: Boolean = false
)

class MiskitoViewModel(
    private val repository: MiskitoRepository,
    private val speechService: MiskitoSpeechService? = null
) : ViewModel() {

    private val _translatorMode = MutableStateFlow(TranslatorMode.TEXTO)
    val translatorMode: StateFlow<TranslatorMode> = _translatorMode.asStateFlow()

    private val _sourceText = MutableStateFlow("")
    val sourceText: StateFlow<String> = _sourceText.asStateFlow()

    private val _sourceLang = MutableStateFlow(LangCode.SPANISH)
    val sourceLang: StateFlow<String> = _sourceLang.asStateFlow()

    private val _targetLang = MutableStateFlow(LangCode.MISKITO)
    val targetLang: StateFlow<String> = _targetLang.asStateFlow()

    private val _translationState = MutableStateFlow<TranslationUiState>(TranslationUiState.Idle)
    val translationState: StateFlow<TranslationUiState> = _translationState.asStateFlow()

    private val _conversationTurns = MutableStateFlow<List<ConversationTurn>>(emptyList())
    val conversationTurns: StateFlow<List<ConversationTurn>> = _conversationTurns.asStateFlow()

    private val _conversationInput = MutableStateFlow("")
    val conversationInput: StateFlow<String> = _conversationInput.asStateFlow()

    private val _conversationSpeakerLang = MutableStateFlow(LangCode.SPANISH)
    val conversationSpeakerLang: StateFlow<String> = _conversationSpeakerLang.asStateFlow()

    private val _speechState = MutableStateFlow<SpeechPlaybackState>(SpeechPlaybackState.Idle)
    val speechState: StateFlow<SpeechPlaybackState> = _speechState.asStateFlow()

    private var speechJob: Job? = null

    private val _historySearch = MutableStateFlow("")
    val historySearch: StateFlow<String> = _historySearch.asStateFlow()

    private val _dictSearch = MutableStateFlow("")
    private val _dictCategory = MutableStateFlow("Todos")
    private val _dictVerifiedOnly = MutableStateFlow(false)

    private val _snackbarMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

    private val _exportedJson = MutableStateFlow<String?>(null)
    val exportedJson: StateFlow<String?> = _exportedJson.asStateFlow()

    val historyList: StateFlow<List<TranslationHistoryEntity>> = combine(
        repository.historyFlow,
        _historySearch
    ) { items, query ->
        val q = query.trim().lowercase()
        if (q.isEmpty()) items
        else items.filter {
            it.sourceText.lowercase().contains(q) || it.translatedText.lowercase().contains(q)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentTranslations: StateFlow<List<TranslationHistoryEntity>> =
        repository.historyFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteTranslations: StateFlow<List<TranslationHistoryEntity>> =
        repository.favoriteTranslationsFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteWords: StateFlow<List<DictionaryEntryEntity>> =
        repository.favoriteWordsFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dictionaryState: StateFlow<DictionaryUiState> = combine(
        repository.dictionaryFlow,
        _dictSearch,
        _dictCategory,
        _dictVerifiedOnly
    ) { all, query, category, verifiedOnly ->
        val q = query.trim().lowercase()
        val filtered = all.filter { entry ->
            val matchCat = category == "Todos" || entry.category == category
            val matchVer = !verifiedOnly || entry.validationStatus == ValidationStatus.VERIFICADO_NATIVO
            val matchQuery = q.isEmpty() ||
                entry.miskitoWord.lowercase().contains(q) ||
                entry.spanishTranslation.lowercase().contains(q) ||
                entry.partOfSpeech.lowercase().contains(q) ||
                entry.dialect.lowercase().contains(q)
            matchCat && matchVer && matchQuery
        }
        DictionaryUiState(
            entries = filtered,
            totalCount = all.size,
            verifiedCount = all.count { it.validationStatus == ValidationStatus.VERIFICADO_NATIVO },
            documentaryCount = all.count { it.validationStatus == ValidationStatus.REFERENCIA_DOCUMENTAL },
            pendingCount = all.count { it.validationStatus == ValidationStatus.PENDIENTE_REVISION },
            searchQuery = query,
            selectedCategory = category,
            verifiedOnly = verifiedOnly
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DictionaryUiState())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun updateSourceText(text: String) {
        _sourceText.value = text
    }

    fun clearSourceText() {
        _sourceText.value = ""
        _translationState.value = TranslationUiState.Idle
    }

    fun swapLanguages() {
        val prevSource = _sourceLang.value
        val prevTarget = _targetLang.value
        _sourceLang.value = prevTarget
        _targetLang.value = prevSource

        val currentSuccess = _translationState.value as? TranslationUiState.Success
        if (currentSuccess != null && !currentSuccess.result.translation.contains("[verificar")) {
            _sourceText.value = currentSuccess.result.translation
            _translationState.value = TranslationUiState.Idle
        }
    }

    fun applyQuickExample(text: String, fromLang: String) {
        if (fromLang == LangCode.SPANISH) {
            _sourceLang.value = LangCode.SPANISH
            _targetLang.value = LangCode.MISKITO
        } else {
            _sourceLang.value = LangCode.MISKITO
            _targetLang.value = LangCode.SPANISH
        }
        _sourceText.value = text
    }

    fun translate() {
        val text = _sourceText.value.trim()
        if (text.isEmpty()) {
            _snackbarMessage.tryEmit("Escribe una palabra, frase o texto para traducir.")
            return
        }
        val from = _sourceLang.value
        val to = _targetLang.value

        viewModelScope.launch {
            _translationState.value = TranslationUiState.Loading
            try {
                val (result, savedId) = repository.translateAndSave(
                    sourceText = text,
                    sourceLang = from,
                    targetLang = to,
                    onStreamStarted = {
                        _translationState.value = TranslationUiState.Streaming
                    }
                )
                val matches = repository.findLocalMatches("$text ${result.translation}")
                _translationState.value = TranslationUiState.Success(
                    result = result,
                    historyId = savedId,
                    sourceText = text,
                    sourceLang = from,
                    targetLang = to,
                    isFavorite = false,
                    localMatches = matches
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Translation timed out after fallback attempt", e)
                _translationState.value = TranslationUiState.Error(
                    "La traducción tardó demasiado. Verifica tu conexión e inténtalo nuevamente."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Translation failed", e)
                val raw = e.localizedMessage.orEmpty()
                val friendly = when {
                    raw.contains("403") || raw.contains("app check", ignoreCase = true) ->
                        "Error de verificación de seguridad (App Check). Verifica que Firebase AI Logic esté aprovisionado correctamente. Detalle: $raw"
                    raw.contains("429") || raw.contains("quota", ignoreCase = true) ->
                        "Se alcanzó el límite temporal de consultas a Gemini. Intenta nuevamente en unos momentos."
                    raw.contains("network", ignoreCase = true) || raw.contains("unable to resolve", ignoreCase = true) ->
                        "Sin conexión a internet. Puedes consultar el diccionario local mientras te reconectas."
                    else -> raw.ifBlank { "No se pudo completar la traducción con Gemini." }
                }
                _translationState.value = TranslationUiState.Error(friendly)
            }
        }
    }

    fun toggleCurrentTranslationFavorite() {
        val current = _translationState.value as? TranslationUiState.Success ?: return
        val newFav = !current.isFavorite
        viewModelScope.launch {
            repository.setTranslationFavorite(current.historyId, newFav)
            _translationState.value = current.copy(isFavorite = newFav)
            _snackbarMessage.tryEmit(
                if (newFav) "Guardada en traducciones favoritas." else "Eliminada de favoritos."
            )
        }
    }

    fun loadFromHistory(item: TranslationHistoryEntity) {
        _sourceLang.value = item.sourceLang
        _targetLang.value = item.targetLang
        _sourceText.value = item.sourceText
        val alternatives = parseAlternatives(item.alternativesJson)
        viewModelScope.launch {
            val matches = repository.findLocalMatches("${item.sourceText} ${item.translatedText}")
            _translationState.value = TranslationUiState.Success(
                result = TranslationResult(
                    translation = item.translatedText,
                    confidenceLevel = item.confidenceLevel,
                    needsNativeVerification = item.needsNativeVerification,
                    verificationReason = item.verificationNote,
                    pronunciationGuide = item.pronunciationGuide,
                    literalBreakdown = item.literalBreakdown,
                    culturalNote = item.culturalNote,
                    alternatives = alternatives
                ),
                historyId = item.id,
                sourceText = item.sourceText,
                sourceLang = item.sourceLang,
                targetLang = item.targetLang,
                isFavorite = item.isFavorite,
                localMatches = matches
            )
        }
    }

    fun toggleHistoryFavorite(item: TranslationHistoryEntity) {
        viewModelScope.launch {
            repository.setTranslationFavorite(item.id, !item.isFavorite)
            val current = _translationState.value
            if (current is TranslationUiState.Success && current.historyId == item.id) {
                _translationState.value = current.copy(isFavorite = !item.isFavorite)
            }
        }
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch {
            repository.deleteHistoryItem(id)
            val current = _translationState.value
            if (current is TranslationUiState.Success && current.historyId == id) {
                _translationState.value = TranslationUiState.Idle
            }
            _snackbarMessage.tryEmit("Entrada eliminada del historial.")
        }
    }

    fun clearHistory(keepFavorites: Boolean) {
        viewModelScope.launch {
            repository.clearHistory(keepFavorites)
            _snackbarMessage.tryEmit(
                if (keepFavorites) "Historial limpiado (favoritos conservados)."
                else "Todo el historial fue eliminado."
            )
        }
    }

    fun updateHistorySearch(query: String) {
        _historySearch.value = query
    }

    fun updateDictSearch(query: String) {
        _dictSearch.value = query
    }

    fun selectDictCategory(category: String) {
        _dictCategory.value = category
    }

    fun toggleDictVerifiedOnly() {
        _dictVerifiedOnly.value = !_dictVerifiedOnly.value
    }

    fun toggleWordFavorite(entry: DictionaryEntryEntity) {
        viewModelScope.launch {
            repository.setDictionaryFavorite(entry.id, !entry.isFavorite)
            _snackbarMessage.tryEmit(
                if (!entry.isFavorite) "'${entry.miskitoWord}' agregada a favoritas."
                else "'${entry.miskitoWord}' quitada de favoritas."
            )
        }
    }

    fun saveDictionaryWord(
        miskitoWord: String,
        spanishTranslation: String,
        category: String,
        partOfSpeech: String,
        pronunciationGuide: String,
        exampleMiskito: String,
        exampleSpanish: String,
        dialect: String,
        validationStatus: String,
        validatedBy: String,
        sourceNote: String
    ) {
        val m = miskitoWord.trim()
        val s = spanishTranslation.trim()
        if (m.isEmpty() || s.isEmpty()) {
            _snackbarMessage.tryEmit("Ingresa la palabra en Miskito y su significado en español.")
            return
        }
        viewModelScope.launch {
            repository.saveDictionaryEntry(
                DictionaryEntryEntity(
                    miskitoWord = m,
                    spanishTranslation = s,
                    category = category,
                    partOfSpeech = partOfSpeech.ifBlank { "Sustantivo" },
                    pronunciationGuide = pronunciationGuide.trim(),
                    exampleMiskito = exampleMiskito.trim(),
                    exampleSpanish = exampleSpanish.trim(),
                    dialect = dialect.ifBlank { "Estándar (RACCN / Wangki)" },
                    validationStatus = validationStatus,
                    validatedBy = validatedBy.trim(),
                    sourceNote = sourceNote.trim().ifBlank {
                        if (validationStatus == ValidationStatus.VERIFICADO_NATIVO)
                            "Validado por hablante nativo."
                        else
                            "Agregado por usuario (pendiente revisión comunitaria)."
                    },
                    isUserAdded = true
                )
            )
            _snackbarMessage.tryEmit("Palabra '$m' guardada en el diccionario.")
        }
    }

    fun updateWordValidation(
        entry: DictionaryEntryEntity,
        status: String,
        validatorName: String,
        note: String
    ) {
        viewModelScope.launch {
            repository.validateDictionaryEntry(entry.id, status, validatorName, note)
            _snackbarMessage.tryEmit("Estado de validación actualizado para '${entry.miskitoWord}'.")
        }
    }

    fun deleteDictionaryWord(entry: DictionaryEntryEntity) {
        viewModelScope.launch {
            repository.deleteDictionaryEntry(entry.id)
            _snackbarMessage.tryEmit("Palabra '${entry.miskitoWord}' eliminada.")
        }
    }

    fun prepareDictionaryExport() {
        viewModelScope.launch {
            _exportedJson.value = repository.exportDictionaryJson()
        }
    }

    fun clearExportedJson() {
        _exportedJson.value = null
    }

    fun importDictionaryJson(rawJson: String) {
        viewModelScope.launch {
            try {
                val count = repository.importDictionaryJson(rawJson)
                _snackbarMessage.tryEmit("Se importaron $count entradas al diccionario local.")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to import dictionary JSON", e)
                _snackbarMessage.tryEmit("JSON inválido. Verifica el formato e intenta nuevamente.")
            }
        }
    }

    fun setTranslatorMode(mode: TranslatorMode) {
        _translatorMode.value = mode
    }

    fun updateConversationInput(text: String) {
        _conversationInput.value = text
    }

    fun setConversationSpeakerLang(lang: String) {
        _conversationSpeakerLang.value = lang
    }

    fun clearConversation() {
        _conversationTurns.value = emptyList()
        stopAudio()
    }

    fun loadSampleConversation() {
        _translatorMode.value = TranslatorMode.CONVERSACION
        val sample = listOf(
            ConversationTurn(
                speakerLang = LangCode.SPANISH,
                originalText = "Hola, ¿cómo estás hoy?",
                translatedText = "Naksa, man naiwa pain sa?",
                pronunciationGuide = "NAK-sa, man NAI-wa pain sa",
                confidenceLevel = "MEDIA",
                needsNativeVerification = true,
                verificationReason = "Saludo estándar; verifica 'naiwa' (hoy) y el tono natural con hablantes nativos según la comunidad."
            ),
            ConversationTurn(
                speakerLang = LangCode.MISKITO,
                originalText = "Tingki pali, yang pain pali sna.",
                translatedText = "Muchas gracias, yo estoy muy bien.",
                pronunciationGuide = "TING-ki PA-li, yang pain PA-li sna",
                confidenceLevel = "ALTA",
                needsNativeVerification = false
            ),
            ConversationTurn(
                speakerLang = LangCode.SPANISH,
                originalText = "¿Dónde queda el río?",
                translatedText = "Awala ba ania ra sa?",
                pronunciationGuide = "a-WA-la ba A-nia ra sa",
                confidenceLevel = "VERIFICAR",
                needsNativeVerification = true,
                verificationReason = "Revisa la forma interrogativa 'ania ra sa' (dónde está) con una persona hablante nativa de la zona."
            )
        )
        _conversationTurns.value = sample
        _conversationSpeakerLang.value = LangCode.MISKITO
    }

    fun sendConversationTurn() {
        val text = _conversationInput.value.trim()
        if (text.isEmpty()) return

        val speaker = _conversationSpeakerLang.value
        val target = if (speaker == LangCode.SPANISH) LangCode.MISKITO else LangCode.SPANISH
        val newTurn = ConversationTurn(
            speakerLang = speaker,
            originalText = text,
            isTranslating = true
        )
        val contextHistory = _conversationTurns.value
            .filter { !it.isTranslating && it.errorMessage == null && it.translatedText.isNotBlank() }
            .takeLast(4)
            .map { ConversationContextTurn(it.speakerLang, it.originalText, it.translatedText) }

        _conversationInput.value = ""
        _conversationTurns.value = _conversationTurns.value + newTurn
        // Alternate speaker automatically for smooth dialogue flow
        _conversationSpeakerLang.value = target

        viewModelScope.launch {
            try {
                val (result, savedId) = repository.translateAndSave(
                    sourceText = text,
                    sourceLang = speaker,
                    targetLang = target,
                    recentDialogue = contextHistory
                )
                _conversationTurns.value = _conversationTurns.value.map { turn ->
                    if (turn.id == newTurn.id) {
                        turn.copy(
                            translatedText = result.translation,
                            pronunciationGuide = result.pronunciationGuide,
                            confidenceLevel = result.confidenceLevel,
                            needsNativeVerification = result.needsNativeVerification,
                            verificationReason = result.verificationReason,
                            historyId = savedId,
                            isTranslating = false
                        )
                    } else turn
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Conversation turn timed out", e)
                updateTurnError(newTurn.id, "Tiempo agotado. Intenta nuevamente.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Conversation turn failed", e)
                updateTurnError(newTurn.id, e.localizedMessage ?: "Error al traducir turno.")
            }
        }
    }

    private fun updateTurnError(turnId: String, message: String) {
        _conversationTurns.value = _conversationTurns.value.map { turn ->
            if (turn.id == turnId) turn.copy(isTranslating = false, errorMessage = message) else turn
        }
    }

    fun toggleConversationTurnFavorite(turn: ConversationTurn) {
        val hId = turn.historyId ?: return
        val newFav = !turn.isFavorite
        viewModelScope.launch {
            repository.setTranslationFavorite(hId, newFav)
            _conversationTurns.value = _conversationTurns.value.map {
                if (it.id == turn.id) it.copy(isFavorite = newFav) else it
            }
            _snackbarMessage.tryEmit(
                if (newFav) "Guardada en favoritas." else "Quitada de favoritos."
            )
        }
    }

    fun speakText(
        clipId: String,
        text: String,
        phoneticGuide: String,
        isMiskito: Boolean,
        localTtsFallback: MiskitoTtsHelper
    ) {
        val clean = text.trim()
        if (clean.isEmpty()) return

        // If tapping the currently playing/generating button, stop it.
        val currentState = _speechState.value
        if ((currentState is SpeechPlaybackState.Playing && currentState.clipId == clipId) ||
            (currentState is SpeechPlaybackState.Generating && currentState.clipId == clipId)
        ) {
            stopAudio(localTtsFallback)
            return
        }

        speechJob?.cancel()
        speechService?.stop()
        localTtsFallback.stop()

        if (!isMiskito) {
            val spoke = localTtsFallback.speak(clean, isMiskito = false)
            if (!spoke) {
                _snackbarMessage.tryEmit("Motor de voz no disponible en este dispositivo.")
            }
            return
        }

        // For Miskito: use Gemini AI TTS (gemini-3.1-flash-tts-preview) for much clearer speech,
        // with graceful fallback to local slowed Spanish phonetic TTS if offline/unavailable.
        val service = speechService
        if (service == null) {
            val spoke = localTtsFallback.speak(phoneticGuide.ifBlank { clean }, isMiskito = true)
            if (!spoke) _snackbarMessage.tryEmit("Motor de voz no disponible.")
            else _snackbarMessage.tryEmit("Lectura fonética aproximada (voz local es-NI).")
            return
        }

        speechJob = viewModelScope.launch {
            _speechState.value = SpeechPlaybackState.Generating(clipId)
            try {
                service.synthesizeAndPlay(
                    text = clean,
                    phoneticGuide = phoneticGuide,
                    isMiskito = true,
                    onStarted = {
                        _speechState.value = SpeechPlaybackState.Playing(clipId, isAiVoice = true)
                        _snackbarMessage.tryEmit("Reproduciendo pronunciación Miskita con voz IA (Gemini).")
                    },
                    onFinished = {
                        if (_speechState.value is SpeechPlaybackState.Playing &&
                            (_speechState.value as SpeechPlaybackState.Playing).clipId == clipId
                        ) {
                            _speechState.value = SpeechPlaybackState.Idle
                        }
                    }
                )
            } catch (e: CancellationException) {
                _speechState.value = SpeechPlaybackState.Idle
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Gemini TTS failed; falling back to local phonetic TTS", e)
                _speechState.value = SpeechPlaybackState.Idle
                val spoke = localTtsFallback.speak(phoneticGuide.ifBlank { clean }, isMiskito = true)
                if (spoke) {
                    _snackbarMessage.tryEmit(
                        "Voz IA no disponible ahora; usando lectura fonética local aproximada."
                    )
                } else {
                    _snackbarMessage.tryEmit(
                        "No se pudo reproducir el audio: ${e.localizedMessage ?: "error de red"}."
                    )
                }
            }
        }
    }

    fun stopAudio(localTtsFallback: MiskitoTtsHelper? = null) {
        speechJob?.cancel()
        speechJob = null
        speechService?.stop()
        localTtsFallback?.stop()
        _speechState.value = SpeechPlaybackState.Idle
    }

    override fun onCleared() {
        super.onCleared()
        speechJob?.cancel()
        speechService?.shutdown()
    }

    fun notifyMessage(msg: String) {
        _snackbarMessage.tryEmit(msg)
    }

    private fun parseAlternatives(raw: String): List<String> {
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                arr.optString(i).trim().takeIf { it.isNotEmpty() }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}

class MiskitoViewModelFactory(
    private val repository: MiskitoRepository,
    private val speechService: MiskitoSpeechService? = null
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MiskitoViewModel::class.java)) {
            return MiskitoViewModel(repository, speechService) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
