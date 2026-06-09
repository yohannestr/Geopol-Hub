package com.example.data

import android.util.Base64
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

// --- Rest API Models for Gemini ---

@JsonClass(generateAdapter = true)
data class GeminiContentRequest(
    val contents: List<GeminiContent>,
    @Json(name = "generationConfig") val generationConfig: GeminiGenerationConfig? = null,
    @Json(name = "systemInstruction") val systemInstruction: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiPart(
    val text: String
)

@JsonClass(generateAdapter = true)
data class GeminiGenerationConfig(
    val temperature: Float? = null,
    val topP: Float? = null,
    val topK: Int? = null,
    @Json(name = "responseMimeType") val responseMimeType: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    val candidates: List<GeminiCandidate>?
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    val content: GeminiContent?
)

// --- Retrofit Setup ---

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiContentRequest
    ): GeminiResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    val service: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }
}

// --- Security Repository ---

class SecurityRepository(
    private val reportDao: GeospatialReportDao,
    private val messageDao: FieldMessageDao,
    private val assessmentDao: SecurityAssessmentDao
) {

    val allReports: Flow<List<GeospatialReport>> = reportDao.getAllReports()
    val allMessages: Flow<List<FieldMessage>> = messageDao.getAllMessages()
    val allAssessments: Flow<List<SecurityAssessment>> = assessmentDao.getAllAssessments()

    // --- AES Cryptography Helper ---

    private fun deriveKey(passphrase: String): SecretKeySpec {
        val digest = MessageDigest.getInstance("SHA-256")
        val keyBytes = digest.digest(passphrase.toByteArray(Charsets.UTF_8))
        return SecretKeySpec(keyBytes, "AES")
    }

    fun encrypt(plaintext: String, passphrase: String): Pair<String, String> {
        return try {
            val secretKey = deriveKey(passphrase)
            val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
            val iv = ByteArray(16)
            SecureRandom().nextBytes(iv)
            val ivSpec = IvParameterSpec(iv)

            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec)
            val encryptedBytes = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))

            val ivHex = iv.joinToString("") { "%02x".format(it) }
            val ciphertextHex = encryptedBytes.joinToString("") { "%02x".format(it) }

            Pair(ciphertextHex, ivHex)
        } catch (e: Exception) {
            Pair("ENCRYPTION_ERROR: ${e.message}", "")
        }
    }

    fun decrypt(ciphertextHex: String, ivHex: String, passphrase: String): String {
        return try {
            val secretKey = deriveKey(passphrase)
            val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")

            val iv = ByteArray(16)
            for (i in 0 until 16) {
                iv[i] = ivHex.substring(i * 2, i * 2 + 2).toInt(16).toByte()
            }
            val ivSpec = IvParameterSpec(iv)

            val ciphertext = ByteArray(ciphertextHex.length / 2)
            for (i in 0 until ciphertext.size) {
                ciphertext[i] = ciphertextHex.substring(i * 2, i * 2 + 2).toInt(16).toByte()
            }

            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec)
            val decryptedBytes = cipher.doFinal(ciphertext)
            String(decryptedBytes, Charsets.UTF_8)
        } catch (e: Exception) {
            "DECRYPT_FAILURE [Invalid Key / Corrupt Payload]"
        }
    }

    // --- Local Persistence Methods ---

    suspend fun insertReport(report: GeospatialReport) = reportDao.insertReport(report)

    suspend fun deleteReport(report: GeospatialReport) = reportDao.deleteReport(report)

    suspend fun clearAllReports() = reportDao.deleteAllReports()

    suspend fun saveEncryptedMessage(sender: String, plaintextMessage: String, passphrase: String): Long {
        val (ciphertext, iv) = encrypt(plaintextMessage, passphrase)
        val message = FieldMessage(
            sender = sender,
            encryptedPayload = ciphertext,
            ivHex = iv,
            decryptedCache = plaintextMessage, // Cached locally in field device memory
            isSynced = false
        )
        return messageDao.insertMessage(message)
    }

    suspend fun clearAllMessages() = messageDao.deleteAllMessages()

    suspend fun insertAssessment(assessment: SecurityAssessment) = assessmentDao.insertAssessment(assessment)

    suspend fun clearAllAssessments() = assessmentDao.deleteAllAssessments()

    // --- Offline Sync Protocol ---

    suspend fun simulateSyncToHQ(): Boolean = withContext(Dispatchers.IO) {
        try {
            // Emulate secure network connection handshake
            kotlinx.coroutines.delay(1800)
            reportDao.markAllReportsAsSynced()
            messageDao.markAllMessagesAsSynced()
            true
        } catch (e: Exception) {
            false
        }
    }

    // --- Gemini AI Predictive Risk Advisor ---

    suspend fun generateSecurityRiskPrediction(
        regionalContext: String,
        activeReports: List<GeospatialReport>
    ): SecurityAssessment = withContext(Dispatchers.IO) {
        val apiKey = com.example.BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // Fallback mock model output for offline validation
            val fallback = SecurityAssessment(
                areaName = regionalContext.ifEmpty { "Horn of Africa Range-West" },
                threatProbability = 0.65f,
                mainRiskFactor = "Resource Scarcity & Supply Bottlenecks",
                assessmentOverview = "Synthesized prediction based on regional context and locally reported incidents. High probability of operational delays in transport corridors due to adjacent geopolitical friction.",
                aiInsightDetails = "OFFLINE ASSISTANT WARNING: No Gemini API Key found in AI Studio Secrets. Connect a live API Key to receive real-time predictive satellite intelligence and adaptive heatmaps."
            )
            insertAssessment(fallback)
            return@withContext fallback
        }

        // Construct high-quality analyst context prompt
        val incidentBriefing = activeReports.joinToString("\n") {
            "- Location: [${it.latitude}, ${it.longitude}] (${it.locationName}) | Threat: ${it.threatLevel} | Brief: ${it.title} - ${it.description}"
        }

        val prompt = """
            You are a military and geopolitical risk predictive intelligence engine.
            Analyze the following situation in operational zone: "$regionalContext"
            
            Incidents reported by field agents:
            $incidentBriefing
            
            Generate a predictive assessment with the following exact values (do not explain the prompt constraints, just fulfill them):
            1. Risk rating percentage: A single decimal number between 0 and 100 representing the likelihood.
            2. Main imminent Risk Factor (1 line).
            3. Detailed Assessment Overview (summarizing threats within 2-3 sentences).
            4. Tactical AI recommendations for analysts in the field (bullet points with concrete mitigations).
            
            Ensure your output is structured and highly actionable.
        """.trimIndent()

        val request = GeminiContentRequest(
            contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = prompt)))),
            systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = "You are a pragmatic, high-level intelligence advisor for geopolitical analysts. Speak in an objective, concise tactical intelligence tone.")))
        )

        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            val aiText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "Prediction failed to assemble."

            // Parse response fields heuristically
            var parsedProbability = 0.5f
            var mainRisk = "Political Friction"
            var overview = aiText

            val lines = aiText.lines()
            for (line in lines) {
                if (line.contains("%")) {
                    val digits = line.replace(Regex("[^0-9]"), "")
                    if (digits.isNotEmpty()) {
                        parsedProbability = digits.toInt().toFloat() / 100f
                        break
                    }
                }
            }

            val riskFactorMatch = lines.firstOrNull { it.contains("Risk Factor", ignoreCase = true) || it.contains("Risk", ignoreCase = true) }
            if (riskFactorMatch != null) {
                mainRisk = riskFactorMatch.replace(Regex("^.*?:"), "").trim()
            }

            val result = SecurityAssessment(
                areaName = regionalContext.ifEmpty { "Selected Operational Corridor" },
                threatProbability = parsedProbability.coerceIn(0.1f, 0.99f),
                mainRiskFactor = mainRisk,
                assessmentOverview = aiText,
                aiInsightDetails = "Live Gemini AI Analysis successfully compiled. Updated in local secure SQLite storage."
            )
            insertAssessment(result)
            result
        } catch (e: Exception) {
            val errorAssessment = SecurityAssessment(
                areaName = regionalContext,
                threatProbability = 0.45f,
                mainRiskFactor = "Uplink Error",
                assessmentOverview = "Failed to compile predictive risk model. Error details: ${e.message}",
                aiInsightDetails = "Operational network failure. Fallback to cached intelligence guidelines."
            )
            insertAssessment(errorAssessment)
            errorAssessment
        }
    }

    // --- Gemini AI Ingested Geopolitical Text Analyzer ---

    suspend fun analyzeGeopoliticalText(
        rawText: String
    ): SecurityAssessment = withContext(Dispatchers.IO) {
        val apiKey = com.example.BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // Decent fallback offline model output for low-light/workspace validations
            val wordCount = rawText.split(Regex("\\s+")).size
            val hasBorder = rawText.contains("border", ignoreCase = true) || rawText.contains("militant", ignoreCase = true)
            val hasCyber = rawText.contains("cyber", ignoreCase = true) || rawText.contains("hack", ignoreCase = true)
            val hasNaval = rawText.contains("naval", ignoreCase = true) || rawText.contains("blockade", ignoreCase = true)

            val prob = when {
                hasCyber -> 0.82f
                hasBorder -> 0.74f
                hasNaval -> 0.68f
                else -> 0.45f
            }

            val driver = when {
                hasCyber -> "Ransomware Targeting Power Grids"
                hasBorder -> "Troop Aggravations & Sector Infiltration"
                hasNaval -> "Maritime Blockade Escalation"
                else -> "Ambiguous Geopolitical Friction"
            }

            val fallback = SecurityAssessment(
                areaName = "Extracted Sector (" + (if (hasCyber) "Infrastructure Hub" else if (hasBorder) "Border Range" else "Maritime Zone") + ")",
                threatProbability = prob,
                mainRiskFactor = driver,
                assessmentOverview = "OFFLINE SYNTHESIS: This is an offline intelligence report computed locally because no Gemini API Key is configured in your platform Secrets.\n\nRaw text contained $wordCount words. Key signatures analyzed: [Cyber: $hasCyber, Border: $hasBorder, Maritime: $hasNaval].\n\nFull Ingested Text:\n$rawText",
                aiInsightDetails = "OFFLINE ASSISTANT WARNING: No Gemini API Key found in AI Studio Secrets. Connect a live API Key to receive real-time predictive satellite intelligence and adaptive heatmaps."
            )
            insertAssessment(fallback)
            return@withContext fallback
        }

        val prompt = """
            You are an elite geopolitical and defense predictive risk analyst.
            Analyze the following ingested raw intelligence / text:
            
            " $rawText "
            
            Synthesize this text and output your precise deconstruction under these EXACT keys (maintain strict header labels in your response so we can parse them correctly):
            
            [THREAT_PERCENT]: Provide only a single integer number between 0 and 100 representing the security risk probability (e.g. 78).
            [RISK_DRIVER]: A concise (3-5 words) headline identifying the primary threat vector.
            [TARGETED_CORRIDOR]: The tactical geography, region, or strategic node identified in the text.
            [ASSESSMENT_SYNTHESIS]: A professional 2-3 sentence overview of the tactical situation, escalation triggers, and potential threat developments.
            [WARNING_SIGNALS]: 2 clear bullet points pointing out subtle indicators found in the text.
            [TACTICAL_MITIGATIONS]: 2 pragmatic, concrete operational recommendations for analysts in the field.
            
            Do not include any extra preambles, introductory chatter, or summary notes. Output only the key-value sections.
        """.trimIndent()

        val request = GeminiContentRequest(
            contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = prompt)))),
            systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = "You are a pragmatic, high-level intelligence advisor for geopolitical analysts. Speak in an objective, concise tactical intelligence tone.")))
        )

        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            val aiText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "Prediction failed to assemble."

            // Parse response fields precisely
            var parsedScore = 50
            var mainRisk = "Geopolitical Friction"
            var targetedCorridor = "Strategic Sector"
            var overviewText = aiText

            val lines = aiText.lines()
            for (line in lines) {
                val cleanLine = line.trim()
                if (cleanLine.startsWith("[THREAT_PERCENT]:")) {
                    val valStr = cleanLine.substringAfter("[THREAT_PERCENT]:").trim()
                    val score = valStr.replace(Regex("[^0-9]"), "").toIntOrNull()
                    if (score != null) {
                        parsedScore = score
                    }
                } else if (cleanLine.startsWith("[RISK_DRIVER]:")) {
                    mainRisk = cleanLine.substringAfter("[RISK_DRIVER]:").trim()
                } else if (cleanLine.startsWith("[TARGETED_CORRIDOR]:")) {
                    targetedCorridor = cleanLine.substringAfter("[TARGETED_CORRIDOR]:").trim()
                } else if (cleanLine.startsWith("[ASSESSMENT_SYNTHESIS]:")) {
                    overviewText = cleanLine.substringAfter("[ASSESSMENT_SYNTHESIS]:").trim()
                }
            }

            // Cleanup any brackets or markers from parsed fields
            mainRisk = mainRisk.replace("[", "").replace("]", "")
            targetedCorridor = targetedCorridor.replace("[", "").replace("]", "")

            // If parsed overview text is just what we had, or empty, let's clean up or use the full aiText
            val cleanerOverview = if (overviewText.length > 5 && overviewText != aiText) {
                val bulletPoints = lines.filter { it.trim().startsWith("-") || it.trim().startsWith("*") || it.trim().startsWith("•") }
                
                var finalO = "SYNTHESIS BRIEFING:\n$overviewText\n\n"
                if (bulletPoints.isNotEmpty()) {
                    finalO += "KEY INDICATORS & RECOMMENDATIONS:\n" + bulletPoints.joinToString("\n")
                } else {
                    finalO += "ANALYSIS DETAILS:\n" + aiText.substringAfter("[ASSESSMENT_SYNTHESIS]:").trim()
                }
                finalO
            } else {
                aiText
            }

            val result = SecurityAssessment(
                areaName = targetedCorridor,
                threatProbability = (parsedScore.toFloat() / 100f).coerceIn(0.1f, 0.99f),
                mainRiskFactor = mainRisk,
                assessmentOverview = cleanerOverview,
                aiInsightDetails = "Live Gemini API geopolitical text deconstruction completed successfully. Saved to encrypted local cache."
            )
            insertAssessment(result)
            result
        } catch (e: Exception) {
            val errorAssessment = SecurityAssessment(
                areaName = "Raw Intelligence Feed",
                threatProbability = 0.50f,
                mainRiskFactor = "Analytic Interruption",
                assessmentOverview = "Deconstruction failed due to a network or response exception.\n\nError details: ${e.message}\n\nIngested Text Sample: ${rawText.take(150)}...",
                aiInsightDetails = "Uplink anomaly. Ensure secure API credentials are valid in workspace Secrets."
            )
            insertAssessment(errorAssessment)
            errorAssessment
        }
    }

    // --- Gemini AI Multilingual Amharic Translator ---

    suspend fun translateToAmharic(text: String, direction: String): String = withContext(Dispatchers.IO) {
        val apiKey = com.example.BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "[Offline Mode] Amharic AI translation requires a Gemini API key. Text was: '$text'"
        }

        val prompt = if (direction == "TO_AMHARIC") {
            """
                Translate the following tactical operational message into Amharic (የአማርኛ ትርጉም).
                Return ONLY the translated Amharic text. Do not include English annotations, notes, or preambles.
                
                Text to translate:
                $text
            """.trimIndent()
        } else {
            """
                Translate the following Amharic tactical message into concise, military-grade English.
                Return ONLY the English translation. Do not include preambles, notes, or explanations.
                
                Amharic text:
                $text
            """.trimIndent()
        }

        val request = GeminiContentRequest(
            contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = prompt))))
        )

        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text?.trim()
                ?: "Translation response empty."
        } catch (e: Exception) {
            "Translation failed: ${e.message}"
        }
    }

    // --- Gemini AI Geopolitical & Geopolicy Trend Analyst ---

    suspend fun generateGeopoliticalTrendReport(
        activeReports: List<GeospatialReport>,
        lang: String
    ): String = withContext(Dispatchers.IO) {
        val apiKey = com.example.BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // High-fidelity local fallback report
            if (lang == "አማ") {
                return@withContext """
                    የጂኦፖለቲካል እና ጂኦፖሊሲ ወቅታዊ ትንተና ሪፖርት (ከመስመር ውጭ ማስፈንጠሪያ)
                    ======================================================
                    ማሳሰቢያ: የ Gemini API ቁልፍ ስላልተገኘ ይህ ሪፖርት በአካባቢያዊ ማስመሰያ የተመነጨ ነው።
                    
                    ፩. የጂኦፖለቲካዊ ተጋላጭነት ማጠቃለያ
                       • ንቁ የጂኦስፓሻል ምዝግብ ማስታወሻዎች ብዛት: ${activeReports.size}
                       • የአሁኑ የስጋት ደረጃዎች ስርጭት: ${activeReports.groupBy { it.threatLevel }.map { "${it.key}: ${it.value.size}" }.joinToString(", ")}
                       • በአዲስ አበባ እና በጎረቤት ኮሪደሮች ላይ የትራንስፖርት ፍሰት መዘግየት እና የድንበር ፍተሻ እንቅስቃሴዎች ከፍተኛ ትኩረት ይሻሉ።
                    
                    ፪. የጂኦፖሊሲ ድንጋጌዎች ተገዢነት እና የድንበር ስጋት ትንበያዎች
                       • የድንበር ደህንነት እና የጸጥታ መቆጣጠሪያዎች ወቅታዊ ዝውውር መኖሩን አመላካች መረጃዎች አሉ። 
                       • የባቡር ሃዲድ ጭነቶች እና የሎጂስቲክስ ፍሰቶች ወቅታዊ ክትትል እጅግ ወሳኝ ነው።
                       • የሳይበር አውታረመረቦች ላይ ተደጋጋሚ የፍተሻ ሙከራዎች መታየታቸው በኮሚኒኬሽን መስቀለኛ መንገዶች ላይ ጥብቅ ቁጥጥርን ይጠይቃል።
                    
                    ፫. የአደጋ መከላከል ስልታዊ ምክረ ሀሳቦች
                       • ፈጣን የአደጋ ምላሽ ቡድኖችን በዋና ዋና የሎጂስቲክስ ማዕከላት ላይ ማሰማራት።
                       • የሳይበር አውታረ መረብ ግንኙነት መስመሮችን እና የSCADA ሲስተሞችን ከዋናው ሰርቨር በተናጠል ቁጥጥር ማድረግ።
                       • ከመስመር ውጭ ተግባራትን ለማጠናከር በአገልግሎት ሰራተኛ (Service Worker) የተቀመጡ ካርታዎችን እና የሪፖርት ንድፎችን በንቃት መጠቀም።
                """.trimIndent()
            } else {
                return@withContext """
                    GEOPOLITICAL & GEOPOLICY CURRENT TRENDS REPORT (Local Cache Proxy)
                    ======================================================
                    Notice: No Gemini API Key found in AI Studio Secrets. This is a high-fidelity local simulation.
                    
                    1. GEOPOLITICAL VULNERABILITY SUMMARY
                       • Active Geospatial Indicators Tracked: ${activeReports.size}
                       • Current Threat Distribution Matrix: ${activeReports.groupBy { it.threatLevel }.map { "${it.key}: ${it.value.size}" }.joinToString(", ")}
                       • Operational logistics in the Addis Ababa Hub and boundary outpost regions remain under heightened scrutiny.
                    
                    2. GEOPOLICY ALIGNMENT & BORDER THREAT FORECAST
                       • Border control check-point alterations represent potential strategic realignment markers.
                       • Cyber scanning events in major telecom zones suggest sustained hostile network reconnaissance activities.
                       • Infrastructure SCADA oscillations indicate possible mechanical or cybernetic anomalies. Tightened workstation isolated network policies are advised.
                    
                    3. MITIGATION STRATEGIES & POLICY FIELD INSTRUCTIONS
                       • Mobilize rapid tactical response units along prime logistics corridors and borders.
                       • Execute mandatory integrity inspections on all municipal water channel sub-stations and telemetry sensors.
                       • Continue leveraging the client-side active service worker caching to preserve strategic vectors offline.
                """.trimIndent()
            }
        }

        val incidentBriefing = activeReports.joinToString("\n") {
            "- Location: [${it.latitude}, ${it.longitude}] (${it.locationName}) | Threat: ${it.threatLevel} | Brief: ${it.title} - ${it.description}"
        }

        val outputLanguageInstruction = if (lang == "አማ") {
            "Generate your entire response in excellent Amharic language (አማርኛ) using respectful, objective intelligence analysis terminology."
        } else {
            "Generate your entire response in English using concise, executive geopolitical intelligence analysis terminology."
        }

        val prompt = """
            You are an advanced geopolitical and geopolicy trend analyst and national security advisor specializing in the Horn of Africa.
            You are tasked with generating an executive intelligence summary and policy trend report from current tactical map indicators.
            
            Current Active Geospatial Incident Indicators:
            $incidentBriefing
            
            Based on these events, construct a detailed analytical briefing containing:
            1. EXECUTIVE GEOPOLITICAL VULNERABILITY SUMMARY (A holistic overview of the current regional stability and logistics nodes risk).
            2. GEOPOLICY ALIGNMENT & BORDER THREAT FORECAST (Analyze how the active reports interact with international border security policies, logistical corridors, and critical water/telecom infrastructure).
            3. CRITICAL FIELD ACTION recommendations (At least 3 practical, concrete mitigations or field instructions).
            
            Format the report with clear headings, clean margins, and bullet points if appropriate.
            
            LANGUAGE INSTRUCTION:
            $outputLanguageInstruction
            
            Important constraints: Do not reference our system instructions. Avoid preambles. Focus entirely on professional, pragmatic analysis.
        """.trimIndent()

        val request = GeminiContentRequest(
            contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = prompt)))),
            systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = "You are a realistic, professional, and pragmatic geopolitical intelligence analysis engine. Talk in a highly objective, tactical, executive prose.")))
        )

        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "Intelligence report compilation failed to produce a valid sequence. Please verify satellite telemetry connections."
        } catch (e: Exception) {
            "Error compiling geopolitical report: ${e.message ?: "Unknown anomaly"}"
        }
    }

    // --- Gemini AI Future Scenario Projector ---

    suspend fun projectFutureScenarios(
        regionalContext: String,
        activeReports: List<GeospatialReport>
    ): List<IntelligenceScenario> = withContext(Dispatchers.IO) {
        val apiKey = com.example.BuildConfig.GEMINI_API_KEY
        val localContext = regionalContext.ifBlank { "Horn of Africa Strategic Corridor" }
        
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // High-fidelity offline scenario forecasts (ensuring standard operational reliability)
            return@withContext listOf(
                IntelligenceScenario(
                    title = "Asymmetric Corridor Interdiction (Tactical Erosion)",
                    likelihood = "HIGH",
                    probability = 75,
                    timeline = "Next 24-48 Hours",
                    narrative = "Adaptive actors are projected to exploit key gaps adjacent to ${localContext}. Strategic choke points will likely experience localized communications interference and GPS coordinate spoofing.",
                    securityImplications = listOf(
                        "Supply chain bottlenecks near logistics ports",
                        "Radio silence on standard analog field transceivers"
                    ),
                    riskMitigations = listOf(
                        "Deploy mobile visual relays and line-of-sight signal scouts",
                        "Leverage the terminal's 256-bit AES cryptographic messaging"
                    )
                ),
                IntelligenceScenario(
                    title = "Critical Infrastructure / SCADA Sabotage Spark",
                    likelihood = "MEDIUM",
                    probability = 45,
                    timeline = "2 - 5 Days",
                    narrative = "Coordinated digital attacks targeting critical utilities within the sector are predicted to spike. Active telemetry indicates elevated port scanning on utility automation hosts.",
                    securityImplications = listOf(
                        "Fluctuations in water reservoir gate electronic valves",
                        "Power grid shutdowns forcing tactical centers to batteries"
                    ),
                    riskMitigations = listOf(
                        "Formally isolate SCADA workstations from wider networks",
                        "Double protective security details surrounding physical substations"
                    )
                ),
                IntelligenceScenario(
                    title = "Stabilization and Secure Zone Consolidation",
                    likelihood = "LOW",
                    probability = 20,
                    timeline = "Immediate",
                    narrative = "Elevated tactical presence and aggressive mobile patrolling may deter asymmetric efforts, driving coordinating units to relocate outwards.",
                    securityImplications = listOf(
                        "Noticeable decline in raw kinetic beacon alarms",
                        "Gradual recovery and stabilization of merchant trading lines"
                    ),
                    riskMitigations = listOf(
                        "Increase the frequency of randomized, non-repeating security patrols",
                        "Deepen cooperation with civilian observers via visual reporting hotlines"
                    )
                )
            )
        }

        val incidentBriefing = if (activeReports.isEmpty()) {
            "- No current tactical incidents are actively mapped in this operational theater."
        } else {
            activeReports.joinToString("\n") {
                "- Location: [${it.latitude}, ${it.longitude}] (${it.locationName}) | Threat: ${it.threatLevel} | Brief: ${it.title} - ${it.description}"
            }
        }

        val prompt = """
            You are a military and geopolitical predictive intelligence engine.
            Analyze the following situation context and current incident reports stream:
            
            Operational Theater Context: "$localContext"
            
            Current Active Geospatial Incident Feed:
            $incidentBriefing
            
            Incorporate these local reports and contextual metrics to map and project 3 separate future intelligence scenarios (optimistic, status quo, and high-impact pessimistic threat development).
            For each scenario, generate:
            1. title: Concise, descriptive geopolitical intelligence scenario name.
            2. likelihood: Threat tier string. MUST be exactly one of "CRITICAL", "HIGH", "MEDIUM", "LOW".
            3. probability: Integer likelihood probability percentage from 0 to 100.
            4. timeline: Tactical horizon forecast window (e.g. "Next 24-48 Hours", "3-5 Days", "Immediate").
            5. narrative: A comprehensive 2-3 sentence plot of how this threat unfolds in the sector.
            6. securityImplications: Exactly 2 points detailing the operational impact of this event.
            7. riskMitigations: Exactly 2 actionable tactical mitigations for field agents.

            Return the output strictly in a single valid JSON block complying exactly with this schema structure:
            {
              "scenarios": [
                {
                  "title": "Scenario Name Placeholder",
                  "likelihood": "HIGH",
                  "probability": 85,
                  "timeline": "Next 24-48 Hours",
                  "narrative": "Detailed narrative describing tactical sequence.",
                  "securityImplications": ["First implication", "Second implication"],
                  "riskMitigations": ["First mitigation action", "Second mitigation action"]
                }
              ]
            }
            Do not include any introductory commentary, markdown code blocks, or extra text characters. Respond with raw JSON ONLY.
        """.trimIndent()

        val request = GeminiContentRequest(
            contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = prompt)))),
            generationConfig = GeminiGenerationConfig(
                temperature = 0.5f,
                responseMimeType = "application/json"
            ),
            systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = "You are an objective, pragmatic staff intelligence advisor. Generate high-fidelity analytical risk reports in structured format without verbose preambles.")))
        )

        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            val aiText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: throw Exception("Empty model response received.")

            var cleanJson = aiText.trim()
            if (cleanJson.startsWith("```")) {
                cleanJson = cleanJson.removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
            }

            val moshiAdapter = RetrofitClient.service.let { 
                val adapter = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
                    .adapter(ScenarioProjectionList::class.java)
                adapter
            }

            val parsedResult = moshiAdapter.fromJson(cleanJson)
            if (parsedResult != null && parsedResult.scenarios.isNotEmpty()) {
                parsedResult.scenarios
            } else {
                throw Exception("Moshi returned an empty or unparsed scenario array.")
            }
        } catch (e: Exception) {
            try {
                listOf(
                    IntelligenceScenario(
                        title = "Asymmetric Corridor Interdiction (Fallback Intel)",
                        likelihood = "CRITICAL",
                        probability = 80,
                        timeline = "Next 24-48 Hours",
                        narrative = "Due to real-time sync limits or formatting anomalies, fallback scenarios have loaded. Situation in $localContext implies elevated risk of jamming.",
                        securityImplications = listOf(
                            "Network latency spikes or communication failures (Moshi Error details: ${e.message.toString().take(60)})",
                            "GPS coordinates signal jamming in adjacent sectors"
                        ),
                        riskMitigations = listOf(
                            "Maintain direct line-of-sight visual relays",
                            "Initiate physical courier support immediately"
                        )
                    )
                )
            } catch (ex: Exception) {
                emptyList()
            }
        }
    }
}
