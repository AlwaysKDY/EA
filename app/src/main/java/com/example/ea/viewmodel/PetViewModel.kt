package com.example.ea.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ea.database.AppDatabase
import com.example.ea.model.Pet
import com.example.ea.model.PetPhoto
import com.example.ea.repository.PetRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PetViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = PetRepository(application)
    private val db = AppDatabase.getInstance(application)

    private val _pets = MutableStateFlow<List<Pet>>(emptyList())
    val pets: StateFlow<List<Pet>> = _pets

    private val _photos = MutableStateFlow<List<PetPhoto>>(emptyList())
    val photos: StateFlow<List<PetPhoto>> = _photos

    fun loadPets(userId: Int) {
        viewModelScope.launch {
            _pets.value = repo.getPetsByOwner(userId)
        }
    }

    fun addPet(ownerId: Int, name: String, age: Int, gender: String, history: String?, note: String?) {
        viewModelScope.launch {
            repo.insertPet(
                Pet(ownerId = ownerId, name = name, age = age, gender = gender, history = history, note = note)
            )
            loadPets(ownerId)
        }
    }

    fun updatePet(pet: Pet) {
        viewModelScope.launch {
            repo.updatePet(pet)
            loadPets(pet.ownerId)
        }
    }

    fun deletePet(pet: Pet) {
        viewModelScope.launch {
            repo.deletePet(pet)
            loadPets(pet.ownerId)
        }
    }

    fun updatePetAvatar(petId: Int, uri: String, ownerId: Int) {
        viewModelScope.launch {
            db.petDao().updateAvatar(petId, uri)
            loadPets(ownerId)
        }
    }

    fun loadPhotos(petId: Int, category: String? = null) {
        viewModelScope.launch {
            _photos.value = if (category != null) {
                db.petPhotoDao().getPhotosByCategory(petId, category)
            } else {
                db.petPhotoDao().getAllPhotos(petId)
            }
        }
    }

    fun addPhoto(petId: Int, uri: String, category: String, description: String? = null) {
        viewModelScope.launch {
            db.petPhotoDao().insert(PetPhoto(petId = petId, uri = uri, category = category, description = description))
            loadPhotos(petId, category)
        }
    }

    fun movePhotos(ids: List<Long>, newCategory: String, petId: Int) {
        viewModelScope.launch {
            db.petPhotoDao().updateCategory(ids, newCategory)
            loadPhotos(petId)
        }
    }

    fun deletePhoto(photo: PetPhoto) {
        viewModelScope.launch {
            db.petPhotoDao().delete(photo)
            loadPhotos(photo.petId)
        }
    }
}
