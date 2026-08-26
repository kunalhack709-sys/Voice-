package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioPlayerController
import com.example.audio.VoiceSynthesisEngine
import com.example.data.ai.GeminiScriptService
import com.example.data.local.AppDatabase
import com.example.data.local.AppRepository
import com.example.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

sealed class SynthesisUiState {
    object Idle : SynthesisUiState()
    data class Progress(val stageName: String, val percent: Float) : SynthesisUiState()
    data class Success(val audioPath: String, val durationMs: Long) : SynthesisUiState()
    data class Error(val message: String) : SynthesisUiState()
}

sealed class AiAssistantState {
    object Idle : AiAssistantState()
    data class Loading(val taskDescription: String) : AiAssistantState()
    data class Success(val message: String) : AiAssistantState()
    data class Error(val errorMessage: String) : AiAssistantState()
}

class CreatorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AppRepository
    private val geminiService = GeminiScriptService()
    val synthesisEngine = VoiceSynthesisEngine(application)
    val playerController = AudioPlayerController(application)

    init {
        val db = AppDatabase.getDatabase(application)
        repository = AppRepository(db)
    }

    val allProjects: StateFlow<List<Project>> = repository.allProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allContentPlans: StateFlow<List<ContentPlanItem>> = repository.allContentPlans
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAudioTakes: StateFlow<List<AudioTake>> = repository.allAudioTakes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active project working state
    private val _currentProjectId = MutableStateFlow(0L)
    val currentProjectId: StateFlow<Long> = _currentProjectId.asStateFlow()

    private val _projectTitle = MutableStateFlow("Explaining How Quantum Computing Works")
    val projectTitle: StateFlow<String> = _projectTitle.asStateFlow()

    private val _topicInput = MutableStateFlow("How Quantum Computing Works")
    val topicInput: StateFlow<String> = _topicInput.asStateFlow()

    private val _scriptText = MutableStateFlow(
        """[HOOK]
What if computers could solve in seconds what takes today's fastest supercomputers 10,000 years?

[INTRO]
Welcome back, creators! Today we are breaking down quantum computing in plain English so you can master the future of technology.

[CORE EXPLANATION]
Traditional computers use bits that are either a zero or a one. But quantum computers use qubits.
Thanks to a principle called superposition, a qubit can exist as both a zero and a one simultaneously.
Add in quantum entanglement, and qubits can link across space to calculate millions of possibilities at once.

[EXAMPLES & ANALOGIES]
Imagine finding your way through an intricate maze. A regular computer tries one path at a time until it finds the exit. A quantum computer explores every single path in the maze at the exact same instant.

[CONCLUSION]
This isn't just faster computing—it's a fundamentally new paradigm that will revolutionize medicine, cryptography, and artificial intelligence.

[CALL TO ACTION]
If you enjoyed this breakdown, hit that subscribe button, drop a like, and tell me in the comments what tech we should explore next!"""
    )
    val scriptText: StateFlow<String> = _scriptText.asStateFlow()

    private val _selectedVoice = MutableStateFlow(VoiceCatalog.allVoices.first())
    val selectedVoice: StateFlow<VoicePersona> = _selectedVoice.asStateFlow()

    private val _selectedLanguage = MutableStateFlow("English (United States)")
    val selectedLanguage: StateFlow<String> = _selectedLanguage.asStateFlow()

    private val _selectedAccent = MutableStateFlow("US English")
    val selectedAccent: StateFlow<String> = _selectedAccent.asStateFlow()

    private val _selectedStyle = MutableStateFlow("Conversational")
    val selectedStyle: StateFlow<String> = _selectedStyle.asStateFlow()

    private val _speakingSpeed = MutableStateFlow(1.0f)
    val speakingSpeed: StateFlow<Float> = _speakingSpeed.asStateFlow()

    private val _speakingPitch = MutableStateFlow(1.0f)
    val speakingPitch: StateFlow<Float> = _speakingPitch.asStateFlow()

    private val _selectedEmotion = MutableStateFlow("Neutral")
    val selectedEmotion: StateFlow<String> = _selectedEmotion.asStateFlow()

    private val _pauseBetweenSentencesMs = MutableStateFlow(350)
    val pauseBetweenSentencesMs: StateFlow<Int> = _pauseBetweenSentencesMs.asStateFlow()

    // Script sections & sentences
    private val _scriptSections = MutableStateFlow<List<ScriptSection>>(emptyList())
    val scriptSections: StateFlow<List<ScriptSection>> = _scriptSections.asStateFlow()

    // Waveform data & audio file
    private val _waveformPeaks = MutableStateFlow<List<Float>>(emptyList())
    val waveformPeaks: StateFlow<List<Float>> = _waveformPeaks.asStateFlow()

    private val _audioFilePath = MutableStateFlow("")
    val audioFilePath: StateFlow<String> = _audioFilePath.asStateFlow()

    private val _audioDurationMs = MutableStateFlow(0L)
    val audioDurationMs: StateFlow<Long> = _audioDurationMs.asStateFlow()

    // Subtitles
    private val _subtitles = MutableStateFlow<List<SubtitleItem>>(emptyList())
    val subtitles: StateFlow<List<SubtitleItem>> = _subtitles.asStateFlow()

    private val _subtitleStyle = MutableStateFlow(SubtitleStyle.YOUTUBE_BOLD_YELLOW)
    val subtitleStyle: StateFlow<SubtitleStyle> = _subtitleStyle.asStateFlow()

    // Video settings
    private val _aspectRatio = MutableStateFlow("16:9") // "16:9", "9:16", "1:1"
    val aspectRatio: StateFlow<String> = _aspectRatio.asStateFlow()

    private val _videoTemplate = MutableStateFlow("Tech Minimal")
    val videoTemplate: StateFlow<String> = _videoTemplate.asStateFlow()

    private val _customVideoUri = MutableStateFlow<String>("")
    val customVideoUri: StateFlow<String> = _customVideoUri.asStateFlow()

    private val _bgmPreset = MutableStateFlow("Lo-Fi Chill")
    val bgmPreset: StateFlow<String> = _bgmPreset.asStateFlow()

    // YouTube Metadata
    private val _youtubeMetadata = MutableStateFlow(YouTubeMetadata())
    val youtubeMetadata: StateFlow<YouTubeMetadata> = _youtubeMetadata.asStateFlow()

    // UI Async States
    private val _synthesisState = MutableStateFlow<SynthesisUiState>(SynthesisUiState.Idle)
    val synthesisState: StateFlow<SynthesisUiState> = _synthesisState.asStateFlow()

    private val _aiAssistantState = MutableStateFlow<AiAssistantState>(AiAssistantState.Idle)
    val aiAssistantState: StateFlow<AiAssistantState> = _aiAssistantState.asStateFlow()

    private val _activeTab = MutableStateFlow("Dashboard")
    val activeTab: StateFlow<String> = _activeTab.asStateFlow()

    private val _generatedHooks = MutableStateFlow<List<String>>(emptyList())
    val generatedHooks: StateFlow<List<String>> = _generatedHooks.asStateFlow()

    init {
        updateSectionsFromScript(_scriptText.value)
    }

    fun setActiveTab(tab: String) {
        _activeTab.value = tab
    }

    fun updateProjectTitle(title: String) {
        _projectTitle.value = title
    }

    fun updateTopicInput(topic: String) {
        _topicInput.value = topic
    }

    fun updateScriptText(newText: String) {
        _scriptText.value = newText
        updateSectionsFromScript(newText)
    }

    fun setVoice(persona: VoicePersona) {
        _selectedVoice.value = persona
        _selectedStyle.value = persona.style
        _selectedAccent.value = persona.accent
    }

    fun setLanguage(lang: String) {
        _selectedLanguage.value = lang
    }

    fun setAccent(accent: String) {
        _selectedAccent.value = accent
    }

    fun setStyle(style: String) {
        _selectedStyle.value = style
    }

    fun setSpeed(speed: Float) {
        _speakingSpeed.value = speed
    }

    fun setPitch(pitch: Float) {
        _speakingPitch.value = pitch
    }

    fun setEmotion(emotion: String) {
        _selectedEmotion.value = emotion
    }

    fun setPauseBetweenSentences(pauseMs: Int) {
        _pauseBetweenSentencesMs.value = pauseMs
    }

    fun setAspectRatio(ratio: String) {
        _aspectRatio.value = ratio
    }

    fun setVideoTemplate(template: String) {
        _videoTemplate.value = template
    }

    fun setCustomVideoUri(uri: String) {
        _customVideoUri.value = uri
    }

    fun setBgmPreset(preset: String) {
        _bgmPreset.value = preset
    }

    fun setSubtitleStyle(style: SubtitleStyle) {
        _subtitleStyle.value = style
    }

    private fun updateSectionsFromScript(script: String) {
        viewModelScope.launch(Dispatchers.Default) {
            val sections = synthesisEngine.analyzeScriptSections(script)
            _scriptSections.value = sections
        }
    }

    fun playVoicePreview(persona: VoicePersona) {
        synthesisEngine.speakPreviewSample(
            text = persona.sampleText,
            speed = _speakingSpeed.value,
            pitch = _speakingPitch.value
        )
    }

    fun stopVoicePreview() {
        synthesisEngine.stopPreview()
    }

    // --- AI Assistant Methods ---

    fun generateScriptFromTopic(targetDurationSec: Int = 180) {
        val topic = _topicInput.value.ifBlank { "YouTube Secrets" }
        _aiAssistantState.value = AiAssistantState.Loading("Generating structured YouTube script for '$topic'...")

        viewModelScope.launch {
            val result = geminiService.generateScriptFromTopic(
                topic = topic,
                style = _selectedStyle.value,
                targetDurationSeconds = targetDurationSec
            )
            result.onSuccess { script ->
                _scriptText.value = script
                _projectTitle.value = "Script: $topic"
                updateSectionsFromScript(script)
                _aiAssistantState.value = AiAssistantState.Success("Script generated successfully!")
            }.onFailure { err ->
                _aiAssistantState.value = AiAssistantState.Error("Generation issue: ${err.message}")
            }
        }
    }

    fun rewriteForSpokenNarration() {
        if (_scriptText.value.isBlank()) return
        _aiAssistantState.value = AiAssistantState.Loading("Optimizing script for natural speech cadence...")

        viewModelScope.launch {
            val result = geminiService.rewriteForNaturalNarration(_scriptText.value)
            result.onSuccess { rewritten ->
                _scriptText.value = rewritten
                updateSectionsFromScript(rewritten)
                _aiAssistantState.value = AiAssistantState.Success("Script speech-optimized!")
            }.onFailure { err ->
                _aiAssistantState.value = AiAssistantState.Error("Optimization issue: ${err.message}")
            }
        }
    }

    fun removeRepetitionAndGrammar() {
        if (_scriptText.value.isBlank()) return
        _aiAssistantState.value = AiAssistantState.Loading("Polishing grammar and removing redundant phrases...")

        viewModelScope.launch {
            val result = geminiService.removeRepetitionAndGrammar(_scriptText.value)
            result.onSuccess { cleaned ->
                _scriptText.value = cleaned
                updateSectionsFromScript(cleaned)
                _aiAssistantState.value = AiAssistantState.Success("Repetitions removed & grammar cleaned!")
            }.onFailure { err ->
                _aiAssistantState.value = AiAssistantState.Error(err.message ?: "Failed")
            }
        }
    }

    fun generateHooks() {
        val topic = if (_topicInput.value.isNotBlank()) _topicInput.value else _projectTitle.value
        _aiAssistantState.value = AiAssistantState.Loading("Generating 5 high-retention opening hooks...")

        viewModelScope.launch {
            val result = geminiService.generateHooks(topic)
            result.onSuccess { hooks ->
                _generatedHooks.value = hooks
                _aiAssistantState.value = AiAssistantState.Success("5 hooks generated!")
            }.onFailure { err ->
                _aiAssistantState.value = AiAssistantState.Error(err.message ?: "Failed")
            }
        }
    }

    fun applyHookToScript(hook: String) {
        val current = _scriptText.value
        val newScript = if (current.contains("[HOOK]")) {
            current.replace(Regex("\\[HOOK\\][^\\[]+"), "[HOOK]\n$hook\n\n")
        } else {
            "[HOOK]\n$hook\n\n$current"
        }
        updateScriptText(newScript)
    }

    fun convertToShortsScript() {
        if (_scriptText.value.isBlank()) return
        _aiAssistantState.value = AiAssistantState.Loading("Converting to high-retention 50s Shorts script...")

        viewModelScope.launch {
            val result = geminiService.convertToShortsScript(_scriptText.value, 50)
            result.onSuccess { shortsScript ->
                _scriptText.value = shortsScript
                _aspectRatio.value = "9:16"
                updateSectionsFromScript(shortsScript)
                _aiAssistantState.value = AiAssistantState.Success("Converted to 9:16 Shorts script!")
            }.onFailure { err ->
                _aiAssistantState.value = AiAssistantState.Error(err.message ?: "Failed")
            }
        }
    }

    fun addNaturalPauses() {
        if (_scriptText.value.isBlank()) return
        _aiAssistantState.value = AiAssistantState.Loading("Adding natural pauses and emphasis tags...")

        viewModelScope.launch {
            val result = geminiService.addNaturalPausesAndEmphasis(_scriptText.value)
            result.onSuccess { paused ->
                _scriptText.value = paused
                updateSectionsFromScript(paused)
                _aiAssistantState.value = AiAssistantState.Success("Natural pauses & emphasis applied!")
            }.onFailure { err ->
                _aiAssistantState.value = AiAssistantState.Error(err.message ?: "Failed")
            }
        }
    }

    fun generateYouTubeMetadata() {
        val topic = _topicInput.value.ifBlank { _projectTitle.value }
        _aiAssistantState.value = AiAssistantState.Loading("Analyzing script and generating YouTube SEO package...")

        viewModelScope.launch {
            val result = geminiService.generateYouTubeMetadata(_scriptText.value, topic)
            result.onSuccess { meta ->
                _youtubeMetadata.value = meta
                _aiAssistantState.value = AiAssistantState.Success("YouTube SEO package generated!")
            }.onFailure { err ->
                _aiAssistantState.value = AiAssistantState.Error(err.message ?: "Failed")
            }
        }
    }

    // --- Voice Generation Workflow ---

    fun generateVoiceover() {
        val script = _scriptText.value.trim()
        if (script.isBlank()) {
            _synthesisState.value = SynthesisUiState.Error("Please enter or generate a script first.")
            return
        }

        viewModelScope.launch {
            _synthesisState.value = SynthesisUiState.Progress("Preparing Script", 0.1f)

            try {
                val res = synthesisEngine.synthesizeVoiceover(
                    script = script,
                    voiceId = _selectedVoice.value.id,
                    speed = _speakingSpeed.value,
                    pitch = _speakingPitch.value,
                    pauseMs = _pauseBetweenSentencesMs.value,
                    onProgress = { stage, pct ->
                        _synthesisState.value = SynthesisUiState.Progress(stage, pct)
                    }
                )

                _audioFilePath.value = res.audioFile.absolutePath
                _audioDurationMs.value = res.durationMs
                _waveformPeaks.value = res.waveformAmplitudes
                _subtitles.value = res.subtitles

                // Load into audio playback controller
                playerController.loadAudioFile(res.audioFile, res.durationMs)

                // Save audio take
                repository.saveAudioTake(
                    AudioTake(
                        projectId = _currentProjectId.value,
                        takeName = "Take ${System.currentTimeMillis() % 1000} (${_selectedVoice.value.name})",
                        voiceName = _selectedVoice.value.name,
                        style = _selectedStyle.value,
                        filePath = res.audioFile.absolutePath,
                        durationMs = res.durationMs
                    )
                )

                _synthesisState.value = SynthesisUiState.Success(res.audioFile.absolutePath, res.durationMs)

                // Auto-save project progress
                saveCurrentProject()
            } catch (e: Exception) {
                Log.e("CreatorViewModel", "Synthesis failed: ${e.message}", e)
                _synthesisState.value = SynthesisUiState.Error("Voice synthesis failed: ${e.message}")
            }
        }
    }

    fun regenerateSentence(sentenceId: String) {
        // Regenerates specific sentence
        val updatedSections = _scriptSections.value.map { section ->
            section.copy(
                sentences = section.sentences.map { sentence ->
                    if (sentence.id == sentenceId) {
                        sentence.copy(isRegenerating = true)
                    } else sentence
                }
            )
        }
        _scriptSections.value = updatedSections

        viewModelScope.launch {
            // Re-synthesize full audio
            generateVoiceover()
        }
    }

    // --- Subtitle Editing ---

    fun updateSubtitleText(index: Int, newText: String) {
        val list = _subtitles.value.toMutableList()
        if (index in list.indices) {
            list[index] = list[index].copy(text = newText)
            _subtitles.value = list
        }
    }

    fun updateSubtitleTiming(index: Int, newStartMs: Long, newEndMs: Long) {
        val list = _subtitles.value.toMutableList()
        if (index in list.indices) {
            list[index] = list[index].copy(startMs = newStartMs, endMs = newEndMs)
            _subtitles.value = list
        }
    }

    fun exportSubtitlesSrt(): String {
        return buildString {
            _subtitles.value.forEachIndexed { i, item ->
                append(item.toSrtBlock(i + 1))
                append("\n")
            }
        }
    }

    // --- Project Database Management ---

    fun saveCurrentProject() {
        viewModelScope.launch {
            val subsJson = serializeSubtitles(_subtitles.value)
            val metaJson = serializeMetadata(_youtubeMetadata.value)

            val project = Project(
                id = _currentProjectId.value,
                title = _projectTitle.value,
                topic = _topicInput.value,
                scriptText = _scriptText.value,
                voiceId = _selectedVoice.value.id,
                language = _selectedLanguage.value,
                accent = _selectedAccent.value,
                style = _selectedStyle.value,
                speed = _speakingSpeed.value,
                pitch = _speakingPitch.value,
                emotion = _selectedEmotion.value,
                pauseBetweenSentencesMs = _pauseBetweenSentencesMs.value,
                audioFilePath = _audioFilePath.value,
                audioDurationMs = _audioDurationMs.value,
                videoTemplateName = _videoTemplate.value,
                videoUri = _customVideoUri.value,
                aspectRatio = _aspectRatio.value,
                backgroundMusicPreset = _bgmPreset.value,
                subtitlesJson = subsJson,
                metadataJson = metaJson,
                exportStatus = if (_audioFilePath.value.isNotBlank()) "Voice Generated" else "Draft"
            )

            val savedId = repository.saveProject(project)
            _currentProjectId.value = savedId
        }
    }

    fun loadProject(project: Project) {
        _currentProjectId.value = project.id
        _projectTitle.value = project.title
        _topicInput.value = project.topic
        _scriptText.value = project.scriptText
        _selectedLanguage.value = project.language
        _selectedAccent.value = project.accent
        _selectedStyle.value = project.style
        _speakingSpeed.value = project.speed
        _speakingPitch.value = project.pitch
        _selectedEmotion.value = project.emotion
        _pauseBetweenSentencesMs.value = project.pauseBetweenSentencesMs
        _audioFilePath.value = project.audioFilePath
        _audioDurationMs.value = project.audioDurationMs
        _videoTemplate.value = project.videoTemplateName
        _customVideoUri.value = project.videoUri
        _aspectRatio.value = project.aspectRatio
        _bgmPreset.value = project.backgroundMusicPreset

        val voice = VoiceCatalog.allVoices.find { it.id == project.voiceId } ?: VoiceCatalog.allVoices.first()
        _selectedVoice.value = voice

        updateSectionsFromScript(project.scriptText)

        if (project.audioFilePath.isNotBlank()) {
            val file = File(project.audioFilePath)
            if (file.exists()) {
                playerController.loadAudioFile(file, project.audioDurationMs)
            }
        }

        _subtitles.value = deserializeSubtitles(project.subtitlesJson)
        _youtubeMetadata.value = deserializeMetadata(project.metadataJson)
    }

    fun createNewProject() {
        _currentProjectId.value = 0L
        _projectTitle.value = "New YouTube Video Project"
        _topicInput.value = ""
        _scriptText.value = ""
        _audioFilePath.value = ""
        _audioDurationMs.value = 0L
        _waveformPeaks.value = emptyList()
        _subtitles.value = emptyList()
        _youtubeMetadata.value = YouTubeMetadata()
        _synthesisState.value = SynthesisUiState.Idle
        _scriptSections.value = emptyList()
    }

    fun deleteProject(project: Project) {
        viewModelScope.launch {
            repository.deleteProject(project)
            if (_currentProjectId.value == project.id) {
                createNewProject()
            }
        }
    }

    fun addContentPlan(title: String, format: String, date: String, topic: String) {
        viewModelScope.launch {
            repository.saveContentPlan(
                ContentPlanItem(
                    title = title,
                    format = format,
                    targetDate = date,
                    topicDescription = topic
                )
            )
        }
    }

    fun deleteContentPlan(item: ContentPlanItem) {
        viewModelScope.launch {
            repository.deleteContentPlan(item)
        }
    }

    // --- JSON Serialization helpers ---
    private fun serializeSubtitles(subs: List<SubtitleItem>): String {
        val arr = JSONArray()
        subs.forEach { s ->
            val obj = JSONObject()
            obj.put("id", s.id)
            obj.put("startMs", s.startMs)
            obj.put("endMs", s.endMs)
            obj.put("text", s.text)
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun deserializeSubtitles(jsonStr: String): List<SubtitleItem> {
        return try {
            val arr = JSONArray(jsonStr)
            val list = mutableListOf<SubtitleItem>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    SubtitleItem(
                        id = obj.optInt("id", i + 1),
                        startMs = obj.optLong("startMs", 0L),
                        endMs = obj.optLong("endMs", 0L),
                        text = obj.optString("text", "")
                    )
                )
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun serializeMetadata(meta: YouTubeMetadata): String {
        val obj = JSONObject()
        val titlesArr = JSONArray(meta.titles)
        val tagsArr = JSONArray(meta.tags)
        val hashArr = JSONArray(meta.hashtags)
        val thumbArr = JSONArray(meta.thumbnailHooks)
        val chapArr = JSONArray()
        meta.chapters.forEach { c ->
            val cObj = JSONObject()
            cObj.put("timestamp", c.timestamp)
            cObj.put("title", c.title)
            chapArr.put(cObj)
        }
        obj.put("titles", titlesArr)
        obj.put("description", meta.description)
        obj.put("chapters", chapArr)
        obj.put("tags", tagsArr)
        obj.put("hashtags", hashArr)
        obj.put("thumbnailHooks", thumbArr)
        obj.put("shortDescription", meta.shortDescription)
        obj.put("pinnedComment", meta.pinnedComment)
        return obj.toString()
    }

    private fun deserializeMetadata(jsonStr: String): YouTubeMetadata {
        return try {
            val obj = JSONObject(jsonStr)
            val titlesList = mutableListOf<String>()
            val tArr = obj.optJSONArray("titles")
            if (tArr != null) {
                for (i in 0 until tArr.length()) titlesList.add(tArr.getString(i))
            }
            val tagsList = mutableListOf<String>()
            val tagArr = obj.optJSONArray("tags")
            if (tagArr != null) {
                for (i in 0 until tagArr.length()) tagsList.add(tagArr.getString(i))
            }
            val hashList = mutableListOf<String>()
            val hArr = obj.optJSONArray("hashtags")
            if (hArr != null) {
                for (i in 0 until hArr.length()) hashList.add(hArr.getString(i))
            }
            val thumbList = mutableListOf<String>()
            val thArr = obj.optJSONArray("thumbnailHooks")
            if (thArr != null) {
                for (i in 0 until thArr.length()) thumbList.add(thArr.getString(i))
            }
            val chapList = mutableListOf<ChapterMark>()
            val cArr = obj.optJSONArray("chapters")
            if (cArr != null) {
                for (i in 0 until cArr.length()) {
                    val c = cArr.getJSONObject(i)
                    chapList.add(ChapterMark(c.optString("timestamp"), c.optString("title")))
                }
            }
            YouTubeMetadata(
                titles = titlesList,
                description = obj.optString("description", ""),
                chapters = chapList,
                tags = tagsList,
                hashtags = hashList,
                thumbnailHooks = thumbList,
                shortDescription = obj.optString("shortDescription", ""),
                pinnedComment = obj.optString("pinnedComment", "")
            )
        } catch (e: Exception) {
            YouTubeMetadata()
        }
    }

    override fun onCleared() {
        super.onCleared()
        playerController.release()
        synthesisEngine.shutdown()
    }
}
