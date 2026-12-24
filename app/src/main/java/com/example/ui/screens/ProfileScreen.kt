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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.auth.signOut
import com.example.data.model.PortfolioProject
import com.example.data.model.StudentProfile
import com.example.data.model.StudentSkill
import com.example.data.preferences.ThemeMode
import com.example.ui.components.AvatarImage
import com.example.ui.components.ContributionHeatmapCard
import com.example.ui.components.KolamSymmetryArtwork
import com.example.ui.components.RangoliDotLatticeDivider
import com.example.ui.components.nexusBannerBrush
import com.example.ui.theme.NexusTheme
import com.example.ui.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profileState: UiState<StudentProfile?>,
    skillsState: UiState<List<StudentSkill>>,
    portfolioState: UiState<List<PortfolioProject>>,
    themeMode: ThemeMode,
    isBusy: Boolean,
    onUpdateProfile: (fullName: String, college: String, batchYear: String, headline: String, () -> Unit) -> Unit,
    onAddSkill: (String, () -> Unit) -> Unit,
    onRemoveSkill: (String) -> Unit,
    onThemeModeChanged: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = NexusTheme.extendedColors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var showSettingsSheet by remember { mutableStateOf(false) }
    var showAddSkillSheet by remember { mutableStateOf(false) }

    val profile = (profileState as? UiState.Success)?.data ?: StudentProfile(
        fullName = "Aarav Sharma",
        college = "CHARUSAT",
        batchYear = "2027",
        degree = "B.Tech CSE",
        headline = "Aspiring Android & ML Engineer"
    )
    val skills = (skillsState as? UiState.Success)?.data.orEmpty()
    val portfolioProjects = (portfolioState as? UiState.Success)?.data.orEmpty()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
        ) {
            if (profileState is UiState.Loading && skillsState is UiState.Loading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 1. Top Header Card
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
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        AvatarImage(
                                            avatarKey = profile.avatarKey,
                                            contentDescription = profile.fullName,
                                            size = 64.dp,
                                            ringColor = MaterialTheme.colorScheme.secondary
                                        )

                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = profile.fullName,
                                                    style = MaterialTheme.typography.headlineLarge,
                                                    color = ext.textPrimary,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                IconButton(
                                                    onClick = { showSettingsSheet = true },
                                                    modifier = Modifier.testTag("edit_profile_settings_button")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Settings,
                                                        contentDescription = "Edit profile and settings",
                                                        tint = ext.textPrimary
                                                    )
                                                }
                                            }

                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(999.dp),
                                                    color = MaterialTheme.colorScheme.secondaryContainer
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Bolt,
                                                            contentDescription = null,
                                                            tint = MaterialTheme.colorScheme.secondary,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                        Text(
                                                            text = "Lvl ${profile.level} • ${profile.levelTitle}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                                        )
                                                    }
                                                }
                                                val shortYear = profile.batchYear.takeLast(2).ifBlank { "27" }
                                                Text(
                                                    text = "${profile.degree} '$shortYear • ${profile.college}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = ext.textSecondary
                                                )
                                            }
                                        }
                                    }

                                    if (profile.headline.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.RocketLaunch,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = profile.headline,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2. Rangoli Dot-Lattice Divider
                    item { RangoliDotLatticeDivider() }

                    // 3. Contribution Activity Card
                    item {
                        ContributionHeatmapCard(
                            streakDays = profile.streakDays,
                            contributions90d = profile.contributions90d
                        )
                    }

                    // 4. Verified Skills Wrap Grid
                    item {
                        val verifiedCount = skills.count { it.verified }
                        val selfDeclaredCount = skills.count { !it.verified }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Verified Skills",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ext.textPrimary
                                )
                                Text(
                                    text = "$verifiedCount verified • $selfDeclaredCount self-declared",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.textSecondary
                                )
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                skills.forEach { skill ->
                                    SkillBadgeChip(
                                        skill = skill,
                                        onRemove = if (!skill.verified) {
                                            { onRemoveSkill(skill.id) }
                                        } else {
                                            null
                                        }
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { showAddSkillSheet = true }
                                        .testTag("add_skill_chip")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = "Add skill",
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "Add Skill",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 5. Portfolio Header
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Portfolio",
                                style = MaterialTheme.typography.titleMedium,
                                color = ext.textPrimary
                            )
                            Text(
                                text = "Nice work shipping!",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.textSecondary
                            )
                        }
                    }

                    items(portfolioProjects, key = { it.id }) { project ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = project.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ext.textPrimary
                                )
                                Text(
                                    text = "${project.role} • ${project.completedDateLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.textSecondary
                                )
                                Text(
                                    text = project.summary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ext.textSecondary
                                )
                            }
                        }
                    }

                    // Kolam Empty/Discovery Hint
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                KolamSymmetryArtwork(
                                    modifier = Modifier.size(36.dp),
                                    starStyle = false
                                )
                                Text(
                                    text = if (portfolioProjects.isEmpty()) {
                                        "No completed projects yet — ship your first workspace milestone and it logs here automatically."
                                    } else {
                                        "Shipped workspace milestones and verified peer reviews automatically enrich your portfolio."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.textSecondary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Skill Bottom Sheet
    if (showAddSkillSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var skillName by remember { mutableStateOf("") }
        var errorText by remember { mutableStateOf<String?>(null) }
        val suggestedSkills = listOf("Jetpack Compose", "TensorFlow Lite", "Firebase", "Figma", "FastAPI")

        ModalBottomSheet(
            onDismissRequest = { showAddSkillSheet = false },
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
                Text(
                    text = "Add Skill to Profile",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ext.textPrimary
                )
                OutlinedTextField(
                    value = skillName,
                    onValueChange = { skillName = it },
                    label = { Text("Skill name") },
                    placeholder = { Text("e.g., Jetpack Compose") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.background,
                        focusedContainerColor = MaterialTheme.colorScheme.background
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_skill_input")
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    suggestedSkills.forEach { suggestion ->
                        FilterChip(
                            selected = skillName.equals(suggestion, ignoreCase = true),
                            onClick = { skillName = suggestion },
                            label = { Text(suggestion) },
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
                        if (skillName.isBlank()) {
                            errorText = "Please enter a skill name."
                        } else {
                            errorText = null
                            onAddSkill(skillName.trim()) {
                                showAddSkillSheet = false
                            }
                        }
                    },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_new_skill_button")
                ) {
                    Text("Save Skill")
                }
            }
        }
    }

    // Edit Profile & Settings Modal Bottom Sheet
    if (showSettingsSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var fullName by remember(profile.fullName) { mutableStateOf(profile.fullName) }
        var college by remember(profile.college) { mutableStateOf(profile.college) }
        var batchYear by remember(profile.batchYear) { mutableStateOf(profile.batchYear) }
        var headline by remember(profile.headline) { mutableStateOf(profile.headline) }
        var errorText by remember { mutableStateOf<String?>(null) }

        ModalBottomSheet(
            onDismissRequest = { showSettingsSheet = false },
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Edit Profile & Settings",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ext.textPrimary
                    )
                    IconButton(onClick = { showSettingsSheet = false }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close settings",
                            tint = ext.textPrimary
                        )
                    }
                }

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Full name") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.background,
                        focusedContainerColor = MaterialTheme.colorScheme.background
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_profile_name_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = college,
                        onValueChange = { college = it },
                        label = { Text("College") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = MaterialTheme.colorScheme.background,
                            focusedContainerColor = MaterialTheme.colorScheme.background
                        ),
                        modifier = Modifier
                            .weight(2f)
                            .testTag("edit_profile_college_input")
                    )
                    OutlinedTextField(
                        value = batchYear,
                        onValueChange = { batchYear = it.filter { ch -> ch.isDigit() }.take(4) },
                        label = { Text("Batch") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = MaterialTheme.colorScheme.background,
                            focusedContainerColor = MaterialTheme.colorScheme.background
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("edit_profile_batch_input")
                    )
                }

                OutlinedTextField(
                    value = headline,
                    onValueChange = { headline = it },
                    label = { Text("Headline") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.background,
                        focusedContainerColor = MaterialTheme.colorScheme.background
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_profile_headline_input")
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
                        if (fullName.isBlank() || college.isBlank() || batchYear.isBlank()) {
                            errorText = "Name, college, and batch year are required."
                        } else {
                            errorText = null
                            onUpdateProfile(fullName, college, batchYear, headline) {
                                showSettingsSheet = false
                            }
                        }
                    },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_profile_button")
                ) {
                    Text("Save Changes")
                }

                RangoliDotLatticeDivider()

                Text(
                    text = "Appearance",
                    style = MaterialTheme.typography.titleSmall,
                    color = ext.textPrimary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemeMode.entries.forEach { mode ->
                        val active = themeMode == mode
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onThemeModeChanged(mode) }
                                .testTag("theme_mode_${mode.key}"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else ext.textPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        showSettingsSheet = false
                        signOut(credentialManager = credentialManager, scope = scope)
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = "Sign Out",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun SkillBadgeChip(
    skill: StudentSkill,
    onRemove: (() -> Unit)?
) {
    val ext = NexusTheme.extendedColors
    val bgColor = if (skill.verified) ext.successContainer else MaterialTheme.colorScheme.surfaceVariant
    val contentColor = if (skill.verified) ext.onSuccessContainer else ext.textPrimary
    val subColor = if (skill.verified) ext.onSuccessContainer.copy(alpha = 0.8f) else ext.textSecondary

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = if (skill.verified) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, end = if (onRemove != null) 4.dp else 12.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (skill.verified) Icons.Rounded.Verified else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = if (skill.verified) "Verified skill" else "Self-declared skill",
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Column {
                Text(
                    text = skill.name,
                    style = MaterialTheme.typography.labelMedium,
                    color = contentColor
                )
                Text(
                    text = skill.source,
                    style = MaterialTheme.typography.labelSmall,
                    color = subColor
                )
            }
            if (onRemove != null) {
                IconButton(onClick = onRemove) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Remove ${skill.name}",
                        tint = ext.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
