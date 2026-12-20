import XCTest
@testable import Strand

final class GlobalSyncProgressStateTests: XCTestCase {
    func testActiveSyncTakesPriorityOverPendingAndCarriesHonestCounts() {
        XCTAssertEqual(
            GlobalSyncProgressState.resolve(
                backfilling: true, chunks: 4, pagesBehindAtConnect: 120,
                historyPendingSync: true
            ),
            .syncing(chunks: 4, pagesBehindAtConnect: 120)
        )
    }

    func testZeroBacklogIsNotShownAsPagesBehind() {
        XCTAssertEqual(
            GlobalSyncProgressState.resolve(
                backfilling: true, chunks: 1, pagesBehindAtConnect: 0,
                historyPendingSync: false
            ),
            .syncing(chunks: 1, pagesBehindAtConnect: nil)
        )
    }

    func testPendingHistoryIsDistinctFromActiveTransfer() {
        XCTAssertEqual(
            GlobalSyncProgressState.resolve(
                backfilling: false, chunks: 0, pagesBehindAtConnect: 120,
                historyPendingSync: true
            ),
            .pending
        )
    }

    func testIdleIsHidden() {
        XCTAssertEqual(
            GlobalSyncProgressState.resolve(
                backfilling: false, chunks: 0, pagesBehindAtConnect: nil,
                historyPendingSync: false
            ),
            .hidden
        )
    }
}
