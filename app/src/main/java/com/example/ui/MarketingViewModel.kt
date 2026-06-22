package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MarketingViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = MarketingRepository(db.marketingDao())

    // --- DATABASE FLOWS ---
    val leads: StateFlow<List<LeadEntity>> = repository.allLeads
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val videos: StateFlow<List<CinematicVideoEntity>> = repository.allVideos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val products: StateFlow<List<VideoProductEntity>> = repository.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val integrations: StateFlow<List<IntegrationEntity>> = repository.allIntegrations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val revenueMetrics: StateFlow<List<RevenueMetricEntity>> = repository.allRevenueMetrics
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val interactions: StateFlow<List<LeadInteractionEntity>> = repository.allInteractions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- UI ACTION STATES ---
    private val _isGeneratingStory = MutableStateFlow(false)
    val isGeneratingStory: StateFlow<Boolean> = _isGeneratingStory.asStateFlow()

    private val _isGeneratingIdeas = MutableStateFlow(false)
    val isGeneratingIdeas: StateFlow<Boolean> = _isGeneratingIdeas.asStateFlow()

    private val _ideationOutput = MutableStateFlow("")
    val ideationOutput: StateFlow<String> = _ideationOutput.asStateFlow()

    private val _currentStoryOutput = MutableStateFlow<CinematicVideoEntity?>(null)
    val currentStoryOutput: StateFlow<CinematicVideoEntity?> = _currentStoryOutput.asStateFlow()

    private val _whatsappStatusMessage = MutableStateFlow("")
    val whatsappStatusMessage: StateFlow<String> = _whatsappStatusMessage.asStateFlow()

    init {
        // Pre-populate DB if empty
        viewModelScope.launch {
            try {
                repository.checkAndPrepopulate()
            } catch (e: Exception) {
                Log.e("MarketingViewModel", "Failure pre-populating Room: ${e.message}")
            }
        }
    }

    // --- ACTION FUNCTIONS ---

    /**
     * Resets Room DB to initial sample state
     */
    fun resetDatabase() {
        viewModelScope.launch {
            repository.resetDatabase()
        }
    }

    /**
     * Submit manual lead test. Automatically trigger AI classifier pipeline
     */
    fun submitLead(name: String, email: String, phone: String, channel: String, notes: String, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                _whatsappStatusMessage.value = "Lead capture received. Initiating AI Quality Analysis..."
                val lead = repository.addLead(name, email, phone, channel, notes)
                
                // Simulate Automated secure delivery and WhatsApp trigger
                _whatsappStatusMessage.value = "Instant delivery webhook fired. Product secure access link sent to ${lead.email}."
                
                if (channel == "WhatsApp") {
                    _whatsappStatusMessage.value = "Captured! WATI WhatsApp integration triggered: 'Hello ${lead.name}, welcome to VidMarketingAI! Your secure course access link has been provisioned.'"
                }
                onComplete()
            } catch (e: Exception) {
                Log.e("MarketingViewModel", "Lead insertion error: ${e.message}")
                _whatsappStatusMessage.value = "Lead capture failed: ${e.localizedMessage}"
            }
        }
    }

    /**
     * Update lead state (New, Contacted, Converted, Trash)
     */
    fun updateLeadStatus(lead: LeadEntity, newStatus: String) {
        viewModelScope.launch {
            repository.updateLeadStatus(lead, newStatus)
        }
    }

    /**
     * Remove lead
     */
    fun deleteLead(lead: LeadEntity) {
        viewModelScope.launch {
            repository.deleteLead(lead)
        }
    }

    /**
     * Add manual interaction log for a lead
     */
    fun addManualInteraction(leadId: Int, type: String, description: String) {
        viewModelScope.launch {
            repository.addManualInteraction(leadId, type, description)
        }
    }

    /**
     * Triggers AI script creation utilizing Gemini
     */
    fun generateStoryScript(prompt: String, selectedModel: String, musicGenre: String) {
        if (prompt.isBlank()) return
        viewModelScope.launch {
            try {
                _isGeneratingStory.value = true
                _currentStoryOutput.value = null
                val completedRecord = repository.generateStoryScript(prompt, selectedModel, musicGenre)
                _currentStoryOutput.value = completedRecord
            } catch (e: Exception) {
                Log.e("MarketingViewModel", "Error generating storytelling script: ${e.message}")
            } finally {
                _isGeneratingStory.value = false
            }
        }
    }

    /**
     * Triggers Veo Video Generation utilising Veo tool models
     */
    fun generateVeoVideo(prompt: String, model: String, resolution: String, aspectRatio: String) {
        if (prompt.isBlank()) return
        viewModelScope.launch {
            try {
                _isGeneratingStory.value = true
                _currentStoryOutput.value = null
                val completedRecord = repository.generateVeoVideo(prompt, model, resolution, aspectRatio)
                _currentStoryOutput.value = completedRecord
            } catch (e: Exception) {
                Log.e("MarketingViewModel", "Error generating Veo video: ${e.message}")
            } finally {
                _isGeneratingStory.value = false
            }
        }
    }

    /**
     * Triggers AI Topic and tag creator
     */
    fun generateVideoTopics(niche: String) {
        if (niche.isBlank()) return
        viewModelScope.launch {
            try {
                _isGeneratingIdeas.value = true
                _ideationOutput.value = "Querying Gemini API for high-converting marketing campaigns and tags..."
                val response = repository.generateIdeasAndKeywords(niche)
                _ideationOutput.value = response
            } catch (e: Exception) {
                _ideationOutput.value = "Unable to fetch ideas: ${e.message}"
            } finally {
                _isGeneratingIdeas.value = false
            }
        }
    }

    /**
     * Toggle Integration State
     */
    fun toggleIntegration(id: String, isConnected: Boolean) {
        viewModelScope.launch {
            repository.toggleIntegration(id, isConnected)
        }
    }

    /**
     * Configures a digital offer product definition
     */
    fun setupOffer(title: String, price: Double, checkoutUrl: String, description: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.addProduct(title, price, checkoutUrl, description)
                onComplete()
            } catch (e: Exception) {
                Log.e("MarketingViewModel", "Error setting up checkout product: ${e.message}")
            }
        }
    }

    /**
     * Remove digital checkout offer definition
     */
    fun deleteProduct(product: VideoProductEntity) {
        viewModelScope.launch {
            repository.deleteProduct(product)
        }
    }

    /**
     * Delete a generated cinematic video by its id
     */
    fun deleteVideo(id: Int) {
        viewModelScope.launch {
            repository.deleteVideo(id)
        }
    }

    /**
     * Adds dynamic financial performance log
     */
    fun recordFinancialPerformance(views: Long, clickedCount: Long, adsSpend: Double, conversionRate: Double, finalRevenue: Double) {
        viewModelScope.launch {
            repository.recordRevenueMetric(views, clickedCount, adsSpend, conversionRate, finalRevenue)
        }
    }
}
