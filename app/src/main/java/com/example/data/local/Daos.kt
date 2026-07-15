package com.example.data.local

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profiles WHERE id = :id")
    fun getUserProfile(id: String): Flow<UserProfile?>

    @Query("SELECT * FROM user_profiles WHERE id = :id")
    suspend fun getUserProfileOnce(id: String): UserProfile?

    @Query("SELECT * FROM user_profiles WHERE role = :role")
    fun getUserProfilesByRole(role: String): Flow<List<UserProfile>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfile)

    @Query("DELETE FROM user_profiles WHERE id = :id")
    suspend fun deleteUserProfile(id: String)
}

@Dao
interface CreativeBriefDao {
    @Query("SELECT * FROM creative_briefs ORDER BY timestamp DESC")
    fun getAllBriefs(): Flow<List<CreativeBrief>>

    @Query("SELECT * FROM creative_briefs WHERE businessId = :businessId ORDER BY timestamp DESC")
    fun getBriefsByBusiness(businessId: String): Flow<List<CreativeBrief>>

    @Query("SELECT * FROM creative_briefs WHERE id = :id")
    suspend fun getBriefById(id: String): CreativeBrief?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBrief(brief: CreativeBrief)

    @Query("DELETE FROM creative_briefs WHERE id = :id")
    suspend fun deleteBrief(id: String)
}

@Dao
interface MatchRecommendationDao {
    @Query("SELECT * FROM match_recommendations WHERE briefId = :briefId ORDER BY matchScore DESC")
    fun getRecommendationsForBrief(briefId: String): Flow<List<MatchRecommendation>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecommendations(recommendations: List<MatchRecommendation>)

    @Query("DELETE FROM match_recommendations WHERE briefId = :briefId")
    suspend fun deleteRecommendationsForBrief(briefId: String)
}

@Dao
interface CollaborationDao {
    @Query("SELECT * FROM collaborations ORDER BY lastUpdated DESC")
    fun getAllCollaborations(): Flow<List<Collaboration>>

    @Query("SELECT * FROM collaborations WHERE businessId = :businessId ORDER BY lastUpdated DESC")
    fun getCollaborationsByBusiness(businessId: String): Flow<List<Collaboration>>

    @Query("SELECT * FROM collaborations WHERE creatorId = :creatorId ORDER BY lastUpdated DESC")
    fun getCollaborationsByCreator(creatorId: String): Flow<List<Collaboration>>

    @Query("SELECT * FROM collaborations WHERE id = :id")
    fun getCollaborationById(id: String): Flow<Collaboration?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollaboration(collaboration: Collaboration)
}

@Dao
interface ChatMessageDao {
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessage)

    @Query("DELETE FROM chat_messages")
    suspend fun clearChat()
}

@Dao
interface CollabMessageDao {
    @Query("SELECT * FROM collab_messages WHERE collabId = :collabId ORDER BY timestamp ASC")
    fun getMessagesForCollab(collabId: String): Flow<List<CollabMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: CollabMessage)
}

@Dao
interface CollaborationRequestDao {
    @Query("SELECT * FROM collaboration_requests ORDER BY timestamp DESC")
    fun getAllRequests(): Flow<List<CollaborationRequest>>

    @Query("SELECT * FROM collaboration_requests WHERE businessId = :businessId ORDER BY timestamp DESC")
    fun getRequestsForBusiness(businessId: String): Flow<List<CollaborationRequest>>

    @Query("SELECT * FROM collaboration_requests WHERE creatorId = :creatorId ORDER BY timestamp DESC")
    fun getRequestsForCreator(creatorId: String): Flow<List<CollaborationRequest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: CollaborationRequest)

    @Query("UPDATE collaboration_requests SET status = :status WHERE id = :id")
    suspend fun updateRequestStatus(id: String, status: String)
}

@Dao
interface MeetingSlotDao {
    @Query("SELECT * FROM meeting_slots WHERE collabId = :collabId ORDER BY lastUpdated DESC")
    fun getMeetingSlotsForCollab(collabId: String): Flow<List<MeetingSlot>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeetingSlot(slot: MeetingSlot)

    @Query("DELETE FROM meeting_slots WHERE id = :id")
    suspend fun deleteMeetingSlot(id: String)
}

@Dao
interface BriefTemplateDao {
    @Query("SELECT * FROM brief_templates ORDER BY isDefault DESC")
    fun getAllTemplates(): Flow<List<BriefTemplate>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemplate(template: BriefTemplate)

    @Query("DELETE FROM brief_templates WHERE id = :id")
    suspend fun deleteTemplate(id: String)
}

@Dao
interface CollabReviewDao {
    @Query("SELECT * FROM collab_reviews WHERE collabId = :collabId ORDER BY timestamp DESC")
    fun getReviewsForCollab(collabId: String): Flow<List<CollabReview>>

    @Query("SELECT * FROM collab_reviews WHERE rateeId = :userId ORDER BY timestamp DESC")
    fun getReviewsForUser(userId: String): Flow<List<CollabReview>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: CollabReview)
}



