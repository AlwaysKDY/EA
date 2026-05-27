import XCTest
@testable import EACore

final class InMemoryDatabaseTests: XCTestCase {
    
    var database: InMemoryDatabase!
    
    override func setUp() {
        super.setUp()
        database = InMemoryDatabase()
    }
    
    // MARK: - PetPhoto DAO Tests
    func testPetPhotoDAO_InsertAndRetrieve() async throws {
        let photo = PetPhoto(petId: 1, uri: "/photo1.jpg", category: "daily")
        let id = try await database.petPhotoDao.insert(photo)
        XCTAssertGreaterThan(id, 0)
        
        let photos = await database.petPhotoDao.getAllPhotos(petId: 1)
        XCTAssertEqual(photos.count, 1)
        XCTAssertEqual(photos[0].uri, "/photo1.jpg")
    }
    
    func testPetPhotoDAO_FilterByCategory() async throws {
        _ = try await database.petPhotoDao.insert(PetPhoto(petId: 1, uri: "/d1.jpg", category: "daily"))
        _ = try await database.petPhotoDao.insert(PetPhoto(petId: 1, uri: "/m1.jpg", category: "medical"))
        _ = try await database.petPhotoDao.insert(PetPhoto(petId: 1, uri: "/d2.jpg", category: "daily"))
        
        let dailyPhotos = await database.petPhotoDao.getPhotosByCategory(petId: 1, category: "daily")
        XCTAssertEqual(dailyPhotos.count, 2)
        
        let medicalPhotos = await database.petPhotoDao.getPhotosByCategory(petId: 1, category: "medical")
        XCTAssertEqual(medicalPhotos.count, 1)
    }
    
    func testPetPhotoDAO_UpdateCategory() async throws {
        let id1 = try await database.petPhotoDao.insert(PetPhoto(petId: 1, uri: "/p1.jpg", category: "daily"))
        let id2 = try await database.petPhotoDao.insert(PetPhoto(petId: 1, uri: "/p2.jpg", category: "daily"))
        
        try await database.petPhotoDao.updateCategory(ids: [id1, id2], newCategory: "medical")
        
        let daily = await database.petPhotoDao.getPhotosByCategory(petId: 1, category: "daily")
        XCTAssertEqual(daily.count, 0)
        
        let medical = await database.petPhotoDao.getPhotosByCategory(petId: 1, category: "medical")
        XCTAssertEqual(medical.count, 2)
    }
    
    func testPetPhotoDAO_Delete() async throws {
        _ = try await database.petPhotoDao.insert(PetPhoto(petId: 1, uri: "/p1.jpg", category: "daily"))
        
        var photos = await database.petPhotoDao.getAllPhotos(petId: 1)
        XCTAssertEqual(photos.count, 1)
        
        try await database.petPhotoDao.delete(photos[0])
        
        photos = await database.petPhotoDao.getAllPhotos(petId: 1)
        XCTAssertEqual(photos.count, 0)
    }
    
    // MARK: - ConsultComment DAO Tests
    func testConsultCommentDAO_InsertAndRetrieve() async throws {
        let comment = ConsultComment(recordId: 1, doctorId: 2, content: "建议复查")
        let id = try await database.consultCommentDao.insertComment(comment)
        XCTAssertGreaterThan(id, 0)
        
        let comments = await database.consultCommentDao.getCommentsByRecord(1)
        XCTAssertEqual(comments.count, 1)
        XCTAssertEqual(comments[0].content, "建议复查")
    }
    
    func testConsultCommentDAO_GetByDoctor() async throws {
        _ = try await database.consultCommentDao.insertComment(ConsultComment(recordId: 1, doctorId: 1, content: "A"))
        _ = try await database.consultCommentDao.insertComment(ConsultComment(recordId: 2, doctorId: 1, content: "B"))
        _ = try await database.consultCommentDao.insertComment(ConsultComment(recordId: 3, doctorId: 2, content: "C"))
        
        let doc1Comments = await database.consultCommentDao.getCommentsByDoctor(1)
        XCTAssertEqual(doc1Comments.count, 2)
        
        let doc2Comments = await database.consultCommentDao.getCommentsByDoctor(2)
        XCTAssertEqual(doc2Comments.count, 1)
    }
    
    // MARK: - Doctor DAO Tests
    func testDoctorDAO_InsertAllAndRetrieve() async throws {
        let doctors = [
            Doctor(name: "张医生", gender: "女", avatarResIndex: 0, phone: "123", hospital: "H1", specialty: "内科", workTime: "全周", recentPatients: 50, experience: 10, rating: 4.5, introduction: "好医生"),
            Doctor(name: "李医生", gender: "男", avatarResIndex: 1, phone: "456", hospital: "H2", specialty: "外科", workTime: "周一至周五", recentPatients: 30, experience: 5, rating: 4.0, introduction: "专业")
        ]
        
        try await database.doctorDao.insertAll(doctors)
        
        let count = await database.doctorDao.getCount()
        XCTAssertEqual(count, 2)
        
        let all = await database.doctorDao.getAllDoctors()
        XCTAssertEqual(all.count, 2)
        // Should be sorted by recentPatients DESC
        XCTAssertEqual(all[0].name, "张医生")
    }
    
    func testDoctorDAO_GetById() async throws {
        try await database.doctorDao.insertAll([
            Doctor(name: "张医生", gender: "女", avatarResIndex: 0, phone: "123", hospital: "H1", specialty: "内科", workTime: "全周", recentPatients: 50, experience: 10, rating: 4.5, introduction: "好")
        ])
        
        let all = await database.doctorDao.getAllDoctors()
        let doctor = await database.doctorDao.getDoctorById(all[0].id)
        XCTAssertNotNil(doctor)
        XCTAssertEqual(doctor?.name, "张医生")
    }
    
    // MARK: - User DAO cascade-like behavior
    func testPetDeleteRemovesPhotos() async throws {
        let petId = try await database.petDao.insertPet(Pet(ownerId: 1, name: "旺财", age: 3, gender: "公"))
        _ = try await database.petPhotoDao.insert(PetPhoto(petId: petId, uri: "/photo.jpg", category: "daily"))
        
        let pet = await database.petDao.getPetById(petId)
        XCTAssertNotNil(pet)
        
        try await database.petDao.deletePet(pet!)
        
        // Photos should also be removed (cascade)
        let photos = await database.petPhotoDao.getAllPhotos(petId: petId)
        XCTAssertEqual(photos.count, 0)
    }
}
