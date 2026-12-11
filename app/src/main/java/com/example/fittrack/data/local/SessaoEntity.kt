package com.example.fittrack.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sessoes")
data class SessaoEntity(
    @PrimaryKey val id: String,
    val treinoId: Int,
    val nomeTreino: String,
    val finalizadoEm: Long,
    val duracaoSegundos: Long,
    val totalExercicios: Int,
    val totalSeries: Long
)
