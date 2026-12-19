package com.example

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDestination
import com.example.data.PlaceholderBihariBabuRepository
import com.example.data.PreferencesRepository
import com.example.ui.BihariBabuViewModel
import com.example.ui.BihariSpeechHelper
import com.example.ui.components.BihariSearchHeader
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.LanguageSettingsScreen
import com.example.ui.theme.BihariBabuTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BihariBabuTheme {
                BihariBabuApp()
            }
        }
    }
}

@Composable
fun BihariBabuApp() {
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val viewModel: BihariBabuViewModel = viewModel(
        factory = remember(context.applicationContext) {
            BihariBabuViewModel.Factory(
                aiRepository = PlaceholderBihariBabuRepository(),
                preferencesRepository = PreferencesRepository(context.applicationContext)
            )
        }
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val speechHelper = remember(context) {
        BihariSpeechHelper(context) { speakingId ->
            viewModel.setSpeakingMessageId(speakingId)
        }
    }

    DisposableEffect(speechHelper) {
        onDispose {
            speechHelper.shutdown()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        val error = uiState.errorMessage
        if (!error.isNullOrBlank()) {
            snackbarHostState.showSnackbar(error)
            viewModel.dismissError()
        }
    }

    // Handle Android Back cleanly for search & secondary tabs
    BackHandler(enabled = uiState.searchQuery.isNotBlank() || uiState.activeDestination != AppDestination.CHAT) {
        if (uiState.searchQuery.isNotBlank()) {
            viewModel.clearSearch()
        } else {
            viewModel.selectDestination(AppDestination.CHAT)
        }
    }

    val copiedText = stringResource(R.string.copied_toast)
    val playStoreErrorText = stringResource(R.string.play_store_open_error)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!isExpanded) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        AppDestination.entries.forEach { destination ->
                            val selected = uiState.activeDestination == destination
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectDestination(destination) },
                                icon = {
                                    DestinationIcon(destination = destination, selected = selected)
                                },
                                label = {
                                    Text(text = destinationLabel(destination))
                                },
                                modifier = Modifier.testTag("nav_${destination.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isExpanded) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        AppDestination.entries.forEach { destination ->
                            val selected = uiState.activeDestination == destination
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectDestination(destination) },
                                icon = {
                                    DestinationIcon(destination = destination, selected = selected)
                                },
                                label = {
                                    Text(text = destinationLabel(destination))
                                },
                                modifier = Modifier.testTag("rail_${destination.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp)
                    ) {
                        BihariSearchHeader(
                            dialect = uiState.dialect,
                            searchQuery = uiState.searchQuery,
                            matchingTopics = uiState.filteredTopics,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onClearSearch = viewModel::clearSearch,
                            onAskFromSearch = { query ->
                                viewModel.clearSearch()
                                viewModel.askQuestion(query) { reply ->
                                    speechHelper.speak(reply.id, reply.text)
                                }
                            },
                            onSearchPlayStore = { query ->
                                val opened = openPlayStoreSearch(context, query)
                                if (!opened) {
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(playStoreErrorText)
                                    }
                                }
                            },
                            onTopicClick = { topic ->
                                viewModel.askFromTopic(topic)
                            },
                            onNewChatClick = {
                                speechHelper.stop()
                                viewModel.startNewChat()
                            }
                        )

                        Crossfade(
                            targetState = uiState.activeDestination,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            label = "destination_crossfade"
                        ) { destination ->
                            when (destination) {
                                AppDestination.CHAT -> ChatScreen(
                                    messages = uiState.filteredMessages,
                                    isGenerating = uiState.isGenerating,
                                    streamingText = uiState.streamingText,
                                    isLiveAiEnabled = uiState.isLiveAiEnabled,
                                    speakingMessageId = uiState.speakingMessageId,
                                    searchQuery = uiState.searchQuery,
                                    onSendQuestion = { question ->
                                        viewModel.askQuestion(question) { reply ->
                                            speechHelper.speak(reply.id, reply.text)
                                        }
                                    },
                                    onSpeakMessage = { msg ->
                                        speechHelper.speak(msg.id, msg.text)
                                    },
                                    onStopSpeaking = {
                                        speechHelper.stop()
                                    },
                                    onCopyMessage = { text ->
                                        clipboardManager.setText(AnnotatedString(text))
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar(copiedText)
                                        }
                                    }
                                )

                                AppDestination.EXPLORE -> ExploreScreen(
                                    selectedCategory = uiState.selectedCategory,
                                    topics = uiState.filteredTopics,
                                    onSelectCategory = viewModel::selectCategory,
                                    onTopicClick = viewModel::askFromTopic
                                )

                                AppDestination.SETTINGS -> LanguageSettingsScreen(
                                    selectedDialect = uiState.dialect,
                                    selectedScript = uiState.scriptStyle,
                                    autoSpeak = uiState.autoSpeak,
                                    isLiveAiEnabled = uiState.isLiveAiEnabled,
                                    onSelectDialect = viewModel::setDialect,
                                    onSelectScript = viewModel::setScriptStyle,
                                    onToggleAutoSpeak = { enabled ->
                                        if (!enabled) speechHelper.stop()
                                        viewModel.setAutoSpeak(enabled)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DestinationIcon(destination: AppDestination, selected: Boolean) {
    val icon = when (destination) {
        AppDestination.CHAT -> if (selected) Icons.AutoMirrored.Filled.Chat else Icons.AutoMirrored.Outlined.Chat
        AppDestination.EXPLORE -> if (selected) Icons.Filled.Explore else Icons.Outlined.Explore
        AppDestination.SETTINGS -> if (selected) Icons.Filled.Translate else Icons.Outlined.Translate
    }
    Icon(imageVector = icon, contentDescription = destinationLabel(destination))
}

@Composable
private fun destinationLabel(destination: AppDestination): String = when (destination) {
    AppDestination.CHAT -> stringResource(R.string.tab_chat)
    AppDestination.EXPLORE -> stringResource(R.string.tab_explore)
    AppDestination.SETTINGS -> stringResource(R.string.tab_settings)
}

private fun openPlayStoreSearch(context: Context, query: String): Boolean {
    val encoded = Uri.encode(query)
    val marketIntent = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("market://search?q=$encoded&c=apps")
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    return try {
        context.startActivity(marketIntent)
        true
    } catch (_: ActivityNotFoundException) {
        val webIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://play.google.com/store/search?q=$encoded&c=apps")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(webIntent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }
}
