package com.example.storycanvas

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Delete
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StoryDao {

    // КІТАПТАР

    @Insert
    suspend fun insertBook(book: Book): Long

    @Update
    suspend fun updateBook(book: Book)

    @Delete
    suspend fun deleteBook(book: Book)

    @Query("SELECT * FROM books ORDER BY id DESC")
    fun getAllBooks(): Flow<List<Book>>

    @Query("SELECT * FROM books WHERE id = :id")
    suspend fun getBookById(id: Int): Book?


    // КЕЙІПКЕРЛЕР

    @Insert
    suspend fun insertCharacter(character: Character)

    @Update
    suspend fun updateCharacter(character: Character)

    @Delete
    suspend fun deleteCharacter(character: Character)

    @Query(
        "SELECT * FROM characters " +
                "WHERE bookId = :bookId ORDER BY chapter"
    )
    fun getCharacters(bookId: Int): Flow<List<Character>>


    // ОҚИҒАЛАР

    @Insert
    suspend fun insertEvent(event: StoryEvent)

    @Update
    suspend fun updateEvent(event: StoryEvent)

    @Delete
    suspend fun deleteEvent(event: StoryEvent)

    @Query(
        "SELECT * FROM story_events " +
                "WHERE bookId = :bookId ORDER BY chapter"
    )
    fun getEvents(bookId: Int): Flow<List<StoryEvent>>


    // БАЙЛАНЫСТАР

    @Insert
    suspend fun insertRelationship(
        relationship: Relationship
    )

    @Update
    suspend fun updateRelationship(
        relationship: Relationship
    )

    @Delete
    suspend fun deleteRelationship(
        relationship: Relationship
    )

    @Query(
        "SELECT * FROM relationships " +
                "WHERE bookId = :bookId ORDER BY chapter"
    )
    fun getRelationships(
        bookId: Int
    ): Flow<List<Relationship>>


    // ОРЫНДАР

    @Insert
    suspend fun insertPlace(place: Place)

    @Update
    suspend fun updatePlace(place: Place)

    @Delete
    suspend fun deletePlace(place: Place)

    @Query(
        "SELECT * FROM places " +
                "WHERE bookId = :bookId ORDER BY chapter"
    )
    fun getPlaces(bookId: Int): Flow<List<Place>>
}