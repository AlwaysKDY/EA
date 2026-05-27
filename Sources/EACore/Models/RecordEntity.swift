import Foundation

/// 检测记录模型
public struct RecordEntity: Codable, Identifiable, Equatable {
    public var id: Int64
    public var userId: Int
    public var deviceName: String
    public var timestamp: Double
    public var mode: String           // "定时"/"连续"
    public var duration: Int          // 检测时长（秒）
    public var interval: Int?         // 定时间隔，仅定时检测使用
    public var diagnosis: String?     // 可空，AI 诊断
    public var petId: Int?
    public var isConsulted: Bool

    public init(
        id: Int64 = 0,
        userId: Int,
        deviceName: String,
        timestamp: Double = Date().timeIntervalSince1970 * 1000,
        mode: String,
        duration: Int,
        interval: Int? = nil,
        diagnosis: String? = nil,
        petId: Int? = nil,
        isConsulted: Bool = false
    ) {
        self.id = id
        self.userId = userId
        self.deviceName = deviceName
        self.timestamp = timestamp
        self.mode = mode
        self.duration = duration
        self.interval = interval
        self.diagnosis = diagnosis
        self.petId = petId
        self.isConsulted = isConsulted
    }
}
