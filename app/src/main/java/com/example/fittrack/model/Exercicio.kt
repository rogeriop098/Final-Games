package com.example.fittrack.model

import kotlinx.serialization.Serializable

@Serializable
data class Exercicio(
    val id: Int,
    val nome: String,
    val series: Int,
    val repeticoes: Int,
    val cargaKg: Double? = null
)