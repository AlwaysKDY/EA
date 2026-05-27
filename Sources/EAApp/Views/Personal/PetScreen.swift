#if canImport(SwiftUI)
import SwiftUI

/// 宠物管理页面
struct PetScreen: View {
    @StateObject private var viewModel = PetViewModel(database: InMemoryDatabase())
    @State private var showAddPetSheet = false
    @State private var newPetName = ""
    @State private var newPetAge = ""
    @State private var newPetGender = "公"
    
    var body: some View {
        List {
            ForEach(viewModel.pets) { pet in
                NavigationLink {
                    PetDetailView(pet: pet)
                } label: {
                    HStack {
                        Image(systemName: "pawprint.fill")
                            .foregroundColor(.orange)
                            .font(.title2)
                        VStack(alignment: .leading) {
                            Text(pet.name)
                                .font(.headline)
                            Text("\(pet.gender) · \(pet.age)岁")
                                .font(.caption)
                                .foregroundColor(.secondary)
                        }
                    }
                }
            }
            .onDelete { indexSet in
                for index in indexSet {
                    Task { await viewModel.deletePet(viewModel.pets[index]) }
                }
            }
        }
        .navigationTitle("我的宠物")
        .toolbar {
            Button(action: { showAddPetSheet = true }) {
                Image(systemName: "plus")
            }
        }
        .sheet(isPresented: $showAddPetSheet) {
            addPetSheet
        }
    }
    
    private var addPetSheet: some View {
        NavigationStack {
            Form {
                TextField("宠物名字", text: $newPetName)
                TextField("年龄", text: $newPetAge)
                    .keyboardType(.numberPad)
                Picker("性别", selection: $newPetGender) {
                    Text("公").tag("公")
                    Text("母").tag("母")
                }
            }
            .navigationTitle("添加宠物")
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("取消") { showAddPetSheet = false }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button("添加") {
                        Task {
                            await viewModel.addPet(
                                ownerId: 1,
                                name: newPetName,
                                age: Int(newPetAge) ?? 0,
                                gender: newPetGender,
                                history: nil,
                                note: nil
                            )
                            showAddPetSheet = false
                        }
                    }
                }
            }
        }
    }
}

struct PetDetailView: View {
    let pet: Pet
    
    var body: some View {
        List {
            Section("基本信息") {
                LabeledContent("名字", value: pet.name)
                LabeledContent("年龄", value: "\(pet.age)岁")
                LabeledContent("性别", value: pet.gender)
            }
            
            if let history = pet.history {
                Section("病史") {
                    Text(history)
                }
            }
            
            if let note = pet.note {
                Section("备注") {
                    Text(note)
                }
            }
            
            Section("相册") {
                NavigationLink("日常照片") {
                    PetPhotoGalleryView(petId: pet.id, petName: pet.name, category: "daily")
                }
                NavigationLink("医疗照片") {
                    PetPhotoGalleryView(petId: pet.id, petName: pet.name, category: "medical")
                }
            }
        }
        .navigationTitle(pet.name)
    }
}

struct PetPhotoGalleryView: View {
    let petId: Int
    let petName: String
    let category: String
    
    var body: some View {
        VStack {
            Text("\(petName) - \(category == "daily" ? "日常" : "医疗")照片")
                .font(.headline)
            Text("照片列表将在这里显示")
                .foregroundColor(.secondary)
        }
        .navigationTitle("\(petName)的照片")
    }
}
#endif
