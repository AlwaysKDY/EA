import Foundation

/// 数据库协议定义 - 定义所有数据访问操作
/// iOS 实现使用 Core Data，测试使用内存实现

// MARK: - User DAO
public protocol UserDAO {
    func insert(_ user: User) async throws
    func getUserByUsername(_ username: String) async -> User?
    func update(_ user: User) async throws
    func updateAvatar(userId: Int, uri: String) async throws
}

// MARK: - Record DAO
public protocol RecordDAO {
    func insert(_ record: RecordEntity) async throws -> Int64
    func deleteById(_ recordId: Int64) async throws
    func update(_ record: RecordEntity) async throws
    func getAll() async -> [RecordEntity]
    func getById(_ recordId: Int64) async -> RecordEntity?
    func getUserRecordsWithPet(userId: Int) async -> [RecordWithUserAndPet]
    func getConsultedRecordsWithUserAndPet() async -> [RecordWithUserAndPet]
    func updateConsultStatus(recordId: Int64, status: Bool) async throws
}

// MARK: - DataPoint DAO
public protocol DataPointDAO {
    func insert(_ dataPoint: DataPointEntity) async throws
    func insertAll(_ dataPoints: [DataPointEntity]) async throws
    func getByRecordId(_ recordId: Int64) async -> [DataPointEntity]
    func deleteByRecordId(_ recordId: Int64) async throws
}

// MARK: - Pet DAO
public protocol PetDAO {
    func insertPet(_ pet: Pet) async throws -> Int
    func updatePet(_ pet: Pet) async throws
    func deletePet(_ pet: Pet) async throws
    func getPetsByOwner(_ ownerId: Int) async -> [Pet]
    func getPetById(_ petId: Int) async -> Pet?
    func updateAvatar(petId: Int, uri: String) async throws
}

// MARK: - PetPhoto DAO
public protocol PetPhotoDAO {
    func insert(_ photo: PetPhoto) async throws -> Int64
    func update(_ photo: PetPhoto) async throws
    func delete(_ photo: PetPhoto) async throws
    func getPhotosByCategory(petId: Int, category: String) async -> [PetPhoto]
    func getAllPhotos(petId: Int) async -> [PetPhoto]
    func updateCategory(ids: [Int64], newCategory: String) async throws
}

// MARK: - ConsultComment DAO
public protocol ConsultCommentDAO {
    func insertComment(_ comment: ConsultComment) async throws -> Int
    func getCommentsByRecord(_ recordId: Int64) async -> [ConsultComment]
    func getCommentsByDoctor(_ doctorId: Int) async -> [ConsultComment]
}

// MARK: - Doctor DAO
public protocol DoctorDAO {
    func insertAll(_ doctors: [Doctor]) async throws
    func getAllDoctors() async -> [Doctor]
    func getDoctorById(_ id: Int) async -> Doctor?
    func getCount() async -> Int
}

// MARK: - AppDatabase Protocol
public protocol AppDatabaseProtocol {
    var userDao: UserDAO { get }
    var recordDao: RecordDAO { get }
    var dataPointDao: DataPointDAO { get }
    var petDao: PetDAO { get }
    var petPhotoDao: PetPhotoDAO { get }
    var consultCommentDao: ConsultCommentDAO { get }
    var doctorDao: DoctorDAO { get }
}
