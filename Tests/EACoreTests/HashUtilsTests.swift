import XCTest
@testable import EACore

final class HashUtilsTests: XCTestCase {
    
    func testGenerateSalt_ReturnsNonEmptyString() {
        let salt = HashUtils.generateSalt()
        XCTAssertFalse(salt.isEmpty)
    }
    
    func testGenerateSalt_ReturnsDifferentValues() {
        let salt1 = HashUtils.generateSalt()
        let salt2 = HashUtils.generateSalt()
        XCTAssertNotEqual(salt1, salt2)
    }
    
    func testHashPassword_ReturnsDeterministicResult() {
        let salt = "testSalt123"
        let password = "myPassword"
        let hash1 = HashUtils.hashPassword(password, salt: salt)
        let hash2 = HashUtils.hashPassword(password, salt: salt)
        XCTAssertEqual(hash1, hash2)
    }
    
    func testHashPassword_DifferentSaltsProduceDifferentHashes() {
        let password = "myPassword"
        let hash1 = HashUtils.hashPassword(password, salt: "salt1")
        let hash2 = HashUtils.hashPassword(password, salt: "salt2")
        XCTAssertNotEqual(hash1, hash2)
    }
    
    func testHashPassword_DifferentPasswordsProduceDifferentHashes() {
        let salt = "sameSalt"
        let hash1 = HashUtils.hashPassword("password1", salt: salt)
        let hash2 = HashUtils.hashPassword("password2", salt: salt)
        XCTAssertNotEqual(hash1, hash2)
    }
    
    func testHashPassword_ReturnsBase64EncodedString() {
        let hash = HashUtils.hashPassword("test", salt: "salt")
        // Base64 string should only contain valid characters
        let base64Chars = CharacterSet(charactersIn: "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/=")
        XCTAssertTrue(hash.unicodeScalars.allSatisfy { base64Chars.contains($0) })
    }
}
