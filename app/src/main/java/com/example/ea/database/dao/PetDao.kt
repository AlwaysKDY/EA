package com.example.ea.database.dao

import androidx.room.*
import com.example.ea.model.Pet

@Dao
interface PetDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPet(pet: Pet): Long

    @Update
    suspend fun updatePet(pet: Pet)

    @Delete
    suspend fun deletePet(pet: Pet)

    @Query("SELECT * FROM pet WHERE ownerId = :ownerId")
    suspend fun getPetsByOwner(ownerId: Int): List<Pet>

    @Query("SELECT * FROM pet WHERE id = :petId")
    suspend fun getPetById(petId: Int): Pet?
}
