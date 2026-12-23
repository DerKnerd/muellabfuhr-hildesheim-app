import XCTest

final class WasteSortingUITests: AbfuhrAppUITestCase {
    func testSearchAcceptsAQuery() {
        launchApp()
        selectTab("Sortierhilfe")
        XCTAssertTrue(app.navigationBars["Sortierhilfe"].waitForExistence(timeout: 10))

        let searchField = searchFieldForCurrentScreen()
        searchField.coordinate(withNormalizedOffset: CGVector(dx: 0.25, dy: 0.5)).tap()
        XCTAssertTrue(app.keyboards.firstMatch.waitForExistence(timeout: 5))
        searchField.typeText("Papier")

        XCTAssertEqual(searchField.value as? String, "Papier")
    }
}