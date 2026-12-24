package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ExploreProject
import com.example.data.model.JoinRequestDecision
import com.example.data.model.MentorProfile
import com.example.data.model.MentorReviewRequest
import com.example.data.model.MentorReviewStatus
import com.example.data.model.PeerRating
import com.example.data.model.PortfolioProject
import com.example.data.model.ProjectCategory
import com.example.data.model.SkillTag
import com.example.data.model.StudentProfile
import com.example.data.model.StudentSkill
import com.example.data.model.TaskStatus
import com.example.data.model.TeamJoinRequest
import com.example.data.model.TeamMessage
import com.example.data.model.WorkspaceProject
import com.example.data.model.WorkspaceTask
import com.example.data.preferences.ThemeMode
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.NexusRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class NexusViewModel(
    private val repository: NexusRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val currentUserId: String,
    private val fallbackDisplayName: String
) : ViewModel() {

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    val themeMode: StateFlow<ThemeMode> = preferencesRepository.themeModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ThemeMode.LIGHT)

    val profileState: StateFlow<UiState<StudentProfile?>> =
        repository.observeProfile(currentUserId).toUiStateFlow("Failed to load profile")

    val skillsState: StateFlow<UiState<List<StudentSkill>>> =
        repository.observeSkills(currentUserId).toUiStateFlow("Failed to load skills")

    val portfolioState: StateFlow<UiState<List<PortfolioProject>>> =
        repository.observePortfolioProjects(currentUserId).toUiStateFlow("Failed to load portfolio")

    val exploreProjectsState: StateFlow<UiState<List<ExploreProject>>> =
        repository.observeExploreProjects(currentUserId).toUiStateFlow("Failed to load explore teams")

    val workspacesState: StateFlow<UiState<List<WorkspaceProject>>> =
        repository.observeWorkspaces(currentUserId).toUiStateFlow("Failed to load workspace")

    val tasksState: StateFlow<UiState<List<WorkspaceTask>>> =
        repository.observeTasks(currentUserId).toUiStateFlow("Failed to load tasks")

    val messagesState: StateFlow<UiState<List<TeamMessage>>> =
        repository.observeTeamMessages(currentUserId).toUiStateFlow("Failed to load team chat")

    val ratingsState: StateFlow<UiState<List<PeerRating>>> =
        repository.observePeerRatings(currentUserId).toUiStateFlow("Failed to load peer reviews")

    val mentorsState: StateFlow<UiState<List<MentorProfile>>> =
        repository.observeMentors(currentUserId).toUiStateFlow("Failed to load mentors")

    val joinRequestsState: StateFlow<UiState<List<TeamJoinRequest>>> =
        repository.observeJoinRequests(currentUserId).toUiStateFlow("Failed to load join requests")

    val mentorReviewRequestsState: StateFlow<UiState<List<MentorReviewRequest>>> =
        repository.observeMentorReviewRequests(currentUserId).toUiStateFlow("Failed to load review requests")

    init {
        viewModelScope.launch {
            val draft = preferencesRepository.onboardingDraftFlow.first()
            val seedResult = repository.seedInitialDataIfNeeded(
                userId = currentUserId,
                draft = draft,
                fallbackDisplayName = fallbackDisplayName
            )
            if (seedResult.isSuccess && draft.hasPendingSetup) {
                preferencesRepository.clearPendingSetup()
            }
        }
    }

    private fun <T> Flow<T>.toUiStateFlow(fallbackMessage: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w("NexusVM", fallbackMessage, rootError)
                emit(UiState.Error(rootError.localizedMessage ?: fallbackMessage))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            preferencesRepository.setThemeMode(mode)
        }
    }

    fun updateProfile(
        fullName: String,
        college: String,
        batchYear: String,
        headline: String,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.updateProfile(currentUserId, fullName, college, batchYear, headline)
            _isBusy.value = false
            result.fold(
                onSuccess = {
                    _snackbarEvents.tryEmit("Profile updated")
                    onComplete()
                },
                onFailure = { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not update profile")
                }
            )
        }
    }

    fun addSkill(name: String, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.addSkill(currentUserId, name)
            _isBusy.value = false
            result.fold(
                onSuccess = {
                    _snackbarEvents.tryEmit("Added $name to your skills")
                    onComplete()
                },
                onFailure = { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not add skill")
                }
            )
        }
    }

    fun removeSkill(skillId: String) {
        viewModelScope.launch {
            val result = repository.deleteSkill(currentUserId, skillId)
            result.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not remove skill")
            }
        }
    }

    fun createExploreProject(
        title: String,
        category: ProjectCategory,
        eventLabel: String,
        totalSlots: Int,
        openRolesCsv: String,
        summary: String,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val roles = openRolesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            val result = repository.createExploreProject(
                userId = currentUserId,
                title = title,
                category = category,
                eventLabel = eventLabel,
                totalSlots = totalSlots,
                openRoles = roles,
                summary = summary
            )
            _isBusy.value = false
            result.fold(
                onSuccess = {
                    _snackbarEvents.tryEmit("Project posted to Explore!")
                    onComplete()
                },
                onFailure = { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not post project")
                }
            )
        }
    }

    fun requestToJoinProject(project: ExploreProject, selectedRole: String, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.requestToJoinProject(currentUserId, project, selectedRole)
            _isBusy.value = false
            result.fold(
                onSuccess = {
                    _snackbarEvents.tryEmit("Join request sent for ${project.title}")
                    onComplete()
                },
                onFailure = { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not send request")
                }
            )
        }
    }

    fun withdrawOutgoingJoinRequest(project: ExploreProject) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.withdrawOutgoingJoinRequest(currentUserId, project)
            _isBusy.value = false
            result.fold(
                onSuccess = {
                    _snackbarEvents.tryEmit("Withdrew request for ${project.title}")
                },
                onFailure = { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not withdraw request")
                }
            )
        }
    }

    fun reviewJoinRequest(request: TeamJoinRequest, decision: JoinRequestDecision) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.updateJoinRequestStatus(currentUserId, request.id, decision)
            _isBusy.value = false
            result.fold(
                onSuccess = {
                    val message = when (decision) {
                        JoinRequestDecision.ACCEPTED -> "Accepted ${request.applicantName} into ${request.projectTitle}"
                        JoinRequestDecision.DECLINED -> "Declined ${request.applicantName}'s request"
                        JoinRequestDecision.PENDING -> "Moved ${request.applicantName}'s request back to Pending"
                    }
                    _snackbarEvents.tryEmit(message)
                },
                onFailure = { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not update join request")
                }
            )
        }
    }

    fun createTask(
        workspaceId: String,
        title: String,
        skillTag: SkillTag,
        assigneeName: String,
        assigneeAvatarKey: String,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.createTask(
                userId = currentUserId,
                workspaceId = workspaceId,
                title = title,
                skillTag = skillTag,
                assigneeName = assigneeName,
                assigneeAvatarKey = assigneeAvatarKey
            )
            _isBusy.value = false
            result.fold(
                onSuccess = {
                    _snackbarEvents.tryEmit("Task added to workspace")
                    onComplete()
                },
                onFailure = { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not add task")
                }
            )
        }
    }

    fun toggleTaskDone(task: WorkspaceTask) {
        val currentStatus = TaskStatus.fromRaw(task.status)
        val nextStatus = if (currentStatus == TaskStatus.DONE) TaskStatus.TODO else TaskStatus.DONE
        viewModelScope.launch {
            val result = repository.updateTaskStatus(currentUserId, task.id, nextStatus)
            result.onSuccess {
                if (nextStatus == TaskStatus.DONE) {
                    _snackbarEvents.tryEmit("Nice work shipping that!")
                }
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not update task")
            }
        }
    }

    fun moveTaskStatus(task: WorkspaceTask, newStatus: TaskStatus) {
        viewModelScope.launch {
            val result = repository.updateTaskStatus(currentUserId, task.id, newStatus)
            result.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not update task status")
            }
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            val result = repository.deleteTask(currentUserId, taskId)
            result.fold(
                onSuccess = { _snackbarEvents.tryEmit("Task removed") },
                onFailure = { err -> _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not delete task") }
            )
        }
    }

    fun sendTeamMessage(
        workspaceId: String,
        senderName: String,
        senderAvatarKey: String,
        body: String,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val result = repository.sendTeamMessage(
                userId = currentUserId,
                workspaceId = workspaceId,
                senderName = senderName,
                senderAvatarKey = senderAvatarKey,
                body = body
            )
            result.fold(
                onSuccess = { onComplete() },
                onFailure = { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "Message failed to send")
                }
            )
        }
    }

    fun submitPeerRating(
        workspaceId: String,
        teammateName: String,
        skillUtilization: Int,
        teamwork: Int,
        performance: Int,
        workspaceWrappedAlready: Boolean,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.submitPeerRating(
                userId = currentUserId,
                workspaceId = workspaceId,
                teammateName = teammateName,
                skillUtilization = skillUtilization,
                teamwork = teamwork,
                performance = performance,
                markWorkspaceWrappedUp = true,
                workspaceWrappedAlready = workspaceWrappedAlready
            )
            _isBusy.value = false
            result.fold(
                onSuccess = {
                    _snackbarEvents.tryEmit("Anonymous rating submitted for $teammateName")
                    onComplete()
                },
                onFailure = { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not submit rating")
                }
            )
        }
    }

    fun requestMentorship(
        mentor: MentorProfile,
        projectName: String,
        note: String,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.requestMentorship(currentUserId, mentor.id, projectName, note)
            _isBusy.value = false
            result.fold(
                onSuccess = {
                    _snackbarEvents.tryEmit("Mentorship requested from ${mentor.name}")
                    onComplete()
                },
                onFailure = { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not request mentorship")
                }
            )
        }
    }

    fun withdrawMentorshipRequest(mentor: MentorProfile) {
        viewModelScope.launch {
            val result = repository.withdrawMentorshipRequest(currentUserId, mentor.id)
            result.fold(
                onSuccess = { _snackbarEvents.tryEmit("Request withdrawn") },
                onFailure = { err -> _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not withdraw request") }
            )
        }
    }

    fun updateMentorProfile(
        fullName: String,
        roleTitle: String,
        organization: String,
        topicsCsv: String,
        headline: String,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val topics = topicsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            val result = repository.updateMentorProfile(
                userId = currentUserId,
                fullName = fullName,
                roleTitle = roleTitle,
                organization = organization,
                topics = topics,
                headline = headline
            )
            _isBusy.value = false
            result.fold(
                onSuccess = {
                    _snackbarEvents.tryEmit("Mentor profile updated")
                    onComplete()
                },
                onFailure = { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not update mentor profile")
                }
            )
        }
    }

    fun reviewMentorRequest(
        request: MentorReviewRequest,
        newStatus: MentorReviewStatus,
        feedback: String = request.mentorFeedback,
        logToPortfolio: Boolean = false,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.updateMentorReviewRequest(
                userId = currentUserId,
                request = request,
                newStatus = newStatus,
                feedback = feedback,
                logToPortfolio = logToPortfolio
            )
            _isBusy.value = false
            result.fold(
                onSuccess = {
                    val msg = when (newStatus) {
                        MentorReviewStatus.ACCEPTED -> "Accepted review for ${request.projectTitle}"
                        MentorReviewStatus.COMPLETED -> if (logToPortfolio) {
                            "Review completed & logged to Portfolio"
                        } else {
                            "Feedback saved for ${request.projectTitle}"
                        }
                        MentorReviewStatus.DECLINED -> "Declined ${request.studentName}'s request"
                        MentorReviewStatus.PENDING -> "Moved ${request.projectTitle} back to Pending"
                    }
                    _snackbarEvents.tryEmit(msg)
                    onComplete()
                },
                onFailure = { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not update review request")
                }
            )
        }
    }

    fun offerGuidanceForProject(
        project: ExploreProject,
        note: String,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.offerGuidanceForProject(currentUserId, project, note)
            _isBusy.value = false
            result.fold(
                onSuccess = {
                    _snackbarEvents.tryEmit("Added ${project.title} to Review Requests")
                    onComplete()
                },
                onFailure = { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not offer guidance")
                }
            )
        }
    }

    fun addPortfolioProject(
        title: String,
        role: String,
        completedDateLabel: String,
        summary: String,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.addPortfolioProject(currentUserId, title, role, completedDateLabel, summary)
            _isBusy.value = false
            result.fold(
                onSuccess = {
                    _snackbarEvents.tryEmit("Added $title to Portfolio")
                    onComplete()
                },
                onFailure = { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not add portfolio entry")
                }
            )
        }
    }

    fun deletePortfolioProject(portfolioId: String, title: String) {
        viewModelScope.launch {
            val result = repository.deletePortfolioProject(currentUserId, portfolioId)
            result.fold(
                onSuccess = { _snackbarEvents.tryEmit("Removed $title from Portfolio") },
                onFailure = { err -> _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not remove entry") }
            )
        }
    }
}
