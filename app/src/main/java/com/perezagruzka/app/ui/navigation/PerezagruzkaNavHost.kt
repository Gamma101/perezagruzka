package com.perezagruzka.app.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import com.perezagruzka.app.R
import com.perezagruzka.app.data.MeetingRepository
import com.perezagruzka.app.ui.meeting.MeetingContextScreen
import com.perezagruzka.app.ui.meeting.MeetingEnergyScreen
import com.perezagruzka.app.ui.meeting.MeetingViewModel
import com.perezagruzka.app.ui.meeting.SaveStatus
import com.perezagruzka.app.ui.onboarding.OnboardingStatus
import com.perezagruzka.app.ui.onboarding.OnboardingViewModel
import com.perezagruzka.app.ui.onboarding.PersonalityScreen
import com.perezagruzka.app.ui.onboarding.WelcomeScreen
import com.perezagruzka.app.ui.overview.DiaryScreen
import com.perezagruzka.app.ui.overview.DeleteMeetingDialog
import com.perezagruzka.app.ui.overview.HomeScreen
import com.perezagruzka.app.ui.overview.MeetingsViewModel
import com.perezagruzka.app.ui.overview.ReportScreen

internal enum class Destination(val route: String, @get:StringRes val title: Int) {
    WELCOME("welcome", R.string.app_name),
    PERSONALITY("personality", R.string.personality_title),
    HOME("home", R.string.home_title),
    MEETING_CONTEXT("meeting/context", R.string.meeting_context_title),
    MEETING_ENERGY("meeting/energy", R.string.meeting_energy_title),
    DIARY("diary", R.string.diary_title),
    REPORT("report", R.string.report_title),
}

private const val STARTUP_ROUTE = "startup"
private const val MEETING_ROUTE = "meeting"
private const val MEETING_ID = "meetingId"
private const val MEETING_GRAPH = "$MEETING_ROUTE?$MEETING_ID={$MEETING_ID}"
private val tabs = listOf(Destination.HOME, Destination.DIARY, Destination.REPORT)

@Composable
internal fun PerezagruzkaNavHost(
    onboarding: OnboardingViewModel,
    meetings: MeetingsViewModel,
    repository: MeetingRepository,
) {
    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    val state by onboarding.state.collectAsStateWithLifecycle()
    val overviewState by meetings.state.collectAsStateWithLifecycle()
    val deletion by meetings.deletion.collectAsStateWithLifecycle()
    val route = entry?.destination?.route
    val inForm = route == Destination.MEETING_CONTEXT.route || route == Destination.MEETING_ENERGY.route
    var meetingOrigin by rememberSaveable { mutableStateOf(Destination.HOME) }
    var editingFilters by rememberSaveable { mutableStateOf(false) }
    val activeTab = if (inForm) meetingOrigin else tabs.firstOrNull { it.route == route }
    val editor = if (inForm) meetingViewModel(navController, checkNotNull(entry), repository) else null

    fun selectTab(destination: Destination) {
        editingFilters = false
        if (editor != null) {
            val status = editor.state.value.status
            if (status == SaveStatus.SAVING || status == SaveStatus.SAVED) return
            navController.popBackStack(MEETING_GRAPH, inclusive = true)
        }
        if (navController.currentDestination?.route == destination.route) return
        navController.navigate(destination.route) {
            popUpTo(Destination.HOME.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openMeeting() {
        meetingOrigin = activeTab ?: Destination.HOME
        navController.navigate(MEETING_ROUTE) { launchSingleTop = true }
    }

    LaunchedEffect(route, state.status) {
        val welcome = Destination.WELCOME.route
        val personality = Destination.PERSONALITY.route
        when {
            state.status == OnboardingStatus.REQUIRED && route == STARTUP_ROUTE -> {
                navController.navigate(welcome) {
                    popUpTo(STARTUP_ROUTE) { inclusive = true }
                }
            }
            state.status == OnboardingStatus.COMPLETED &&
                (route == STARTUP_ROUTE || route == welcome || route == personality) -> {
                navController.navigate(Destination.HOME.route) {
                    popUpTo(if (route == STARTUP_ROUTE) STARTUP_ROUTE else welcome) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (activeTab != null) {
                OverviewNavigationBar(activeTab, ::selectTab)
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = STARTUP_ROUTE,
            modifier = Modifier.padding(padding).consumeWindowInsets(padding),
        ) {
            composable(STARTUP_ROUTE) { StartupScreen(state.status, onboarding::retryLoading) }
            composable(Destination.WELCOME.route) {
                if (state.status == OnboardingStatus.REQUIRED) {
                    WelcomeScreen {
                        navController.navigate(Destination.PERSONALITY.route) {
                            launchSingleTop = true
                        }
                    }
                } else {
                    StartupScreen(state.status, onboarding::retryLoading)
                }
            }
            composable(Destination.PERSONALITY.route) {
                if (state.status == OnboardingStatus.REQUIRED) {
                    PersonalityScreen(
                        saving = state.saving,
                        saveFailed = state.saveFailed,
                        onBack = { navController.popBackStack() },
                        onContinue = onboarding::complete,
                    )
                } else {
                    StartupScreen(state.status, onboarding::retryLoading)
                }
            }
            composable(Destination.HOME.route) {
                HomeScreen(overviewState, meetings::retry, ::openMeeting) {
                    selectTab(Destination.REPORT)
                }
            }
            composable(Destination.DIARY.route) {
                DiaryScreen(
                    state = overviewState,
                    onRetry = meetings::retry,
                    onRecord = ::openMeeting,
                    onEdit = { meeting ->
                        meetingOrigin = Destination.DIARY
                        navController.navigate("$MEETING_ROUTE?$MEETING_ID=${meeting.id}") {
                            launchSingleTop = true
                        }
                    },
                    onDelete = meetings::requestDeletion,
                )
                deletion?.let { request ->
                    DeleteMeetingDialog(request, meetings::cancelDeletion, meetings::confirmDeletion)
                }
            }
            composable(Destination.REPORT.route) {
                ReportScreen(overviewState, meetings::retry, editingFilters) { editingFilters = it }
            }
            navigation(
                startDestination = Destination.MEETING_CONTEXT.route,
                route = MEETING_GRAPH,
            ) {
                argument(MEETING_ID) {
                    type = NavType.LongType
                    defaultValue = 0L
                }
                composable(Destination.MEETING_CONTEXT.route) { entry ->
                    val form = meetingViewModel(navController, entry, repository)
                    val formState by form.state.collectAsStateWithLifecycle()
                    MeetingEditorContent(formState.status, form::retryLoad, onBack = {
                        navController.popBackStack(Destination.DIARY.route, inclusive = false)
                    }) {
                        MeetingContextScreen(
                            draft = formState.draft,
                            originalDate = formState.originalDate,
                            isEditingMeeting = form.isEditingMeeting,
                            onEdit = form::updateDraft,
                            onBack = { navController.popBackStack() },
                            onNext = {
                                navController.navigate(Destination.MEETING_ENERGY.route) {
                                    launchSingleTop = true
                                }
                            },
                        )
                    }
                }
                composable(Destination.MEETING_ENERGY.route) { entry ->
                    val form = meetingViewModel(navController, entry, repository)
                    val formState by form.state.collectAsStateWithLifecycle()
                    MeetingEditorContent(formState.status, form::retryLoad, onBack = {
                        navController.popBackStack(Destination.DIARY.route, inclusive = false)
                    }) {
                        LaunchedEffect(formState.status, formState.draft.contextValid) {
                            if (formState.status == SaveStatus.SAVED) {
                                val destination = if (form.isEditingMeeting) Destination.DIARY else Destination.HOME
                                navController.popBackStack(destination.route, inclusive = false)
                            } else if (!formState.draft.contextValid) {
                                navController.popBackStack()
                            }
                        }
                        if (formState.draft.contextValid) {
                            MeetingEnergyScreen(
                                state = formState,
                                isEditingMeeting = form.isEditingMeeting,
                                onBeforeChange = { value -> form.updateDraft { it.copy(energyBefore = value) } },
                                onAfterChange = { value -> form.updateDraft { it.copy(energyAfter = value) } },
                                onBack = { navController.popBackStack() },
                                onSave = form::save,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OverviewNavigationBar(activeTab: Destination, onSelect: (Destination) -> Unit) {
    val colors = MaterialTheme.colorScheme
    NavigationBar(containerColor = colors.surface, tonalElevation = 0.dp) {
        tabs.forEach { tab ->
            val icon = when (tab) {
                Destination.HOME -> R.drawable.ic_tab_home
                Destination.DIARY -> R.drawable.ic_tab_diary
                else -> R.drawable.ic_tab_report
            }
            NavigationBarItem(
                selected = tab == activeTab,
                onClick = { onSelect(tab) },
                icon = { Icon(painterResource(icon), contentDescription = null) },
                label = { Text(stringResource(tab.title), maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = colors.primaryContainer,
                    selectedIconColor = colors.onPrimaryContainer,
                    selectedTextColor = colors.onSurface,
                    unselectedIconColor = colors.onSurfaceVariant,
                    unselectedTextColor = colors.onSurfaceVariant,
                ),
            )
        }
    }
}

@Composable
private fun meetingViewModel(
    navController: NavHostController,
    entry: NavBackStackEntry,
    repository: MeetingRepository,
): MeetingViewModel {
    val graph = remember(entry) { navController.getBackStackEntry(MEETING_GRAPH) }
    return viewModel(viewModelStoreOwner = graph) {
        val meetingId = graph.arguments?.getLong(MEETING_ID)?.takeIf { it > 0 }
        MeetingViewModel(repository, meetingId)
    }
}

@Composable
private fun MeetingEditorContent(
    status: SaveStatus,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    content: @Composable () -> Unit,
) {
    val message = when (status) {
        SaveStatus.LOAD_FAILED -> R.string.meeting_edit_load_failed
        SaveStatus.MISSING -> R.string.meeting_edit_missing
        else -> null
    }
    when {
        status == SaveStatus.LOADING ->
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        message != null ->
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(stringResource(message))
                    if (status == SaveStatus.LOAD_FAILED) {
                        Button(onClick = onRetry) { Text(stringResource(R.string.try_again)) }
                    }
                    TextButton(onClick = onBack) {
                        Text(stringResource(R.string.go_back))
                    }
                }
            }
        else -> content()
    }
}

@Composable
private fun StartupScreen(status: OnboardingStatus, onRetry: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (status == OnboardingStatus.READ_FAILED) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(stringResource(R.string.settings_read_failed))
                Button(onClick = onRetry) { Text(stringResource(R.string.try_again)) }
            }
        } else {
            CircularProgressIndicator()
        }
    }
}
