package com.example.fittrack.data

import com.example.fittrack.data.local.ExercicioEntity
import com.example.fittrack.data.local.SessaoEntity
import android.content.Context
import androidx.room.withTransaction
import com.example.fittrack.data.local.FitTrackDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString
import com.example.fittrack.data.local.TreinoEntity
import com.example.fittrack.model.Exercicio
import com.example.fittrack.model.Treino
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class FitTrackRepository(
    private val database: FitTrackDatabase,
    context: Context
) {
    private val dao = database.treinoDao()
    private val appContext = context.applicationContext

    fun observarSessoes(): Flow<List<SessaoEntity>> = dao.observarSessoes()

    suspend fun salvarSessao(sessao: SessaoEntity) = dao.inserirSessao(sessao)

    fun observarTreinos(): Flow<List<Treino>> {
        return combine(
            dao.observarTreinos(),
            dao.observarExercicios()
        ) { treinos, exercicios ->
            treinos.map { treino ->
                treino.toModel(
                    exercicios.filter {
                        it.treinoId == treino.id
                    }
                )
            }
        }
    }

    // A leitura do arquivo e a desserialização são feitas fora da thread da interface.
    suspend fun inicializarMocks() = withContext(Dispatchers.IO) {
        database.withTransaction {
            if (dao.contarTreinos() == 0) {
                val texto = appContext.assets.open("treinos_iniciais.json")
                    .bufferedReader().use { it.readText() }
                val treinos = Json.decodeFromString<List<Treino>>(texto)
                dao.inserirTreinos(treinos.map {
                    TreinoEntity(it.id, it.nome, it.grupoMuscular)
                })
                dao.inserirExercicios(treinos.flatMap { treino ->
                    treino.exercicios.map { exercicio ->
                        ExercicioEntity(
                            treinoId = treino.id,
                            nome = exercicio.nome,
                            series = exercicio.series,
                            repeticoes = exercicio.repeticoes,
                            cargaKg = exercicio.cargaKg
                        )
                    }
                })
            }
        }
    }

    suspend fun adicionarExercicio(
        treinoId: Int,
        nome: String,
        series: Int,
        repeticoes: Int,
        cargaKg: Double?
    ) {
        dao.inserirExercicio(
            ExercicioEntity(
                treinoId = treinoId,
                nome = nome,
                series = series,
                repeticoes = repeticoes,
                cargaKg = cargaKg
            )
        )
    }

    private fun TreinoEntity.toModel(
        exercicios: List<ExercicioEntity>
    ): Treino {
        return Treino(
            id = id,
            nome = nome,
            grupoMuscular = grupoMuscular,
            exercicios = exercicios.map {
                Exercicio(
                    id = it.id,
                    nome = it.nome,
                    series = it.series,
                    repeticoes = it.repeticoes,
                    cargaKg = it.cargaKg
                )
            }
        )
    }
}
