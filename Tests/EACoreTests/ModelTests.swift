import XCTest
@testable import EACore

final class ModelTests: XCTestCase {
    
    // MARK: - User Tests
    func testUserInit_DefaultValues() {
        let user = User(username: "test", password: "hash", salt: "salt", email: "t@t.com")
        XCTAssertEqual(user.id, 0)
        XCTAssertEqual(user.role, "user")
        XCTAssertNil(user.avatarUri)
        XCTAssertGreaterThan(user.createdAt, 0)
    }
    
    func testUserEquatable() {
        let user1 = User(id: 1, username: "a", password: "p", salt: "s", email: "e@e.com")
        let user2 = User(id: 1, username: "a", password: "p", salt: "s", email: "e@e.com")
        XCTAssertEqual(user1, user2)
    }
    
    // MARK: - Pet Tests
    func testPetInit() {
        let pet = Pet(ownerId: 1, name: "旺财", age: 3, gender: "公", history: "无")
        XCTAssertEqual(pet.ownerId, 1)
        XCTAssertEqual(pet.name, "旺财")
        XCTAssertEqual(pet.age, 3)
        XCTAssertEqual(pet.history, "无")
        XCTAssertNil(pet.avatarUri)
    }
    
    // MARK: - RecordEntity Tests
    func testRecordEntityInit() {
        let record = RecordEntity(userId: 1, deviceName: "EA-01", mode: "定时", duration: 3600, interval: 60)
        XCTAssertEqual(record.id, 0)
        XCTAssertEqual(record.mode, "定时")
        XCTAssertEqual(record.interval, 60)
        XCTAssertFalse(record.isConsulted)
        XCTAssertNil(record.diagnosis)
    }
    
    func testRecordEntity_ContinuousMode() {
        let record = RecordEntity(userId: 1, deviceName: "EA-02", mode: "连续", duration: 1800)
        XCTAssertEqual(record.mode, "连续")
        XCTAssertNil(record.interval)
    }
    
    // MARK: - DataPointEntity Tests
    func testDataPointEntity() {
        let point = DataPointEntity(recordId: 1, na: 135.5, k: 3.8, ca: 2.2, ph: 7.35)
        XCTAssertEqual(point.recordId, 1)
        XCTAssertEqual(point.na, 135.5, accuracy: 0.01)
        XCTAssertEqual(point.k, 3.8, accuracy: 0.01)
        XCTAssertEqual(point.ca, 2.2, accuracy: 0.01)
        XCTAssertEqual(point.ph, 7.35, accuracy: 0.01)
    }
    
    // MARK: - Doctor Tests
    func testDoctorInit() {
        let doctor = Doctor(
            name: "张医生", gender: "女", avatarResIndex: 0,
            phone: "13812345678", hospital: "宠物医院",
            specialty: "犬猫内科", workTime: "周一至周五",
            recentPatients: 50, experience: 10, rating: 4.5,
            introduction: "擅长内科"
        )
        XCTAssertEqual(doctor.name, "张医生")
        XCTAssertEqual(doctor.rating, 4.5)
        XCTAssertEqual(doctor.experience, 10)
    }
    
    // MARK: - ConsultComment Tests
    func testConsultComment() {
        let comment = ConsultComment(recordId: 1, doctorId: 2, content: "建议进一步检查")
        XCTAssertEqual(comment.recordId, 1)
        XCTAssertEqual(comment.doctorId, 2)
        XCTAssertEqual(comment.content, "建议进一步检查")
    }
    
    // MARK: - PetPhoto Tests
    func testPetPhoto() {
        let photo = PetPhoto(petId: 1, uri: "/path/photo.jpg", category: "daily", description: "散步")
        XCTAssertEqual(photo.petId, 1)
        XCTAssertEqual(photo.category, "daily")
        XCTAssertEqual(photo.description, "散步")
    }
    
    // MARK: - RecordWithUserAndPet Tests
    func testRecordWithUserAndPet() {
        let record = RecordEntity(id: 5, userId: 1, deviceName: "Dev", mode: "定时", duration: 100)
        let wrapped = RecordWithUserAndPet(record: record, userName: "user1", petName: "旺财")
        XCTAssertEqual(wrapped.id, 5)
        XCTAssertEqual(wrapped.userName, "user1")
        XCTAssertEqual(wrapped.petName, "旺财")
    }
}
