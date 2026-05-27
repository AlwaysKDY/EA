import Foundation

/// 问诊评论模型
public struct ConsultComment: Codable, Identifiable, Equatable {
    public var id: Int
    public var recordId: Int64
    public var doctorId: Int
    public var content: String
    public var timestamp: Double

    public init(
        id: Int = 0,
        recordId: Int64,
        doctorId: Int,
        content: String,
        timestamp: Double = Date().timeIntervalSince1970 * 1000
    ) {
        self.id = id
        self.recordId = recordId
        self.doctorId = doctorId
        self.content = content
        self.timestamp = timestamp
    }
}
