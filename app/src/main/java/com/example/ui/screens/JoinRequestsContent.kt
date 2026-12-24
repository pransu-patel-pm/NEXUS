package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.ExploreProject
import com.example.data.model.JoinRequestDecision
import com.example.data.model.JoinStatus
import com.example.data.model.TeamJoinRequest
import com.example.ui.components.AvatarImage
import com.example.ui.components.KolamSymmetryArtwork
import com.example.ui.components.RangoliDotLatticeDivider
import com.example.ui.theme.NexusTheme
import com.example.ui.viewmodel.UiState

enum class JoinRequestFilter(val label: String) {
    ALL("All"),
    PENDING("Pending"),
    ACCEPTED("Accepted"),
    DECLINED("Declined")
}

fun LazyListScope.joinRequestsTabItems(
    joinRequestsState: UiState<List<TeamJoinRequest>>,
    projectsState: UiState<List<ExploreProject>>,
    activeFilter: JoinRequestFilter,
    isBusy: Boolean,
    onFilterSelected: (JoinRequestFilter) -> Unit,
    onReviewRequest: (TeamJoinRequest, JoinRequestDecision) -> Unit,
    onWithdrawOutgoing: (ExploreProject) -> Unit,
    onSwitchToDiscover: () -> Unit
) {
    item(key = "join_req_filter_row") {
        val allIncoming = (joinRequestsState as? UiState.Success)?.data.orEmpty()
        val pendingCount = allIncoming.count { JoinRequestDecision.fromRaw(it.status) == JoinRequestDecision.PENDING }
        val acceptedCount = allIncoming.count { JoinRequestDecision.fromRaw(it.status) == JoinRequestDecision.ACCEPTED }
        val declinedCount = allIncoming.count { JoinRequestDecision.fromRaw(it.status) == JoinRequestDecision.DECLINED }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            JoinRequestFilter.entries.forEach { filter ->
                val count = when (filter) {
                    JoinRequestFilter.ALL -> allIncoming.size
                    JoinRequestFilter.PENDING -> pendingCount
                    JoinRequestFilter.ACCEPTED -> acceptedCount
                    JoinRequestFilter.DECLINED -> declinedCount
                }
                val selected = activeFilter == filter
                FilterChip(
                    selected = selected,
                    onClick = { onFilterSelected(filter) },
                    label = {
                        Text(
                            text = if (count > 0) "${filter.label} ($count)" else filter.label,
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        containerColor = MaterialTheme.colorScheme.surface,
                        labelColor = NexusTheme.extendedColors.textPrimary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier.testTag("join_req_filter_${filter.name.lowercase()}")
                )
            }
        }
    }

    item(key = "join_req_divider_top") { RangoliDotLatticeDivider() }

    when (joinRequestsState) {
        UiState.Loading -> {
            item(key = "join_req_loading") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 36.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
        is UiState.Error -> {
            item(key = "join_req_error") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.08f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = joinRequestsState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
        is UiState.Success -> {
            val filteredIncoming = joinRequestsState.data.filter { req ->
                when (activeFilter) {
                    JoinRequestFilter.ALL -> true
                    JoinRequestFilter.PENDING -> JoinRequestDecision.fromRaw(req.status) == JoinRequestDecision.PENDING
                    JoinRequestFilter.ACCEPTED -> JoinRequestDecision.fromRaw(req.status) == JoinRequestDecision.ACCEPTED
                    JoinRequestFilter.DECLINED -> JoinRequestDecision.fromRaw(req.status) == JoinRequestDecision.DECLINED
                }
            }

            item(key = "incoming_section_header") {
                SectionLabelRow(
                    title = "Incoming Requests",
                    subtitle = "${filteredIncoming.size} shown"
                )
            }

            if (filteredIncoming.isEmpty()) {
                item(key = "incoming_empty_state") {
                    JoinRequestsEmptyCard(
                        title = if (activeFilter == JoinRequestFilter.ALL) {
                            "No team requests yet"
                        } else {
                            "No ${activeFilter.label.lowercase()} requests"
                        },
                        subtitle = if (activeFilter == JoinRequestFilter.ALL) {
                            "When students apply to join your open projects, you can review their verified skills here."
                        } else {
                            "Switch filters or explore open teams to check other requests."
                        },
                        ctaLabel = if (activeFilter == JoinRequestFilter.ALL) "Discover Teams" else "Show All Requests",
                        onCtaClick = {
                            if (activeFilter == JoinRequestFilter.ALL) {
                                onSwitchToDiscover()
                            } else {
                                onFilterSelected(JoinRequestFilter.ALL)
                            }
                        }
                    )
                }
            } else {
                items(filteredIncoming, key = { "incoming_${it.id}" }) { request ->
                    IncomingJoinRequestCard(
                        request = request,
                        isBusy = isBusy,
                        onAccept = { onReviewRequest(request, JoinRequestDecision.ACCEPTED) },
                        onDecline = { onReviewRequest(request, JoinRequestDecision.DECLINED) },
                        onReopen = { onReviewRequest(request, JoinRequestDecision.PENDING) }
                    )
                }
            }
        }
    }

    // Outgoing Requests Section (from Discover tab "Request to Join")
    val outgoingProjects = (projectsState as? UiState.Success)?.data
        ?.filter { JoinStatus.fromRaw(it.joinStatus) == JoinStatus.REQUESTED }
        .orEmpty()

    if (outgoingProjects.isNotEmpty()) {
        item(key = "outgoing_divider") { RangoliDotLatticeDivider() }
        item(key = "outgoing_section_header") {
            SectionLabelRow(
                title = "Sent by You",
                subtitle = "${outgoingProjects.size} pending"
            )
        }
        items(outgoingProjects, key = { "outgoing_${it.id}" }) { project ->
            OutgoingJoinRequestCard(
                project = project,
                isBusy = isBusy,
                onWithdraw = { onWithdrawOutgoing(project) }
            )
        }
    }
}

@Composable
private fun SectionLabelRow(title: String, subtitle: String) {
    val ext = NexusTheme.extendedColors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = ext.textPrimary
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = ext.textSecondary
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IncomingJoinRequestCard(
    request: TeamJoinRequest,
    isBusy: Boolean,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    onReopen: () -> Unit
) {
    val ext = NexusTheme.extendedColors
    val decision = JoinRequestDecision.fromRaw(request.status)

    val statusContainer = when (decision) {
        JoinRequestDecision.PENDING -> MaterialTheme.colorScheme.secondaryContainer
        JoinRequestDecision.ACCEPTED -> ext.successContainer
        JoinRequestDecision.DECLINED -> MaterialTheme.colorScheme.surfaceVariant
    }
    val statusContent = when (decision) {
        JoinRequestDecision.PENDING -> MaterialTheme.colorScheme.onSecondaryContainer
        JoinRequestDecision.ACCEPTED -> ext.onSuccessContainer
        JoinRequestDecision.DECLINED -> ext.textSecondary
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("join_request_card_${request.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Applicant header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AvatarImage(
                    avatarKey = request.applicantAvatarKey,
                    contentDescription = request.applicantName,
                    size = 44.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = request.applicantName,
                            style = MaterialTheme.typography.titleMedium,
                            color = ext.textPrimary
                        )
                        if (request.verified) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = "Verified student",
                                tint = ext.success,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Text(
                        text = request.applicantDegree,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textSecondary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = statusContainer
                ) {
                    Text(
                        text = decision.displayLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = statusContent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Target project & role row
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Groups,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "${request.projectTitle} • ${request.requestedRole}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            // Matched skills
            if (request.matchedSkills.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    request.matchedSkills.forEach { skill ->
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
                                    text = skill,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.onSuccessContainer
                                )
                            }
                        }
                    }
                }
            }

            // Pitch note
            if (request.pitchNote.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "\"${request.pitchNote}\"",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textSecondary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }

            // Review Actions
            when (decision) {
                JoinRequestDecision.PENDING -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDecline,
                            enabled = !isBusy,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("decline_join_req_${request.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = ext.textPrimary
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = "Decline",
                                style = MaterialTheme.typography.labelLarge,
                                color = ext.textPrimary
                            )
                        }
                        Button(
                            onClick = onAccept,
                            enabled = !isBusy,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("accept_join_req_${request.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = "Accept",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
                JoinRequestDecision.ACCEPTED -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = ext.success,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Added to ${request.projectTitle}",
                                style = MaterialTheme.typography.labelMedium,
                                color = ext.success
                            )
                        }
                        TextButton(
                            onClick = onReopen,
                            enabled = !isBusy,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("reopen_join_req_${request.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Undo,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Undo")
                        }
                    }
                }
                JoinRequestDecision.DECLINED -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Cancel,
                                contentDescription = null,
                                tint = ext.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Request declined",
                                style = MaterialTheme.typography.labelMedium,
                                color = ext.textSecondary
                            )
                        }
                        TextButton(
                            onClick = onReopen,
                            enabled = !isBusy,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("reopen_join_req_${request.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Undo,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Reconsider")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OutgoingJoinRequestCard(
    project: ExploreProject,
    isBusy: Boolean,
    onWithdraw: () -> Unit
) {
    val ext = NexusTheme.extendedColors
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("outgoing_join_card_${project.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = project.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = ext.textPrimary
                    )
                }
                Text(
                    text = "Role: ${project.requestedRole.ifBlank { "Member" }} • ${project.eventLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.textSecondary
                )
            }
            OutlinedButton(
                onClick = onWithdraw,
                enabled = !isBusy,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("withdraw_outgoing_join_${project.id}")
            ) {
                Text("Withdraw")
            }
        }
    }
}

@Composable
private fun JoinRequestsEmptyCard(
    title: String,
    subtitle: String,
    ctaLabel: String,
    onCtaClick: () -> Unit
) {
    val ext = NexusTheme.extendedColors
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            KolamSymmetryArtwork(
                modifier = Modifier.size(64.dp),
                starStyle = true
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = ext.textPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = ext.textSecondary,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onCtaClick,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Text(ctaLabel)
            }
        }
    }
}
