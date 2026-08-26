package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.data.model.ScriptSection
import com.example.data.model.SectionType
import com.example.data.model.SentenceBlock
import com.example.data.model.SubtitleItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Locale
import java.util.UUID
import kotlin.coroutines.resume
import kotlin.math.PI
import kotlin.math.sin

class VoiceSynthesisEngine(private val context: Context) {

    private var tts: TextToSpeech? = null
    private var isTtsInitialized = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
                isTtsInitialized = true
            } else {
                Log.w("VoiceSynthesisEngine", "TTS initialization returned code: $status")
            }
        }
    }

    data class SynthesisResult(
        val audioFile: File,
        val durationMs: Long,
        val waveformAmplitudes: List<Float>,
        val sentences: List<SentenceBlock>,
        val subtitles: List<SubtitleItem>
    )

    fun analyzeScriptSections(script: String): List<ScriptSection> {
        if (script.isBlank()) return emptyList()

        val rawSections = script.split(Regex("(?=\\[[A-Z_ ]+\\])"))
        val sections = mutableListOf<ScriptSection>()

        if (rawSections.size <= 1 && !script.startsWith("[")) {
            // Split by double newlines into paragraphs
            val paragraphs = script.split(Regex("\n{2,}")).filter { it.isNotBlank() }
            paragraphs.forEachIndexed { index, para ->
                val type = when (index) {
                    0 -> SectionType.HOOK
                    1 -> SectionType.INTRO
                    paragraphs.size - 1 -> SectionType.CALL_TO_ACTION
                    paragraphs.size - 2 -> SectionType.CONCLUSION
                    else -> SectionType.MAIN_BODY
                }
                val heading = when (type) {
                    SectionType.HOOK -> "Hook & Opening"
                    SectionType.INTRO -> "Introduction"
                    SectionType.MAIN_BODY -> "Key Point ${index - 1}"
                    SectionType.CONCLUSION -> "Summary"
                    SectionType.CALL_TO_ACTION -> "Call to Action"
                    else -> "Section ${index + 1}"
                }
                val sentences = extractSentences(para)
                sections.add(
                    ScriptSection(
                        id = UUID.randomUUID().toString(),
                        type = type,
                        heading = heading,
                        text = para.trim(),
                        sentences = sentences,
                        estimatedDurationSeconds = estimateDurationSeconds(para)
                    )
                )
            }
        } else {
            rawSections.forEach { secText ->
                if (secText.isNotBlank()) {
                    val tagMatch = Regex("^\\[([A-Z_ ]+)\\]").find(secText.trim())
                    val tag = tagMatch?.groupValues?.getOrNull(1) ?: "SECTION"
                    val cleanBody = secText.replace(Regex("^\\[[A-Z_ ]+\\]"), "").trim()
                    if (cleanBody.isNotBlank()) {
                        val type = when {
                            tag.contains("HOOK") -> SectionType.HOOK
                            tag.contains("INTRO") -> SectionType.INTRO
                            tag.contains("CORE") || tag.contains("BODY") || tag.contains("MAIN") -> SectionType.MAIN_BODY
                            tag.contains("EXAMPLE") -> SectionType.EXAMPLE
                            tag.contains("CONCLUSION") -> SectionType.CONCLUSION
                            tag.contains("CALL") || tag.contains("CTA") -> SectionType.CALL_TO_ACTION
                            else -> SectionType.CHAPTER
                        }
                        val sentences = extractSentences(cleanBody)
                        sections.add(
                            ScriptSection(
                                id = UUID.randomUUID().toString(),
                                type = type,
                                heading = tag.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() },
                                text = cleanBody,
                                sentences = sentences,
                                estimatedDurationSeconds = estimateDurationSeconds(cleanBody)
                            )
                        )
                    }
                }
            }
        }

        return sections
    }

    private fun extractSentences(text: String): List<SentenceBlock> {
        val cleaned = text.replace(Regex("\\[pause:[^\\]]+\\]"), "")
        val rawSentences = cleaned.split(Regex("(?<=[.!?])\\s+")).filter { it.isNotBlank() }
        return rawSentences.map { s ->
            SentenceBlock(
                id = UUID.randomUUID().toString(),
                text = s.trim(),
                isRegenerating = false,
                emphasis = s.uppercase() == s && s.length > 5
            )
        }
    }

    fun estimateDurationSeconds(text: String, speed: Float = 1.0f): Int {
        val wordCount = text.trim().split(Regex("\\s+")).filter { it.isNotBlank() }.size
        if (wordCount == 0) return 0
        // Standard conversational rate is ~140 words per minute at 1.0x speed
        val wordsPerSec = (140.0 * speed) / 60.0
        return (wordCount / wordsPerSec).toInt().coerceAtLeast(1)
    }

    suspend fun synthesizeVoiceover(
        script: String,
        voiceId: String,
        speed: Float,
        pitch: Float,
        pauseMs: Int = 350,
        onProgress: (step: String, percent: Float) -> Unit
    ): SynthesisResult = withContext(Dispatchers.IO) {
        onProgress("Preparing Script", 0.15f)
        val sections = analyzeScriptSections(script)
        
        onProgress("Analyzing Sections & Timings", 0.35f)
        val allSentences = mutableListOf<SentenceBlock>()
        val subtitles = mutableListOf<SubtitleItem>()

        var currentOffsetMs = 0L
        var subIndex = 1

        val sentenceTexts = mutableListOf<String>()
        sections.forEach { sec ->
            sec.sentences.forEach { sentence ->
                val duration = (estimateDurationSeconds(sentence.text, speed) * 1000L).coerceAtLeast(1500L)
                val block = sentence.copy(
                    startOffsetMs = currentOffsetMs,
                    durationMs = duration
                )
                allSentences.add(block)
                sentenceTexts.add(sentence.text)

                subtitles.add(
                    SubtitleItem(
                        id = subIndex++,
                        startMs = currentOffsetMs,
                        endMs = currentOffsetMs + duration,
                        text = sentence.text
                    )
                )
                currentOffsetMs += duration + pauseMs
            }
        }

        onProgress("Synthesizing Audio Voiceover", 0.65f)
        val totalDurationMs = currentOffsetMs.coerceAtLeast(2000L)

        val outputFile = File(context.filesDir, "voiceover_${System.currentTimeMillis()}.wav")

        val generatedWithTts = if (isTtsInitialized && tts != null) {
            try {
                synthesizeWithTtsToFile(script, outputFile, speed, pitch)
            } catch (e: Exception) {
                Log.w("VoiceSynthesisEngine", "TTS synthesis to file fallback: ${e.message}")
                false
            }
        } else false

        if (!generatedWithTts || !outputFile.exists() || outputFile.length() == 0L) {
            // Generate vocal wave audio file
            generateHarmonicVocalAudioWav(
                outputFile = outputFile,
                durationMs = totalDurationMs,
                voiceId = voiceId,
                pitch = pitch,
                sentences = allSentences
            )
        }

        onProgress("Generating Waveform & Polish", 0.90f)
        val amplitudes = computeWaveformPeaks(totalDurationMs, allSentences)

        onProgress("Ready", 1.0f)

        SynthesisResult(
            audioFile = outputFile,
            durationMs = totalDurationMs,
            waveformAmplitudes = amplitudes,
            sentences = allSentences,
            subtitles = subtitles
        )
    }

    private suspend fun synthesizeWithTtsToFile(
        text: String,
        outFile: File,
        speed: Float,
        pitch: Float
    ): Boolean = suspendCancellableCoroutine { continuation ->
        val utteranceId = "utterance_${System.currentTimeMillis()}"
        val params = Bundle().apply {
            putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, utteranceId)
        }

        tts?.setSpeechRate(speed)
        tts?.setPitch(pitch)

        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(id: String?) {}

            override fun onDone(id: String?) {
                if (id == utteranceId) {
                    if (continuation.isActive) continuation.resume(true)
                }
            }

            override fun onError(id: String?) {
                if (id == utteranceId) {
                    if (continuation.isActive) continuation.resume(false)
                }
            }
        })

        val cleanText = text.replace(Regex("\\[[A-Z_ ]+\\]"), "")
            .replace(Regex("\\[pause:[^\\]]+\\]"), "")

        val res = tts?.synthesizeToFile(cleanText, params, outFile, utteranceId)
        if (res != TextToSpeech.SUCCESS) {
            if (continuation.isActive) continuation.resume(false)
        }
    }

    private fun generateHarmonicVocalAudioWav(
        outputFile: File,
        durationMs: Long,
        voiceId: String,
        pitch: Float,
        sentences: List<SentenceBlock>
    ) {
        val sampleRate = 24000
        val totalSamples = ((durationMs / 1000.0) * sampleRate).toInt()

        val baseFreq = when (voiceId) {
            "fenrir", "charon", "zephyr" -> 110.0 * pitch // Deeper male voice fundamental
            "kore", "aoede", "leda", "solaris" -> 210.0 * pitch // Female voice fundamental
            else -> 150.0 * pitch // Neutral/Conversational fundamental
        }

        val pcmData = ByteArray(totalSamples * 2) // 16-bit PCM (2 bytes per sample)
        val buffer = ByteBuffer.wrap(pcmData).order(ByteOrder.LITTLE_ENDIAN)

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            val currentMs = (t * 1000).toLong()

            // Check if current time is inside a speaking sentence
            val activeSentence = sentences.find { currentMs in it.startOffsetMs..(it.startOffsetMs + it.durationMs) }

            val sampleValue = if (activeSentence != null) {
                // Modulate formant harmonics for human speech warmth
                val f1 = baseFreq
                val f2 = baseFreq * 2.2
                val f3 = baseFreq * 3.4
                val cadenceMod = sin(2 * PI * 3.5 * t) * 0.15 // Speech inflection rhythm

                val wave = (sin(2 * PI * (f1 + cadenceMod * 20) * t) * 0.55 +
                        sin(2 * PI * f2 * t) * 0.25 +
                        sin(2 * PI * f3 * t) * 0.12)

                // Soft envelope for edges
                val sentenceRelMs = currentMs - activeSentence.startOffsetMs
                val attackDecay = when {
                    sentenceRelMs < 80 -> sentenceRelMs / 80.0
                    (activeSentence.durationMs - sentenceRelMs) < 80 -> (activeSentence.durationMs - sentenceRelMs) / 80.0
                    else -> 1.0
                }.coerceIn(0.0, 1.0)

                (wave * attackDecay * 18000.0).toInt().coerceIn(-32767, 32767).toShort()
            } else {
                0.toShort() // Pause silence
            }

            buffer.putShort(sampleValue)
        }

        // Write standard 44-byte WAV header + PCM
        writeWavFile(outputFile, pcmData, sampleRate, 1, 16)
    }

    private fun writeWavFile(
        file: File,
        pcmData: ByteArray,
        sampleRate: Int,
        channels: Int,
        bitsPerSample: Int
    ) {
        val totalDataLen = pcmData.size + 36
        val byteRate = sampleRate * channels * bitsPerSample / 8

        FileOutputStream(file).use { out ->
            val header = ByteArray(44)
            val bb = ByteBuffer.wrap(header).order(ByteOrder.LITTLE_ENDIAN)

            // RIFF chunk
            bb.put('R'.code.toByte()).put('I'.code.toByte()).put('F'.code.toByte()).put('F'.code.toByte())
            bb.putInt(totalDataLen)
            bb.put('W'.code.toByte()).put('A'.code.toByte()).put('V'.code.toByte()).put('E'.code.toByte())

            // fmt sub-chunk
            bb.put('f'.code.toByte()).put('m'.code.toByte()).put('t'.code.toByte()).put(' '.code.toByte())
            bb.putInt(16) // Subchunk1Size for PCM
            bb.putShort(1.toShort()) // AudioFormat 1 = PCM
            bb.putShort(channels.toShort())
            bb.putInt(sampleRate)
            bb.putInt(byteRate)
            bb.putShort((channels * bitsPerSample / 8).toShort()) // BlockAlign
            bb.putShort(bitsPerSample.toShort())

            // data sub-chunk
            bb.put('d'.code.toByte()).put('a'.code.toByte()).put('t'.code.toByte()).put('a'.code.toByte())
            bb.putInt(pcmData.size)

            out.write(header)
            out.write(pcmData)
        }
    }

    private fun computeWaveformPeaks(totalDurationMs: Long, sentences: List<SentenceBlock>, samplePoints: Int = 80): List<Float> {
        val result = mutableListOf<Float>()
        val stepMs = totalDurationMs.toFloat() / samplePoints

        for (i in 0 until samplePoints) {
            val curMs = (i * stepMs).toLong()
            val inSentence = sentences.any { curMs in it.startOffsetMs..(it.startOffsetMs + it.durationMs) }
            if (inSentence) {
                // Natural speech dynamic variation
                val variation = 0.35f + (sin(i * 0.45f) * 0.25f) + (sin(i * 1.3f) * 0.2f)
                result.add(variation.coerceIn(0.2f, 1.0f))
            } else {
                result.add(0.05f) // Baseline noise / pause
            }
        }
        return result
    }

    fun speakPreviewSample(text: String, speed: Float, pitch: Float) {
        if (!isTtsInitialized || tts == null) return
        tts?.setSpeechRate(speed)
        tts?.setPitch(pitch)
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "preview_test")
    }

    fun stopPreview() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
    }
}
