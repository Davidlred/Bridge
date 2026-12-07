import Foundation
import SwiftData
@preconcurrency import UserNotifications

/// Reminder times chosen in Profile → Notifications. nil = off. `learned`: the times come from the user's routine
/// ("Let Arc learn my routine"); it is never saved.
struct ReminderSettings: Equatable, Sendable {
    var daily: DateComponents? = DateComponents(hour: 8, minute: 0)
    var streakRisk: DateComponents? = DateComponents(hour: 20, minute: 0)
    var learned = false

    static func load() -> ReminderSettings {
        let d = UserDefaults.standard
        func read(_ key: String, _ def: Int) -> DateComponents? {
            guard let v = d.object(forKey: key) as? Int else { return DateComponents(hour: def, minute: 0) }
            return v < 0 ? nil : DateComponents(hour: v / 60, minute: v % 60)
        }
        return ReminderSettings(daily: read("reminder.daily", 8), streakRisk: read("reminder.risk", 20))
    }
    func save() {
        let enc = { (c: DateComponents?) in c.map { ($0.hour ?? 0) * 60 + ($0.minute ?? 0) } ?? -1 }
        UserDefaults.standard.set(enc(daily), forKey: "reminder.daily")
        UserDefaults.standard.set(enc(streakRisk), forKey: "reminder.risk")
    }
}

/// Local reminders scheduled on the device, so they work offline and with the app closed. iOS keeps at most 64 pending
/// requests: the daily reminder repeats (one request), streak-at-risk is set for each of the next 7 days, and task
/// reminders fill what's left, up to 7 days, nearest first. Every change to the plan, sync, app launch and background
/// refresh lays them out again, so someone who stays away a few days is still reminded.
/// Wall-clock components, so DST shifts don't move them. Streak-at-risk and task reminders for days already done are skipped.
actor NotificationScheduler {
    static let shared = NotificationScheduler()
    private let center = UNUserNotificationCenter.current()
    private let days = 7
    private let budget = 60     // under iOS's 64, leaving room for Arc's reminders

    /// iOS: provisional (quiet) authorisation after the first plan; the full prompt comes later (after day 1).
    func requestProvisional() async { _ = try? await center.requestAuthorization(options: [.alert, .sound, .provisional]) }
    func requestFull() async -> Bool { (try? await center.requestAuthorization(options: [.alert, .sound])) ?? false }
    func authorized() async -> Bool {
        let s = await center.notificationSettings().authorizationStatus
        return s == .authorized || s == .provisional || s == .ephemeral
    }

    func reschedule() async {
        let snapshot = await MainActor.run { Self.snapshot() }
        // Everything this scheduler set before; reminders set by asking Arc ("arc.…") stay.
        let mine = await center.pendingNotificationRequests().map(\.identifier).filter { !$0.hasPrefix(ArcReminders.prefix) }
        center.removePendingNotificationRequests(withIdentifiers: mine)
        guard snapshot.hasGoals else { return }
        let settings = await MainActor.run { RhythmStore.effective(ReminderSettings.load()) }
        var requests: [UNNotificationRequest] = []
        var risk: [UNNotificationRequest] = []
        func content(_ title: String, _ body: String?) -> UNMutableNotificationContent {
            let c = UNMutableNotificationContent()
            c.title = title
            if let body { c.body = body }
            c.sound = .default
            c.interruptionLevel = .timeSensitive
            return c
        }
        // The daily reminder needs no per-day check, so one repeating request covers every day.
        if let d = settings.daily {
            requests.append(UNNotificationRequest(identifier: "daily", content: content(String(localized: "Today's plan is ready."), nil),
                                                  trigger: UNCalendarNotificationTrigger(dateMatching: DateComponents(hour: d.hour, minute: d.minute), repeats: true)))
        }
        var tasks: [UNNotificationRequest] = []
        for offset in 0..<days {
            let day = Day.add(offset, to: LocalDay.today())
            guard let date = Day.parse(day) else { continue }
            func at(_ time: DateComponents, id: String, title: String, body: String?) -> UNNotificationRequest? {
                var c = Day.calendar.dateComponents([.year, .month, .day], from: date)
                c.hour = time.hour; c.minute = time.minute
                guard let fire = Day.calendar.date(from: c), fire > .now else { return nil }
                return UNNotificationRequest(identifier: "\(id)|\(day)", content: content(title, body), trigger: UNCalendarNotificationTrigger(dateMatching: c, repeats: false))
            }
            // Today: skip the nudge if something is already done. Later days are re-evaluated on the next reschedule.
            if let r = settings.streakRisk, !(offset == 0 && snapshot.anyDoneToday),
               let req = at(r, id: "risk", title: String(localized: "One task today keeps your streak going."), body: nil) { risk.append(req) }
            for t in snapshot.tasks where !(offset == 0 && t.doneToday) {
                guard let (h, m) = TaskTime.parse(t.time),
                      let req = at(DateComponents(hour: h, minute: m), id: "task-\(t.id)", title: t.title, body: String(localized: "Planned for \(t.time ?? "")")) else { continue }
                tasks.append(req)
            }
        }
        // Nearest first: the daily reminder, every streak nudge, then task reminders day by day until the budget is used.
        requests += risk
        requests += tasks.prefix(max(0, budget - requests.count))
        for r in requests { try? await center.add(r) }
    }

    private struct Snapshot: Sendable {
        struct T: Sendable { let id: String; let title: String; let time: String?; let doneToday: Bool }
        let hasGoals: Bool; let anyDoneToday: Bool; let tasks: [T]
    }

    @MainActor private static func snapshot() -> Snapshot {
        let ctx = Persistence.container.mainContext
        let today = LocalDay.today()
        let goals = (try? ctx.fetch(FetchDescriptor<GoalEntity>(predicate: #Predicate { $0.status == "active" }))) ?? []
        let done = Set(((try? ctx.fetch(FetchDescriptor<CompletionEntity>(predicate: #Predicate { $0.localDate == today }))) ?? []).map(\.taskId))
        let tasks = goals.flatMap(\.tasks).filter { $0.deletedAt == nil }
        return Snapshot(hasGoals: !goals.isEmpty, anyDoneToday: tasks.contains { done.contains($0.id) },
                        tasks: tasks.map { .init(id: $0.id.uuidString, title: $0.title, time: $0.timeOfDay, doneToday: done.contains($0.id)) })
    }
}
