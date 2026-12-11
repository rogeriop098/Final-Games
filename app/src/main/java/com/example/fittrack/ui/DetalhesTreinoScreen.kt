package com.example.fittrack.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fittrack.viewmodel.TreinoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalhesTreinoScreen(treinoId: Int, viewModel: TreinoViewModel, onVoltar: () -> Unit, onCadastrar: () -> Unit, onIniciar: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val treino = uiState.treinos.find { it.id == treinoId }
    Scaffold(topBar = { TopAppBar(title = { Text(treino?.nome ?: "Detalhes do treino") }) }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Button(onClick = onVoltar) { Text("Voltar") } }
            when {
                uiState.carregando -> item { CircularProgressIndicator() }
                uiState.erro != null -> item {
                    Text(uiState.erro ?: "Erro ao carregar treinos", color = MaterialTheme.colorScheme.error)
                    Button(onClick = viewModel::recarregar) { Text("Tentar novamente") }
                }
                treino == null -> item { Text("Treino não encontrado.") }
                else -> {
                    item {
                        Text("Grupo muscular: ${treino.grupoMuscular}", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(12.dp))
                        val ativa = uiState.sessao?.takeUnless { uiState.sessaoFinalizada }
                        val outroTreino = ativa != null && ativa.treinoId != treinoId
                        Button(onClick = onIniciar, enabled = !outroTreino && !uiState.finalizandoSessao && (ativa != null || (treino.exercicios.isNotEmpty() && treino.exercicios.all { it.series > 0 })), modifier = Modifier.fillMaxWidth()) {
                            Text(if (ativa?.treinoId == treinoId) "Retomar treino" else "Iniciar treino")
                        }
                        if (outroTreino) Text("Existe outro treino em andamento. Retome ou cancele pela tela inicial.")
                        OutlinedButton(onClick = onCadastrar, modifier = Modifier.fillMaxWidth()) { Text("Adicionar exercício") }
                    }
                    item { Text("Exercícios cadastrados", style = MaterialTheme.typography.titleLarge) }
                    if (treino.exercicios.isEmpty()) item { Text("Nenhum exercício cadastrado neste treino.") }
                    items(treino.exercicios, key = { it.id }) { exercicio ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(exercicio.nome, style = MaterialTheme.typography.titleMedium)
                                Text("${exercicio.series} séries × ${exercicio.repeticoes} repetições")
                                Text(exercicio.cargaKg?.let { "Carga: $it kg" } ?: "Carga não informada")
                            }
                        }
                    }
                }
            }
        }
    }
}
