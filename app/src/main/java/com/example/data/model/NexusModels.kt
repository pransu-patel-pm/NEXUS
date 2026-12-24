package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AccountRole(val raw: String, val label: String) {
    STUDENT("STUDENT", "Student"),
    MENTOR("MENTOR", "Mentor");

    companion object {
        fun fromRaw(raw: String?): AccountRole =
            entries.firstOrNull { it.raw.equals(raw, ignoreCase = true) } ?: STUDENT
    }
}

enum class MentorReviewStatus(val raw: String, val displayLabel: String) {
    PENDING("PENDING", "Pending"),
    ACCEPTED("ACCEPTED", "In Review"),
    COMPLETED("COMPLETED", "Completed"),
    DECLINED("DECLINED", "Declined");

    companion object {
        fun fromRaw(raw: String?): MentorReviewStatus =
            entries.firstOrNull { it.raw.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

enum class ProjectCategory(val label: String) {
    HACKATHON("Hackathon"),
    ACADEMIC("Academic"),
    OPEN_SOURCE("Open Source");

    companion object {
        fun fromRaw(raw: String): ProjectCategory =
            entries.firstOrNull { it.label.equals(raw, ignoreCase = true) || it.name.equals(raw, ignoreCase = true) }
                ?: HACKATHON
    }
}

enum class JoinStatus(val raw: String) {
    OPEN("OPEN"),
    REQUESTED("REQUESTED"),
    JOINED("JOINED");

    companion object {
        fun fromRaw(raw: String): JoinStatus =
            entries.firstOrNull { it.raw.equals(raw, ignoreCase = true) } ?: OPEN
    }
}

enum class SkillTag(val label: String) {
    KOTLIN("Kotlin"),
    ML("ML"),
    UI_UX("UI/UX"),
    BACKEND("Backend");

    companion object {
        fun fromRaw(raw: String): SkillTag =
            entries.firstOrNull { it.label.equals(raw, ignoreCase = true) || it.name.equals(raw, ignoreCase = true) }
                ?: KOTLIN
    }
}

enum class TaskStatus(val raw: String, val displayLabel: String) {
    TODO("TODO", "To Do"),
    IN_PROGRESS("IN_PROGRESS", "In Progress"),
    DONE("DONE", "Done");

    companion object {
        fun fromRaw(raw: String): TaskStatus =
            entries.firstOrNull { it.raw.equals(raw, ignoreCase = true) } ?: TODO
    }
}

enum class MentorRequestStatus(val raw: String, val displayLabel: String) {
    NONE("NONE", "None"),
    PENDING("PENDING", "Pending"),
    ACCEPTED("ACCEPTED", "Accepted");

    companion object {
        fun fromRaw(raw: String): MentorRequestStatus =
            entries.firstOrNull { it.raw.equals(raw, ignoreCase = true) } ?: NONE
    }
}

enum class JoinRequestDecision(val raw: String, val displayLabel: String) {
    PENDING("PENDING", "Pending"),
    ACCEPTED("ACCEPTED", "Accepted"),
    DECLINED("DECLINED", "Declined");

    companion object {
        fun fromRaw(raw: String): JoinRequestDecision =
            entries.firstOrNull { it.raw.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

@Keep
@IgnoreExtraProperties
data class StudentProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val college: String = "",
    val batchYear: String = "",
    val degree: String = "",
    val headline: String = "",
    val accountRole: String = AccountRole.STUDENT.raw,
    val mentorRoleTitle: String = "",
    val mentorOrganization: String = "",
    val mentorTopics: List<String> = emptyList(),
    val level: Long = 5L,
    val levelTitle: String = "Builder",
    val streakDays: Long = 9L,
    val contributions90d: Long = 48L,
    val avatarKey: String = "aarav",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("userId", userId)
        put("fullName", fullName)
        put("college", college)
        put("batchYear", batchYear)
        put("degree", degree)
        if (headline.isNotBlank()) put("headline", headline)
        put("accountRole", accountRole)
        if (mentorRoleTitle.isNotBlank()) put("mentorRoleTitle", mentorRoleTitle)
        if (mentorOrganization.isNotBlank()) put("mentorOrganization", mentorOrganization)
        if (mentorTopics.isNotEmpty()) put("mentorTopics", mentorTopics)
        put("level", level)
        put("levelTitle", levelTitle)
        put("streakDays", streakDays)
        put("contributions90d", contributions90d)
        put("avatarKey", avatarKey)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class StudentSkill(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val source: String = "Self-declared",
    val verified: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "name" to name,
        "source" to source,
        "verified" to verified,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class PortfolioProject(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val role: String = "",
    val completedDateLabel: String = "",
    val summary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "title" to title,
        "role" to role,
        "completedDateLabel" to completedDateLabel,
        "summary" to summary,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class ExploreProject(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = ProjectCategory.HACKATHON.label,
    val eventLabel: String = "",
    val filledSlots: Long = 1L,
    val totalSlots: Long = 4L,
    val openRoles: List<String> = emptyList(),
    val matchedSkills: List<String> = emptyList(),
    val aiPick: Boolean = false,
    val summary: String = "",
    val joinStatus: String = JoinStatus.OPEN.raw,
    val requestedRole: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("userId", userId)
        put("title", title)
        put("category", category)
        put("eventLabel", eventLabel)
        put("filledSlots", filledSlots)
        put("totalSlots", totalSlots)
        put("openRoles", openRoles)
        put("matchedSkills", matchedSkills)
        put("aiPick", aiPick)
        put("summary", summary)
        put("joinStatus", joinStatus)
        if (requestedRole.isNotBlank()) put("requestedRole", requestedRole)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class WorkspaceProject(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val statusLabel: String = "Team Formed (4/4)",
    val brief: String = "",
    val filledSlots: Long = 4L,
    val totalSlots: Long = 4L,
    val wrappedUp: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "title" to title,
        "statusLabel" to statusLabel,
        "brief" to brief,
        "filledSlots" to filledSlots,
        "totalSlots" to totalSlots,
        "wrappedUp" to wrappedUp,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class WorkspaceTask(
    @DocumentId val id: String = "",
    val userId: String = "",
    val workspaceId: String = "",
    val title: String = "",
    val skillTag: String = SkillTag.KOTLIN.label,
    val status: String = TaskStatus.TODO.raw,
    val assigneeName: String = "Aarav",
    val assigneeAvatarKey: String = "aarav",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "workspaceId" to workspaceId,
        "title" to title,
        "skillTag" to skillTag,
        "status" to status,
        "assigneeName" to assigneeName,
        "assigneeAvatarKey" to assigneeAvatarKey,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class TeamMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val workspaceId: String = "",
    val senderName: String = "",
    val senderAvatarKey: String = "aarav",
    val outgoing: Boolean = false,
    val body: String = "",
    val timeLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "workspaceId" to workspaceId,
        "senderName" to senderName,
        "senderAvatarKey" to senderAvatarKey,
        "outgoing" to outgoing,
        "body" to body,
        "timeLabel" to timeLabel,
        "createdAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class PeerRating(
    @DocumentId val id: String = "",
    val userId: String = "",
    val workspaceId: String = "",
    val teammateName: String = "",
    val skillUtilization: Long = 4L,
    val teamwork: Long = 5L,
    val performance: Long = 4L,
    val anonymousConfirmed: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "workspaceId" to workspaceId,
        "teammateName" to teammateName,
        "skillUtilization" to skillUtilization,
        "teamwork" to teamwork,
        "performance" to performance,
        "anonymousConfirmed" to anonymousConfirmed,
        "createdAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class MentorProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val roleAndOrg: String = "",
    val avatarKey: String = "ananya",
    val topics: List<String> = emptyList(),
    val verified: Boolean = true,
    val requestStatus: String = MentorRequestStatus.NONE.raw,
    val requestProjectName: String = "",
    val requestNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("userId", userId)
        put("name", name)
        put("roleAndOrg", roleAndOrg)
        put("avatarKey", avatarKey)
        put("topics", topics)
        put("verified", verified)
        put("requestStatus", requestStatus)
        if (requestProjectName.isNotBlank()) put("requestProjectName", requestProjectName)
        if (requestNote.isNotBlank()) put("requestNote", requestNote)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class TeamJoinRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val projectId: String = "",
    val projectTitle: String = "",
    val applicantName: String = "",
    val applicantDegree: String = "",
    val applicantAvatarKey: String = "aarav",
    val requestedRole: String = "",
    val matchedSkills: List<String> = emptyList(),
    val pitchNote: String = "",
    val verified: Boolean = true,
    val status: String = JoinRequestDecision.PENDING.raw,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("userId", userId)
        put("projectId", projectId)
        put("projectTitle", projectTitle)
        put("applicantName", applicantName)
        put("applicantDegree", applicantDegree)
        put("applicantAvatarKey", applicantAvatarKey)
        put("requestedRole", requestedRole)
        put("matchedSkills", matchedSkills)
        if (pitchNote.isNotBlank()) put("pitchNote", pitchNote)
        put("verified", verified)
        put("status", status)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class MentorReviewRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val studentDegree: String = "",
    val studentAvatarKey: String = "aarav",
    val projectTitle: String = "",
    val category: String = ProjectCategory.HACKATHON.label,
    val requestNote: String = "",
    val focusAreas: List<String> = emptyList(),
    val status: String = MentorReviewStatus.PENDING.raw,
    val mentorFeedback: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("userId", userId)
        put("studentName", studentName)
        put("studentDegree", studentDegree)
        put("studentAvatarKey", studentAvatarKey)
        put("projectTitle", projectTitle)
        put("category", category)
        if (requestNote.isNotBlank()) put("requestNote", requestNote)
        put("focusAreas", focusAreas)
        put("status", status)
        if (mentorFeedback.isNotBlank()) put("mentorFeedback", mentorFeedback)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}
