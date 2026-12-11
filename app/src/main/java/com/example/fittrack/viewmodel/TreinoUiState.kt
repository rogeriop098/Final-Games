package com.example.fittrack.viewmodel

import com.example.fittrack.model.Treino
import com.example.fittrack.model.SessaoTreino
import com.example.fittrack.data.local.SessaoEntity

data class TreinoUiState(
    val carregando: Boolean = true,
    val treinos: List<Treino> = emptyList(),
    val erro: String? = null,
    val salvando: Boolean = false,
    val erroAoSalvar: String? = null,
    val salvo: Boolean = false,
    val historicoCarregando: Boolean = true,
    val historicoErro: String? = null,
    val historico: List<SessaoEntity> = emptyList(),
    val sessao: SessaoTreino? = null,
    val finalizandoSessao: Boolean = false,
    val sessaoFinalizada: Boolean = false,
    val erroSessao: String? = null
)
