package com.example.fittrack.model

/** Cópia dos exercícios no início do treino: alterações no cadastro não afetam a sessão. */
data class SessaoTreino(
    val id: String,
    val treinoId: Int,
    val nome: String,
    val exercicios: List<Exercicio>,
    val inicioMillis: Long,
    val seriesFeitas: Map<Int, Int> = emptyMap()
) {
    val totalSeries: Long get() = exercicios.sumOf { it.series.toLong() }
    val concluidas: Long get() = exercicios.sumOf { feitas(it.id).toLong() }
    val completa: Boolean get() = totalSeries > 0 && concluidas == totalSeries
    val progresso: Float get() = if (totalSeries == 0L) 0f else concluidas.toFloat() / totalSeries

    fun feitas(exercicioId: Int): Int = seriesFeitas[exercicioId] ?: 0

    fun alterarSerie(exercicioId: Int, incremento: Int): SessaoTreino {
        val exercicio = exercicios.find { it.id == exercicioId } ?: return this
        val quantidade = (feitas(exercicioId).toLong() + incremento).coerceIn(0L, exercicio.series.toLong()).toInt()
        return copy(seriesFeitas = seriesFeitas + (exercicioId to quantidade))
    }
}
