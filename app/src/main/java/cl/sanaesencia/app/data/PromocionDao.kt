package cl.sanaesencia.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// Acciones que se pueden hacer con la tabla de promociones
@Dao
interface PromocionDao {

    // Guarda una promoción nueva
    @Insert
    suspend fun insertar(promocion: PromocionEntity)

    // Guarda o reemplaza la promoción que respondió el servidor (crear y editar)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(promocion: PromocionEntity)

    // Guarda la lista completa que viene del servidor
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarTodas(promociones: List<PromocionEntity>)

    @Query("DELETE FROM promociones WHERE id = :id")
    suspend fun borrar(id: Int)

    @Query("DELETE FROM promociones")
    suspend fun borrarTodas()

    // Todas las promociones, la más nueva primero.
    // Es un Flow: si cambia la tabla, la lista se actualiza sola en la pantalla
    @Query("SELECT * FROM promociones ORDER BY id DESC")
    fun obtenerTodas(): Flow<List<PromocionEntity>>
}