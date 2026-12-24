package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.AccountRole
import com.example.data.model.ExploreProject
import com.example.data.model.JoinRequestDecision
import com.example.data.model.JoinStatus
import com.example.data.model.MentorProfile
import com.example.data.model.MentorRequestStatus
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
import com.example.data.preferences.OnboardingDraft
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NexusRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireVerifiedUser(expectedUserId: String): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        check(uid == expectedUserId) { "Signed-in user changed; refusing cross-user write." }
        return uid
    }

    private inline fun <T> Flow<T>.guardStream(userId: String, op: OperationType, path: String): Flow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val toLog = firestoreError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == userId) {
                handleFirestoreError(toLog, op, path)
            }
            throw error
        }

    fun observeProfile(userId: String): Flow<StudentProfile?> =
        db.collection("users").document(userId)
            .snapshots()
            .map { it.toObject(StudentProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .guardStream(userId, OperationType.GET, "users/$userId")

    fun observeSkills(userId: String): Flow<List<StudentSkill>> =
        db.collection("users").document(userId).collection("skills")
            .snapshots()
            .map { snap ->
                snap.toObjects(StudentSkill::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(compareByDescending<StudentSkill> { it.verified }.thenBy { it.name })
            }
            .guardStream(userId, OperationType.LIST, "users/$userId/skills")

    fun observePortfolioProjects(userId: String): Flow<List<PortfolioProject>> =
        db.collection("users").document(userId).collection("portfolio_projects")
            .snapshots()
            .map { snap ->
                snap.toObjects(PortfolioProject::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .guardStream(userId, OperationType.LIST, "users/$userId/portfolio_projects")

    fun observeExploreProjects(userId: String): Flow<List<ExploreProject>> =
        db.collection("users").document(userId).collection("explore_projects")
            .snapshots()
            .map { snap ->
                snap.toObjects(ExploreProject::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .guardStream(userId, OperationType.LIST, "users/$userId/explore_projects")

    fun observeWorkspaces(userId: String): Flow<List<WorkspaceProject>> =
        db.collection("users").document(userId).collection("workspaces")
            .snapshots()
            .map { snap ->
                snap.toObjects(WorkspaceProject::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.createdAt ?: Timestamp(0, 0) }
            }
            .guardStream(userId, OperationType.LIST, "users/$userId/workspaces")

    fun observeTasks(userId: String): Flow<List<WorkspaceTask>> =
        db.collection("users").document(userId).collection("tasks")
            .snapshots()
            .map { snap ->
                snap.toObjects(WorkspaceTask::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.createdAt ?: Timestamp(0, 0) }
            }
            .guardStream(userId, OperationType.LIST, "users/$userId/tasks")

    fun observeTeamMessages(userId: String): Flow<List<TeamMessage>> =
        db.collection("users").document(userId).collection("team_messages")
            .snapshots()
            .map { snap ->
                snap.toObjects(TeamMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.createdAt ?: Timestamp(0, 0) }
            }
            .guardStream(userId, OperationType.LIST, "users/$userId/team_messages")

    fun observePeerRatings(userId: String): Flow<List<PeerRating>> =
        db.collection("users").document(userId).collection("peer_ratings")
            .snapshots()
            .map { snap ->
                snap.toObjects(PeerRating::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .guardStream(userId, OperationType.LIST, "users/$userId/peer_ratings")

    fun observeMentors(userId: String): Flow<List<MentorProfile>> =
        db.collection("users").document(userId).collection("mentors")
            .snapshots()
            .map { snap ->
                snap.toObjects(MentorProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.name }
            }
            .guardStream(userId, OperationType.LIST, "users/$userId/mentors")

    fun observeJoinRequests(userId: String): Flow<List<TeamJoinRequest>> =
        db.collection("users").document(userId).collection("join_requests")
            .snapshots()
            .map { snap ->
                snap.toObjects(TeamJoinRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(
                        compareBy<TeamJoinRequest> {
                            when (JoinRequestDecision.fromRaw(it.status)) {
                                JoinRequestDecision.PENDING -> 0
                                JoinRequestDecision.ACCEPTED -> 1
                                JoinRequestDecision.DECLINED -> 2
                            }
                        }.thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                    )
            }
            .guardStream(userId, OperationType.LIST, "users/$userId/join_requests")

    fun observeMentorReviewRequests(userId: String): Flow<List<MentorReviewRequest>> =
        db.collection("users").document(userId).collection("mentor_review_requests")
            .snapshots()
            .map { snap ->
                snap.toObjects(MentorReviewRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(
                        compareBy<MentorReviewRequest> {
                            when (MentorReviewStatus.fromRaw(it.status)) {
                                MentorReviewStatus.PENDING -> 0
                                MentorReviewStatus.ACCEPTED -> 1
                                MentorReviewStatus.COMPLETED -> 2
                                MentorReviewStatus.DECLINED -> 3
                            }
                        }.thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                    )
            }
            .guardStream(userId, OperationType.LIST, "users/$userId/mentor_review_requests")

    private fun defaultJoinRequests(userId: String, safeCollege: String): List<Pair<String, TeamJoinRequest>> = listOf(
        "req_priya_swasthya" to TeamJoinRequest(
            userId = userId,
            projectId = "proj_swasthyasync",
            projectTitle = "SwasthyaSync",
            applicantName = "Priya Patel",
            applicantDegree = "B.Tech IT '27 • $safeCollege",
            applicantAvatarKey = "priya",
            requestedRole = "UI/UX Designer",
            matchedSkills = listOf("Figma", "UI Systems"),
            pitchNote = "Designed bilingual Gujarati/Hindi triage flows for rural clinic prototypes. Would love to own onboarding and voice prompt states.",
            verified = true,
            status = JoinRequestDecision.PENDING.raw
        ),
        "req_rohan_agrisense" to TeamJoinRequest(
            userId = userId,
            projectId = "proj_agrisense",
            projectTitle = "AgriSense IoT",
            applicantName = "Rohan Verma",
            applicantDegree = "B.Tech AI/ML '26 • IIT Gandhinagar",
            applicantAvatarKey = "rohan",
            requestedRole = "ML Engineer",
            matchedSkills = listOf("Python", "Edge TFLite"),
            pitchNote = "Quantized cotton leaf blight models down to 4.2 MB on-device with 93% accuracy. Ready to benchmark sensor anomaly pipelines.",
            verified = true,
            status = JoinRequestDecision.PENDING.raw
        ),
        "req_kabir_bhasha" to TeamJoinRequest(
            userId = userId,
            projectId = "proj_bhashabridge",
            projectTitle = "BhashaBridge",
            applicantName = "Kabir Mehta",
            applicantDegree = "B.Tech CSE '26 • DAIICT",
            applicantAvatarKey = "vikram",
            requestedRole = "Backend Dev",
            matchedSkills = listOf("Kotlin", "FastAPI"),
            pitchNote = "Built low-latency Indic transliteration APIs and offline sync queues for campus tools.",
            verified = true,
            status = JoinRequestDecision.ACCEPTED.raw
        )
    )

    private fun defaultMentorReviewRequests(userId: String, safeCollege: String): List<Pair<String, MentorReviewRequest>> = listOf(
        "mreq_aarav_krishimitra" to MentorReviewRequest(
            userId = userId,
            studentName = "Aarav Sharma",
            studentDegree = "B.Tech CSE '27 • $safeCollege",
            studentAvatarKey = "aarav",
            projectTitle = "KrishiMitra AI",
            category = ProjectCategory.HACKATHON.label,
            requestNote = "Looking for guidance on offline Room-to-Firestore sync conflicts and CameraX memory usage on budget Android phones.",
            focusAreas = listOf("Offline Sync", "CameraX", "Architecture"),
            status = MentorReviewStatus.PENDING.raw
        ),
        "mreq_priya_swasthya" to MentorReviewRequest(
            userId = userId,
            studentName = "Priya Patel",
            studentDegree = "B.Tech IT '27 • $safeCollege",
            studentAvatarKey = "priya",
            projectTitle = "SwasthyaSync",
            category = ProjectCategory.HACKATHON.label,
            requestNote = "Would love feedback on our bilingual Gujarati/Hindi voice triage flows and accessibility contrast before SIH finals.",
            focusAreas = listOf("Voice UX", "Accessibility", "Compose"),
            status = MentorReviewStatus.PENDING.raw
        ),
        "mreq_rohan_agrisense" to MentorReviewRequest(
            userId = userId,
            studentName = "Rohan Verma",
            studentDegree = "B.Tech AI/ML '26 • IIT Gandhinagar",
            studentAvatarKey = "rohan",
            projectTitle = "AgriSense IoT",
            category = ProjectCategory.ACADEMIC.label,
            requestNote = "Benchmarking quantized TFLite soil anomaly models on-device; need advice on battery-friendly WorkManager scheduling.",
            focusAreas = listOf("Edge TFLite", "WorkManager"),
            status = MentorReviewStatus.ACCEPTED.raw
        ),
        "mreq_kabir_bhasha" to MentorReviewRequest(
            userId = userId,
            studentName = "Kabir Mehta",
            studentDegree = "B.Tech CSE '26 • DAIICT",
            studentAvatarKey = "vikram",
            projectTitle = "BhashaBridge",
            category = ProjectCategory.OPEN_SOURCE.label,
            requestNote = "Seeking an API ergonomics review for our Kotlin Multiplatform Indic transliteration SDK.",
            focusAreas = listOf("KMP", "SDK Design"),
            status = MentorReviewStatus.COMPLETED.raw,
            mentorFeedback = "Clean module boundaries. Expose coroutine-first Flow APIs and add ProGuard consumer rules before v1.0."
        )
    )

    suspend fun seedInitialDataIfNeeded(
        userId: String,
        draft: OnboardingDraft,
        fallbackDisplayName: String
    ): Result<Unit> {
        val userRef = db.collection("users").document(userId)
        return try {
            requireVerifiedUser(userId)
            val role = draft.accountRole
            val safeCollege = draft.college.trim().take(80).ifBlank { "CHARUSAT" }
            val safeRoleTitle = draft.mentorRoleTitle.trim().take(80).ifBlank { "Staff Android Engineer" }
            val safeOrg = draft.mentorOrganization.trim().take(80).ifBlank { "Nexus Mentor Network" }
            val safeTopics = draft.mentorTopicsCsv
                .split(",")
                .map { it.trim().take(40) }
                .filter { it.isNotEmpty() }
                .take(10)
                .ifEmpty { listOf("Android Systems", "Jetpack Compose") }
            val safeBatch = draft.batchYear.trim().take(10).ifBlank { "2027" }
            val shortBatch = if (safeBatch.length >= 2) safeBatch.takeLast(2) else safeBatch
            val safeName = draft.fullName.trim().ifBlank { fallbackDisplayName }.take(80).ifBlank {
                if (role == AccountRole.MENTOR) "Ananya Deshmukh" else "Aarav Sharma"
            }

            val existing = userRef.get().await()
            if (existing.exists()) {
                val userCollege = existing.getString("college")?.ifBlank { safeCollege } ?: safeCollege
                val backfillBatch = db.batch()
                var hasWrites = false

                if (draft.hasPendingSetup) {
                    val roleUpdate = if (role == AccountRole.MENTOR) {
                        mapOf(
                            "fullName" to safeName,
                            "accountRole" to AccountRole.MENTOR.raw,
                            "mentorRoleTitle" to safeRoleTitle,
                            "mentorOrganization" to safeOrg,
                            "mentorTopics" to safeTopics,
                            "degree" to "Mentor • $safeOrg".take(80),
                            "headline" to "$safeRoleTitle • $safeOrg".take(120),
                            "levelTitle" to "Mentor",
                            "avatarKey" to "ananya",
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    } else {
                        mapOf(
                            "fullName" to safeName,
                            "college" to safeCollege,
                            "batchYear" to safeBatch,
                            "degree" to "B.Tech CSE '$shortBatch",
                            "accountRole" to AccountRole.STUDENT.raw,
                            "levelTitle" to "Builder",
                            "avatarKey" to "aarav",
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    }
                    backfillBatch.update(userRef, roleUpdate)
                    hasWrites = true
                }

                val existingJoinReqs = userRef.collection("join_requests").limit(1).get().await()
                if (existingJoinReqs.isEmpty) {
                    defaultJoinRequests(userId, userCollege).forEach { (id, req) ->
                        backfillBatch.set(userRef.collection("join_requests").document(id), req.toCreateMap())
                    }
                    hasWrites = true
                }

                val existingMentorReqs = userRef.collection("mentor_review_requests").limit(1).get().await()
                if (existingMentorReqs.isEmpty) {
                    defaultMentorReviewRequests(userId, userCollege).forEach { (id, req) ->
                        backfillBatch.set(userRef.collection("mentor_review_requests").document(id), req.toCreateMap())
                    }
                    hasWrites = true
                }

                if (hasWrites) {
                    backfillBatch.commit().await()
                }
                return Result.success(Unit)
            }

            val batch = db.batch()
            val profile = if (role == AccountRole.MENTOR) {
                StudentProfile(
                    userId = userId,
                    fullName = safeName,
                    college = safeOrg,
                    batchYear = "2026",
                    degree = "Mentor • $safeOrg".take(80),
                    headline = "$safeRoleTitle • $safeOrg".take(120),
                    accountRole = AccountRole.MENTOR.raw,
                    mentorRoleTitle = safeRoleTitle,
                    mentorOrganization = safeOrg,
                    mentorTopics = safeTopics,
                    level = 8L,
                    levelTitle = "Mentor",
                    streakDays = 14L,
                    contributions90d = 64L,
                    avatarKey = "ananya"
                )
            } else {
                StudentProfile(
                    userId = userId,
                    fullName = safeName,
                    college = safeCollege,
                    batchYear = safeBatch,
                    degree = "B.Tech CSE '$shortBatch",
                    headline = "Aspiring Android & ML Engineer",
                    accountRole = AccountRole.STUDENT.raw,
                    level = 5L,
                    levelTitle = "Builder",
                    streakDays = 9L,
                    contributions90d = 48L,
                    avatarKey = "aarav"
                )
            }
            batch.set(userRef, profile.toCreateMap())

            val skills = listOf(
                "skill_kotlin" to StudentSkill(userId = userId, name = "Kotlin", source = "GitHub", verified = true),
                "skill_ui" to StudentSkill(userId = userId, name = "UI Design", source = "Nexus Project", verified = true),
                "skill_python" to StudentSkill(userId = userId, name = "Python", source = "Mentor Approved", verified = true),
                "skill_rust" to StudentSkill(userId = userId, name = "Rust", source = "Self-declared", verified = false)
            )
            skills.forEach { (id, skill) ->
                batch.set(userRef.collection("skills").document(id), skill.toCreateMap())
            }

            val portfolio = if (role == AccountRole.MENTOR) {
                listOf(
                    "port_krishimitra" to PortfolioProject(
                        userId = userId,
                        title = "KrishiMitra AI",
                        role = "Architecture Mentor",
                        completedDateLabel = "Oct 2026",
                        summary = "Guided offline-first sync design and CameraX optimization across 4 student builders."
                    ),
                    "port_bhashabridge" to PortfolioProject(
                        userId = userId,
                        title = "BhashaBridge SDK",
                        role = "Open Source Reviewer",
                        completedDateLabel = "Aug 2026",
                        summary = "Reviewed Kotlin Multiplatform module boundaries and coroutine Flow APIs for Indic NLP."
                    )
                )
            } else {
                listOf(
                    "port_krishimitra" to PortfolioProject(
                        userId = userId,
                        title = "KrishiMitra AI",
                        role = "Team Lead",
                        completedDateLabel = "Oct 2026",
                        summary = "Offline-first crop disease scanner for Gujarat farmers using Kotlin and TFLite."
                    ),
                    "port_campusbus" to PortfolioProject(
                        userId = userId,
                        title = "CampusBus Live",
                        role = "Team Lead",
                        completedDateLabel = "Jul 2026",
                        summary = "Real-time shuttle tracker for $safeCollege commuters with low-bandwidth alerts."
                    )
                )
            }
            portfolio.forEach { (id, item) ->
                batch.set(userRef.collection("portfolio_projects").document(id), item.toCreateMap())
            }

            val explore = listOf(
                "proj_swasthyasync" to ExploreProject(
                    userId = userId,
                    title = "SwasthyaSync",
                    category = ProjectCategory.HACKATHON.label,
                    eventLabel = "Smart India Hackathon '26",
                    filledSlots = 2L,
                    totalSlots = 4L,
                    openRoles = listOf("Android Dev", "UI/UX Designer"),
                    matchedSkills = listOf("Kotlin match", "UI Design match"),
                    aiPick = true,
                    summary = "Offline-capable primary health center triage companion with bilingual regional voice intake and ABHA QR scan.",
                    joinStatus = JoinStatus.OPEN.raw
                ),
                "proj_agrisense" to ExploreProject(
                    userId = userId,
                    title = "AgriSense IoT",
                    category = ProjectCategory.ACADEMIC.label,
                    eventLabel = "$safeCollege Capstone",
                    filledSlots = 3L,
                    totalSlots = 4L,
                    openRoles = listOf("ML Engineer"),
                    matchedSkills = listOf("Python match"),
                    aiPick = true,
                    summary = "Low-power soil moisture anomaly forecasting for cotton and groundnut belts using quantized edge models.",
                    joinStatus = JoinStatus.OPEN.raw
                ),
                "proj_bhashabridge" to ExploreProject(
                    userId = userId,
                    title = "BhashaBridge",
                    category = ProjectCategory.OPEN_SOURCE.label,
                    eventLabel = "Indic NLP Toolkit",
                    filledSlots = 1L,
                    totalSlots = 4L,
                    openRoles = listOf("Kotlin Multiplatform", "Backend Dev"),
                    matchedSkills = listOf("Kotlin match"),
                    aiPick = true,
                    summary = "Open-source on-device transliteration and voice-intent SDK supporting Gujarati, Hindi, Marathi, and Tamil.",
                    joinStatus = JoinStatus.OPEN.raw
                )
            )
            explore.forEach { (id, proj) ->
                batch.set(userRef.collection("explore_projects").document(id), proj.toCreateMap())
            }

            val workspace = WorkspaceProject(
                userId = userId,
                title = "KrishiMitra AI",
                statusLabel = "Team Formed (4/4)",
                brief = "KrishiMitra AI helps smallholder farmers diagnose cotton and wheat leaf diseases offline with regional voice guidance.",
                filledSlots = 4L,
                totalSlots = 4L,
                wrappedUp = false
            )
            batch.set(userRef.collection("workspaces").document("krishimitra_ai"), workspace.toCreateMap())

            val tasks = listOf(
                "task_room" to WorkspaceTask(
                    userId = userId,
                    workspaceId = "krishimitra_ai",
                    title = "Offline Room cache sync",
                    skillTag = SkillTag.KOTLIN.label,
                    status = TaskStatus.TODO.raw,
                    assigneeName = "Aarav",
                    assigneeAvatarKey = "aarav"
                ),
                "task_voice" to WorkspaceTask(
                    userId = userId,
                    workspaceId = "krishimitra_ai",
                    title = "Gujarati voice prompt states",
                    skillTag = SkillTag.UI_UX.label,
                    status = TaskStatus.TODO.raw,
                    assigneeName = "Priya",
                    assigneeAvatarKey = "priya"
                ),
                "task_tflite" to WorkspaceTask(
                    userId = userId,
                    workspaceId = "krishimitra_ai",
                    title = "Quantize leaf-blight TFLite model",
                    skillTag = SkillTag.ML.label,
                    status = TaskStatus.IN_PROGRESS.raw,
                    assigneeName = "Rohan",
                    assigneeAvatarKey = "rohan"
                ),
                "task_camerax" to WorkspaceTask(
                    userId = userId,
                    workspaceId = "krishimitra_ai",
                    title = "CameraX viewfinder capture",
                    skillTag = SkillTag.KOTLIN.label,
                    status = TaskStatus.DONE.raw,
                    assigneeName = "Aarav",
                    assigneeAvatarKey = "aarav"
                )
            )
            tasks.forEach { (id, task) ->
                batch.set(userRef.collection("tasks").document(id), task.toCreateMap())
            }

            val messages = listOf(
                "msg_1" to TeamMessage(
                    userId = userId,
                    workspaceId = "krishimitra_ai",
                    senderName = "Priya",
                    senderAvatarKey = "priya",
                    outgoing = false,
                    body = "Updated the Gujarati voice prompt screens in the workspace. Ready for a quick check!",
                    timeLabel = "10:14 AM"
                ),
                "msg_2" to TeamMessage(
                    userId = userId,
                    workspaceId = "krishimitra_ai",
                    senderName = safeName.substringBefore(" "),
                    senderAvatarKey = "aarav",
                    outgoing = true,
                    body = "Nice work shipping that! Pulling the assets into the Kotlin CameraX branch now.",
                    timeLabel = "10:16 AM"
                ),
                "msg_3" to TeamMessage(
                    userId = userId,
                    workspaceId = "krishimitra_ai",
                    senderName = "Rohan",
                    senderAvatarKey = "rohan",
                    outgoing = false,
                    body = "Quantized TFLite model is down to 4.2 MB with 93% accuracy. Uploading to the repo.",
                    timeLabel = "10:19 AM"
                )
            )
            messages.forEach { (id, msg) ->
                batch.set(userRef.collection("team_messages").document(id), msg.toCreateMap())
            }

            val mentors = listOf(
                "mentor_ananya" to MentorProfile(
                    userId = userId,
                    name = "Ananya Deshmukh",
                    roleAndOrg = "Staff Android Engineer • Razorpay",
                    avatarKey = "ananya",
                    topics = listOf("Android Systems", "Jetpack Compose"),
                    verified = true,
                    requestStatus = MentorRequestStatus.PENDING.raw,
                    requestProjectName = "KrishiMitra AI",
                    requestNote = "Reviewing offline sync & CameraX architecture."
                ),
                "mentor_vikram" to MentorProfile(
                    userId = userId,
                    name = "Dr. Vikram Nair",
                    roleAndOrg = "Applied AI Researcher • IIT Bombay",
                    avatarKey = "vikram",
                    topics = listOf("AI/ML", "Edge TFLite"),
                    verified = true,
                    requestStatus = MentorRequestStatus.NONE.raw
                ),
                "mentor_kabir" to MentorProfile(
                    userId = userId,
                    name = "Kabir Mehta",
                    roleAndOrg = "Principal Product Designer • Swiggy",
                    avatarKey = "rohan",
                    topics = listOf("UI/UX Systems", "Voice UX"),
                    verified = true,
                    requestStatus = MentorRequestStatus.NONE.raw
                )
            )
            mentors.forEach { (id, mentor) ->
                batch.set(userRef.collection("mentors").document(id), mentor.toCreateMap())
            }

            defaultJoinRequests(userId, safeCollege).forEach { (id, req) ->
                batch.set(userRef.collection("join_requests").document(id), req.toCreateMap())
            }

            defaultMentorReviewRequests(userId, safeCollege).forEach { (id, req) ->
                batch.set(userRef.collection("mentor_review_requests").document(id), req.toCreateMap())
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(
        userId: String,
        fullName: String,
        college: String,
        batchYear: String,
        headline: String
    ): Result<Unit> {
        val docRef = db.collection("users").document(userId)
        return try {
            requireVerifiedUser(userId)
            val cleanName = fullName.trim()
            val cleanCollege = college.trim()
            val cleanBatch = batchYear.trim()
            val cleanHeadline = headline.trim()
            require(cleanName.length in 1..80) { "Full name must be 1 to 80 characters." }
            require(cleanCollege.length in 1..80) { "College must be 1 to 80 characters." }
            require(cleanBatch.length in 2..10) { "Batch year must be 2 to 10 characters." }
            require(cleanHeadline.length <= 120) { "Headline must be 120 characters or fewer." }
            val shortBatch = if (cleanBatch.length >= 2) cleanBatch.takeLast(2) else cleanBatch
            docRef.update(
                mapOf(
                    "fullName" to cleanName,
                    "college" to cleanCollege,
                    "batchYear" to cleanBatch,
                    "degree" to "B.Tech CSE '$shortBatch",
                    "headline" to cleanHeadline,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun addSkill(userId: String, name: String): Result<Unit> {
        val colRef = db.collection("users").document(userId).collection("skills")
        return try {
            requireVerifiedUser(userId)
            val cleanName = name.trim()
            require(cleanName.length in 1..40) { "Skill name must be 1 to 40 characters." }
            val skill = StudentSkill(
                userId = userId,
                name = cleanName,
                source = "Self-declared",
                verified = false
            )
            colRef.document().set(skill.toCreateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, colRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteSkill(userId: String, skillId: String): Result<Unit> {
        val docRef = db.collection("users").document(userId).collection("skills").document(skillId)
        return try {
            requireVerifiedUser(userId)
            require(skillId.isNotBlank()) { "Invalid skill ID." }
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun createExploreProject(
        userId: String,
        title: String,
        category: ProjectCategory,
        eventLabel: String,
        totalSlots: Int,
        openRoles: List<String>,
        summary: String
    ): Result<Unit> {
        val colRef = db.collection("users").document(userId).collection("explore_projects")
        return try {
            requireVerifiedUser(userId)
            val cleanTitle = title.trim()
            val cleanEvent = eventLabel.trim()
            val cleanSummary = summary.trim()
            val cleanRoles = openRoles.map { it.trim() }.filter { it.isNotEmpty() }.take(10)
            require(cleanTitle.length in 1..80) { "Project title must be 1 to 80 characters." }
            require(cleanEvent.length in 1..80) { "Event or track name must be 1 to 80 characters." }
            require(cleanSummary.length in 1..400) { "Summary must be 1 to 400 characters." }
            require(totalSlots in 2..20) { "Team size must be between 2 and 20." }
            require(cleanRoles.isNotEmpty()) { "Add at least one open role." }

            val project = ExploreProject(
                userId = userId,
                title = cleanTitle,
                category = category.label,
                eventLabel = cleanEvent,
                filledSlots = 1L,
                totalSlots = totalSlots.toLong(),
                openRoles = cleanRoles,
                matchedSkills = listOf("${cleanRoles.first().take(20)} match"),
                aiPick = false,
                summary = cleanSummary,
                joinStatus = JoinStatus.JOINED.raw
            )
            colRef.document().set(project.toCreateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, colRef.path)
            Result.failure(e)
        }
    }

    suspend fun requestToJoinProject(
        userId: String,
        project: ExploreProject,
        selectedRole: String
    ): Result<Unit> {
        val docRef = db.collection("users").document(userId).collection("explore_projects").document(project.id)
        return try {
            requireVerifiedUser(userId)
            require(project.id.isNotBlank()) { "Invalid project ID." }
            val cleanRole = selectedRole.trim().take(60)
            require(cleanRole.isNotEmpty()) { "Please pick an open role." }
            val newFilled = (project.filledSlots + 1L).coerceAtMost(project.totalSlots)
            docRef.update(
                mapOf(
                    "joinStatus" to JoinStatus.REQUESTED.raw,
                    "requestedRole" to cleanRole,
                    "filledSlots" to newFilled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun withdrawOutgoingJoinRequest(
        userId: String,
        project: ExploreProject
    ): Result<Unit> {
        val docRef = db.collection("users").document(userId).collection("explore_projects").document(project.id)
        return try {
            requireVerifiedUser(userId)
            require(project.id.isNotBlank()) { "Invalid project ID." }
            val newFilled = (project.filledSlots - 1L).coerceAtLeast(1L)
            docRef.update(
                mapOf(
                    "joinStatus" to JoinStatus.OPEN.raw,
                    "requestedRole" to "",
                    "filledSlots" to newFilled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateJoinRequestStatus(
        userId: String,
        requestId: String,
        newStatus: JoinRequestDecision
    ): Result<Unit> {
        val docRef = db.collection("users").document(userId).collection("join_requests").document(requestId)
        return try {
            requireVerifiedUser(userId)
            require(requestId.isNotBlank()) { "Join request ID cannot be blank." }
            docRef.update(
                mapOf(
                    "status" to newStatus.raw,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun createTask(
        userId: String,
        workspaceId: String,
        title: String,
        skillTag: SkillTag,
        assigneeName: String,
        assigneeAvatarKey: String
    ): Result<Unit> {
        val colRef = db.collection("users").document(userId).collection("tasks")
        return try {
            requireVerifiedUser(userId)
            val cleanTitle = title.trim()
            require(cleanTitle.length in 1..100) { "Task title must be 1 to 100 characters." }
            require(workspaceId.isNotBlank()) { "Workspace ID cannot be blank." }
            val task = WorkspaceTask(
                userId = userId,
                workspaceId = workspaceId,
                title = cleanTitle,
                skillTag = skillTag.label,
                status = TaskStatus.TODO.raw,
                assigneeName = assigneeName.trim().take(60).ifBlank { "Aarav" },
                assigneeAvatarKey = assigneeAvatarKey.trim().take(40).ifBlank { "aarav" }
            )
            colRef.document().set(task.toCreateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, colRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateTaskStatus(
        userId: String,
        taskId: String,
        newStatus: TaskStatus
    ): Result<Unit> {
        val docRef = db.collection("users").document(userId).collection("tasks").document(taskId)
        return try {
            requireVerifiedUser(userId)
            require(taskId.isNotBlank()) { "Task ID cannot be blank." }
            docRef.update(
                mapOf(
                    "status" to newStatus.raw,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteTask(userId: String, taskId: String): Result<Unit> {
        val docRef = db.collection("users").document(userId).collection("tasks").document(taskId)
        return try {
            requireVerifiedUser(userId)
            require(taskId.isNotBlank()) { "Task ID cannot be blank." }
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun sendTeamMessage(
        userId: String,
        workspaceId: String,
        senderName: String,
        senderAvatarKey: String,
        body: String
    ): Result<Unit> {
        val colRef = db.collection("users").document(userId).collection("team_messages")
        return try {
            requireVerifiedUser(userId)
            val cleanBody = body.trim()
            require(cleanBody.length in 1..1000) { "Message must be 1 to 1000 characters." }
            val timeLabel = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
            val msg = TeamMessage(
                userId = userId,
                workspaceId = workspaceId,
                senderName = senderName.trim().take(60).ifBlank { "Aarav" },
                senderAvatarKey = senderAvatarKey.trim().take(40).ifBlank { "aarav" },
                outgoing = true,
                body = cleanBody,
                timeLabel = timeLabel
            )
            colRef.document().set(msg.toCreateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, colRef.path)
            Result.failure(e)
        }
    }

    suspend fun submitPeerRating(
        userId: String,
        workspaceId: String,
        teammateName: String,
        skillUtilization: Int,
        teamwork: Int,
        performance: Int,
        markWorkspaceWrappedUp: Boolean,
        workspaceWrappedAlready: Boolean
    ): Result<Unit> {
        val userRef = db.collection("users").document(userId)
        return try {
            requireVerifiedUser(userId)
            require(skillUtilization in 1..5) { "Skill rating must be 1..5." }
            require(teamwork in 1..5) { "Teamwork rating must be 1..5." }
            require(performance in 1..5) { "Performance rating must be 1..5." }

            val rating = PeerRating(
                userId = userId,
                workspaceId = workspaceId,
                teammateName = teammateName.trim().take(60).ifBlank { "Teammate" },
                skillUtilization = skillUtilization.toLong(),
                teamwork = teamwork.toLong(),
                performance = performance.toLong(),
                anonymousConfirmed = true
            )
            val batch = db.batch()
            batch.set(userRef.collection("peer_ratings").document(), rating.toCreateMap())
            if (markWorkspaceWrappedUp && !workspaceWrappedAlready) {
                batch.update(
                    userRef.collection("workspaces").document(workspaceId),
                    mapOf(
                        "wrappedUp" to true,
                        "statusLabel" to "Completed (4/4)",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userRef.path)
            Result.failure(e)
        }
    }

    suspend fun requestMentorship(
        userId: String,
        mentorId: String,
        projectName: String,
        note: String
    ): Result<Unit> {
        val docRef = db.collection("users").document(userId).collection("mentors").document(mentorId)
        return try {
            requireVerifiedUser(userId)
            require(mentorId.isNotBlank()) { "Mentor ID cannot be blank." }
            val cleanProject = projectName.trim().take(80)
            val cleanNote = note.trim().take(300)
            require(cleanProject.isNotEmpty()) { "Please enter your project name." }
            docRef.update(
                mapOf(
                    "requestStatus" to MentorRequestStatus.PENDING.raw,
                    "requestProjectName" to cleanProject,
                    "requestNote" to cleanNote,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun withdrawMentorshipRequest(userId: String, mentorId: String): Result<Unit> {
        val docRef = db.collection("users").document(userId).collection("mentors").document(mentorId)
        return try {
            requireVerifiedUser(userId)
            require(mentorId.isNotBlank()) { "Mentor ID cannot be blank." }
            docRef.update(
                mapOf(
                    "requestStatus" to MentorRequestStatus.NONE.raw,
                    "requestProjectName" to "",
                    "requestNote" to "",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateMentorProfile(
        userId: String,
        fullName: String,
        roleTitle: String,
        organization: String,
        topics: List<String>,
        headline: String
    ): Result<Unit> {
        val docRef = db.collection("users").document(userId)
        return try {
            requireVerifiedUser(userId)
            val cleanName = fullName.trim()
            val cleanRole = roleTitle.trim()
            val cleanOrg = organization.trim()
            val cleanTopics = topics.map { it.trim().take(40) }.filter { it.isNotEmpty() }.take(10)
            val cleanHeadline = headline.trim().ifBlank { "$cleanRole • $cleanOrg" }.take(120)
            require(cleanName.length in 1..80) { "Full name must be 1 to 80 characters." }
            require(cleanRole.length in 1..80) { "Role or title must be 1 to 80 characters." }
            require(cleanOrg.length in 1..80) { "Organization must be 1 to 80 characters." }
            require(cleanTopics.isNotEmpty()) { "Add at least one expertise topic." }
            docRef.update(
                mapOf(
                    "fullName" to cleanName,
                    "mentorRoleTitle" to cleanRole,
                    "mentorOrganization" to cleanOrg,
                    "mentorTopics" to cleanTopics,
                    "college" to cleanOrg,
                    "degree" to "Mentor • $cleanOrg".take(80),
                    "headline" to cleanHeadline,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateMentorReviewRequest(
        userId: String,
        request: MentorReviewRequest,
        newStatus: MentorReviewStatus,
        feedback: String,
        logToPortfolio: Boolean
    ): Result<Unit> {
        val userRef = db.collection("users").document(userId)
        val reqRef = userRef.collection("mentor_review_requests").document(request.id)
        return try {
            requireVerifiedUser(userId)
            require(request.id.isNotBlank()) { "Review request ID cannot be blank." }
            val cleanFeedback = feedback.trim().take(500)
            val batch = db.batch()
            val updateMap = mutableMapOf<String, Any>(
                "status" to newStatus.raw,
                "mentorFeedback" to cleanFeedback,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            batch.update(reqRef, updateMap)

            if (newStatus == MentorReviewStatus.COMPLETED && logToPortfolio) {
                val monthLabel = SimpleDateFormat("MMM yyyy", Locale.getDefault()).format(Date())
                val entry = PortfolioProject(
                    userId = userId,
                    title = request.projectTitle.take(80),
                    role = "Mentor Reviewer",
                    completedDateLabel = monthLabel.take(30),
                    summary = cleanFeedback.ifBlank {
                        "Completed technical review for ${request.studentName} on ${request.projectTitle}."
                    }.take(300)
                )
                batch.set(userRef.collection("portfolio_projects").document(), entry.toCreateMap())
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, reqRef.path)
            Result.failure(e)
        }
    }

    suspend fun offerGuidanceForProject(
        userId: String,
        project: ExploreProject,
        note: String
    ): Result<Unit> {
        val colRef = db.collection("users").document(userId).collection("mentor_review_requests")
        return try {
            requireVerifiedUser(userId)
            val cleanNote = note.trim().take(400).ifBlank {
                "Offered mentorship guidance on ${project.title}."
            }
            val safeCategory = ProjectCategory.fromRaw(project.category).label
            val focus = project.openRoles.take(4).map { it.take(40) }.ifEmpty { listOf("Architecture") }
            val entry = MentorReviewRequest(
                userId = userId,
                studentName = "$safeCategory Team".take(80),
                studentDegree = project.eventLabel.take(100).ifBlank { "Student Team" },
                studentAvatarKey = "aarav",
                projectTitle = project.title.take(80),
                category = safeCategory,
                requestNote = cleanNote,
                focusAreas = focus,
                status = MentorReviewStatus.ACCEPTED.raw
            )
            colRef.document().set(entry.toCreateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, colRef.path)
            Result.failure(e)
        }
    }

    suspend fun addPortfolioProject(
        userId: String,
        title: String,
        role: String,
        completedDateLabel: String,
        summary: String
    ): Result<Unit> {
        val colRef = db.collection("users").document(userId).collection("portfolio_projects")
        return try {
            requireVerifiedUser(userId)
            val cleanTitle = title.trim()
            val cleanRole = role.trim()
            val cleanDate = completedDateLabel.trim().ifBlank {
                SimpleDateFormat("MMM yyyy", Locale.getDefault()).format(Date())
            }
            val cleanSummary = summary.trim()
            require(cleanTitle.length in 1..80) { "Title must be 1 to 80 characters." }
            require(cleanRole.length in 1..50) { "Role must be 1 to 50 characters." }
            require(cleanDate.length in 1..30) { "Date label must be 1 to 30 characters." }
            require(cleanSummary.length in 1..300) { "Summary must be 1 to 300 characters." }
            val entry = PortfolioProject(
                userId = userId,
                title = cleanTitle,
                role = cleanRole,
                completedDateLabel = cleanDate,
                summary = cleanSummary
            )
            colRef.document().set(entry.toCreateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, colRef.path)
            Result.failure(e)
        }
    }

    suspend fun deletePortfolioProject(userId: String, portfolioId: String): Result<Unit> {
        val docRef = db.collection("users").document(userId).collection("portfolio_projects").document(portfolioId)
        return try {
            requireVerifiedUser(userId)
            require(portfolioId.isNotBlank()) { "Portfolio entry ID cannot be blank." }
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }
}
