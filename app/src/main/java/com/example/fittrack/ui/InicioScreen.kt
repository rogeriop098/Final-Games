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
import java.text.DateFormat
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InicioScreen(viewModel: TreinoViewModel, onTreinos: () -> Unit, onDetalhes: (Int) -> Unit, onRetomar: (Int) -> Unit) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    Scaffold(topBar = { TopAppBar(title = { Text("FitTrack") }) }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Vamos treinar?", style = MaterialTheme.typography.headlineMedium)
                Text("Organize seus exercícios e acompanhe sua evolução.", style = MaterialTheme.typography.bodyLarge)
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Seu próximo treino", style = MaterialTheme.typography.titleLarge)
                        val sessao = estado.sessao?.takeUnless { estado.sessaoFinalizada }
                        if (sessao != null) {
                            Text("${sessao.nome} • ${sessao.concluidas} de ${sessao.totalSeries} séries")
                            Button(onClick = { onRetomar(sessao.treinoId) }, modifier = Modifier.fillMaxWidth()) { Text("Retomar treino") }
                        } else {
                            Text("Escolha uma rotina para começar.")
                            Button(onClick = onTreinos, modifier = Modifier.fillMaxWidth()) { Text("Escolher treino") }
                        }
                    }
                }
            }
            item { Text("Meus treinos", style = MaterialTheme.typography.titleLarge) }
            when {
                estado.carregando -> item { LinearProgressIndicator(Modifier.fillMaxWidth()); Text("Carregando treinos...") }
                estado.erro != null -> item {
                    Text(estado.erro ?: "Erro ao carregar treinos.", color = MaterialTheme.colorScheme.error)
                    OutlinedButton(onClick = viewModel::recarregar) { Text("Tentar novamente") }
                }
                estado.treinos.isEmpty() -> item { Text("Nenhum treino cadastrado.") }
                else -> {
                    item {
                        Text("${estado.treinos.size} rotinas • ${estado.treinos.sumOf { it.exercicios.size }} exercícios")
                    }
                    items(estado.treinos, key = { "treino-${it.id}" }) { treino ->
                        Card(onClick = { onDetalhes(treino.id) }, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(treino.nome, style = MaterialTheme.typography.titleMedium)
                                Text("${treino.grupoMuscular} • ${treino.exercicios.size} exercícios")
                                Text("Ver detalhes", color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
            item { Text("Histórico de treinos", style = MaterialTheme.typography.titleLarge) }
            when {
                estado.historicoCarregando -> item { LinearProgressIndicator(Modifier.fillMaxWidth()); Text("Carregando histórico...") }
                estado.historicoErro != null -> item {
                    Text(estado.historicoErro ?: "Erro ao carregar histórico.", color = MaterialTheme.colorScheme.error)
                    OutlinedButton(onClick = viewModel::recarregarHistorico) { Text("Tentar novamente") }
                }
                estado.historico.isEmpty() -> item { Text("Você ainda não concluiu nenhum treino. Seu histórico aparecerá aqui.") }
                else -> {
                    item {
                        Text("${estado.historico.size} treinos concluídos • ${estado.historico.sumOf { it.totalSeries }} séries")
                    }
                    items(estado.historico, key = { "sessao-${it.id}" }) { sessao ->
                        OutlinedCard(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(sessao.nomeTreino, style = MaterialTheme.typography.titleMedium)
                                Text(DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(sessao.finalizadoEm)))
                                Text("${sessao.totalExercicios} exercícios • ${sessao.totalSeries} séries")
                                Text("Duração: ${sessao.duracaoSegundos / 60} min ${sessao.duracaoSegundos % 60} s")
                            }
                        }
                    }
                }
            }
        }
    }
}
