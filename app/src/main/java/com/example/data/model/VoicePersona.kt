package com.example.data.model

data class VoicePersona(
    val id: String,
    val name: String,
    val gender: String, // "Male", "Female", "Neutral"
    val accent: String, // "US English", "UK British", "Australian", "Indian English", etc.
    val style: String, // "Conversational", "Documentary", "Educational", "Storytelling", "News-Style", "Energetic", "Calm", "Cinematic"
    val sampleText: String,
    val description: String,
    val defaultPitch: Float = 1.0f,
    val defaultSpeed: Float = 1.0f,
    val emotion: String = "Neutral",
    val ssmlSupported: Boolean = true
)

object VoiceCatalog {
    val allVoices: List<VoicePersona> = listOf(
        VoicePersona(
            id = "kore",
            name = "Kore (Warm Studio)",
            gender = "Female",
            accent = "US English",
            style = "Conversational",
            sampleText = "Hey creators! Welcome back to the channel. Today, we are breaking down the biggest AI breakthroughs.",
            description = "Natural, engaging and friendly tone ideal for tech vlogs, tutorials, and lifestyle channels."
        ),
        VoicePersona(
            id = "fenrir",
            name = "Fenrir (Deep Cinema)",
            gender = "Male",
            accent = "US English",
            style = "Cinematic",
            sampleText = "Deep in the uncharted corners of space, a celestial mystery was waiting to be uncovered.",
            description = "Rich, resonant baritone perfect for movie retrospectives, space documentaries, and dramatic essays."
        ),
        VoicePersona(
            id = "puck",
            name = "Puck (Energetic Creator)",
            gender = "Male",
            accent = "US English",
            style = "Energetic",
            sampleText = "You won't believe what happened in this test! Let's jump straight into point number one!",
            description = "High-energy, upbeat delivery tailored for YouTube Shorts, gaming highlights, and fast-paced reviews."
        ),
        VoicePersona(
            id = "aoede",
            name = "Aoede (Storyteller)",
            gender = "Female",
            accent = "UK British",
            style = "Storytelling",
            sampleText = "It was the winter of 1888 when the inventor made a discovery that changed human history forever.",
            description = "Sophisticated, nuanced British narration ideal for historical lore, true crime, and narrative essays."
        ),
        VoicePersona(
            id = "leda",
            name = "Leda (Calm Educator)",
            gender = "Female",
            accent = "US English",
            style = "Educational",
            sampleText = "To understand how neural networks operate, we first need to look at simple biological synapses.",
            description = "Clear, articulate, and soothing voice crafted for coding tutorials, science explanations, and finance guides."
        ),
        VoicePersona(
            id = "charon",
            name = "Charon (News Anchor)",
            gender = "Male",
            accent = "US English",
            style = "News-Style",
            sampleText = "Breaking updates from Silicon Valley today as major industry leaders announce new standards.",
            description = "Authoritative, crisp broadcast delivery designed for daily news recaps, market commentary, and alerts."
        ),
        VoicePersona(
            id = "zephyr",
            name = "Zephyr (Documentary)",
            gender = "Male",
            accent = "UK British",
            style = "Documentary",
            sampleText = "Across the vast Serengeti plains, life adapts to the unforgiving rhythms of the dry season.",
            description = "Classic nature and science documentary style with immersive cadence and breathing room."
        ),
        VoicePersona(
            id = "arus",
            name = "Arus (Global Guide)",
            gender = "Male",
            accent = "Indian English",
            style = "Educational",
            sampleText = "Let's explore step-by-step how to architect scalable cloud systems from scratch.",
            description = "Articulate, friendly international English voice suited for technical guides and worldwide audiences."
        ),
        VoicePersona(
            id = "solaris",
            name = "Solaris (Chill Podcast)",
            gender = "Female",
            accent = "Australian",
            style = "Calm",
            sampleText = "Take a breath, grab a coffee, and let's talk through how to build better creative habits.",
            description = "Laid-back, comforting acoustic resonance for lifestyle podcasts, mindfulness, and slow living."
        )
    )

    val languages = listOf(
        "English (United States)",
        "English (United Kingdom)",
        "English (Australia)",
        "English (India)",
        "Spanish (Spain / LatAm)",
        "German (Germany)",
        "French (France)",
        "Japanese (Japan)",
        "Hindi (India)",
        "Portuguese (Brazil)"
    )

    val styles = listOf(
        "Conversational",
        "Documentary",
        "Educational",
        "Storytelling",
        "News-Style",
        "Energetic",
        "Calm",
        "Cinematic"
    )

    val emotions = listOf(
        "Neutral",
        "Enthusiastic",
        "Authoritative",
        "Dramatic",
        "Mysterious",
        "Friendly",
        "Serious",
        "Inspirational"
    )
}
