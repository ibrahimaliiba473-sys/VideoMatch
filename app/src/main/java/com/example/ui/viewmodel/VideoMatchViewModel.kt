package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.remote.FirebaseManager
import com.example.data.repository.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class VideoMatchViewModel(
    application: Application,
    private val userRepository: UserRepository,
    private val briefRepository: BriefRepository,
    private val collaborationRepository: CollaborationRepository,
    private val collaborationRequestRepository: CollaborationRequestRepository,
    private val chatRepository: ChatRepository,
    private val geminiRepository: GeminiRepository,
    private val meetingSlotRepository: MeetingSlotRepository,
    private val briefTemplateRepository: BriefTemplateRepository,
    private val collabReviewRepository: CollabReviewRepository
) : AndroidViewModel(application) {

    val currentUserId = userRepository.currentUserId

    val templates: StateFlow<List<BriefTemplate>> = briefTemplateRepository.getAllTemplates()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedCollabReviews = MutableStateFlow<List<CollabReview>>(emptyList())

    // UI States
    val userProfile: StateFlow<UserProfile?> = userRepository.getProfile(currentUserId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val creators: StateFlow<List<UserProfile>> = userRepository.getCreators()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val businesses: StateFlow<List<UserProfile>> = userRepository.getBusinesses()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val briefs: StateFlow<List<CreativeBrief>> = briefRepository.getBriefs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val collaborations: StateFlow<List<Collaboration>> = collaborationRepository.getCollaborationsForBusiness(currentUserId)
        .combine(collaborationRepository.getCollaborationsForCreator(currentUserId)) { bus, cre ->
            (bus + cre).distinctBy { it.id }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val collaborationRequests: StateFlow<List<CollaborationRequest>> = userProfile
        .flatMapLatest { profile ->
            if (profile == null) {
                flowOf(emptyList())
            } else if (profile.role == "BUSINESS") {
                collaborationRequestRepository.getRequestsForBusiness(profile.id)
            } else {
                collaborationRequestRepository.getRequestsForCreator(profile.id)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatMessages: StateFlow<List<ChatMessage>> = chatRepository.getMessages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val personalizedCollabFeed: StateFlow<List<CreativeBrief>> = userProfile
        .combine(briefs) { profile, allBriefs ->
            if (profile == null || profile.role != "CREATOR") {
                emptyList()
            } else {
                val creatorNiches = profile.videoStyles
                    .split(",")
                    .map { it.trim().lowercase() }
                    .filter { it.isNotEmpty() }
                
                if (creatorNiches.isEmpty()) {
                    allBriefs.filter { it.status == "OPEN" }
                } else {
                    allBriefs.filter { brief ->
                        brief.status == "OPEN" && (
                            creatorNiches.any { niche ->
                                brief.title.lowercase().contains(niche) ||
                                brief.description.lowercase().contains(niche) ||
                                brief.videoStyle.lowercase().contains(niche)
                            }
                        )
                    }
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _notifications = MutableStateFlow<List<CollabNotification>>(emptyList())
    val notifications: StateFlow<List<CollabNotification>> = _notifications.asStateFlow()

    fun addNotification(requestId: String, title: String, message: String) {
        val newNotification = CollabNotification(
            id = UUID.randomUUID().toString(),
            requestId = requestId,
            title = title,
            message = message,
            timestamp = System.currentTimeMillis(),
            isRead = false
        )
        _notifications.value = listOf(newNotification) + _notifications.value
    }

    fun markAllNotificationsAsRead() {
        _notifications.value = _notifications.value.map { it.copy(isRead = true) }
    }

    fun clearNotifications() {
        _notifications.value = emptyList()
    }

    init {
        viewModelScope.launch {
            briefTemplateRepository.getAllTemplates().firstOrNull()?.let { list ->
                if (list.isEmpty()) {
                    val defaults = listOf(
                        BriefTemplate(
                            id = "tmpl_1",
                            title = "UGC Product Video",
                            description = "An engaging unboxing and authentic 60-second product demonstration focusing on benefits and physical texture. Use enthusiastic tones.",
                            videoStyle = "TikTok UGC",
                            targetPlatform = "TikTok",
                            budget = 250.0,
                            locationPreference = "Remote / Any Location",
                            isDefault = true
                        ),
                        BriefTemplate(
                            id = "tmpl_2",
                            title = "Aesthetic Lifestyle Vlog",
                            description = "A warm, high-aesthetic vlog format showing seamless product integration in daily wellness routines. Relaxing morning aesthetic with ambient audio.",
                            videoStyle = "Aesthetic Vlogs",
                            targetPlatform = "Instagram Reels",
                            budget = 400.0,
                            locationPreference = "New York, NY",
                            isDefault = true
                        ),
                        BriefTemplate(
                            id = "tmpl_3",
                            title = "Epic Promo Commercial",
                            description = "High-energy, cinematic product commercial with dynamic cuts, strong voiceover, and visual showcase. Designed to capture immediate retention.",
                            videoStyle = "Epic Promos",
                            targetPlatform = "YouTube Shorts",
                            budget = 800.0,
                            locationPreference = "Los Angeles, CA",
                            isDefault = true
                        )
                    )
                    defaults.forEach { briefTemplateRepository.saveTemplate(it) }
                }
            }
        }

        viewModelScope.launch {
            userProfile.filterNotNull().collectLatest { profile ->
                collaborationRequestRepository.syncRequestsFromFirestore(profile.role, profile.id)
                briefRepository.syncBriefsFromFirestore()
            }
        }

        viewModelScope.launch {
            var previousRequests: List<CollaborationRequest>? = null
            collaborationRequests.collect { currentRequests ->
                if (previousRequests != null) {
                    currentRequests.forEach { currentReq ->
                        val prevReq = previousRequests?.find { it.id == currentReq.id }
                        if (prevReq != null) {
                            if (prevReq.status != currentReq.status) {
                                val title = "Proposal Status Changed"
                                val message = "Your collaboration request for '${currentReq.briefTitle}' was updated to ${currentReq.status.uppercase()}."
                                addNotification(currentReq.id, title, message)
                            }
                        } else {
                            val profile = userProfile.value
                            if (profile?.role == "BUSINESS" && currentReq.businessId == currentUserId && currentReq.status == "PENDING") {
                                val title = "New Collaboration Pitch"
                                val message = "${currentReq.creatorName} submitted a new proposal for your campaign '${currentReq.briefTitle}'."
                                addNotification(currentReq.id, title, message)
                            }
                        }
                    }
                }
                previousRequests = currentRequests
            }
        }
    }

    fun refreshCollaborationFeed() {
        viewModelScope.launch {
            briefRepository.syncBriefsFromFirestore()
            userProfile.value?.let { profile ->
                collaborationRequestRepository.syncRequestsFromFirestore(profile.role, profile.id)
            }
        }
    }

    private val _activeRecommendations = MutableStateFlow<List<MatchRecommendation>>(emptyList())
    val activeRecommendations: StateFlow<List<MatchRecommendation>> = _activeRecommendations.asStateFlow()

    private val _selectedCollaborationId = MutableStateFlow<String?>(null)
    val selectedCollaboration: StateFlow<Collaboration?> = _selectedCollaborationId
        .flatMapLatest { id ->
            if (id == null) flowOf(null)
            else collaborationRepository.getCollaborationById(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val selectedCollabMessages: StateFlow<List<CollabMessage>> = _selectedCollaborationId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList())
            else collaborationRepository.getCollabMessages(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedCollabMeetingSlots: StateFlow<List<MeetingSlot>> = _selectedCollaborationId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList())
            else meetingSlotRepository.getMeetingSlotsForCollab(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Operation Indicators
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isGeneratingBriefMatches = MutableStateFlow(false)
    val isGeneratingBriefMatches: StateFlow<Boolean> = _isGeneratingBriefMatches.asStateFlow()

    private val _isGeneratingScript = MutableStateFlow(false)
    val isGeneratingScript: StateFlow<Boolean> = _isGeneratingScript.asStateFlow()

    private val _isGeneratingContract = MutableStateFlow(false)
    val isGeneratingContract: StateFlow<Boolean> = _isGeneratingContract.asStateFlow()

    private val _isGeneratingBriefOutline = MutableStateFlow(false)
    val isGeneratingBriefOutline: StateFlow<Boolean> = _isGeneratingBriefOutline.asStateFlow()

    val isFirebaseEnabled: StateFlow<Boolean> = flow {
        emit(FirebaseManager.isInitialized)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, FirebaseManager.isInitialized)

    init {
        viewModelScope.launch {
            // Insert initial mock profiles so matching returns real profiles out-of-the-box
            userRepository.insertDemoProfilesIfEmpty()
            
            // Check if user profile already exists. If not, auto-create a developer profile
            val profile = userRepository.getProfileOnce(currentUserId)
            if (profile == null) {
                userRepository.saveProfile(
                    UserProfile(
                        id = currentUserId,
                        name = "Sarah Jenkins (EcoBites)",
                        email = "sarah@ecobites.co",
                        avatarUrl = "https://images.unsplash.com/photo-1544005313-94ddf0286df2?auto=format&fit=crop&w=150&q=80",
                        role = "BUSINESS",
                        industry = "Organic Food & Hospitality",
                        location = "Seattle, WA",
                        bio = "EcoBites delivers organic, compost-packaged snack boxes. We want viral local UGC content to boost Seattle awareness.",
                        budgetRange = "$150 - $400/video"
                    )
                )
            }
        }
    }

    // --- Profile Operations ---
    fun saveUserProfile(
        name: String,
        email: String,
        role: String,
        industry: String,
        location: String,
        bio: String,
        styles: String,
        pricing: String,
        portfolioUrls: String = "",
        equipment: String = ""
    ) {
        viewModelScope.launch {
            val oldProfile = userRepository.getProfileOnce(currentUserId)
            val updated = UserProfile(
                id = currentUserId,
                name = name,
                email = email,
                avatarUrl = oldProfile?.avatarUrl ?: "https://images.unsplash.com/photo-1544005313-94ddf0286df2?auto=format&fit=crop&w=150&q=80",
                role = role,
                industry = industry,
                location = location,
                bio = bio,
                budgetRange = if (role == "BUSINESS") pricing else "",
                pricing = if (role == "CREATOR") pricing else "",
                videoStyles = styles,
                portfolioUrls = portfolioUrls,
                equipment = equipment
            )
            userRepository.saveProfile(updated)
        }
    }

    fun updateProfilePicture(avatarBase64: String) {
        viewModelScope.launch {
            val oldProfile = userRepository.getProfileOnce(currentUserId)
            val updated = oldProfile?.copy(avatarUrl = avatarBase64) ?: UserProfile(
                id = currentUserId,
                name = "My Developer Profile",
                email = "developer@example.com",
                avatarUrl = avatarBase64,
                role = "CREATOR"
            )
            userRepository.saveProfile(updated)
        }
    }

    // --- Creative Briefs ---
    fun loadRecommendationsForBrief(briefId: String) {
        viewModelScope.launch {
            briefRepository.getRecommendationsForBrief(briefId).collect {
                _activeRecommendations.value = it
            }
        }
    }

    fun generateBriefOutline(userPrompt: String, onComplete: (GeneratedBriefOutline?) -> Unit) {
        viewModelScope.launch {
            _isGeneratingBriefOutline.value = true
            val result = geminiRepository.generateCreativeBriefOutline(userPrompt)
            onComplete(result)
            _isGeneratingBriefOutline.value = false
        }
    }

    fun submitCreativeBrief(
        title: String,
        description: String,
        style: String,
        platform: String,
        budget: Double,
        location: String
    ) {
        viewModelScope.launch {
            _isGeneratingBriefMatches.value = true
            val briefId = UUID.randomUUID().toString()
            val user = userProfile.value
            val brief = CreativeBrief(
                id = briefId,
                businessId = currentUserId,
                businessName = user?.name ?: "Local Business",
                title = title,
                description = description,
                videoStyle = style,
                targetPlatform = platform,
                budget = budget,
                locationPreference = location,
                timestamp = System.currentTimeMillis()
            )
            
            // 1. Save Brief Locally
            briefRepository.saveBrief(brief)

            // 2. Trigger Gemini Creator Matchmaking asynchronously with High Thinking!
            val recommendations = geminiRepository.analyzeAndMatchCreators(brief)
            if (recommendations.isNotEmpty()) {
                briefRepository.saveRecommendations(recommendations)
                // Set status to MATCHED since recommendations are available
                briefRepository.saveBrief(brief.copy(status = "MATCHED"))
                _activeRecommendations.value = recommendations
            }
            _isGeneratingBriefMatches.value = false
        }
    }

    fun deleteBrief(briefId: String) {
        viewModelScope.launch {
            briefRepository.deleteBrief(briefId)
            if (_activeRecommendations.value.firstOrNull()?.briefId == briefId) {
                _activeRecommendations.value = emptyList()
            }
        }
    }

    // --- Collaborations ---
    private var activeMsgListener: com.google.firebase.firestore.ListenerRegistration? = null

    fun selectCollaboration(id: String?) {
        _selectedCollaborationId.value = id
        activeMsgListener?.remove()
        activeMsgListener = null
        
        if (id != null) {
            populateDefaultSlotsForCollab(id)
            
            // Sync once first to catch up on any historical messages from Firestore
            viewModelScope.launch {
                collaborationRepository.syncCollabMessagesFromFirestore(id)
            }
            
            // Listen in real-time to Firestore for newly added messages
            activeMsgListener = FirebaseManager.observeCollabMessagesRealtime(id) { msg ->
                viewModelScope.launch {
                    // Save locally in Room database
                    collaborationRepository.sendCollabMessage(msg)
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        activeMsgListener?.remove()
        activeMsgListener = null
    }

    // --- Meeting Slot Operations ---
    fun proposeMeetingSlot(collabId: String, title: String, dateStr: String, timeStr: String, duration: Int, notes: String = "") {
        val profile = userProfile.value ?: return
        viewModelScope.launch {
            val slotId = UUID.randomUUID().toString()
            val slot = MeetingSlot(
                id = slotId,
                collabId = collabId,
                title = title,
                dateStr = dateStr,
                timeStr = timeStr,
                durationMinutes = duration,
                status = "AVAILABLE",
                hostId = profile.id,
                hostName = profile.name,
                notes = notes,
                lastUpdated = System.currentTimeMillis()
            )
            meetingSlotRepository.saveMeetingSlot(slot)
            
            // Send a collaboration message notification
            val botMsg = CollabMessage(
                id = UUID.randomUUID().toString(),
                collabId = collabId,
                senderId = "assistant_bot",
                senderName = "Scheduler Bot",
                text = "📅 Proposed a new meeting slot: '$title' on $dateStr at $timeStr ($duration mins). Notes: $notes",
                timestamp = System.currentTimeMillis()
            )
            collaborationRepository.sendCollabMessage(botMsg)
        }
    }

    fun bookMeetingSlot(slot: MeetingSlot) {
        val profile = userProfile.value ?: return
        viewModelScope.launch {
            val bookedSlot = slot.copy(
                status = "BOOKED",
                attendeeId = profile.id,
                attendeeName = profile.name,
                lastUpdated = System.currentTimeMillis()
            )
            meetingSlotRepository.saveMeetingSlot(bookedSlot)

            // Send a collaboration message notification
            val botMsg = CollabMessage(
                id = UUID.randomUUID().toString(),
                collabId = slot.collabId,
                senderId = "assistant_bot",
                senderName = "Scheduler Bot",
                text = "✅ Meeting slot booked: '${slot.title}' on ${slot.dateStr} at ${slot.timeStr} with ${profile.name}.",
                timestamp = System.currentTimeMillis()
            )
            collaborationRepository.sendCollabMessage(botMsg)
        }
    }

    fun deleteMeetingSlot(slotId: String, collabId: String) {
        viewModelScope.launch {
            meetingSlotRepository.deleteMeetingSlot(slotId)
        }
    }

    fun populateDefaultSlotsForCollab(collabId: String) {
        viewModelScope.launch {
            val collabFlow = collaborationRepository.getCollaborationById(collabId)
            val collab = collabFlow.firstOrNull() ?: return@launch
            val currentProfile = userProfile.value ?: return@launch
            
            val hostId = if (currentProfile.role == "BUSINESS") collab.creatorId else collab.businessId
            val hostName = if (currentProfile.role == "BUSINESS") collab.creatorName else collab.businessName

            val defaultSlots = listOf(
                MeetingSlot(
                    id = "slot_${collabId}_1",
                    collabId = collabId,
                    title = "Initial Creative Briefing",
                    dateStr = "Jul 16, 2026",
                    timeStr = "10:00 AM",
                    durationMinutes = 30,
                    status = "AVAILABLE",
                    hostId = hostId,
                    hostName = hostName,
                    notes = "Let's align on target platform aesthetic and script flow."
                ),
                MeetingSlot(
                    id = "slot_${collabId}_2",
                    collabId = collabId,
                    title = "Script Review & Feedback",
                    dateStr = "Jul 17, 2026",
                    timeStr = "02:30 PM",
                    durationMinutes = 45,
                    status = "AVAILABLE",
                    hostId = hostId,
                    hostName = hostName,
                    notes = "Walkthrough of vertical script visual directions."
                )
            )
            for (slot in defaultSlots) {
                meetingSlotRepository.saveMeetingSlot(slot)
            }
        }
    }

    fun proposeCollaboration(brief: CreativeBrief, creator: UserProfile) {
        viewModelScope.launch {
            val collabId = UUID.randomUUID().toString()
            val collab = Collaboration(
                id = collabId,
                briefId = brief.id,
                businessId = brief.businessId,
                creatorId = creator.id,
                briefTitle = brief.title,
                businessName = brief.businessName,
                creatorName = creator.name,
                contractStatus = "PROPOSED",
                paymentAmount = brief.budget,
                lastUpdated = System.currentTimeMillis()
            )
            collaborationRepository.saveCollaboration(collab)
            _selectedCollaborationId.value = collabId
        }
    }

    fun sendCollaborationRequest(brief: CreativeBrief, message: String) {
        val profile = userProfile.value ?: return
        viewModelScope.launch {
            val reqId = UUID.randomUUID().toString()
            val request = CollaborationRequest(
                id = reqId,
                briefId = brief.id,
                briefTitle = brief.title,
                businessId = brief.businessId,
                businessName = brief.businessName,
                creatorId = profile.id,
                creatorName = profile.name,
                creatorEmail = profile.email,
                creatorAvatarUrl = profile.avatarUrl,
                message = message,
                status = "PENDING",
                timestamp = System.currentTimeMillis()
            )
            collaborationRequestRepository.sendCollaborationRequest(request)
            
            // Trigger simulated email notification to the business owner
            try {
                val businessProfile = userRepository.getProfileOnce(brief.businessId)
                val recipientEmail = businessProfile?.email ?: "business@example.com"
                com.example.util.EmailNotificationManager.triggerRequestEmail(getApplication(), request, recipientEmail)
            } catch (e: Exception) {
                Log.e("VideoMatchVM", "Failed to send email notification to business: ${e.message}")
            }
        }
    }

    fun respondToCollaborationRequest(request: CollaborationRequest, accept: Boolean) {
        viewModelScope.launch {
            val newStatus = if (accept) "ACCEPTED" else "DECLINED"
            collaborationRequestRepository.updateRequestStatus(request.id, newStatus)
            
            // Trigger simulated email notification to the creator
            try {
                com.example.util.EmailNotificationManager.triggerStatusUpdateEmail(
                    getApplication(), 
                    request, 
                    newStatus, 
                    request.creatorEmail
                )
            } catch (e: Exception) {
                Log.e("VideoMatchVM", "Failed to send status update email: ${e.message}")
            }
            
            if (accept) {
                // Save collaboration on acceptance so that standard discussion/scripters can run
                val collabId = "request_${request.id}"
                val collab = Collaboration(
                    id = collabId,
                    briefId = request.briefId,
                    businessId = request.businessId,
                    creatorId = request.creatorId,
                    briefTitle = request.briefTitle,
                    businessName = request.businessName,
                    creatorName = request.creatorName,
                    contractStatus = "PROPOSED",
                    paymentAmount = 500.0,
                    lastUpdated = System.currentTimeMillis()
                )
                collaborationRepository.saveCollaboration(collab)
            }
        }
    }

    fun generateScriptWithAI(collab: Collaboration, briefTitle: String, briefDesc: String) {
        viewModelScope.launch {
            _isGeneratingScript.value = true
            val script = geminiRepository.generateCollaborationScript(
                briefTitle = briefTitle,
                briefDesc = briefDesc,
                creatorName = collab.creatorName
            )
            val updated = collab.copy(
                currentScript = script,
                lastUpdated = System.currentTimeMillis()
            )
            collaborationRepository.saveCollaboration(updated)
            _isGeneratingScript.value = false
        }
    }

    fun updateScript(collab: Collaboration, newScript: String) {
        viewModelScope.launch {
            val updated = collab.copy(
                currentScript = newScript,
                lastUpdated = System.currentTimeMillis()
            )
            collaborationRepository.saveCollaboration(updated)
        }
    }

    fun sendCollaborationMessage(collab: Collaboration, senderId: String, senderName: String, text: String) {
        viewModelScope.launch {
            val userMsg = CollabMessage(
                id = UUID.randomUUID().toString(),
                collabId = collab.id,
                senderId = senderId,
                senderName = senderName,
                text = text,
                timestamp = System.currentTimeMillis()
            )
            collaborationRepository.sendCollabMessage(userMsg)

            // Auto-trigger a simulated response using Gemini after a 1.5 second delay
            kotlinx.coroutines.delay(1500)
            
            val currentMsgHistory = selectedCollabMessages.value
            val currentUserRole = if (senderId == collab.creatorId) "CREATOR" else "BUSINESS"
            
            val replyText = geminiRepository.generateCollaborationChatReply(
                collab = collab,
                currentUserRole = currentUserRole,
                history = currentMsgHistory,
                userMessage = text
            )

            val partnerId = if (senderId == collab.creatorId) collab.businessId else collab.creatorId
            val partnerName = if (senderId == collab.creatorId) collab.businessName else collab.creatorName

            val partnerMsg = CollabMessage(
                id = UUID.randomUUID().toString(),
                collabId = collab.id,
                senderId = partnerId,
                senderName = partnerName,
                text = replyText,
                timestamp = System.currentTimeMillis()
            )
            collaborationRepository.sendCollabMessage(partnerMsg)
        }
    }

    fun updateContractStatus(collab: Collaboration, newStatus: String) {
        viewModelScope.launch {
            val updated = collab.copy(
                contractStatus = newStatus,
                lastUpdated = System.currentTimeMillis()
            )
            collaborationRepository.saveCollaboration(updated)

            // Trigger simulated email notification to the opposite party
            try {
                val partnerId = if (currentUserId == collab.creatorId) collab.businessId else collab.creatorId
                val partnerProfile = userRepository.getProfileOnce(partnerId)
                val recipientEmail = partnerProfile?.email ?: "partner@example.com"
                com.example.util.EmailNotificationManager.triggerProjectStatusEmail(
                    getApplication(), 
                    collab, 
                    newStatus, 
                    recipientEmail
                )
            } catch (e: Exception) {
                Log.e("VideoMatchVM", "Failed to send project status email: ${e.message}")
            }
        }
    }

    fun generateContractWithAI(collab: Collaboration) {
        viewModelScope.launch {
            _isGeneratingContract.value = true
            val contract = geminiRepository.generateCollaborationContract(
                briefTitle = collab.briefTitle,
                businessName = collab.businessName,
                creatorName = collab.creatorName,
                budget = collab.paymentAmount
            )
            val updated = collab.copy(
                contractText = contract,
                lastUpdated = System.currentTimeMillis()
            )
            collaborationRepository.saveCollaboration(updated)
            _isGeneratingContract.value = false
        }
    }

    fun signContract(collab: Collaboration, signerRole: String, signatureName: String) {
        viewModelScope.launch {
            val updated = if (signerRole == "BUSINESS") {
                collab.copy(
                    businessSignature = signatureName,
                    lastUpdated = System.currentTimeMillis()
                )
            } else {
                collab.copy(
                    creatorSignature = signatureName,
                    lastUpdated = System.currentTimeMillis()
                )
            }
            collaborationRepository.saveCollaboration(updated)
            
            // Auto-check if both are signed
            val freshCollab = collaborationRepository.getCollaborationById(collab.id).firstOrNull() ?: updated
            if (!freshCollab.businessSignature.isNullOrBlank() && !freshCollab.creatorSignature.isNullOrBlank() && freshCollab.contractStatus == "PROPOSED") {
                updateContractStatus(freshCollab, "SIGNED")
            }
        }
    }

    fun processEscrowPayment(collab: Collaboration, cardNum: String, holderName: String, billingZip: String) {
        viewModelScope.launch {
            val escrowId = "TX-ESC-" + UUID.randomUUID().toString().substring(0, 8).uppercase()
            val details = "Simulated secure payment via Visa/MC ending in ${cardNum.takeLast(4)}. Holder: $holderName. Processor: Platform Gateway Security."
            val updated = collab.copy(
                contractStatus = "SIGNED",
                escrowTxId = escrowId,
                paymentGatewayDetails = details,
                lastUpdated = System.currentTimeMillis()
            )
            collaborationRepository.saveCollaboration(updated)
        }
    }

    fun releaseEscrowPayment(collab: Collaboration) {
        viewModelScope.launch {
            val releaseId = "TX-REL-" + UUID.randomUUID().toString().substring(0, 8).uppercase()
            val updated = collab.copy(
                contractStatus = "PAID",
                releaseTxId = releaseId,
                lastUpdated = System.currentTimeMillis()
            )
            collaborationRepository.saveCollaboration(updated)
        }
    }

    fun proposeCustomCollaboration(
        briefTitle: String,
        businessId: String,
        businessName: String,
        creatorId: String,
        creatorName: String,
        paymentAmount: Double
    ) {
        viewModelScope.launch {
            val collabId = UUID.randomUUID().toString()
            val collab = Collaboration(
                id = collabId,
                briefId = "custom_match_${UUID.randomUUID().toString().take(6)}",
                businessId = businessId,
                creatorId = creatorId,
                briefTitle = briefTitle,
                businessName = businessName,
                creatorName = creatorName,
                contractStatus = "PROPOSED",
                paymentAmount = paymentAmount,
                lastUpdated = System.currentTimeMillis()
            )
            collaborationRepository.saveCollaboration(collab)
            _selectedCollaborationId.value = collabId
        }
    }

    // --- Multi-turn AI Assistant Chatbot ---
    fun sendMessageToAI(text: String, modelType: String) {
        if (text.isBlank()) return
        
        viewModelScope.launch {
            val userMsg = ChatMessage(
                id = UUID.randomUUID().toString(),
                senderId = currentUserId,
                senderName = userProfile.value?.name ?: "You",
                text = text,
                isFromBot = false,
                timestamp = System.currentTimeMillis()
            )
            chatRepository.addMessage(userMsg)

            _isLoading.value = true
            val history = chatMessages.value
            val userLocation = userProfile.value?.location

            // Ask the chatbot, passes coordinates or city to search/maps tool if grounded model
            val response = geminiRepository.askChatbot(
                history = history,
                prompt = text,
                modelType = modelType,
                city = userLocation
            )

            // Convert citations/sources to clean footer
            var responseText = response.text
            if (!response.groundingSources.isNullOrEmpty()) {
                val sourcesSection = StringBuilder("\n\n📚 **Grounded Sources:**")
                response.groundingSources.forEachIndexed { idx, source ->
                    sourcesSection.append("\n${idx + 1}. [${source.first}](${source.second})")
                }
                responseText += sourcesSection.toString()
            }

            val botMsg = ChatMessage(
                id = UUID.randomUUID().toString(),
                senderId = "assistant_bot",
                senderName = "VideoMatch AI",
                text = responseText,
                isFromBot = true,
                timestamp = System.currentTimeMillis(),
                modelType = modelType
            )
            chatRepository.addMessage(botMsg)
            _isLoading.value = false
        }
    }

    fun clearChat() {
        viewModelScope.launch {
            chatRepository.clearChat()
        }
    }

    fun saveBriefAsTemplate(title: String, desc: String, style: String, platform: String, budget: Double, location: String) {
        viewModelScope.launch {
            val template = BriefTemplate(
                id = "tmpl_" + UUID.randomUUID().toString(),
                title = title,
                description = desc,
                videoStyle = style,
                targetPlatform = platform,
                budget = budget,
                locationPreference = location,
                isDefault = false
            )
            briefTemplateRepository.saveTemplate(template)
        }
    }

    fun deleteTemplate(id: String) {
        viewModelScope.launch {
            briefTemplateRepository.deleteTemplate(id)
        }
    }

    fun loadReviewsForCollab(collabId: String) {
        viewModelScope.launch {
            collabReviewRepository.getReviewsForCollab(collabId).collect {
                selectedCollabReviews.value = it
            }
        }
    }

    fun submitCollabReview(collabId: String, raterId: String, raterName: String, rateeId: String, rateeName: String, rating: Int, feedback: String) {
        viewModelScope.launch {
            val review = CollabReview(
                id = UUID.randomUUID().toString(),
                collabId = collabId,
                raterId = raterId,
                raterName = raterName,
                rateeId = rateeId,
                rateeName = rateeName,
                rating = rating,
                feedback = feedback,
                timestamp = System.currentTimeMillis()
            )
            collabReviewRepository.saveReview(review)
        }
    }
}

class VideoMatchViewModelFactory(
    private val application: Application
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(VideoMatchViewModel::class.java)) {
            val db = AppDatabase.getDatabase(application)
            val userRepo = UserRepository(db.userProfileDao())
            val briefRepo = BriefRepository(db.creativeBriefDao(), db.matchRecommendationDao())
            val collabRepo = CollaborationRepository(db.collaborationDao(), db.collabMessageDao())
            val collabRequestRepo = CollaborationRequestRepository(db.collaborationRequestDao())
            val chatRepo = ChatRepository(db.chatMessageDao())
            val geminiRepo = GeminiRepository(db.userProfileDao())
            val meetingSlotRepo = MeetingSlotRepository(db.meetingSlotDao())
            val briefTemplateRepo = BriefTemplateRepository(db.briefTemplateDao())
            val collabReviewRepo = CollabReviewRepository(db.collabReviewDao())

            @Suppress("UNCHECKED_CAST")
            return VideoMatchViewModel(
                application,
                userRepo,
                briefRepo,
                collabRepo,
                collabRequestRepo,
                chatRepo,
                geminiRepo,
                meetingSlotRepo,
                briefTemplateRepo,
                collabReviewRepo
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
