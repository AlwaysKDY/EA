import XCTest
@testable import EACore

final class RecordRepositoryTests: XCTestCase {
    
    var database: InMemoryDatabase!
    var repo: RecordRepository!
    
    override func setUp() {
        super.setUp()
        database = InMemoryDatabase()
        repo = RecordRepository(database: database)
    }
    
    func testInsertRecord_ReturnsValidId() async {
        let record = RecordEntity(userId: 1, deviceName: "Test-Device", mode: "定时", duration: 3600, interval: 60)
        let id = await repo.insertOnlyRecord(record)
        XCTAssertGreaterThan(id, 0)
    }
    
    func testInsertPoints_AndRetrieve() async {
        let recordId: Int64 = await repo.insertOnlyRecord(
            RecordEntity(userId: 1, deviceName: "Dev", mode: "连续", duration: 1800)
        )
        
        let points = [
            DataPointEntity(recordId: recordId, timestamp: 1000, na: 135, k: 3.5, ca: 2.1, ph: 7.2),
            DataPointEntity(recordId: recordId, timestamp: 2000, na: 136, k: 3.6, ca: 2.2, ph: 7.3),
            DataPointEntity(recordId: recordId, timestamp: 3000, na: 137, k: 3.7, ca: 2.3, ph: 7.4)
        ]
        await repo.insertOnlyPoints(points)
        
        let retrieved = await repo.getDataPoints(recordId: recordId)
        XCTAssertEqual(retrieved.count, 3)
        XCTAssertEqual(retrieved[0].timestamp, 1000)
        XCTAssertEqual(retrieved[2].timestamp, 3000)
    }
    
    func testGetUserRecordsWithPet_FiltersByUserId() async {
        // Insert user
        try? await database.userDao.insert(User(username: "u1", password: "p", salt: "s", email: "e@e.com"))
        try? await database.userDao.insert(User(username: "u2", password: "p", salt: "s", email: "e2@e.com"))
        
        _ = await repo.insertOnlyRecord(RecordEntity(userId: 1, deviceName: "D1", mode: "定时", duration: 100))
        _ = await repo.insertOnlyRecord(RecordEntity(userId: 2, deviceName: "D2", mode: "连续", duration: 200))
        _ = await repo.insertOnlyRecord(RecordEntity(userId: 1, deviceName: "D3", mode: "定时", duration: 300))
        
        let user1Records = await repo.getUserRecordsWithPet(userId: 1)
        XCTAssertEqual(user1Records.count, 2)
        
        let user2Records = await repo.getUserRecordsWithPet(userId: 2)
        XCTAssertEqual(user2Records.count, 1)
    }
    
    func testUpdateConsultStatus() async {
        let recordId = await repo.insertOnlyRecord(
            RecordEntity(userId: 1, deviceName: "Dev", mode: "定时", duration: 100)
        )
        
        // Initially not consulted
        let records = await repo.getUserRecordsWithPet(userId: 1)
        XCTAssertFalse(records[0].record.isConsulted)
        
        // Update to consulted
        await repo.updateConsultStatus(recordId: recordId, status: true)
        
        let consulted = await repo.getConsultedRecordsWithUserAndPet()
        XCTAssertEqual(consulted.count, 1)
        XCTAssertTrue(consulted[0].record.isConsulted)
    }
    
    func testGetDataPoints_EmptyForNonExistentRecord() async {
        let points = await repo.getDataPoints(recordId: 9999)
        XCTAssertTrue(points.isEmpty)
    }
}
