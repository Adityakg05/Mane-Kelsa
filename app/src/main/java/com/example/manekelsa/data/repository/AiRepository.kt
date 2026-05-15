package com.example.manekelsa.data.repository

import kotlinx.coroutines.delay

class AiRepository {
    // In a real production app, you would call Gemini or OpenAI API here.
    // For this version, we provide intelligent template-based suggestions.
    
    suspend fun getProfileTips(skill: String): String {
        delay(1000)
        return when (skill.lowercase()) {
            "plumber" -> "1. Add photos of your latest repair work.\n2. Mention specific tools you use (e.g., pressure pumps).\n3. Keep your response time under 15 minutes."
            "electrician" -> "1. List certifications for solar or smart home wiring.\n2. Upload a photo in your professional safety gear.\n3. Mention the specific areas you cover in Bengaluru."
            else -> "1. Complete your bio with years of experience.\n2. Ask for reviews from every happy customer.\n3. Keep your status 'Available' during peak hours (9 AM - 6 PM)."
        }
    }

    suspend fun getHiringTips(): String {
        delay(1000)
        return "1. Check the worker's rating and recent text reviews.\n2. Prefer workers who are currently marked as 'Available'.\n3. Clearly discuss the scope of work and estimate before they arrive."
    }
}
