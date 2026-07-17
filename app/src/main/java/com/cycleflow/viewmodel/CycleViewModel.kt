package com.cycleflow.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.cycleflow.ai.CyclePredictor
import com.cycleflow.data.GamificationManager
import com.cycleflow.data.db.CycleDatabase
import com.cycleflow.data.model.*
import com.cycleflow.network.TokenManager
import com.cycleflow.ui.components.FeedbackType
import com.cycleflow.ui.screens.PinMode
import com.cycleflow.ai.CycleAssistant
import com.cycleflow.data.model.ChatMessage
import com.cycleflow.data.repository.CycleRepository
import com.cycleflow.data.repository.SyncRepository
import com.cycleflow.data.repository.SyncSummary
import com.cycleflow.notification.ReminderWorker
import com.cycleflow.util.DateUtils
import com.cycleflow.util.NetworkMonitor
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import kotlin.math.abs

class CycleViewModel(application: Application) : AndroidViewModel(application) {
    private val predictor = CyclePredictor()

    private val _prediction = MutableStateFlow<CyclePredictor.PredictionResult?>(null)
    val prediction: StateFlow<CyclePredictor.PredictionResult?> = _prediction.asStateFlow()

    private val _fertilityPrediction = MutableStateFlow<CyclePredictor.FertilityPrediction?>(null)
    val fertilityPrediction: StateFlow<CyclePredictor.FertilityPrediction?> = _fertilityPrediction.asStateFlow()

    private val _pregnancyProgress = MutableStateFlow<CyclePredictor.PregnancyProgress?>(null)
    val pregnancyProgress: StateFlow<CyclePredictor.PregnancyProgress?> = _pregnancyProgress.asStateFlow()

    private val _insights = MutableStateFlow<List<HealthInsight>>(emptyList())
    val insights: StateFlow<List<HealthInsight>> = _insights.asStateFlow()

    private val _selectedDate = MutableStateFlow(DateUtils.today())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val _showLogSheet = MutableStateFlow(false)
    val showLogSheet: StateFlow<Boolean> = _showLogSheet.asStateFlow()

    private val _currentMonth = MutableStateFlow(Calendar.getInstance().let {
        it.get(Calendar.YEAR) to it.get(Calendar.MONTH)
    })
    val currentMonth: StateFlow<Pair<Int, Int>> = _currentMonth.asStateFlow()

    val periodLogs: StateFlow<List<PeriodLog>> = MutableStateFlow(emptyList())
    val todayPeriodLog: StateFlow<PeriodLog?> = MutableStateFlow(null)
    val todaySymptomLogs: StateFlow<List<SymptomLog>> = MutableStateFlow(emptyList())
    val todayMoodLog: StateFlow<MoodLog?> = MutableStateFlow(null)
    val todayDailyLog: StateFlow<DailyLog?> = MutableStateFlow(null)

    val userProfile: StateFlow<UserProfile?> = MutableStateFlow(null)
    val cycleStats: StateFlow<CycleStats?> = MutableStateFlow(null)

    private val _periodLogsList = MutableStateFlow<List<PeriodLog>>(emptyList())
    val allPeriodLogs: StateFlow<List<PeriodLog>> = _periodLogsList.asStateFlow()

    private val _splashDone = MutableStateFlow(false)
    val splashDone: StateFlow<Boolean> = _splashDone.asStateFlow()

    // Gamification
    private val _gamification = MutableStateFlow<GamificationState?>(null)
    val gamification: StateFlow<GamificationState?> = _gamification.asStateFlow()
    private val _showAchievement = MutableStateFlow<Badge?>(null)
    val showAchievement: StateFlow<Badge?> = _showAchievement.asStateFlow()
    private val _showStreak = MutableStateFlow(0)
    val showStreak: StateFlow<Int> = _showStreak.asStateFlow()
    private val _showLevelUp = MutableStateFlow<LevelInfo?>(null)
    val showLevelUp: StateFlow<LevelInfo?> = _showLevelUp.asStateFlow()

    // Notifications
    private val _notifications = MutableStateFlow<List<AppNotification>>(emptyList())
    val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()
    private val _unreadCount = MutableStateFlow(0)
    val unreadCount: StateFlow<Int> = _unreadCount.asStateFlow()
    private val _showNotificationCenter = MutableStateFlow(false)
    val showNotificationCenter: StateFlow<Boolean> = _showNotificationCenter.asStateFlow()

    // Security
    private val _showPinSetup = MutableStateFlow<PinMode?>(null)
    val showPinSetup: StateFlow<PinMode?> = _showPinSetup.asStateFlow()
    private val _showSecurityModal = MutableStateFlow<Pair<String, String>?>(null)
    val showSecurityModal: StateFlow<Pair<String, String>?> = _showSecurityModal.asStateFlow()

    // Feedback modals
    private val _feedback = MutableStateFlow<Triple<String, String, FeedbackType>?>(null)
    val feedback: StateFlow<Triple<String, String, FeedbackType>?> = _feedback.asStateFlow()

    private val _showConfirmModal = MutableStateFlow<Pair<String, String>?>(null)

    // Auth state
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()
    private val _authLoading = MutableStateFlow(false)
    val authLoading: StateFlow<Boolean> = _authLoading.asStateFlow()
    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()
    private val _showOnboarding = MutableStateFlow(false)
    val showOnboarding: StateFlow<Boolean> = _showOnboarding.asStateFlow()

    // Sync state
    private val _isOnline = MutableStateFlow(false)
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()
    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()
    private val _pendingSyncCount = MutableStateFlow(0)
    val pendingSyncCount: StateFlow<Int> = _pendingSyncCount.asStateFlow()
    private val _lastSyncResult = MutableStateFlow<SyncSummary?>(null)
    val lastSyncResult: StateFlow<SyncSummary?> = _lastSyncResult.asStateFlow()
    private val _showSyncInfoModal = MutableStateFlow(false)
    val showSyncInfoModal: StateFlow<Boolean> = _showSyncInfoModal.asStateFlow()

    // AI Chat state
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()
    private val _isAiThinking = MutableStateFlow(false)
    val isAiThinking: StateFlow<Boolean> = _isAiThinking.asStateFlow()
    private var msgIdCounter = 0L
    private var _aiMessageCount = 0
    private val assistant = CycleAssistant(predictor)

    // Ad state
    private val _adNavigationCount = MutableStateFlow(0)
    private val _showInterstitialAd = MutableStateFlow(false)
    val showInterstitialAd: StateFlow<Boolean> = _showInterstitialAd.asStateFlow()
    private val _showRewardedPrompt = MutableStateFlow(false)
    val showRewardedPrompt: StateFlow<Boolean> = _showRewardedPrompt.asStateFlow()
    private val _showRewardedInterstitialPrompt = MutableStateFlow(false)
    val showRewardedInterstitialPrompt: StateFlow<Boolean> = _showRewardedInterstitialPrompt.asStateFlow()
    val showConfirmModal: StateFlow<Pair<String, String>?> = _showConfirmModal.asStateFlow()
    private var confirmAction: (() -> Unit)? = null

    private val tokenManager = TokenManager(application)
    private val syncRepo: SyncRepository
    private val networkMonitor = NetworkMonitor(application)

    init {
        val db = CycleDatabase.getDatabase(application)
        val localRepo = CycleRepository(
            db.periodLogDao(),
            db.symptomLogDao(),
            db.moodLogDao(),
            db.dailyLogDao(),
            db.userProfileDao(),
            db.gamificationDao(),
            db.appNotificationDao(),
            db.pendingSyncDao()
        )
        syncRepo = SyncRepository(localRepo, null)

        viewModelScope.launch {
            val token = tokenManager.getTokenSync()
            if (token != null) {
                syncRepo.initializeApi(token)
                _isLoggedIn.value = true
            }
            loadData()
            initializeProfile()
            initializeGamification()
            if (_isLoggedIn.value) checkOnboardingAfterAuth()
        }

        observeConnectivity()
        observePendingSyncs()
    }

    private fun observeConnectivity() {
        viewModelScope.launch {
            networkMonitor.isOnline.collect { online ->
                val wasOffline = !_isOnline.value && online
                _isOnline.value = online
                if (wasOffline && _isLoggedIn.value) {
                    triggerSync()
                }
            }
        }
    }

    private fun observePendingSyncs() {
        viewModelScope.launch {
            syncRepo.pendingSyncCount.collect { count ->
                _pendingSyncCount.value = count
            }
        }
    }

    fun triggerSync() {
        viewModelScope.launch {
            if (_isSyncing.value || !_isOnline.value) return@launch
            _isSyncing.value = true
            val result = syncRepo.processPendingSyncs()
            _lastSyncResult.value = result
            _isSyncing.value = false
            if (result.synced > 0) {
                val msg = if (result.failed > 0) "Synced ${result.synced} items (${result.failed} failed)"
                         else "All data synced! ($result.synced items)"
                _feedback.value = Triple("Sync Complete", msg, FeedbackType.SUCCESS)
            }
        }
    }

    fun showSyncInfo() { _showSyncInfoModal.value = true }
    fun dismissSyncInfo() { _showSyncInfoModal.value = false }

    // ===== AI CHAT =====

    fun sendAiMessage(text: String) {
        val userMsg = ChatMessage(++msgIdCounter, text, true)
        _chatMessages.value = _chatMessages.value + userMsg

        _aiMessageCount++
        if (_aiMessageCount >= 8) {
            _aiMessageCount = 0
            _showInterstitialAd.value = true
        }

        viewModelScope.launch {
            _isAiThinking.value = true
            val profile = syncRepo.getUserProfileSync()
            val periodLogs = syncRepo.getAllPeriodLogsSync()
            val symptomLogs = syncRepo.getSymptomLogsBetween("1900-01-01", "2100-01-01")
            val moodLogs = syncRepo.getMoodLogsBetween("1900-01-01", "2100-01-01")

            val response = assistant.generateResponse(
                query = text,
                profile = profile,
                periodLogs = periodLogs,
                symptomLogs = symptomLogs,
                moodLogs = moodLogs,
                prediction = _prediction.value,
                fertilityPrediction = _fertilityPrediction.value
            )
            _isAiThinking.value = false
            val aiMsg = ChatMessage(++msgIdCounter, response, false)
            _chatMessages.value = _chatMessages.value + aiMsg
        }
    }

    fun clearChat() {
        _chatMessages.value = emptyList()
        msgIdCounter = 0
    }

    fun showAiRewardedAd() {
        _showRewardedPrompt.value = true
    }

    private suspend fun initializeProfile() {
        val profile = syncRepo.getUserProfileSync()
        if (profile == null) {
            val defaultProfile = UserProfile(
                cycleLength = 28,
                periodLength = 5,
                lutealPhaseLength = 14,
                lastPeriodDate = "",
                appMode = AppMode.TRACKING
            )
            syncRepo.insertOrUpdateProfile(defaultProfile)
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            syncRepo.allPeriodLogs.collect { logs ->
                _periodLogsList.value = logs
                val today = DateUtils.today()
                todayPeriodLog.tryEmit(logs.find { it.date == today })
                updatePredictions()
                updateStats()
            }
        }

        viewModelScope.launch {
            syncRepo.allSymptomLogs.collect { logs ->
                val today = DateUtils.today()
                todaySymptomLogs.tryEmit(logs.filter { it.date == today })
            }
        }

        viewModelScope.launch {
            syncRepo.allMoodLogs.collect { logs ->
                val today = DateUtils.today()
                todayMoodLog.tryEmit(logs.find { it.date == today })
            }
        }

        viewModelScope.launch {
            syncRepo.allDailyLogs.collect { logs ->
                val today = DateUtils.today()
                todayDailyLog.tryEmit(logs.find { it.date == today })
            }
        }

        viewModelScope.launch {
            syncRepo.userProfile.collect { profile ->
                userProfile.tryEmit(profile)
                if (profile != null) updatePredictions()
            }
        }

        viewModelScope.launch {
            syncRepo.gamificationState.collect { state ->
                _gamification.value = state
            }
        }

        viewModelScope.launch {
            syncRepo.allNotifications.collect { notifs ->
                _notifications.value = notifs
                _unreadCount.value = notifs.count { !it.isRead }
            }
        }
    }

    private fun initializeGamification() {
        viewModelScope.launch {
            val existing = syncRepo.getGamificationSync()
            if (existing == null) {
                syncRepo.saveGamification(GamificationState())
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            val result = syncRepo.login(email, password)
            result.fold(
                onSuccess = { response ->
                    tokenManager.saveToken(response.token, response.user.email, response.user.id)
                    syncRepo.initializeApi(response.token)
                    _isLoggedIn.value = true
                    checkOnboardingAfterAuth()
                },
                onFailure = { e -> _authError.value = e.message ?: "Login failed" }
            )
            _authLoading.value = false
        }
    }

    fun register(email: String, password: String) {
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            val result = syncRepo.register(email, password)
            result.fold(
                onSuccess = { response ->
                    tokenManager.saveToken(response.token, response.user.email, response.user.id)
                    syncRepo.initializeApi(response.token)
                    _isLoggedIn.value = true
                    checkOnboardingAfterAuth()
                },
                onFailure = { e -> _authError.value = e.message ?: "Registration failed" }
            )
            _authLoading.value = false
        }
    }

    private suspend fun checkOnboardingAfterAuth() {
        val existing = syncRepo.getUserProfileSync()
        if (existing == null || !existing.onboardingComplete) {
            if (existing == null) {
                syncRepo.insertOrUpdateProfile(UserProfile(
                    cycleLength = 28, periodLength = 5, lutealPhaseLength = 14,
                    lastPeriodDate = "", appMode = AppMode.TRACKING, onboardingComplete = false
                ))
            }
            _showOnboarding.value = true
        } else {
            _showOnboarding.value = false
        }
    }

    fun logout() {
        viewModelScope.launch {
            tokenManager.clear()
            syncRepo.initializeApi(null)
            _isLoggedIn.value = false
        }
    }

    fun clearAuthError() {
        _authError.value = null
    }

    private suspend fun updatePredictions() {
        val profile = syncRepo.getUserProfileSync() ?: return

        val logs = syncRepo.getAllPeriodLogsSync()
        val historicalDates = logs.map { it.date }.sorted()

        val lastPeriodDate = if (historicalDates.isNotEmpty()) historicalDates.last()
        else profile.lastPeriodDate

        if (lastPeriodDate.isNotEmpty()) {
            val symptomDates = logs.associate { log ->
                log.date to syncRepo.getSymptomLogsByDate(log.date).map { it.type }
            }

            val result = predictor.predict(
                lastPeriodDate = lastPeriodDate,
                cycleLength = profile.cycleLength,
                periodLength = profile.periodLength,
                lutealPhaseLength = profile.lutealPhaseLength,
                historicalPeriods = historicalDates,
                symptoms = symptomDates
            )

            _prediction.value = result

            if (result != null) {
                val fertPred = predictor.predictFertility(
                    lastPeriodDate = lastPeriodDate,
                    cycleLength = profile.cycleLength,
                    lutealPhaseLength = profile.lutealPhaseLength,
                    age = calculateAge(profile.dateOfBirth)
                )
                _fertilityPrediction.value = fertPred

                if (profile.appMode == AppMode.PREGNANCY && profile.pregnancyDueDate.isNotEmpty()) {
                    _pregnancyProgress.value = predictor.calculatePregnancyProgress(profile.pregnancyDueDate)
                }

                generateInsights(profile, lastPeriodDate)
            }
        }
    }

    private suspend fun generateInsights(profile: UserProfile, lastPeriodDate: String) {
        val insights = mutableListOf<HealthInsight>()

        val logs = syncRepo.getAllPeriodLogsSync()
        val dates = logs.map { it.date }.sorted()

        if (dates.size >= 2) {
            val cycleLengths = mutableListOf<Int>()
            for (i in 1 until dates.size) {
                val gap = DateUtils.daysBetween(dates[i - 1], dates[i])
                if (gap in 20..45) cycleLengths.add(gap)
            }
            insights.addAll(predictor.detectIrregularities(cycleLengths))
        }

        val symptomMap = mutableMapOf<String, List<SymptomType>>()
        val symptomLogs = syncRepo.getSymptomLogsBetween(
            DateUtils.addDays(DateUtils.today(), -90), DateUtils.today()
        )
        symptomLogs.forEach { log ->
            symptomMap[log.date] = (symptomMap[log.date] ?: emptyList()) + log.type
        }

        val currentPhase = _prediction.value?.currentPhase ?: CyclePhase.FOLLICULAR
        insights.addAll(predictor.analyzeSymptoms(symptomMap, currentPhase))

        val moodMap = mutableMapOf<String, MoodType>()
        val moodLogs = syncRepo.getMoodLogsBetween(
            DateUtils.addDays(DateUtils.today(), -90), DateUtils.today()
        )
        moodLogs.forEach { log ->
            if (log.mood != null) moodMap[log.date] = log.mood
        }
        insights.addAll(predictor.analyzeMoodTrends(moodMap, currentPhase))

        if (insights.isEmpty()) {
            insights.add(
                HealthInsight(
                    title = "Welcome to Cycle Flow!",
                    description = "Start tracking your cycle to receive personalized health insights.",
                    type = InsightType.HEALTH_TIP,
                    priority = InsightPriority.LOW
                )
            )
        }

        _insights.value = insights
    }

    private suspend fun updateStats() {
        val logs = syncRepo.getAllPeriodLogsSync()
        val sortedDates = logs.map { it.date }.sorted()

        if (sortedDates.size < 2) {
            cycleStats.value = null
            return
        }

        val cycleLengths = mutableListOf<Int>()
        for (i in 1 until sortedDates.size) {
            val gap = DateUtils.daysBetween(sortedDates[i - 1], sortedDates[i])
            if (gap in 20..45) cycleLengths.add(gap)
        }

        val periodLengths = mutableListOf<Int>()
        var currentPeriodStart = sortedDates.first()
        var currentPeriodCount = 1

        for (i in 1 until sortedDates.size) {
            val gap = DateUtils.daysBetween(sortedDates[i - 1], sortedDates[i])
            if (gap <= 1) {
                currentPeriodCount++
            } else {
                periodLengths.add(currentPeriodCount)
                currentPeriodStart = sortedDates[i]
                currentPeriodCount = 1
            }
        }
        periodLengths.add(currentPeriodCount)

        val stats = CycleStats(
            averageCycleLength = if (cycleLengths.isNotEmpty()) cycleLengths.average().toFloat() else 0f,
            averagePeriodLength = if (periodLengths.isNotEmpty()) periodLengths.average().toFloat() else 0f,
            shortestCycle = if (cycleLengths.isNotEmpty()) cycleLengths.min() else 0,
            longestCycle = if (cycleLengths.isNotEmpty()) cycleLengths.max() else 0,
            totalCyclesTracked = cycleLengths.size,
            averageCycleVariation = if (cycleLengths.isNotEmpty()) {
                val avg = cycleLengths.average()
                cycleLengths.map { kotlin.math.abs(it - avg) }.average().toFloat()
            } else 0f
        )

        cycleStats.value = stats
    }

    fun selectDate(date: String) {
        _selectedDate.value = date
    }

    fun setCurrentMonth(year: Int, month: Int) {
        _currentMonth.value = year to month
    }

    fun showLogSheet() {
        _showLogSheet.value = true
    }

    fun hideLogSheet() {
        _showLogSheet.value = false
    }

    fun logPeriod(date: String, flowLevel: FlowLevel, notes: String = "") {
        viewModelScope.launch {
            syncRepo.insertPeriodLog(
                PeriodLog(
                    date = date,
                    flowLevel = flowLevel,
                    notes = notes
                )
            )
            updateProfileLastPeriod(date)
            _showLogSheet.value = false
        }
    }

    fun logSymptom(date: String, type: SymptomType, severity: Int) {
        viewModelScope.launch {
            syncRepo.insertSymptomLog(
                SymptomLog(
                    date = date,
                    type = type,
                    severity = severity
                )
            )
        }
    }

    fun logMood(date: String, mood: MoodType) {
        viewModelScope.launch {
            syncRepo.insertMoodLog(
                MoodLog(
                    date = date,
                    mood = mood
                )
            )
        }
    }

    fun logDaily(
        date: String,
        weight: Float?,
        temperature: Float?,
        sleep: Float?,
        intercourse: Boolean,
        notes: String
    ) {
        viewModelScope.launch {
            syncRepo.insertDailyLog(
                DailyLog(
                    date = date,
                    weight = weight,
                    temperature = temperature,
                    sleepHours = sleep,
                    intercourseLogged = intercourse,
                    notes = notes
                )
            )
        }
    }

    fun deletePeriod(date: String) {
        viewModelScope.launch {
            syncRepo.deletePeriodLogByDate(date)
        }
    }

    private suspend fun updateProfileLastPeriod(date: String) {
        val profile = syncRepo.getUserProfileSync() ?: return
        if (date > profile.lastPeriodDate) {
            syncRepo.insertOrUpdateProfile(profile.copy(lastPeriodDate = date))
        }
    }

    fun updateProfile(profile: UserProfile) {
        viewModelScope.launch {
            syncRepo.insertOrUpdateProfile(profile)
        }
    }

    fun setAppMode(mode: AppMode) {
        viewModelScope.launch {
            val profile = syncRepo.getUserProfileSync() ?: return@launch
            syncRepo.insertOrUpdateProfile(profile.copy(appMode = mode))
        }
    }

    fun setPregnancyDates(dueDate: String, startDate: String) {
        viewModelScope.launch {
            val profile = syncRepo.getUserProfileSync() ?: return@launch
            syncRepo.insertOrUpdateProfile(
                profile.copy(
                    appMode = AppMode.PREGNANCY,
                    pregnancyDueDate = dueDate,
                    pregnancyStartDate = startDate
                )
            )
        }
    }

    fun updateCycleSettings(cycleLength: Int, periodLength: Int, lutealPhase: Int) {
        viewModelScope.launch {
            val profile = syncRepo.getUserProfileSync() ?: return@launch
            syncRepo.insertOrUpdateProfile(
                profile.copy(
                    cycleLength = cycleLength,
                    periodLength = periodLength,
                    lutealPhaseLength = lutealPhase
                )
            )
        }
    }

    fun completeSplash() {
        _splashDone.value = true
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            val profile = syncRepo.getUserProfileSync()
            if (profile != null) {
                syncRepo.insertOrUpdateProfile(profile.copy(onboardingComplete = true))
            }
            _showOnboarding.value = false
        }
    }

    // ===== GAMIFICATION =====

    fun awardPoints(action: String) {
        viewModelScope.launch {
            val state = syncRepo.getGamificationSync() ?: return@launch
            val points = GamificationManager.getPointsFor(action)
            val newTotal = state.totalPoints + points
            val newLevel = GamificationManager.getLevelForPoints(newTotal)
            val newLogsCount = state.totalLogsCount + 1
            val currentLevel = state.level

            val updatedState = state.copy(
                totalPoints = newTotal,
                totalLogsCount = newLogsCount,
                level = newLevel.level
            )

            syncRepo.saveGamification(updatedState)

            if (newLevel.level > currentLevel) {
                _showLevelUp.value = newLevel
                syncRepo.insertNotification(AppNotification(
                    title = "Level Up! Level $newLevel",
                    message = "You're now ${newLevel.title}! Keep tracking!",
                    type = NotificationType.LEVEL_UP
                ))
            }

            val earnedBadges = GamificationManager.parseBadges(state.earnedBadges)
            val newBadges = GamificationManager.checkNewBadges(
                earnedBadges, updatedState, DateUtils.today(),
                GamificationManager.identifyLogHour()
            )

            if (newBadges.isNotEmpty()) {
                val allEarned = earnedBadges + newBadges.map { it.id }
                syncRepo.updateGamificationBadges(GamificationManager.serializeBadges(allEarned))
                newBadges.forEach { badge ->
                    _showAchievement.value = badge
                    syncRepo.insertNotification(AppNotification(
                        title = "Achievement: ${badge.name}",
                        message = badge.description,
                        type = NotificationType.BADGE
                    ))
                }
            }
        }
    }

    fun updateStreak() {
        viewModelScope.launch {
            val state = syncRepo.getGamificationSync() ?: return@launch
            val today = DateUtils.today()
            val (newStreak, longest) = GamificationManager.calculateStreak(
                state.currentStreak, state.lastLogDate, today
            )

            if (newStreak > state.currentStreak && newStreak > 1) {
                _showStreak.value = newStreak

                syncRepo.insertNotification(AppNotification(
                    title = "$newStreak-Day Streak!",
                    message = "You're on fire! Keep logging daily!",
                    type = NotificationType.STREAK
                ))
            }

            if (newStreak == 7) awardPoints("perfect_week_bonus")

            syncRepo.updateGamificationStreak(newStreak, longest, today)
        }
    }

    fun dismissAchievement() { _showAchievement.value = null }
    fun dismissStreak() { _showStreak.value = 0 }
    fun dismissLevelUp() { _showLevelUp.value = null }

    fun trackToolUse() {
        viewModelScope.launch {
            val state = syncRepo.getGamificationSync() ?: return@launch
            syncRepo.saveGamification(state.copy(toolsUsedCount = state.toolsUsedCount + 1))
            awardPoints("tool_use")
        }
    }

    fun trackCycle() {
        viewModelScope.launch {
            val state = syncRepo.getGamificationSync() ?: return@launch
            syncRepo.saveGamification(state.copy(cyclesTracked = state.cyclesTracked + 1))
        }
    }

    // ===== NOTIFICATIONS =====

    fun showNotificationCenter() { _showNotificationCenter.value = true }
    fun hideNotificationCenter() { _showNotificationCenter.value = false }

    fun markNotifRead(id: Long) {
        viewModelScope.launch { syncRepo.markNotificationRead(id) }
    }

    fun markAllNotifsRead() {
        viewModelScope.launch { syncRepo.markAllNotificationsRead() }
    }

    // ===== SECURITY / PIN =====

    fun showPinSetup(mode: PinMode) { _showPinSetup.value = mode }

    fun hidePinSetup() { _showPinSetup.value = null }

    fun setPin(newPin: String) {
        viewModelScope.launch {
            val profile = syncRepo.getUserProfileSync() ?: return@launch
            syncRepo.insertOrUpdateProfile(profile.copy(pinHash = newPin.hashCode().toString(), pinEnabled = true))
            _showPinSetup.value = null
            showFeedback("PIN Set", "Your data is now protected with PIN security.", FeedbackType.SUCCESS)
        }
    }

    fun verifyPin(enteredPin: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val profile = syncRepo.getUserProfileSync() ?: return@launch
            if (enteredPin.hashCode().toString() == profile.pinHash) {
                onSuccess()
                _showPinSetup.value = null
            } else {
                val attempts = profile.pinAttempts + 1
                val locked = if (attempts >= 5) System.currentTimeMillis() + 30000 else 0L
                syncRepo.insertOrUpdateProfile(profile.copy(pinAttempts = if (locked > 0) 0 else attempts, pinLockedUntil = locked))
                if (locked > 0) {
                    showSecurityModal("Too Many Attempts", "PIN has been locked for 30 seconds for security.")
                } else {
                    _feedback.value = Triple("Wrong PIN", "${5 - attempts} attempts remaining", FeedbackType.ERROR)
                }
            }
        }
    }

    fun disablePin() {
        viewModelScope.launch {
            val profile = syncRepo.getUserProfileSync() ?: return@launch
            syncRepo.insertOrUpdateProfile(
                profile.copy(pinEnabled = false, pinHash = "", pinAttempts = 0)
            )
            _showPinSetup.value = null
            showFeedback("PIN Disabled", "Your app is no longer protected by PIN.", FeedbackType.INFO)
        }
    }

    fun changePin(newPin: String) {
        setPin(newPin)
    }

    fun resetPin() {
        viewModelScope.launch {
            val profile = syncRepo.getUserProfileSync() ?: return@launch
            syncRepo.insertOrUpdateProfile(profile.copy(pinHash = "", pinEnabled = false, pinAttempts = 0))
            showFeedback("PIN Reset", "Your PIN has been reset. Set a new one in Settings.", FeedbackType.INFO)
            _showPinSetup.value = PinMode.SET
        }
    }

    fun toggleSound(enabled: Boolean) {
        viewModelScope.launch {
            val profile = syncRepo.getUserProfileSync() ?: return@launch
            syncRepo.insertOrUpdateProfile(profile.copy(soundEnabled = enabled))
        }
    }

    // ===== ADS =====

    fun onNavigated() {
        _adNavigationCount.value++
        if (_adNavigationCount.value >= 3) {
            _adNavigationCount.value = 0
            _showInterstitialAd.value = true
        }
    }

    fun dismissInterstitial() { _showInterstitialAd.value = false }

    fun showRewardedBonusPrompt() {
        _showRewardedPrompt.value = true
    }

    fun dismissRewardedPrompt() { _showRewardedPrompt.value = false }

    fun onRewardedEarned(amount: Int) {
        viewModelScope.launch {
            _gamification.value?.let { g ->
                val bonus = maxOf(amount, 25)
                val newPoints = g.totalPoints + bonus
                val newLevel = GamificationManager.getLevel(newPoints)
                syncRepo.updateGamificationPoints(newPoints, newLevel.level)
                _gamification.value = g.copy(totalPoints = newPoints, level = newLevel.level)
                showFeedback("+$bonus Bonus Points!", "Thanks for watching!", FeedbackType.SUCCESS)
            }
        }
    }

    fun showRewardedInterstitialPrompt() { _showRewardedInterstitialPrompt.value = true }
    fun dismissRewardedInterstitialPrompt() { _showRewardedInterstitialPrompt.value = false }

    fun onRewardedInterstitialEarned(amount: Int) {
        viewModelScope.launch {
            _gamification.value?.let { g ->
                val bonus = maxOf(amount, 50)
                val newPoints = g.totalPoints + bonus
                val newLevel = GamificationManager.getLevel(newPoints)
                syncRepo.updateGamificationPoints(newPoints, newLevel.level)
                _gamification.value = g.copy(totalPoints = newPoints, level = newLevel.level)
                showFeedback("+$bonus Premium Bonus!", "You earned extra points!", FeedbackType.SUCCESS)
            }
        }
    }

    fun onLogAction() {
        _adNavigationCount.value++
        if (_adNavigationCount.value >= 2) {
            _adNavigationCount.value = 0
            _showInterstitialAd.value = true
        }
    }

    // ===== MODALS =====

    fun showFeedback(title: String, message: String, type: FeedbackType) {
        _feedback.value = Triple(title, message, type)
    }

    fun dismissFeedback() { _feedback.value = null }

    fun showConfirm(title: String, message: String, action: () -> Unit) {
        _showConfirmModal.value = Pair(title, message)
        confirmAction = action
    }

    fun confirmAction() {
        confirmAction?.invoke()
        _showConfirmModal.value = null
        confirmAction = null
    }

    fun dismissConfirm() {
        _showConfirmModal.value = null
        confirmAction = null
    }

    fun showSecurityModal(title: String, message: String) {
        _showSecurityModal.value = Pair(title, message)
    }

    fun dismissSecurityModal() { _showSecurityModal.value = null }

    // ===== GAMIFIED LOGGING =====

    fun logPeriodWithGamification(date: String, flowLevel: FlowLevel, notes: String) {
        viewModelScope.launch {
            syncRepo.insertPeriodLog(PeriodLog(date = date, flowLevel = flowLevel, notes = notes))
            updateProfileLastPeriod(date)
            _showLogSheet.value = false
            awardPoints("period_log")
            updateStreak()
            onLogAction()
        }
    }

    fun logSymptomWithGamification(date: String, type: SymptomType, severity: Int) {
        viewModelScope.launch {
            syncRepo.insertSymptomLog(SymptomLog(date = date, type = type, severity = severity))
            awardPoints("symptom_log")
            updateStreak()
            onLogAction()
        }
    }

    fun logMoodWithGamification(date: String, mood: MoodType) {
        viewModelScope.launch {
            syncRepo.insertMoodLog(MoodLog(date = date, mood = mood))
            awardPoints("mood_log")
            updateStreak()
            onLogAction()
        }
    }

    fun logDailyWithGamification(date: String, weight: Float?, temperature: Float?,
                                  sleep: Float?, intercourse: Boolean, notes: String) {
        viewModelScope.launch {
            syncRepo.insertDailyLog(DailyLog(date = date, weight = weight, temperature = temperature,
                sleepHours = sleep, intercourseLogged = intercourse, notes = notes))
            awardPoints("daily_log")
            updateStreak()
            onLogAction()
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            syncRepo.deleteAllData()
            val profile = syncRepo.getUserProfileSync()
            if (profile != null) {
                syncRepo.insertOrUpdateProfile(
                    profile.copy(lastPeriodDate = "", pinEnabled = false, pinHash = "")
                )
            }
            initializeGamification()
        }
    }

    private fun calculateAge(dob: String): Int {
        if (dob.isEmpty()) return 25
        return try {
            val birthDate = DateUtils.parseDate(dob) ?: return 25
            val cal = Calendar.getInstance()
            val today = Calendar.getInstance()
            cal.time = birthDate
            var age = today.get(Calendar.YEAR) - cal.get(Calendar.YEAR)
            if (today.get(Calendar.DAY_OF_YEAR) < cal.get(Calendar.DAY_OF_YEAR)) age--
            age
        } catch (e: Exception) { 25 }
    }

    fun hasPeriodOnDate(date: String): Boolean {
        return _periodLogsList.value.any { it.date == date }
    }

    fun getFlowLevelForDate(date: String): FlowLevel? {
        return _periodLogsList.value.find { it.date == date }?.flowLevel
    }
}
