package com.example.data.repository

import com.example.data.model.ArticleItem
import com.example.data.model.CommunityPostItem
import com.example.data.model.EditorialConfig
import com.example.data.model.NotificationItem
import com.example.data.model.PlayerStatOverrideItem
import com.example.data.model.PollItem
import com.example.data.model.TransferItem
import com.google.firebase.Timestamp

/**
 * Clearly-labelled demonstration editorial content used for initial Admin seeding
 * and as labelled [DEMO] preview cards when Firestore has not yet been populated.
 * Live match scores, fixtures, and standings are NEVER fabricated here.
 */
object DemoEditorialCatalog {

    val demoEditorialConfig = EditorialConfig(
        id = "editorial",
        playerOfTheWeekName = "Cole Palmer",
        playerOfTheWeekPosition = "Attacking Midfielder",
        playerOfTheWeekNumber = 20L,
        playerOfTheWeekBlurb = "Sample Spotlight: Orchestrated Chelsea's final-third patterns with clinical chance creation and penalty-box composure.",
        playerOfTheWeekRating = 8.9,
        featuredArticleId = "demo_article_featured",
        visibility = "PUBLIC",
        demoData = true,
        updatedAt = Timestamp.now()
    )

    val demoArticles: List<ArticleItem> = listOf(
        ArticleItem(
            id = "demo_article_featured",
            title = "Tactical Breakdown: How Chelsea Overload the Half-Spaces Under the Lights",
            summary = "Sample Editorial: Examining the inverted full-back rotations and central triangle spacing creating high-value cutbacks at Stamford Bridge.",
            body = "DEMONSTRATION EDITORIAL ARTICLE — Replace or edit anytime via the ONLYCFC Admin Dashboard.\n\nChelsea's build-up structure has evolved around patient central progression paired with explosive width on the flanks. When the right-sided full-back tucks beside the pivot, the #10 drifts into the right half-space pocket, pinning the opposition's left-sided centre-back and opening passing lanes between the lines.\n\nFrom a pressing perspective, triggering traps near the touchline allows Chelsea's midfielders to win possession high and immediately release runners behind a disorganized back line.",
            category = "TACTICAL_ANALYSIS",
            featured = true,
            demoData = true,
            visibility = "PUBLIC",
            authorId = "demo_desk",
            authorName = "ONLYCFC Editorial Desk",
            sourceName = "ONLYCFC Tactical Desk",
            publishedAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        ),
        ArticleItem(
            id = "demo_article_training",
            title = "Cobham Notebook: Midfield Intensity and Set-Piece Rehearsals Ahead of Matchday",
            summary = "Sample Editorial: Inside this week's double sessions focusing on counter-pressing triggers and near-post corner routines.",
            body = "DEMONSTRATION EDITORIAL ARTICLE — Publish live club updates from the Admin Dashboard.\n\nTraining intensity at Cobham remained sharp throughout the week as the squad worked through compact 7v7 transition drills and late-stage attacking patterns. Set-piece coaches spent extended blocks refining near-post flick-ons and second-phase box coverage.",
            category = "NEWS",
            featured = false,
            demoData = true,
            visibility = "PUBLIC",
            authorId = "demo_desk",
            authorName = "ONLYCFC Editorial Desk",
            sourceName = "Cobham Briefing",
            publishedAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        ),
        ArticleItem(
            id = "demo_article_bridge",
            title = "Matchday Briefing: Key Battles That Decide Six-Pointers at the Bridge",
            summary = "Sample Editorial: Midfield ball recovery, transition control, and bench impact remain decisive in tight Premier League fixtures.",
            body = "DEMONSTRATION EDITORIAL ARTICLE — Replace with your own match previews in the Admin Dashboard.\n\nWinning the second-ball battle in central zones sets the tempo at Stamford Bridge. Supporters can submit their predicted XI, match scoreline, and post-match 1–10 player ratings directly inside the Match Centre.",
            category = "MATCH_REPORT",
            featured = false,
            demoData = true,
            visibility = "PUBLIC",
            authorId = "demo_desk",
            authorName = "ONLYCFC Editorial Desk",
            sourceName = "Matchday Desk",
            publishedAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        ),
        ArticleItem(
            id = "demo_article_injuries",
            title = "Cobham Fitness Bulletin: Load Management & Recovery Protocols Ahead of Weekend",
            summary = "Sample Editorial: Medical and sports science staff calibrate training minutes for returning first-team defenders.",
            body = "DEMONSTRATION EDITORIAL ARTICLE — Update official injury status bulletins via the Admin Dashboard.\n\nChelsea's medical department continues individualized pitch-reconditioning blocks for returning squad members while monitoring high-speed running loads ahead of a busy domestic and European schedule.",
            category = "INJURY_UPDATE",
            featured = false,
            demoData = true,
            visibility = "PUBLIC",
            authorId = "demo_desk",
            authorName = "ONLYCFC Editorial Desk",
            sourceName = "Cobham Fitness Desk",
            publishedAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        ),
        ArticleItem(
            id = "demo_article_presser",
            title = "Press Conference Notes: Squad Rotation, Mentality & Home Advantage",
            summary = "Sample Editorial: Key takeaways from the pre-match media briefing at Cobham ahead of Premier League action.",
            body = "DEMONSTRATION EDITORIAL ARTICLE — Summarize manager press conferences via Admin Control Room.\n\nThe head coach emphasized squad depth across all competitions, noting that internal competition in midfield and wide positions continues to elevate matchday standards.",
            category = "PRESS_CONFERENCE",
            featured = false,
            demoData = true,
            visibility = "PUBLIC",
            authorId = "demo_desk",
            authorName = "ONLYCFC Editorial Desk",
            sourceName = "Cobham Media Room",
            publishedAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        ),
        ArticleItem(
            id = "demo_article_player",
            title = "Player Spotlight: Midfield Ball Progression & Creativity Metrics",
            summary = "Sample Editorial: A closer look at Chelsea's progressive passers and ball carriers dictating tempo.",
            body = "DEMONSTRATION EDITORIAL ARTICLE — Publish individual player stories in Player News.\n\nProgressive carries and line-breaking passes from deep midfield remain foundational to Chelsea's attacking output, enabling quick combinations into the front three.",
            category = "PLAYER_NEWS",
            featured = false,
            demoData = true,
            visibility = "PUBLIC",
            authorId = "demo_desk",
            authorName = "ONLYCFC Editorial Desk",
            sourceName = "ONLYCFC Player Watch",
            publishedAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        ),
        ArticleItem(
            id = "demo_article_transfer_news",
            title = "Transfer Notebook: Scouting Targets & Contract Renewal Priorities",
            summary = "Sample Editorial: How the sporting structure balances first-team squad continuity with long-term recruitment.",
            body = "DEMONSTRATION EDITORIAL ARTICLE — Keep transfer rumours clearly separated from confirmed club announcements.\n\nChelsea's recruitment desk continues evaluating defensive depth and contract renewals for core young internationals ahead of upcoming registration windows.",
            category = "TRANSFERS",
            featured = false,
            demoData = true,
            visibility = "PUBLIC",
            authorId = "demo_desk",
            authorName = "ONLYCFC Editorial Desk",
            sourceName = "ONLYCFC Transfer Desk",
            publishedAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
    )

    val demoTransfers: List<TransferItem> = listOf(
        TransferItem(
            id = "demo_transfer_confirmed_1",
            playerName = "Estêvão Willian",
            position = "Right Winger",
            clubFrom = "Palmeiras",
            clubTo = "Chelsea FC",
            direction = "INCOMING",
            dealType = "PERMANENT",
            status = "CONFIRMED",
            feeText = "Reported £29m + add-ons",
            sourceName = "Official Club Statement (Demo Entry)",
            publishedDateText = "Confirmed Agreement",
            summary = "Demonstration confirmed transfer record: Agreement announced ahead of scheduled arrival.",
            visibility = "PUBLIC",
            demoData = true
        ),
        TransferItem(
            id = "demo_transfer_contract_1",
            playerName = "Core Midfield Contract Extension",
            position = "Midfielder",
            clubFrom = "Chelsea FC",
            clubTo = "Chelsea FC",
            direction = "INCOMING",
            dealType = "CONTRACT_UPDATE",
            status = "CONFIRMED",
            feeText = "Long-Term Renewal",
            sourceName = "Club Contract Update (Demo)",
            publishedDateText = "Contract Update",
            summary = "Demonstration contract update: Sample entry tracking first-team contract renewals.",
            visibility = "PUBLIC",
            demoData = true
        ),
        TransferItem(
            id = "demo_transfer_rumour_1",
            playerName = "Central Defender Target",
            position = "Centre-Back",
            clubFrom = "European Club",
            clubTo = "Chelsea FC",
            direction = "INCOMING",
            dealType = "PERMANENT",
            status = "RUMOUR",
            feeText = "Fee Undisclosed (Speculation)",
            sourceName = "Transfer Desk Rumour Mill (Demo)",
            publishedDateText = "Recent Report",
            summary = "Demonstration transfer rumour: Scouting department monitoring ball-playing centre-backs ahead of the next window.",
            visibility = "PUBLIC",
            demoData = true
        ),
        TransferItem(
            id = "demo_transfer_loan_1",
            playerName = "Academy Midfield Prospect",
            position = "Central Midfielder",
            clubFrom = "Chelsea FC",
            clubTo = "Championship Side",
            direction = "OUTGOING",
            dealType = "LOAN",
            status = "CONFIRMED",
            feeText = "Season Loan",
            sourceName = "Club Loan Watch (Demo)",
            publishedDateText = "Loan Confirmed",
            summary = "Demonstration outgoing loan record: Temporary spell arranged for regular senior minutes.",
            visibility = "PUBLIC",
            demoData = true
        )
    )

    val demoPolls: List<PollItem> = listOf(
        PollItem(
            id = "demo_poll_1",
            question = "Sample Poll: What is Chelsea's most important tactical priority for the next Premier League run?",
            options = listOf(
                "Aggressive high press from minute one",
                "Control tempo with double pivot",
                "Clinical transitions on the break"
            ),
            optionCounts = listOf(42L, 35L, 23L),
            totalVotes = 100L,
            active = true,
            demoData = true,
            visibility = "PUBLIC",
            createdBy = "demo_desk"
        )
    )

    val demoPosts: List<CommunityPostItem> = listOf(
        CommunityPostItem(
            id = "demo_post_1",
            authorId = "demo_fan",
            authorName = "ShedEndAnalyst",
            title = "Sample Thread: Best Midfield Trio for Home Fixtures?",
            body = "Demonstration fan post — Sign in and tap + to start real Chelsea discussions stored live in Firestore.",
            topicTag = "Tactics",
            likeCount = 14L,
            commentCount = 3L,
            status = "ACTIVE",
            demoData = true
        ),
        CommunityPostItem(
            id = "demo_post_2",
            authorId = "demo_fan_2",
            authorName = "BlueIsTheColour",
            title = "Sample Thread: Matchday Atmosphere at Stamford Bridge",
            body = "Demonstration fan post — Share your pre-match score predictions and post-match player ratings in Match Centre!",
            topicTag = "Matchday",
            likeCount = 9L,
            commentCount = 1L,
            status = "ACTIVE",
            demoData = true
        )
    )

    val demoNotifications: List<NotificationItem> = listOf(
        NotificationItem(
            id = "demo_notif_1",
            title = "Welcome to ONLYCFC (Demo Alert)",
            message = "Configure FOOTBALL_DATA_API_KEY in AI Studio Secrets for live Premier League fixtures and standings, or publish custom updates in Admin Dashboard.",
            category = "NEWS",
            targetRoute = "matches",
            visibility = "PUBLIC",
            demoData = true,
            createdBy = "demo_desk"
        )
    )

    val demoSquadFallback: List<PlayerStatOverrideItem> = listOf(
        PlayerStatOverrideItem(
            playerId = "demo_sanchez",
            playerName = "Robert Sánchez",
            shirtNumber = 1L,
            position = "Goalkeeper",
            nationality = "Spain",
            age = 28L,
            appearances = 0L,
            goals = 0L,
            assists = 0L,
            cleanSheets = 0L,
            minutesPlayed = 0L,
            averageRating = 7.2,
            bio = "Demonstration squad entry — Connect Football-Data.org API or manage stats in Admin Dashboard.",
            demoData = true
        ),
        PlayerStatOverrideItem(
            playerId = "demo_james",
            playerName = "Reece James",
            shirtNumber = 24L,
            position = "Right-Back",
            nationality = "England",
            age = 26L,
            appearances = 0L,
            goals = 0L,
            assists = 0L,
            cleanSheets = 0L,
            minutesPlayed = 0L,
            averageRating = 7.8,
            bio = "Club Captain — Demonstration squad entry.",
            demoData = true
        ),
        PlayerStatOverrideItem(
            playerId = "demo_colwill",
            playerName = "Levi Colwill",
            shirtNumber = 6L,
            position = "Centre-Back",
            nationality = "England",
            age = 23L,
            appearances = 0L,
            goals = 0L,
            assists = 0L,
            cleanSheets = 0L,
            minutesPlayed = 0L,
            averageRating = 7.5,
            bio = "Cobham graduate — Demonstration squad entry.",
            demoData = true
        ),
        PlayerStatOverrideItem(
            playerId = "demo_caicedo",
            playerName = "Moisés Caicedo",
            shirtNumber = 25L,
            position = "Defensive Midfield",
            nationality = "Ecuador",
            age = 25L,
            appearances = 0L,
            goals = 0L,
            assists = 0L,
            cleanSheets = 0L,
            minutesPlayed = 0L,
            averageRating = 8.1,
            bio = "Midfield anchor — Demonstration squad entry.",
            demoData = true
        ),
        PlayerStatOverrideItem(
            playerId = "demo_enzo",
            playerName = "Enzo Fernández",
            shirtNumber = 8L,
            position = "Central Midfield",
            nationality = "Argentina",
            age = 25L,
            appearances = 0L,
            goals = 0L,
            assists = 0L,
            cleanSheets = 0L,
            minutesPlayed = 0L,
            averageRating = 7.7,
            bio = "Deep-lying playmaker — Demonstration squad entry.",
            demoData = true
        ),
        PlayerStatOverrideItem(
            playerId = "demo_palmer",
            playerName = "Cole Palmer",
            shirtNumber = 20L,
            position = "Attacking Midfield",
            nationality = "England",
            age = 24L,
            appearances = 0L,
            goals = 0L,
            assists = 0L,
            cleanSheets = 0L,
            minutesPlayed = 0L,
            averageRating = 8.6,
            bio = "Talismanic playmaker — Demonstration squad entry.",
            demoData = true
        ),
        PlayerStatOverrideItem(
            playerId = "demo_neto",
            playerName = "Pedro Neto",
            shirtNumber = 7L,
            position = "Right Winger",
            nationality = "Portugal",
            age = 26L,
            appearances = 0L,
            goals = 0L,
            assists = 0L,
            cleanSheets = 0L,
            minutesPlayed = 0L,
            averageRating = 7.6,
            bio = "Explosive wide forward — Demonstration squad entry.",
            demoData = true
        ),
        PlayerStatOverrideItem(
            playerId = "demo_jackson",
            playerName = "Nicolas Jackson",
            shirtNumber = 15L,
            position = "Centre-Forward",
            nationality = "Senegal",
            age = 25L,
            appearances = 0L,
            goals = 0L,
            assists = 0L,
            cleanSheets = 0L,
            minutesPlayed = 0L,
            averageRating = 7.6,
            bio = "Mobile striker — Demonstration squad entry.",
            demoData = true
        )
    )
}
