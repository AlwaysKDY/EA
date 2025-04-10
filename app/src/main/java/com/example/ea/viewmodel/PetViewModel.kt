package com.example.ea.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ea.model.Pet
import com.example.ea.repository.PetRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PetViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = PetRepository(application)

    private val _pets = MutableStateFlow<List<Pet>>(emptyList())
    val pets: StateFlow<List<Pet>> = _pets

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

}
