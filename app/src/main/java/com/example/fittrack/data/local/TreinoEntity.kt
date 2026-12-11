package com.example.fittrack.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "treinos")
data class TreinoEntity(
    @PrimaryKey val id: Int,
    val nome: String,
    val grupoMuscular: String
)