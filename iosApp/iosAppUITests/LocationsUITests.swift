import XCTest

final class LocationsUITests: AbfuhrAppUITestCase {
    func testLocationsTabDisplaysTheMap() {
        launchApp()
        selectTab("Standorte")

        XCTAssertTrue(app.navigationBars["Standorte"].waitForExistence(timeout: 10))
        XCTAssertTrue(app.maps.firstMatch.waitForExistence(timeout: 10))
    }

    func testLocationsMapRespondsToPanGesture() {
        launchApp()
        selectTab("Standorte")

        let map = app.maps.firstMatch
        XCTAssertTrue(map.waitForExistence(timeout: 10))
        map.swipeUp()

        XCTAssertTrue(map.exists)
    }
}