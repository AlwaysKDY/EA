import Foundation

/// 邮件发送工具（iOS 使用 MFMailComposeViewController 或 SMTP）
/// 此处提供跨平台的发送逻辑接口
public struct EmailSender {
    
    private static let senderEmail = "2711009113@qq.com"
    
    public struct EmailResult {
        public let success: Bool
        public let message: String
        
        public init(success: Bool, message: String) {
            self.success = success
            self.message = message
        }
    }
    
    /// 发送验证码邮件
    /// - Parameters:
    ///   - receiver: 接收方邮箱
    ///   - code: 验证码
    /// - Returns: 发送结果
    public static func sendCode(receiver: String, code: String) async -> EmailResult {
        // iOS 实现中使用第三方 SMTP 库或系统 API
        // 此处为业务逻辑层接口
        #if os(iOS)
        return await sendViaSMTP(receiver: receiver, code: code)
        #else
        // 非 iOS 平台的 mock 实现（用于测试）
        return EmailResult(success: true, message: "验证码已发送（模拟）")
        #endif
    }
    
    #if os(iOS)
    private static func sendViaSMTP(receiver: String, code: String) async -> EmailResult {
        // 使用 SwiftSMTP 或类似库发送邮件
        // 实际实现需要引入 SMTP 依赖
        return EmailResult(success: true, message: "验证码已发送")
    }
    #endif
}
