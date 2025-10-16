package com.jules.app.network.model

import com.google.gson.annotations.SerializedName

// region Source Models
data class SourceList(
    val sources: List<Source>,
    val nextPageToken: String?
)

data class Source(
    val name: String,
    val id: String,
    val githubRepo: GithubRepo?
)

data class GithubRepo(
    val owner: String,
    val repo: String
)
// endregion

// region Session Models
data class SessionList(
    val sessions: List<Session>,
    val nextPageToken: String?
)

data class Session(
    val name: String,
    val id: String,
    val title: String,
    val sourceContext: SourceContext,
    val prompt: String,
    val outputs: List<Output>?
)

data class SourceContext(
    val source: String,
    val githubRepoContext: GithubRepoContext?
)

data class GithubRepoContext(
    val startingBranch: String
)

data class Output(
    val pullRequest: PullRequest?
)

data class PullRequest(
    val url: String,
    val title: String,
    val description: String
)
// endregion

// region Activity Models
data class ActivityList(
    val activities: List<Activity>
)

data class Activity(
    val name: String,
    val id: String,
    val createTime: String,
    val originator: String, // "user" or "agent"
    val planGenerated: PlanGenerated?,
    val planApproved: PlanApproved?,
    val progressUpdated: ProgressUpdated?,
    val sessionCompleted: SessionCompleted?,
    val artifacts: List<Artifact>?
)

data class PlanGenerated(
    val plan: Plan
)

data class Plan(
    val id: String,
    val steps: List<PlanStep>
)

data class PlanStep(
    val id: String,
    val title: String,
    val index: Int
)

data class PlanApproved(
    val planId: String
)

data class ProgressUpdated(
    val title: String,
    val description: String?
)

data class SessionCompleted(
    // This object appears to be empty in the example
    val empty: String? = null
)

data class Artifact(
    val changeSet: ChangeSet?,
    val bashOutput: BashOutput?,
    val media: Media?
)

data class ChangeSet(
    val source: String,
    val gitPatch: GitPatch
)

data class GitPatch(
    val baseCommitId: String?,
    val unidiffPatch: String?,
    val suggestedCommitMessage: String?
)

data class BashOutput(
    val command: String,
    val output: String,
    val exitCode: Int?
)

data class Media(
    val data: String,
    @SerializedName("mime_type")
    val mimeType: String
)
// endregion

// region Request Body Models

data class CreateSessionRequest(
    val prompt: String,
    val sourceContext: SourceContext,
    val title: String,
    val automationMode: String? = null, // e.g., "AUTO_CREATE_PR"
    val requirePlanApproval: Boolean? = null
)

data class SendMessageRequest(
    val prompt: String
)

// endregion