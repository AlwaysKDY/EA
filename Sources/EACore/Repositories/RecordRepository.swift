import Foundation

/// 记录仓库
public final class RecordRepository: @unchecked Sendable {
    private let recordDao: RecordDAO
    private let dataPointDao: DataPointDAO
    
    public init(database: AppDatabaseProtocol) {
        self.recordDao = database.recordDao
        self.dataPointDao = database.dataPointDao
    }
    
    /// 获取数据点
    public func getDataPoints(recordId: Int64) async -> [DataPointEntity] {
        return await dataPointDao.getByRecordId(recordId)
    }
    
    /// 仅插入记录
    public func insertOnlyRecord(_ record: RecordEntity) async -> Int64 {
        return (try? await recordDao.insert(record)) ?? -1
    }
    
    /// 仅插入数据点
    public func insertOnlyPoints(_ points: [DataPointEntity]) async {
        try? await dataPointDao.insertAll(points)
    }
    
    /// 用户视角（显示 pet 名）
    public func getUserRecordsWithPet(userId: Int) async -> [RecordWithUserAndPet] {
        return await recordDao.getUserRecordsWithPet(userId: userId)
    }
    
    /// 医生视角（查看所有问诊记录）
    public func getConsultedRecordsWithUserAndPet() async -> [RecordWithUserAndPet] {
        return await recordDao.getConsultedRecordsWithUserAndPet()
    }
    
    /// 更新问诊状态
    public func updateConsultStatus(recordId: Int64, status: Bool) async {
        try? await recordDao.updateConsultStatus(recordId: recordId, status: status)
    }
}
