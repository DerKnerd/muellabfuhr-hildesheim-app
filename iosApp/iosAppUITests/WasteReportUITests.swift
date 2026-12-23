import XCTest

final class WasteReportUITests: AbfuhrAppUITestCase {
    func testReportTabDisplaysItsForm() {
        launchApp()
        selectTab("Müll melden")

        XCTAssertTrue(app.navigationBars["Müll melden"].waitForExistence(timeout: 10))
        XCTAssertTrue(app.textFields["Position"].waitForExistence(timeout: 10))
        XCTAssertTrue(app.staticTexts["Kommentar"].exists)
        XCTAssertTrue(app.textViews.firstMatch.exists)
        XCTAssertTrue(app.buttons["Foto hinzufügen"].exists)
    }

    func testCommentCanBeEntered() {
        launchApp()
        selectTab("Müll melden")

        let commentField = app.textViews.firstMatch
        XCTAssertTrue(commentField.waitForExistence(timeout: 10))
        commentField.coordinate(withNormalizedOffset: CGVector(dx: 0.25, dy: 0.5)).tap()
        XCTAssertTrue(app.keyboards.firstMatch.waitForExistence(timeout: 5))
        commentField.typeText("Testmeldung")

        XCTAssertEqual(commentField.value as? String, "Testmeldung")
    }

    func testPhotoButtonKeepsFormAvailableWhenCameraIsUnavailable() {
        launchApp()
        selectTab("Müll melden")

        let photoButton = app.buttons["Foto hinzufügen"]
        XCTAssertTrue(photoButton.waitForExistence(timeout: 10))
        photoButton.tap()

        XCTAssertTrue(app.textFields["Position"].exists)
        XCTAssertTrue(photoButton.exists)
    }
}