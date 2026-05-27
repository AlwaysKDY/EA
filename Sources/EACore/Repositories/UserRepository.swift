import Foundation

/// 用户仓库
public final class UserRepository: @unchecked Sendable {
    private let userDao: UserDAO
    
    public init(database: AppDatabaseProtocol) {
        self.userDao = database.userDao
    }
    
    public enum LoginResult {
        case success
        case userNotFound
        case wrongPassword
    }
    
    /// 注册新用户
    public func register(username: String, rawPassword: String, email: String, role: String) async -> Bool {
        let existing = await userDao.getUserByUsername(username)
        guard existing == nil else { return false }
        
        let salt = HashUtils.generateSalt()
        let encrypted = HashUtils.hashPassword(rawPassword, salt: salt)
        let user = User(username: username, password: encrypted, salt: salt, email: email, role: role)
        
        do {
            try await userDao.insert(user)
            return true
        } catch {
            return false
        }
    }
    
    /// 用户登录
    public func login(username: String, password: String) async -> LoginResult {
        guard let user = await userDao.getUserByUsername(username) else {
            return .userNotFound
        }
        let hash = HashUtils.hashPassword(password, salt: user.salt)
        return user.password == hash ? .success : .wrongPassword
    }
    
    /// 重置密码
    public func resetPassword(username: String, newPassword: String) async -> Bool {
        guard var user = await userDao.getUserByUsername(username) else { return false }
        let salt = HashUtils.generateSalt()
        let hash = HashUtils.hashPassword(newPassword, salt: salt)
        user.password = hash
        user.salt = salt
        do {
            try await userDao.update(user)
            return true
        } catch {
            return false
        }
    }
    
    /// 查找用户
    public func findUser(username: String) async -> User? {
        return await userDao.getUserByUsername(username)
    }
}
