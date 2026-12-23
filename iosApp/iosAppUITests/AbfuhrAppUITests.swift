import XCTest

class AbfuhrAppUITestCase: XCTestCase {
    var app: XCUIApplication!

    override func setUpWithError() throws {
        continueAfterFailure = false
        app = XCUIApplication()
        app.launchArguments += ["-firstSync", "YES"]
    }

    func launchApp() {
        app.launch()
        XCTAssertTrue(app.navigationBars["Abfuhrtermine"].waitForExistence(timeout: 20))
    }

    func selectTab(_ title: String) {
        let closeSearchButton = app.navigationBars.buttons["Close"].firstMatch
        if closeSearchButton.exists {
            closeSearchButton.tap()
        }

        let tabBarButton = app.tabBars.buttons[title].firstMatch
        if tabBarButton.exists {
            tabBarButton.tap()
            if app.navigationBars[title].waitForExistence(timeout: 2) {
                return
            }
        }

        for _ in 0..<3 {
            let button = app.buttons[title].firstMatch
            if button.exists {
                button.tap()
            } else {
                let nextPageButton = app.buttons["Next Page"].firstMatch
                guard nextPageButton.exists else { break }
                nextPageButton.tap()
                continue
            }

            if app.navigationBars[title].waitForExistence(timeout: 2) {
                return
            }
        }

        XCTAssertTrue(app.navigationBars[title].waitForExistence(timeout: 5), "Failed to open screen: \(title)")
    }

    func searchFieldForCurrentScreen() -> XCUIElement {
        let searchField = app.searchFields.firstMatch
        if searchField.waitForExistence(timeout: 2) {
            return searchField
        }

        let searchButton = app.navigationBars.buttons["Search"].firstMatch
        XCTAssertTrue(searchButton.waitForExistence(timeout: 5), "Missing search control")
        searchButton.tap()
        XCTAssertTrue(searchField.waitForExistence(timeout: 10))
        return searchField
    }
}