package dev.tulis.readbear.db.entities.folders.bookFolder

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.RawQuery
import androidx.room.Transaction
import androidx.room.Update
import androidx.sqlite.db.SupportSQLiteQuery
import dev.tulis.readbear.db.entities.books.Book
import kotlinx.coroutines.flow.Flow

@Dao
interface BookFolderItemDao {
    @Insert
    suspend fun insert(bookFolderItem: BookFolderItem): Long

    @Delete
    suspend fun delete(bookFolderItem: BookFolderItem)

    @Update
    suspend fun update(bookFolderItem: BookFolderItem): Int

//    @Transaction
//    suspend fun bulkUpdate(changed: List<Pair<Long, Long>>) {
//        for(change in changed) {
//            updatePositionIndex(change.first, change.second)
//        }
//    }

    @Transaction
    suspend fun bulkUpdate(changed: List<BookFolderItem>) {
        for(change in changed) {
            updatePositionIndex(change.id, change.positionIndex)
        }
    }

    @Query("UPDATE BookFolderItem SET positionIndex = :positionIndex WHERE id = :id")
    suspend fun updatePositionIndex(id: Long, positionIndex: Long)

    @Query("SELECT * FROM BookFolderItem")
    fun getAll(): Flow<List<BookFolderItem>>

    @Query("SELECT * FROM BookFolderItem WHERE parentId IS :parentId ORDER BY positionIndex ASC")
    fun getAllWithParentId(parentId: Long?): Flow<List<BookFolderItem>>

    @RawQuery(observedEntities = [BookFolderItem::class, Book::class])
    fun getAllWithParentId(query: SupportSQLiteQuery): Flow<List<BookFolderItem>>

    @Query("SELECT * FROM BookFolderItem WHERE id = :id")
    suspend fun get(id: Long): BookFolderItem

    @Query("SELECT * FROM BookFolderItem WHERE id = :id")
    fun getFlow(id: Long): Flow<BookFolderItem?>

    @Query("SELECT MAX(positionIndex) FROM BookFolderItem")
    suspend fun getMaxPositionIndex(): Long?

    @Query("DELETE FROM BookFolderItem WHERE id = :id")
    suspend fun deleteById(id: Long)

}