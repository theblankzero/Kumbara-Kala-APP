package com.kumbarakala.data.remote

import com.google.ai.client.generativeai.GenerativeModel
import com.kumbarakala.BuildConfig
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeminiHealthService @Inject constructor() {

    private val apiKey: String = BuildConfig.GEMINI_API_KEY

    private val generativeModel: GenerativeModel? by lazy {
        if (apiKey.isNotBlank()) {
            GenerativeModel(
                modelName = "gemini-1.5-flash",
                apiKey = apiKey
            )
        } else null
    }

    /**
     * Generate 4 health benefits for a given pottery type/category.
     * Falls back to predefined benefits if the API key is missing or the call fails.
     */
    suspend fun generateHealthBenefits(
        potteryCategory: String,
        potteryName: String
    ): List<String> {
        return try {
            val model = generativeModel ?: return getFallbackBenefits(potteryCategory)

            val prompt = """
                You are an expert on traditional Indian clay pottery and its health benefits.
                Generate exactly 4 unique, specific health benefits for using "$potteryName" 
                which belongs to the "$potteryCategory" category.
                
                Rules:
                - Each benefit must be a concise single sentence (max 12 words)
                - Focus on scientifically backed or traditionally recognized health benefits
                - Include benefits related to: natural materials, chemical-free properties, 
                  mineral content, temperature regulation, or eco-friendliness
                - Do NOT number the benefits
                - Return ONLY the 4 benefits, each on a new line, nothing else
                
                Example format:
                Naturally cools water without electricity
                Preserves essential minerals in drinking water
                Chemical-free alternative to plastic containers
                Alkalizes water naturally aiding digestion
            """.trimIndent()

            val response = model.generateContent(prompt)
            val text = response.text ?: return getFallbackBenefits(potteryCategory)

            val benefits = text.trim()
                .split("\n")
                .map { it.trim() }
                .filter { it.isNotBlank() && !it.startsWith("-") }
                .map { line ->
                    // Remove any numbering like "1.", "1)", etc.
                    line.replace(Regex("^\\d+[.)\\-]\\s*"), "").trim()
                }
                .take(4)

            if (benefits.size >= 4) benefits else getFallbackBenefits(potteryCategory)
        } catch (e: Exception) {
            getFallbackBenefits(potteryCategory)
        }
    }

    private fun getFallbackBenefits(category: String): List<String> {
        return when (category) {
            "Water Pots" -> listOf(
                "Naturally cools water without electricity",
                "Preserves essential minerals in water",
                "Eco-friendly alternative to plastic bottles",
                "Alkalizes water naturally for digestion"
            )
            "Clay Cookware" -> listOf(
                "100% non-toxic cooking surface",
                "Retains nutrients during slow cooking",
                "Natural slow cooking preserves flavors",
                "Reduces oil usage in cooking"
            )
            "Terracotta Lamps" -> listOf(
                "Eco-friendly traditional lighting",
                "Purifies air with natural oil burning",
                "Handmade sustainable craft product",
                "Symbol of knowledge and prosperity"
            )
            "Decorative Pots" -> listOf(
                "Handcrafted heritage artwork",
                "Supports traditional artisan families",
                "Unique one-of-a-kind art pieces",
                "Natural earth-toned aesthetics"
            )
            "Clay Tea Cups" -> listOf(
                "Earthy flavor enhancement for tea",
                "Sustainable alternative to plastic",
                "Biodegradable serving ware",
                "Traditional chai experience"
            )
            "Fermentation Pots" -> listOf(
                "Helps natural fermentation process",
                "Maintains optimal pH balance",
                "Enhances taste and texture naturally",
                "Chemical-free curd preparation"
            )
            "Indoor Garden Pots" -> listOf(
                "Naturally breathable for healthy roots",
                "Biodegradable and eco-friendly",
                "Temperature regulation for plants",
                "Adds rustic beauty to gardens"
            )
            "Village Pottery" -> listOf(
                "Preserves rural craft traditions",
                "Supports village artisan economy",
                "Natural material with zero waste",
                "Each piece tells a unique story"
            )
            "Ritual Clay Art" -> listOf(
                "Sacred ceremonial significance",
                "Handcrafted spiritual artifacts",
                "Connects to ancient traditions",
                "Made from natural earth elements"
            )
            "Tribal Pottery" -> listOf(
                "Indigenous craft techniques preserved",
                "Unique tribal motifs and patterns",
                "Supports tribal communities directly",
                "Organic pigments and natural dyes"
            )
            else -> listOf(
                "Made from natural earth clay",
                "Chemical-free and eco-friendly",
                "Supports traditional artisan craft",
                "Biodegradable and sustainable"
            )
        }
    }
}
