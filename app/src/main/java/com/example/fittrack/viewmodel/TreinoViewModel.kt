package com.example.fittrack.viewmodel

import android.os.SystemClock
import java.util.UUID
import com.example.fittrack.model.SessaoTreino
import com.example.fittrack.data.local.SessaoEntity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fittrack.data.FitTrackRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TreinoViewModel(
    private val repository: FitTrackRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TreinoUiState())
    val uiState = _uiState.asStateFlow()

    private var carregarJob: Job? = null

    private var historicoJob: Job? = null

    init {
        carregar()
        recarregarHistorico()
    }

    private fun carregar() {
        carregarJob?.cancel()

        carregarJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                carregando = true,
                erro = null
            )

            try {
                repository.inicializarMocks()

                repository.observarTreinos().collect { treinos ->
                    _uiState.value = _uiState.value.copy(
                        carregando = false,
                        treinos = treinos,
                        erro = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    carregando = false,
                    erro = "Não foi possível carregar os treinos."
                )
            }
        }
    }

    fun recarregar() {
        carregar()
    }

    fun adicionarExercicio(
        treinoId: Int, nome: String, series: String, repeticoes: String, cargaKg: String
    ) {
        if (_uiState.value.salvando || _uiState.value.salvo) return
        val validacao = validarExercicio(nome, series, repeticoes, cargaKg)
        if (validacao is ValidacaoExercicio.Invalido) {
            _uiState.value = _uiState.value.copy(erroAoSalvar = validacao.mensagem)
            return
        }
        val dados = (validacao as ValidacaoExercicio.Valido).dados
        if (_uiState.value.treinos.none { it.id == treinoId }) {
            _uiState.value = _uiState.value.copy(erroAoSalvar = "Treino não encontrado.")
            return
        }
        _uiState.value = _uiState.value.copy(salvando = true, erroAoSalvar = null, salvo = false)
        viewModelScope.launch {
            try {
                repository.adicionarExercicio(treinoId, dados.nome, dados.series, dados.repeticoes, dados.cargaKg)
                _uiState.value = _uiState.value.copy(salvo = true)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Não expor detalhes internos, conteúdo de registros ou credenciais.
                _uiState.value = _uiState.value.copy(erroAoSalvar = "Não foi possível salvar o exercício. Tente novamente.")
            } finally {
                _uiState.value = _uiState.value.copy(salvando = false)
            }
        }
    }

    fun limparResultadoCadastro() {
        if (!_uiState.value.salvando) {
            _uiState.value = _uiState.value.copy(erroAoSalvar = null, salvo = false)
        }
    }

    fun recarregarHistorico() {
        historicoJob?.cancel()
        historicoJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(historicoCarregando = true, historicoErro = null)
            try {
                repository.observarSessoes().collect { sessoes ->
                    _uiState.value = _uiState.value.copy(historico = sessoes, historicoCarregando = false, historicoErro = null)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(historicoCarregando = false, historicoErro = "Não foi possível carregar o histórico.")
            }
        }
    }

    fun iniciarSessao(treinoId: Int): Boolean {
        val estado = _uiState.value
        if (estado.finalizandoSessao) return false
        val existente = estado.sessao
        if (existente != null && !estado.sessaoFinalizada) return existente.treinoId == treinoId
        if (estado.carregando || estado.erro != null) return false
        val treino = estado.treinos.find { it.id == treinoId } ?: return false
        if (treino.exercicios.isEmpty() || treino.exercicios.any { it.series <= 0 }) return false
        _uiState.value = estado.copy(
            sessao = SessaoTreino(UUID.randomUUID().toString(), treino.id, treino.nome, treino.exercicios.toList(), SystemClock.elapsedRealtime()),
            sessaoFinalizada = false, erroSessao = null
        )
        return true
    }

    fun alterarSerie(exercicioId: Int, incremento: Int) {
        val estado = _uiState.value
        if (estado.finalizandoSessao || estado.sessaoFinalizada) return
        val sessao = estado.sessao ?: return
        _uiState.value = estado.copy(sessao = sessao.alterarSerie(exercicioId, incremento), erroSessao = null)
    }

    fun finalizarSessao() {
        val estado = _uiState.value
        val sessao = estado.sessao ?: return
        if (!sessao.completa || estado.finalizandoSessao || estado.sessaoFinalizada) return
        _uiState.value = estado.copy(finalizandoSessao = true, erroSessao = null)
        val resumo = SessaoEntity(sessao.id, sessao.treinoId, sessao.nome,
            System.currentTimeMillis(), (SystemClock.elapsedRealtime() - sessao.inicioMillis).coerceAtLeast(0L) / 1000,
            sessao.exercicios.size, sessao.totalSeries)
        viewModelScope.launch {
            try {
                repository.salvarSessao(resumo)
                _uiState.value = _uiState.value.copy(finalizandoSessao = false, sessaoFinalizada = true)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(finalizandoSessao = false, erroSessao = "Não foi possível salvar o treino. Tente novamente.")
            }
        }
    }

    fun encerrarSessao() {
        if (!_uiState.value.finalizandoSessao) {
            _uiState.value = _uiState.value.copy(sessao = null, sessaoFinalizada = false, erroSessao = null)
        }
    }
}
