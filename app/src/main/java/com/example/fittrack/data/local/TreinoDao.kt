package com.example.fittrack.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TreinoDao {

    @Query("SELECT * FROM sessoes ORDER BY finalizadoEm DESC, id DESC")
    fun observarSessoes(): Flow<List<SessaoEntity>>

    // O ID único impede duplicação da sessão em uma eventual repetição do salvamento.
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun inserirSessao(sessao: SessaoEntity)


    @Query("SELECT * FROM treinos ORDER BY id")
    fun observarTreinos(): Flow<List<TreinoEntity>>

    @Query("SELECT * FROM exercicios ORDER BY id")
    fun observarExercicios(): Flow<List<ExercicioEntity>>

    @Query("SELECT COUNT(*) FROM treinos")
    suspend fun contarTreinos(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun inserirTreinos(treinos: List<TreinoEntity>)

    @Insert
    suspend fun inserirExercicios(
        exercicios: List<ExercicioEntity>
    )

    @Insert
    suspend fun inserirExercicio(
        exercicio: ExercicioEntity
    )
}