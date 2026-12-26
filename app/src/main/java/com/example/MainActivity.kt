package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.ai.MiskitoSpeechService
import com.example.data.local.MiskitoDatabase
import com.example.data.repository.MiskitoRepository
import com.example.security.configureAppCheck
import com.example.ui.MiskitoViewModel
import com.example.ui.MiskitoViewModelFactory
import com.example.ui.components.GeminiGuideSheet
import com.example.ui.components.rememberMiskitoTts
import com.example.ui.screens.DictionaryScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.TranslatorScreen
import com.example.ui.theme.MiskitoAiTheme

private const val ROUTE_TRANSLATOR = "translator"
private const val ROUTE_DICTIONARY = "dictionary"
private const val ROUTE_FAVORITES = "favorites"
private const val ROUTE_HISTORY = "history"

private data class NavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val navItems = listOf(
    NavItem(
        route = ROUTE_TRANSLATOR,
        label = "Traductor",
        selectedIcon = Icons.Filled.Translate,
        unselectedIcon = Icons.Outlined.Translate,
        testTag = "nav_translator"
    ),
    NavItem(
        route = ROUTE_DICTIONARY,
        label = "Diccionario",
        selectedIcon = Icons.Filled.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook,
        testTag = "nav_dictionary"
    ),
    NavItem(
        route = ROUTE_FAVORITES,
        label = "Favoritos",
        selectedIcon = Icons.Filled.Favorite,
        unselectedIcon = Icons.Outlined.FavoriteBorder,
        testTag = "nav_favorites"
    ),
    NavItem(
        route = ROUTE_HISTORY,
        label = "Historial",
        selectedIcon = Icons.Filled.History,
        unselectedIcon = Icons.Outlined.History,
        testTag = "nav_history"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI, ViewModels, or Firebase operations.
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        val db = MiskitoDatabase.getInstance(applicationContext)
        val repository = MiskitoRepository(db.miskitoDao())
        val speechService = MiskitoSpeechService(applicationContext)
        val viewModelFactory = MiskitoViewModelFactory(repository, speechService)

        setContent {
            MiskitoAiTheme {
                MiskitoAiApp(viewModelFactory = viewModelFactory)
            }
        }
    }
}

@Composable
fun MiskitoAiApp(viewModelFactory: MiskitoViewModelFactory) {
    val viewModel: MiskitoViewModel = viewModel(factory = viewModelFactory)
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val ttsHelper = rememberMiskitoTts()
    var showGuideSheet by remember { mutableStateOf(false) }

    val translatorMode by viewModel.translatorMode.collectAsStateWithLifecycle()
    val sourceText by viewModel.sourceText.collectAsStateWithLifecycle()
    val sourceLang by viewModel.sourceLang.collectAsStateWithLifecycle()
    val targetLang by viewModel.targetLang.collectAsStateWithLifecycle()
    val translationState by viewModel.translationState.collectAsStateWithLifecycle()
    val conversationTurns by viewModel.conversationTurns.collectAsStateWithLifecycle()
    val conversationInput by viewModel.conversationInput.collectAsStateWithLifecycle()
    val conversationSpeakerLang by viewModel.conversationSpeakerLang.collectAsStateWithLifecycle()
    val speechState by viewModel.speechState.collectAsStateWithLifecycle()
    val recentTranslations by viewModel.recentTranslations.collectAsStateWithLifecycle()
    val historyList by viewModel.historyList.collectAsStateWithLifecycle()
    val historySearch by viewModel.historySearch.collectAsStateWithLifecycle()
    val favoriteTranslations by viewModel.favoriteTranslations.collectAsStateWithLifecycle()
    val favoriteWords by viewModel.favoriteWords.collectAsStateWithLifecycle()
    val dictionaryState by viewModel.dictionaryState.collectAsStateWithLifecycle()
    val exportedJson by viewModel.exportedJson.collectAsStateWithLifecycle()

    val onSpeak: (String, String, String, Boolean) -> Unit = { clipId, text, guide, isMiskito ->
        viewModel.speakText(clipId, text, guide, isMiskito, ttsHelper)
    }

    LaunchedEffect(viewModel) {
        viewModel.snackbarMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val navigateTo: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 840.dp

        Scaffold(
            contentWindowInsets = WindowInsets.statusBars,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars,
                        tonalElevation = 3.dp
                    ) {
                        navItems.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(item.testTag)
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
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        navItems.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_TRANSLATOR,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ROUTE_TRANSLATOR) {
                        TranslatorScreen(
                            mode = translatorMode,
                            sourceText = sourceText,
                            sourceLang = sourceLang,
                            targetLang = targetLang,
                            translationState = translationState,
                            recentTranslations = recentTranslations,
                            conversationTurns = conversationTurns,
                            conversationInput = conversationInput,
                            conversationSpeakerLang = conversationSpeakerLang,
                            speechState = speechState,
                            onModeChange = viewModel::setTranslatorMode,
                            onSourceTextChange = viewModel::updateSourceText,
                            onClearText = viewModel::clearSourceText,
                            onSwapLanguages = viewModel::swapLanguages,
                            onTranslate = viewModel::translate,
                            onToggleFavorite = viewModel::toggleCurrentTranslationFavorite,
                            onQuickExample = viewModel::applyQuickExample,
                            onLoadHistory = { item ->
                                viewModel.setTranslatorMode(com.example.ui.TranslatorMode.TEXTO)
                                viewModel.loadFromHistory(item)
                            },
                            onConversationInputChange = viewModel::updateConversationInput,
                            onConversationSpeakerChange = viewModel::setConversationSpeakerLang,
                            onSendConversationTurn = viewModel::sendConversationTurn,
                            onClearConversation = viewModel::clearConversation,
                            onLoadSampleConversation = viewModel::loadSampleConversation,
                            onToggleTurnFavorite = viewModel::toggleConversationTurnFavorite,
                            onSpeak = onSpeak,
                            onOpenGuide = { showGuideSheet = true },
                            onNotify = viewModel::notifyMessage
                        )
                    }
                    composable(ROUTE_DICTIONARY) {
                        DictionaryScreen(
                            state = dictionaryState,
                            exportedJson = exportedJson,
                            speechState = speechState,
                            onSpeak = onSpeak,
                            onSearchChange = viewModel::updateDictSearch,
                            onSelectCategory = viewModel::selectDictCategory,
                            onToggleVerifiedOnly = viewModel::toggleDictVerifiedOnly,
                            onToggleFavorite = viewModel::toggleWordFavorite,
                            onAddWord = viewModel::saveDictionaryWord,
                            onValidateWord = viewModel::updateWordValidation,
                            onDeleteWord = viewModel::deleteDictionaryWord,
                            onRequestExport = viewModel::prepareDictionaryExport,
                            onClearExport = viewModel::clearExportedJson,
                            onImportJson = viewModel::importDictionaryJson,
                            onNotify = viewModel::notifyMessage
                        )
                    }
                    composable(ROUTE_FAVORITES) {
                        FavoritesScreen(
                            favoriteTranslations = favoriteTranslations,
                            favoriteWords = favoriteWords,
                            speechState = speechState,
                            onSpeak = onSpeak,
                            onOpenTranslation = { item ->
                                viewModel.setTranslatorMode(com.example.ui.TranslatorMode.TEXTO)
                                viewModel.loadFromHistory(item)
                                navigateTo(ROUTE_TRANSLATOR)
                            },
                            onToggleTranslationFav = viewModel::toggleHistoryFavorite,
                            onToggleWordFav = viewModel::toggleWordFavorite,
                            onNotify = viewModel::notifyMessage
                        )
                    }
                    composable(ROUTE_HISTORY) {
                        HistoryScreen(
                            items = historyList,
                            searchQuery = historySearch,
                            speechState = speechState,
                            onSpeak = onSpeak,
                            onSearchChange = viewModel::updateHistorySearch,
                            onOpenItem = { item ->
                                viewModel.setTranslatorMode(com.example.ui.TranslatorMode.TEXTO)
                                viewModel.loadFromHistory(item)
                                navigateTo(ROUTE_TRANSLATOR)
                            },
                            onToggleFavorite = viewModel::toggleHistoryFavorite,
                            onDeleteItem = viewModel::deleteHistoryItem,
                            onClearHistory = viewModel::clearHistory,
                            onNotify = viewModel::notifyMessage
                        )
                    }
                }
            }
        }
    }

    if (showGuideSheet) {
        GeminiGuideSheet(onDismiss = { showGuideSheet = false })
    }
}
