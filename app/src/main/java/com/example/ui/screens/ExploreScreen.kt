package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.HowToReg
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.data.model.ExploreProject
import com.example.data.model.JoinRequestDecision
import com.example.data.model.JoinStatus
import com.example.data.model.ProjectCategory
import com.example.data.model.TeamJoinRequest
import com.example.ui.components.KolamSymmetryArtwork
import com.example.ui.components.RangoliDotLatticeDivider
import com.example.ui.components.nexusBannerBrush
import com.example.ui.theme.NexusTheme
import com.example.ui.viewmodel.UiState

private enum class ExploreFilter(val label: String) {
    AI_PICKS("AI Picks"),
    ALL("All"),
    HACKATHON("Hackathon"),
    ACADEMIC("Academic"),
    OPEN_SOURCE("Open Source")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExploreScreen(
    projectsState: UiState<List<ExploreProject>>,
    joinRequestsState: UiState<List<TeamJoinRequest>>,
    isBusy: Boolean,
    onRequestJoin: (ExploreProject, String, () -> Unit) -> Unit,
    onWithdrawOutgoingJoin: (ExploreProject) -> Unit,
    onReviewJoinRequest: (TeamJoinRequest, JoinRequestDecision) -> Unit,
    onCreateProject: (String, ProjectCategory, String, Int, String, String, () -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = NexusTheme.extendedColors
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var activeFilter by rememberSaveable { mutableStateOf(ExploreFilter.AI_PICKS) }
    var activeJoinReqFilter by rememberSaveable { mutableStateOf(JoinRequestFilter.ALL) }
    var selectedProjectForJoin by remember { mutableStateOf<ExploreProject?>(null) }
    var showCreateProjectSheet by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Kolam-accented Discovery Header Banner
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = androidx.compose.ui.graphics.Color.Transparent,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(nexusBannerBrush())
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Explore",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = ext.textPrimary
                                )
                                Text(
                                    text = "Ready to team up? Find verified student crews.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.textSecondary
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                KolamSymmetryArtwork(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .alpha(0.75f)
                                )
                                IconButton(
                                    onClick = { showCreateProjectSheet = true },
                                    modifier = Modifier.testTag("create_project_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Post open team project",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                // Segmented Tab Toggle: Discover | Join Requests
                item(key = "explore_segmented_tabs") {
                    val pendingJoinCount = (joinRequestsState as? UiState.Success)?.data?.count {
                        JoinRequestDecision.fromRaw(it.status) == JoinRequestDecision.PENDING
                    } ?: 0

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ExploreTabButton(
                                selected = selectedTab == 0,
                                icon = Icons.Rounded.Explore,
                                label = "Discover",
                                onClick = { selectedTab = 0 },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tab_explore_discover")
                            )
                            ExploreTabButton(
                                selected = selectedTab == 1,
                                icon = Icons.Rounded.HowToReg,
                                label = if (pendingJoinCount > 0) "Join Requests ($pendingJoinCount)" else "Join Requests",
                                onClick = { selectedTab = 1 },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tab_explore_join_requests")
                            )
                        }
                    }
                }

                if (selectedTab == 1) {
                    joinRequestsTabItems(
                        joinRequestsState = joinRequestsState,
                        projectsState = projectsState,
                        activeFilter = activeJoinReqFilter,
                        isBusy = isBusy,
                        onFilterSelected = { activeJoinReqFilter = it },
                        onReviewRequest = onReviewJoinRequest,
                        onWithdrawOutgoing = onWithdrawOutgoingJoin,
                        onSwitchToDiscover = { selectedTab = 0 }
                    )
                } else {
                // Search Bar
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search projects, skills, or colleges...") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = ext.textSecondary
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Clear,
                                        contentDescription = "Clear search"
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("explore_search_input")
                    )
                }

                // Filter Chips
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ExploreFilter.entries.forEach { filter ->
                            val selected = activeFilter == filter
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    activeFilter = if (selected && filter != ExploreFilter.ALL) {
                                        ExploreFilter.ALL
                                    } else {
                                        filter
                                    }
                                },
                                label = {
                                    Text(
                                        text = filter.label,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                leadingIcon = if (filter == ExploreFilter.AI_PICKS) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else null,
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    labelColor = ext.textPrimary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier.testTag("explore_filter_${filter.name.lowercase()}")
                            )
                        }
                    }
                }

                item { RangoliDotLatticeDivider() }

                when (projectsState) {
                    UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                    is UiState.Error -> {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.error.copy(alpha = 0.08f)
                            ) {
                                Text(
                                    text = projectsState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }
                    is UiState.Success -> {
                        val query = searchQuery.trim().lowercase()
                        val filtered = projectsState.data.filter { project ->
                            val matchesFilter = when (activeFilter) {
                                ExploreFilter.ALL -> true
                                ExploreFilter.AI_PICKS -> project.aiPick
                                ExploreFilter.HACKATHON -> project.category.equals("Hackathon", ignoreCase = true)
                                ExploreFilter.ACADEMIC -> project.category.equals("Academic", ignoreCase = true)
                                ExploreFilter.OPEN_SOURCE -> project.category.equals("Open Source", ignoreCase = true)
                            }
                            val matchesQuery = query.isEmpty() ||
                                project.title.lowercase().contains(query) ||
                                project.eventLabel.lowercase().contains(query) ||
                                project.summary.lowercase().contains(query) ||
                                project.openRoles.any { it.lowercase().contains(query) } ||
                                project.matchedSkills.any { it.lowercase().contains(query) }
                            matchesFilter && matchesQuery
                        }

                        if (filtered.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        KolamSymmetryArtwork(modifier = Modifier.size(64.dp))
                                        Text(
                                            text = "No matching teams found",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = ext.textPrimary
                                        )
                                        Text(
                                            text = "Try clearing a filter or searching another skill to discover open student teams.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ext.textSecondary,
                                            textAlign = TextAlign.Center
                                        )
                                        FilledTonalButton(
                                            onClick = {
                                                searchQuery = ""
                                                activeFilter = ExploreFilter.ALL
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.testTag("clear_explore_filters_button")
                                        ) {
                                            Text("Clear Filters")
                                        }
                                    }
                                }
                            }
                        } else {
                            items(filtered, key = { it.id }) { project ->
                                ExploreProjectCard(
                                    project = project,
                                    onClick = { selectedProjectForJoin = project },
                                    onRequestJoinClick = { selectedProjectForJoin = project }
                                )
                            }
                        }
                    }
                }
                }
            }
        }
    }

    // Join Request / Project Detail Sheet
    val joinTarget = selectedProjectForJoin
    if (joinTarget != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var chosenRole by remember(joinTarget.id) {
            mutableStateOf(joinTarget.openRoles.firstOrNull() ?: "Contributor")
        }
        val currentStatus = JoinStatus.fromRaw(joinTarget.joinStatus)

        ModalBottomSheet(
            onDismissRequest = { selectedProjectForJoin = null },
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = joinTarget.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = ext.textPrimary
                        )
                        Text(
                            text = "${joinTarget.category} • ${joinTarget.eventLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.textSecondary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = "${joinTarget.filledSlots}/${joinTarget.totalSlots} filled",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = joinTarget.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.textSecondary
                )

                Text(
                    text = "Select role to apply for",
                    style = MaterialTheme.typography.titleSmall,
                    color = ext.textPrimary
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    joinTarget.openRoles.forEach { role ->
                        val isSelected = chosenRole == role
                        FilterChip(
                            selected = isSelected,
                            onClick = { chosenRole = role },
                            label = { Text(role) },
                            shape = RoundedCornerShape(12.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }

                if (currentStatus == JoinStatus.OPEN) {
                    Button(
                        onClick = {
                            onRequestJoin(joinTarget, chosenRole) {
                                selectedProjectForJoin = null
                            }
                        },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("confirm_join_project_button")
                    ) {
                        Text("Send Request as $chosenRole")
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ext.successContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = ext.onSuccessContainer
                            )
                            Text(
                                text = if (currentStatus == JoinStatus.REQUESTED) {
                                    "Request sent for ${joinTarget.requestedRole.ifBlank { "team" }}! Team lead will respond soon."
                                } else {
                                    "You are leading this project team."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.onSuccessContainer
                            )
                        }
                    }
                }
            }
        }
    }

    // Create Project Sheet
    if (showCreateProjectSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var title by remember { mutableStateOf("") }
        var category by remember { mutableStateOf(ProjectCategory.HACKATHON) }
        var eventLabel by remember { mutableStateOf("") }
        var slotsText by remember { mutableIntStateOf(4) }
        var rolesCsv by remember { mutableStateOf("Android Dev, UI/UX Designer") }
        var summary by remember { mutableStateOf("") }
        var formError by remember { mutableStateOf<String?>(null) }

        ModalBottomSheet(
            onDismissRequest = { showCreateProjectSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Post Open Team Project",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ext.textPrimary
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Project name") },
                    placeholder = { Text("e.g., CampusPulse AI") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ProjectCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label) },
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = eventLabel,
                    onValueChange = { eventLabel = it },
                    label = { Text("Hackathon or track") },
                    placeholder = { Text("e.g., Smart India Hackathon '26") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total team size: $slotsText members",
                        style = MaterialTheme.typography.titleSmall,
                        color = ext.textPrimary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { if (slotsText > 2) slotsText-- },
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("-") }
                        OutlinedButton(
                            onClick = { if (slotsText < 10) slotsText++ },
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("+") }
                    }
                }

                OutlinedTextField(
                    value = rolesCsv,
                    onValueChange = { rolesCsv = it },
                    label = { Text("Open roles (comma-separated)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = { Text("Short brief") },
                    placeholder = { Text("What are you building and who should join?") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (formError != null) {
                    Text(
                        text = formError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Button(
                    onClick = {
                        when {
                            title.isBlank() -> formError = "Enter a project name."
                            eventLabel.isBlank() -> formError = "Enter a hackathon, college, or track name."
                            rolesCsv.isBlank() -> formError = "Add at least one open role."
                            summary.isBlank() -> formError = "Add a short brief for prospective teammates."
                            else -> {
                                formError = null
                                onCreateProject(title, category, eventLabel, slotsText, rolesCsv, summary) {
                                    showCreateProjectSheet = false
                                }
                            }
                        }
                    },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Publish Team Card")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExploreProjectCard(
    project: ExploreProject,
    onClick: () -> Unit,
    onRequestJoinClick: () -> Unit
) {
    val ext = NexusTheme.extendedColors
    val joinStatus = JoinStatus.fromRaw(project.joinStatus)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("explore_card_${project.id}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = project.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = ext.textPrimary
                    )
                    Text(
                        text = "${project.category} • ${project.eventLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textSecondary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = "${project.filledSlots}/${project.totalSlots} filled",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                            append("Open roles: ")
                        }
                        append(project.openRoles.joinToString(", "))
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.textPrimary
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    project.matchedSkills.forEach { skillLabel ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ext.successContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = null,
                                    tint = ext.onSuccessContainer,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = skillLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.onSuccessContainer
                                )
                            }
                        }
                    }
                }
            }

            when (joinStatus) {
                JoinStatus.OPEN -> {
                    Button(
                        onClick = onRequestJoinClick,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("request_join_btn_${project.id}")
                    ) {
                        Text(
                            text = "Request to Join",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
                JoinStatus.REQUESTED -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ext.successContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp, horizontal = 16.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = ext.onSuccessContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = "Requested • ${project.requestedRole.ifBlank { "Member" }}",
                                style = MaterialTheme.typography.labelLarge,
                                color = ext.onSuccessContainer
                            )
                        }
                    }
                }
                JoinStatus.JOINED -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Your Open Project",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExploreTabButton(
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = NexusTheme.extendedColors
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = if (selected) MaterialTheme.colorScheme.surface else androidx.compose.ui.graphics.Color.Transparent,
        shadowElevation = if (selected) 1.dp else 0.dp
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else ext.textSecondary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) MaterialTheme.colorScheme.primary else ext.textSecondary,
                maxLines = 1
            )
        }
    }
}
