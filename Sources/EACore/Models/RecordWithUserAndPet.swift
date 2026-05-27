import Foundation

/// 带用户名和宠物名的记录视图模型
public struct RecordWithUserAndPet: Codable, Identifiable, Equatable {
    public var id: Int64 { record.id }
    public var record: RecordEntity
    public var userName: String?
    public var petName: String?
    public var petAvatarUri: String?

    public init(
        record: RecordEntity,
        userName: String? = nil,
        petName: String? = nil,
        petAvatarUri: String? = nil
    ) {
        self.record = record
        self.userName = userName
        self.petName = petName
        self.petAvatarUri = petAvatarUri
    }
}
