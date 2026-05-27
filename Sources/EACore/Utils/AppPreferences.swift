import Foundation

/// 应用偏好设置 - 对应 Android 的 DataStore
public final class AppPreferences: @unchecked Sendable {
    private let defaults: UserDefaults
    
    private enum Keys {
        static let loggedIn = "logged_in"
        static let lastUsername = "last_username"
        static let lastDevice = "last_device"
    }
    
    public init(defaults: UserDefaults = .standard) {
        self.defaults = defaults
    }
    
    // MARK: - Login State
    public var isLoggedIn: Bool {
        get { defaults.bool(forKey: Keys.loggedIn) }
        set { defaults.set(newValue, forKey: Keys.loggedIn) }
    }
    
    public var lastUsername: String? {
        get { defaults.string(forKey: Keys.lastUsername) }
        set { defaults.set(newValue, forKey: Keys.lastUsername) }
    }
    
    public func setLogin(_ username: String) {
        isLoggedIn = true
        lastUsername = username
    }
    
    public func clearLogin() {
        isLoggedIn = false
        lastUsername = nil
    }
    
    // MARK: - Device
    public var lastDevice: String? {
        get { defaults.string(forKey: Keys.lastDevice) }
        set { defaults.set(newValue, forKey: Keys.lastDevice) }
    }
    
    public func setLastDevice(_ name: String) {
        lastDevice = name.isEmpty ? nil : name
    }
}
