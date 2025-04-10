package com.example.ea.repository

import android.content.Context
import com.example.ea.database.AppDatabase
import com.example.ea.model.Pet

class PetRepository(context: Context) {
    private val petDao = AppDatabase.getInstance(context).petDao()

    suspend fun getPetsByOwner(ownerId: Int): List<Pet> = petDao.getPetsByOwner(ownerId)

    suspend fun insertPet(pet: Pet) = petDao.insertPet(pet)

    suspend fun updatePet(pet: Pet) = petDao.updatePet(pet)

    suspend fun deletePet(pet: Pet) = petDao.deletePet(pet)
}
