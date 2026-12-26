package com.example.data.repository

import com.example.data.ai.MiskitoTranslatorService
import com.example.data.ai.TranslationResult
import com.example.data.local.DictionaryEntryEntity
import com.example.data.local.MiskitoDao
import com.example.data.local.MiskitoSeedData
import com.example.data.local.TranslationHistoryEntity
import com.example.data.local.ValidationStatus
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

class MiskitoRepository(
    private val dao: MiskitoDao,
    private val translatorService: MiskitoTranslatorService = MiskitoTranslatorService()
) {
    val historyFlow: Flow<List<TranslationHistoryEntity>> = dao.observeHistory()
    val favoriteTranslationsFlow: Flow<List<TranslationHistoryEntity>> = dao.observeFavoriteTranslations()
    val dictionaryFlow: Flow<List<DictionaryEntryEntity>> = dao.observeAllDictionary()
    val favoriteWordsFlow: Flow<List<DictionaryEntryEntity>> = dao.observeFavoriteWords()

    suspend fun ensureSeeded() {
        if (dao.countDictionaryEntries() == 0) {
            dao.insertDictionaryEntries(MiskitoSeedData.initialEntries)
        }
    }

    suspend fun translateAndSave(
        sourceText: String,
        sourceLang: String,
        targetLang: String,
        recentDialogue: List<com.example.data.ai.ConversationContextTurn> = emptyList(),
        onStreamStarted: (Boolean) -> Unit = {}
    ): Pair<TranslationResult, Long> {
        val normalizedQuery = sourceText.lowercase()
        val allWords = dao.getAllDictionaryOnce()
        val matchingGlossary = allWords.filter { entry ->
            val mWord = entry.miskitoWord.lowercase()
            val sWord = entry.spanishTranslation.lowercase()
                .substringBefore("/")
                .substringBefore("(")
                .trim()
            (mWord.length >= 2 && normalizedQuery.contains(mWord)) ||
                (sWord.length >= 2 && normalizedQuery.contains(sWord))
        }.sortedByDescending {
            it.validationStatus == ValidationStatus.VERIFICADO_NATIVO
        }.take(15)

        val result = translatorService.translate(
            sourceText = sourceText,
            sourceLang = sourceLang,
            targetLang = targetLang,
            matchingGlossary = matchingGlossary,
            recentDialogue = recentDialogue,
            onProgress = onStreamStarted
        )

        val alternativesJson = JSONArray(result.alternatives).toString()
        val entity = TranslationHistoryEntity(
            sourceText = sourceText,
            translatedText = result.translation,
            sourceLang = sourceLang,
            targetLang = targetLang,
            confidenceLevel = result.confidenceLevel,
            needsNativeVerification = result.needsNativeVerification,
            verificationNote = result.verificationReason,
            pronunciationGuide = result.pronunciationGuide,
            literalBreakdown = result.literalBreakdown,
            culturalNote = result.culturalNote,
            alternativesJson = alternativesJson,
            isFavorite = false
        )
        val savedId = dao.insertHistory(entity)
        return result to savedId
    }

    suspend fun findLocalMatches(text: String): List<DictionaryEntryEntity> {
        val q = text.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        return dao.getAllDictionaryOnce().filter { entry ->
            val m = entry.miskitoWord.lowercase()
            val s = entry.spanishTranslation.lowercase()
            m.length >= 2 && q.contains(m) || s.split("/", ",", ";").any { part ->
                val clean = part.substringBefore("(").trim()
                clean.length >= 2 && q.contains(clean)
            }
        }.sortedByDescending { it.validationStatus == ValidationStatus.VERIFICADO_NATIVO }.take(5)
    }

    suspend fun setTranslationFavorite(id: Long, favorite: Boolean) {
        dao.setTranslationFavorite(id, favorite)
    }

    suspend fun deleteHistoryItem(id: Long) {
        dao.deleteHistoryById(id)
    }

    suspend fun clearHistory(keepFavorites: Boolean) {
        if (keepFavorites) dao.clearNonFavoriteHistory() else dao.clearAllHistory()
    }

    suspend fun saveDictionaryEntry(entry: DictionaryEntryEntity): Long {
        return dao.insertDictionaryEntry(entry)
    }

    suspend fun setDictionaryFavorite(id: Long, favorite: Boolean) {
        dao.setDictionaryFavorite(id, favorite)
    }

    suspend fun validateDictionaryEntry(
        id: Long,
        status: String,
        validatorName: String,
        note: String
    ) {
        dao.updateValidation(
            id = id,
            status = status,
            validator = validatorName.trim(),
            note = note.trim()
        )
    }

    suspend fun deleteDictionaryEntry(id: Long) {
        dao.deleteDictionaryEntryById(id)
    }

    /**
     * Exports dictionary to JSON so communities / native speakers can review, validate,
     * and re-import verified Miskito vocabulary.
     */
    suspend fun exportDictionaryJson(): String {
        val entries = dao.getAllDictionaryOnce()
        val array = JSONArray()
        entries.forEach { entry ->
            array.put(
                JSONObject().apply {
                    put("miskitoWord", entry.miskitoWord)
                    put("spanishTranslation", entry.spanishTranslation)
                    put("category", entry.category)
                    put("partOfSpeech", entry.partOfSpeech)
                    put("pronunciationGuide", entry.pronunciationGuide)
                    put("exampleMiskito", entry.exampleMiskito)
                    put("exampleSpanish", entry.exampleSpanish)
                    put("dialect", entry.dialect)
                    put("validationStatus", entry.validationStatus)
                    put("validatedBy", entry.validatedBy)
                    put("sourceNote", entry.sourceNote)
                }
            )
        }
        return JSONObject().apply {
            put("app", "MISKITO AI")
            put("schemaVersion", 1)
            put("entries", array)
        }.toString(2)
    }

    /**
     * Imports a JSON array or {"entries": [...]} validated by native Miskito speakers.
     * Returns number of imported entries.
     */
    suspend fun importDictionaryJson(rawJson: String): Int {
        val trimmed = rawJson.trim()
        val jsonArray = if (trimmed.startsWith("[")) {
            JSONArray(trimmed)
        } else {
            JSONObject(trimmed).getJSONArray("entries")
        }

        val toInsert = mutableListOf<DictionaryEntryEntity>()
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            val miskito = obj.optString("miskitoWord", "").trim()
            val spanish = obj.optString("spanishTranslation", "").trim()
            if (miskito.isEmpty() || spanish.isEmpty()) continue

            val rawStatus = obj.optString("validationStatus", ValidationStatus.PENDIENTE_REVISION).uppercase()
            val status = when (rawStatus) {
                ValidationStatus.VERIFICADO_NATIVO -> ValidationStatus.VERIFICADO_NATIVO
                ValidationStatus.REFERENCIA_DOCUMENTAL -> ValidationStatus.REFERENCIA_DOCUMENTAL
                else -> ValidationStatus.PENDIENTE_REVISION
            }

            toInsert.add(
                DictionaryEntryEntity(
                    miskitoWord = miskito,
                    spanishTranslation = spanish,
                    category = obj.optString("category", "Vida diaria").ifBlank { "Vida diaria" },
                    partOfSpeech = obj.optString("partOfSpeech", "Sustantivo").ifBlank { "Sustantivo" },
                    pronunciationGuide = obj.optString("pronunciationGuide", ""),
                    exampleMiskito = obj.optString("exampleMiskito", ""),
                    exampleSpanish = obj.optString("exampleSpanish", ""),
                    dialect = obj.optString("dialect", "Estándar (RACCN / Wangki)"),
                    validationStatus = status,
                    validatedBy = obj.optString("validatedBy", ""),
                    sourceNote = obj.optString("sourceNote", "Importado desde archivo JSON."),
                    isUserAdded = true
                )
            )
        }
        if (toInsert.isNotEmpty()) {
            dao.insertDictionaryEntries(toInsert)
        }
        return toInsert.size
    }
}
