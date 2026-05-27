import Foundation

/// 宠物模型
public struct Pet: Codable, Identifiable, Equatable {
    public var id: Int
    public var ownerId: Int
    public var name: String
    public var age: Int
    public var gender: String
    public var history: String?
    public var note: String?
    public var avatarUri: String?     // 宠物头像URI

    public init(
        id: Int = 0,
        ownerId: Int,
        name: String,
        age: Int,
        gender: String,
        history: String? = nil,
        note: String? = nil,
        avatarUri: String? = nil
    ) {
        self.id = id
        self.ownerId = ownerId
        self.name = name
        self.age = age
        self.gender = gender
        self.history = history
        self.note = note
        self.avatarUri = avatarUri
    }
}
