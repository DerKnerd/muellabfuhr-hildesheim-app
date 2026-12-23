import XCTest

final class PickupUITests: AbfuhrAppUITestCase {
    func testAddressSearchAcceptsAQuery() {
        launchApp()

        let searchField = searchFieldForCurrentScreen()
        searchField.tap()
        searchField.typeText("Hildesheim")

        XCTAssertEqual(searchField.value as? String, "Hildesheim")
    }
}