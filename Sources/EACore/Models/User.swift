import Foundation

/// 用户模型
public struct User: Codable, Identifiable, Equatable {
    public var id: Int
    public var username: String
    public var password: String       // 加密后的密码
    public var salt: String           // 加密用的盐
    public var email: String          // 注册邮箱
    public var createdAt: Double
    public var role: String           // "user" 或 "doctor"
    public var avatarUri: String?     // 用户头像URI

    public init(
        id: Int = 0,
        username: String,
        password: String,
        salt: String,
        email: String,
        createdAt: Double = Date().timeIntervalSince1970 * 1000,
        role: String = "user",
        avatarUri: String? = nil
    ) {
        self.id = id
        self.username = username
        self.password = password
        self.salt = salt
        self.email = email
        self.createdAt = createdAt
        self.role = role
        self.avatarUri = avatarUri
    }
}
