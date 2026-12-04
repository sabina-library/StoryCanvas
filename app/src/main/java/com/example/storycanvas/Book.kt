package com.example.storycanvas

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class Book(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val title: String,

    val author: String,

    val totalChapters: Int,

    val readChapters: Int,

    val imageUri: String = ""

) {
    fun getProgress(): Int {
        return if (totalChapters > 0) {
            (readChapters * 100.0 / totalChapters).toInt()
        } else {
            0
        }
    }
}