package com.example.fittrack.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fittrack.viewmodel.TreinoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExecutarTreinoScreen(treinoId: Int, viewModel: TreinoViewModel, onVoltar: () -> Unit) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val sessao = estado.sessao?.takeIf { it.treinoId == treinoId }
    var confirmarDescarte by rememberSaveable(treinoId) { mutableStateOf(false) }
    if (confirmarDescarte) {
        AlertDialog(
            onDismissRequest = { confirmarDescarte = false },
            title = { Text("Cancelar treino?") },
            text = { Text("As séries desta sessão serão descartadas. Seus treinos cadastrados serão mantidos.") },
            confirmButton = { TextButton(onClick = {
                confirmarDescarte = false
                viewModel.encerrarSessao()
                onVoltar()
            }) { Text("Descartar") } },
            dismissButton = { TextButton(onClick = { confirmarDescarte = false }) { Text("Continuar treinando") } }
        )
    }
    Scaffold(topBar = { TopAppBar(title = { Text("Treino em andamento") }) }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { TextButton(onClick = onVoltar, enabled = !estado.finalizandoSessao) { Text("Voltar") } }
            when {
                sessao == null -> item {
                    Text("Não há sessão ativa para este treino.")
                    Text("Se o aplicativo foi encerrado, inicie uma nova sessão pelos detalhes.")
                    Button(onClick = onVoltar) { Text("Voltar") }
                }
                estado.sessaoFinalizada -> item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Treino concluído!", style = MaterialTheme.typography.headlineSmall)
                            Text("${sessao.nome}: ${sessao.totalSeries} séries concluídas.")
                            Text("Seu treino foi salvo no histórico.")
                            Button(onClick = onVoltar, modifier = Modifier.fillMaxWidth()) { Text("Voltar") }
                        }
                    }
                }
                else -> {
                    item {
                        Text(sessao.nome, style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.height(8.dp))
                        Text("${sessao.concluidas} de ${sessao.totalSeries} séries concluídas")
                        LinearProgressIndicator(progress = { sessao.progresso }, modifier = Modifier.fillMaxWidth())
                        Text("${(sessao.progresso * 100).toInt()}% concluído")
                    }
                    items(sessao.exercicios, key = { it.id }) { exercicio ->
                        val feitas = sessao.feitas(exercicio.id)
                        OutlinedCard(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(exercicio.nome, style = MaterialTheme.typography.titleMedium)
                                Text("${exercicio.series} séries × ${exercicio.repeticoes} repetições")
                                Text(exercicio.cargaKg?.let { "Carga: $it kg" } ?: "Carga não informada")
                                Text(if (feitas == exercicio.series) "Exercício concluído" else "$feitas de ${exercicio.series} séries")
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { viewModel.alterarSerie(exercicio.id, -1) }, enabled = feitas > 0 && !estado.finalizandoSessao) { Text("Desfazer") }
                                    Button(onClick = { viewModel.alterarSerie(exercicio.id, 1) }, enabled = feitas < exercicio.series && !estado.finalizandoSessao, modifier = Modifier.weight(1f)) { Text("Concluir série") }
                                }
                            }
                        }
                    }
                    item {
                        estado.erroSessao?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        if (estado.finalizandoSessao) {
                            LinearProgressIndicator(Modifier.fillMaxWidth())
                            Text("Salvando treino...")
                        } else {
                            if (!sessao.completa) Text("Conclua todas as séries para finalizar.")
                            Button(onClick = viewModel::finalizarSessao, enabled = sessao.completa, modifier = Modifier.fillMaxWidth()) { Text(if (estado.erroSessao != null) "Tentar salvar novamente" else "Finalizar treino") }
                            OutlinedButton(onClick = { confirmarDescarte = true }, modifier = Modifier.fillMaxWidth()) { Text("Cancelar treino") }
                        }
                    }
                }
            }
        }
    }
}
