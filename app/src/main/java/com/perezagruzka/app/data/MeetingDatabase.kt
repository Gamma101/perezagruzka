package com.perezagruzka.app.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update
import com.perezagruzka.app.domain.ContactQuality
import com.perezagruzka.app.domain.MeetingFormat
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "meetings")
data class MeetingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val participant: String,
    val participantCount: Int,
    val format: MeetingFormat,
    val quality: ContactQuality,
    val durationMinutes: Int,
    val energyBefore: Int,
    val energyAfter: Int,
    val createdAt: Long,
)

@Dao
interface MeetingDao {
    @Query("SELECT * FROM meetings ORDER BY createdAt DESC, id DESC")
    fun observeAll(): Flow<List<MeetingEntity>>

    @Query("SELECT * FROM meetings WHERE id = :id")
    suspend fun findById(id: Long): MeetingEntity?

    @Insert
    suspend fun insert(meeting: MeetingEntity): Long

    @Update
    suspend fun update(meeting: MeetingEntity): Int

    @Query("DELETE FROM meetings WHERE id = :id")
    suspend fun deleteById(id: Long): Int
}

@Database(entities = [MeetingEntity::class], version = 1)
abstract class MeetingDatabase : RoomDatabase() {
    abstract fun meetingDao(): MeetingDao
}
