package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.MentorReviewRequest
import com.example.data.model.MentorReviewStatus
import com.example.ui.components.AvatarImage
import com.example.ui.components.KolamSymmetryArtwork
import com.example.ui.components.RangoliDotLatticeDivider
import com.example.ui.components.nexusBannerBrush
import com.example.ui.theme.NexusTheme
import com.example.ui.viewmodel.UiState

private enum class ReviewFilter(val label: String, val status: MentorReviewStatus?) {
    ALL("All", null),
    PENDING("Pending", MentorReviewStatus.PENDING),
    IN_REVIEW("In Review", MentorReviewStatus.ACCEPTED),
    COMPLETED("Completed", MentorReviewStatus.COMPLETED),
    DECLINED("Declined", MentorReviewStatus.DECLINED)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MentorReviewRequestsScreen(
    reviewRequestsState: UiState<List<MentorReviewRequest>>,
    isBusy: Boolean,
    onUpdateReview: (
        request: MentorReviewRequest,
        newStatus: MentorReviewStatus,
        feedback: String,
        logToPortfolio: Boolean,
        onComplete: () -> Unit
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = NexusTheme.extendedColors
    var selectedFilterName by rememberSaveable { mutableStateOf(ReviewFilter.ALL.name) }
    val selectedFilter = ReviewFilter.entries.firstOrNull { it.name == selectedFilterName } ?: ReviewFilter.ALL
    var feedbackTarget by remember { mutableStateOf<MentorReviewRequest?>(null) }

    val allRequests = (reviewRequestsState as? UiState.Success)?.data.orEmpty()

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
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(nexusBannerBrush())
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.Transparent,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(modifier = Modifier.padding(16.dp)) {
                                KolamSymmetryArtwork(
                                    modifier = Modifier
                                        .size(88.dp)
                                        .align(Alignment.TopEnd)
                                        .offset(x = 18.dp, y = (-16).dp)
                                        .alpha(0.28f),
                                    starStyle = false
                                )
                                Column(
                                    modifier = Modifier.fillMaxWidth(0.84f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Review Requests",
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = ext.textPrimary
                                    )
                                    Text(
                                        text = "Guide student teams with actionable architecture feedback.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ext.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ReviewFilter.entries) { filter ->
                            val count = if (filter.status == null) {
                                allRequests.size
                            } else {
                                allRequests.count { MentorReviewStatus.fromRaw(it.status) == filter.status }
                            }
                            FilterChip(
                                selected = selectedFilter == filter,
                                onClick = { selectedFilterName = filter.name },
                                label = { Text("${filter.label} ($count)") },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("mentor_review_filter_${filter.name.lowercase()}")
                            )
                        }
                    }
                }

                item { RangoliDotLatticeDivider() }

                when (reviewRequestsState) {
                    is UiState.Loading -> {
                        item {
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
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = reviewRequestsState.message,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }

                    is UiState.Success -> {
                        val filtered = allRequests.filter { req ->
                            selectedFilter.status == null || MentorReviewStatus.fromRaw(req.status) == selectedFilter.status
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
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        KolamSymmetryArtwork(modifier = Modifier.size(48.dp))
                                        Text(
                                            text = "No requests in ${selectedFilter.label}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = ext.textPrimary
                                        )
                                        Text(
                                            text = "Check Explore to offer guidance to student teams directly.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ext.textSecondary
                                        )
                                    }
                                }
                            }
                        } else {
                            items(filtered, key = { it.id }) { req ->
                                MentorReviewRequestCard(
                                    request = req,
                                    isBusy = isBusy,
                                    onAccept = {
                                        onUpdateReview(req, MentorReviewStatus.ACCEPTED, req.mentorFeedback, false) {}
                                    },
                                    onDecline = {
                                        onUpdateReview(req, MentorReviewStatus.DECLINED, req.mentorFeedback, false) {}
                                    },
                                    onReopen = {
                                        onUpdateReview(req, MentorReviewStatus.PENDING, req.mentorFeedback, false) {}
                                    },
                                    onOpenFeedback = { feedbackTarget = req }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val target = feedbackTarget
    if (target != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var feedbackText by remember(target.id) { mutableStateOf(target.mentorFeedback) }
        var logToPortfolio by remember(target.id) {
            mutableStateOf(MentorReviewStatus.fromRaw(target.status) != MentorReviewStatus.COMPLETED)
        }
        var errorText by remember { mutableStateOf<String?>(null) }

        ModalBottomSheet(
            onDismissRequest = { feedbackTarget = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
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
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Review Feedback",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ext.textPrimary
                    )
                    IconButton(onClick = { feedbackTarget = null }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close feedback sheet",
                            tint = ext.textPrimary
                        )
                    }
                }

                Text(
                    text = "${target.projectTitle} • ${target.studentName}",
                    style = MaterialTheme.typography.titleSmall,
                    color = ext.textSecondary
                )

                OutlinedTextField(
                    value = feedbackText,
                    onValueChange = { feedbackText = it },
                    label = { Text("Actionable feedback") },
                    placeholder = { Text("Share architecture notes, risks, and next steps...") },
                    minLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.background,
                        focusedContainerColor = MaterialTheme.colorScheme.background
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mentor_feedback_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = logToPortfolio,
                        onCheckedChange = { logToPortfolio = it },
                        modifier = Modifier.testTag("log_review_to_portfolio_checkbox")
                    )
                    Text(
                        text = "Log completed review to Mentorship Portfolio",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.textPrimary
                    )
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
                        if (feedbackText.trim().length < 8) {
                            errorText = "Please share at least a short sentence of feedback."
                        } else {
                            errorText = null
                            onUpdateReview(
                                target,
                                MentorReviewStatus.COMPLETED,
                                feedbackText.trim(),
                                logToPortfolio
                            ) {
                                feedbackTarget = null
                            }
                        }
                    },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("submit_mentor_feedback_button")
                ) {
                    Text("Save Feedback & Complete")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MentorReviewRequestCard(
    request: MentorReviewRequest,
    isBusy: Boolean,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    onReopen: () -> Unit,
    onOpenFeedback: () -> Unit
) {
    val ext = NexusTheme.extendedColors
    val status = MentorReviewStatus.fromRaw(request.status)

    val (badgeBg, badgeFg) = when (status) {
        MentorReviewStatus.PENDING -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        MentorReviewStatus.ACCEPTED -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        MentorReviewStatus.COMPLETED -> ext.successContainer to ext.onSuccessContainer
        MentorReviewStatus.DECLINED -> MaterialTheme.colorScheme.surfaceVariant to ext.textSecondary
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mentor_review_card_${request.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AvatarImage(
                    avatarKey = request.studentAvatarKey,
                    contentDescription = request.studentName,
                    size = 44.dp
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = request.studentName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = ext.textPrimary
                    )
                    Text(
                        text = request.studentDegree,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textSecondary
                    )
                }
                Surface(shape = RoundedCornerShape(999.dp), color = badgeBg) {
                    Text(
                        text = status.displayLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = badgeFg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = request.projectTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = ext.textPrimary
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = request.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.textSecondary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            if (request.requestNote.isNotBlank()) {
                Text(
                    text = request.requestNote,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.textSecondary
                )
            }

            if (request.focusAreas.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    request.focusAreas.forEach { area ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        ) {
                            Text(
                                text = area,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            if (request.mentorFeedback.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ext.successContainer.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = ext.onSuccessContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Your Feedback",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = ext.onSuccessContainer
                            )
                        }
                        Text(
                            text = request.mentorFeedback,
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.onSuccessContainer
                        )
                    }
                }
            }

            when (status) {
                MentorReviewStatus.PENDING -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDecline,
                            enabled = !isBusy,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("decline_review_${request.id}")
                        ) {
                            Text("Decline")
                        }
                        Button(
                            onClick = onAccept,
                            enabled = !isBusy,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("accept_review_${request.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RateReview,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Accept")
                        }
                    }
                }

                MentorReviewStatus.ACCEPTED -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDecline,
                            enabled = !isBusy,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("decline_active_review_${request.id}")
                        ) {
                            Text("Decline")
                        }
                        Button(
                            onClick = onOpenFeedback,
                            enabled = !isBusy,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("add_feedback_${request.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EditNote,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Feedback & Complete")
                        }
                    }
                }

                MentorReviewStatus.COMPLETED, MentorReviewStatus.DECLINED -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        if (status == MentorReviewStatus.COMPLETED) {
                            TextButton(
                                onClick = onOpenFeedback,
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Edit Feedback")
                            }
                        }
                        TextButton(
                            onClick = onReopen,
                            enabled = !isBusy,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("reopen_review_${request.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Replay,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Reopen")
                        }
                    }
                }
            }
        }
    }
}
