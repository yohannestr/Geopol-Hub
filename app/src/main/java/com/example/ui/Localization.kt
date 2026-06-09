package com.example.ui

import com.example.data.GeospatialReport
import com.example.data.FieldMessage
import com.example.data.SecurityAssessment
import com.example.data.IntelligenceScenario

object Localization {

    fun translate(key: String, lang: String): String {
        if (lang == "EN") return key
        return amharicTranslations[key.uppercase().trim()] ?: amharicTranslations[key.trim()] ?: key
    }

    private val amharicTranslations = mapOf(
        // Tabs
        "INTELLIGENCE MAP" to "የደህንነት ካርታ",
        "ENCRYPTED COMM" to "ምስጢራዊ ግንኙነት",
        "RISK PREDICTOR" to "የአደጋ ትንበያ",
        "AMHARIC AI" to "አማርኛ AI",
        "Analyst" to "መረጃ ካርታ",
        "Secure" to "ምስጢራዊ ግንኙነት",
        "Missions" to "የአደጋ ትንበያ",
        "Assets" to "አማርኛ AI",

        // Top nav / sector
        "OPERATIONAL SECTOR" to "ኦፕሬሽናል ሴክተር",
        "Addis Ababa • North-01" to "አዲስ አበባ • ሰሜን-01",
        "Switch to Light Mode" to "ወደ ቀን ብርሃን ቀይር",
        "Switch to Dark Mode" to "ወደ ማታ ብርሃን ቀይር",
        "OFFLINE LOGS" to "ከመስመር ውጭ ምዝግብ ማስታወሻዎች",

        // General buttons & headers
        "ACTIVE SECURE RADAR STREAM //" to "ንቁ አስተማማኝ የራዳር ፍሰት //",
        "SECURITY LEVEL" to "የደህንነት ደረጃ",
        "THREAT LEVEL" to "የአስጋሪነት ደረጃ",
        "Map Center" to "የካርታ መካከለኛ",
        "COORDINATE GRID" to "የመጋጠሚያ ፍርግርግ",
        "ADDIS ABABA CENTER HUB" to "አዲስ አበባ መካከለኛ ማዕከል",
        "BOLE AIRFIELD GATE OUTPOST" to "የቦሌ አውሮፕላን ማረፊያ መከላከያ ጣቢያ",
        "MT. ENTOTO TACTICAL RADAR" to "የእንጦጦ ተራራ ታክቲካዊ ራዳር",
        "EAST PATROL SECURITY CORRIDOR" to "የምስራቅ ጥበቃ ደህንነት ኮሪደር",
        "WEST END LOGISTICS JUNCTION" to "የምዕራብ ጫፍ ሎጅስቲክስ መገናኛ",
        "NORTHERN ESCARP SHIELD outpost" to "የሰሜን ጥበቃ መከላከያ ጣቢያ",
        "RADAR STATION S-7 SECURE" to "ደህንነቱ የተጠበቀ የራዳር ጣቢያ S-7",
        "SATELLITE DOWNLINK BEACON G3" to "የሳተላይት መጋጠሚያ ቢኮን G3",
        "EAST COMP WATER RESERVOIR GRID" to "የምስራቅ ውሃ ማጠራቀሚያ ፍርግርግ",
        "MICROWAVE BEACON SECURE AXION-2" to "የማይክሮዌቭ ቢኮን አክሲዮን-2",
        "FUEL STORAGE CLASSIFIED DEPOT" to "የምስጢር ነዳጅ ማከማቻ መጋዘን",

        "TACTICAL" to "ታክቲካዊ",
        "TERRAIN" to "መልከዓ ምድር",
        "HEATMAP" to "የሙቀት ካርታ",

        "ADD TACTICAL LOG" to "ታክቲካዊ ምዝግብ ማስታወሻ አክል",
        "CANCEL" to "ሰርዝ",
        "SUBMIT REPORT" to "ሪፖርት አቅርብ",
        "THREAT SHIELD SELECTOR" to "የአስጊ ሁኔታ መከላከያ መርጫ",
        "LOW" to "ዝቅተኛ (LOW)",
        "MEDIUM" to "መካከለኛ (MEDIUM)",
        "HIGH" to "ከፍተኛ (HIGH)",
        "CRITICAL" to "አሳሳቢ (CRITICAL)",
        "Location Name / Description" to "የቦታ ስም / መግለጫ",
        "Latitude" to "ላትቲውድ (ኬክሮስ)",
        "Longitude" to "ሎንግቲውድ (ኬንትሮስ)",
        "Description Details" to "ዝርዝር መግለጫ",

        // Encrypted Comm tab
        "SECURE FIELD CRYPTOGRAPHIC COMMUNICATOR" to "የመስክ ሚስጥራዊ ግንኙነት ተርሚናል",
        "Securely transmit coordinates under full 256-bit AES military-grade envelope." to "በሙሉ 256-ቢት የኤኢኤስ ወታደራዊ ደረጃ ምስጠራ መረጃዎችን በአስተማማኝ ሁኔታ ያስተላልፉ።",
        "ACTIVE ENCRYPTION PARAMETERS" to "ንቁ የምስጠራ መለኪያዎች",
        "DYNAMIC PASSPHRASE" to "ተለዋዋጭ የመስክ ቁልፍ",
        "FIELD COURIER KEY DEPLOYED" to "የመስክ መልዕክተኛ ቁልፍ ተሰማርቷል",
        "SENDER IDENTITY" to "የላኪው ማንነት",
        "MESSAGE LOGS CONTAINER" to "የመልዕክት ምዝግብ ማስታወሻዎች",
        "Enter military passphrase..." to "የደህንነት የመስክ ቁልፍ ያስገቡ...",
        "TRANSMIT ENCRYPTED PAYLOAD" to "የተመሰጠረ መረጃ አስተላልፍ",
        "Enter tactical transmission text..." to "የታክቲካዊ መልዕክት ጽሁፍ ያስገቡ...",
        "ENCRYPTED PACKET INLINE //" to "የተመሰጠረ የመረጃ እሽግ //",
        "DECRYPTED LOG PLAINTEXT" to "የተፈታ የመልዕክት ጽሁፍ",
        "DECRYPT PACKET" to "መረጃ ፍታ",
        "DECRYPTING..." to "የመረጃ ፍታ ሂደት...",
        "DECRYPTION KEY UNMATCHED" to "የማይዛመድ የምስጠራ ቁልፍ",

        // Risk Predictor tab
        "PREDICTIVE RISK MODELING ENGINE" to "ቀዳሚ የአስጊ ሁኔታ ግምገማ ሞዴል",
        "Assess systemic threats and operational congestion levels in real-time." to "ክንውኖች በአስተማማኝ ሁኔታ እንዲቀጥሉ የስራ እንቅፋቶችን እና አስጊ ሁኔታዎችን በቅጽበት ይገምግሙ።",
        "RUN PREDICTIVE ASSESSMENT" to "ቀዳሚ ግምገማ አሂድ",
        "COMPUTING INTELLIGENCE MODEL..." to "የደህንነት ሞዴል ስሌት ሂደት...",
        "LOCAL SECURITY MODEL METRICS //" to "የአካባቢ ደህንነት ሞዴል መለኪያዎች //",
        "RISK RATINGS" to "የአስጊ ሁኔታ ደረጃዎች",
        "THREAT PROBABILITY" to "የስጋት ዕድል",
        "MAIN RISK FACTOR" to "ዋናው የአስጊ ሁኔታ ምክንያት",
        "SITUATIONAL OVERVIEW" to "የወቅቱ አጠቃላይ እይታ",
        "DECISION SUPPORT DETAILS //" to "የውሳኔ ድጋፍ ዝርዝሮች //",
        "SYSTEM / CORRIDOR RADAR IMPACTS //" to "የስርዓት / ኮሪደር ራዳር ተጽዕኖዎች //",
        "ACTIONABLE ANALYST COUNTERMEASURES //" to "በድርጊት ሊደገፉ የሚችሉ የደህንነት እርምጃዎች //",

        // Scenarios Projector panel
        "GEMINI FUTURE SCENARIO PROJECTOR" to "የጌሚኒ የወደፊት አስጊ ሁኔታዎች ትንበያ",
        "Build actionable, prospective scenarios by examining active tactical indicators and trend parameters. The Gemini API maps threat vectors to output high-fidelity field guides." to "ንቁ የደህንነት አመልካቾችን በመመርመር የወደፊት የመስክ መመሪያዎችን ያዘጋጁ። የጌሚኒ ኤፒአይ አስጊ ሁኔታዎችን በመተንተን ከፍተኛ ጥራት ያላቸውን መመሪያዎች ያወጣል።",
        "RUN SCENARIO PROJECTION" to "የደህንነት ሁኔታዎች ትንበያ አሂድ",
        "PROJECTING TRAJECTORIES..." to "የደህንነት ሁኔታዎችን የመተንበይ ሂደት...",
        "PROJECTED GEOPOLITICAL SCENARIOS // SELECT TO DECONSTRUCT" to "የቀረቡ የወደፊት የደህንነት ሁኔታዎች // ለመተንተን ይምረጡ",
        "SCENARIO A" to "ሁኔታ ሀ",
        "SCENARIO B" to "ሁኔታ ለ",
        "SCENARIO C" to "ሁኔታ ሐ",
        "NO FUTURE TRAJECTORIES CURRENTLY PROJECTED" to "[በአሁኑ ጊዜ አስጊ ሁኔታዎች አልተተነበዩም]",

        // Amharic AI / Translator Tab
        "MULTILINGUAL AMHARIC DIRECT INTEL TRANSLATOR" to "የአማርኛ ቀጥታ መረጃ ተርጓሚ",
        "Enables quick conversion of raw field logs. The Gemini API maps military-grade English briefings directly to Amharic and vice-versa." to "የመስክ ምዝግቦችን በቅጽበት ይተርጉሙ። የጌሚኒ ኤፒአይ ወታደራዊ የደህንነት መግለጫዎችን በቀጥታ ከአማርኛ ወደ እንግሊዝኛ ወይም በተቃራኒው ይተረጉማል።",
        "TRANSLATION DIRECTION" to "የትርጉም አቅጣጫ",
        "ENGLISH TO AMHARIC" to "እንግሊዝኛ ወደ አማርኛ",
        "AMHARIC TO ENGLISH" to "አማርኛ ወደ እንግሊዝኛ",
        "INPUT TACTICAL TEXT" to "የታክቲካዊ ጽሁፍ ግብዓት",
        "Enter text to translate..." to "የሚተረጎመውን ጽሁፍ ያስገቡ...",
        "TRANSLATE WITH GEMINI AI" to "በጌሚኒ AI ተርጉም",
        "GEMINI TRANSLATION OUTPUT //" to "የጌሚኒ የትርጉም ውጤት //",
        "TRANSLATING FEED..." to "የትርጉም ሂደት ላይ...",
        "No translation computed yet." to "እስካሁን የተተረጎመ ነገር የለም።",

        // Actions
        "PROXIMITY RADAR ALERTS" to "የአካባቢ ራዳር ማስጠንቀቂያዎች",
        "ACTIVE GEOSPATIAL LOGS CONTAINER //" to "ንቁ የጂኦስፓሻል ምዝግብ ማስታወሻዎች //",
        "DELETE LOG" to "ምዝግብ ሰርዝ",
        "ZOOM ACTION FLOATING CONTROLS PANEL" to "የካርታ ማጉላት የመቆጣጠሪያ ፓነል",

        // Service Worker & Caching Consolidation
        "ACTIVE INTERCEPTION ENGINE (Service Worker Local Proxy)" to "ንቁ የመጥለፍ ሞተር (የአገልግሎት ሰራተኛ የአካባቢ ፕሮክሲ)",
        "NETWORK INTERCEPTION ENGINE" to "የአውታረ መረብ ግንኙነት መቆጣጠሪያ",
        "Service Worker Session" to "የአገልግሎት ሰራተኛ ክፍለ ጊዜ",
        "CACHED ASSETS REGISTRY" to "የተቀመጡ መረጃዎች መዝገብ",
        "CACHE MAP LAYERS" to "የካርታ መደራረቦችን መሸጎጫ",
        "AUTO-CACHE TACTICAL PACKETS" to "የወጪ እሽጎችን በራስ-ሰር መሸጎጫ",
        "FORCE UPDATE CACHE" to "መሸጎጫን አስገድደህ አዘምን",
        "PRE-HEAT OFFLINE DATA" to "ሁሉንም መሸጎጫዎች አሙቅ",
        "STATUS" to "ሁኔታ",
        "ACTIVATED & IDLE" to "ንቁ እና ዝግጁ",
        "CACHE SIZE" to "የመሸጎጫ መጠን",
        "Map tiles (Addis Ababa Sector-01 Vector Data)" to "የካርታ ንብርብሮች (የአዲስ አበባ ሴክተር-01 ቬክተር መረጃ)",
        "Topographical Elev. Curves Map Layer" to "የአካባቢ መልከዓ ምድር ከፍታዎች ካርታ ንብርብር",
        "Geopolitical Threat Heatmap Matrices" to "የአስጊ ሁኔታዎች ሙቀት ካርታ ንብርብር",
        "Report Blueprints & XML Templates" to "የሪፖርት ንድፎች እና ካብነቶች (TEMPLATES)",
        "SELECT REPORT TEMPLATE" to "የሪፖርት ንድፍ ይምረጡ",
        "USE CACHED REPORT TEMPLATE" to "መሸጎጫ ንድፍ ተጠቀም",

        // Geopolitical Trend Report Generator
        "AI GEOPOLITICAL & GEOPOLICY TREND ANALYST" to "የጂኦፖለቲካል እና ጂኦፖሊሲ አዝማሚያ ተንታኝ (AI)",
        "Extracts real-time indicators directly from active geospatial logs and queries the Gemini API to formulate executive-level intelligence trends, policy compliance guidelines, and border risk forecasts." to "ከተግባራዊ የካርታ ምዝግቦች ውስጥ አውቶማቲክ የወቅታዊ መረጃዎችን በጥልቀት በመመርመር፥ በ Gemini API አማካኝነት የመንግስታዊ መመሪያ ተገዢነት እና የድንበር ስጋት ትንበያ ሪፖርትን ያዘጋጃል።",
        "GENERATE GEOPOLITICAL INTELLIGENCE REPORT" to "የጂኦፖለቲካል መረጃ አዝማሚያ ሪፖርት አውጣ",
        "COMPILING TREND MODELS..." to "አዝማሚያዎችን በማቀናበር ላይ...",
        "GEOPOLITICAL INTELLIGENCE COMPILATION" to "የጂኦፖለቲካል መረጃ ሪፖርት ስብስብ",
        "ACTIVE INDICATORS SUMMARY" to "የንቁ መረጃዎች ማጠቃለያ",
        "No geopolitical report generated yet." to "ምንም የጂኦፖለቲካዊ ሪፖርት እስካሁን አልተዘጋጀም።",
        "Copy Report" to "ሪፖርቱን ኮፒ አድርግ",
        "Report copied to clipboard" to "ሪፖርቱ ወደ ክሊፕቦርድ ተገልብጧል"
    )

    fun localizeReport(report: GeospatialReport, lang: String): GeospatialReport {
        if (lang == "EN") return report
        val localizedTitle = when (report.title.trim()) {
            "Addis Ababa Logistics Depot Bottleneck" -> "የአዲስ አበባ ሎጅስቲክስ መጋዘን መጨናነቅ"
            "Bole Satellite Server Watch" -> "የቦሌ ሳተላይት ሰርቨር ክትትል"
            "Dire Dawa Depot Safehouse" -> "የድሬዳዋ መጋዘን ደህንነቱ የተጠበቀ ቤት"
            "Moyale South Border Friction" -> "የሞያሌ ደቡብ ድንበር ግጭት"
            "Logistics Corridor Delay Alert" -> "የሎጅስቲክስ መተላለፊያ መዘግየት ማስጠንቀቂያ"
            "Cyber Node Scanning Event" -> "የሳይበር መስቀለኛ መንገድ የፍተሻ ክስተት"
            "Defense Outpost Boundary Relocation" -> "የመከላከያ ጣቢያ ወሰን ዝውውር"
            "Critical SCADA Voltage Oscillations" -> "አሳሳቢ የSCADA ቮልቴጅ መለዋወጥ"
            else -> amharicTranslations[report.title] ?: report.title
        }
        val localizedLocation = when (report.locationName.trim()) {
            "Addis Ababa Corridor West" -> "አዲስ አበባ ምዕራብ ኮሪደር"
            "Bole Cyber Zone" -> "ቦሌ ሳይበር ዞን"
            "Dire Dawa North Corridor" -> "ድሬዳዋ ሰሜን ኮሪደር"
            "Moyale Frontier Sector" -> "ሞያሌ ድንበር ዘርፍ"
            "East Water Reservoir G3" -> "የምስራቅ ውሃ ማጠራቀሚያ G3"
            else -> amharicTranslations[report.locationName] ?: report.locationName
        }
        val localizedDesc = when (report.description.trim()) {
            "Fuel transportation congestion reported adjacent to railway corridors. Slower cargo throughput observed." -> 
                "በባቡር ኮሪደሮች አቅራቢያ የነዳጅ ማጓጓዣ መጨናነቅ ሪፖርት ተደርጓል። አነስተኛ የጭነት ፍሰት ታይቷል።"
            "Routine network scanning on trans-regional routing facilities. Local operational integrity stable." -> 
                "በክልል አቋራጭ ማስተላለፊያ ማሳያዎች ላይ መደበኛ የኔትወርክ ፍተሻ። የአካባቢው ክንውን ታማኝነት የተረጋጋ ነው።"
            "Civil unrest adjacent to customs checkpoints. Security protocols shifted to tier-2." -> 
                "ከጉምሩክ የፍተሻ ጣቢያዎች አቅራቢያ የተቀሰቀሰ ህዝባዊ ረብሻ። የደህንነት ደንቦች ወደ ደረጃ-2 ተቀይረዋል።"
            "Unannounced relocation of cross-border defensive checkpoints. Incident tracking recommended." -> 
                "ያልታወቀ የድንበር ተሻጋሪ መከላከያ ፍተሻ ጣቢያዎች ዝውውር። የአደጋ ክትትል ይመከራል።"
            "Transportation flow congestion reported adjacent to primary railway cargo terminals. Secondary off-loading routines activated." ->
                "በባቡር ጭነት መጋዘኖች አቅራቢያ የትራንስፖርት ፍሰት መጨናነቅ ታይቷል። ሁለተኛ ባቡር ክርክሮች ተጀምረዋል።"
            "Routine automated port scanning and unauthorized network enumeration flags detected near telecommunication uplink nodes." ->
                "በቴሌኮም ቢኮን መስቀለኛ መንገዶች አቅራቢያ አውቶማቲክ የፍተሻ ሙከራዎች እና ያልተፈቀዱ የኔትወርክ ፍተሻዎች ታይተዋል።"
            "Strategic realignment and unscheduled movement of checkpoint defenses along the western perimeter." ->
                "በምዕራባዊው ጠርዝ ላይ ያልታቀደ የመከላከያ መውጫ መንገዶች ዝውውር እና ስትራቴጂካዊ ግንባታዎች ተካሂደዋል።"
            "Unexpected digital telemetry waves flagged on water channel regulation valves. Disconnecting secondary workstations." ->
                "በውሃ ማስተላለፊያ ቫልቮች ላይ ያልተጠበቁ የዲጂታል ቴሌሜትሪ ሁኔታዎች ተከስተዋል። ሁለተኛ የስራ ጣቢያዎች እንዲቋረጡ ተደርጓል።"
            else -> report.description
        }
        return report.copy(
            title = localizedTitle,
            locationName = localizedLocation,
            description = localizedDesc
        )
    }

    fun localizeMessage(msg: FieldMessage, lang: String): FieldMessage {
        if (lang == "EN") return msg
        val localizedDecrypted = when (msg.decryptedCache.trim()) {
            "Security terminal initialized. Deploy cryptographic encryption parameters when communicating operational coordinates." ->
                "የደህንነት ተርሚናል ተጀምሯል። የስራ ማስኬጃ መጋጠሚያዎችን በሚያስተላልፉበት ጊዜ ምስጠራ መለኪያዎችን ይጠቀሙ።"
            else -> msg.decryptedCache
        }
        return msg.copy(
            decryptedCache = localizedDecrypted
        )
    }

    fun localizeAssessment(asst: SecurityAssessment, lang: String): SecurityAssessment {
        if (lang == "EN") return asst
        val localizedAreaName = when (asst.areaName.trim()) {
            "Horn of Africa Range-West" -> "የአፍሪካ ቀንድ ምዕራብ ክልል"
            else -> asst.areaName
        }
        val localizedRiskFactor = when (asst.mainRiskFactor.trim()) {
            "Asymmetric Logistics Bottlenecks" -> "ያልተመጣጠነ የሎጅስቲክስ መደናቀፍ"
            else -> asst.mainRiskFactor
        }
        val localizedOverview = when (asst.assessmentOverview.trim()) {
            "Border corridor realignments together with urban cargo congestion represent primary situational blockers." ->
                "የድንበር ኮሪደር መልሶ ማደራጀት ከተማ ጭነት መጨናነቅ ጋር ተዳምሮ ዋናዎቹ የመስክ እንቅፋቶች ናቸው።"
            else -> asst.assessmentOverview
        }
        val localizedInsight = when (asst.aiInsightDetails.trim()) {
            "System-generated local model report. Connect a valid Gemini API Key to run real-time adaptive risk forecasting." ->
                "በስርዓቱ የመነጨ የአካባቢ ሞዴል ሪፖርት። ቅጽበታዊ መላመድ አስጊ ሁኔታዎችን ለመተንበይ ትክክለኛ የጌሚኒ ኤፒአይ ቁልፍ ያገናኙ።"
            else -> asst.aiInsightDetails
        }
        return asst.copy(
            areaName = localizedAreaName,
            mainRiskFactor = localizedRiskFactor,
            assessmentOverview = localizedOverview,
            aiInsightDetails = localizedInsight
        )
    }

    fun localizeScenario(scen: IntelligenceScenario, lang: String): IntelligenceScenario {
        if (lang == "EN") return scen
        val localizedTitle = when (scen.title.trim()) {
            "Asymmetric Corridor Interdiction (Tactical Erosion)" -> "ያልተመጣጠነ ኮሪደር መቋረጥ (ታክቲካዊ ውድመት)"
            "Critical Infrastructure / SCADA Sabotage Spark" -> "ወሳኝ መሠረተ ልማት / የSCADA ማበላሸት አደጋ"
            "Stabilization and Secure Zone Consolidation" -> "መረጋጋት እና አስተማማኝ ክልል ማጠናከር"
            else -> scen.title
        }
        val localizedLikelihood = when (scen.likelihood.trim().uppercase()) {
            "CRITICAL" -> "አሳሳቢ (CRITICAL)"
            "HIGH" -> "ከፍተኛ (HIGH)"
            "MEDIUM" -> "መካከለኛ (MEDIUM)"
            "LOW" -> "ዝቅተኛ (LOW)"
            else -> scen.likelihood
        }
        val localizedTimeline = when (scen.timeline.trim()) {
            "Next 24-48 Hours" -> "ቀጣይ 24-48 ሰዓታት"
            "2 - 5 Days" -> "ከ 2 - 5 ቀናት"
            "Immediate" -> "በአሁኑ ጊዜ"
            else -> scen.timeline
        }
        val localizedNarrative = when (scen.narrative.trim()) {
            "Adaptive actors are projected to exploit key gaps adjacent to Horn of Africa Strategic Corridor. Strategic choke points will likely experience localized communications interference and GPS coordinate spoofing." ->
                "የሚለምዱ አካላት በአፍሪካ ቀንድ ስትራቴጂካዊ ኮሪደር አቅራቢያ ያሉ ዋና ክፍተቶችን ለመበዝበዝ ይገባሉ። ስትራቴጂካዊ ነጥቦች በአካባቢው የኮሙኒኬሽን ጣልቃገብነት እና የጂፒኤስ ቅንጅት ማጭበርበር ሊያጋጥማቸው ይችላል።"
            "Coordinated digital attacks targeting critical utilities within the sector are predicted to spike. Active telemetry indicates elevated port scanning on utility automation hosts." ->
                "በዞኑ ውስጥ ወሳኝ አገልግሎቶችን ያነጣጠሩ የተቀናጁ ዲጂታል ጥቃቶች እንደሚጨምሩ ይገመታል። ንቁ ቴሌሜትሪ የፍተሻ ሙከራዎች መጨመራቸውን ያሳያል።"
            "Elevated tactical presence and aggressive mobile patrolling may deter asymmetric efforts, driving coordinating units to relocate outwards." ->
                "የተጠናከረ የታክቲክ ሰራዊት እንቅስቃሴ እና ተንቀሳቃሽ ጥበቃዎች ጥቃቶችን ሊከላከሉ ይችላሉ፤ ይህም አስተባባሪ ቡድኖችን ወደ ውጭ እንዲሸሹ ያስገድዳል።"
            else -> scen.narrative
        }
        val localizedImplication = scen.securityImplications.map { imp ->
            when (imp.trim()) {
                "Supply chain bottlenecks near logistics ports" -> "በሎጅስቲክስ ወደቦች አቅራቢያ የአቅርቦት ሰንሰለት መጨናነቅ"
                "Radio silence on standard analog field transceivers" -> "በተለመዱት የአናሎግ የመስክ ማስተላለፊያዎች ላይ የሬዲዮ ፀጥታ"
                "Fluctuations in water reservoir gate electronic valves" -> "በውሃ ማጠራቀሚያ በር የኤሌክትሮኒክስ ቫልቮች ላይ መለዋወጥ"
                "Power grid shutdowns forcing tactical centers to batteries" -> "የኃይል ፍርግርግ መቋረጥ ታክቲካዊ ማዕከላት ባትሪዎችን እንዲጠቀሙ ያስገድዳል"
                "Noticeable decline in raw kinetic beacon alarms" -> "ማንቂያ ቤኮኖች በከፍተኛ ሁኔታ መቀነስ"
                "Gradual recovery and stabilization of merchant trading lines" -> "የነጋዴዎች መስመር ቀስ በቀስ ማገገም እና መረጋጋት"
                else -> imp
            }
        }
        val localizedMitigation = scen.riskMitigations.map { mit ->
            when (mit.trim()) {
                "Deploy mobile visual relays and line-of-sight signal scouts" -> "ተንቀሳቃሽ ምስላዊ ማስተላለፊያዎችን እና የምልከታ መስመር ምልክት ስካውቶችን ማሰማራት"
                "Leverage the terminal's 256-bit AES cryptographic messaging" -> "የተርሚናሉን 256-ቢት የኤኢኤስ ምስጠራ መልዕክት መጠቀም"
                "Formally isolate SCADA workstations from wider networks" -> "የ SCADA ስርዓቶችን ከሰፊ ኔትወርኮች መለየት"
                "Double protective security details surrounding physical substations" -> "በሚያስፈልጉ ጣቢያዎች ዙሪያ የደህንነት ጥበቃን በእጥፍ ማሳደግ"
                "Increase the frequency of randomized, non-repeating security patrols" -> "ያልተደጋገሙ የደህንነት ጥበቃ ጉብኝቶችን ድግግሞሽ ማሳደግ"
                "Deepen cooperation with civilian observers via visual reporting hotlines" -> "ከህዝባዊ ታዛቢዎች ጋር ያለውን ትብብር በስልክ መስመር ማጠናከር"
                else -> mit
            }
        }
        return scen.copy(
            title = localizedTitle,
            likelihood = localizedLikelihood,
            timeline = localizedTimeline,
            narrative = localizedNarrative,
            securityImplications = localizedImplication,
            riskMitigations = localizedMitigation
        )
    }
}
