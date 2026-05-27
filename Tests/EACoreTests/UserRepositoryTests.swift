import XCTest
@testable import EACore

final class UserRepositoryTests: XCTestCase {
    
    var database: InMemoryDatabase!
    var repo: UserRepository!
    
    override func setUp() {
        super.setUp()
        database = InMemoryDatabase()
        repo = UserRepository(database: database)
    }
    
    func testRegister_Success() async {
        let result = await repo.register(username: "testuser", rawPassword: "pass123", email: "test@test.com", role: "user")
        XCTAssertTrue(result)
    }
    
    func testRegister_DuplicateUsername_Fails() async {
        _ = await repo.register(username: "testuser", rawPassword: "pass1", email: "a@b.com", role: "user")
        let result = await repo.register(username: "testuser", rawPassword: "pass2", email: "c@d.com", role: "user")
        XCTAssertFalse(result)
    }
    
    func testLogin_Success() async {
        _ = await repo.register(username: "user1", rawPassword: "mypass", email: "u@e.com", role: "user")
        let result = await repo.login(username: "user1", password: "mypass")
        XCTAssertEqual(result, .success)
    }
    
    func testLogin_WrongPassword() async {
        _ = await repo.register(username: "user1", rawPassword: "mypass", email: "u@e.com", role: "user")
        let result = await repo.login(username: "user1", password: "wrongpass")
        XCTAssertEqual(result, .wrongPassword)
    }
    
    func testLogin_UserNotFound() async {
        let result = await repo.login(username: "nonexistent", password: "pass")
        XCTAssertEqual(result, .userNotFound)
    }
    
    func testResetPassword_Success() async {
        _ = await repo.register(username: "user1", rawPassword: "oldpass", email: "u@e.com", role: "user")
        let resetResult = await repo.resetPassword(username: "user1", newPassword: "newpass")
        XCTAssertTrue(resetResult)
        
        // Verify new password works
        let loginResult = await repo.login(username: "user1", password: "newpass")
        XCTAssertEqual(loginResult, .success)
        
        // Verify old password no longer works
        let oldLoginResult = await repo.login(username: "user1", password: "oldpass")
        XCTAssertEqual(oldLoginResult, .wrongPassword)
    }
    
    func testResetPassword_UserNotFound() async {
        let result = await repo.resetPassword(username: "nobody", newPassword: "newpass")
        XCTAssertFalse(result)
    }
    
    func testFindUser_Exists() async {
        _ = await repo.register(username: "findme", rawPassword: "pass", email: "f@e.com", role: "doctor")
        let user = await repo.findUser(username: "findme")
        XCTAssertNotNil(user)
        XCTAssertEqual(user?.username, "findme")
        XCTAssertEqual(user?.email, "f@e.com")
        XCTAssertEqual(user?.role, "doctor")
    }
    
    func testFindUser_NotExists() async {
        let user = await repo.findUser(username: "ghost")
        XCTAssertNil(user)
    }
}

// Make LoginResult Equatable for testing
extension UserRepository.LoginResult: Equatable {
    public static func == (lhs: UserRepository.LoginResult, rhs: UserRepository.LoginResult) -> Bool {
        switch (lhs, rhs) {
        case (.success, .success): return true
        case (.userNotFound, .userNotFound): return true
        case (.wrongPassword, .wrongPassword): return true
        default: return false
        }
    }
}
