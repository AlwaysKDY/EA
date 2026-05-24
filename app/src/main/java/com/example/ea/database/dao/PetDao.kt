package com.example.ea.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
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

    @Query("UPDATE pet SET avatarUri = :uri WHERE id = :petId")
    suspend fun updateAvatar(petId: Int, uri: String)
}
