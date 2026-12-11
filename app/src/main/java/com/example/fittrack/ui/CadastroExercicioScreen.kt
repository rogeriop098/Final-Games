package com.example.fittrack.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fittrack.viewmodel.TreinoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CadastroExercicioScreen(treinoId: Int, viewModel: TreinoViewModel, onVoltar: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val treino = uiState.treinos.find { it.id == treinoId }
    var nome by rememberSaveable(treinoId) { mutableStateOf("") }
    var series by rememberSaveable(treinoId) { mutableStateOf("3") }
    var repeticoes by rememberSaveable(treinoId) { mutableStateOf("12") }
    var cargaKg by rememberSaveable(treinoId) { mutableStateOf("") }
    val editavel = !uiState.salvando && !uiState.salvo
    Scaffold(topBar = { TopAppBar(title = { Text("Cadastrar exercício") }) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextButton(onClick = onVoltar, enabled = !uiState.salvando) { Text("Voltar") }
            when {
                uiState.carregando -> CircularProgressIndicator()
                uiState.erro != null -> {
                    Text(uiState.erro ?: "Erro ao carregar treinos", color = MaterialTheme.colorScheme.error)
                    Button(onClick = viewModel::recarregar) { Text("Tentar novamente") }
                }
                treino == null -> Text("Treino não encontrado.")
                else -> {
                    Text(treino.nome, style = MaterialTheme.typography.titleLarge)
                    OutlinedTextField(nome, { nome = it }, Modifier.fillMaxWidth(), enabled = editavel,
                        label = { Text("Nome do exercício") }, singleLine = true)
                    OutlinedTextField(series, { series = it }, Modifier.fillMaxWidth(), enabled = editavel,
                        label = { Text("Séries") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    OutlinedTextField(repeticoes, { repeticoes = it }, Modifier.fillMaxWidth(), enabled = editavel,
                        label = { Text("Repetições") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    OutlinedTextField(cargaKg, { cargaKg = it }, Modifier.fillMaxWidth(), enabled = editavel,
                        label = { Text("Carga em kg (opcional)") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    uiState.erroAoSalvar?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    when {
                        uiState.salvando -> {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            Text("Salvando exercício...")
                        }
                        uiState.salvo -> {
                            Text("Exercício salvo com sucesso!", color = MaterialTheme.colorScheme.primary)
                            Button(onClick = onVoltar, modifier = Modifier.fillMaxWidth()) { Text("Voltar aos detalhes") }
                        }
                        else -> Button(
                            onClick = { viewModel.adicionarExercicio(treinoId, nome, series, repeticoes, cargaKg) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Salvar exercício") }
                    }
                }
            }
        }
    }
}
