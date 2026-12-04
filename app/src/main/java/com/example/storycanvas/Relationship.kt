package com.example.storycanvas

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "relationships",
    foreignKeys = [
        ForeignKey(
            entity = Book::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Character::class,
            parentColumns = ["id"],
            childColumns = ["firstCharacterId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Character::class,
            parentColumns = ["id"],
            childColumns = ["secondCharacterId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("bookId"),
        Index("firstCharacterId"),
        Index("secondCharacterId")
    ]
)
data class Relationship(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val bookId: Int,

    val firstCharacterId: Int,

    val secondCharacterId: Int,

    val type: String,

    val description: String,

    val chapter: Int

)