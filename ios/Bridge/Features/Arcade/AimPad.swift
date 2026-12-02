import SwiftUI

typealias Aim = (angle: Double, power: Double)

/// How a game reads its angle: up to `maxTurn` either side of straight ahead, or any direction (`maxTurn` nil, wraps round).
struct AimRange { let maxTurn: Double? }

/// Steps an aim one press (about 3 degrees, or a tenth of the power); any-direction aims wrap.
func stepAim(_ aim: Aim, _ range: AimRange, turn: Int = 0, power: Int = 0) -> Aim {
    var a = aim.angle + Double(turn) * 0.05
    if let m = range.maxTurn { a = min(m, max(-m, a)) } else { a = (a + .pi).truncatingRemainder(dividingBy: 2 * .pi); if a < 0 { a += 2 * .pi }; a -= .pi }
    let p = ((aim.power + Double(power) * 0.1) * 10).rounded() / 10
    return (a, min(1, max(0.1, p)))
}

/// Aiming with buttons instead of a drag: turn, softer or harder, then shoot. It opens by itself with VoiceOver on.
/// `value` is the aim the game draws while the pad is open (the same preview as a drag).
struct AimPad: View {
    @Binding var value: Aim?
    let range: AimRange
    let enabled: Bool
    let shoot: (Double, Double) -> Void
    @Environment(\.accessibilityVoiceOverEnabled) private var voiceOver
    @State private var opened: Bool?

    private var isOpen: Bool { opened ?? voiceOver }

    var body: some View {
        VStack(spacing: 8) {
            Button(isOpen ? String(localized: "Hide aim buttons") : String(localized: "Aim with buttons")) {
                opened = !isOpen
                value = isOpen ? (value ?? (0, 0.5)) : nil
            }
            .font(BFont.body(13, .semibold)).foregroundStyle(Theme.ink).frame(minHeight: 44)
            if isOpen, let aim = value {
                Text(readout(aim)).font(BFont.body(13)).foregroundStyle(Theme.mut).multilineTextAlignment(.center)
                    .onChange(of: readout(aim)) { _, t in AccessibilityNotification.Announcement(t).post() }
                HStack(spacing: 8) {
                    Button("Turn left") { value = stepAim(aim, range, turn: -1) }.buttonStyle(SecondaryButtonStyle())
                    Button("Turn right") { value = stepAim(aim, range, turn: 1) }.buttonStyle(SecondaryButtonStyle())
                }
                HStack(spacing: 8) {
                    Button("Softer") { value = stepAim(aim, range, power: -1) }.buttonStyle(SecondaryButtonStyle())
                    Button("Harder") { value = stepAim(aim, range, power: 1) }.buttonStyle(SecondaryButtonStyle())
                }
                Button("Shoot") { shoot(aim.angle, aim.power) }.buttonStyle(PrimaryButtonStyle()).disabled(!enabled)
            }
        }
        .padding(.horizontal, 16)
        .onAppear { if isOpen && value == nil { value = (0, 0.5) } }
    }

    private func readout(_ aim: Aim) -> String {
        let deg = Int((abs(aim.angle) * 180 / .pi).rounded())
        let dir: String
        if range.maxTurn == nil { dir = String(localized: "\((Int((aim.angle * 180 / .pi).rounded()) + 360) % 360)°") }
        else if deg == 0 { dir = String(localized: "straight") }
        else if aim.angle < 0 { dir = String(localized: "\(deg)° left") }
        else { dir = String(localized: "\(deg)° right") }
        return String(localized: "Aim \(dir) · Power \(Int((aim.power * 100).rounded()))%")
    }
}
