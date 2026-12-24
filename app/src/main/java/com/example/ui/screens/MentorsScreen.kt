package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.MentorProfile
import com.example.data.model.MentorRequestStatus
import com.example.ui.components.AvatarImage
import com.example.ui.components.KolamSymmetryArtwork
import com.example.ui.components.RangoliDotLatticeDivider
import com.example.ui.components.nexusBannerBrush
import com.example.ui.theme.NexusTheme
import com.example.ui.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MentorsScreen(
    mentorsState: UiState<List<MentorProfile>>,
    activeWorkspaceTitle: String,
    isBusy: Boolean,
    onRequestMentorship: (MentorProfile, String, String, () -> Unit) -> Unit,
    onWithdrawRequest: (MentorProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = NexusTheme.extendedColors
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedMentorForRequest by remember { mutableStateOf<MentorProfile?>(null) }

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
                // Kolam-accented Mentors Header Banner
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(nexusBannerBrush())
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = androidx.compose.ui.graphics.Color.Transparent,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Mentors",
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = ext.textPrimary
                                    )
                                    Text(
                                        text = "1-on-1 guidance from Indian tech leads",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.textSecondary
                                    )
                                }
                                KolamSymmetryArtwork(
                                    modifier = Modifier.size(48.dp),
                                    starStyle = true
                                )
                            }
                        }
                    }
                }

                // Segmented 2-Tab Toggle
                item {
                    val requestsCount = (mentorsState as? UiState.Success)?.data?.count {
                        MentorRequestStatus.fromRaw(it.requestStatus) != MentorRequestStatus.NONE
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
                            MentorTabButton(
                                selected = selectedTab == 0,
                                icon = Icons.Rounded.PersonSearch,
                                label = "Find Mentors",
                                onClick = { selectedTab = 0 },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tab_find_mentors")
                            )
                            MentorTabButton(
                                selected = selectedTab == 1,
                                icon = Icons.Rounded.Inbox,
                                label = if (requestsCount > 0) "Requests ($requestsCount)" else "Requests",
                                onClick = { selectedTab = 1 },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tab_mentor_requests")
                            )
                        }
                    }
                }

                item { RangoliDotLatticeDivider() }

                when (mentorsState) {
                    UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(36.dp),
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
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = mentorsState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }
                    is UiState.Success -> {
                        if (selectedTab == 0) {
                            items(mentorsState.data, key = { it.id }) { mentor ->
                                MentorDirectoryCard(
                                    mentor = mentor,
                                    onRequestClick = { selectedMentorForRequest = mentor },
                                    onWithdrawClick = { onWithdrawRequest(mentor) }
                                )
                            }
                        } else {
                            val activeRequests = mentorsState.data.filter {
                                MentorRequestStatus.fromRaw(it.requestStatus) != MentorRequestStatus.NONE
                            }
                            if (activeRequests.isEmpty()) {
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
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            KolamSymmetryArtwork(
                                                modifier = Modifier.size(64.dp),
                                                starStyle = true
                                            )
                                            Text(
                                                text = "No mentorship requests yet",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = ext.textPrimary
                                            )
                                            Text(
                                                text = "Browse verified engineers and researchers in Find Mentors to request a 1-on-1 review.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ext.textSecondary,
                                                textAlign = TextAlign.Center
                                            )
                                            Button(
                                                onClick = { selectedTab = 0 },
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.height(48.dp)
                                            ) {
                                                Text("Browse Mentors")
                                            }
                                        }
                                    }
                                }
                            } else {
                                items(activeRequests, key = { "req_${it.id}" }) { mentor ->
                                    MentorRequestItemCard(
                                        mentor = mentor,
                                        onWithdrawClick = { onWithdrawRequest(mentor) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Request Mentorship Modal Sheet
    val targetMentor = selectedMentorForRequest
    if (targetMentor != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var projectName by remember { mutableStateOf(activeWorkspaceTitle.ifBlank { "KrishiMitra AI" }) }
        var note by remember { mutableStateOf("") }
        var errorText by remember { mutableStateOf<String?>(null) }

        ModalBottomSheet(
            onDismissRequest = { selectedMentorForRequest = null },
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
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AvatarImage(
                        avatarKey = targetMentor.avatarKey,
                        contentDescription = targetMentor.name,
                        size = 48.dp
                    )
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = targetMentor.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = ext.textPrimary
                            )
                            if (targetMentor.verified) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = "Verified mentor",
                                    tint = ext.success,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Text(
                            text = targetMentor.roleAndOrg,
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.textSecondary
                        )
                    }
                }

                OutlinedTextField(
                    value = projectName,
                    onValueChange = { projectName = it },
                    label = { Text("Project name") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.background,
                        focusedContainerColor = MaterialTheme.colorScheme.background
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mentor_request_project_input")
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("What feedback do you need?") },
                    placeholder = { Text("Architecture review, TFLite quantization, or pitch prep...") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.background,
                        focusedContainerColor = MaterialTheme.colorScheme.background
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mentor_request_note_input")
                )

                if (errorText != null) {
                    Text(
                        text = errorText.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Button(
                    onClick = {
                        if (projectName.isBlank()) {
                            errorText = "Please enter the project name."
                        } else {
                            errorText = null
                            onRequestMentorship(
                                targetMentor,
                                projectName.trim(),
                                note.trim().ifBlank { "1-on-1 project architecture review" }
                            ) {
                                selectedMentorForRequest = null
                            }
                        }
                    },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("send_mentor_request_button")
                ) {
                    Text("Send Mentorship Request")
                }
            }
        }
    }
}

@Composable
private fun MentorTabButton(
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MentorDirectoryCard(
    mentor: MentorProfile,
    onRequestClick: () -> Unit,
    onWithdrawClick: () -> Unit
) {
    val ext = NexusTheme.extendedColors
    val reqStatus = MentorRequestStatus.fromRaw(mentor.requestStatus)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mentor_card_${mentor.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AvatarImage(
                    avatarKey = mentor.avatarKey,
                    contentDescription = mentor.name,
                    size = 48.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = mentor.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = ext.textPrimary
                        )
                        if (mentor.verified) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = "Verified mentor",
                                tint = ext.success,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Text(
                        text = mentor.roleAndOrg,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textSecondary
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                mentor.topics.forEachIndexed { idx, topic ->
                    val isPrimary = idx == 0
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isPrimary) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    ) {
                        Text(
                            text = topic,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isPrimary) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                ext.textPrimary
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            when (reqStatus) {
                MentorRequestStatus.NONE -> {
                    Button(
                        onClick = onRequestClick,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("request_mentorship_button_${mentor.id}")
                    ) {
                        Text("Request Mentorship")
                    }
                }
                MentorRequestStatus.PENDING -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "Pending • ${mentor.requestProjectName.ifBlank { "Review" }}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    maxLines = 1
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = onWithdrawClick,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("withdraw_mentorship_button_${mentor.id}")
                        ) {
                            Text("Withdraw")
                        }
                    }
                }
                MentorRequestStatus.ACCEPTED -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ext.successContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Mentor Matched • ${mentor.requestProjectName}",
                                style = MaterialTheme.typography.labelLarge,
                                color = ext.onSuccessContainer
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MentorRequestItemCard(
    mentor: MentorProfile,
    onWithdrawClick: () -> Unit
) {
    val ext = NexusTheme.extendedColors
    val reqStatus = MentorRequestStatus.fromRaw(mentor.requestStatus)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    AvatarImage(
                        avatarKey = mentor.avatarKey,
                        contentDescription = mentor.name,
                        size = 40.dp
                    )
                    Column {
                        Text(
                            text = mentor.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = ext.textPrimary
                        )
                        Text(
                            text = mentor.requestProjectName.ifBlank { "Project review" },
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.textSecondary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (reqStatus == MentorRequestStatus.ACCEPTED) {
                        ext.successContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    }
                ) {
                    Text(
                        text = reqStatus.displayLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (reqStatus == MentorRequestStatus.ACCEPTED) {
                            ext.onSuccessContainer
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            if (mentor.requestNote.isNotBlank()) {
                Text(
                    text = mentor.requestNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.textSecondary
                )
            }

            if (reqStatus == MentorRequestStatus.PENDING) {
                OutlinedButton(
                    onClick = onWithdrawClick,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .align(Alignment.End)
                        .height(48.dp)
                ) {
                    Text("Withdraw Request")
                }
            }
        }
    }
}
