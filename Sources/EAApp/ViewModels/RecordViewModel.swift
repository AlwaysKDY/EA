#if canImport(SwiftUI)
import SwiftUI
import Combine

/// 记录管理 ViewModel
@MainActor
public final class RecordViewModel: ObservableObject {
    
    @Published public var recordList: [RecordWithUserAndPet] = []
    @Published public var currentPoints: [DataPointEntity] = []
    @Published public var diagnosis: String? = nil
    @Published public var comments: [ConsultComment] = []
    
    public var currentUserId: Int = -1
    public var currentUserRole: String = "user"
    
    private let repository: RecordRepository
    private let database: AppDatabaseProtocol
    private var sampleInserted = false
    
    public init(database: AppDatabaseProtocol) {
        self.repository = RecordRepository(database: database)
        self.database = database
    }
    
    public func loadConsultComments(recordId: Int64) async {
        comments = await database.consultCommentDao.getCommentsByRecord(recordId)
    }
    
    public func submitConsultComment(recordId: Int64, doctorId: Int, content: String) async {
        let comment = ConsultComment(recordId: recordId, doctorId: doctorId, content: content)
        _ = try? await database.consultCommentDao.insertComment(comment)
        await loadConsultComments(recordId: recordId)
    }
    
    public func loadRecords() async {
        if !sampleInserted && currentUserId != -1 {
            let existing = await repository.getUserRecordsWithPet(userId: currentUserId)
            if existing.isEmpty {
                await insertSampleRecords()
            }
            sampleInserted = true
        }
        
        switch currentUserRole {
        case "doctor":
            let own = await repository.getUserRecordsWithPet(userId: currentUserId)
            let consulted = await repository.getConsultedRecordsWithUserAndPet()
            let combined = own + consulted
            var seen = Set<Int64>()
            recordList = combined.filter { seen.insert($0.record.id).inserted }
        default:
            recordList = await repository.getUserRecordsWithPet(userId: currentUserId)
        }
    }
    
    private func insertSampleRecords() async {
        let now = Date().timeIntervalSince1970 * 1000
        let samples = [
            RecordEntity(
                userId: currentUserId, deviceName: "EA-Monitor-01",
                timestamp: now - 86400000 * 2, mode: "定时",
                duration: 21600, interval: 60,
                diagnosis: "✅ 检测正常，建议继续监测"
            ),
            RecordEntity(
                userId: currentUserId, deviceName: "EA-Monitor-01",
                timestamp: now - 86400000, mode: "连续",
                duration: 1800,
                diagnosis: "⚠️ 警告：pH 偏低，可能存在酸中毒风险"
            ),
            RecordEntity(
                userId: currentUserId, deviceName: "EA-Sensor-02",
                timestamp: now - 3600000 * 6, mode: "定时",
                duration: 43200, interval: 300,
                diagnosis: "✅ 检测正常，建议继续监测"
            )
        ]
        
        for record in samples {
            let recordId = await repository.insertOnlyRecord(record)
            let baseTime = record.timestamp
            let points = (1...5).map { i in
                DataPointEntity(
                    recordId: recordId,
                    timestamp: baseTime + Double(i) * 60000,
                    na: 135.0 + Float.random(in: 0..<10),
                    k: 3.5 + Float.random(in: 0..<1.5),
                    ca: 2.1 + Float.random(in: 0..<0.5),
                    ph: record.diagnosis?.contains("偏低") == true
                        ? 6.5 + Float.random(in: 0..<0.3)
                        : 7.2 + Float.random(in: 0..<0.4)
                )
            }
            await repository.insertOnlyPoints(points)
        }
    }
    
    public func toggleConsultStatus(recordId: Int64, newState: Bool) async {
        await repository.updateConsultStatus(recordId: recordId, status: newState)
        await loadRecords()
    }
    
    public func loadPointsForRecord(recordId: Int64) async {
        currentPoints = await repository.getDataPoints(recordId: recordId)
    }
    
    public func diagnoseRecord(recordId: Int64) async {
        let points = await repository.getDataPoints(recordId: recordId)
        if !points.isEmpty {
            let avgPh = points.map { Double($0.ph) }.reduce(0, +) / Double(points.count)
            if avgPh < 6.8 {
                diagnosis = "⚠️ 警告：pH 偏低，可能存在酸中毒风险"
            } else if avgPh > 7.8 {
                diagnosis = "⚠️ 警告：pH 偏高，可能存在碱中毒风险"
            } else {
                diagnosis = "✅ 检测正常，建议继续监测"
            }
        } else {
            diagnosis = "⚠️ 无数据可诊断"
        }
    }
}
#endif
