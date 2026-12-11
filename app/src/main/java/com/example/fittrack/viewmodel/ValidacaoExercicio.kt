package com.example.fittrack.viewmodel

internal data class DadosExercicio(
    val nome: String,
    val series: Int,
    val repeticoes: Int,
    val cargaKg: Double?
)

internal sealed interface ValidacaoExercicio {
    data class Valido(val dados: DadosExercicio) : ValidacaoExercicio
    data class Invalido(val mensagem: String) : ValidacaoExercicio
}

internal fun validarExercicio(nome: String, series: String, repeticoes: String, cargaKg: String): ValidacaoExercicio {
    val seriesInt: Int? = series.trim().toIntOrNull()
    val repeticoesInt: Int? = repeticoes.trim().toIntOrNull()
    val carga: Double? = cargaKg.trim().replace(',', '.').toDoubleOrNull()
    return when {
        nome.isBlank() -> ValidacaoExercicio.Invalido("Informe o nome do exercício.")
        seriesInt == null || seriesInt <= 0 -> ValidacaoExercicio.Invalido("Informe uma quantidade válida de séries.")
        repeticoesInt == null || repeticoesInt <= 0 -> ValidacaoExercicio.Invalido("Informe uma quantidade válida de repetições.")
        cargaKg.isNotBlank() && (carga == null || !carga.isFinite() || carga < 0) ->
            ValidacaoExercicio.Invalido("Informe uma carga válida, maior ou igual a zero.")
        else -> ValidacaoExercicio.Valido(DadosExercicio(nome.trim(), seriesInt, repeticoesInt, carga))
    }
}
