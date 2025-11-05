package com.example.post5_403

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "posts")
data class Post(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val caption: String,
    val imageUris: List<String> // <-- ini harus List<String>
)
