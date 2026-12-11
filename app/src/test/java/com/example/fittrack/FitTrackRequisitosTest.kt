package com.example.fittrack

import com.example.fittrack.model.Exercicio
import com.example.fittrack.viewmodel.ValidacaoExercicio
import com.example.fittrack.viewmodel.validarExercicio
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import org.junit.Assert.*
import org.junit.Test

class FitTrackRequisitosTest {
    @Test fun cargaOpcionalEValida() {
        val resultado = validarExercicio("Supino", "3", "12", "") as ValidacaoExercicio.Valido
        assertNull(resultado.dados.cargaKg)
    }
    @Test fun cargaDecimalComVirgula() {
        val resultado = validarExercicio("Supino", "3", "12", "12,5") as ValidacaoExercicio.Valido
        assertEquals(12.5, requireNotNull(resultado.dados.cargaKg), 0.0)
    }
    @Test fun numerosInvalidosSaoRejeitados() {
        for (series in listOf("", "abc", "0", "-2", "9999999999999")) {
            assertTrue(validarExercicio("Supino", series, "12", "") is ValidacaoExercicio.Invalido)
        }
        for (carga in listOf("abc", "-1", "NaN", "Infinity")) {
            assertTrue(validarExercicio("Supino", "3", "12", carga) is ValidacaoExercicio.Invalido)
        }
        assertTrue(validarExercicio("", "3", "12", "") is ValidacaoExercicio.Invalido)
        assertTrue(validarExercicio("Supino", "3", "0", "") is ValidacaoExercicio.Invalido)
    }
    @Test fun serializacaoRoundTrip() {
        val exercicio = Exercicio(1, "Supino", 3, 12, null)
        val json = Json.encodeToString(exercicio)
        assertEquals(exercicio, Json.decodeFromString<Exercicio>(json))
        assertNull(Json.decodeFromString<Exercicio>("""{"id":1,"nome":"Supino","series":3,"repeticoes":12}""").cargaKg)
    }
}
