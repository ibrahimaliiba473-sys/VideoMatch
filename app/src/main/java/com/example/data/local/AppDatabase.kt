package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.*

@Database(
    entities = [
        UserProfile::class,
        CreativeBrief::class,
        MatchRecommendation::class,
        Collaboration::class,
        ChatMessage::class,
        CollabMessage::class,
        CollaborationRequest::class,
        MeetingSlot::class,
        BriefTemplate::class,
        CollabReview::class
    ],
    version = 8,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun creativeBriefDao(): CreativeBriefDao
    abstract fun matchRecommendationDao(): MatchRecommendationDao
    abstract fun collaborationDao(): CollaborationDao
    abstract fun chatMessageDao(): ChatMessageDao
    abstract fun collabMessageDao(): CollabMessageDao
    abstract fun collaborationRequestDao(): CollaborationRequestDao
    abstract fun meetingSlotDao(): MeetingSlotDao
    abstract fun briefTemplateDao(): BriefTemplateDao
    abstract fun collabReviewDao(): CollabReviewDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "videomatch_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
