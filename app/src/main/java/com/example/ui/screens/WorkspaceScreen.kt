package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.model.SkillTag
import com.example.data.model.TaskStatus
import com.example.data.model.WorkspaceProject
import com.example.data.model.WorkspaceTask
import com.example.ui.components.AvatarImage
import com.example.ui.components.KolamSymmetryArtwork
import com.example.ui.components.RangoliDotLatticeDivider
import com.example.ui.theme.NexusTheme
import com.example.ui.viewmodel.UiState

private enum class WorkspaceTab(val label: String) {
    TASKS("Tasks"),
    TEAM_MENTOR("Team & Mentor"),
    BRIEF("Brief")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WorkspaceScreen(
    workspacesState: UiState<List<WorkspaceProject>>,
    tasksState: UiState<List<WorkspaceTask>>,
    isBusy: Boolean,
    onOpenChat: (workspaceId: String, title: String) -> Unit,
    onOpenWrapUp: (workspace: WorkspaceProject) -> Unit,
    onToggleTaskDone: (WorkspaceTask) -> Unit,
    onMoveTaskStatus: (WorkspaceTask, TaskStatus) -> Unit,
    onDeleteTask: (String) -> Unit,
    onCreateTask: (workspaceId: String, title: String, skillTag: SkillTag, assigneeName: String, assigneeAvatarKey: String, () -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = NexusTheme.extendedColors
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedSkillFilter by rememberSaveable { mutableStateOf("All") }
    var todoExpanded by rememberSaveable { mutableStateOf(true) }
    var inProgressExpanded by rememberSaveable { mutableStateOf(true) }
    var doneExpanded by rememberSaveable { mutableStateOf(true) }
    var showCreateTaskSheet by remember { mutableStateOf(false) }
    var selectedTaskForAction by remember { mutableStateOf<WorkspaceTask?>(null) }

    val activeWorkspace = (workspacesState as? UiState.Success)?.data?.firstOrNull()
        ?: WorkspaceProject(
            id = "krishimitra_ai",
            title = "KrishiMitra AI",
            statusLabel = "Team Formed (4/4)",
            brief = "KrishiMitra AI helps smallholder farmers diagnose cotton and wheat leaf diseases offline with regional voice guidance.",
            filledSlots = 4L,
            totalSlots = 4L
        )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
        ) {
            // Top Surface Header
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    KolamSymmetryArtwork(
                        modifier = Modifier
                            .size(84.dp)
                            .align(Alignment.TopEnd)
                            .offset(x = 16.dp, y = (-16).dp)
                            .alpha(0.16f)
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = activeWorkspace.title,
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = ext.textPrimary
                                )
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = ext.successContainer
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Groups,
                                            contentDescription = null,
                                            tint = ext.onSuccessContainer,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = activeWorkspace.statusLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.onSuccessContainer
                                        )
                                    }
                                }
                            }

                            FilledTonalButton(
                                onClick = { onOpenChat(activeWorkspace.id, activeWorkspace.title) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("open_e2e_chat_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("E2E Chat")
                            }
                        }

                        // Segmented 3-Tab Switcher
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                WorkspaceTab.entries.forEachIndexed { idx, tab ->
                                    val active = selectedTab == idx
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(40.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { selectedTab = idx }
                                            .testTag("workspace_tab_${tab.name.lowercase()}"),
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (active) MaterialTheme.colorScheme.surface else androidx.compose.ui.graphics.Color.Transparent,
                                        shadowElevation = if (active) 1.dp else 0.dp
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = tab.label,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (active) MaterialTheme.colorScheme.primary else ext.textSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (WorkspaceTab.entries[selectedTab]) {
                    WorkspaceTab.TASKS -> {
                        item {
                            val chipOptions = listOf("All", "Kotlin", "ML", "UI/UX")
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                chipOptions.forEach { skill ->
                                    val selected = selectedSkillFilter == skill
                                    FilterChip(
                                        selected = selected,
                                        onClick = { selectedSkillFilter = skill },
                                        label = { Text(skill) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                            containerColor = MaterialTheme.colorScheme.surface,
                                            labelColor = ext.textPrimary
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = selected,
                                            borderColor = MaterialTheme.colorScheme.outline
                                        )
                                    )
                                }
                            }
                        }

                        item { RangoliDotLatticeDivider() }

                        when (tasksState) {
                            UiState.Loading -> {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(32.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator()
                                    }
                                }
                            }
                            is UiState.Error -> {
                                item {
                                    Text(
                                        text = tasksState.message,
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                            is UiState.Success -> {
                                val filtered = tasksState.data.filter { task ->
                                    selectedSkillFilter == "All" || task.skillTag.equals(selectedSkillFilter, ignoreCase = true)
                                }
                                val todoTasks = filtered.filter { TaskStatus.fromRaw(it.status) == TaskStatus.TODO }
                                val inProgressTasks = filtered.filter { TaskStatus.fromRaw(it.status) == TaskStatus.IN_PROGRESS }
                                val doneTasks = filtered.filter { TaskStatus.fromRaw(it.status) == TaskStatus.DONE }

                                item {
                                    CollapsibleTaskGroup(
                                        title = "To Do",
                                        tasks = todoTasks,
                                        expanded = todoExpanded,
                                        onToggleExpand = { todoExpanded = !todoExpanded },
                                        onToggleDone = onToggleTaskDone,
                                        onTaskClick = { selectedTaskForAction = it }
                                    )
                                }
                                item {
                                    CollapsibleTaskGroup(
                                        title = "In Progress",
                                        tasks = inProgressTasks,
                                        expanded = inProgressExpanded,
                                        onToggleExpand = { inProgressExpanded = !inProgressExpanded },
                                        onToggleDone = onToggleTaskDone,
                                        onTaskClick = { selectedTaskForAction = it }
                                    )
                                }
                                item {
                                    CollapsibleTaskGroup(
                                        title = "Done",
                                        tasks = doneTasks,
                                        expanded = doneExpanded,
                                        onToggleExpand = { doneExpanded = !doneExpanded },
                                        onToggleDone = onToggleTaskDone,
                                        onTaskClick = { selectedTaskForAction = it }
                                    )
                                }
                            }
                        }
                    }

                    WorkspaceTab.TEAM_MENTOR -> {
                        item {
                            TeammateCard(
                                name = "Priya Patel",
                                role = "UI/UX Designer",
                                avatarKey = "priya",
                                actionLabel = if (activeWorkspace.wrappedUp) "Reviewed" else "Wrap Up",
                                onActionClick = { onOpenWrapUp(activeWorkspace) }
                            )
                        }
                        item {
                            TeammateCard(
                                name = "Rohan Verma",
                                role = "ML Engineer",
                                avatarKey = "rohan",
                                actionLabel = null,
                                onActionClick = {}
                            )
                        }
                        item {
                            TeammateCard(
                                name = "Aarav Sharma",
                                role = "Android Lead (You)",
                                avatarKey = "aarav",
                                actionLabel = null,
                                onActionClick = {}
                            )
                        }
                        item { RangoliDotLatticeDivider() }
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    AvatarImage(
                                        avatarKey = "ananya",
                                        contentDescription = "Ananya Deshmukh",
                                        size = 44.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "Ananya Deshmukh",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = ext.textPrimary
                                            )
                                            Icon(
                                                imageVector = Icons.Rounded.Verified,
                                                contentDescription = "Verified mentor",
                                                tint = ext.success,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Text(
                                            text = "Project Mentor • Staff Android Engineer",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ext.textSecondary
                                        )
                                    }
                                }
                            }
                        }
                        item {
                            Button(
                                onClick = { onOpenWrapUp(activeWorkspace) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("wrap_up_rate_teammates_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.size(8.dp))
                                Text("Wrap Up & Rate Teammates")
                            }
                        }
                    }

                    WorkspaceTab.BRIEF -> {
                        item {
                            val totalTasks = (tasksState as? UiState.Success)?.data?.size ?: 4
                            val doneCount = (tasksState as? UiState.Success)?.data
                                ?.count { TaskStatus.fromRaw(it.status) == TaskStatus.DONE } ?: 1
                            val progress = if (totalTasks > 0) doneCount.toFloat() / totalTasks else 0f

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "Project Brief",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ext.textPrimary
                                    )
                                    Text(
                                        text = activeWorkspace.brief,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ext.textSecondary
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "Milestone Completion",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = ext.textPrimary
                                            )
                                            Text(
                                                text = "$doneCount/$totalTasks tasks done",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = ext.success
                                            )
                                        }
                                        LinearProgressIndicator(
                                            progress = { progress },
                                            color = ext.success,
                                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(8.dp)
                                                .clip(RoundedCornerShape(999.dp))
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (selectedTab == 0) {
            FloatingActionButton(
                onClick = { showCreateTaskSheet = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .testTag("add_task_fab")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Add new task"
                )
            }
        }
    }

    // Create Task Modal
    if (showCreateTaskSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var taskTitle by remember { mutableStateOf("") }
        var skillTag by remember { mutableStateOf(SkillTag.KOTLIN) }
        var assignee by remember { mutableStateOf("Aarav" to "aarav") }
        var errorText by remember { mutableStateOf<String?>(null) }
        val teamMembers = listOf(
            "Aarav" to "aarav",
            "Priya" to "priya",
            "Rohan" to "rohan"
        )

        ModalBottomSheet(
            onDismissRequest = { showCreateTaskSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "New Workspace Task",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ext.textPrimary
                )
                OutlinedTextField(
                    value = taskTitle,
                    onValueChange = { taskTitle = it },
                    label = { Text("Task title") },
                    placeholder = { Text("e.g., Wire Room offline cache") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_task_title_input")
                )
                Text(
                    text = "Skill track",
                    style = MaterialTheme.typography.titleSmall,
                    color = ext.textPrimary
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SkillTag.entries.forEach { tag ->
                        FilterChip(
                            selected = skillTag == tag,
                            onClick = { skillTag = tag },
                            label = { Text(tag.label) },
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
                Text(
                    text = "Assign to",
                    style = MaterialTheme.typography.titleSmall,
                    color = ext.textPrimary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    teamMembers.forEach { member ->
                        FilterChip(
                            selected = assignee.first == member.first,
                            onClick = { assignee = member },
                            label = { Text(member.first) },
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
                if (errorText != null) {
                    Text(
                        text = errorText.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Button(
                    onClick = {
                        if (taskTitle.isBlank()) {
                            errorText = "Please enter a task title."
                        } else {
                            errorText = null
                            onCreateTask(
                                activeWorkspace.id,
                                taskTitle,
                                skillTag,
                                assignee.first,
                                assignee.second
                            ) { showCreateTaskSheet = false }
                        }
                    },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_new_task_button")
                ) {
                    Text("Add Task")
                }
            }
        }
    }

    // Task Status / Delete Modal
    val actionTask = selectedTaskForAction
    if (actionTask != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selectedTaskForAction = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = actionTask.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = ext.textPrimary
                )
                Text(
                    text = "Move task status",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.textSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TaskStatus.entries.forEach { status ->
                        val active = TaskStatus.fromRaw(actionTask.status) == status
                        OutlinedButton(
                            onClick = {
                                onMoveTaskStatus(actionTask, status)
                                selectedTaskForAction = null
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.dp,
                                if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(status.displayLabel, maxLines = 1)
                        }
                    }
                }
                TextButton(
                    onClick = {
                        onDeleteTask(actionTask.id)
                        selectedTaskForAction = null
                    },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Delete Task", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun CollapsibleTaskGroup(
    title: String,
    tasks: List<WorkspaceTask>,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onToggleDone: (WorkspaceTask) -> Unit,
    onTaskClick: (WorkspaceTask) -> Unit
) {
    val ext = NexusTheme.extendedColors
    val chevronAngle by animateFloatAsState(
        targetValue = if (expanded) 90f else 0f,
        label = "chevron_rotation"
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onToggleExpand)
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = if (expanded) "Collapse $title" else "Expand $title",
                    tint = ext.textSecondary,
                    modifier = Modifier
                        .size(20.dp)
                        .rotate(chevronAngle)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = ext.textPrimary
                )
            }
            Text(
                text = "${tasks.size} ${if (tasks.size == 1) "task" else "tasks"}",
                style = MaterialTheme.typography.labelSmall,
                color = ext.textSecondary
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (tasks.isEmpty()) {
                    Text(
                        text = "No tasks in $title",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textSecondary,
                        modifier = Modifier.padding(start = 26.dp, bottom = 4.dp)
                    )
                } else {
                    tasks.forEach { task ->
                        val isDone = TaskStatus.fromRaw(task.status) == TaskStatus.DONE
                        val tagContainerColor = when {
                            isDone -> ext.successContainer
                            task.skillTag == "UI/UX" -> MaterialTheme.colorScheme.secondaryContainer
                            else -> MaterialTheme.colorScheme.primaryContainer
                        }
                        val tagTextColor = when {
                            isDone -> ext.onSuccessContainer
                            task.skillTag == "UI/UX" -> MaterialTheme.colorScheme.onSecondaryContainer
                            else -> MaterialTheme.colorScheme.onPrimaryContainer
                        }

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onTaskClick(task) }
                                .testTag("task_card_${task.id}"),
                            shape = RoundedCornerShape(16.dp),
                            color = if (isDone) {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Checkbox(
                                    checked = isDone,
                                    onCheckedChange = { onToggleDone(task) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = ext.success,
                                        checkmarkColor = ext.onSuccess
                                    ),
                                    modifier = Modifier.testTag("task_checkbox_${task.id}")
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isDone) ext.textSecondary else ext.textPrimary,
                                        textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = tagContainerColor
                                    ) {
                                        Text(
                                            text = task.skillTag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = tagTextColor,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                AvatarImage(
                                    avatarKey = task.assigneeAvatarKey,
                                    contentDescription = "Assigned to ${task.assigneeName}",
                                    size = 32.dp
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
private fun TeammateCard(
    name: String,
    role: String,
    avatarKey: String,
    actionLabel: String?,
    onActionClick: () -> Unit
) {
    val ext = NexusTheme.extendedColors
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AvatarImage(avatarKey = avatarKey, contentDescription = name, size = 40.dp)
                Column {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleSmall,
                        color = ext.textPrimary
                    )
                    Text(
                        text = role,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textSecondary
                    )
                }
            }
            if (actionLabel != null) {
                FilledTonalButton(
                    onClick = onActionClick,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(actionLabel, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
