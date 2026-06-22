package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "leads")
data class LeadEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val phone: String,
    val status: String, // "New", "Contacted", "Converted", "Trash"
    val qualityScore: String, // "High", "Medium", "Low"
    val channel: String, // "WhatsApp", "Email", "Direct"
    val notes: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "cinematic_videos")
data class CinematicVideoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val prompt: String,
    val script: String,
    val voiceoverText: String,
    val selectedModel: String, // "Cinematic Ultra", "Vibrant Anime", "Cyberpunk Realism" or Veo models
    val musicGenre: String, // "Classic Cinematic", "Electronic Beat", "Chill Ambient"
    val status: String, // "Generating", "Quality Check", "Completed", "Failed"
    val reRenderCount: Int = 0,
    val videoLengthSec: Int = 30,
    val timestamp: Long = System.currentTimeMillis(),
    val isVeo: Boolean = false,
    val resolution: String = "1080p",
    val aspectRatio: String = "16:9",
    val videoUri: String? = null
)

@Entity(tableName = "video_products")
data class VideoProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val checkoutUrl: String,
    val price: Double,
    val description: String,
    val isOfferActive: Boolean = true
)

@Entity(tableName = "integrations")
data class IntegrationEntity(
    @PrimaryKey val id: String, // "wati", "meta", "google", "notion", "moz", "surfer"
    val name: String,
    val isConnected: Boolean,
    val apiKey: String,
    val metricValue: String,
    val lastSyncTime: Long = System.currentTimeMillis()
)

@Entity(tableName = "revenue_metrics")
data class RevenueMetricEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val views: Long,
    val clickedCount: Long,
    val adsSpend: Double,
    val conversionRate: Double, // percentage (e.g. 2.5)
    val finalRevenue: Double,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "lead_interactions")
data class LeadInteractionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val leadId: Int,
    val type: String, // "Register", "Status Change", "Manual Log", "Webhook Trigger"
    val description: String,
    val timestamp: Long = System.currentTimeMillis()
)
