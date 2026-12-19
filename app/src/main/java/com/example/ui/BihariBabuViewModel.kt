package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AiRepository
import com.example.data.AppDestination
import com.example.data.BihariDialect
import com.example.data.BihariKnowledgeCatalog
import com.example.data.ChatMessage
import com.example.data.KnowledgeCategory
import com.example.data.KnowledgeTopic
import com.example.data.PreferencesRepository
import com.example.data.ScriptStyle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class BihariBabuUiState(
    val activeDestination: AppDestination = AppDestination.CHAT,
    val searchQuery: String = "",
    val selectedCategory: KnowledgeCategory = KnowledgeCategory.ALL,
    val dialect: BihariDialect = BihariDialect.BHOJPURI,
    val scriptStyle: ScriptStyle = ScriptStyle.HINGLISH,
    val autoSpeak: Boolean = false,
    val messages: List<ChatMessage> = emptyList(),
    val isGenerating: Boolean = false,
    val streamingText: String = "",
    val speakingMessageId: String? = null,
    val errorMessage: String? = null,
    val isLiveAiEnabled: Boolean = false
) {
    val filteredTopics: List<KnowledgeTopic>
        get() = BihariKnowledgeCatalog.topics.filter { topic ->
            val categoryMatch = selectedCategory == KnowledgeCategory.ALL || topic.category == selectedCategory
            val queryMatch = searchQuery.isBlank() ||
                topic.title.contains(searchQuery, ignoreCase = true) ||
                topic.subtitle.contains(searchQuery, ignoreCase = true) ||
                topic.promptQuestion.contains(searchQuery, ignoreCase = true)
            categoryMatch && queryMatch
        }

    val filteredMessages: List<ChatMessage>
        get() = if (searchQuery.isBlank()) {
            messages
        } else {
            messages.filter { it.text.contains(searchQuery, ignoreCase = true) }
        }
}

class BihariBabuViewModel(
    private val aiRepository: AiRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        BihariBabuUiState(
            isLiveAiEnabled = aiRepository.isLiveAiEnabled,
            messages = listOf(createWelcomeMessage(BihariDialect.BHOJPURI, ScriptStyle.HINGLISH))
        )
    )
    val uiState: StateFlow<BihariBabuUiState> = _uiState.asStateFlow()

    private var activeGenerationJob: Job? = null

    init {
        viewModelScope.launch {
            preferencesRepository.preferencesFlow.collect { prefs ->
                _uiState.update { state ->
                    val updatedMessages = if (state.messages.size == 1 && !state.messages.first().isUser) {
                        listOf(createWelcomeMessage(prefs.dialect, prefs.scriptStyle))
                    } else {
                        state.messages
                    }
                    state.copy(
                        dialect = prefs.dialect,
                        scriptStyle = prefs.scriptStyle,
                        autoSpeak = prefs.autoSpeak,
                        messages = updatedMessages
                    )
                }
            }
        }
    }

    fun selectDestination(destination: AppDestination) {
        _uiState.update { it.copy(activeDestination = destination) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun clearSearch() {
        _uiState.update { it.copy(searchQuery = "") }
    }

    fun selectCategory(category: KnowledgeCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun setDialect(dialect: BihariDialect) {
        viewModelScope.launch {
            preferencesRepository.setDialect(dialect)
        }
    }

    fun setScriptStyle(scriptStyle: ScriptStyle) {
        viewModelScope.launch {
            preferencesRepository.setScriptStyle(scriptStyle)
        }
    }

    fun setAutoSpeak(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAutoSpeak(enabled)
        }
    }

    fun setSpeakingMessageId(messageId: String?) {
        _uiState.update { it.copy(speakingMessageId = messageId) }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun startNewChat() {
        activeGenerationJob?.cancel()
        val state = _uiState.value
        _uiState.update {
            it.copy(
                messages = listOf(createWelcomeMessage(state.dialect, state.scriptStyle)),
                isGenerating = false,
                streamingText = "",
                errorMessage = null,
                searchQuery = ""
            )
        }
    }

    fun askFromTopic(topic: KnowledgeTopic) {
        _uiState.update {
            it.copy(
                activeDestination = AppDestination.CHAT,
                searchQuery = ""
            )
        }
        askQuestion(topic.promptQuestion)
    }

    fun askQuestion(
        rawQuestion: String,
        onAutoSpeakReady: ((ChatMessage) -> Unit)? = null
    ) {
        val question = rawQuestion.trim()
        if (question.isEmpty() || _uiState.value.isGenerating) return

        val currentDialect = _uiState.value.dialect
        val currentScript = _uiState.value.scriptStyle
        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = question,
            dialect = currentDialect,
            timestampLabel = currentTimestamp()
        )

        val historySnapshot = _uiState.value.messages
        _uiState.update {
            it.copy(
                activeDestination = AppDestination.CHAT,
                messages = it.messages + userMsg,
                isGenerating = true,
                streamingText = "",
                errorMessage = null
            )
        }

        activeGenerationJob?.cancel()
        activeGenerationJob = viewModelScope.launch {
            try {
                var finalText = ""
                aiRepository.streamAnswer(
                    question = question,
                    dialect = currentDialect,
                    scriptStyle = currentScript,
                    history = historySnapshot
                ).collect { chunk ->
                    finalText = chunk
                    _uiState.update { it.copy(streamingText = chunk) }
                }

                if (finalText.isNotBlank()) {
                    val replyMsg = ChatMessage(
                        id = UUID.randomUUID().toString(),
                        isUser = false,
                        text = finalText,
                        dialect = currentDialect,
                        isSampleNotice = !aiRepository.isLiveAiEnabled,
                        timestampLabel = currentTimestamp()
                    )
                    _uiState.update {
                        it.copy(
                            messages = it.messages + replyMsg,
                            isGenerating = false,
                            streamingText = ""
                        )
                    }
                    if (_uiState.value.autoSpeak) {
                        onAutoSpeakReady?.invoke(replyMsg)
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isGenerating = false,
                            streamingText = "",
                            errorMessage = "Bihari Babu could not generate a response. Please try again."
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isGenerating = false,
                        streamingText = "",
                        errorMessage = e.localizedMessage ?: "Something went wrong while answering."
                    )
                }
            }
        }
    }

    private fun createWelcomeMessage(dialect: BihariDialect, scriptStyle: ScriptStyle): ChatMessage {
        val text = if (scriptStyle == ScriptStyle.DEVANAGARI) {
            dialect.greetingDevanagari
        } else {
            dialect.greetingHinglish
        }
        return ChatMessage(
            id = "welcome",
            isUser = false,
            text = text,
            dialect = dialect,
            isSampleNotice = !aiRepository.isLiveAiEnabled,
            timestampLabel = currentTimestamp()
        )
    }

    private fun currentTimestamp(): String {
        val formatter = SimpleDateFormat("h:mm a", Locale.getDefault())
        return formatter.format(Date())
    }

    class Factory(
        private val aiRepository: AiRepository,
        private val preferencesRepository: PreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BihariBabuViewModel(aiRepository, preferencesRepository) as T
        }
    }
}
