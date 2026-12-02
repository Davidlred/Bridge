import SwiftUI

/// One ship on the grid, as the server takes it: top-left square, length, across or down.
struct ShipSpot: Equatable {
    let x: Int; let y: Int; let len: Int; let across: Bool
    var cells: [Int] { (0..<len).map { i in across ? y * 10 + x + i : (y + i) * 10 + x } }
    var fits: Bool { x >= 0 && y >= 0 && (across ? x + len <= 10 && y < 10 : y + len <= 10 && x < 10) }
    var json: [String: Any] { ["x": x, "y": y, "len": len, "across": across] }
}

let fleetLengths = [5, 4, 3, 3, 2]

/// One ship of each length at random, all inside the grid and none overlapping.
func shuffleFleet<R: RandomNumberGenerator>(using rng: inout R) -> [ShipSpot] {
    while true {
        var used = Set<Int>(), out: [ShipSpot] = []
        for len in fleetLengths {
            var placed: ShipSpot?
            for _ in 0..<200 {
                let s = ShipSpot(x: Int.random(in: 0..<10, using: &rng), y: Int.random(in: 0..<10, using: &rng), len: len, across: Bool.random(using: &rng))
                if s.fits && used.isDisjoint(with: s.cells) { placed = s; break }
            }
            guard let placed else { break }
            used.formUnion(placed.cells); out.append(placed)
        }
        if out.count == fleetLengths.count { return out }
    }
}

func shuffleFleet() -> [ShipSpot] { var g = SystemRandomNumberGenerator(); return shuffleFleet(using: &g) }

/// Hiding the fleet: pick a ship, tap the square where it starts (going across or down); tap a ship on the grid to
/// pick it up again. Shuffle lays them all out at random. Ready sends them.
struct FleetPlacement: View {
    let busy: Bool; let send: ([String: Any]) -> Void
    @State private var spots: [ShipSpot?] = Array(repeating: nil, count: fleetLengths.count)
    @State private var chosen = 0
    @State private var across = true
    @State private var note: String?

    private var owner: [Int: Int] {
        var m: [Int: Int] = [:]
        for (i, s) in spots.enumerated() { for c in s?.cells ?? [] { m[c] = i } }
        return m
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 14) {
            VStack(alignment: .leading, spacing: 12) {
                Text("Hide your five ships. Pick a ship, then tap the square where it starts. Tap a ship on the grid to move it. Sink all of theirs to win.")
                    .font(BFont.body(14)).foregroundStyle(Theme.ink).fixedSize(horizontal: false, vertical: true)
                HStack(spacing: 8) { ForEach(fleetLengths.indices, id: \.self) { i in chip(i) } }
                HStack(spacing: 8) {
                    Button(across ? String(localized: "Across") : String(localized: "Down")) { across.toggle() }.buttonStyle(SecondaryButtonStyle())
                    Button("Shuffle") { spots = shuffleFleet(); note = nil }.buttonStyle(SecondaryButtonStyle())
                }
                if let note { Text(note).font(BFont.body(13)).foregroundStyle(Theme.warn) }
            }
            .padding(16).background(Theme.s2, in: RoundedRectangle(cornerRadius: 20, style: .continuous)).padding(.horizontal, 16)
            .onChange(of: note) { _, n in if let n { AccessibilityNotification.Announcement(n).post() } }
            grid.padding(.horizontal, 16)
            Button("Ready") { send(["t": "place", "ships": spots.compactMap { $0?.json }]) }
                .buttonStyle(PrimaryButtonStyle()).disabled(busy || spots.contains { $0 == nil }).padding(.horizontal, 16)
        }
    }

    private func chip(_ i: Int) -> some View {
        let picked = i == chosen, len = fleetLengths[i], placed = spots[i] != nil
        return Button { chosen = i; note = nil } label: {
            HStack(spacing: 2) { ForEach(0..<len, id: \.self) { _ in RoundedRectangle(cornerRadius: 2).fill(placed ? Theme.ink2 : Theme.mut).frame(width: 6, height: 12) } }
                .padding(.horizontal, 6).frame(minHeight: 44)
                .overlay(RoundedRectangle(cornerRadius: 8).strokeBorder(picked ? Theme.ink : Theme.line, lineWidth: picked ? 2 : 1))
        }
        .buttonStyle(.plain)
        .accessibilityLabel(Text(placed ? String(localized: "\(len)-square ship, placed") : String(localized: "\(len)-square ship")))
        .accessibilityAddTraits(picked ? .isSelected : [])
    }

    private var grid: some View {
        let own = owner
        return VStack(spacing: 2) {
            ForEach(0..<10, id: \.self) { row in
                HStack(spacing: 2) { ForEach(0..<10, id: \.self) { col in square(row * 10 + col, ship: own[row * 10 + col], owner: own) } }
            }
        }
        .padding(6).background(Theme.s2, in: RoundedRectangle(cornerRadius: 16, style: .continuous))
    }

    private func square(_ cell: Int, ship: Int?, owner: [Int: Int]) -> some View {
        let name = "\(Character(UnicodeScalar(UInt8(65 + cell % 10))))\(cell / 10 + 1)"
        return Button { tap(cell, ship: ship, owner: owner) } label: {
            RoundedRectangle(cornerRadius: 4, style: .continuous).fill(ship != nil ? Theme.ink2 : Theme.s1).aspectRatio(1, contentMode: .fit)
        }
        .buttonStyle(.plain)
        .accessibilityLabel(Text(ship != nil ? "\(name), " + String(localized: "Your ship") : name))
        .accessibilityHint(Text(ship != nil ? String(localized: "Pick up this ship") : String(localized: "Put the ship here")))
    }

    private func tap(_ cell: Int, ship: Int?, owner: [Int: Int]) {
        if let ship { spots[ship] = nil; chosen = ship; note = nil; return }
        let s = ShipSpot(x: cell % 10, y: cell / 10, len: fleetLengths[chosen], across: across)
        if !s.fits { note = String(localized: "It doesn't fit there. Try another square, or turn it."); return }
        if s.cells.contains(where: { owner[$0] != nil && owner[$0] != chosen }) { note = String(localized: "Another ship is in the way."); return }
        spots[chosen] = s; note = nil
        chosen = spots.firstIndex { $0 == nil } ?? chosen
    }
}
