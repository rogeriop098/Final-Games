package com.example.fittrack

import com.example.fittrack.model.Exercicio
import com.example.fittrack.model.SessaoTreino
import org.junit.Assert.*
import org.junit.Test

class SessaoTreinoTest {
    private fun sessao() = SessaoTreino("teste", 1, "Treino A", listOf(
        Exercicio(1, "Supino", 2, 10, null), Exercicio(2, "Remada", 3, 12, 20.0)
    ), 0L)

    @Test fun inicioSemSeriesConcluidas() {
        val s = sessao()
        assertEquals(5L, s.totalSeries)
        assertEquals(0L, s.concluidas)
        assertEquals(0f, s.progresso, 0.001f)
        assertFalse(s.completa)
    }
    @Test fun concluiEDesfazSeries() {
        val s = sessao().alterarSerie(1, 2).alterarSerie(2, 3)
        assertTrue(s.completa)
        assertEquals(1f, s.progresso, 0.001f)
        val desfeito = s.alterarSerie(2, -1)
        assertFalse(desfeito.completa)
        assertEquals(4L, desfeito.concluidas)
    }
    @Test fun respeitaLimitesEIds() {
        val s = sessao().alterarSerie(1, Int.MAX_VALUE).alterarSerie(1, 1).alterarSerie(2, -1)
        assertEquals(2, s.feitas(1))
        assertEquals(0, s.feitas(2))
        assertEquals(s, s.alterarSerie(99, 1))
    }
    @Test fun sessaoVaziaNaoPodeFinalizar() {
        val s = sessao().copy(exercicios = emptyList())
        assertFalse(s.completa)
        assertEquals(0f, s.progresso, 0.001f)
    }
}
