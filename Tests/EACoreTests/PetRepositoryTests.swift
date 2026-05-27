import XCTest
@testable import EACore

final class PetRepositoryTests: XCTestCase {
    
    var database: InMemoryDatabase!
    var repo: PetRepository!
    
    override func setUp() {
        super.setUp()
        database = InMemoryDatabase()
        repo = PetRepository(database: database)
    }
    
    func testInsertPet_AndRetrieve() async {
        let pet = Pet(ownerId: 1, name: "旺财", age: 3, gender: "公")
        _ = await repo.insertPet(pet)
        
        let pets = await repo.getPetsByOwner(ownerId: 1)
        XCTAssertEqual(pets.count, 1)
        XCTAssertEqual(pets[0].name, "旺财")
        XCTAssertEqual(pets[0].age, 3)
        XCTAssertEqual(pets[0].gender, "公")
    }
    
    func testInsertMultiplePets() async {
        _ = await repo.insertPet(Pet(ownerId: 1, name: "旺财", age: 3, gender: "公"))
        _ = await repo.insertPet(Pet(ownerId: 1, name: "小花", age: 2, gender: "母"))
        _ = await repo.insertPet(Pet(ownerId: 2, name: "大黄", age: 5, gender: "公"))
        
        let owner1Pets = await repo.getPetsByOwner(ownerId: 1)
        XCTAssertEqual(owner1Pets.count, 2)
        
        let owner2Pets = await repo.getPetsByOwner(ownerId: 2)
        XCTAssertEqual(owner2Pets.count, 1)
    }
    
    func testUpdatePet() async {
        _ = await repo.insertPet(Pet(ownerId: 1, name: "旺财", age: 3, gender: "公"))
        
        var pets = await repo.getPetsByOwner(ownerId: 1)
        var pet = pets[0]
        pet.name = "旺财二世"
        pet.age = 4
        await repo.updatePet(pet)
        
        pets = await repo.getPetsByOwner(ownerId: 1)
        XCTAssertEqual(pets[0].name, "旺财二世")
        XCTAssertEqual(pets[0].age, 4)
    }
    
    func testDeletePet() async {
        _ = await repo.insertPet(Pet(ownerId: 1, name: "旺财", age: 3, gender: "公"))
        _ = await repo.insertPet(Pet(ownerId: 1, name: "小花", age: 2, gender: "母"))
        
        var pets = await repo.getPetsByOwner(ownerId: 1)
        XCTAssertEqual(pets.count, 2)
        
        await repo.deletePet(pets[0])
        
        pets = await repo.getPetsByOwner(ownerId: 1)
        XCTAssertEqual(pets.count, 1)
        XCTAssertEqual(pets[0].name, "小花")
    }
    
    func testGetPetsByOwner_EmptyForNonExistentOwner() async {
        let pets = await repo.getPetsByOwner(ownerId: 999)
        XCTAssertTrue(pets.isEmpty)
    }
}
