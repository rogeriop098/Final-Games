package com.example.fittrack.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.fittrack.ui.*
import com.example.fittrack.viewmodel.TreinoViewModel
import kotlinx.serialization.Serializable

sealed interface FitRoute : NavKey {
    @Serializable data object Inicio : FitRoute
    @Serializable data object Lista : FitRoute
    @Serializable data class Detalhes(val treinoId: Int) : FitRoute
    @Serializable data class Cadastro(val treinoId: Int) : FitRoute
    @Serializable data class Execucao(val treinoId: Int) : FitRoute
}

@Composable
fun AppNavigation(viewModel: TreinoViewModel) {
    val backStack = rememberNavBackStack(FitRoute.Inicio)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val voltar: () -> Unit = {
        if (backStack.size > 1 && !uiState.salvando && !uiState.finalizandoSessao) {
            if (backStack.lastOrNull() is FitRoute.Cadastro) viewModel.limparResultadoCadastro()
            if (backStack.lastOrNull() is FitRoute.Execucao && uiState.sessaoFinalizada) viewModel.encerrarSessao()
            backStack.removeAt(backStack.lastIndex)
        }
    }
    val abrir: (FitRoute) -> Unit = { rota ->
        if (backStack.lastOrNull() != rota) backStack.add(rota)
    }
    NavDisplay(
        backStack = backStack,
        onBack = voltar,
        entryProvider = entryProvider<NavKey> {
            entry<FitRoute.Inicio> {
                InicioScreen(viewModel, { abrir(FitRoute.Lista) }, { abrir(FitRoute.Detalhes(it)) }, { abrir(FitRoute.Execucao(it)) })
            }
            entry<FitRoute.Lista> {
                TreinosScreen(viewModel, voltar) { treinoId -> abrir(FitRoute.Detalhes(treinoId)) }
            }
            entry<FitRoute.Detalhes> { rota ->
                DetalhesTreinoScreen(rota.treinoId, viewModel, voltar,
                    onCadastrar = {
                        viewModel.limparResultadoCadastro()
                        abrir(FitRoute.Cadastro(rota.treinoId))
                    },
                    onIniciar = {
                        if (viewModel.iniciarSessao(rota.treinoId)) abrir(FitRoute.Execucao(rota.treinoId))
                    }
                )
            }
            entry<FitRoute.Cadastro> { rota ->
                CadastroExercicioScreen(rota.treinoId, viewModel, voltar)
            }
            entry<FitRoute.Execucao> { rota ->
                ExecutarTreinoScreen(rota.treinoId, viewModel, voltar)
            }
        }
    )
}
