#if canImport(SwiftUI)
import SwiftUI
import Combine

/// 个人中心 ViewModel
@MainActor
public final class PersonalViewModel: ObservableObject {
    
    public enum LoginState: Equatable {
        case loggedOut
        case success(String)
        case failure(String)
    }
    
    @Published public var loginState: LoginState = .loggedOut
    @Published public var loggedInUser: String? = nil
    @Published public var currentUser: User? = nil
    @Published public var sentCode: String = ""
    @Published public var emailInput: String = ""
    @Published public var isSendingCode: Bool = false
    @Published public var canResend: Bool = true
    @Published public var resendCooldown: Int = 0
    
    private let repo: UserRepository
    private let prefs: AppPreferences
    private var permanentUser: User
    
    public init(database: AppDatabaseProtocol, prefs: AppPreferences = AppPreferences()) {
        self.repo = UserRepository(database: database)
        self.prefs = prefs
        self.permanentUser = User(
            id: -999, username: "111", password: "", salt: "", email: "admin@ea.com", role: "user"
        )
        
        Task { await restoreSession(database: database) }
    }
    
    private func restoreSession(database: AppDatabaseProtocol) async {
        // 确保永久账号 111 在 DB 中存在
        var dbUser111 = await repo.findUser(username: "111")
        if dbUser111 == nil {
            let user = User(username: "111", password: "__bypass__", salt: "", email: "admin@ea.com", role: "user")
            try? await database.userDao.insert(user)
            dbUser111 = await repo.findUser(username: "111")
        }
        if let u = dbUser111 { permanentUser = u }
        
        // 检查持久化登录
        if prefs.isLoggedIn, let name = prefs.lastUsername {
            if name == "111" {
                loggedInUser = "111"
                currentUser = permanentUser
                loginState = .success("自动登录")
                return
            }
            if let user = await repo.findUser(username: name) {
                loggedInUser = name
                currentUser = user
                loginState = .success("自动登录")
                emailInput = user.email
            }
        }
    }
    
    public func sendCodeToEmail() async {
        guard canResend else { return }
        
        let code = String(format: "%06d", Int.random(in: 100000...999999))
        sentCode = code
        isSendingCode = true
        canResend = false
        
        let result = await EmailSender.sendCode(receiver: emailInput, code: code)
        isSendingCode = false
        
        if result.success {
            loginState = .success("验证码已发送")
            startResendCooldown()
        } else {
            loginState = .failure("发送验证码失败，请检查网络或邮箱")
            canResend = true
        }
    }
    
    private func startResendCooldown() {
        canResend = false
        Task {
            for i in stride(from: 30, through: 1, by: -1) {
                resendCooldown = i
                try? await Task.sleep(nanoseconds: 1_000_000_000)
            }
            canResend = true
            resendCooldown = 0
        }
    }
    
    public func registerWithCode(username: String, password: String, inputCode: String, role: String) async {
        guard inputCode == sentCode else {
            loginState = .failure("验证码错误")
            return
        }
        let success = await repo.register(username: username, rawPassword: password, email: emailInput, role: role)
        loginState = success ? .success("注册成功") : .failure("用户名已存在")
    }
    
    public func login(username: String, password: String) async {
        // 永久账号 111/111
        if username == "111" && password == "111" {
            prefs.setLogin("111")
            loggedInUser = "111"
            currentUser = permanentUser
            loginState = .success("登录成功")
            return
        }
        
        let result = await repo.login(username: username, password: password)
        switch result {
        case .success:
            if let user = await repo.findUser(username: username) {
                prefs.setLogin(username)
                loggedInUser = username
                currentUser = user
                loginState = .success("登录成功")
                emailInput = user.email
            } else {
                loginState = .failure("找不到用户信息")
            }
        case .userNotFound:
            loginState = .failure("用户不存在")
        case .wrongPassword:
            loginState = .failure("密码错误")
        }
    }
    
    public func logout() {
        prefs.clearLogin()
        loggedInUser = nil
        currentUser = nil
        loginState = .loggedOut
    }
    
    public func resetPasswordWithCode(username: String, email: String, newPassword: String, inputCode: String) async {
        guard let user = await repo.findUser(username: username) else {
            loginState = .failure("用户不存在")
            return
        }
        guard user.email == email else {
            loginState = .failure("邮箱与用户名不匹配")
            return
        }
        guard inputCode == sentCode else {
            loginState = .failure("验证码错误")
            return
        }
        let success = await repo.resetPassword(username: username, newPassword: newPassword)
        loginState = success ? .success("密码重置成功") : .failure("密码重置失败")
    }
}
#endif
