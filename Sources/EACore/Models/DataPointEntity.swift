import Foundation

/// 数据点模型 - 记录电解质检测数据
public struct DataPointEntity: Codable, Identifiable, Equatable {
    public var id: Int64
    public var recordId: Int64
    public var timestamp: Double
    public var na: Float              // 钠离子
    public var k: Float               // 钾离子
    public var ca: Float              // 钙离子
    public var ph: Float              // pH值

    public init(
        id: Int64 = 0,
        recordId: Int64,
        timestamp: Double = Date().timeIntervalSince1970 * 1000,
        na: Float,
        k: Float,
        ca: Float,
        ph: Float
    ) {
        self.id = id
        self.recordId = recordId
        self.timestamp = timestamp
        self.na = na
        self.k = k
        self.ca = ca
        self.ph = ph
    }
}
