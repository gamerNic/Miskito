package com.example.data.ai

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest

private const val TAG = "MiskitoSpeechSvc"
private const val TTS_TIMEOUT_MS = 28_000L

sealed interface SpeechPlaybackState {
    data object Idle : SpeechPlaybackState
    data class Generating(val clipId: String) : SpeechPlaybackState
    data class Playing(val clipId: String, val isAiVoice: Boolean) : SpeechPlaybackState
}

/**
 * Generates natural spoken audio for Miskito (and Spanish dialogues) via Firebase AI Logic
 * using Gemini TTS (`gemini-3.1-flash-tts-preview`) with WAV container conversion and disk caching.
 */
class MiskitoSpeechService(context: Context) {

    private val appContext = context.applicationContext
    private val cacheDir = File(appContext.cacheDir, "miskito_tts").apply { mkdirs() }
    private var mediaPlayer: MediaPlayer? = null

    @OptIn(PublicPreviewAPI::class)
    private fun createTtsModel(voiceName: String) = Firebase.ai.generativeModel(
        modelName = "gemini-3.1-flash-tts-preview",
        generationConfig = generationConfig {
            responseModalities = listOf(ResponseModality.AUDIO)
            speechConfig = SpeechConfig(voice = Voice(voiceName))
        }
    )

    private val miskitoModel by lazy { createTtsModel("Kore") }
    private val spanishModel by lazy { createTtsModel("Aoede") }

    suspend fun synthesizeAndPlay(
        text: String,
        phoneticGuide: String,
        isMiskito: Boolean,
        onStarted: () -> Unit,
        onFinished: () -> Unit
    ) {
        val cleanText = text.trim()
        if (cleanText.isEmpty()) return

        stop()

        val cacheKey = sha256("${if (isMiskito) "miq" else "es"}|$cleanText")
        val cachedFile = File(cacheDir, "$cacheKey.wav")

        val audioFile = if (cachedFile.exists() && cachedFile.length() > 44L) {
            cachedFile
        } else {
            val synthesized = fetchAudioFile(cleanText, phoneticGuide, isMiskito, cachedFile)
            synthesized
        }

        playFile(audioFile, onStarted, onFinished)
    }

    private suspend fun fetchAudioFile(
        text: String,
        phoneticGuide: String,
        isMiskito: Boolean,
        targetFile: File
    ): File {
        val model = if (isMiskito) miskitoModel else spanishModel
        val safeText = text
            .replace(Regex("\\[verificar[^]]*]", RegexOption.IGNORE_CASE), "")
            .trim()
            .ifEmpty { text }

        val prompt = if (isMiskito) {
            val guideLine = if (phoneticGuide.isNotBlank()) {
                "\nGuía de pronunciación silábica aproximada: $phoneticGuide"
            } else {
                ""
            }
            """
            Lee en voz alta únicamente el siguiente texto en idioma Miskito de Nicaragua, con pronunciación clara, pausada y natural (vocales puras /a, i, u/, pausas suaves entre frases, sin explicar nada ni añadir palabras extra):
            $safeText$guideLine
            """.trimIndent()
        } else {
            "Lee en voz alta únicamente el siguiente texto en español centroamericano de forma clara y natural, sin añadir comentarios:\n$safeText"
        }

        val response = withTimeout(TTS_TIMEOUT_MS) {
            model.generateContent(prompt)
        }

        val audioPart = response.candidates.firstOrNull()?.content?.parts
            ?.filterIsInstance<InlineDataPart>()
            ?.firstOrNull { it.mimeType.startsWith("audio/", ignoreCase = true) || it.inlineData.isNotEmpty() }
            ?: throw IllegalStateException("El modelo de voz no devolvió datos de audio.")

        val bytes = audioPart.inlineData
        val mime = audioPart.mimeType.lowercase()

        withContext(Dispatchers.IO) {
            val playableBytes = if (mime.contains("wav") || isWavHeader(bytes)) {
                bytes
            } else if (mime.contains("mp3") || mime.contains("mpeg") || mime.contains("ogg")) {
                bytes
            } else {
                val sampleRate = parseSampleRate(mime) ?: 24_000
                wrapPcmAsWav(bytes, sampleRate = sampleRate, channels = 1, bitsPerSample = 16)
            }
            targetFile.writeBytes(playableBytes)
        }
        return targetFile
    }

    private suspend fun playFile(
        file: File,
        onStarted: () -> Unit,
        onFinished: () -> Unit
    ) {
        withContext(Dispatchers.Main) {
            try {
                releasePlayer()
                val player = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .build()
                    )
                    setDataSource(file.absolutePath)
                    setOnCompletionListener {
                        releasePlayer()
                        onFinished()
                    }
                    setOnErrorListener { _, what, extra ->
                        Log.e(TAG, "MediaPlayer error what=$what extra=$extra")
                        releasePlayer()
                        onFinished()
                        true
                    }
                    prepare()
                    start()
                }
                mediaPlayer = player
                onStarted()
            } catch (e: CancellationException) {
                releasePlayer()
                throw e
            } catch (e: Exception) {
                releasePlayer()
                throw e
            }
        }
    }

    fun stop() {
        releasePlayer()
    }

    fun shutdown() {
        releasePlayer()
    }

    private fun releasePlayer() {
        try {
            mediaPlayer?.let { mp ->
                if (mp.isPlaying) {
                    mp.stop()
                }
                mp.release()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error releasing MediaPlayer", e)
        } finally {
            mediaPlayer = null
        }
    }

    private fun isWavHeader(bytes: ByteArray): Boolean {
        if (bytes.size < 12) return false
        return bytes[0] == 'R'.code.toByte() &&
            bytes[1] == 'I'.code.toByte() &&
            bytes[2] == 'F'.code.toByte() &&
            bytes[3] == 'F'.code.toByte() &&
            bytes[8] == 'W'.code.toByte() &&
            bytes[9] == 'A'.code.toByte() &&
            bytes[10] == 'V'.code.toByte() &&
            bytes[11] == 'E'.code.toByte()
    }

    private fun parseSampleRate(mimeType: String): Int? {
        val match = Regex("rate=(\\d+)").find(mimeType)
        return match?.groupValues?.getOrNull(1)?.toIntOrNull()
    }

    private fun wrapPcmAsWav(
        pcmData: ByteArray,
        sampleRate: Int,
        channels: Int,
        bitsPerSample: Int
    ): ByteArray {
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val blockAlign = channels * bitsPerSample / 8
        val dataSize = pcmData.size
        val totalDataLen = dataSize + 36

        val out = ByteArrayOutputStream(44 + dataSize)
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(totalDataLen)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16) // PCM chunk size
            putShort(1) // AudioFormat 1 = PCM
            putShort(channels.toShort())
            putInt(sampleRate)
            putInt(byteRate)
            putShort(blockAlign.toShort())
            putShort(bitsPerSample.toShort())
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(dataSize)
        }
        out.write(header.array())
        out.write(pcmData)
        return out.toByteArray()
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.take(12).joinToString("") { "%02x".format(it) }
    }
}
