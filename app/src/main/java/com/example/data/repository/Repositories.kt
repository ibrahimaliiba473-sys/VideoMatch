package com.example.data.repository

import android.util.Log
import com.example.BuildConfig
import com.example.data.local.*
import com.example.data.model.*
import com.example.data.remote.*
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.JsonClass
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import java.util.UUID

class UserRepository(private val userProfileDao: UserProfileDao) {
    val currentUserId = "dev_user_123" // Default prototype logged-in user

    fun getProfile(id: String): Flow<UserProfile?> = userProfileDao.getUserProfile(id)

    suspend fun getProfileOnce(id: String): UserProfile? = userProfileDao.getUserProfileOnce(id)

    fun getCreators(): Flow<List<UserProfile>> = userProfileDao.getUserProfilesByRole("CREATOR")
    
    fun getBusinesses(): Flow<List<UserProfile>> = userProfileDao.getUserProfilesByRole("BUSINESS")

    suspend fun saveProfile(profile: UserProfile) {
        userProfileDao.insertUserProfile(profile)
        if (FirebaseManager.isInitialized) {
            FirebaseManager.saveProfileToFirestore(profile)
        }
    }

    // Insert initial demo creators and businesses so the matchmaking works out-of-the-box
    suspend fun insertDemoProfilesIfEmpty() {
        val existing = getProfileOnce("creator_1")
        if (existing == null) {
            val demoCreators = listOf(
                UserProfile(
                    id = "creator_1",
                    name = "Alex Rivers (Rivers Media)",
                    email = "alex@riversmedia.io",
                    avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=150&q=80",
                    role = "CREATOR",
                    industry = "Tech & Fashion",
                    location = "San Francisco, CA",
                    bio = "Specializing in fast-paced TikTok content, sleek product unboxings, and high-energy transitions.",
                    pricing = "$150/video",
                    videoStyles = "TikTok, Cinematic Transitions, UGC Reels",
                    portfolioUrls = "tiktok.com/@alexrivers, instagram.com/riversmedia"
                ),
                UserProfile(
                    id = "creator_2",
                    name = "Chantal Chen",
                    email = "chantal.chen@visuals.com",
                    avatarUrl = "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=150&q=80",
                    role = "CREATOR",
                    industry = "Food & Hospitality",
                    location = "Seattle, WA",
                    bio = "Creating mouth-watering food aesthetics, cozy cafe vlogs, and authentic restaurant stories.",
                    pricing = "$250/video",
                    videoStyles = "Aesthetic Vlogs, Voiceover Storytelling, ASMR Food",
                    portfolioUrls = "instagram.com/chantal_eats"
                ),
                UserProfile(
                    id = "creator_3",
                    name = "Marcus Brody",
                    email = "marcus_b_films@gmail.com",
                    avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=150&q=80",
                    role = "CREATOR",
                    industry = "Fitness & Lifestyle",
                    location = "Los Angeles, CA",
                    bio = "Cinematographer and lifestyle creator. Heavy emphasis on epic drone shots, motivational voiceovers, and premium lighting.",
                    pricing = "$400/video",
                    videoStyles = "Cinematic Reels, Fitness Promos, High-production UGC",
                    portfolioUrls = "youtube.com/marcusbrodyfilms"
                )
            )
            for (creator in demoCreators) {
                saveProfile(creator)
            }

            val demoBusinesses = listOf(
                UserProfile(
                    id = "business_1",
                    name = "FitLife Apparel",
                    email = "partnerships@fitlife.com",
                    avatarUrl = "https://images.unsplash.com/photo-1517838277536-f5f99be501cd?auto=format&fit=crop&w=150&q=80",
                    role = "BUSINESS",
                    industry = "Fitness & Lifestyle",
                    location = "Los Angeles, CA",
                    bio = "Eco-conscious athletic wear brand. Looking for high-energy fitness creators to make authentic Reels and gym transition videos.",
                    budgetRange = "$300 - $600/video",
                    videoStyles = "Cinematic Transitions, High-energy Gym Reels"
                ),
                UserProfile(
                    id = "business_2",
                    name = "The Daily Grind Cafe",
                    email = "collabs@dailygrindseattle.com",
                    avatarUrl = "https://images.unsplash.com/photo-1495474472287-4d71bcdd2085?auto=format&fit=crop&w=150&q=80",
                    role = "BUSINESS",
                    industry = "Food & Hospitality",
                    location = "Seattle, WA",
                    bio = "Boutique specialty coffee shop in Capitol Hill. Looking for creators to film gorgeous ASMR coffee pours and cozy lifestyle cafe aesthetics.",
                    budgetRange = "$150 - $300/video",
                    videoStyles = "ASMR Food, Cozy Vlogs"
                ),
                UserProfile(
                    id = "business_3",
                    name = "ByteSized Tech",
                    email = "influencers@bytesized.io",
                    avatarUrl = "https://images.unsplash.com/photo-1498049794561-7780e7231661?auto=format&fit=crop&w=150&q=80",
                    role = "BUSINESS",
                    industry = "Tech & Gadgets",
                    location = "San Francisco, CA",
                    bio = "Makers of premium smart home accessories. Wanting ultra-crisp cinematic tech unboxing videos and TikTok product demos.",
                    budgetRange = "$250 - $500/video",
                    videoStyles = "Tech Unboxings, TikTok product demos"
                )
            )
            for (biz in demoBusinesses) {
                saveProfile(biz)
            }
        }
    }
}

class BriefRepository(
    private val briefDao: CreativeBriefDao,
    private val recommendationDao: MatchRecommendationDao
) {
    fun getBriefs(): Flow<List<CreativeBrief>> = briefDao.getAllBriefs()
    
    fun getBriefsByBusiness(businessId: String): Flow<List<CreativeBrief>> = briefDao.getBriefsByBusiness(businessId)

    fun getRecommendationsForBrief(briefId: String): Flow<List<MatchRecommendation>> =
        recommendationDao.getRecommendationsForBrief(briefId)

    suspend fun saveBrief(brief: CreativeBrief) {
        briefDao.insertBrief(brief)
        try {
            FirebaseManager.saveBriefToFirestore(brief)
        } catch (e: Exception) {
            Log.e("BriefRepository", "Error saving brief to Firestore", e)
        }
    }

    suspend fun syncBriefsFromFirestore() {
        try {
            val remote = FirebaseManager.getBriefsFromFirestore()
            for (brief in remote) {
                briefDao.insertBrief(brief)
            }
        } catch (e: Exception) {
            Log.e("BriefRepository", "Error syncing briefs from Firestore", e)
        }
    }

    suspend fun saveRecommendations(recommendations: List<MatchRecommendation>) {
        recommendationDao.insertRecommendations(recommendations)
    }

    suspend fun deleteBrief(id: String) {
        briefDao.deleteBrief(id)
        recommendationDao.deleteRecommendationsForBrief(id)
    }
}

class CollaborationRepository(
    private val collaborationDao: CollaborationDao,
    private val collabMessageDao: CollabMessageDao
) {
    fun getCollaborationsForBusiness(businessId: String): Flow<List<Collaboration>> =
        collaborationDao.getCollaborationsByBusiness(businessId)

    fun getCollaborationsForCreator(creatorId: String): Flow<List<Collaboration>> =
        collaborationDao.getCollaborationsByCreator(creatorId)

    fun getCollaborationById(id: String): Flow<Collaboration?> =
        collaborationDao.getCollaborationById(id)

    suspend fun saveCollaboration(collaboration: Collaboration) {
        collaborationDao.insertCollaboration(collaboration)
    }

    fun getCollabMessages(collabId: String): Flow<List<CollabMessage>> =
        collabMessageDao.getMessagesForCollab(collabId)

    suspend fun sendCollabMessage(message: CollabMessage) {
        collabMessageDao.insertMessage(message)
        FirebaseManager.saveCollabMessageToFirestore(message)
    }

    suspend fun syncCollabMessagesFromFirestore(collabId: String) {
        try {
            val remote = FirebaseManager.getCollabMessagesFromFirestore(collabId)
            for (msg in remote) {
                collabMessageDao.insertMessage(msg)
            }
        } catch (e: Exception) {
            Log.e("CollabRepo", "Error syncing messages from Firestore: ${e.message}")
        }
    }
}

class CollaborationRequestRepository(
    private val collaborationRequestDao: CollaborationRequestDao
) {
    fun getRequestsForBusiness(businessId: String): Flow<List<CollaborationRequest>> =
        collaborationRequestDao.getRequestsForBusiness(businessId)

    fun getRequestsForCreator(creatorId: String): Flow<List<CollaborationRequest>> =
        collaborationRequestDao.getRequestsForCreator(creatorId)

    suspend fun sendCollaborationRequest(request: CollaborationRequest) {
        collaborationRequestDao.insertRequest(request)
        FirebaseManager.saveCollaborationRequestToFirestore(request)
    }

    suspend fun updateRequestStatus(id: String, status: String) {
        collaborationRequestDao.updateRequestStatus(id, status)
        FirebaseManager.updateCollaborationRequestStatusInFirestore(id, status)
    }

    suspend fun syncRequestsFromFirestore(role: String, userId: String) {
        try {
            val remote = FirebaseManager.getCollaborationRequestsFromFirestore(role, userId)
            for (req in remote) {
                collaborationRequestDao.insertRequest(req)
            }
        } catch (e: Exception) {
            Log.e("CollabReqRepo", "Error syncing collaboration requests from Firestore", e)
        }
    }
}


class ChatRepository(private val chatMessageDao: ChatMessageDao) {
    fun getMessages(): Flow<List<ChatMessage>> = chatMessageDao.getAllMessages()

    suspend fun addMessage(message: ChatMessage) {
        chatMessageDao.insertMessage(message)
    }

    suspend fun clearChat() {
        chatMessageDao.clearChat()
    }
}

class GeminiRepository(
    private val userProfileDao: UserProfileDao
) {
    private val tag = "GeminiRepository"
    private val apiKey = BuildConfig.GEMINI_API_KEY

    suspend fun analyzeAndMatchCreators(brief: CreativeBrief): List<MatchRecommendation> = withContext(Dispatchers.IO) {
        try {
            val creators = userProfileDao.getUserProfilesByRole("CREATOR").firstOrNull() ?: emptyList()
            if (creators.isEmpty()) return@withContext emptyList()

            val creatorsFormatted = creators.joinToString("\n\n") { c ->
                "ID: ${c.id}\nName: ${c.name}\nBio: ${c.bio}\nStyles: ${c.videoStyles}\nPricing: ${c.pricing}\nIndustry: ${c.industry}"
            }

            val prompt = """
                You are VideoMatch AI, a premium creative content agency matching tool.
                We have a new Creative Brief:
                Title: "${brief.title}"
                Description: "${brief.description}"
                Preferred Video Style: "${brief.videoStyle}"
                Platform: "${brief.targetPlatform}"
                Budget: $${brief.budget}
                Location Preference: "${brief.locationPreference}"

                Here are our content creators:
                $creatorsFormatted

                Analyze all creators, score their compatibility on a scale from 0 to 100, and provide a detailed reasoning.
                Make sure you return a strict JSON array of objects. Do not explain anything outside the JSON structure.
                The keys in each object MUST be exactly:
                - "creatorId": String matching creator's ID
                - "creatorName": String matching creator's Name
                - "creatorEmail": String matching creator's Email
                - "matchScore": Int (0 to 100)
                - "reasoning": String detailing style compatibility, price-budget fit, and helpful recommendations for the collaboration.

                Only return the JSON. No markdown block wrapper, just raw brackets.
            """.trimIndent()

            val request = GenerateContentRequest(
                contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                generationConfig = GenerationConfig(
                    thinkingConfig = ThinkingConfig(thinkingLevel = "HIGH") // Use Deep Thinking for analyzing compatibility
                )
            )

            // Use gemini-3.1-pro-preview for advanced thinking reasoning
            val response = RetrofitClient.service.generateContent(
                model = "gemini-3.1-pro-preview",
                apiKey = apiKey,
                request = request
            )

            val textResponse = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: return@withContext emptyList()

            val cleanedJson = cleanJson(textResponse)
            Log.d(tag, "Cleaned JSON match results: $cleanedJson")

            val moshi = Moshi.Builder().build()
            val listType = Types.newParameterizedType(List::class.java, MatchResult::class.java)
            val adapter = moshi.adapter<List<MatchResult>>(listType)
            val matches = adapter.fromJson(cleanedJson) ?: emptyList()

            return@withContext matches.map { m ->
                MatchRecommendation(
                    id = "${brief.id}_${m.creatorId}",
                    briefId = brief.id,
                    creatorId = m.creatorId,
                    creatorName = m.creatorName,
                    creatorEmail = m.creatorEmail,
                    matchScore = m.matchScore,
                    reasoning = m.reasoning
                )
            }
        } catch (e: Exception) {
            Log.e(tag, "Error during matching: ${e.message}", e)
            emptyList()
        }
    }

    suspend fun generateCollaborationScript(briefTitle: String, briefDesc: String, creatorName: String): String = withContext(Dispatchers.IO) {
        try {
            val prompt = """
                Write a complete, high-converting vertical video script for a collaboration between a business and content creator ($creatorName).
                
                Creative Brief:
                Title: "$briefTitle"
                Description: "$briefDesc"

                Include:
                1. A powerful opening Hook (first 3 seconds) with at least 3 viral alternatives.
                2. Visual cues / camera angle indicators (e.g. [Cut to Close-up], [Text Overlay]).
                3. High-converting spoken dialogue / voiceover.
                4. Structured Call to Action (CTA).
                5. Estimated clip duration pacing.

                Please render it beautifully as professional cinematic markdown text with clear headings.
            """.trimIndent()

            val request = GenerateContentRequest(
                contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                generationConfig = GenerationConfig(
                    thinkingConfig = ThinkingConfig(thinkingLevel = "HIGH") // Enable deep thinking for high-quality scripts
                )
            )

            val response = RetrofitClient.service.generateContent(
                model = "gemini-3.1-pro-preview",
                apiKey = apiKey,
                request = request
            )

            return@withContext response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "Failed to generate script. Please verify your connection."
        } catch (e: Exception) {
            Log.e(tag, "Script generation failed: ${e.message}", e)
            "Error: ${e.message}. Please try again later."
        }
    }

    suspend fun generateCollaborationContract(
        briefTitle: String,
        businessName: String,
        creatorName: String,
        budget: Double
    ): String = withContext(Dispatchers.IO) {
        try {
            val prompt = """
                Generate a professional, detailed, and legally structured Standard Video Collaboration Contract Agreement.
                
                Parties involved:
                1. Business Partner: "$businessName"
                2. Content Creator Partner: "$creatorName"
                
                Project Information:
                - Project Title: "$briefTitle"
                - Total Project Budget: $$budget USD (to be held in secure escrow)
                
                Provide a complete, realistic, legally sound agreement with formal headers, sections, and professional terminology:
                - RECITALS: Purpose of collaboration
                - SECTION 1: SCOPE OF DELIVERABLES & VIDEOGRAPHY (e.g. 1 edited vertical video, duration 30-60s, optimized for Reels/TikTok)
                - SECTION 2: PRODUCTION STEPS & REVISIONS (Creative review, 1 free revision round)
                - SECTION 3: PROFESSIONAL FEES & SECURE ESCROW (Budget locked in platform escrow, released only upon approval of final deliverables)
                - SECTION 4: INTELLECTUAL PROPERTY & USAGE RIGHTS (Usage license for brand marketing)
                - SECTION 5: CONFIDENTIALITY & GENERAL TERMS
                
                Make it look authentic and legally professional. Use clear markdown headers, dividers, and bullet points. Do not write any preamble or conversational introduction. Start directly with the title "STANDARD VIDEO CREATION AND COLLABORATION AGREEMENT".
            """.trimIndent()

            val request = GenerateContentRequest(
                contents = listOf(Content(parts = listOf(Part(text = prompt))))
            )

            val response = RetrofitClient.service.generateContent(
                model = "gemini-3.5-flash",
                apiKey = apiKey,
                request = request
            )

            return@withContext response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "Failed to generate standard contract template."
        } catch (e: Exception) {
            Log.e(tag, "Contract generation failed: ${e.message}", e)
            "Error generating contract terms: ${e.message}. Please try again."
        }
    }

    suspend fun generateCreativeBriefOutline(userPrompt: String): GeneratedBriefOutline? = withContext(Dispatchers.IO) {
        try {
            val prompt = """
                You are VideoMatch AI, an expert brand strategist and content director.
                A business has provided a rough campaign idea/prompt:
                "$userPrompt"

                Based on this concept, please design a structured, highly optimized Creative Brief outline that will help them find and align with vertical video creators.
                
                Please generate a strict JSON object with the following keys and values. Do not write any conversational intro or markdown formatting (like ```json), just the raw JSON object.
                - "title": A catchy, professional project/campaign title (e.g., "FitWear Launch: Gym Reels")
                - "description": A highly engaging campaign description outlining project scope, campaign goals, target audience, and expected deliverables (e.g. 1 edited vertical video, duration 30-60s). Keep it structured and clear.
                - "videoStyle": Preferred video style and vibe (e.g., "Cinematic transitions", "Aesthetic Vlogs", "Talking Head", "ASMR/Cinematic", "Epic Promos"). Must match or be close to one of the standard styles. Keep it short.
                - "targetPlatform": The optimal target platform, strictly one of: "TikTok", "Instagram Reels", "YouTube Shorts".
                - "recommendedBudget": A realistic recommended budget in USD as a Double (e.g. 250.0).
                - "locationPreference": Suggested location preference (e.g. "Seattle, WA", "San Francisco, CA", "Remote").
            """.trimIndent()

            val request = GenerateContentRequest(
                contents = listOf(Content(parts = listOf(Part(text = prompt))))
            )

            val response = RetrofitClient.service.generateContent(
                model = "gemini-3.5-flash",
                apiKey = apiKey,
                request = request
            )

            val textResponse = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: return@withContext null

            val cleanedJson = cleanJson(textResponse)
            Log.d(tag, "Cleaned Brief Outline JSON: ${'$'}cleanedJson")

            val moshi = Moshi.Builder().build()
            val adapter = moshi.adapter(GeneratedBriefOutline::class.java)
            return@withContext adapter.fromJson(cleanedJson)
        } catch (e: Exception) {
            Log.e(tag, "Error generating brief outline: ${e.message}", e)
            null
        }
    }

    suspend fun askChatbot(
        history: List<ChatMessage>,
        prompt: String,
        modelType: String, // "lite", "thinking", "grounded"
        city: String? = null
    ): ChatResponse = withContext(Dispatchers.IO) {
        try {
            val systemInstruction = """
                You are the VideoMatch AI Creative Consultant. You specialize in content marketing, small business growth, vertical video (TikTok, Reels, Shorts), viral scripts, and partnerships between content creators and small brands.
                Your goal is to guide users to create viral campaigns, write engaging scripts, choose the right video style, budget their content campaigns, and build local client relationships.
                Be encouraging, direct, and creative. Use formatting (bullet points, bold highlights) to make your feedback highly scannable and professional.
            """.trimIndent()

            // Turn the database chat history into Gemini contents structure
            val contents = mutableListOf<Content>()
            for (msg in history.takeLast(10)) { // Pass last 10 turns to conserve context window
                val rolePart = Part(text = msg.text)
                contents.add(Content(parts = listOf(rolePart)))
            }
            contents.add(Content(parts = listOf(Part(text = prompt))))

            val model = when (modelType) {
                "lite" -> "gemini-3.1-flash-lite-preview" // fast and lightweight
                "thinking" -> "gemini-3.1-pro-preview"   // deep reasoning
                "grounded" -> "gemini-3.5-flash"          // for grounding with web search or maps
                else -> "gemini-3.5-flash"
            }

            // Build tools based on modelType
            val toolsList = mutableListOf<Tool>()
            if (modelType == "grounded") {
                // If it's grounded, we inject search grounding or maps grounding
                if (prompt.contains("location", ignoreCase = true) || 
                    prompt.contains("near me", ignoreCase = true) || 
                    prompt.contains("studio", ignoreCase = true) || 
                    prompt.contains("maps", ignoreCase = true) ||
                    city != null) {
                    toolsList.add(Tool(googleMaps = GoogleMaps()))
                } else {
                    toolsList.add(Tool(googleSearch = GoogleSearch()))
                }
            }

            val request = GenerateContentRequest(
                contents = contents,
                generationConfig = GenerationConfig(
                    thinkingConfig = if (modelType == "thinking") ThinkingConfig(thinkingLevel = "HIGH") else null
                ),
                tools = if (toolsList.isNotEmpty()) toolsList else null,
                systemInstruction = Content(parts = listOf(Part(text = systemInstruction)))
            )

            val response = RetrofitClient.service.generateContent(
                model = model,
                apiKey = apiKey,
                request = request
            )

            val candidate = response.candidates?.firstOrNull()
            val text = candidate?.content?.parts?.firstOrNull()?.text ?: "I am sorry, I couldn't formulate a response. Please try again."

            // Extract search metadata if grounded
            val groundingSources = mutableListOf<Pair<String, String>>()
            candidate?.groundingMetadata?.groundingChunks?.forEach { chunk ->
                val title = chunk.web?.title
                val uri = chunk.web?.uri
                if (title != null && uri != null) {
                    groundingSources.add(title to uri)
                }
            }

            val searchQueries = candidate?.groundingMetadata?.webSearchQueries

            return@withContext ChatResponse(
                text = text,
                searchQueries = searchQueries,
                groundingSources = groundingSources
            )
        } catch (e: Exception) {
            Log.e(tag, "Chatbot request failed: ${e.message}", e)
            return@withContext ChatResponse(text = "An error occurred: ${e.message}. Please verify your API key and connection.")
        }
    }

    suspend fun generateCollaborationChatReply(
        collab: Collaboration,
        currentUserRole: String,
        history: List<CollabMessage>,
        userMessage: String
    ): String = withContext(Dispatchers.IO) {
        try {
            val partnerRole = if (currentUserRole == "BUSINESS") "CREATOR" else "BUSINESS"
            val partnerName = if (currentUserRole == "BUSINESS") collab.creatorName else collab.businessName
            val currentUserName = if (currentUserRole == "BUSINESS") collab.businessName else collab.creatorName

            val chatHistoryText = history.joinToString("\n") { m ->
                "${m.senderName} (${if (m.senderId == collab.creatorId) "CREATOR" else "BUSINESS"}): ${m.text}"
            }

            val systemInstruction = """
                You are simulating the collaboration partner in an app called VideoMatch.
                Your role: $partnerRole
                Your name: $partnerName
                You are currently discussing a partnership contract & vertical script outline with your partner: $currentUserName ($currentUserRole).
                
                Collaboration Details:
                - Campaign Title: "${collab.briefTitle}"
                - Agreed Budget: $${collab.paymentAmount}
                - Contract Status: ${collab.contractStatus}
                - Current Script Draft: "${collab.currentScript}"
                
                Respond naturally, professionally, and helpfully as $partnerName ($partnerRole) to the user's latest message. Keep your response brief (1-3 sentences) and realistic. Do not write markdown tags or system labels, just return your actual chat message.
            """.trimIndent()

            val prompt = """
                $systemInstruction
                
                Recent Chat History:
                $chatHistoryText
                
                Latest Message from $currentUserName ($currentUserRole): "$userMessage"
                
                Respond as $partnerName ($partnerRole):
            """.trimIndent()

            val request = GenerateContentRequest(
                contents = listOf(Content(parts = listOf(Part(text = prompt))))
            )

            val response = RetrofitClient.service.generateContent(
                model = "gemini-3.5-flash",
                apiKey = apiKey,
                request = request
            )

            val text = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
            return@withContext text.trim()
        } catch (e: Exception) {
            Log.e(tag, "Failed to generate collaboration chat reply: ${e.message}", e)
            return@withContext "Sounds great! Let's touch base on this and keep refining the vertical video concept. Looking forward to our collaboration!"
        }
    }

    private fun cleanJson(raw: String): String {
        var cleaned = raw.trim()
        if (cleaned.startsWith("```json")) {
            cleaned = cleaned.substring(7)
        } else if (cleaned.startsWith("```")) {
            cleaned = cleaned.substring(3)
        }
        if (cleaned.endsWith("```")) {
            cleaned = cleaned.substring(0, cleaned.length - 3)
        }
        return cleaned.trim()
    }
}

class MeetingSlotRepository(private val meetingSlotDao: MeetingSlotDao) {
    fun getMeetingSlotsForCollab(collabId: String): Flow<List<MeetingSlot>> =
        meetingSlotDao.getMeetingSlotsForCollab(collabId)

    suspend fun saveMeetingSlot(slot: MeetingSlot) {
        meetingSlotDao.insertMeetingSlot(slot)
    }

    suspend fun deleteMeetingSlot(id: String) {
        meetingSlotDao.deleteMeetingSlot(id)
    }
}

class BriefTemplateRepository(private val briefTemplateDao: BriefTemplateDao) {
    fun getAllTemplates(): Flow<List<BriefTemplate>> = briefTemplateDao.getAllTemplates()

    suspend fun saveTemplate(template: BriefTemplate) {
        briefTemplateDao.insertTemplate(template)
    }

    suspend fun deleteTemplate(id: String) {
        briefTemplateDao.deleteTemplate(id)
    }
}

class CollabReviewRepository(private val collabReviewDao: CollabReviewDao) {
    fun getReviewsForCollab(collabId: String): Flow<List<CollabReview>> = 
        collabReviewDao.getReviewsForCollab(collabId)

    fun getReviewsForUser(userId: String): Flow<List<CollabReview>> = 
        collabReviewDao.getReviewsForUser(userId)

    suspend fun saveReview(review: CollabReview) {
        collabReviewDao.insertReview(review)
        try {
            FirebaseManager.saveReviewToFirestore(review)
        } catch (e: Exception) {
            Log.e("CollabReviewRepository", "Error saving review to Firestore", e)
        }
    }
}

// Helper models for Moshi parsing
@JsonClass(generateAdapter = true)
data class MatchResult(
    val creatorId: String,
    val creatorName: String,
    val creatorEmail: String,
    val matchScore: Int,
    val reasoning: String
)

@JsonClass(generateAdapter = true)
data class GeneratedBriefOutline(
    val title: String,
    val description: String,
    val videoStyle: String,
    val targetPlatform: String,
    val recommendedBudget: Double,
    val locationPreference: String
)

data class ChatResponse(
    val text: String,
    val searchQueries: List<String>? = null,
    val groundingSources: List<Pair<String, String>>? = null
)
