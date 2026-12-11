package com.example.fittrack.model

import kotlinx.serialization.Serializable

@Serializable
data class Treino(
    val id: Int,
    val nome: String,
    val grupoMuscular: String,
    val exercicios: List<Exercicio> = emptyList()
)