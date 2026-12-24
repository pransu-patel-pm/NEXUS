package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.PeerRating
import com.example.data.model.WorkspaceProject
import com.example.ui.components.AvatarImage
import com.example.ui.components.RangoliDotLatticeDivider
import com.example.ui.theme.NexusTheme

private data class TeammateOption(
    val shortName: String,
    val fullName: String,
    val avatarKey: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RateTeammatesSheet(
    workspace: WorkspaceProject,
    existingRatings: List<PeerRating>,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmitRating: (
        workspaceId: String,
        teammateName: String,
        skillUtilization: Int,
        teamwork: Int,
        performance: Int,
        workspaceWrappedAlready: Boolean,
        onComplete: () -> Unit
    ) -> Unit
) {
    val ext = NexusTheme.extendedColors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val teammates = remember {
        listOf(
            TeammateOption(shortName = "Priya", fullName = "Priya Patel", avatarKey = "priya"),
            TeammateOption(shortName = "Rohan", fullName = "Rohan Verma", avatarKey = "rohan")
        )
    }

    var selectedIndex by remember { mutableIntStateOf(0) }
    val selectedTeammate = teammates[selectedIndex]

    val priorRatingForSelected = remember(existingRatings, workspace.id, selectedTeammate.fullName) {
        existingRatings.lastOrNull {
            it.workspaceId == workspace.id &&
                (it.teammateName.equals(selectedTeammate.fullName, ignoreCase = true) ||
                    it.teammateName.equals(selectedTeammate.shortName, ignoreCase = true))
        }
    }

    var skillRating by remember { mutableIntStateOf(4) }
    var teamworkRating by remember { mutableIntStateOf(5) }
    var performanceRating by remember { mutableIntStateOf(4) }

    LaunchedEffect(selectedIndex, priorRatingForSelected) {
        if (priorRatingForSelected != null) {
            skillRating = priorRatingForSelected.skillUtilization.toInt().coerceIn(1, 5)
            teamworkRating = priorRatingForSelected.teamwork.toInt().coerceIn(1, 5)
            performanceRating = priorRatingForSelected.performance.toInt().coerceIn(1, 5)
        } else {
            skillRating = 4
            teamworkRating = 5
            performanceRating = 4
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Wrap Up & Rate Teammates",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ext.textPrimary
                    )
                    Text(
                        text = "${workspace.title} • Peer Review",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textSecondary
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_rate_sheet_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close rating sheet",
                        tint = ext.textPrimary
                    )
                }
            }

            // Mint Privacy Shield Banner
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ext.successContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = ext.onSuccessContainer,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(20.dp)
                    )
                    Text(
                        text = "100% Anonymous — Individual ratings are never shown to teammates. Averages unlock only after 3+ peer reviews.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.onSuccessContainer
                    )
                }
            }

            // Teammate Tabs
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    teammates.forEachIndexed { idx, teammate ->
                        val active = idx == selectedIndex
                        val alreadyRated = existingRatings.any {
                            it.workspaceId == workspace.id &&
                                (it.teammateName.equals(teammate.fullName, ignoreCase = true) ||
                                    it.teammateName.equals(teammate.shortName, ignoreCase = true))
                        }
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedIndex = idx }
                                .testTag("rate_teammate_tab_${teammate.shortName.lowercase()}"),
                            shape = RoundedCornerShape(8.dp),
                            color = if (active) MaterialTheme.colorScheme.surface else androidx.compose.ui.graphics.Color.Transparent,
                            shadowElevation = if (active) 1.dp else 0.dp
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            ) {
                                AvatarImage(
                                    avatarKey = teammate.avatarKey,
                                    contentDescription = null,
                                    size = 24.dp
                                )
                                Spacer(modifier = Modifier.size(8.dp))
                                Text(
                                    text = teammate.shortName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) MaterialTheme.colorScheme.primary else ext.textSecondary
                                )
                                if (alreadyRated) {
                                    Spacer(modifier = Modifier.size(4.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Rated",
                                        tint = ext.success,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            RangoliDotLatticeDivider()

            // Three 1-to-5 Marigold Star Rating Cards
            RatingMetricCard(
                metricKey = "skill",
                title = "Skill Utilization",
                subtitle = "Applied verified craft",
                rating = skillRating,
                onRatingSelected = { skillRating = it }
            )
            RatingMetricCard(
                metricKey = "teamwork",
                title = "Teamwork",
                subtitle = "Communication & reliability",
                rating = teamworkRating,
                onRatingSelected = { teamworkRating = it }
            )
            RatingMetricCard(
                metricKey = "performance",
                title = "Performance",
                subtitle = "Delivery & ownership",
                rating = performanceRating,
                onRatingSelected = { performanceRating = it }
            )

            // Full-width Deep Indigo CTA
            Button(
                onClick = {
                    onSubmitRating(
                        workspace.id,
                        selectedTeammate.fullName,
                        skillRating,
                        teamworkRating,
                        performanceRating,
                        workspace.wrappedUp
                    ) {
                        val nextUnratedIndex = teammates.indexOfFirst { option ->
                            option.fullName != selectedTeammate.fullName &&
                                existingRatings.none {
                                    it.workspaceId == workspace.id &&
                                        it.teammateName.equals(option.fullName, ignoreCase = true)
                                }
                        }
                        if (nextUnratedIndex >= 0) {
                            selectedIndex = nextUnratedIndex
                        } else {
                            onDismiss()
                        }
                    }
                },
                enabled = !isBusy,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("submit_peer_rating_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = if (priorRatingForSelected != null) {
                            "Submit Another Review for ${selectedTeammate.shortName}"
                        } else {
                            "Submit Anonymous Rating"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun RatingMetricCard(
    metricKey: String,
    title: String,
    subtitle: String,
    rating: Int,
    onRatingSelected: (Int) -> Unit
) {
    val ext = NexusTheme.extendedColors
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = ext.textPrimary
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textSecondary
                    )
                }
                Text(
                    text = "$rating/5",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (star in 1..5) {
                    val filled = star <= rating
                    IconButton(
                        onClick = { onRatingSelected(star) },
                        modifier = Modifier.testTag("star_${metricKey}_$star")
                    ) {
                        Icon(
                            imageVector = if (filled) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = "$star out of 5 stars for $title",
                            tint = if (filled) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }
    }
}
