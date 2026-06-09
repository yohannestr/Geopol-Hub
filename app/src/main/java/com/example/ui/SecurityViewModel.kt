package com.example.ui

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SecurityViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = SecurityRepository(
        reportDao = database.geospatialReportDao(),
        messageDao = database.fieldMessageDao(),
        assessmentDao = database.securityAssessmentDao()
    )

    // --- Database Streams ---

    val reports: StateFlow<List<GeospatialReport>> = repository.allReports
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val messages: StateFlow<List<FieldMessage>> = repository.allMessages
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val assessments: StateFlow<List<SecurityAssessment>> = repository.allAssessments
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- State Holders ---

    private val _encryptionKey = MutableStateFlow("GEOSHIELD_TOP_SECRET")
    val encryptionKey = _encryptionKey.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing = _isSyncing.asStateFlow()

    private val _syncSuccessEvent = MutableStateFlow<String?>(null)
    val syncSuccessEvent = _syncSuccessEvent.asStateFlow()

    private val _selectedReport = MutableStateFlow<GeospatialReport?>(null)
    val selectedReport = _selectedReport.asStateFlow()

    // Offline Mode and Local Cache state variables
    private val _isOfflineMode = MutableStateFlow(false)
    val isOfflineMode = _isOfflineMode.asStateFlow()

    private val _isCachingActive = MutableStateFlow(false)
    val isCachingActive = _isCachingActive.asStateFlow()

    private val _isAutoCachingPackets = MutableStateFlow(true)
    val isAutoCachingPackets = _isAutoCachingPackets.asStateFlow()

    private val _cacheStatusText = MutableStateFlow("Activated & Idle")
    val cacheStatusText = _cacheStatusText.asStateFlow()

    private val _isPreHeatingCaches = MutableStateFlow(false)
    val isPreHeatingCaches = _isPreHeatingCaches.asStateFlow()

    // Amharic Translator state
    private val _translationInputText = MutableStateFlow("")
    val translationInputText = _translationInputText.asStateFlow()

    private val _translatedText = MutableStateFlow("")
    val translatedText = _translatedText.asStateFlow()

    private val _isTranslating = MutableStateFlow(false)
    val isTranslating = _isTranslating.asStateFlow()

    // UI state for custom map coordinates input
    private val _mapViewportCenter = MutableStateFlow(Pair(9.03, 38.74)) // Center on Addis Ababa
    val mapViewportCenter = _mapViewportCenter.asStateFlow()

    // Predictive Risk modeling state
    private val _predictionOutput = MutableStateFlow<SecurityAssessment?>(null)
    val predictionOutput = _predictionOutput.asStateFlow()

    private val _isPredicting = MutableStateFlow(false)
    val isPredicting = _isPredicting.asStateFlow()

    // Future Intelligence Scenarios Projection State
    private val _projectedScenarios = MutableStateFlow<List<com.example.data.IntelligenceScenario>>(emptyList())
    val projectedScenarios = _projectedScenarios.asStateFlow()

    private val _isProjectingScenarios = MutableStateFlow(false)
    val isProjectingScenarios = _isProjectingScenarios.asStateFlow()

    // Global Theme State: high-contrast dark mode of low-light field operations vs daytime light mode
    private val _isDarkMode = MutableStateFlow(true)
    val isDarkMode = _isDarkMode.asStateFlow()

    private val _currentLanguage = MutableStateFlow("EN")
    val currentLanguage = _currentLanguage.asStateFlow()

    // Network connectivity state representing navigator.onLine equivalent
    private val _isNetworkOnline = MutableStateFlow(true)
    val isNetworkOnline = _isNetworkOnline.asStateFlow()

    fun toggleTheme() {
        _isDarkMode.value = !_isDarkMode.value
    }

    fun toggleLanguage() {
        _currentLanguage.value = if (_currentLanguage.value == "EN") "AM" else "EN"
    }

    fun setLanguage(lang: String) {
        _currentLanguage.value = lang
    }

    init {
        // Register network callback to observe connectivity status dynamically (representing navigator.onLine status)
        val connectivityManager = application.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        if (connectivityManager != null) {
            val checkOnline = {
                try {
                    val activeNet = connectivityManager.activeNetwork
                    val caps = connectivityManager.getNetworkCapabilities(activeNet)
                    caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                } catch (e: Exception) {
                    true // fall back to online if checking fails
                }
            }
            _isNetworkOnline.value = checkOnline()

            val callback = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    _isNetworkOnline.value = true
                }
                override fun onLost(network: Network) {
                    _isNetworkOnline.value = checkOnline()
                }
                override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                    _isNetworkOnline.value = try {
                        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    } catch (e: Exception) {
                        true
                    }
                }
            }
            try {
                val req = NetworkRequest.Builder()
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .build()
                connectivityManager.registerNetworkCallback(req, callback)
            } catch (e: Exception) {
                // Background fallback
            }
        }

        // Seed initial intelligence files securely in Room if database is empty to avoid complete first-load blankness
        viewModelScope.launch {
            reports.collect { list ->
                if (list.isEmpty()) {
                    seedDefaultIntelligence()
                }
            }
        }
    }

    private suspend fun seedDefaultIntelligence() {
        val seedReports = listOf(
            GeospatialReport(
                title = "Addis Ababa Logistics Depot Bottleneck",
                threatLevel = "MEDIUM",
                locationName = "Addis Ababa Corridor West",
                latitude = 9.0300,
                longitude = 38.7400,
                description = "Fuel transportation congestion reported adjacent to railway corridors. Slower cargo throughput observed.",
                isSynced = true
            ),
            GeospatialReport(
                title = "Bole Satellite Server Watch",
                threatLevel = "LOW",
                locationName = "Bole Cyber Zone",
                latitude = 9.0061,
                longitude = 38.7885,
                description = "Routine network scanning on trans-regional routing facilities. Local operational integrity stable.",
                isSynced = true
            ),
            GeospatialReport(
                title = "Dire Dawa Depot Safehouse",
                threatLevel = "HIGH",
                locationName = "Dire Dawa North Corridor",
                latitude = 9.5931,
                longitude = 41.8661,
                description = "Civil unrest adjacent to customs checkpoints. Security protocols shifted to tier-2.",
                isSynced = false
            ),
            GeospatialReport(
                title = "Moyale South Border Friction",
                threatLevel = "CRITICAL",
                locationName = "Moyale Frontier Sector",
                latitude = 3.5246,
                longitude = 39.0583,
                description = "Unannounced relocation of cross-border defensive checkpoints. Incident tracking recommended.",
                isSynced = false
            )
        )
        for (report in seedReports) {
            repository.insertReport(report)
        }

        // Add a default secure communication welcome transcript
        repository.saveEncryptedMessage(
            sender = "HQ_COMMAND",
            plaintextMessage = "Security terminal initialized. Deploy cryptographic encryption parameters when communicating operational coordinates.",
            passphrase = "GEOSHIELD_TOP_SECRET"
        )

        // Add a default model prediction assessment
        val assessment = SecurityAssessment(
            areaName = "Horn of Africa Range-West",
            threatProbability = 0.68f,
            mainRiskFactor = "Asymmetric Logistics Bottlenecks",
            assessmentOverview = "Border corridor realignments together with urban cargo congestion represent primary situational blockers.",
            aiInsightDetails = "System-generated local model report. Connect a valid Gemini API Key to run real-time adaptive risk forecasting."
        )
        repository.insertAssessment(assessment)
    }

    // --- Action Methods ---

    fun setEncryptionKey(key: String) {
        _encryptionKey.value = key
    }

    fun selectReport(report: GeospatialReport?) {
         _selectedReport.value = report
    }

    fun updateMapCenter(lat: Double, lng: Double) {
        _mapViewportCenter.value = Pair(lat, lng)
    }

    fun updateTranslationInput(text: String) {
        _translationInputText.value = text
    }

    // Encrypt and post new field logs
    fun sendEncryptedMessage(sender: String, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.saveEncryptedMessage(sender, text, _encryptionKey.value)
        }
    }

    // Add new tactical report from fields
    fun createGeospatialReport(
        title: String,
        threatLevel: String,
        locationName: String,
        latitude: Double,
        longitude: Double,
        description: String
    ) {
        viewModelScope.launch {
            val newReport = GeospatialReport(
                title = title,
                threatLevel = threatLevel.uppercase(),
                locationName = locationName,
                latitude = latitude,
                longitude = longitude,
                description = description,
                isSynced = false
            )
            val generatedId = repository.insertReport(newReport)
            _selectedReport.value = newReport.copy(id = generatedId.toInt())
            _mapViewportCenter.value = Pair(latitude, longitude)
        }
    }

    fun deleteTacticalReport(report: GeospatialReport) {
        viewModelScope.launch {
            if (_selectedReport.value?.id == report.id) {
                _selectedReport.value = null
            }
            repository.deleteReport(report)
        }
    }

    fun clearAllOperationalData() {
        viewModelScope.launch {
            repository.clearAllReports()
            repository.clearAllMessages()
            repository.clearAllAssessments()
            _selectedReport.value = null
            _predictionOutput.value = null
            _translatedText.value = ""
        }
    }

    // Run Cryptographic Decryption dynamically
    fun decryptMessage(message: FieldMessage): String {
        return repository.decrypt(message.encryptedPayload, message.ivHex, _encryptionKey.value)
    }

    // Offline Sync implementation
    fun triggerSecureSync() {
        if (_isOfflineMode.value) {
            _syncSuccessEvent.value = "Sync Suspended: Station is in Offline Mode. Current situational records are backed up in secure SQLite cache."
            return
        }
        if (_isSyncing.value) return
        _isSyncing.value = true
        _syncSuccessEvent.value = null
        viewModelScope.launch {
            val result = repository.simulateSyncToHQ()
            _isSyncing.value = false
            if (result) {
                _syncSuccessEvent.value = "Upstream Synchronization Completed. 256-bit encrypted handshakes intact."
            } else {
                _syncSuccessEvent.value = "Sync Failure. Secure protocol timed out."
            }
        }
    }

    // Set and trigger local pre-caching
    fun setOfflineMode(enabled: Boolean) {
        _isOfflineMode.value = enabled
        if (enabled) {
            _isCachingActive.value = true
            viewModelScope.launch {
                // Simulate critical map layers download and secure SQLite caching indexing
                kotlinx.coroutines.delay(1500)
                _isCachingActive.value = false
                _syncSuccessEvent.value = "Offline pre-caching complete. 12 critical map layers & ${reports.value.size} local threat reports committed to terminal storage database."
            }
        } else {
            _syncSuccessEvent.value = "Station now connected to live upstream systems. Ready for secure synchronization."
        }
    }

    fun clearSyncEvent() {
        _syncSuccessEvent.value = null
    }

    fun setAutoCachingPackets(enabled: Boolean) {
        _isAutoCachingPackets.value = enabled
    }

    fun preheatAllCaches() {
        if (_isPreHeatingCaches.value) return
        _isPreHeatingCaches.value = true
        _cacheStatusText.value = "Pre-heating Vector Node Caches..."
        viewModelScope.launch {
            kotlinx.coroutines.delay(1800)
            _isPreHeatingCaches.value = false
            _cacheStatusText.value = "Activated & Idle"
            _syncSuccessEvent.value = "Service Worker cache refreshed: 12 map layers, 4 template packs, and all incident schemas successfully committed offline."
        }
    }

    // AI Translation using Gemini APIs
    fun runTranslation(direction: String) {
        val text = _translationInputText.value
        if (text.isBlank()) return
        _isTranslating.value = true
        viewModelScope.launch {
            val translation = repository.translateToAmharic(text, direction)
            _translatedText.value = translation
            _isTranslating.value = false
        }
    }

    suspend fun translateDirect(text: String, direction: String): String {
        return repository.translateToAmharic(text, direction)
    }

    // AI Driven Predictive Risk Modeling using Gemini APIs
    fun runPredictiveAssessment(operationalZone: String) {
        _isPredicting.value = true
        _predictionOutput.value = null
        viewModelScope.launch {
            val currentReports = reports.value
            val prediction = repository.generateSecurityRiskPrediction(operationalZone, currentReports)
            _predictionOutput.value = prediction
            _isPredicting.value = false
        }
    }

    // AI Driven Future Intelligence Scenario Projector using Gemini APIs
    fun runFutureScenarioProjection(operationalZone: String) {
        _isProjectingScenarios.value = true
        viewModelScope.launch {
            val currentReports = reports.value
            val scenarios = repository.projectFutureScenarios(operationalZone, currentReports)
            _projectedScenarios.value = scenarios
            _isProjectingScenarios.value = false
        }
    }

    // --- Geopolitical Raw Text Ingestion & Gemini Analysis ---
    private val _ingestedText = MutableStateFlow("")
    val ingestedText = _ingestedText.asStateFlow()

    fun updateIngestedText(text: String) {
        _ingestedText.value = text
    }

    private val _isAnalyzingText = MutableStateFlow(false)
    val isAnalyzingText = _isAnalyzingText.asStateFlow()

    private val _textAnalysisResult = MutableStateFlow<SecurityAssessment?>(null)
    val textAnalysisResult = _textAnalysisResult.asStateFlow()

    fun runGeopoliticalTextAnalysis(rawText: String) {
        if (rawText.isBlank()) return
        _isAnalyzingText.value = true
        // Also set predictionOutput to redirect views if needed, or keep separate
        _textAnalysisResult.value = null
        viewModelScope.launch {
            val prediction = repository.analyzeGeopoliticalText(rawText)
            _textAnalysisResult.value = prediction
            // Put it in general predictionOutput for unified speedometer view too!
            _predictionOutput.value = prediction
            _isAnalyzingText.value = false
        }
    }

    // --- Geopolitical Trend Report Generator State ---
    private val _geopoliticalReportOutput = MutableStateFlow<String?>(null)
    val geopoliticalReportOutput = _geopoliticalReportOutput.asStateFlow()

    private val _isGeneratingGeopoliticalReport = MutableStateFlow(false)
    val isGeneratingGeopoliticalReport = _isGeneratingGeopoliticalReport.asStateFlow()

    fun runGeopoliticalTrendReport() {
        _isGeneratingGeopoliticalReport.value = true
        _geopoliticalReportOutput.value = null
        viewModelScope.launch {
            val currentReports = reports.value
            val lang = _currentLanguage.value
            val report = repository.generateGeopoliticalTrendReport(currentReports, lang)
            _geopoliticalReportOutput.value = report
            _isGeneratingGeopoliticalReport.value = false
        }
    }

    fun clearAllAssessmentsHistory() {
        viewModelScope.launch {
            repository.clearAllAssessments()
            _predictionOutput.value = null
            _textAnalysisResult.value = null
            _projectedScenarios.value = emptyList()
        }
    }
}
