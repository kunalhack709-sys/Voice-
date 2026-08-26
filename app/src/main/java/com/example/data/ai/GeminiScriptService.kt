package com.example.data.ai

import android.util.Log
import com.example.BuildConfig
import com.example.data.model.ChapterMark
import com.example.data.model.YouTubeMetadata
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class GeminiScriptService {

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(45, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(45, TimeUnit.SECONDS)
        .build()

    private val apiKey: String
        get() = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

    private suspend fun callGeminiApi(prompt: String, systemInstruction: String? = null): String = withContext(Dispatchers.IO) {
        val currentKey = apiKey
        if (currentKey.isBlank() || currentKey == "MY_GEMINI_API_KEY") {
            throw IllegalStateException("API_KEY_NOT_CONFIGURED")
        }

        val jsonBody = JSONObject()
        val contentsArray = JSONArray()
        val contentObj = JSONObject()
        val partsArray = JSONArray()
        val textPart = JSONObject().put("text", prompt)
        partsArray.put(textPart)
        contentObj.put("parts", partsArray)
        contentsArray.put(contentObj)
        jsonBody.put("contents", contentsArray)

        if (!systemInstruction.isNullOrBlank()) {
            val sysObj = JSONObject()
            val sysParts = JSONArray()
            sysParts.put(JSONObject().put("text", systemInstruction))
            sysObj.put("parts", sysParts)
            jsonBody.put("systemInstruction", sysObj)
        }

        val genConfig = JSONObject()
        genConfig.put("temperature", 0.7)
        genConfig.put("topP", 0.95)
        jsonBody.put("generationConfig", genConfig)

        val mediaType = "application/json; charset=utf-8".toMediaType()
        val requestBody = jsonBody.toString().toRequestBody(mediaType)

        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$currentKey"

        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .build()

        val response = okHttpClient.newCall(request).execute()
        val responseString = response.body?.string() ?: ""

        if (!response.isSuccessful) {
            Log.e("GeminiScriptService", "Error response: $responseString")
            throw RuntimeException("Gemini API Error (${response.code}): $responseString")
        }

        val responseJson = JSONObject(responseString)
        val candidates = responseJson.optJSONArray("candidates")
        if (candidates != null && candidates.length() > 0) {
            val candidate = candidates.getJSONObject(0)
            val content = candidate.optJSONObject("content")
            val parts = content?.optJSONArray("parts")
            if (parts != null && parts.length() > 0) {
                return@withContext parts.getJSONObject(0).optString("text", "")
            }
        }
        return@withContext ""
    }

    suspend fun generateScriptFromTopic(
        topic: String,
        style: String,
        targetDurationSeconds: Int = 180
    ): Result<String> = runCatching {
        val wordEstimate = (targetDurationSeconds / 60.0 * 140).toInt()
        val prompt = """
            Create a structured YouTube video narration script about: "$topic".
            Target style: $style.
            Target word count: ~$wordEstimate words (approx ${targetDurationSeconds} seconds speaking time).
            
            Structure the script with clear sections:
            [HOOK] - A high-retention opening 1-2 punchy sentences that stop the scroll.
            [INTRO] - Quick setup, why the viewer should care, and roadmap.
            [CORE EXPLANATION] - 3 to 4 clear, compelling talking points explained in conversational spoken language.
            [EXAMPLES & ANALOGIES] - Real world easy-to-visualize analogies.
            [CONCLUSION] - Concise takeaway summary.
            [CALL TO ACTION] - Subscribe and comment prompt.
            
            Write ONLY the spoken narration text. Avoid stage directions like [camera zooms in] unless it is audio cues like [pause]. Use natural speech phrasing with contractions.
        """.trimIndent()

        val systemPrompt = "You are an elite YouTube scriptwriter and vocal pacing director with millions of channel subscribers."
        
        try {
            val result = callGeminiApi(prompt, systemPrompt)
            if (result.isNotBlank()) result else generateLocalFallbackScript(topic, style)
        } catch (e: Exception) {
            Log.w("GeminiScriptService", "Fallback to local rule-based generation: ${e.message}")
            generateLocalFallbackScript(topic, style)
        }
    }

    suspend fun rewriteForNaturalNarration(script: String): Result<String> = runCatching {
        val prompt = """
            Rewrite the following text into spoken-word YouTube narration.
            Rules:
            1. Replace robotic or essay-style phrases with punchy, conversational spoken cadence.
            2. Break long sentences into natural breath groups.
            3. Use active voice, contractions (e.g. "it is" -> "it's"), and rhetorical questions to hold attention.
            4. Keep all original facts and core meaning intact.
            
            Original Text:
            $script
        """.trimIndent()
        
        try {
            val result = callGeminiApi(prompt)
            if (result.isNotBlank()) result else fallbackSpeechOptimize(script)
        } catch (e: Exception) {
            fallbackSpeechOptimize(script)
        }
    }

    suspend fun removeRepetitionAndGrammar(script: String): Result<String> = runCatching {
        val prompt = """
            Review the following YouTube script:
            1. Remove redundant sentences, filler words ("basically", "so yeah", repetitive adjectives).
            2. Fix grammatical errors while maintaining a friendly conversational tone.
            3. Smooth out transitions between points.
            
            Script:
            $script
        """.trimIndent()

        try {
            val result = callGeminiApi(prompt)
            if (result.isNotBlank()) result else script.trim()
        } catch (e: Exception) {
            script.trim()
        }
    }

    suspend fun generateHooks(topicOrScript: String): Result<List<String>> = runCatching {
        val prompt = """
            Generate 5 viral, high-retention YouTube opening hooks (first 5-10 seconds) for this topic/script:
            "$topicOrScript"
            
            Provide:
            1. The Curiosiy Gap Hook
            2. The Direct Bold Claim Hook
            3. The Relatable Pain Point Hook
            4. The Counter-Intuitive Mystery Hook
            5. The Fast-Action Story Hook
            
            Return each hook on a separate line starting with a number.
        """.trimIndent()

        try {
            val result = callGeminiApi(prompt)
            parseNumberedList(result).ifEmpty {
                listOf(
                    "Most people get this completely wrong, but here is what actually happens...",
                    "If you only remember one thing about $topicOrScript, make it this.",
                    "What if everything you were told about this was only half the story?",
                    "In the next 60 seconds, you'll understand this better than 90% of people.",
                    "Here's the shocking truth that nobody is talking about."
                )
            }
        } catch (e: Exception) {
            listOf(
                "Most people get this completely wrong, but here is what actually happens...",
                "If you only remember one thing about $topicOrScript, make it this.",
                "What if everything you were told about this was only half the story?",
                "In the next 60 seconds, you'll understand this better than 90% of people.",
                "Here's the shocking truth that nobody is talking about."
            )
        }
    }

    suspend fun convertToShortsScript(script: String, targetSeconds: Int = 50): Result<String> = runCatching {
        val wordTarget = (targetSeconds * 2.4).toInt()
        val prompt = """
            Convert this script into a 9:16 YouTube Shorts script under $targetSeconds seconds (~$wordTarget words max).
            Rules:
            - Instant zero-fluff opening hook.
            - Fast, dynamic information delivery.
            - High-retention loop ending (ending line seamlessly leads back to opening hook).
            
            Original:
            $script
        """.trimIndent()

        try {
            val result = callGeminiApi(prompt)
            if (result.isNotBlank()) result else fallbackShortsScript(script)
        } catch (e: Exception) {
            fallbackShortsScript(script)
        }
    }

    suspend fun addNaturalPausesAndEmphasis(script: String): Result<String> = runCatching {
        val prompt = """
            Take this script and add natural speech pause tags and emphasis markers for text-to-speech narration:
            - Use [pause: 400ms] for dramatic beat pauses.
            - Use [pause: 800ms] between major section transitions.
            - Capitalize words that need vocal emphasis.
            
            Script:
            $script
        """.trimIndent()

        try {
            val result = callGeminiApi(prompt)
            if (result.isNotBlank()) result else fallbackAddPauses(script)
        } catch (e: Exception) {
            fallbackAddPauses(script)
        }
    }

    suspend fun generateYouTubeMetadata(script: String, topic: String): Result<YouTubeMetadata> = runCatching {
        val prompt = """
            Analyze this YouTube script and generate complete production metadata.
            Topic: $topic
            Script: $script
            
            Return JSON format with the following keys:
            {
              "titles": ["5 clickable, high CTR title suggestions"],
              "description": "Engaging description with timestamps and links placeholders",
              "chapters": [
                 {"timestamp": "00:00", "title": "Hook & Intro"},
                 {"timestamp": "00:45", "title": "Key Concept"},
                 {"timestamp": "01:30", "title": "Deep Dive"},
                 {"timestamp": "02:15", "title": "Summary & Next Steps"}
              ],
              "tags": ["tag1", "tag2", "tag3", "tag4", "tag5", "tag6", "tag7", "tag8"],
              "hashtags": ["#tag1", "#tag2", "#tag3", "#tag4"],
              "thumbnailHooks": ["3-4 word punchy thumbnail text lines"],
              "shortDescription": "2-sentence summary for Shorts/community",
              "pinnedComment": "Question to spark viewer comments in top pinned comment"
            }
            Respond with ONLY the JSON object.
        """.trimIndent()

        try {
            val response = callGeminiApi(prompt)
            val cleanJson = response.substringAfter("{").substringBeforeLast("}")
            val json = JSONObject("{$cleanJson}")
            
            val titlesList = mutableListOf<String>()
            val titlesJson = json.optJSONArray("titles")
            if (titlesJson != null) {
                for (i in 0 until titlesJson.length()) {
                    titlesList.add(titlesJson.getString(i))
                }
            }

            val chaptersList = mutableListOf<ChapterMark>()
            val chaptersJson = json.optJSONArray("chapters")
            if (chaptersJson != null) {
                for (i in 0 until chaptersJson.length()) {
                    val cObj = chaptersJson.getJSONObject(i)
                    chaptersList.add(ChapterMark(cObj.optString("timestamp", "00:00"), cObj.optString("title", "Chapter")))
                }
            }

            val tagsList = mutableListOf<String>()
            val tagsJson = json.optJSONArray("tags")
            if (tagsJson != null) {
                for (i in 0 until tagsJson.length()) {
                    tagsList.add(tagsJson.getString(i))
                }
            }

            val hashtagsList = mutableListOf<String>()
            val hashJson = json.optJSONArray("hashtags")
            if (hashJson != null) {
                for (i in 0 until hashJson.length()) {
                    hashtagsList.add(hashJson.getString(i))
                }
            }

            val thumbnailList = mutableListOf<String>()
            val thumbJson = json.optJSONArray("thumbnailHooks")
            if (thumbJson != null) {
                for (i in 0 until thumbJson.length()) {
                    thumbnailList.add(thumbJson.getString(i))
                }
            }

            YouTubeMetadata(
                titles = if (titlesList.isNotEmpty()) titlesList else fallbackTitles(topic),
                description = json.optString("description", "In this video, we break down $topic step-by-step."),
                chapters = if (chaptersList.isNotEmpty()) chaptersList else fallbackChapters(),
                tags = if (tagsList.isNotEmpty()) tagsList else fallbackTags(topic),
                hashtags = if (hashtagsList.isNotEmpty()) hashtagsList else listOf("#$topic", "#YouTubeCreator", "#ViralGuide", "#TechExplained"),
                thumbnailHooks = if (thumbnailList.isNotEmpty()) thumbnailList else listOf("DON'T MISS THIS", "THE SECRET REVEALED", "HOW IT REALLY WORKS"),
                shortDescription = json.optString("shortDescription", "Quick breakdown of $topic you need to know."),
                pinnedComment = json.optString("pinnedComment", "What was your biggest takeaway from this video? Let me know below!")
            )
        } catch (e: Exception) {
            fallbackMetadata(topic, script)
        }
    }

    // --- Fallbacks for offline / missing key resilience ---

    private fun generateLocalFallbackScript(topic: String, style: String): String {
        return """
[HOOK]
Have you ever wondered how $topic actually works behind the scenes? What most people think is only half the story.

[INTRO]
Welcome back, creators! In today's video, we are breaking down $topic in plain English so you can master the concept in minutes.

[CORE EXPLANATION]
At its foundation, it all comes down to three key mechanisms. 
First, the core system processes signals in real time, filtering out noise and prioritizing high-value information. 
Second, it utilizes intelligent feedback loops to adapt instantly to new conditions.
Third, and most importantly, everything is synchronized across layers to deliver seamless performance without lag.

[EXAMPLES & ANALOGIES]
Think of it like an orchestra director. Instead of playing every single instrument alone, it coordinates every section so they hit the exact notes in perfect harmony.

[CONCLUSION]
When you put these components together, $topic transforms from a complex mystery into an intuitive, powerful tool you can rely on every single day.

[CALL TO ACTION]
If you found this breakdown valuable, smash that like button, subscribe for weekly creator guides, and let me know your favorite part down in the comments!
        """.trimIndent()
    }

    private fun fallbackSpeechOptimize(script: String): String {
        return script
            .replace("do not", "don't")
            .replace("cannot", "can't")
            .replace("it is", "it's")
            .replace("we will", "we'll")
            .replace("you will", "you'll")
            .replace("they are", "they're")
            .replace("Furthermore,", "Also,")
            .replace("Consequently,", "Because of that,")
            .replace("In order to", "To")
    }

    private fun fallbackShortsScript(script: String): String {
        val sentences = script.split(Regex("[.!?]\\s+")).filter { it.isNotBlank() }
        val topSentences = sentences.take(4).joinToString(". ")
        return "Wait! Did you know this? $topSentences. Hit subscribe before you scroll away!"
    }

    private fun fallbackAddPauses(script: String): String {
        return script.replace("\n\n", " [pause: 600ms]\n\n")
            .replace("! ", "! [pause: 300ms] ")
            .replace("? ", "? [pause: 400ms] ")
    }

    private fun parseNumberedList(text: String): List<String> {
        return text.lines()
            .map { it.trim() }
            .filter { it.matches(Regex("^[0-9]+[.)]\\s+.*")) }
            .map { it.replaceFirst(Regex("^[0-9]+[.)]\\s+"), "") }
            .filter { it.isNotBlank() }
    }

    private fun fallbackTitles(topic: String): List<String> {
        val t = topic.ifBlank { "YouTube Secrets" }
        return listOf(
            "How $t REALLY Works (Beginner's Guide)",
            "Stop Doing This! The Truth About $t",
            "$t Explained in 3 Minutes",
            "The Ultimate Guide to $t (2026 Edition)",
            "Why Everyone is Wrong About $t"
        )
    }

    private fun fallbackChapters(): List<ChapterMark> {
        return listOf(
            ChapterMark("00:00", "Hook & Introduction"),
            ChapterMark("00:45", "The Core Problem"),
            ChapterMark("01:30", "The Breakthrough Explanation"),
            ChapterMark("02:15", "Real World Example"),
            ChapterMark("03:00", "Final Takeaways & Next Steps")
        )
    }

    private fun fallbackTags(topic: String): List<String> {
        val t = topic.lowercase().replace(" ", "")
        return listOf(
            t, "youtube guide", "video creator", "explanation", "tutorial", "how to", "viral tips", "deep dive"
        )
    }

    private fun fallbackMetadata(topic: String, script: String): YouTubeMetadata {
        return YouTubeMetadata(
            titles = fallbackTitles(topic),
            description = "Welcome! In this video we break down $topic step by step.\n\n⏱️ CHAPTERS:\n00:00 - Intro & Hook\n00:45 - Key Explanation\n01:30 - Real Example\n02:30 - Conclusion & Tips\n\n🔔 Subscribe for more daily breakdowns!\n#$topic #Creator #Guide",
            chapters = fallbackChapters(),
            tags = fallbackTags(topic),
            hashtags = listOf("#${topic.filter { it.isLetterOrDigit() }}", "#YouTubeTips", "#Tutorial", "#CreatorGrowth"),
            thumbnailHooks = listOf("HOW IT WORKS", "DON'T MISS THIS", "REVEALED"),
            shortDescription = "Essential breakdown of $topic.",
            pinnedComment = "What topic should we cover in the next video? Leave your request below! 👇"
        )
    }
}
