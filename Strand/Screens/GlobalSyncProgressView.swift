import SwiftUI

/// App-shell sync state. The strap protocol does not expose a reliable total record count,
/// so the UI must never turn acknowledged chunks into a percentage.
enum GlobalSyncProgressState: Equatable {
    case hidden
    case syncing(chunks: Int, pagesBehindAtConnect: Int?)
    case pending

    static func resolve(backfilling: Bool, chunks: Int, pagesBehindAtConnect: Int?,
                        historyPendingSync: Bool) -> Self {
        if backfilling {
            return .syncing(chunks: max(0, chunks),
                            pagesBehindAtConnect: pagesBehindAtConnect.flatMap { $0 > 0 ? $0 : nil })
        }
        return historyPendingSync ? .pending : .hidden
    }
}

/// A single app-wide sync indicator, mounted by the platform navigation shells rather than screens.
/// It stays visible while navigating and distinguishes an active transfer from a known pending backlog.
struct GlobalSyncProgressView: View {
    @EnvironmentObject private var live: LiveState

    var body: some View {
        let state = GlobalSyncProgressState.resolve(
            backfilling: live.backfilling,
            chunks: live.syncChunksThisSession,
            pagesBehindAtConnect: live.pagesBehindAtConnect,
            historyPendingSync: live.historyPendingSync
        )

        Group {
            switch state {
            case .hidden:
                EmptyView()
            case let .syncing(chunks, pagesBehind):
                VStack(alignment: .leading, spacing: 4) {
                    HStack(spacing: 7) {
                        Image(systemName: "arrow.triangle.2.circlepath")
                            .symbolEffect(.rotate, options: .repeating)
                        Text("Syncing strap history")
                            .font(.system(size: 11, weight: .semibold))
                        Spacer(minLength: 8)
                        if chunks > 0 {
                            Text(String(localized: "\(chunks) chunks received"))
                                .font(.system(size: 10, weight: .medium, design: .rounded))
                                .monospacedDigit()
                                .foregroundStyle(StrandPalette.textSecondary)
                        }
                    }
                    ProgressView()
                        .progressViewStyle(.linear)
                        .tint(StrandPalette.accent)
                        .accessibilityLabel("Syncing strap history")
                    if let pagesBehind {
                        Text("\(pagesBehind) pages behind at connect")
                            .font(.system(size: 10))
                            .foregroundStyle(StrandPalette.textSecondary)
                    }
                }
                .accessibilityElement(children: .combine)
                .accessibilityLabel(syncingAccessibilityLabel(chunks: chunks, pagesBehind: pagesBehind))
            case .pending:
                HStack(spacing: 7) {
                    Image(systemName: "clock.arrow.circlepath")
                    Text("History updates pending — displayed data may be incomplete")
                        .font(.system(size: 11, weight: .semibold))
                    Spacer(minLength: 0)
                }
                .accessibilityElement(children: .combine)
            }
        }
        .padding(.horizontal, 12)
        .padding(.vertical, 7)
        .background(StrandPalette.surfaceBase.opacity(0.97))
        .overlay(alignment: .bottom) {
            Rectangle().fill(StrandPalette.hairline).frame(height: 1)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .allowsHitTesting(false)
    }

    private func syncingAccessibilityLabel(chunks: Int, pagesBehind: Int?) -> String {
        var parts = [String(localized: "Syncing strap history")]
        if chunks > 0 { parts.append(String(localized: "\(chunks) chunks received")) }
        if let pagesBehind { parts.append(String(localized: "\(pagesBehind) pages behind at connect")) }
        return parts.joined(separator: ", ")
    }
}
