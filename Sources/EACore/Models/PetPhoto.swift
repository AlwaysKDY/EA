import Foundation

/// 宠物照片模型
public struct PetPhoto: Codable, Identifiable, Equatable {
    public var id: Int64
    public var petId: Int
    public var uri: String
    public var category: String       // "daily" 或 "medical"
    public var timestamp: Double
    public var description: String?

    public init(
        id: Int64 = 0,
        petId: Int,
        uri: String,
        category: String,
        timestamp: Double = Date().timeIntervalSince1970 * 1000,
        description: String? = nil
    ) {
        self.id = id
        self.petId = petId
        self.uri = uri
        self.category = category
        self.timestamp = timestamp
        self.description = description
    }
}
