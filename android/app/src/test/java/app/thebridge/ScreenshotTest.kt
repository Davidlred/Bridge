package app.thebridge

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import app.thebridge.feature.auth.AuthUiState
import app.thebridge.feature.auth.LogInPage
import app.thebridge.feature.auth.SignUpScreen
import app.thebridge.feature.auth.SplashScreen
import app.thebridge.feature.auth.WelcomeScreen
import app.thebridge.data.JournalItem
import app.thebridge.data.local.ChatMessageEntity
import app.thebridge.data.local.JournalEntity
import app.thebridge.data.remote.SuggestionDto
import app.thebridge.feature.coach.ArcAlarms
import app.thebridge.feature.coach.ChatItem
import app.thebridge.feature.coach.CoachActions
import app.thebridge.feature.coach.CoachScreen
import app.thebridge.feature.coach.CoachUi
import app.thebridge.feature.coach.StudyModeScreen
import app.thebridge.feature.journal.JournalActions
import app.thebridge.feature.journal.JournalScreen
import app.thebridge.feature.journal.JournalTab
import app.thebridge.feature.journal.JournalUi
import app.thebridge.feature.journal.SaveState
import app.thebridge.feature.shell.OfflineBanner
import app.thebridge.feature.shell.ProfileScreen
import app.thebridge.data.GoalState
import app.thebridge.data.PlanTask
import app.thebridge.data.local.GoalEntity
import app.thebridge.data.local.GoalImageEntity
import app.thebridge.data.local.TaskEntity
import app.thebridge.data.remote.Feasibility
import app.thebridge.domain.Progress
import app.thebridge.feature.onboarding.DraftTask
import app.thebridge.feature.onboarding.GeneratingStep
import app.thebridge.feature.onboarding.GoalStep
import app.thebridge.feature.onboarding.OnboardingDraft
import app.thebridge.feature.onboarding.OnboardingUi
import app.thebridge.feature.onboarding.PhotoState
import app.thebridge.feature.onboarding.PhotoStep
import app.thebridge.feature.onboarding.PlanState
import app.thebridge.feature.onboarding.ReviewStep
import app.thebridge.feature.onboarding.RoutineStep
import app.thebridge.feature.onboarding.Step
import app.thebridge.feature.today.GoalCrossedContent
import app.thebridge.feature.today.ChooseGoalsContent
import app.thebridge.feature.today.GoalDetailsActions
import app.thebridge.feature.today.GoalDetailsContent
import app.thebridge.feature.today.GoalView
import app.thebridge.feature.today.TodayActions
import app.thebridge.feature.today.TodayScreen
import app.thebridge.feature.today.TodayUi
import app.thebridge.feature.shell.UpgradeScreen
import app.thebridge.ui.components.UiText
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.dp
import app.thebridge.data.local.AllianceMessageEntity
import app.thebridge.data.remote.AllianceDto
import app.thebridge.data.remote.AllianceFeedDto
import app.thebridge.data.remote.CommunityDto
import app.thebridge.data.remote.DoneCount
import app.thebridge.data.remote.InvitePreviewDto
import app.thebridge.data.remote.MemberDto
import app.thebridge.data.remote.PaceDto
import app.thebridge.data.remote.PostDto
import app.thebridge.data.remote.PreviewTaskDto
import app.thebridge.data.remote.ReactionCounts
import app.thebridge.data.remote.SharedPlanDto
import app.thebridge.feature.community.AllianceChatScreen
import app.thebridge.feature.community.AllianceChatUi
import app.thebridge.feature.community.ChatActions
import app.thebridge.feature.community.CommunityActions
import app.thebridge.feature.community.CommunityScreen
import app.thebridge.feature.community.CommunitySheet
import app.thebridge.feature.community.CommunityTab
import app.thebridge.feature.community.CommunityUi
import app.thebridge.feature.community.CreateAllianceContent
import app.thebridge.feature.community.JoinAllianceContent
import app.thebridge.data.remote.BadgeDto
import app.thebridge.data.remote.BadgesDto
import app.thebridge.data.remote.BoardDto
import app.thebridge.data.remote.BoardRowDto
import app.thebridge.data.remote.ClueDto
import app.thebridge.data.remote.GameDto
import app.thebridge.data.remote.GamePlayerDto
import app.thebridge.data.remote.GameStatusDto
import app.thebridge.data.remote.RatingDto
import app.thebridge.feature.community.HallOfFameScreen
import app.thebridge.feature.community.RankingsScreen
import app.thebridge.feature.game.GameActions
import app.thebridge.feature.game.GameScreen
import app.thebridge.feature.game.GameUi
import app.thebridge.data.Verification
import app.thebridge.data.local.DmMessageEntity
import app.thebridge.data.remote.DmContactDto
import app.thebridge.feature.dm.DmRow
import app.thebridge.feature.dm.InboxScreen
import app.thebridge.feature.dm.InboxUi
import app.thebridge.feature.dm.SafetyContent
import app.thebridge.feature.dm.ThreadActions
import app.thebridge.feature.dm.ThreadScreen
import app.thebridge.feature.dm.ThreadUi
import app.thebridge.data.Offer
import app.thebridge.data.Period
import app.thebridge.data.Product
import app.thebridge.feature.paywall.PaywallContent
import app.thebridge.feature.paywall.PaywallUi
import app.thebridge.ui.theme.BridgeTheme
import app.thebridge.ui.theme.LocalBridgeColors
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

/** Every milestone-1 and milestone-2 screen in light, dark and font scale 2.0. Record: `./gradlew recordPaparazziDebug`; check: `verifyPaparazziDebug`. */
private object NoResults : androidx.activity.result.ActivityResultRegistryOwner {
    override val activityResultRegistry = object : androidx.activity.result.ActivityResultRegistry() {
        override fun <I, O> onLaunch(requestCode: Int, contract: androidx.activity.result.contract.ActivityResultContract<I, O>, input: I, options: androidx.core.app.ActivityOptionsCompat?) = Unit
    }
}

class ScreenshotTest {
    @get:Rule val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    private fun snap(name: String, content: @Composable () -> Unit) {
        for ((variant, theme, scale) in listOf(Triple("light", "light", 1f), Triple("dark", "dark", 1f), Triple("font200", "light", 2f))) {
            paparazzi.unsafeUpdateConfig(DeviceConfig.PIXEL_5.copy(fontScale = scale))
            paparazzi.snapshot("$name-$variant") {
                // Screens that launch pickers need an activity-result owner; a no-op one is enough to draw them.
                androidx.compose.runtime.CompositionLocalProvider(androidx.activity.compose.LocalActivityResultRegistryOwner provides NoResults) {
                    BridgeTheme(theme) { Box(Modifier.fillMaxSize().background(LocalBridgeColors.current.bg)) { content() } }
                }
            }
        }
    }

    private val filled = AuthUiState(name = "Sharon", email = "sharon@example.com", password = "correct horse", birthDate = LocalDate.of(2001, 5, 14))
    private val errors = AuthUiState(name = "S", email = "sharon@", nameError = UiText.Res(R.string.err_name), emailError = UiText.Res(R.string.err_email), birthDate = LocalDate.of(2016, 3, 2), birthError = UiText.Res(R.string.err_too_young),
        passwordError = UiText.Res(R.string.err_password_short), formError = UiText.Res(R.string.err_signup_offline))

    @Test fun splash() = snap("splash") { SplashScreen(animate = false) }
    @Test fun welcome() = snap("welcome") { WelcomeScreen({}, {}) }
    @Test fun signUp() = snap("signup") { SignUpScreen(filled, {}, {}, {}, {}, {}, {}, {}) }
    @Test fun signUpErrors() = snap("signup-errors") { SignUpScreen(errors, {}, {}, {}, {}, {}, {}, {}) }
    @Test fun logIn() = snap("login") { LogInPage(AuthUiState(email = "sharon@example.com"), {}, {}, {}, {}, {}, {}) }
    @Test fun logInWrongPassword() = snap("login-error") { LogInPage(filled.copy(passwordError = UiText.Res(R.string.err_credentials)), {}, {}, {}, {}, {}, {}) }
    @Test fun logInLocked() = snap("login-locked") { LogInPage(filled.copy(formError = UiText.Plural(R.plurals.err_too_many_attempts, 15)), {}, {}, {}, {}, {}, {}) }
    // --- Milestone 2 ---
    private val day = LocalDate.of(2026, 10, 13)
    private fun goal(id: String, label: String, colour: Int, start: LocalDate, deadline: LocalDate, tasks: List<Pair<TaskEntity, Boolean>>, feasibility: Feasibility? = null): GoalState {
        val created = tasks.associate { it.first.id to start }
        val done = tasks.associate { (t, d) -> t.id to ((1..6).map { day.minusDays(it.toLong()) } + if (d) listOf(day) else emptyList()).toSet() }
        return GoalState(GoalEntity(id, label, "Run a half marathon in under 2 hours.", start.toString(), deadline.toString(), colorIndex = colour, routine = "Up at 7:30, desk job 9 to 6, asleep by 1.", realityNote = "Because I'm done starting over every January."),
            tasks.map { PlanTask(it.first, it.second) }, Progress.of(start, deadline, day, created, done), feasibility,
            mapOf("future" to GoalImageEntity(id, "future", "done", null, true), "reality" to GoalImageEntity(id, "reality", "done", null, true)))
    }
    private fun task(id: String, title: String, priority: String, time: String?, ai: Boolean = true) = TaskEntity(id, "g1", title, priority, time, origin = if (ai) "ai" else "user", rationale = "Builds the aerobic base without fatigue.")
    private val marathon = goal("g1", "Half marathon", 0, LocalDate.of(2026, 9, 20), LocalDate.of(2027, 1, 10), listOf(
        task("t1", "Easy run, 5 km at conversational pace", "High", "7:00 AM") to true,
        task("t2", "Mobility, 10 min hip routine", "Medium", "After run") to true,
        task("t3", "In bed by 10:30 PM", "High", "10:30 PM") to false,
        task("t4", "Call Sam about Saturday long run", "Low", "Lunch", ai = false) to false,
    ), Feasibility("stretch", "Possible with four runs a week; your sleep is the bottleneck.", "2027-02-07"))
    private val spanish = goal("g2", "Spanish B1", 1, LocalDate.of(2026, 10, 4), LocalDate.of(2027, 6, 1), listOf(task("t5", "Flashcards, 15 min", "High", "Commute") to true))
    @Test fun todaySingle() = snap("today") { TodayScreen(TodayUi(true, "Sharon", listOf(marathon)), TodayActions(), LocalTime.of(9, 41), day) }
    @Test fun todayOverview() = snap("today-goals") { TodayScreen(TodayUi(true, "Sharon", listOf(marathon, spanish)), TodayActions(), LocalTime.of(9, 41), day) }
    // A goal with first steps: yesterday's step carried over, today's step, a habit; links on each.
    @Test fun todaySteps() = snap("today-steps") {
        val book = app.thebridge.data.remote.LinkDto("The Rust Programming Language", "https://doc.rust-lang.org/book/")
        val rust = marathon.copy(goal = marathon.goal.copy(label = "Rust CLI", statement = "Learn Rust well enough to build a command-line tool"), openSteps = listOf("s1", "s2"), tasks = listOf(
            PlanTask(TaskEntity("s1", "g1", "Install Rust with rustup and run cargo new hello", "Medium", origin = "ai", onDate = day.minusDays(1).toString()), false,
                listOf(app.thebridge.data.remote.LinkDto("Install Rust", "https://www.rust-lang.org/tools/install")), day.minusDays(1)),
            PlanTask(TaskEntity("s2", "g1", "Read chapters 1 and 2 of The Rust Programming Language", "Medium", origin = "ai", onDate = day.toString()), false, listOf(book)),
            PlanTask(task("t1", "Read The Rust Programming Language for 30 min", "High", "7:30 PM"), true, listOf(book))))
        TodayScreen(TodayUi(true, "Sharon", listOf(rust)), TodayActions(), LocalTime.of(9, 41), day)
    }
    @Test fun links() = snap("links") {
        androidx.compose.foundation.layout.Column(Modifier.background(LocalBridgeColors.current.s1).padding(24.dp), verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
            app.thebridge.feature.today.LinkRow(app.thebridge.data.remote.LinkDto("The Rust Programming Language", "https://doc.rust-lang.org/book/"))
            app.thebridge.feature.today.LinkRow(app.thebridge.data.remote.LinkDto("Ownership and borrowing explained", "https://www.youtube.com/results?search_query=rust%20ownership"))
            app.thebridge.feature.today.LinkRow(app.thebridge.data.remote.LinkDto("Rust by Example", "https://www.google.com/search?q=Rust%20by%20Example"))
        }
    }
    @Test fun todayEmpty() = snap("today-empty") { TodayScreen(TodayUi(true, "Sharon"), TodayActions(), LocalTime.of(9, 41), day) }
    private val overdue = goal("g1", "Half marathon", 0, LocalDate.of(2026, 7, 1), LocalDate.of(2026, 10, 11), marathon.tasks.map { it.task to false })
    private val away = marathon.copy(tasks = marathon.tasks.map { it.copy(done = false) },
        progress = Progress.of(LocalDate.of(2026, 9, 20), LocalDate.of(2027, 1, 10), day, marathon.tasks.associate { it.task.id to LocalDate.of(2026, 9, 20) }, mapOf("t1" to setOf(LocalDate.of(2026, 10, 8)))))
    @Test fun todayRecap() = snap("today-recap") { TodayScreen(TodayUi(true, "Sharon", listOf(overdue)), TodayActions(), LocalTime.of(9, 41), day) }
    @Test fun todayAway() = snap("today-away") { TodayScreen(TodayUi(true, "Sharon", listOf(away)), TodayActions(), LocalTime.of(9, 41), day) }
    private val pausedGoal = spanish.goal.copy(id = "g3", label = "Save £2k", statement = "Save £2,000 for a deposit by June.", status = "paused")
    @Test fun todayPaused() = snap("today-paused") { TodayScreen(TodayUi(true, "Sharon", listOf(marathon, spanish), paused = listOf(pausedGoal)), TodayActions(), LocalTime.of(9, 41), day) }
    @Test fun chooseGoals() = snap("choose-goals") {
        Box(Modifier.background(LocalBridgeColors.current.s1).padding(24.dp)) { ChooseGoalsContent(listOf(marathon.goal, spanish.goal, pausedGoal), setOf("g1", "g2"), 3, {}, {}) }
    }
    private val noDetails = GoalDetailsActions({}, {}, {}, {}, {})
    /** The Coach tab's Arc: three moments of its loop (rest, bubbles up, mid-blink) large, then at tab size. */
    @Test fun arcTab() = snap("arc-tab") {
        val c = LocalBridgeColors.current
        androidx.compose.foundation.layout.Column(Modifier.background(c.s0).padding(24.dp), verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(20.dp)) {
            for (size in listOf(72, 22)) androidx.compose.foundation.layout.Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(20.dp)) {
                for (t in listOf(0f, 1.2f, 3.4f)) app.thebridge.feature.coach.ArcTabIcon(c.ink, Modifier.size(size.dp), time = t)
                app.thebridge.feature.coach.ArcTabIcon(c.mut, Modifier.size(size.dp), reduceMotion = true)
            }
        }
    }
    @Test fun goalDetails() = snap("goal-details") { Box(Modifier.background(LocalBridgeColors.current.s1).padding(24.dp)) { GoalDetailsContent(marathon, noDetails) } }
    @Test fun goalDelete() = snap("goal-delete") { Box(Modifier.background(LocalBridgeColors.current.s1).padding(24.dp)) { GoalDetailsContent(marathon, noDetails, confirmDelete = true) } }
    @Test fun goalCrossed() =snap("goal-crossed") { GoalCrossedContent(overdue, {}, {}) }
    @Test fun realityCheck() =snap("reality") { TodayScreen(TodayUi(true, "Sharon", listOf(marathon), view = GoalView.Reality), TodayActions(), LocalTime.of(9, 41), day) }

    private fun ob(d: OnboardingDraft) = OnboardingUi(d, emptyMap(), 0, 0, fixedToday = LocalDate.of(2026, 10, 13))
    @Test fun obGoal() = snap("ob-goal") { GoalStep(ob(OnboardingDraft(goalId = "g", goal = "Get much fitter overall", deadline = "2027-02-09")), null, {}, {}, {}, {}) }
    @Test fun obRoutine() = snap("ob-routine") { RoutineStep(ob(OnboardingDraft(goalId = "g", step = Step.Routine, routine = "Up at 7:30, phone in bed until 8.")), {}, {}, {}, {}) }
    @Test fun obPhoto() = snap("ob-photo") { PhotoStep(ob(OnboardingDraft(goalId = "g", step = Step.Photo)), {}, {}, {}, {}, {}) }
    @Test fun obPhotoFailed() = snap("ob-photo-failed") { PhotoStep(ob(OnboardingDraft(goalId = "g", step = Step.Photo, photo = PhotoState.Failed)), {}, {}, {}, {}, {}) }
    @Test fun obGenerating() = snap("ob-generating") {
        GeneratingStep(OnboardingUi(OnboardingDraft(goalId = "g", step = Step.Generating, plan = PlanState.Done, photo = PhotoState.Done, genStartedAt = 1),
            mapOf("future" to GoalImageEntity("g", "future", "running", null, true), "reality" to GoalImageEntity("g", "reality", "running", null, true)), 0, 0), {}, {}, {}, {})
    }
    @Test fun obGenerationFailed() = snap("ob-generation-failed") { GeneratingStep(ob(OnboardingDraft(goalId = "g", step = Step.Generating, plan = PlanState.Failed, imagesError = true)), {}, {}, {}, {}) }
    // --- Milestone 3 ---
    private fun msg(id: String, role: String, text: String, status: String = "done", suggestion: SuggestionDto? = null, state: String? = null) =
        ChatItem(ChatMessageEntity(id, "c1", role, text, status, null, state), suggestion, false)
    private val chat = listOf(
        msg("m1", "coach", "Morning, Sharon. Your easy runs are 12 s/km faster than in week one. Today's priority is sleep."),
        msg("m2", "user", "Work's been heavy. Any quick wins?"),
        msg("m3", "coach", "Move breakfast prep to the evening. It frees 15 minutes and protects your 10:30 bedtime.",
            suggestion = SuggestionDto("Prep tomorrow's breakfast before 9 PM", "Frees 15 minutes and protects your bedtime.", "Medium", "8:30 PM"), state = "pending"),
        msg("m4", "user", "And if I miss a run?", status = "failed"),
    )
    @Test fun coachChat() = snap("coach") { CoachScreen(CoachUi(loaded = true, goals = listOf(marathon), focus = marathon, items = chat), CoachActions()) }
    @Test fun coachEmpty() = snap("coach-empty") { CoachScreen(CoachUi(loaded = true, goals = listOf(marathon), focus = marathon), CoachActions()) }
    @Test fun coachThinking() = snap("coach-thinking") { CoachScreen(CoachUi(loaded = true, goals = listOf(marathon, spanish), focus = marathon, items = chat.take(2), awaiting = true), CoachActions()) }
    @Test fun studyMode() = snap("study") {
        StudyModeScreen(CoachUi(loaded = true, goals = listOf(marathon), focus = marathon, items = chat, studySeconds = 754, studyNotes = "Hill repeats on Thursday, keep the long run easy.", studyReply = "m3"),
            {}, {}, {}, {}, {}, {}, {}, {}, {})
    }
    private val entry = JournalEntity("j1", "g1", "2026-10-13", 3, "Long run felt easier than last week. Legs got heavy around km 9 but I held pace.")
    @Test fun journalToday() = snap("journal") { JournalScreen(JournalUi(goals = listOf(marathon), goalId = "g1", mood = 3, text = entry.body, save = SaveState.Saved, today = "2026-10-13"), JournalActions()) { 24 } }
    @Test fun journalEmpty() = snap("journal-empty") { JournalScreen(JournalUi(goals = listOf(marathon), goalId = "g1", today = "2026-10-13"), JournalActions()) { 24 } }
    @Test fun journalConflict() = snap("journal-conflict") {
        val item = JournalItem(entry, entry.copy(id = "j2", body = "Written on the tablet: legs heavy, held pace anyway.", conflictOf = "j1"))
        JournalScreen(JournalUi(goals = listOf(marathon, spanish), goalId = "g1", text = entry.body, today = "2026-10-13", conflict = item, history = listOf(item)), JournalActions(back = {})) { 24 }
    }
    @Test fun journalHistory() = snap("journal-history") {
        JournalScreen(JournalUi(tab = JournalTab.History, goals = listOf(marathon), goalId = "g1", today = "2026-10-14",
            history = listOf(JournalItem(entry, null), JournalItem(entry.copy(id = "j0", localDate = "2026-10-12", mood = 1, body = "Skipped mobility. Work ran late and I ate at 10."), null))), JournalActions()) { 24 }
    }
    @Test fun journalHistoryEmpty() = snap("journal-history-empty") { JournalScreen(JournalUi(tab = JournalTab.History, goals = listOf(marathon), goalId = "g1"), JournalActions()) { null } }

    @Test fun obReview() = snap("ob-review") {
        ReviewStep(ob(OnboardingDraft(goalId = "g", step = Step.Review, goal = "Run a half marathon in under 2 hours.", deadline = "2027-02-09", label = "Half marathon", plan = PlanState.Done,
            feasibility = Feasibility("realistic", "Seventeen weeks is enough with three runs a week.", null),
            tasks = listOf(DraftTask("a", "Easy run, 5 km", "High", ai = true), DraftTask("b", "Mobility, 10 min", ai = true), DraftTask("c", "In bed by 10:30 PM", ai = true)),
            steps = listOf(app.thebridge.feature.onboarding.DraftStep("s1", 1, "Get fitted for running shoes"), app.thebridge.feature.onboarding.DraftStep("s2", 2, "Do Couch to 5K week 1, run 1")))), {}, {}, { _, _ -> }, {}, {}, {}, {})
    }
    // --- Milestone 4 ---
    private val now = java.time.LocalDateTime.of(2026, 10, 13, 9, 41).atZone(java.time.ZoneOffset.UTC).toInstant().toEpochMilli()
    private val hour = 3_600_000L
    private val posts = listOf(
        PostDto("p1", "u1", name = "Jonas", kind = "streak", value = 30, createdAt = now - 2 * hour, reactions = ReactionCounts(12, 4, 6)),
        PostDto("p2", "u2", name = "Priya", kind = "day_complete", createdAt = now - 4 * hour, reactions = ReactionCounts(8, 11, 2), reacted = listOf("keepGoing")),
        PostDto("p3", "me", mine = true, name = "Sharon", kind = "milestone", value = 25, createdAt = now - 26 * hour, reactions = ReactionCounts(5, 2, 7)),
    )
    private val members = listOf("Ms Okafor", "Jide", "Funmi", "Sharon", "Lola", "Bayo").mapIndexed { i, n -> MemberDto("u$i", n, if (i == 0) "owner" else "member", away = i == 4, me = n == "Sharon", finished = i == 2) }
    private val calc = AllianceDto("a1", "Calc Prep 12B", "shared", "CALC-2026", 15, "2026-09-28", "member", "g1", 9, members, 6,
        SharedPlanDto("Ms", "Score 75% or higher on the Grade 12 math final.", "2026-12-04", DoneCount(1, 3), DoneCount(9, 18)),
        listOf(AllianceFeedDto("Jide", "completed", "Work 10 past-paper questions", now - 3 * hour), AllianceFeedDto("Lola", "joined", null, now - 30 * hour)))
    private val dawn = AllianceDto("a2", "Dawn Runners", "own", "DAWN-4821", 15, "2026-09-01", "owner", "g1", 14, members.take(4), 4)
    private val locked = CommunityUi(goal = marathon, community = CommunityDto(unlocked = false, streak = 4), loading = false)
    private val open = CommunityUi(goal = marathon, community = CommunityDto(unlocked = true, streak = 9, posts = posts), loading = false)
    @Test fun communityLocked() = snap("community-locked") { CommunityScreen(locked, CommunityActions(), day, now) }
    @Test fun communityPreview() = snap("community-preview") { CommunityScreen(locked.copy(previewing = true), CommunityActions(), day, now) }
    @Test fun communityPreviewAlliance() = snap("community-preview-alliance") { CommunityScreen(locked.copy(previewing = true, tab = CommunityTab.Alliance), CommunityActions(), day, now) }
    @Test fun communityFeed() = snap("community-feed") { CommunityScreen(open, CommunityActions(), day, now) }
    @Test fun communityFeedError() = snap("community-feed-error") { CommunityScreen(open.copy(community = null, feedError = true), CommunityActions(), day, now) }
    @Test fun allianceNone() = snap("alliance-none") { CommunityScreen(open.copy(tab = CommunityTab.Alliance), CommunityActions(), day, now) }
    @Test fun allianceShared() = snap("alliance-shared") { CommunityScreen(open.copy(tab = CommunityTab.Alliance, alliances = listOf(calc, dawn)), CommunityActions(), day, now) }
    // Arc recommends a findable alliance that fits the goal.
    @Test fun coachAlliance() = snap("coach-alliance") {
        val pick = app.thebridge.data.remote.AllianceSuggestionDto("a1", "Half marathon crew", "Training for a first half marathon together", "own", 6, 15, "HALF-1234",
            "Six people training for their first half, most of them running in the evenings like you.")
        CoachScreen(CoachUi(loaded = true, goals = listOf(marathon), focus = marathon, items = listOf(
            msg("m1", "user", "Is there a group I could train with?"),
            ChatItem(ChatMessageEntity("m2", "c1", "coach", "Yes. Running with others makes the long weeks easier. This one fits your race.", "done", null, "pending"), null, false, pick),
        )), CoachActions())
    }
    // Reminders Arc set: one on this phone (may ring late until exact alarms are allowed), one synced from another phone. The mic shows with nothing typed.
    @Test fun coachReminders() = snap("coach-reminders") {
        fun action(id: String, text: String, a: app.thebridge.data.phone.CoachActionDto) =
            ChatItem(ChatMessageEntity(id, "c1", "coach", text, "done"), null, false, null, a)
        CoachScreen(CoachUi(loaded = true, goals = listOf(marathon), focus = marathon, alarms = ArcAlarms(pending = setOf("m2"), exact = false), items = listOf(
            msg("m1", "user", "Remind me to call Sharon at 5"),
            action("m2", "Done. I'll remind you at 5:00 PM to call Sharon.", app.thebridge.data.phone.CoachActionDto("reminder", at = "2026-11-07T17:00", text = "Call Sharon", call = "Sharon")),
            msg("m3", "user", "Set an alarm for 6 tomorrow morning"),
            action("m4", "Done. Your alarm is set for 6:00 AM tomorrow.", app.thebridge.data.phone.CoachActionDto("reminder", at = "2026-11-08T06:00", text = "Wake up for the long run")),
        )), CoachActions(listen = {}), clock = java.time.LocalDateTime.of(2026, 11, 7, 14, 32))
    }
    private fun callSheet(s: app.thebridge.feature.coach.CallUi) = snap("call-" + s::class.simpleName!!.lowercase()) {
        Box(Modifier.background(LocalBridgeColors.current.bg).padding(24.dp)) { app.thebridge.feature.coach.CallContent(s, app.thebridge.feature.coach.CallSheetActions()) }
    }
    @Test fun callPermission() = callSheet(app.thebridge.feature.coach.CallUi.NeedsContacts("Sharon"))
    @Test fun callPick() = callSheet(app.thebridge.feature.coach.CallUi.Pick("Sharon", listOf(
        app.thebridge.data.phone.PhoneContact("Sharon Okafor", "+234 803 000 0001", "Mobile"), app.thebridge.data.phone.PhoneContact("Sharon Bello", "0803 000 0007", "Work"))))
    @Test fun callRinging() = callSheet(app.thebridge.feature.coach.CallUi.Ringing(app.thebridge.data.phone.PhoneContact("Sharon Okafor", "+234 803 000 0001", "Mobile"), 3, direct = true))
    @Test fun allianceCreateFindable() = snap("alliance-create-findable") {
        Box(Modifier.padding(24.dp)) { CreateAllianceContent(CommunitySheet.Create("Dawn Runners", listed = true, about = "Early runs before work"), marathon, {}, {}, {}) }
    }
    @Test fun allianceCreate() = snap("alliance-create") {
        Box(Modifier.padding(24.dp)) { CreateAllianceContent(CommunitySheet.Create("Dawn Runners", shared = true), marathon, {}, {}, {}) }
    }
    @Test fun allianceJoinPreview() = snap("alliance-join-preview") {
        Box(Modifier.padding(24.dp)) {
            JoinAllianceContent(CommunitySheet.Join("CALC-2026", preview = InvitePreviewDto("a1", "Calc Prep 12B", "shared", "Ms", 11, 15, 4, "Score 75% or higher on the Grade 12 math final.", "Math final", "2026-12-04",
                listOf(PreviewTaskDto("Work 10 past-paper questions", "High", "After school"), PreviewTaskDto("Review one section of the formula sheet", "Medium", "7:30 PM")), PaceDto(16, 68, 53))), {}, {}, {})
        }
    }
    // --- Students view and check-ins (shared plans led by a teacher or coach) ---
    private val week = (7 downTo 1).map { day.minusDays(it - 1L).toString() }
    private val classView = app.thebridge.data.remote.StudentsDto("Strength 101", 5, 4, app.thebridge.data.remote.WeekCount(41, 63), listOf(
        app.thebridge.data.remote.StudentDto("u1", "Bayo", true, false, "2026-10-01", app.thebridge.data.remote.StudentProgressDto(0, "2026-10-09", app.thebridge.data.remote.WeekCount(4, 21), DoneCount(0, 3), null, "away")),
        app.thebridge.data.remote.StudentDto("u2", "Kemi", true, false, "2026-10-01", app.thebridge.data.remote.StudentProgressDto(3, "2026-10-13", app.thebridge.data.remote.WeekCount(12, 21), DoneCount(2, 3), 1.8, "low_feel")),
        app.thebridge.data.remote.StudentDto("u3", "Tunde", true, false, "2026-10-01", app.thebridge.data.remote.StudentProgressDto(9, "2026-10-13", app.thebridge.data.remote.WeekCount(20, 21), DoneCount(3, 3), 4.2)),
        app.thebridge.data.remote.StudentDto("u4", "Ada", true, true, "2026-09-01", app.thebridge.data.remote.StudentProgressDto(30, "2026-10-12", app.thebridge.data.remote.WeekCount(5, 5), DoneCount(0, 0), 4.0)),
        app.thebridge.data.remote.StudentDto("u5", "Lola", false, false, "2026-10-05"),
    ), listOf(
        app.thebridge.data.remote.ClassTaskDto("t1", "Squats, 3 sets of 10", "reps", 9, 21, 2.1),
        app.thebridge.data.remote.ClassTaskDto("t2", "Plank, 60 seconds", null, 15, 21, 3.4),
        app.thebridge.data.remote.ClassTaskDto("t3", "Walk 20 minutes", "min", 17, 21),
    ))
    private val kemi = app.thebridge.data.remote.StudentDetailDto("u2", "Kemi", "2026-10-01", false, week, 3, "2026-10-13", app.thebridge.data.remote.WeekCount(12, 21), 1.8, "low_feel", false, listOf(
        app.thebridge.data.remote.StudentTaskDto("t1", "Squats, 3 sets of 10", "reps", week.mapIndexed { i, d ->
            app.thebridge.data.remote.StudentDayDto(d, if (i in listOf(1, 3)) "missed" else "done", feel = when (i) { 6 -> 1; 5 -> 2; else -> null }, amount = if (i >= 5) 8.0 else null,
                note = if (i == 6) "Knee hurts on the way down. Can I do wall sits instead?" else null)
        }),
        app.thebridge.data.remote.StudentTaskDto("t2", "Plank, 60 seconds", null, week.mapIndexed { i, d -> app.thebridge.data.remote.StudentDayDto(d, if (i % 2 == 0) "done" else "missed", feel = if (i == 4) 3 else null) }),
        app.thebridge.data.remote.StudentTaskDto("t3", "Walk 20 minutes", "min", week.mapIndexed { i, d -> app.thebridge.data.remote.StudentDayDto(d, if (i == 6) "open" else "done") }),
    ))
    @Test fun students() = snap("students") { app.thebridge.feature.community.StudentsScreen(app.thebridge.feature.community.Loadable(classView, loading = false), "STRE-4821", app.thebridge.feature.community.StudentsActions(), day) }
    @Test fun studentsEmpty() = snap("students-empty") {
        app.thebridge.feature.community.StudentsScreen(app.thebridge.feature.community.Loadable(classView.copy(members = 0, sharing = 0, students = emptyList()), loading = false), "STRE-4821", app.thebridge.feature.community.StudentsActions(), day)
    }
    @Test fun studentsOffline() = snap("students-offline") {
        app.thebridge.feature.community.StudentsScreen(app.thebridge.feature.community.Loadable(null, loading = false, offline = true), "STRE-4821", app.thebridge.feature.community.StudentsActions(), day)
    }
    @Test fun student() = snap("student") {
        app.thebridge.feature.community.StudentScreen(app.thebridge.feature.community.Loadable(kemi, loading = false), "Kemi", "Strength 101", stopped = false, nudging = false, app.thebridge.feature.community.StudentActions(), day)
    }
    private val squats = PlanTask(TaskEntity("t1", "g1", "Squats, 3 sets of 10", "High", origin = "shared", measure = "reps"), done = true)
    @Test fun checkIn() = snap("checkin") {
        Box(Modifier.background(LocalBridgeColors.current.s1).padding(24.dp)) {
            app.thebridge.feature.today.CheckInContent(squats, app.thebridge.data.local.CheckinEntity("t1", "2026-10-13", 2, 8.0, "Knee hurts on the way down."),
                app.thebridge.feature.today.LeadInfo("Coach Ada", sees = true, isMe = false), { _, _, _ -> }, {})
        }
    }
    @Test fun taskMeasure() = snap("task-measure") {
        Box(Modifier.background(LocalBridgeColors.current.s1).padding(24.dp)) { app.thebridge.feature.today.MeasurePicker("reps") {} }
    }
    @Test fun allianceLead() = snap("alliance-lead") {
        val lead = calc.copy(role = "owner", shared = calc.shared!!.copy(lead = "Ms", isLead = true))
        CommunityScreen(open.copy(tab = CommunityTab.Alliance, alliances = listOf(lead)), CommunityActions(), day, now)
    }
    @Test fun allianceJoinError() = snap("alliance-join-error") { Box(Modifier.padding(24.dp)) { JoinAllianceContent(CommunitySheet.Join("DAWN-48", error = UiText.Res(R.string.join_bad_format)), {}, {}, {}) } }
    @Test fun allianceChat() = snap("alliance-chat") {
        AllianceChatScreen(AllianceChatUi(calc, listOf(
            AllianceMessageEntity("c1", "a1", "s1", "u1", "Jide", "Did anyone get question 7? The integral looks wrong.", false, now - 50 * 60_000),
            AllianceMessageEntity("c2", "a1", "s2", "me", "Sharon", "It's by parts twice. Check the sign on the second step.", true, now - 40 * 60_000),
            AllianceMessageEntity("c3", "a1", "s3", "u0", "Ms", "Good. Tomorrow's past paper is up after school.", false, now - 20 * 60_000),
            AllianceMessageEntity("c4", "a1", null, null, null, "On my way to the library", true, now - 60_000, "queued"),
            AllianceMessageEntity("c5", "a1", null, null, null, "See you there", true, now, "failed"),
        ), "Same"), ChatActions(), now)
    }
    // --- Milestone 5 ---
    private val gamePlayers = listOf("me" to "Sharon", "u1" to "Jide", "u2" to "Funmi", "u3" to "Bayo", "u4" to "Lola").map { (id, n) -> GamePlayerDto(id, n, ready = id != "u4") }
    private fun game(phase: String, extra: GameDto.() -> GameDto = { this }) = GameDto("g1", "a1", ranked = true, phase = phase, endsAt = now + 9_000, players = gamePlayers,
        planks = listOf("cracked", "ok", "ok", "ok", "cracked", "ok", "cracked", "ok"), integrity = 63,
        clues = listOf(ClueDto("u1", "Jide repaired plank 2."), ClueDto("u2", "Plank 1 loosened. Funmi was nearby."))).extra()
    private fun gameUi(g: GameDto, role: String? = "builder") = GameUi(me = "me", game = g, role = role, revealed = true, now = now, mine = 2)
    @Test fun allianceGameAndRating() = snap("alliance-game") {
        CommunityScreen(open.copy(tab = CommunityTab.Alliance, alliances = listOf(dawn), games = mapOf("a2" to GameStatusDto(unlocked = false, eligible = 4, finished = 3, waiting = listOf("Bayo"))),
            ratings = mapOf("a2" to RatingDto(82, "silver", 4, 31, "2-5", 86, 78, 64))), CommunityActions(), day, now)
    }
    @Test fun gameLobby() = snap("game-lobby") { GameScreen(gameUi(game("lobby") { copy(planks = emptyList()) }, null), GameActions()) }
    @Test fun gameRole() = snap("game-role") { GameScreen(gameUi(game("role"), "drifter"), GameActions()) }
    @Test fun gameRound() = snap("game-round") { GameScreen(gameUi(game("round")), GameActions()) }
    @Test fun gameVote() = snap("game-vote") { GameScreen(gameUi(game("vote")).copy(choice = "u2"), GameActions()) }
    @Test fun gameResult() = snap("game-result") {
        GameScreen(gameUi(game("result") { copy(drifterId = "u2", ejectedId = "u2", buildersWon = true, tally = mapOf("u2" to 3, "u1" to 1), mvpId = "me",
            players = players.map { it.copy(role = if (it.userId == "u2") "drifter" else "builder", funPoints = if (it.userId == "u2") 6 else 12) }) }), GameActions())
    }
    // --- Whose Day? ---
    private val wdPlayers = listOf("me" to "Sharon", "u1" to "Jide", "u2" to "Funmi", "u3" to "Bayo", "u4" to "Lola").map { (id, n) -> app.thebridge.data.remote.WdPlayerDto(id, n) }
    private val wdTasks = listOf(
        app.thebridge.data.remote.WdTaskDto("Hazard perception clips", false, 20, "high", "07:40"),
        app.thebridge.data.remote.WdTaskDto(null, true, 15, "med", "09:10"),
        app.thebridge.data.remote.WdTaskDto("Read Highway Code ch. 4", false, 15, "low", "12:15"))
    private fun wd(phase: String, stage: Int = 2, extra: app.thebridge.data.remote.WhoseDayDto.() -> app.thebridge.data.remote.WhoseDayDto = { this }) = app.thebridge.data.remote.WhoseDayDto(
        "w1", allianceId = "a1", allianceName = "Dawn Runners", ranked = true, phase = phase, endsAt = now + 4_000, now = now,
        done = app.thebridge.data.remote.WdDoneDto(5, 5), rounds = 5, current = 1, players = wdPlayers,
        round = app.thebridge.data.remote.WdRoundDto(1, 5, stage, now - 7_000, now + 3_000, now + 8_000, now + 13_000,
            if (stage >= 2) wdTasks else wdTasks.map { it.copy(priority = null, doneAt = null, durationMin = null) }, 3,
            minutes = if (stage >= 2) 50 else null, finishedBy = if (stage >= 2) "12:15" else null, goalHint = if (stage >= 3) "someone learning to drive" else null, guessed = 1, guessers = 4)).extra()
    private fun wdUi(g: app.thebridge.data.remote.WhoseDayDto, you: app.thebridge.data.remote.WdYouDto? = null, choice: String? = null) =
        app.thebridge.feature.game.WdUi(me = "me", game = g, you = you ?: app.thebridge.data.remote.WdYouDto("w1", 1), choice = choice, now = now)
    @Test fun gamePicker() = snap("alliance-game-open") {
        CommunityScreen(open.copy(tab = CommunityTab.Alliance, alliances = listOf(dawn), games = mapOf("a2" to GameStatusDto(unlocked = true, eligible = 5, finished = 5))), CommunityActions(), day, now)
    }
    // Game Night vote: the line-up as the server sends it (two games built, the rest coming).
    private val lineup = listOf(
        "drift" to "visibility_off", "whose" to "person_search", "word" to "abc", "scramble" to "shuffle", "cup" to "local_drink", "pool" to "radio_button_checked",
        "hoops" to "sports_basketball", "darts" to "adjust", "golf" to "golf_course", "four" to "view_column", "fleet" to "sailing", "push" to "trip_origin",
    ).mapIndexed { i, (id, icon) ->
        val everyone = id in setOf("drift", "whose", "hoops", "golf", "push")
        val built = id == "drift" || id == "whose"
        app.thebridge.data.remote.NightGameDto(id, icon = icon, mode = if (everyone) "everyone" else "duel_turns", liveToo = id == "cup", tile = i % 5,
            minPlayers = if (id in setOf("drift", "whose", "push")) 3 else 2, built = built, available = built, votable = built)
    }
    private fun night(counts: Map<String, Int>, voted: Int, leader: Pair<String, Int>? = null, tied: Int? = null, chosen: String? = null) = app.thebridge.data.remote.NightDto(
        "n1", "a2", if (chosen != null) "decided" else "voting", endsAt = now + 24_000, now = now, total = 7, voted = voted, counts = counts,
        leader = leader?.let { app.thebridge.data.remote.NightLeaderDto(it.first, it.second) }, tied = tied?.let { app.thebridge.data.remote.NightTieDto(listOf("drift", "whose"), it) },
        chosen = chosen, games = lineup)
    @Test fun pickVoting() = snap("pick-voting") {
        app.thebridge.feature.game.GamePickerScreen(app.thebridge.feature.game.PickUi(night(mapOf("whose" to 3, "drift" to 1), 4, leader = "whose" to 3), mine = "whose", loading = false, now = now), {}, {}, {}, {})
    }
    @Test fun pickTied() = snap("pick-tied") {
        app.thebridge.feature.game.GamePickerScreen(app.thebridge.feature.game.PickUi(night(mapOf("whose" to 2, "drift" to 2), 4, tied = 2), mine = "drift", filter = app.thebridge.feature.game.GameFilter.Everyone, loading = false, now = now), {}, {}, {}, {})
    }
    @Test fun pickNeedPlayers() = snap("pick-need-players") {
        app.thebridge.feature.game.GamePickerScreen(app.thebridge.feature.game.PickUi(loading = false, notice = UiText.Res(R.string.pick_need_players, listOf(3)), now = now), {}, {}, {}, {})
    }
    @Test fun wdLobby() = snap("whose-day-lobby") {
        app.thebridge.feature.game.WhoseDayScreen(wdUi(wd("lobby") { copy(round = null) }, app.thebridge.data.remote.WdYouDto("w1", 0, pool = true, eligible = true,
            preview = listOf(app.thebridge.data.remote.WdPreviewDto("Easy run", false, 30), app.thebridge.data.remote.WdPreviewDto(null, true, 50)))), app.thebridge.feature.game.WdActions())
    }
    @Test fun wdLobbyOff() = snap("whose-day-lobby-off") {
        app.thebridge.feature.game.WhoseDayScreen(wdUi(wd("lobby") { copy(round = null, players = wdPlayers.take(2), rounds = 3) }, app.thebridge.data.remote.WdYouDto("w1", 0, pool = false, eligible = true,
            preview = listOf(app.thebridge.data.remote.WdPreviewDto("Easy run", false, 30)))), app.thebridge.feature.game.WdActions())
    }
    @Test fun wdRoundEarly() = snap("whose-day-round-1") { app.thebridge.feature.game.WhoseDayScreen(wdUi(wd("round", 1)), app.thebridge.feature.game.WdActions()) }
    @Test fun wdRound() = snap("whose-day-round") { app.thebridge.feature.game.WhoseDayScreen(wdUi(wd("round", 3), choice = "u2"), app.thebridge.feature.game.WdActions()) }
    @Test fun wdRoundShared() = snap("whose-day-round-shared") {
        app.thebridge.feature.game.WhoseDayScreen(wdUi(wd("round", 3) { copy(round = round!!.copy(how = true, goalStreak = 12, goalHint = "an early riser", minutes = null,
            tasks = listOf(app.thebridge.data.remote.WdTaskDto("Mobility", false, doneAt = "06:40", streak = 12), app.thebridge.data.remote.WdTaskDto("Easy 5K", false, doneAt = "07:15", streak = 9)))) }), app.thebridge.feature.game.WdActions())
    }
    @Test fun wdRoundOwner() = snap("whose-day-round-owner") {
        app.thebridge.feature.game.WhoseDayScreen(wdUi(wd("round", 2), app.thebridge.data.remote.WdYouDto("w1", 1, owner = true)), app.thebridge.feature.game.WdActions())
    }
    @Test fun wdReveal() = snap("whose-day-reveal") {
        app.thebridge.feature.game.WhoseDayScreen(wdUi(wd("reveal", 4) { copy(round = round!!.copy(reveal = app.thebridge.data.remote.WdRevealDto("u2", "Funmi", "Driving licence", "2026-12-20", false, 2,
            "Hazard perception clips at 7:40am. 6 days running. Funmi means it.", listOf(
                app.thebridge.data.remote.WdGuessDto("me", "u2", true, 2, 2), app.thebridge.data.remote.WdGuessDto("u1", "u3", false, 0, 1),
                app.thebridge.data.remote.WdGuessDto("u3", "u2", true, 3, 1), app.thebridge.data.remote.WdGuessDto("u4", null, false, 0, null))))) }),
            app.thebridge.feature.game.WdActions())
    }
    @Test fun wdResults() = snap("whose-day-results") {
        app.thebridge.feature.game.WhoseDayScreen(wdUi(wd("results") { copy(round = null, results = app.thebridge.data.remote.WdResultsDto(
            listOf(app.thebridge.data.remote.WdScoreDto("u3", 11, 4, 3), app.thebridge.data.remote.WdScoreDto("me", 9, 3, 1), app.thebridge.data.remote.WdScoreDto("u2", 7, 2, 0),
                app.thebridge.data.remote.WdScoreDto("u1", 5, 1, 0), app.thebridge.data.remote.WdScoreDto("u4", 3, 0, 0)),
            app.thebridge.data.remote.WdSharpestDto("u3", 10, 4, 4, 3), app.thebridge.data.remote.WdDarkHorseDto("u1", 4, 4, 1),
            app.thebridge.data.remote.WdFavouriteDto("Call Mum", "u4", 12))) }), app.thebridge.feature.game.WdActions())
    }
    @Test fun rankings() = snap("rankings") {
        RankingsScreen(BoardDto("fitness", "2-5", 4, 31, listOf(BoardRowDto(1, "Iron Mornings", 94, "gold", 5), BoardRowDto(2, "Quiet Hustle", 88, "gold", 4),
            BoardRowDto(3, "Page a Day", 84, "silver", 3), BoardRowDto(4, "Dawn Runners", 82, "silver", 4, mine = true), BoardRowDto(5, "Slow Savers", 71, "bronze", 5))), false, {}, {})
    }
    @Test fun hallOfFame() = snap("hall") {
        HallOfFameScreen(BadgesDto(true, listOf(BadgeDto("first", true), BadgeDto("s7", true), BadgeDto("s21", false, progress = 9, goal = 21), BadgeDto("arch", true),
            BadgeDto("s30", false, progress = 9, goal = 30), BadgeDto("week", false), BadgeDto("ref", false, progress = 12, goal = 30), BadgeDto("ally", true), BadgeDto("goal", false))), {}, {})
    }
    // --- Encrypted DMs ---
    private val dmMsgs = listOf(
        DmMessageEntity("d1", "u1", false, "Saw your 30-day streak. How do you keep the mornings going?", now - 50 * 60_000),
        DmMessageEntity("d2", "u1", true, "Clothes out the night before, and the alarm across the room.", now - 45 * 60_000),
        DmMessageEntity("d3", "u1", false, "Trying that tomorrow.", now - 30 * 60_000),
        DmMessageEntity("d4", "u1", true, "Tell me how it goes", now - 60_000, status = "queued"),
        DmMessageEntity("d5", "u1", true, "Good luck!", now, status = "failed"),
    )
    @Test fun dmInbox() = snap("dm-inbox") {
        InboxScreen(InboxUi(listOf(
            DmRow(DmContactDto("u1", "Jide", true), dmMsgs[2], unread = true, verified = true),
            DmRow(DmContactDto("u2", "Funmi", true), dmMsgs[1].copy(peerUserId = "u2", createdAt = now - 26 * hour), unread = false, verified = false),
            DmRow(DmContactDto("u3", "Bayo", false), null, unread = false, verified = false)), loaded = true), {}, {}, now)
    }
    @Test fun dmThread() = snap("dm-thread") { ThreadScreen(ThreadUi("Jide", dmMsgs, Verification.Verified), ThreadActions(), now) }
    @Test fun dmThreadKeyChanged() = snap("dm-thread-changed") { ThreadScreen(ThreadUi("Jide", dmMsgs.take(3), Verification.Changed, input = "Are you on a new phone?"), ThreadActions(), now) }
    @Test fun dmSafety() = snap("dm-safety") {
        Box(Modifier.padding(24.dp)) { SafetyContent("Jide", listOf(listOf("05211", "84720", "39021", "77310", "10442", "93017", "28150", "64093", "11827", "50306", "72291", "40968")), {}, {}) }
    }
    // --- Paywall (prices come from the store; these are examples) ---
    @Test fun paywallAlliancePlus() = snap("paywall-alliance") {
        Box(Modifier.padding(24.dp)) { PaywallContent(PaywallUi(Product.AlliancePlus, loading = false, offers = listOf(Offer("m", "$3.99", Period.Month, 7)), selected = "m"), {}, {}, {}, {}) }
    }
    @Test fun appearance() = snap("appearance") { Box(Modifier.background(LocalBridgeColors.current.s1).padding(24.dp)) { app.thebridge.feature.shell.AppearanceContent("system") {} } }
    @Test fun coachStyles() = snap("coach-styles") { Box(Modifier.background(LocalBridgeColors.current.s1).padding(24.dp)) { app.thebridge.feature.shell.CoachStyleContent("balanced", hasPlus = false) {} } }
    @Test fun paywallPlusUnavailable() = snap("paywall-plus-off") { Box(Modifier.padding(24.dp)) { PaywallContent(PaywallUi(Product.Plus, available = false, loading = false), {}, {}, {}, {}) } }
    @Test fun profile() = snap("profile") { ProfileScreen("Sharon", "sharon@example.com", LocalDate.of(2026, 10, 1), {}, {}, onHall = {}) }
    @Test fun offlineBanner() = snap("offline") { OfflineBanner(3) }
    @Test fun upgrade() = snap("upgrade") { UpgradeScreen {} }
    // --- Game Night Arcade ---
    private val arcJson = kotlinx.serialization.json.Json { ignoreUnknownKeys = true; explicitNulls = false }
    private fun person(id: String, name: String) = app.thebridge.data.PersonDto(id, name)
    private fun bracket(done: Boolean) = app.thebridge.data.BracketDto("b1", "a2", "four", if (done) "done" else "active", round = if (done) 2 else 1, roundCount = 2, deadline = now + 3_600_000,
        votes = 3, voters = 7, champion = if (done) person("u1", "Ada") else null, players = listOf(person("u1", "Ada"), person("u2", "Kemi"), person("u3", "Dami")),
        stages = listOf("semis", "final"), myMatchId = "m1", playing = true,
        rounds = listOfNotNull(app.thebridge.data.BracketRoundDto(1, "semis", listOf(app.thebridge.data.BracketMatchDto("m1", 0, person("u1", "Ada"), person("u2", "Kemi"),
            if (done) "done" else "waiting", winnerId = if (done) "u1" else null, mine = true)), app.thebridge.data.ByeDto(person("u3", "Dami"), listOf(person("u1", "Ada"), person("u2", "Kemi")))),
            if (done) app.thebridge.data.BracketRoundDto(2, "final", listOf(app.thebridge.data.BracketMatchDto("m2", 0, person("u3", "Dami"), person("u1", "Ada"), "done", winnerId = "u1", mine = true))) else null))
    @Test fun arcPairings() = snap("arc-pairings") { app.thebridge.feature.arcade.PairingsScreen(app.thebridge.feature.arcade.PairingsUi(bracket(false), "u1", loading = false), {}, {}, {}, {}, {}) }
    @Test fun arcChampion() = snap("arc-champion") { app.thebridge.feature.arcade.PairingsScreen(app.thebridge.feature.arcade.PairingsUi(bracket(true), "u1", loading = false), {}, {}, {}, {}, {}) }
    private fun match(game: String, view: String, turn: String? = "u1", status: String = "active", winner: String? = null, scores: Map<String, Int> = mapOf("u1" to 0, "u2" to 0)) =
        app.thebridge.data.MatchDto("m1", "m1", game, "a2", players = listOf(person("u1", "Ada"), person("u2", "Sam")), turn = turn, status = status, winnerId = winner, scores = scores,
            scored = game == "word", you = "u1", now = now, view = arcJson.parseToJsonElement(view))
    @Test fun arcFour() = snap("arc-four") {
        val board = IntArray(42).also { b -> listOf(38 to 1, 39 to 2, 31 to 1, 32 to 2, 40 to 1, 24 to 2).forEach { (i, v) -> b[i] = v } }.joinToString(",")
        app.thebridge.feature.arcade.MatchScreen(app.thebridge.feature.arcade.MatchUi(match("four", """{"players":["u1","u2"],"board":[$board],"next":0,"moves":6,"last":24,"line":[]}"""), loading = false, now = now),
            app.thebridge.feature.arcade.MatchActions())
    }
    @Test fun arcWordDash() = snap("arc-word-dash") {
        val letters = "s,t,a,r,o,n,e,w,l,i,g,h,t,e,d,s".split(",").joinToString(",") { "\"$it\"" }
        app.thebridge.feature.arcade.MatchScreen(app.thebridge.feature.arcade.MatchUi(match("word", """{"game":"word","letters":[$letters],"seconds":80,"players":["u2","u1"],
            "rounds":{"u2":{"started":true,"ended":true,"score":42,"count":9,"found":[]},"u1":{"started":true,"endsAt":${now + 51_000},"ended":false,"score":34,"count":5,
            "found":[{"w":"star","pts":2},{"w":"stone","pts":4},{"w":"light","pts":6,"bonus":true}],"last":{"w":"light","ok":true,"reason":"ok","pts":6,"bonus":true}}}}""", scores = mapOf("u1" to 34, "u2" to 42)),
            loading = false, now = now), app.thebridge.feature.arcade.MatchActions())
    }
    @Test fun arcFleetDone() = snap("arc-fleet") {
        app.thebridge.feature.arcade.MatchScreen(app.thebridge.feature.arcade.MatchUi(match("fleet", """{"players":["u1","u2"],"next":1,"size":10,"placed":{"u1":true,"u2":true},
            "mine":{"ships":[{"cells":[0,1,2,3,4]},{"cells":[20,30,40,50]},{"cells":[77,78,79]},{"cells":[62,72,82]},{"cells":[95,96]}],"shots":[0,1,55,66]},
            "theirs":{"shots":[{"cell":11,"hit":true},{"cell":12,"hit":true},{"cell":44,"hit":false}],"ships":[{"cells":[11,12]}],"left":4},"last":{"by":"u1","cell":12,"hit":true,"sunk":[11,12]}}""", turn = "u2"),
            loading = false, now = now), app.thebridge.feature.arcade.MatchActions())
    }
    @Test fun arcFleetPlace() = snap("arc-fleet-place") {
        app.thebridge.feature.arcade.MatchScreen(app.thebridge.feature.arcade.MatchUi(match("fleet", """{"players":["u1","u2"],"next":null,"size":10,"placed":{"u1":false,"u2":true},
            "mine":{"ships":null,"shots":[]},"theirs":{"shots":[],"ships":[],"left":5}}""", turn = null), loading = false, now = now), app.thebridge.feature.arcade.MatchActions())
    }
    @Test fun arcResult() = snap("arc-result") {
        app.thebridge.feature.arcade.MatchScreen(app.thebridge.feature.arcade.MatchUi(match("word", """{"game":"word","letters":[],"seconds":80,"players":["u2","u1"],"rounds":{"u2":{"ended":true,"score":42,"found":[{"w":"stone","pts":4}]},"u1":{"ended":true,"score":52,"found":[{"w":"lights","pts":6}]}}}""",
            turn = null, status = "done", winner = "u1", scores = mapOf("u1" to 52, "u2" to 42)).copy(result = "played"), loading = false, now = now), app.thebridge.feature.arcade.MatchActions())
    }
    @Test fun arcChallengeCards() = snap("arc-challenge-cards") {
        androidx.compose.foundation.layout.Column(Modifier.padding(16.dp), verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)) {
            app.thebridge.feature.arcade.ChallengeCard(app.thebridge.data.MatchCardDto("m1", "word", players = listOf(person("u2", "Sam"), person("u1", "Ada")), turn = "u1", status = "active", toBeat = 42), "u1") {}
            app.thebridge.feature.arcade.ChallengeCard(app.thebridge.data.MatchCardDto("m2", "cup", players = listOf(person("u1", "Ada"), person("u2", "Kemi")), turn = null, status = "done", winnerId = "u1",
                result = "played", scored = true, scores = mapOf("u1" to 6, "u2" to 4)), "u3") {}
        }
    }
    @Test fun arcLiveResults() = snap("arc-live-results") {
        app.thebridge.feature.arcade.LiveArcadeScreen(app.thebridge.feature.arcade.LiveUi(app.thebridge.data.LiveGameDto("g1", "hoops", "a2", "results",
            players = listOf(app.thebridge.data.LivePlayerDto("u1", "Ada"), app.thebridge.data.LivePlayerDto("u2", "Kemi"), app.thebridge.data.LivePlayerDto("u3", "Dami")),
            results = listOf(app.thebridge.data.LiveResultDto("u1", "Ada", 9, 1), app.thebridge.data.LiveResultDto("u2", "Kemi", 7, 2), app.thebridge.data.LiveResultDto("u3", "Dami", 7, 2))),
            me = "u1", loading = false, now = now), {}, {}, {}, {})
    }
}
