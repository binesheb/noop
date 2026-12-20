import SwiftUI
import StrandDesign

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

/// Compact, transient app-wide status. Platform shells place this in their content flow
/// (safeAreaInset / a vertical stack), so it always reserves its own space and never overlays a screen.
struct GlobalSyncProgressView: View {
    @EnvironmentObject private var live: LiveState
    @State private var displayedState: GlobalSyncProgressState = .hidden

    var body: some View {
        let state = GlobalSyncProgressState.resolve(
            backfilling: live.backfilling,
            chunks: live.syncChunksThisSession,
            pagesBehindAtConnect: live.pagesBehindAtConnect,
            historyPendingSync: live.historyPendingSync
        )

        Group {
            if displayedState != .hidden {
                HStack(spacing: 8) {
                    switch displayedState {
                    case let .syncing(chunks, pagesBehind):
                        let copy = SyncActivityCopy.syncing(chunks: chunks, pagesBehind: pagesBehind)
                        Image(systemName: "arrow.triangle.2.circlepath")
                            .foregroundStyle(StrandPalette.accent)
                        Text([copy.status, copy.detail].compactMap { $0 }.joined(separator: " · "))
                            .font(.system(size: 11, weight: .semibold))
                            .monospacedDigit()
                            .lineLimit(1)
                            .accessibilityLabel(syncingAccessibilityLabel(chunks: chunks, pagesBehind: pagesBehind))
                        Spacer(minLength: 4)
                        ProgressView()
                            .progressViewStyle(.linear)
                            .tint(StrandPalette.accent)
                            .frame(width: 52)
                            .accessibilityLabel("Syncing strap history")
                    case .pending:
                        Image(systemName: "clock.arrow.circlepath")
                            .foregroundStyle(StrandPalette.textSecondary)
                        Text("Pending sync")
                            .font(.system(size: 11, weight: .semibold))
                        Text("May be incomplete")
                            .font(.system(size: 10))
                            .foregroundStyle(StrandPalette.textSecondary)
                            .lineLimit(1)
                        Spacer(minLength: 0)
                    case .hidden:
                        EmptyView()
                    }
                }
                .padding(.horizontal, 12)
                .padding(.vertical, 4)
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(StrandPalette.surfaceBase)
                .overlay(alignment: .bottom) {
                    Rectangle().fill(StrandPalette.hairline).frame(height: 1)
                }
                .accessibilityElement(children: .combine)
                .transition(.move(edge: .top).combined(with: .opacity))
            }
        }
        .animation(.easeOut(duration: 0.18), value: displayedState)
        .task(id: state) {
            switch state {
            case .syncing:
                displayedState = state
            case .pending:
                displayedState = .pending
                try? await Task.sleep(nanoseconds: 4_500_000_000)
                if !Task.isCancelled { displayedState = .hidden }
            case .hidden:
                // Keep the final sync status briefly, then remove the row automatically.
                try? await Task.sleep(nanoseconds: 1_800_000_000)
                if !Task.isCancelled { displayedState = .hidden }
            }
        }
        .allowsHitTesting(false)
    }

    private func syncingAccessibilityLabel(chunks: Int, pagesBehind: Int?) -> String {
        let line = SyncActivityCopy.syncing(chunks: chunks, pagesBehind: pagesBehind)
        return [line.status, line.detail].compactMap { $0 }.joined(separator: ", ")
    }
}
