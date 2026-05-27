import Foundation

/// 宠物仓库
public final class PetRepository: @unchecked Sendable {
    private let petDao: PetDAO
    
    public init(database: AppDatabaseProtocol) {
        self.petDao = database.petDao
    }
    
    /// 获取指定主人的宠物列表
    public func getPetsByOwner(ownerId: Int) async -> [Pet] {
        return await petDao.getPetsByOwner(ownerId)
    }
    
    /// 添加宠物
    public func insertPet(_ pet: Pet) async -> Int {
        return (try? await petDao.insertPet(pet)) ?? 0
    }
    
    /// 更新宠物
    public func updatePet(_ pet: Pet) async {
        try? await petDao.updatePet(pet)
    }
    
    /// 删除宠物
    public func deletePet(_ pet: Pet) async {
        try? await petDao.deletePet(pet)
    }
}
