package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

object ValidationStatus {
    const val VERIFICADO_NATIVO = "VERIFICADO_NATIVO"
    const val REFERENCIA_DOCUMENTAL = "REFERENCIA_DOCUMENTAL"
    const val PENDIENTE_REVISION = "PENDIENTE_REVISION"
}

object ConfidenceLevel {
    const val ALTA = "ALTA"
    const val MEDIA = "MEDIA"
    const val VERIFICAR = "VERIFICAR"
}

object LangCode {
    const val SPANISH = "ES"
    const val MISKITO = "MIQ"
}

@Entity(tableName = "translation_history")
data class TranslationHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourceText: String,
    val translatedText: String,
    val sourceLang: String,
    val targetLang: String,
    val confidenceLevel: String = ConfidenceLevel.VERIFICAR,
    val needsNativeVerification: Boolean = true,
    val verificationNote: String = "",
    val pronunciationGuide: String = "",
    val literalBreakdown: String = "",
    val culturalNote: String = "",
    val alternativesJson: String = "[]",
    val isFavorite: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "dictionary_entries")
data class DictionaryEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val miskitoWord: String,
    val spanishTranslation: String,
    val category: String,
    val partOfSpeech: String,
    val pronunciationGuide: String = "",
    val exampleMiskito: String = "",
    val exampleSpanish: String = "",
    val dialect: String = "Estándar (RACCN / Wangki)",
    val validationStatus: String = ValidationStatus.REFERENCIA_DOCUMENTAL,
    val validatedBy: String = "",
    val sourceNote: String = "Vocabulario base documentado (pendiente revisión comunitaria).",
    val isFavorite: Boolean = false,
    val isUserAdded: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)
