import Foundation

/// 内存数据库实现 - 用于测试和跨平台
public final class InMemoryDatabase: AppDatabaseProtocol, @unchecked Sendable {
    public let userDao: UserDAO
    public let recordDao: RecordDAO
    public let dataPointDao: DataPointDAO
    public let petDao: PetDAO
    public let petPhotoDao: PetPhotoDAO
    public let consultCommentDao: ConsultCommentDAO
    public let doctorDao: DoctorDAO
    
    private let store = InMemoryStore()
    
    public init() {
        self.userDao = InMemoryUserDAO(store: store)
        self.recordDao = InMemoryRecordDAO(store: store)
        self.dataPointDao = InMemoryDataPointDAO(store: store)
        self.petDao = InMemoryPetDAO(store: store)
        self.petPhotoDao = InMemoryPetPhotoDAO(store: store)
        self.consultCommentDao = InMemoryConsultCommentDAO(store: store)
        self.doctorDao = InMemoryDoctorDAO(store: store)
    }
}

// MARK: - In-Memory Store
final class InMemoryStore: @unchecked Sendable {
    var users: [User] = []
    var records: [RecordEntity] = []
    var dataPoints: [DataPointEntity] = []
    var pets: [Pet] = []
    var petPhotos: [PetPhoto] = []
    var consultComments: [ConsultComment] = []
    var doctors: [Doctor] = []
    
    private var nextUserId = 1
    private var nextRecordId: Int64 = 1
    private var nextDataPointId: Int64 = 1
    private var nextPetId = 1
    private var nextPetPhotoId: Int64 = 1
    private var nextCommentId = 1
    private var nextDoctorId = 1
    
    func generateUserId() -> Int { defer { nextUserId += 1 }; return nextUserId }
    func generateRecordId() -> Int64 { defer { nextRecordId += 1 }; return nextRecordId }
    func generateDataPointId() -> Int64 { defer { nextDataPointId += 1 }; return nextDataPointId }
    func generatePetId() -> Int { defer { nextPetId += 1 }; return nextPetId }
    func generatePetPhotoId() -> Int64 { defer { nextPetPhotoId += 1 }; return nextPetPhotoId }
    func generateCommentId() -> Int { defer { nextCommentId += 1 }; return nextCommentId }
    func generateDoctorId() -> Int { defer { nextDoctorId += 1 }; return nextDoctorId }
}

// MARK: - InMemoryUserDAO
final class InMemoryUserDAO: UserDAO, @unchecked Sendable {
    private let store: InMemoryStore
    
    init(store: InMemoryStore) { self.store = store }
    
    func insert(_ user: User) async throws {
        guard store.users.first(where: { $0.username == user.username }) == nil else {
            throw DatabaseError.duplicateEntry
        }
        var newUser = user
        newUser.id = store.generateUserId()
        store.users.append(newUser)
    }
    
    func getUserByUsername(_ username: String) async -> User? {
        store.users.first { $0.username == username }
    }
    
    func update(_ user: User) async throws {
        guard let index = store.users.firstIndex(where: { $0.id == user.id }) else {
            throw DatabaseError.notFound
        }
        store.users[index] = user
    }
    
    func updateAvatar(userId: Int, uri: String) async throws {
        guard let index = store.users.firstIndex(where: { $0.id == userId }) else {
            throw DatabaseError.notFound
        }
        store.users[index].avatarUri = uri
    }
}

// MARK: - InMemoryRecordDAO
final class InMemoryRecordDAO: RecordDAO, @unchecked Sendable {
    private let store: InMemoryStore
    
    init(store: InMemoryStore) { self.store = store }
    
    func insert(_ record: RecordEntity) async throws -> Int64 {
        var newRecord = record
        newRecord.id = store.generateRecordId()
        store.records.append(newRecord)
        return newRecord.id
    }
    
    func deleteById(_ recordId: Int64) async throws {
        store.records.removeAll { $0.id == recordId }
    }
    
    func update(_ record: RecordEntity) async throws {
        guard let index = store.records.firstIndex(where: { $0.id == record.id }) else {
            throw DatabaseError.notFound
        }
        store.records[index] = record
    }
    
    func getAll() async -> [RecordEntity] { store.records }
    
    func getById(_ recordId: Int64) async -> RecordEntity? {
        store.records.first { $0.id == recordId }
    }
    
    func getUserRecordsWithPet(userId: Int) async -> [RecordWithUserAndPet] {
        store.records
            .filter { $0.userId == userId }
            .map { record in
                let user = store.users.first { $0.id == record.userId }
                let pet = record.petId.flatMap { petId in store.pets.first { $0.id == petId } }
                return RecordWithUserAndPet(
                    record: record,
                    userName: user?.username,
                    petName: pet?.name,
                    petAvatarUri: pet?.avatarUri
                )
            }
    }
    
    func getConsultedRecordsWithUserAndPet() async -> [RecordWithUserAndPet] {
        store.records
            .filter { $0.isConsulted }
            .map { record in
                let user = store.users.first { $0.id == record.userId }
                let pet = record.petId.flatMap { petId in store.pets.first { $0.id == petId } }
                return RecordWithUserAndPet(
                    record: record,
                    userName: user?.username,
                    petName: pet?.name,
                    petAvatarUri: pet?.avatarUri
                )
            }
    }
    
    func updateConsultStatus(recordId: Int64, status: Bool) async throws {
        guard let index = store.records.firstIndex(where: { $0.id == recordId }) else {
            throw DatabaseError.notFound
        }
        store.records[index].isConsulted = status
    }
}

// MARK: - InMemoryDataPointDAO
final class InMemoryDataPointDAO: DataPointDAO, @unchecked Sendable {
    private let store: InMemoryStore
    
    init(store: InMemoryStore) { self.store = store }
    
    func insert(_ dataPoint: DataPointEntity) async throws {
        var newPoint = dataPoint
        newPoint.id = store.generateDataPointId()
        store.dataPoints.append(newPoint)
    }
    
    func insertAll(_ dataPoints: [DataPointEntity]) async throws {
        for var point in dataPoints {
            point.id = store.generateDataPointId()
            store.dataPoints.append(point)
        }
    }
    
    func getByRecordId(_ recordId: Int64) async -> [DataPointEntity] {
        store.dataPoints
            .filter { $0.recordId == recordId }
            .sorted { $0.timestamp < $1.timestamp }
    }
    
    func deleteByRecordId(_ recordId: Int64) async throws {
        store.dataPoints.removeAll { $0.recordId == recordId }
    }
}

// MARK: - InMemoryPetDAO
final class InMemoryPetDAO: PetDAO, @unchecked Sendable {
    private let store: InMemoryStore
    
    init(store: InMemoryStore) { self.store = store }
    
    func insertPet(_ pet: Pet) async throws -> Int {
        var newPet = pet
        newPet.id = store.generatePetId()
        store.pets.append(newPet)
        return newPet.id
    }
    
    func updatePet(_ pet: Pet) async throws {
        guard let index = store.pets.firstIndex(where: { $0.id == pet.id }) else {
            throw DatabaseError.notFound
        }
        store.pets[index] = pet
    }
    
    func deletePet(_ pet: Pet) async throws {
        store.pets.removeAll { $0.id == pet.id }
        store.petPhotos.removeAll { $0.petId == pet.id }
    }
    
    func getPetsByOwner(_ ownerId: Int) async -> [Pet] {
        store.pets.filter { $0.ownerId == ownerId }
    }
    
    func getPetById(_ petId: Int) async -> Pet? {
        store.pets.first { $0.id == petId }
    }
    
    func updateAvatar(petId: Int, uri: String) async throws {
        guard let index = store.pets.firstIndex(where: { $0.id == petId }) else {
            throw DatabaseError.notFound
        }
        store.pets[index].avatarUri = uri
    }
}

// MARK: - InMemoryPetPhotoDAO
final class InMemoryPetPhotoDAO: PetPhotoDAO, @unchecked Sendable {
    private let store: InMemoryStore
    
    init(store: InMemoryStore) { self.store = store }
    
    func insert(_ photo: PetPhoto) async throws -> Int64 {
        var newPhoto = photo
        newPhoto.id = store.generatePetPhotoId()
        store.petPhotos.append(newPhoto)
        return newPhoto.id
    }
    
    func update(_ photo: PetPhoto) async throws {
        guard let index = store.petPhotos.firstIndex(where: { $0.id == photo.id }) else {
            throw DatabaseError.notFound
        }
        store.petPhotos[index] = photo
    }
    
    func delete(_ photo: PetPhoto) async throws {
        store.petPhotos.removeAll { $0.id == photo.id }
    }
    
    func getPhotosByCategory(petId: Int, category: String) async -> [PetPhoto] {
        store.petPhotos
            .filter { $0.petId == petId && $0.category == category }
            .sorted { $0.timestamp > $1.timestamp }
    }
    
    func getAllPhotos(petId: Int) async -> [PetPhoto] {
        store.petPhotos
            .filter { $0.petId == petId }
            .sorted { $0.timestamp > $1.timestamp }
    }
    
    func updateCategory(ids: [Int64], newCategory: String) async throws {
        for id in ids {
            if let index = store.petPhotos.firstIndex(where: { $0.id == id }) {
                store.petPhotos[index].category = newCategory
            }
        }
    }
}

// MARK: - InMemoryConsultCommentDAO
final class InMemoryConsultCommentDAO: ConsultCommentDAO, @unchecked Sendable {
    private let store: InMemoryStore
    
    init(store: InMemoryStore) { self.store = store }
    
    func insertComment(_ comment: ConsultComment) async throws -> Int {
        var newComment = comment
        newComment.id = store.generateCommentId()
        store.consultComments.append(newComment)
        return newComment.id
    }
    
    func getCommentsByRecord(_ recordId: Int64) async -> [ConsultComment] {
        store.consultComments
            .filter { $0.recordId == recordId }
            .sorted { $0.timestamp < $1.timestamp }
    }
    
    func getCommentsByDoctor(_ doctorId: Int) async -> [ConsultComment] {
        store.consultComments
            .filter { $0.doctorId == doctorId }
            .sorted { $0.timestamp > $1.timestamp }
    }
}

// MARK: - InMemoryDoctorDAO
final class InMemoryDoctorDAO: DoctorDAO, @unchecked Sendable {
    private let store: InMemoryStore
    
    init(store: InMemoryStore) { self.store = store }
    
    func insertAll(_ doctors: [Doctor]) async throws {
        for var doctor in doctors {
            doctor.id = store.generateDoctorId()
            store.doctors.append(doctor)
        }
    }
    
    func getAllDoctors() async -> [Doctor] {
        store.doctors.sorted { $0.recentPatients > $1.recentPatients }
    }
    
    func getDoctorById(_ id: Int) async -> Doctor? {
        store.doctors.first { $0.id == id }
    }
    
    func getCount() async -> Int {
        store.doctors.count
    }
}

// MARK: - Database Errors
public enum DatabaseError: Error {
    case duplicateEntry
    case notFound
    case invalidData
}
