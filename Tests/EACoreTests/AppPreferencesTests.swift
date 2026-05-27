import XCTest
@testable import EACore

final class AppPreferencesTests: XCTestCase {
    
    var prefs: AppPreferences!
    var defaults: UserDefaults!
    
    override func setUp() {
        super.setUp()
        defaults = UserDefaults(suiteName: "test_\(UUID().uuidString)")!
        prefs = AppPreferences(defaults: defaults)
    }
    
    override func tearDown() {
        defaults.removePersistentDomain(forName: defaults.description)
        super.tearDown()
    }
    
    func testInitialState_NotLoggedIn() {
        XCTAssertFalse(prefs.isLoggedIn)
        XCTAssertNil(prefs.lastUsername)
    }
    
    func testSetLogin() {
        prefs.setLogin("testuser")
        XCTAssertTrue(prefs.isLoggedIn)
        XCTAssertEqual(prefs.lastUsername, "testuser")
    }
    
    func testClearLogin() {
        prefs.setLogin("testuser")
        prefs.clearLogin()
        XCTAssertFalse(prefs.isLoggedIn)
        XCTAssertNil(prefs.lastUsername)
    }
    
    func testLastDevice() {
        XCTAssertNil(prefs.lastDevice)
        
        prefs.setLastDevice("EA-Monitor-01")
        XCTAssertEqual(prefs.lastDevice, "EA-Monitor-01")
        
        prefs.setLastDevice("")
        XCTAssertNil(prefs.lastDevice)
    }
}
