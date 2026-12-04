package com.example.storycanvas

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "story_events",
    foreignKeys = [
        ForeignKey(
            entity = Book::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("bookId")]
)
data class StoryEvent(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val bookId: Int,

    val title: String,

    val description: String,

    val chapter: Int,

    val imageUri: String = ""

) {
    fun isVisible(readChapter: Int): Boolean {
        return chapter <= readChapter
    }
}