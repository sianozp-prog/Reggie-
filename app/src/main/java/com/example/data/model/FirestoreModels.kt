package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

enum class NewsCategory(val code: String, val displayLabel: String) {
    NEWS("NEWS", "Club News"),
    TRANSFERS("TRANSFERS", "Transfers"),
    MATCH_REPORT("MATCH_REPORT", "Match Reports"),
    INJURY_UPDATE("INJURY_UPDATE", "Injury Updates"),
    PRESS_CONFERENCE("PRESS_CONFERENCE", "Press Conferences"),
    PLAYER_NEWS("PLAYER_NEWS", "Player News"),
    TACTICAL_ANALYSIS("TACTICAL_ANALYSIS", "Tactical Analysis");

    companion object {
        fun labelFor(code: String): String {
            return when (code.uppercase()) {
                "FEATURE" -> TACTICAL_ANALYSIS.displayLabel
                else -> entries.firstOrNull { it.code.equals(code, ignoreCase = true) }?.displayLabel
                    ?: code.replace("_", " ")
            }
        }

        fun matchesFilter(articleCategory: String, filterCode: String): Boolean {
            if (filterCode == "ALL") return true
            if (filterCode == TACTICAL_ANALYSIS.code && articleCategory.equals("FEATURE", ignoreCase = true)) {
                return true
            }
            return articleCategory.equals(filterCode, ignoreCase = true)
        }
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val photoUrl: String? = null,
    val role: String = "fan",
    val favoritePlayer: String? = null,
    val notificationsEnabled: Boolean = true,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BookmarkItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val articleId: String = "",
    val title: String = "",
    val category: String = "NEWS",
    val imageUrl: String? = null,
    val savedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ArticleItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val summary: String = "",
    val body: String = "",
    val imageUrl: String? = null,
    val category: String = "NEWS",
    val featured: Boolean = false,
    val demoData: Boolean = false,
    val visibility: String = "PUBLIC",
    val authorId: String = "",
    val authorName: String = "",
    val sourceName: String = "ONLYCFC Editorial Desk",
    val sourceUrl: String? = null,
    val publishedAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TransferItem(
    @DocumentId val id: String = "",
    val playerName: String = "",
    val position: String = "",
    val clubFrom: String = "",
    val clubTo: String = "",
    val direction: String = "INCOMING",
    val dealType: String = "PERMANENT", // PERMANENT, LOAN, CONTRACT_UPDATE
    val status: String = "RUMOUR",      // CONFIRMED, RUMOUR
    val feeText: String = "",
    val sourceName: String = "",
    val publishedDateText: String = "",
    val summary: String = "",
    val visibility: String = "PUBLIC",
    val demoData: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PollItem(
    @DocumentId val id: String = "",
    val question: String = "",
    val options: List<String> = emptyList(),
    val optionCounts: List<Long> = emptyList(),
    val totalVotes: Long = 0L,
    val active: Boolean = true,
    val demoData: Boolean = false,
    val visibility: String = "PUBLIC",
    val createdBy: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PollVote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val pollId: String = "",
    val selectedIndex: Long = 0L,
    val votedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommunityPostItem(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorPhotoUrl: String? = null,
    val title: String = "",
    val body: String = "",
    val topicTag: String = "Matchday",
    val imageUrl: String? = null,
    val likeCount: Long = 0L,
    val commentCount: Long = 0L,
    val status: String = "ACTIVE",
    val demoData: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommentItem(
    @DocumentId val id: String = "",
    val postId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val replyToAuthor: String? = null,
    val body: String = "",
    val status: String = "ACTIVE",
    val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReportItem(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val targetType: String = "POST",
    val targetId: String = "",
    val parentPostId: String? = null,
    val targetSnippet: String = "",
    val reason: String = "",
    val status: String = "OPEN",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val category: String = "NEWS",
    val targetRoute: String = "home",
    val visibility: String = "PUBLIC",
    val demoData: Boolean = false,
    val createdBy: String = "",
    val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MatchPredictionItem(
    @DocumentId val id: String = "",
    val matchId: String = "",
    val userId: String = "",
    val userName: String = "",
    val homeGoals: Long = 0L,
    val awayGoals: Long = 0L,
    val visibility: String = "PUBLIC",
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PlayerRatingItem(
    @DocumentId val id: String = "",
    val matchId: String = "",
    val playerId: String = "",
    val playerName: String = "",
    val userId: String = "",
    val rating: Long = 7L,
    val visibility: String = "PUBLIC",
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EditorialConfig(
    @DocumentId val id: String = "",
    val playerOfTheWeekName: String = "Cole Palmer",
    val playerOfTheWeekPosition: String = "Attacking Midfield",
    val playerOfTheWeekNumber: Long = 20L,
    val playerOfTheWeekBlurb: String = "Sample editorial spotlight — configure in Admin Dashboard.",
    val playerOfTheWeekRating: Double = 8.9,
    val featuredArticleId: String = "",
    val visibility: String = "PUBLIC",
    val demoData: Boolean = true,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MatchOverrideItem(
    @DocumentId val id: String = "",
    val matchId: String = "",
    val homeTeamName: String = "",
    val awayTeamName: String = "",
    val competitionName: String = "",
    val utcDateIso: String = "",
    val status: String = "SCHEDULED",
    val homeScore: Long? = null,
    val awayScore: Long? = null,
    val venue: String = "Stamford Bridge",
    val formationHome: String? = null,
    val formationAway: String? = null,
    val lineupSummary: String? = null,
    val statsSummary: String? = null,
    val timelineSummary: String? = null,
    val visibility: String = "PUBLIC",
    val demoData: Boolean = false,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PlayerStatOverrideItem(
    @DocumentId val id: String = "",
    val playerId: String = "",
    val playerName: String = "",
    val shirtNumber: Long = 0L,
    val position: String = "",
    val nationality: String = "",
    val age: Long = 22L,
    val appearances: Long = 0L,
    val goals: Long = 0L,
    val assists: Long = 0L,
    val cleanSheets: Long = 0L,
    val minutesPlayed: Long = 0L,
    val averageRating: Double = 7.0,
    val heightCm: Long? = null,
    val preferredFoot: String? = null,
    val contractUntil: String? = null,
    val starts: Long? = null,
    val expectedGoals: Double? = null,
    val expectedAssists: Double? = null,
    val shots: Long? = null,
    val shotsOnTarget: Long? = null,
    val chancesCreated: Long? = null,
    val keyPasses: Long? = null,
    val passAccuracy: Long? = null,
    val successfulDribbles: Long? = null,
    val tackles: Long? = null,
    val interceptions: Long? = null,
    val clearances: Long? = null,
    val duelsWon: Long? = null,
    val yellowCards: Long? = null,
    val redCards: Long? = null,
    val bio: String? = null,
    val photoUrl: String? = null,
    val visibility: String = "PUBLIC",
    val demoData: Boolean = false,
    val updatedAt: Timestamp? = null
)
