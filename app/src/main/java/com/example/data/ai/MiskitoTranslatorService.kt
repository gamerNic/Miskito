package com.example.data.ai

import android.util.Log
import com.example.data.local.ConfidenceLevel
import com.example.data.local.DictionaryEntryEntity
import com.example.data.local.LangCode
import com.example.data.local.ValidationStatus
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "MiskitoTranslatorSvc"
private const val PRIMARY_TIMEOUT_MS = 28_000L
private const val FALLBACK_TIMEOUT_MS = 32_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

data class TranslationResult(
    val translation: String,
    val confidenceLevel: String,
    val needsNativeVerification: Boolean,
    val verificationReason: String,
    val pronunciationGuide: String,
    val literalBreakdown: String,
    val culturalNote: String,
    val alternatives: List<String>
)

data class ConversationContextTurn(
    val speakerLang: String,
    val originalText: String,
    val translatedText: String
)

class MiskitoTranslatorService {

    private val translationSchema = Schema.obj(
        properties = mapOf(
            "translation" to Schema.string(
                description = "Traducción completa (palabra larga, frase, párrafo o conversación completa conservando saltos de línea y etiquetas de hablante). Nunca inventes palabras Miskitas."
            ),
            "confidenceLevel" to Schema.enumeration(
                values = listOf(ConfidenceLevel.ALTA, ConfidenceLevel.MEDIA, ConfidenceLevel.VERIFICAR),
                description = "ALTA solo para vocabulario y estructuras miskitas muy seguras; MEDIA para frases compuestas o diálogos con ligera variación dialectal; VERIFICAR cuando haya dudas, vocabulario ausente o riesgo de imprecisión."
            ),
            "needsNativeVerification" to Schema.boolean(
                description = "true cuando la traducción necesita revisión por una persona hablante nativa de Miskito de Nicaragua."
            ),
            "verificationReason" to Schema.string(
                description = "Explicación clara y honesta en español sobre la certeza y qué partes debería verificar un hablante nativo."
            ),
            "pronunciationGuide" to Schema.string(
                description = "Guía fonética aproximada en sílabas legibles en español para pronunciar la traducción Miskita (o el texto original Miskito si se traduce al español). Si es conversación larga, conserva las líneas."
            ),
            "literalBreakdown" to Schema.string(
                description = "Desglose breve palabra por palabra, por oración o por turno de diálogo para ayudar a comprender la estructura gramatical Miskita."
            ),
            "culturalNote" to Schema.string(
                description = "Nota útil sobre gramática Miskita (orden SOV, posposiciones, plural 'nani', inclusivo 'yawan' vs exclusivo 'yang nani') o cortesía conversacional de la Costa Caribe de Nicaragua."
            ),
            "alternatives" to Schema.array(
                items = Schema.string(),
                description = "Hasta 3 formas alternativas documentadas o expresiones equivalentes si existen; lista vacía si no hay."
            )
        )
    )

    private val systemPrompt = content {
        text(
            """
            Eres un lingüista asistente especializado en el idioma Miskito de Nicaragua (Costa Caribe Norte / RACCN, río Wangki y regiones costeras) y en español.
            Tu misión es ayudar a las personas a aprender, comprender y traducir con respeto y precisión entre Español y Miskito: palabras cortas, palabras largas o compuestas, frases, textos extensos y conversaciones completas.

            REGLAS FUNDAMENTALES (INQUEBRANTABLES):
            1. NUNCA inventes palabras Miskitas, raíces falsas ni sufijos imaginarios.
            2. NUNCA presentes traducciones dudosas, incompletas o inciertas como si fueran totalmente correctas.
            3. Cuando no exista suficiente certeza sobre una palabra larga, término técnico, modismo, conjugación verbal o expresión de diálogo, establece obligatoriamente:
               - confidenceLevel: "VERIFICAR"
               - needsNativeVerification: true
               - Explica claramente en verificationReason qué parte exacta necesita ser revisada por una persona hablante nativa de Miskito en Nicaragua.
               - Para términos desconocidos, usa una marca explícita como "[verificar en Miskito: término]" en lugar de inventar una palabra.
            4. Respeta la gramática auténtica del Miskito:
               - Orden típico Sujeto - Objeto - Verbo (SOV).
               - Uso de posposiciones (como 'ra', 'wina', 'wal') en lugar de preposiciones.
               - Plural con la partícula pospuesta 'nani'.
               - Distinción entre 'yawan' (nosotros inclusivo) y 'yang nani' (nosotros exclusivo).
               - Uso correcto de préstamos históricamente integrados en la comunidad (ej. 'tingki', 'bip') solo cuando sean reales.
            5. Si recibes una CONVERSACIÓN o diálogo con varios turnos (por ejemplo "Ana: ...", "Carlos: ..." o saltos de línea), traduce TODOS los turnos manteniendo exactamente la estructura de diálogo, las etiquetas de quién habla, el tono natural y la coherencia entre preguntas y respuestas.
            6. Si recibes una PALABRA LARGA o texto extenso, tradúcelo completo sin resumir ni omitir oraciones.
            7. Si en el mensaje del usuario se incluye un glosario del diccionario local de la app, prioriza especialmente las entradas marcadas como VERIFICADO_NATIVO.
            8. Responde siempre en español en las notas, razones y desgloses.
            """.trimIndent()
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = translationSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400; LOW minimizes latency safely.
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun translate(
        sourceText: String,
        sourceLang: String,
        targetLang: String,
        matchingGlossary: List<DictionaryEntryEntity>,
        recentDialogue: List<ConversationContextTurn> = emptyList(),
        onProgress: (Boolean) -> Unit = {}
    ): TranslationResult {
        val fromName = if (sourceLang == LangCode.SPANISH) "Español" else "Miskito"
        val toName = if (targetLang == LangCode.SPANISH) "Español" else "Miskito"

        val glossarySection = if (matchingGlossary.isNotEmpty()) {
            val lines = matchingGlossary.take(15).joinToString("\n") { entry ->
                val tag = when (entry.validationStatus) {
                    ValidationStatus.VERIFICADO_NATIVO -> "VERIFICADO_NATIVO"
                    ValidationStatus.REFERENCIA_DOCUMENTAL -> "REFERENCIA_DOCUMENTAL"
                    else -> "PENDIENTE_REVISION"
                }
                "- ${entry.miskitoWord} = ${entry.spanishTranslation} [$tag]"
            }
            "\nGlosario local relevante (prioriza VERIFICADO_NATIVO):\n$lines\n"
        } else {
            ""
        }

        val dialogueContext = if (recentDialogue.isNotEmpty()) {
            val turns = recentDialogue.takeLast(4).joinToString("\n") { turn ->
                val dir = if (turn.speakerLang == LangCode.SPANISH) "ES→MIQ" else "MIQ→ES"
                "- [$dir] ${turn.originalText} => ${turn.translatedText}"
            }
            "\nContexto previo de la conversación (mantén coherencia de pronombres y tema):\n$turns\n"
        } else {
            ""
        }

        val looksLikeMultiLine = sourceText.contains("\n") && sourceText.lines().count { it.isNotBlank() } >= 2
        val modeHint = when {
            recentDialogue.isNotEmpty() -> "Este es el siguiente turno de una conversación en vivo. Tradúcelo de forma natural y conversacional."
            looksLikeMultiLine -> "Este texto contiene varias líneas o una conversación. Traduce cada línea/turno completo conservando los saltos de línea y nombres de hablantes."
            sourceText.length >= 160 -> "Este es un texto largo. Tradúcelo completo sin omitir ideas ni oraciones."
            else -> "Traduce de forma precisa respetando la gramática Miskita."
        }

        val prompt = """
            Traduce el siguiente texto de $fromName a $toName.
            $modeHint
            $glossarySection$dialogueContext
            Texto a traducir:
            \"\"\"
            $sourceText
            \"\"\"
        """.trimIndent()

        val rawJson = runWithFallback { model ->
            val buffer = StringBuilder()
            var receivedText = false
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    if (!receivedText) {
                        receivedText = true
                        onProgress(true)
                    }
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("El modelo devolvió una respuesta vacía.")
        }

        val json = JSONObject(rawJson)
        val alternativesJson = json.optJSONArray("alternatives")
        val alternatives = buildList {
            if (alternativesJson != null) {
                for (i in 0 until alternativesJson.length()) {
                    val item = alternativesJson.optString(i).trim()
                    if (item.isNotEmpty()) add(item)
                }
            }
        }

        val confidence = json.optString("confidenceLevel", ConfidenceLevel.VERIFICAR).uppercase()
        val needsVerification = json.optBoolean("needsNativeVerification", true) ||
            confidence == ConfidenceLevel.VERIFICAR

        return TranslationResult(
            translation = json.optString("translation", "").trim(),
            confidenceLevel = when (confidence) {
                ConfidenceLevel.ALTA -> ConfidenceLevel.ALTA
                ConfidenceLevel.MEDIA -> ConfidenceLevel.MEDIA
                else -> ConfidenceLevel.VERIFICAR
            },
            needsNativeVerification = needsVerification,
            verificationReason = json.optString("verificationReason", "").trim(),
            pronunciationGuide = json.optString("pronunciationGuide", "").trim(),
            literalBreakdown = json.optString("literalBreakdown", "").trim(),
            culturalNote = json.optString("culturalNote", "").trim(),
            alternatives = alternatives
        )
    }
}
