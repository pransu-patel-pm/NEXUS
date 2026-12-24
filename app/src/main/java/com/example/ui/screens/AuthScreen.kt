package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.auth.attemptAutoSignIn
import com.example.auth.onGoogleSignInClicked
import com.example.data.model.AccountRole
import com.example.data.preferences.UserPreferencesRepository
import com.example.ui.components.KolamSymmetryArtwork
import com.example.ui.components.RangoliHeaderCluster
import com.example.ui.components.nexusBannerBrush
import com.example.ui.theme.NexusTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val prefsRepo = remember(context) { UserPreferencesRepository(context.applicationContext) }

    var isSignUpMode by rememberSaveable { mutableStateOf(false) }
    var selectedRoleName by rememberSaveable { mutableStateOf(AccountRole.STUDENT.raw) }
    val selectedRole = AccountRole.fromRaw(selectedRoleName)
    var fullName by rememberSaveable { mutableStateOf("") }
    var college by rememberSaveable { mutableStateOf("CHARUSAT") }
    var batchYear by rememberSaveable { mutableStateOf("2027") }
    var mentorRoleTitle by rememberSaveable { mutableStateOf("") }
    var mentorOrganization by rememberSaveable { mutableStateOf("") }
    var mentorTopicsCsv by rememberSaveable { mutableStateOf("Android Systems, Jetpack Compose") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope
        )
    }

    val ext = NexusTheme.extendedColors

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Brand Header & Welcome Banner
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(40.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Hub,
                                    contentDescription = "Nexus logo",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Text(
                            text = "Nexus",
                            style = MaterialTheme.typography.titleLarge,
                            color = ext.textPrimary
                        )
                    }
                    RangoliHeaderCluster()
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(nexusBannerBrush())
                        .then(
                            Modifier
                        )
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = androidx.compose.ui.graphics.Color.Transparent,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Box(modifier = Modifier.padding(16.dp)) {
                            KolamSymmetryArtwork(
                                modifier = Modifier
                                    .size(96.dp)
                                    .align(Alignment.TopEnd)
                                    .offset(x = 20.dp, y = (-20).dp)
                                    .alpha(0.28f),
                                starStyle = isSignUpMode
                            )
                            AnimatedContent(
                                targetState = Pair(isSignUpMode, selectedRole),
                                label = "auth_header_copy"
                            ) { (signUp, role) ->
                                Column(
                                    modifier = Modifier.fillMaxWidth(0.85f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = when {
                                            !signUp -> "Welcome back"
                                            role == AccountRole.MENTOR -> "Join as a Mentor"
                                            else -> "Join Nexus"
                                        },
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = ext.textPrimary
                                    )
                                    Text(
                                        text = when {
                                            !signUp -> "Pick up right where your team or mentees left off."
                                            role == AccountRole.MENTOR -> "Review student architectures and showcase your mentorship impact."
                                            else -> "Build a verified portfolio and find your project crew."
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ext.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main Auth Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (isSignUpMode) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Choose your account role",
                                style = MaterialTheme.typography.labelMedium,
                                color = ext.textSecondary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    Triple(AccountRole.STUDENT, "Student", Icons.Rounded.School),
                                    Triple(AccountRole.MENTOR, "Mentor", Icons.Rounded.WorkspacePremium)
                                ).forEach { (role, label, icon) ->
                                    val selected = selectedRole == role
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable {
                                                errorMessage = null
                                                selectedRoleName = role.raw
                                            }
                                            .testTag("signup_role_${role.raw.lowercase()}"),
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                        )
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp)
                                        ) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = null,
                                                tint = if (selected) MaterialTheme.colorScheme.primary else ext.textSecondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.size(8.dp))
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else ext.textPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text("Full name") },
                            placeholder = {
                                Text(if (selectedRole == AccountRole.MENTOR) "Ananya Deshmukh" else "Aarav Sharma")
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedContainerColor = MaterialTheme.colorScheme.background,
                                focusedContainerColor = MaterialTheme.colorScheme.background
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("signup_name_input")
                        )

                        if (selectedRole == AccountRole.STUDENT) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = college,
                                    onValueChange = { college = it },
                                    label = { Text("College") },
                                    placeholder = { Text("CHARUSAT") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        unfocusedContainerColor = MaterialTheme.colorScheme.background,
                                        focusedContainerColor = MaterialTheme.colorScheme.background
                                    ),
                                    modifier = Modifier
                                        .weight(2f)
                                        .testTag("signup_college_input")
                                )
                                OutlinedTextField(
                                    value = batchYear,
                                    onValueChange = { batchYear = it.filter { ch -> ch.isDigit() }.take(4) },
                                    label = { Text("Batch") },
                                    placeholder = { Text("2027") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        unfocusedContainerColor = MaterialTheme.colorScheme.background,
                                        focusedContainerColor = MaterialTheme.colorScheme.background
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("signup_batch_input")
                                )
                            }
                        } else {
                            OutlinedTextField(
                                value = mentorRoleTitle,
                                onValueChange = { mentorRoleTitle = it },
                                label = { Text("Role / Title") },
                                placeholder = { Text("Staff Android Engineer") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedContainerColor = MaterialTheme.colorScheme.background,
                                    focusedContainerColor = MaterialTheme.colorScheme.background
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("signup_mentor_role_input")
                            )

                            OutlinedTextField(
                                value = mentorOrganization,
                                onValueChange = { mentorOrganization = it },
                                label = { Text("Organization / Institute") },
                                placeholder = { Text("Razorpay or IIT Bombay") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedContainerColor = MaterialTheme.colorScheme.background,
                                    focusedContainerColor = MaterialTheme.colorScheme.background
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("signup_mentor_org_input")
                            )

                            OutlinedTextField(
                                value = mentorTopicsCsv,
                                onValueChange = { mentorTopicsCsv = it },
                                label = { Text("Expertise topics (comma-separated)") },
                                placeholder = { Text("Android Systems, AI/ML") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedContainerColor = MaterialTheme.colorScheme.background,
                                    focusedContainerColor = MaterialTheme.colorScheme.background
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("signup_mentor_topics_input")
                            )

                            val quickTopics = listOf("Android Systems", "AI/ML", "UI/UX Systems", "Backend")
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                quickTopics.forEach { topic ->
                                    val active = mentorTopicsCsv
                                        .split(",")
                                        .any { it.trim().equals(topic, ignoreCase = true) }
                                    FilterChip(
                                        selected = active,
                                        onClick = {
                                            val current = mentorTopicsCsv
                                                .split(",")
                                                .map { it.trim() }
                                                .filter { it.isNotEmpty() }
                                                .toMutableList()
                                            if (current.any { it.equals(topic, ignoreCase = true) }) {
                                                current.removeAll { it.equals(topic, ignoreCase = true) }
                                            } else {
                                                current.add(topic)
                                            }
                                            mentorTopicsCsv = current.joinToString(", ")
                                        },
                                        label = { Text(topic, style = MaterialTheme.typography.labelSmall) },
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        Text(
                            text = "Sign in with your verified Google account to access your Student workspace or Mentor review hub.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.textSecondary
                        )
                    }

                    if (errorMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.1f)
                        ) {
                            Text(
                                text = errorMessage.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            errorMessage = null
                            if (isSignUpMode) {
                                if (selectedRole == AccountRole.STUDENT && college.trim().isEmpty()) {
                                    errorMessage = "Please enter your college name."
                                    return@Button
                                }
                                if (selectedRole == AccountRole.MENTOR) {
                                    if (mentorRoleTitle.trim().isEmpty() || mentorOrganization.trim().isEmpty()) {
                                        errorMessage = "Please enter your role and organization."
                                        return@Button
                                    }
                                    if (mentorTopicsCsv.split(",").none { it.trim().isNotEmpty() }) {
                                        errorMessage = "Please add at least one expertise topic."
                                        return@Button
                                    }
                                }
                            }
                            isLoading = true
                            scope.launch {
                                if (isSignUpMode) {
                                    if (selectedRole == AccountRole.MENTOR) {
                                        prefsRepo.saveMentorOnboardingDraft(
                                            name = fullName,
                                            roleTitle = mentorRoleTitle,
                                            organization = mentorOrganization,
                                            topicsCsv = mentorTopicsCsv
                                        )
                                    } else {
                                        prefsRepo.saveStudentOnboardingDraft(fullName, college, batchYear)
                                    }
                                }
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        isLoading = false
                                        onAuthSuccess()
                                    },
                                    onAuthError = { msg ->
                                        isLoading = false
                                        errorMessage = msg
                                    },
                                    scope = scope,
                                    onAuthCancelled = {
                                        isLoading = false
                                    }
                                )
                            }
                        },
                        enabled = !isLoading,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("google_sign_in_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = when {
                                    !isSignUpMode -> "Sign in with Google"
                                    selectedRole == AccountRole.MENTOR -> "Create Mentor Account"
                                    else -> "Create Student Account"
                                },
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    // Rangoli divider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.dp)
                                .background(MaterialTheme.colorScheme.outline)
                        )
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(MaterialTheme.colorScheme.secondary)
                        )
                        Text(
                            text = "student trust",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.textSecondary
                        )
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(MaterialTheme.colorScheme.secondary)
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.dp)
                                .background(MaterialTheme.colorScheme.outline)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ext.successContainer
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = ext.onSuccessContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (isSignUpMode && selectedRole == AccountRole.MENTOR) {
                                    "Verified Mentor Hub • Review projects & track mentorship impact"
                                } else {
                                    "Privacy-first network • Contact details stay private in team chat"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.onSuccessContainer
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Footer Mode Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isSignUpMode) "Already have an account?" else "New to Nexus?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.textSecondary,
                    textAlign = TextAlign.Center
                )
                TextButton(
                    onClick = {
                        errorMessage = null
                        isSignUpMode = !isSignUpMode
                    },
                    modifier = Modifier.testTag("auth_mode_toggle_button")
                ) {
                    Text(
                        text = if (isSignUpMode) "Sign in" else "Create an account",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
