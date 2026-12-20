import XCTest
@testable import Strand

/// The independently distributed app must check its own release feed, never the upstream project's.
@MainActor
final class UpdateCheckerTests: XCTestCase {

    func testReleaseFeedUsesTheIndependentFork() {
        XCTAssertEqual(
            UpdateChecker.releasesEndpoint.absoluteString,
            "https://api.github.com/repos/binesheb/noop/releases/latest"
        )
        XCTAssertFalse(UpdateChecker.releasesEndpoint.absoluteString.contains("ryanbr/noop"))
    }
}
