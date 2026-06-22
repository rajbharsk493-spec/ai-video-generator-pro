package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MarketingDao {
    // --- LEADS ---
    @Query("SELECT * FROM leads ORDER BY timestamp DESC")
    fun getAllLeads(): Flow<List<LeadEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLead(lead: LeadEntity): Long

    @Update
    suspend fun updateLead(lead: LeadEntity)

    @Delete
    suspend fun deleteLead(lead: LeadEntity)

    @Query("DELETE FROM leads")
    suspend fun clearAllLeads()

    // --- VIDEOS ---
    @Query("SELECT * FROM cinematic_videos ORDER BY timestamp DESC")
    fun getAllVideos(): Flow<List<CinematicVideoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideo(video: CinematicVideoEntity): Long

    @Update
    suspend fun updateVideo(video: CinematicVideoEntity)

    @Query("DELETE FROM cinematic_videos WHERE id = :id")
    suspend fun deleteVideoById(id: Int)

    // --- PRODUCTS ---
    @Query("SELECT * FROM video_products")
    fun getAllProducts(): Flow<List<VideoProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: VideoProductEntity): Long

    @Delete
    suspend fun deleteProduct(product: VideoProductEntity)

    // --- INTEGRATIONS ---
    @Query("SELECT * FROM integrations")
    fun getAllIntegrations(): Flow<List<IntegrationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIntegration(integration: IntegrationEntity)

    @Query("SELECT * FROM integrations WHERE id = :id")
    suspend fun getIntegrationById(id: String): IntegrationEntity?

    // --- REVENUE METRICS ---
    @Query("SELECT * FROM revenue_metrics ORDER BY timestamp DESC")
    fun getAllRevenueMetrics(): Flow<List<RevenueMetricEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRevenueMetric(metric: RevenueMetricEntity): Long

    // --- INTERACTIONS ---
    @Query("SELECT * FROM lead_interactions ORDER BY timestamp DESC")
    fun getAllInteractions(): Flow<List<LeadInteractionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInteraction(interaction: LeadInteractionEntity): Long

    @Query("DELETE FROM lead_interactions WHERE leadId = :leadId")
    suspend fun deleteInteractionsForLead(leadId: Int)

    @Query("DELETE FROM lead_interactions")
    suspend fun clearAllInteractions()
}
