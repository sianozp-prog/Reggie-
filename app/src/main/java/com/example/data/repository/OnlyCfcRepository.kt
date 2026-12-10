package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.ArticleItem
import com.example.data.model.BookmarkItem
import com.example.data.model.CommentItem
import com.example.data.model.CommunityPostItem
import com.example.data.model.EditorialConfig
import com.example.data.model.MatchOverrideItem
import com.example.data.model.MatchPredictionItem
import com.example.data.model.NotificationItem
import com.example.data.model.PlayerRatingItem
import com.example.data.model.PlayerStatOverrideItem
import com.example.data.model.PollItem
import com.example.data.model.PollVote
import com.example.data.model.ReportItem
import com.example.data.model.TransferItem
import com.example.data.model.UserProfile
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
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class OnlyCfcRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun isOwnerEmailAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.isEmailVerified && user.email.equals("sianozp@gmail.com", ignoreCase = true)
    }

    // --- USER PROFILE & ADMIN STATUS ---

    suspend fun ensureUserProfile(): Result<Unit> {
        var path = "users"
        return try {
            val user = auth.currentUser ?: error("Not signed in")
            val uid = user.uid
            val docRef = db.collection("users").document(uid)
            path = docRef.path
            val snapshot = docRef.get().await()
            val adminDocExists = try {
                db.collection("admins").document(uid).get().await().exists()
            } catch (_: Exception) {
                false
            }
            val resolvedRole = if (isOwnerEmailAdmin() || adminDocExists) "admin" else "fan"

            if (!snapshot.exists()) {
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to (user.displayName?.take(60)?.ifBlank { "Chelsea Supporter" } ?: "Chelsea Supporter"),
                    "role" to resolvedRole,
                    "notificationsEnabled" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                user.email?.take(120)?.let { payload["email"] = it }
                user.photoUrl?.toString()?.take(500)?.let { payload["photoUrl"] = it }
                docRef.set(payload).await()
            } else if (resolvedRole == "admin" && snapshot.getString("role") != "admin") {
                docRef.update(
                    mapOf(
                        "role" to "admin",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap -> snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { e -> handleStreamError(e, OperationType.GET, path, userId) }
        )
    }

    suspend fun updateUserProfile(
        displayName: String,
        favoritePlayer: String?,
        notificationsEnabled: Boolean
    ): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val cleanName = displayName.trim().take(60)
            require(cleanName.isNotEmpty()) { "Display name cannot be empty" }
            val docRef = db.collection("users").document(uid)
            path = docRef.path
            val updates = mutableMapOf<String, Any>(
                "displayName" to cleanName,
                "notificationsEnabled" to notificationsEnabled,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val fav = favoritePlayer?.trim()?.take(80)
            if (!fav.isNullOrEmpty()) {
                updates["favoritePlayer"] = fav
            }
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- BOOKMARKS ---

    fun observeBookmarks(userId: String): Flow<List<BookmarkItem>> = flow {
        val path = "users/$userId/bookmarks"
        emitAll(
            db.collection("users").document(userId).collection("bookmarks")
                .snapshots()
                .map { snap ->
                    snap.toObjects(BookmarkItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.savedAt ?: Timestamp(0, 0) }
                }
                .catch { e -> handleStreamError(e, OperationType.LIST, path, userId) }
        )
    }

    suspend fun toggleBookmark(article: ArticleItem, currentlySaved: Boolean): Result<Unit> {
        var path = "users/bookmarks"
        return try {
            val uid = requireUserId()
            require(article.id.isNotBlank()) { "Article ID required" }
            val docRef = db.collection("users").document(uid).collection("bookmarks").document(article.id)
            path = docRef.path
            if (currentlySaved) {
                docRef.delete().await()
            } else {
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "articleId" to article.id,
                    "title" to article.title.take(160),
                    "category" to article.category.take(40),
                    "savedAt" to FieldValue.serverTimestamp()
                )
                article.imageUrl?.takeIf { it.isNotBlank() }?.take(500)?.let { payload["imageUrl"] = it }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- ARTICLES ---

    fun observeArticles(): Flow<List<ArticleItem>> = flow {
        val path = "articles"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ArticleItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.publishedAt ?: Timestamp(0, 0) }
                }
                .catch { e -> handleStreamError(e, OperationType.LIST, path) }
        )
    }

    suspend fun saveArticle(
        articleId: String?,
        title: String,
        summary: String,
        body: String,
        imageUrl: String?,
        category: String,
        featured: Boolean,
        demoData: Boolean = false,
        sourceName: String = "ONLYCFC Editorial Desk",
        sourceUrl: String? = null
    ): Result<Unit> {
        var path = "articles"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(160)
            val cleanSummary = summary.trim().take(400)
            val cleanBody = body.trim().take(8000)
            val cleanSourceName = sourceName.trim().ifBlank { "ONLYCFC Editorial Desk" }.take(80)
            require(cleanTitle.length >= 3) { "Headline must be at least 3 characters" }
            require(cleanSummary.length >= 3) { "Summary must be at least 3 characters" }
            require(cleanBody.length >= 3) { "Article body must be at least 3 characters" }

            val col = db.collection("articles")
            if (articleId.isNullOrBlank()) {
                val docRef = col.document()
                path = docRef.path
                val payload = mutableMapOf<String, Any>(
                    "title" to cleanTitle,
                    "summary" to cleanSummary,
                    "body" to cleanBody,
                    "category" to category,
                    "featured" to featured,
                    "demoData" to demoData,
                    "visibility" to "PUBLIC",
                    "authorId" to uid,
                    "authorName" to (auth.currentUser?.displayName?.take(60) ?: "ONLYCFC Admin"),
                    "sourceName" to cleanSourceName,
                    "publishedAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                imageUrl?.trim()?.takeIf { it.isNotEmpty() }?.take(500)?.let { payload["imageUrl"] = it }
                sourceUrl?.trim()?.takeIf { it.isNotEmpty() }?.take(500)?.let { payload["sourceUrl"] = it }
                docRef.set(payload).await()
            } else {
                val docRef = col.document(articleId)
                path = docRef.path
                val updates = mutableMapOf<String, Any>(
                    "title" to cleanTitle,
                    "summary" to cleanSummary,
                    "body" to cleanBody,
                    "category" to category,
                    "featured" to featured,
                    "demoData" to demoData,
                    "sourceName" to cleanSourceName,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                imageUrl?.trim()?.takeIf { it.isNotEmpty() }?.take(500)?.let { updates["imageUrl"] = it }
                sourceUrl?.trim()?.takeIf { it.isNotEmpty() }?.take(500)?.let { updates["sourceUrl"] = it }
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteArticle(articleId: String): Result<Unit> = deleteDoc("articles", articleId)

    // --- TRANSFERS ---

    fun observeTransfers(): Flow<List<TransferItem>> = flow {
        val path = "transfers"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(TransferItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { e -> handleStreamError(e, OperationType.LIST, path) }
        )
    }

    suspend fun saveTransfer(item: TransferItem): Result<Unit> {
        var path = "transfers"
        return try {
            requireUserId()
            require(item.playerName.trim().length >= 2) { "Player name required" }
            val col = db.collection("transfers")
            if (item.id.isBlank()) {
                val docRef = col.document()
                path = docRef.path
                val payload = mapOf(
                    "playerName" to item.playerName.trim().take(80),
                    "position" to item.position.trim().ifBlank { "Midfielder" }.take(40),
                    "clubFrom" to item.clubFrom.trim().ifBlank { "TBC" }.take(80),
                    "clubTo" to item.clubTo.trim().ifBlank { "Chelsea FC" }.take(80),
                    "direction" to item.direction,
                    "dealType" to item.dealType,
                    "status" to item.status,
                    "feeText" to item.feeText.trim().ifBlank { "Undisclosed" }.take(60),
                    "sourceName" to item.sourceName.trim().ifBlank { "Club Report" }.take(80),
                    "publishedDateText" to item.publishedDateText.trim().ifBlank { "Today" }.take(40),
                    "summary" to item.summary.trim().ifBlank { "Transfer update" }.take(500),
                    "visibility" to "PUBLIC",
                    "demoData" to item.demoData,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val docRef = col.document(item.id)
                path = docRef.path
                docRef.update(
                    mapOf(
                        "playerName" to item.playerName.trim().take(80),
                        "position" to item.position.trim().ifBlank { "Midfielder" }.take(40),
                        "clubFrom" to item.clubFrom.trim().ifBlank { "TBC" }.take(80),
                        "clubTo" to item.clubTo.trim().ifBlank { "Chelsea FC" }.take(80),
                        "direction" to item.direction,
                        "dealType" to item.dealType,
                        "status" to item.status,
                        "feeText" to item.feeText.trim().ifBlank { "Undisclosed" }.take(60),
                        "sourceName" to item.sourceName.trim().ifBlank { "Club Report" }.take(80),
                        "publishedDateText" to item.publishedDateText.trim().ifBlank { "Today" }.take(40),
                        "summary" to item.summary.trim().ifBlank { "Transfer update" }.take(500),
                        "demoData" to item.demoData,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTransfer(transferId: String): Result<Unit> = deleteDoc("transfers", transferId)

    // --- POLLS & VOTES ---

    fun observePolls(): Flow<List<PollItem>> = flow {
        val path = "polls"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(PollItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { e -> handleStreamError(e, OperationType.LIST, path) }
        )
    }

    suspend fun getUserPollVotes(pollIds: List<String>, userId: String): Map<String, Int> {
        val result = mutableMapOf<String, Int>()
        for (pollId in pollIds) {
            try {
                val snap = db.collection("polls").document(pollId)
                    .collection("votes").document(userId).get().await()
                if (snap.exists()) {
                    val idx = (snap.get("selectedIndex") as? Number)?.toInt()
                    if (idx != null) result[pollId] = idx
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Ignore individual vote read failure
            }
        }
        return result
    }

    suspend fun createPoll(question: String, options: List<String>, demoData: Boolean = false): Result<Unit> {
        var path = "polls"
        return try {
            val uid = requireUserId()
            val cleanQ = question.trim().take(200)
            val cleanOpts = options.map { it.trim() }.filter { it.isNotEmpty() }.take(6)
            require(cleanQ.length >= 3) { "Poll question must be at least 3 characters" }
            require(cleanOpts.size >= 2) { "Provide at least 2 poll options" }
            val docRef = db.collection("polls").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "question" to cleanQ,
                    "options" to cleanOpts,
                    "optionCounts" to List(cleanOpts.size) { 0L },
                    "totalVotes" to 0L,
                    "active" to true,
                    "demoData" to demoData,
                    "visibility" to "PUBLIC",
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun castPollVote(poll: PollItem, selectedIndex: Int): Result<Unit> {
        var path = "polls/${poll.id}"
        return try {
            val uid = requireUserId()
            require(poll.id.isNotBlank()) { "Poll ID required" }
            require(selectedIndex in poll.options.indices) { "Invalid option selected" }
            val pollRef = db.collection("polls").document(poll.id)
            val voteRef = pollRef.collection("votes").document(uid)
            path = voteRef.path

            val newCounts = poll.optionCounts.toMutableList()
            while (newCounts.size < poll.options.size) newCounts.add(0L)
            newCounts[selectedIndex] = newCounts[selectedIndex] + 1L

            val batch = db.batch()
            batch.set(
                voteRef,
                mapOf(
                    "userId" to uid,
                    "pollId" to poll.id,
                    "selectedIndex" to selectedIndex.toLong(),
                    "votedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                pollRef,
                mapOf(
                    "optionCounts" to newCounts,
                    "totalVotes" to (poll.totalVotes + 1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun setPollActive(poll: PollItem, active: Boolean): Result<Unit> {
        var path = "polls/${poll.id}"
        return try {
            requireUserId()
            val docRef = db.collection("polls").document(poll.id)
            path = docRef.path
            docRef.update(
                mapOf(
                    "active" to active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- COMMUNITY POSTS, LIKES & COMMENTS ---

    fun observeCommunityPosts(): Flow<List<CommunityPostItem>> = flow {
        val path = "communityPosts"
        emitAll(
            db.collection(path)
                .whereEqualTo("status", "ACTIVE")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CommunityPostItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { e -> handleStreamError(e, OperationType.LIST, path) }
        )
    }

    fun observeLikedPostIds(userId: String): Flow<Set<String>> = flow {
        val path = "users/$userId/likedPosts"
        emitAll(
            db.collection("users").document(userId).collection("likedPosts")
                .snapshots()
                .map { snap -> snap.documents.map { it.id }.toSet() }
                .catch { e -> handleStreamError(e, OperationType.LIST, path, userId) }
        )
    }

    suspend fun createCommunityPost(title: String, body: String, topicTag: String): Result<Unit> {
        var path = "communityPosts"
        return try {
            val uid = requireUserId()
            val user = auth.currentUser
            val cleanTitle = title.trim().take(120)
            val cleanBody = body.trim().take(2000)
            val cleanTag = topicTag.trim().ifBlank { "Matchday" }.take(40)
            require(cleanTitle.length >= 2) { "Title must be at least 2 characters" }
            require(cleanBody.length >= 2) { "Post content must be at least 2 characters" }

            val docRef = db.collection("communityPosts").document()
            path = docRef.path
            val payload = mutableMapOf<String, Any>(
                "authorId" to uid,
                "authorName" to (user?.displayName?.take(60)?.ifBlank { "Chelsea Fan" } ?: "Chelsea Fan"),
                "title" to cleanTitle,
                "body" to cleanBody,
                "topicTag" to cleanTag,
                "likeCount" to 0L,
                "commentCount" to 0L,
                "status" to "ACTIVE",
                "demoData" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            user?.photoUrl?.toString()?.take(500)?.let { payload["authorPhotoUrl"] = it }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun togglePostLike(post: CommunityPostItem, currentlyLiked: Boolean): Result<Unit> {
        var path = "communityPosts/${post.id}"
        return try {
            val uid = requireUserId()
            val postRef = db.collection("communityPosts").document(post.id)
            val likeRef = db.collection("users").document(uid).collection("likedPosts").document(post.id)
            path = postRef.path

            val batch = db.batch()
            if (currentlyLiked) {
                batch.delete(likeRef)
                batch.update(
                    postRef,
                    mapOf(
                        "likeCount" to (post.likeCount - 1L).coerceAtLeast(0L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.set(
                    likeRef,
                    mapOf(
                        "userId" to uid,
                        "postId" to post.id,
                        "likedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    postRef,
                    mapOf(
                        "likeCount" to (post.likeCount + 1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeComments(postId: String, includeHidden: Boolean = false): Flow<List<CommentItem>> = flow {
        val path = "communityPosts/$postId/comments"
        val query = if (includeHidden) {
            db.collection("communityPosts").document(postId).collection("comments")
        } else {
            db.collection("communityPosts").document(postId).collection("comments")
                .whereEqualTo("status", "ACTIVE")
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(CommentItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { e -> handleStreamError(e, OperationType.LIST, path) }
        )
    }

    suspend fun addComment(post: CommunityPostItem, body: String, replyToAuthor: String? = null): Result<Unit> {
        var path = "communityPosts/${post.id}/comments"
        return try {
            val uid = requireUserId()
            val cleanBody = body.trim().take(1000)
            require(cleanBody.isNotEmpty()) { "Comment cannot be empty" }
            val postRef = db.collection("communityPosts").document(post.id)
            val commentRef = postRef.collection("comments").document()
            path = commentRef.path

            val commentPayload = mutableMapOf<String, Any>(
                "postId" to post.id,
                "authorId" to uid,
                "authorName" to (auth.currentUser?.displayName?.take(60)?.ifBlank { "Chelsea Fan" } ?: "Chelsea Fan"),
                "body" to cleanBody,
                "status" to "ACTIVE",
                "createdAt" to FieldValue.serverTimestamp()
            )
            replyToAuthor?.trim()?.takeIf { it.isNotEmpty() }?.take(60)?.let {
                commentPayload["replyToAuthor"] = it
            }

            val batch = db.batch()
            batch.set(commentRef, commentPayload)
            batch.update(
                postRef,
                mapOf(
                    "commentCount" to (post.commentCount + 1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun moderatePostStatus(postId: String, newStatus: String): Result<Unit> {
        var path = "communityPosts/$postId"
        return try {
            requireUserId()
            db.collection("communityPosts").document(postId)
                .update(mapOf("status" to newStatus, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCommunityPost(postId: String): Result<Unit> = deleteDoc("communityPosts", postId)

    suspend fun moderateCommentStatus(postId: String, commentId: String, newStatus: String): Result<Unit> {
        val path = "communityPosts/$postId/comments/$commentId"
        return try {
            requireUserId()
            db.document(path).update(mapOf("status" to newStatus)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- REPORTS & MODERATION ---

    fun observeReports(isAdmin: Boolean, userId: String): Flow<List<ReportItem>> = flow {
        val path = "reports"
        val query = if (isAdmin) {
            db.collection(path)
        } else {
            db.collection(path).whereEqualTo("reporterId", userId)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(ReportItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { e -> handleStreamError(e, OperationType.LIST, path, userId) }
        )
    }

    suspend fun submitReport(
        targetType: String,
        targetId: String,
        parentPostId: String?,
        targetSnippet: String,
        reason: String
    ): Result<Unit> {
        var path = "reports"
        return try {
            val uid = requireUserId()
            val cleanReason = reason.trim().take(300)
            require(cleanReason.length >= 3) { "Please describe the reason (3+ chars)" }
            val docRef = db.collection("reports").document()
            path = docRef.path
            val payload = mutableMapOf<String, Any>(
                "reporterId" to uid,
                "targetType" to targetType,
                "targetId" to targetId.take(128),
                "targetSnippet" to targetSnippet.trim().ifBlank { "Reported content" }.take(200),
                "reason" to cleanReason,
                "status" to "OPEN",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            parentPostId?.takeIf { it.isNotBlank() }?.take(128)?.let { payload["parentPostId"] = it }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun resolveReport(reportId: String, status: String): Result<Unit> {
        val path = "reports/$reportId"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf(
                    "status" to status,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- MATCH PREDICTIONS & PLAYER RATINGS ---

    fun observeMatchPredictions(): Flow<List<MatchPredictionItem>> = flow {
        val path = "matchPredictions"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap -> snap.toObjects(MatchPredictionItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { e -> handleStreamError(e, OperationType.LIST, path) }
        )
    }

    suspend fun saveMatchPrediction(matchId: String, homeGoals: Int, awayGoals: Int): Result<Unit> {
        var path = "matchPredictions"
        return try {
            val uid = requireUserId()
            val docId = "${matchId}_${uid}".take(128)
            val docRef = db.collection("matchPredictions").document(docId)
            path = docRef.path
            docRef.set(
                mapOf(
                    "matchId" to matchId.take(64),
                    "userId" to uid,
                    "userName" to (auth.currentUser?.displayName?.take(60) ?: "Chelsea Fan"),
                    "homeGoals" to homeGoals.coerceIn(0, 20).toLong(),
                    "awayGoals" to awayGoals.coerceIn(0, 20).toLong(),
                    "visibility" to "PUBLIC",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observePlayerRatings(): Flow<List<PlayerRatingItem>> = flow {
        val path = "playerRatings"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap -> snap.toObjects(PlayerRatingItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { e -> handleStreamError(e, OperationType.LIST, path) }
        )
    }

    suspend fun savePlayerRating(matchId: String, playerId: String, playerName: String, rating: Int): Result<Unit> {
        var path = "playerRatings"
        return try {
            val uid = requireUserId()
            val docId = "${matchId}_${playerId}_${uid}".take(128)
            val docRef = db.collection("playerRatings").document(docId)
            path = docRef.path
            docRef.set(
                mapOf(
                    "matchId" to matchId.take(64),
                    "playerId" to playerId.take(64),
                    "playerName" to playerName.trim().ifBlank { "Player" }.take(80),
                    "userId" to uid,
                    "rating" to rating.coerceIn(1, 10).toLong(),
                    "visibility" to "PUBLIC",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- NOTIFICATIONS ---

    fun observeNotifications(): Flow<List<NotificationItem>> = flow {
        val path = "notifications"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(NotificationItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { e -> handleStreamError(e, OperationType.LIST, path) }
        )
    }

    suspend fun publishNotification(title: String, message: String, category: String, targetRoute: String): Result<Unit> {
        var path = "notifications"
        return try {
            val uid = requireUserId()
            require(title.trim().length >= 2 && message.trim().length >= 2) { "Title and message required" }
            val docRef = db.collection("notifications").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "title" to title.trim().take(120),
                    "message" to message.trim().take(400),
                    "category" to category,
                    "targetRoute" to targetRoute.ifBlank { "home" }.take(60),
                    "visibility" to "PUBLIC",
                    "demoData" to false,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- EDITORIAL CONFIG & OVERRIDES ---

    fun observeEditorialConfig(): Flow<EditorialConfig?> = flow {
        val path = "appConfig/editorial"
        emitAll(
            db.collection("appConfig")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(EditorialConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .firstOrNull()
                }
                .catch { e -> handleStreamError(e, OperationType.LIST, path) }
        )
    }

    suspend fun saveEditorialConfig(config: EditorialConfig): Result<Unit> {
        val path = "appConfig/editorial"
        return try {
            requireUserId()
            db.document(path).set(
                mapOf(
                    "playerOfTheWeekName" to config.playerOfTheWeekName.trim().ifBlank { "Cole Palmer" }.take(80),
                    "playerOfTheWeekPosition" to config.playerOfTheWeekPosition.trim().ifBlank { "Attacking Midfield" }.take(40),
                    "playerOfTheWeekNumber" to config.playerOfTheWeekNumber.coerceIn(1L, 99L),
                    "playerOfTheWeekBlurb" to config.playerOfTheWeekBlurb.trim().ifBlank { "Standout Chelsea performer" }.take(300),
                    "playerOfTheWeekRating" to config.playerOfTheWeekRating.coerceIn(1.0, 10.0),
                    "featuredArticleId" to config.featuredArticleId.take(128),
                    "visibility" to "PUBLIC",
                    "demoData" to config.demoData,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeMatchOverrides(): Flow<List<MatchOverrideItem>> = flow {
        val path = "matchOverrides"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap -> snap.toObjects(MatchOverrideItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { e -> handleStreamError(e, OperationType.LIST, path) }
        )
    }

    suspend fun saveMatchOverride(item: MatchOverrideItem): Result<Unit> {
        var path = "matchOverrides"
        return try {
            requireUserId()
            val id = item.matchId.trim().ifBlank { "match_${System.currentTimeMillis()}" }.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            val docRef = db.collection("matchOverrides").document(id)
            path = docRef.path
            val payload = mutableMapOf<String, Any>(
                "matchId" to id,
                "homeTeamName" to item.homeTeamName.trim().ifBlank { "Chelsea FC" }.take(80),
                "awayTeamName" to item.awayTeamName.trim().ifBlank { "Opponent" }.take(80),
                "competitionName" to item.competitionName.trim().ifBlank { "Premier League" }.take(80),
                "utcDateIso" to item.utcDateIso.trim().ifBlank { "2026-12-12T15:00:00Z" }.take(40),
                "status" to item.status.trim().ifBlank { "SCHEDULED" }.take(30),
                "venue" to item.venue.trim().ifBlank { "Stamford Bridge" }.take(100),
                "visibility" to "PUBLIC",
                "demoData" to item.demoData,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            item.homeScore?.let { payload["homeScore"] = it.coerceIn(0L, 30L) }
            item.awayScore?.let { payload["awayScore"] = it.coerceIn(0L, 30L) }
            item.formationHome?.takeIf { it.isNotBlank() }?.take(20)?.let { payload["formationHome"] = it }
            item.formationAway?.takeIf { it.isNotBlank() }?.take(20)?.let { payload["formationAway"] = it }
            item.lineupSummary?.takeIf { it.isNotBlank() }?.take(1500)?.let { payload["lineupSummary"] = it }
            item.statsSummary?.takeIf { it.isNotBlank() }?.take(1500)?.let { payload["statsSummary"] = it }
            item.timelineSummary?.takeIf { it.isNotBlank() }?.take(1500)?.let { payload["timelineSummary"] = it }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observePlayerStatOverrides(): Flow<List<PlayerStatOverrideItem>> = flow {
        val path = "playerStatOverrides"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap -> snap.toObjects(PlayerStatOverrideItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { e -> handleStreamError(e, OperationType.LIST, path) }
        )
    }

    suspend fun savePlayerStatOverride(item: PlayerStatOverrideItem): Result<Unit> {
        var path = "playerStatOverrides"
        return try {
            requireUserId()
            val id = item.playerId.trim().ifBlank {
                item.playerName.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
            }.take(64)
            val docRef = db.collection("playerStatOverrides").document(id)
            path = docRef.path
            val payload = mutableMapOf<String, Any>(
                "playerId" to id,
                "playerName" to item.playerName.trim().ifBlank { "Player" }.take(80),
                "shirtNumber" to item.shirtNumber.coerceIn(1L, 99L),
                "position" to item.position.trim().ifBlank { "Midfielder" }.take(40),
                "nationality" to item.nationality.trim().ifBlank { "England" }.take(60),
                "age" to item.age.coerceIn(15L, 50L),
                "appearances" to item.appearances.coerceAtLeast(0L),
                "goals" to item.goals.coerceAtLeast(0L),
                "assists" to item.assists.coerceAtLeast(0L),
                "cleanSheets" to item.cleanSheets.coerceAtLeast(0L),
                "minutesPlayed" to item.minutesPlayed.coerceAtLeast(0L),
                "averageRating" to item.averageRating.coerceIn(0.0, 10.0),
                "visibility" to "PUBLIC",
                "demoData" to item.demoData,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            item.heightCm?.let { payload["heightCm"] = it.coerceIn(140L, 225L) }
            item.preferredFoot?.takeIf { it.isNotBlank() }?.take(20)?.let { payload["preferredFoot"] = it }
            item.contractUntil?.takeIf { it.isNotBlank() }?.take(30)?.let { payload["contractUntil"] = it }
            item.starts?.let { payload["starts"] = it.coerceAtLeast(0L) }
            item.expectedGoals?.let { payload["expectedGoals"] = it.coerceAtLeast(0.0) }
            item.expectedAssists?.let { payload["expectedAssists"] = it.coerceAtLeast(0.0) }
            item.shots?.let { payload["shots"] = it.coerceAtLeast(0L) }
            item.shotsOnTarget?.let { payload["shotsOnTarget"] = it.coerceAtLeast(0L) }
            item.chancesCreated?.let { payload["chancesCreated"] = it.coerceAtLeast(0L) }
            item.keyPasses?.let { payload["keyPasses"] = it.coerceAtLeast(0L) }
            item.passAccuracy?.let { payload["passAccuracy"] = it.coerceIn(0L, 100L) }
            item.successfulDribbles?.let { payload["successfulDribbles"] = it.coerceAtLeast(0L) }
            item.tackles?.let { payload["tackles"] = it.coerceAtLeast(0L) }
            item.interceptions?.let { payload["interceptions"] = it.coerceAtLeast(0L) }
            item.clearances?.let { payload["clearances"] = it.coerceAtLeast(0L) }
            item.duelsWon?.let { payload["duelsWon"] = it.coerceAtLeast(0L) }
            item.yellowCards?.let { payload["yellowCards"] = it.coerceAtLeast(0L) }
            item.redCards?.let { payload["redCards"] = it.coerceAtLeast(0L) }
            item.bio?.takeIf { it.isNotBlank() }?.take(1000)?.let { payload["bio"] = it }
            item.photoUrl?.takeIf { it.isNotBlank() }?.take(500)?.let { payload["photoUrl"] = it }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- ADMIN DEMO SEEDER ---

    suspend fun seedDemoEditorialData(): Result<Unit> {
        var path = "articles"
        return try {
            val uid = requireUserId()
            val batch = db.batch()
            DemoEditorialCatalog.demoArticles.forEach { a ->
                val ref = db.collection("articles").document(a.id)
                path = ref.path
                batch.set(
                    ref,
                    mapOf(
                        "title" to a.title,
                        "summary" to a.summary,
                        "body" to a.body,
                        "category" to a.category,
                        "featured" to a.featured,
                        "demoData" to true,
                        "visibility" to "PUBLIC",
                        "authorId" to uid,
                        "authorName" to a.authorName,
                        "sourceName" to a.sourceName,
                        "publishedAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            DemoEditorialCatalog.demoTransfers.forEach { t ->
                val ref = db.collection("transfers").document(t.id)
                batch.set(
                    ref,
                    mapOf(
                        "playerName" to t.playerName,
                        "position" to t.position,
                        "clubFrom" to t.clubFrom,
                        "clubTo" to t.clubTo,
                        "direction" to t.direction,
                        "dealType" to t.dealType,
                        "status" to t.status,
                        "feeText" to t.feeText,
                        "sourceName" to t.sourceName,
                        "publishedDateText" to t.publishedDateText,
                        "summary" to t.summary,
                        "visibility" to "PUBLIC",
                        "demoData" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            DemoEditorialCatalog.demoPolls.forEach { p ->
                val ref = db.collection("polls").document(p.id)
                batch.set(
                    ref,
                    mapOf(
                        "question" to p.question,
                        "options" to p.options,
                        "optionCounts" to p.optionCounts,
                        "totalVotes" to p.totalVotes,
                        "active" to p.active,
                        "demoData" to true,
                        "visibility" to "PUBLIC",
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            DemoEditorialCatalog.demoPosts.forEach { post ->
                val ref = db.collection("communityPosts").document(post.id)
                batch.set(
                    ref,
                    mapOf(
                        "authorId" to uid,
                        "authorName" to post.authorName,
                        "title" to post.title,
                        "body" to post.body,
                        "topicTag" to post.topicTag,
                        "likeCount" to 0L,
                        "commentCount" to 0L,
                        "status" to "ACTIVE",
                        "demoData" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            DemoEditorialCatalog.demoNotifications.forEach { n ->
                val ref = db.collection("notifications").document(n.id)
                batch.set(
                    ref,
                    mapOf(
                        "title" to n.title,
                        "message" to n.message,
                        "category" to n.category,
                        "targetRoute" to n.targetRoute,
                        "visibility" to "PUBLIC",
                        "demoData" to true,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            val cfg = DemoEditorialCatalog.demoEditorialConfig
            batch.set(
                db.collection("appConfig").document("editorial"),
                mapOf(
                    "playerOfTheWeekName" to cfg.playerOfTheWeekName,
                    "playerOfTheWeekPosition" to cfg.playerOfTheWeekPosition,
                    "playerOfTheWeekNumber" to cfg.playerOfTheWeekNumber,
                    "playerOfTheWeekBlurb" to cfg.playerOfTheWeekBlurb,
                    "playerOfTheWeekRating" to cfg.playerOfTheWeekRating,
                    "featuredArticleId" to cfg.featuredArticleId,
                    "visibility" to "PUBLIC",
                    "demoData" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteMyAccountData(): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val userDocRef = db.collection("users").document(uid)
            path = userDocRef.path

            val bookmarksSnap = userDocRef.collection("bookmarks").get().await()
            val likedSnap = userDocRef.collection("likedPosts").get().await()
            val predictionsSnap = db.collection("matchPredictions").whereEqualTo("userId", uid).get().await()
            val ratingsSnap = db.collection("playerRatings").whereEqualTo("userId", uid).get().await()

            val refs = buildList {
                addAll(bookmarksSnap.documents.map { it.reference })
                addAll(likedSnap.documents.map { it.reference })
                addAll(predictionsSnap.documents.map { it.reference })
                addAll(ratingsSnap.documents.map { it.reference })
                add(userDocRef)
            }
            refs.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { batch.delete(it) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private suspend fun deleteDoc(collection: String, id: String): Result<Unit> {
        val path = "$collection/$id"
        return try {
            requireUserId()
            require(id.isNotBlank()) { "Document ID required" }
            db.collection(collection).document(id).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private fun handleStreamError(
        error: Throwable,
        operationType: OperationType,
        path: String,
        expectedUid: String? = null
    ): Nothing {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        val currentUid = auth.currentUser?.uid
        if (exceptionToLog != null && (expectedUid == null || currentUid == expectedUid) && currentUid != null) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }
}
