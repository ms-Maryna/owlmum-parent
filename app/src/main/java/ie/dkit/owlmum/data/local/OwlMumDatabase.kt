package ie.dkit.owlmum.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "readings")
data class ReadingEntity(
    @PrimaryKey val id: Int,
    val timestamp: String,
    val nightDate: String,
    val temperatureC: Double,
    val humidity: Double
)

@Entity(tableName = "night_notes")
data class NightNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nightDate: String,
    val text: String,
    val createdAt: Long
)

/** Result row for the "notes per night" query. */
data class NoteCount(
    val nightDate: String,
    val count: Int
)

@Dao
abstract class ReadingDao {
    @Query("SELECT * FROM readings ORDER BY timestamp ASC")
    abstract fun getAll(): Flow<List<ReadingEntity>>

    @Query("SELECT COUNT(*) FROM readings")
    abstract suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertAll(items: List<ReadingEntity>)

    @Query("DELETE FROM readings")
    abstract suspend fun clear()

    /** Replaces the cache with the latest feed in one transaction. */
    @Transaction
    open suspend fun replaceAll(items: List<ReadingEntity>) {
        clear()
        insertAll(items)
    }
}

@Dao
interface NightNoteDao {
    @Query("SELECT * FROM night_notes WHERE nightDate = :nightDate ORDER BY createdAt DESC")
    fun getForNight(nightDate: String): Flow<List<NightNoteEntity>>

    @Query("SELECT nightDate, COUNT(*) AS count FROM night_notes GROUP BY nightDate")
    fun noteCounts(): Flow<List<NoteCount>>

    @Insert
    suspend fun insert(note: NightNoteEntity)

    @Query("DELETE FROM night_notes WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Database(entities = [ReadingEntity::class, NightNoteEntity::class], version = 1, exportSchema = false)
abstract class OwlMumDatabase : RoomDatabase() {
    abstract fun readingDao(): ReadingDao
    abstract fun nightNoteDao(): NightNoteDao

    companion object {
        @Volatile
        private var Instance: OwlMumDatabase? = null

        fun getDatabase(context: Context): OwlMumDatabase =
            Instance ?: synchronized(this) {
                Room.databaseBuilder(context, OwlMumDatabase::class.java, "owlmum_database")
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { Instance = it }
            }
    }
}
