package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedProjectDao {
  @Query("SELECT * FROM saved_projects ORDER BY createdAtMillis DESC")
  fun getAllProjects(): Flow<List<SavedProjectEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertProject(project: SavedProjectEntity): Long

  @Query("DELETE FROM saved_projects WHERE id = :id")
  suspend fun deleteProjectById(id: Long)
}
