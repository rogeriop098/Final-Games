package com.example.fittrack

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.fittrack.data.local.FitTrackDatabase
import com.example.fittrack.data.local.SessaoEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SessaoRoomTest {
    @Test fun migraBancoAntigoEPreservaTreinosESalvaHistorico() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val nome = "fittrack-migration-test.db"
        context.deleteDatabase(nome)
        try {
            context.openOrCreateDatabase(nome, 0, null).use { db ->
                db.execSQL("CREATE TABLE treinos (id INTEGER NOT NULL PRIMARY KEY, nome TEXT NOT NULL, grupoMuscular TEXT NOT NULL)")
                db.execSQL("CREATE TABLE exercicios (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, treinoId INTEGER NOT NULL, nome TEXT NOT NULL, series INTEGER NOT NULL, repeticoes INTEGER NOT NULL, cargaKg REAL, FOREIGN KEY(treinoId) REFERENCES treinos(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
                db.execSQL("CREATE INDEX index_exercicios_treinoId ON exercicios(treinoId)")
                db.execSQL("INSERT INTO treinos VALUES (1, 'Treino A', 'Peito')")
                db.execSQL("INSERT INTO exercicios VALUES (1, 1, 'Supino', 3, 12, NULL)")
                db.version = 1
            }
            val room = Room.databaseBuilder(context, FitTrackDatabase::class.java, nome)
                .addMigrations(FitTrackDatabase.MIGRATION_1_2).build()
            try {
                val dao = room.treinoDao()
                assertEquals("Treino A", dao.observarTreinos().first().single().nome)
                assertEquals("Supino", dao.observarExercicios().first().single().nome)
                val sessao = SessaoEntity("sessao-1", 1, "Treino A", 123L, 60L, 1, 3L)
                dao.inserirSessao(sessao)
                dao.inserirSessao(sessao)
                assertEquals(listOf(sessao), dao.observarSessoes().first())
            } finally { room.close() }
        } finally { context.deleteDatabase(nome) }
    }
}
