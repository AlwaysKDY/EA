package com.example.ea.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.ea.model.PetPhoto

@Dao
interface PetPhotoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(photo: PetPhoto): Long

    @Update
    suspend fun update(photo: PetPhoto)

    @Delete
    suspend fun delete(photo: PetPhoto)

    @Query("SELECT * FROM pet_photo WHERE petId = :petId AND category = :category ORDER BY timestamp DESC")
    suspend fun getPhotosByCategory(petId: Int, category: String): List<PetPhoto>

    @Query("SELECT * FROM pet_photo WHERE petId = :petId ORDER BY timestamp DESC")
    suspend fun getAllPhotos(petId: Int): List<PetPhoto>

    @Query("UPDATE pet_photo SET category = :newCategory WHERE id IN (:ids)")
    suspend fun updateCategory(ids: List<Long>, newCategory: String)
}
