#if canImport(SwiftUI)
import SwiftUI
import Combine

/// 宠物管理 ViewModel
@MainActor
public final class PetViewModel: ObservableObject {
    
    @Published public var pets: [Pet] = []
    @Published public var photos: [PetPhoto] = []
    
    private let repo: PetRepository
    private let database: AppDatabaseProtocol
    
    public init(database: AppDatabaseProtocol) {
        self.repo = PetRepository(database: database)
        self.database = database
    }
    
    public func loadPets(userId: Int) async {
        pets = await repo.getPetsByOwner(ownerId: userId)
    }
    
    public func addPet(ownerId: Int, name: String, age: Int, gender: String, history: String?, note: String?) async {
        let pet = Pet(ownerId: ownerId, name: name, age: age, gender: gender, history: history, note: note)
        _ = await repo.insertPet(pet)
        await loadPets(userId: ownerId)
    }
    
    public func updatePet(_ pet: Pet) async {
        await repo.updatePet(pet)
        await loadPets(userId: pet.ownerId)
    }
    
    public func deletePet(_ pet: Pet) async {
        await repo.deletePet(pet)
        await loadPets(userId: pet.ownerId)
    }
    
    public func updatePetAvatar(petId: Int, uri: String, ownerId: Int) async {
        try? await database.petDao.updateAvatar(petId: petId, uri: uri)
        await loadPets(userId: ownerId)
    }
    
    public func loadPhotos(petId: Int, category: String? = nil) async {
        if let category = category {
            photos = await database.petPhotoDao.getPhotosByCategory(petId: petId, category: category)
        } else {
            photos = await database.petPhotoDao.getAllPhotos(petId: petId)
        }
    }
    
    public func addPhoto(petId: Int, uri: String, category: String, description: String? = nil) async {
        let photo = PetPhoto(petId: petId, uri: uri, category: category, description: description)
        _ = try? await database.petPhotoDao.insert(photo)
        await loadPhotos(petId: petId, category: category)
    }
    
    public func movePhotos(ids: [Int64], newCategory: String, petId: Int) async {
        try? await database.petPhotoDao.updateCategory(ids: ids, newCategory: newCategory)
        await loadPhotos(petId: petId)
    }
    
    public func deletePhoto(_ photo: PetPhoto) async {
        try? await database.petPhotoDao.delete(photo)
        await loadPhotos(petId: photo.petId)
    }
}
#endif
