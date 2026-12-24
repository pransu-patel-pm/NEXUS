package com.example.ui.navigation

import android.net.Uri
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Diversity3
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FolderSpecial
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material.icons.outlined.Workspaces
import androidx.compose.material.icons.rounded.Diversity3
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Workspaces
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.auth.authStateFlow
import com.example.data.model.AccountRole
import com.example.data.model.WorkspaceProject
import com.example.data.preferences.ThemeMode
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.NexusRepository
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.MentorExploreScreen
import com.example.ui.screens.MentorPortfolioScreen
import com.example.ui.screens.MentorProfileScreen
import com.example.ui.screens.MentorReviewRequestsScreen
import com.example.ui.screens.MentorsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RateTeammatesSheet
import com.example.ui.screens.TeamChatScreen
import com.example.ui.screens.WorkspaceScreen
import com.example.ui.theme.NexusTheme
import com.example.ui.viewmodel.NexusViewModel
import com.example.ui.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

private object NexusRoute {
    const val EXPLORE = "explore"
    const val WORKSPACE = "workspace"
    const val MENTORS = "mentors"
    const val PROFILE = "profile"
    const val MENTOR_EXPLORE = "mentor_explore"
    const val MENTOR_REVIEWS = "mentor_reviews"
    const val MENTOR_PORTFOLIO = "mentor_portfolio"
    const val MENTOR_PROFILE = "mentor_profile"
    const val TEAM_CHAT_PATTERN = "team_chat/{workspaceId}/{workspaceTitle}"

    fun teamChat(workspaceId: String, title: String): String =
        "team_chat/${Uri.encode(workspaceId)}/${Uri.encode(title)}"
}

private data class TopLevelTab(
    val route: String,
    val label: String,
    val railLabel: String = label,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val STUDENT_TABS = listOf(
    TopLevelTab(
        route = NexusRoute.EXPLORE,
        label = "Explore",
        selectedIcon = Icons.Rounded.Explore,
        unselectedIcon = Icons.Outlined.Explore
    ),
    TopLevelTab(
        route = NexusRoute.WORKSPACE,
        label = "Workspace",
        selectedIcon = Icons.Rounded.Workspaces,
        unselectedIcon = Icons.Outlined.Workspaces
    ),
    TopLevelTab(
        route = NexusRoute.MENTORS,
        label = "Mentors",
        selectedIcon = Icons.Rounded.Diversity3,
        unselectedIcon = Icons.Outlined.Diversity3
    ),
    TopLevelTab(
        route = NexusRoute.PROFILE,
        label = "Profile",
        selectedIcon = Icons.Rounded.Person,
        unselectedIcon = Icons.Outlined.Person
    )
)

private val MENTOR_TABS = listOf(
    TopLevelTab(
        route = NexusRoute.MENTOR_EXPLORE,
        label = "Explore",
        selectedIcon = Icons.Rounded.Explore,
        unselectedIcon = Icons.Outlined.Explore
    ),
    TopLevelTab(
        route = NexusRoute.MENTOR_REVIEWS,
        label = "Reviews",
        railLabel = "Review Requests",
        selectedIcon = Icons.Rounded.RateReview,
        unselectedIcon = Icons.Outlined.RateReview
    ),
    TopLevelTab(
        route = NexusRoute.MENTOR_PORTFOLIO,
        label = "Portfolio",
        selectedIcon = Icons.Rounded.FolderSpecial,
        unselectedIcon = Icons.Outlined.FolderSpecial
    ),
    TopLevelTab(
        route = NexusRoute.MENTOR_PROFILE,
        label = "Profile",
        selectedIcon = Icons.Rounded.Person,
        unselectedIcon = Icons.Outlined.Person
    )
)

@Composable
fun AppContent(
    themeMode: ThemeMode,
    onThemeModeChanged: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val authStateFlow = remember { Firebase.auth.authStateFlow() }
    val currentUser by authStateFlow.collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = {},
            modifier = modifier
        )
    } else {
        key(user.uid) {
            AuthenticatedNexusApp(
                userId = user.uid,
                displayName = user.displayName.orEmpty(),
                themeMode = themeMode,
                onThemeModeChanged = onThemeModeChanged,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun AuthenticatedNexusApp(
    userId: String,
    displayName: String,
    themeMode: ThemeMode,
    onThemeModeChanged: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val appContext = LocalContext.current.applicationContext
    val viewModel: NexusViewModel = viewModel(
        key = userId,
        factory = viewModelFactory {
            initializer {
                NexusViewModel(
                    repository = NexusRepository(appContext),
                    preferencesRepository = UserPreferencesRepository(appContext),
                    currentUserId = userId,
                    fallbackDisplayName = displayName
                )
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val skillsState by viewModel.skillsState.collectAsStateWithLifecycle()
    val portfolioState by viewModel.portfolioState.collectAsStateWithLifecycle()
    val exploreProjectsState by viewModel.exploreProjectsState.collectAsStateWithLifecycle()
    val workspacesState by viewModel.workspacesState.collectAsStateWithLifecycle()
    val tasksState by viewModel.tasksState.collectAsStateWithLifecycle()
    val messagesState by viewModel.messagesState.collectAsStateWithLifecycle()
    val ratingsState by viewModel.ratingsState.collectAsStateWithLifecycle()
    val mentorsState by viewModel.mentorsState.collectAsStateWithLifecycle()
    val joinRequestsState by viewModel.joinRequestsState.collectAsStateWithLifecycle()
    val mentorReviewRequestsState by viewModel.mentorReviewRequestsState.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    if (profileState is UiState.Loading) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val accountRole = AccountRole.fromRaw((profileState as? UiState.Success)?.data?.accountRole)
    val tabs = if (accountRole == AccountRole.MENTOR) MENTOR_TABS else STUDENT_TABS
    val startRoute = if (accountRole == AccountRole.MENTOR) NexusRoute.MENTOR_EXPLORE else NexusRoute.EXPLORE

    var workspaceForWrapUp by remember { mutableStateOf<WorkspaceProject?>(null) }
    val ext = NexusTheme.extendedColors

    key(accountRole) {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route ?: startRoute
        val isChatRoute = currentRoute.startsWith("team_chat/")

        fun navigateToTopTab(route: String) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        BoxWithConstraints(modifier = modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useRail && !isChatRoute) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .safeDrawingPadding()
                    ) {
                        tabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTopTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.railLabel
                                    )
                                },
                                label = { Text(tab.railLabel, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = ext.textSecondary,
                                    unselectedTextColor = ext.textSecondary
                                ),
                                modifier = Modifier.testTag("nav_rail_${tab.route}")
                            )
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = if (isChatRoute) {
                        WindowInsets(0, 0, 0, 0)
                    } else {
                        ScaffoldDefaults.contentWindowInsets
                    },
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    bottomBar = {
                        if (!useRail && !isChatRoute) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 0.dp
                            ) {
                                tabs.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateToTopTab(tab.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.railLabel
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = tab.label,
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                            unselectedIconColor = ext.textSecondary,
                                            unselectedTextColor = ext.textSecondary
                                        ),
                                        modifier = Modifier.testTag("nav_bar_${tab.route}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = startRoute,
                        enterTransition = { fadeIn() },
                        exitTransition = { fadeOut() },
                        popEnterTransition = { EnterTransition.None + fadeIn() },
                        popExitTransition = { ExitTransition.None + fadeOut() },
                        modifier = if (isChatRoute) Modifier.fillMaxSize() else Modifier.padding(innerPadding)
                    ) {
                        composable(NexusRoute.EXPLORE) {
                            ExploreScreen(
                                projectsState = exploreProjectsState,
                                joinRequestsState = joinRequestsState,
                                isBusy = isBusy,
                                onRequestJoin = viewModel::requestToJoinProject,
                                onWithdrawOutgoingJoin = viewModel::withdrawOutgoingJoinRequest,
                                onReviewJoinRequest = viewModel::reviewJoinRequest,
                                onCreateProject = viewModel::createExploreProject
                            )
                        }

                        composable(NexusRoute.WORKSPACE) {
                            WorkspaceScreen(
                                workspacesState = workspacesState,
                                tasksState = tasksState,
                                isBusy = isBusy,
                                onOpenChat = { workspaceId, title ->
                                    navController.navigate(NexusRoute.teamChat(workspaceId, title))
                                },
                                onOpenWrapUp = { workspace ->
                                    workspaceForWrapUp = workspace
                                },
                                onToggleTaskDone = viewModel::toggleTaskDone,
                                onMoveTaskStatus = viewModel::moveTaskStatus,
                                onDeleteTask = viewModel::deleteTask,
                                onCreateTask = viewModel::createTask
                            )
                        }

                        composable(NexusRoute.MENTORS) {
                            val activeWorkspaceTitle = (workspacesState as? UiState.Success)?.data
                                ?.firstOrNull()?.title ?: "KrishiMitra AI"
                            MentorsScreen(
                                mentorsState = mentorsState,
                                activeWorkspaceTitle = activeWorkspaceTitle,
                                isBusy = isBusy,
                                onRequestMentorship = viewModel::requestMentorship,
                                onWithdrawRequest = viewModel::withdrawMentorshipRequest
                            )
                        }

                        composable(NexusRoute.PROFILE) {
                            ProfileScreen(
                                profileState = profileState,
                                skillsState = skillsState,
                                portfolioState = portfolioState,
                                themeMode = themeMode,
                                isBusy = isBusy,
                                onUpdateProfile = viewModel::updateProfile,
                                onAddSkill = viewModel::addSkill,
                                onRemoveSkill = viewModel::removeSkill,
                                onThemeModeChanged = onThemeModeChanged
                            )
                        }

                        composable(NexusRoute.MENTOR_EXPLORE) {
                            MentorExploreScreen(
                                projectsState = exploreProjectsState,
                                reviewRequestsState = mentorReviewRequestsState,
                                isBusy = isBusy,
                                onOfferGuidance = viewModel::offerGuidanceForProject
                            )
                        }

                        composable(NexusRoute.MENTOR_REVIEWS) {
                            MentorReviewRequestsScreen(
                                reviewRequestsState = mentorReviewRequestsState,
                                isBusy = isBusy,
                                onUpdateReview = viewModel::reviewMentorRequest
                            )
                        }

                        composable(NexusRoute.MENTOR_PORTFOLIO) {
                            MentorPortfolioScreen(
                                portfolioState = portfolioState,
                                reviewRequestsState = mentorReviewRequestsState,
                                isBusy = isBusy,
                                onAddEntry = viewModel::addPortfolioProject,
                                onDeleteEntry = viewModel::deletePortfolioProject
                            )
                        }

                        composable(NexusRoute.MENTOR_PROFILE) {
                            MentorProfileScreen(
                                profileState = profileState,
                                reviewRequestsState = mentorReviewRequestsState,
                                portfolioState = portfolioState,
                                themeMode = themeMode,
                                isBusy = isBusy,
                                onUpdateMentorProfile = viewModel::updateMentorProfile,
                                onThemeModeChanged = onThemeModeChanged
                            )
                        }

                        composable(
                            route = NexusRoute.TEAM_CHAT_PATTERN,
                            arguments = listOf(
                                navArgument("workspaceId") { type = NavType.StringType },
                                navArgument("workspaceTitle") { type = NavType.StringType }
                            )
                        ) { entry ->
                            val workspaceId = Uri.decode(entry.arguments?.getString("workspaceId").orEmpty())
                                .ifBlank { "krishimitra_ai" }
                            val workspaceTitle = Uri.decode(entry.arguments?.getString("workspaceTitle").orEmpty())
                                .ifBlank { "KrishiMitra AI" }
                            val activeName = (profileState as? UiState.Success)?.data?.fullName
                                ?.ifBlank { displayName }
                                ?.ifBlank { "Aarav Sharma" }
                                ?: "Aarav Sharma"

                            TeamChatScreen(
                                workspaceId = workspaceId,
                                workspaceTitle = workspaceTitle,
                                messagesState = messagesState,
                                senderName = activeName,
                                onBack = { navController.popBackStack() },
                                onSendMessage = viewModel::sendTeamMessage
                            )
                        }
                    }
                }
            }
        }
    }

    val wrapUpWorkspace = workspaceForWrapUp
    if (wrapUpWorkspace != null) {
        val existingRatings = (ratingsState as? UiState.Success)?.data.orEmpty()
        RateTeammatesSheet(
            workspace = wrapUpWorkspace,
            existingRatings = existingRatings,
            isBusy = isBusy,
            onDismiss = { workspaceForWrapUp = null },
            onSubmitRating = viewModel::submitPeerRating
        )
    }
}
