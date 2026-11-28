package cl.sanaesencia.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

// Acciones sobre las tablas del catálogo (servicios, terapeutas y productos)
@Dao
interface CatalogoDao {

    // ---------- Leer (lo que muestra la pantalla) ----------

    @Query("SELECT * FROM servicios ORDER BY id")
    suspend fun obtenerServicios(): List<ServicioEntity>

    @Query("SELECT * FROM terapeutas ORDER BY id")
    suspend fun obtenerTerapeutas(): List<TerapeutaEntity>

    @Query("SELECT * FROM productos ORDER BY id")
    suspend fun obtenerProductos(): List<ProductoEntity>

    // ---------- Guardar lo que respondió el servidor ----------
    // REPLACE: si ya existe una fila con ese id, la reemplaza (así se actualiza)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarServicios(servicios: List<ServicioEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarTerapeutas(terapeutas: List<TerapeutaEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarProductos(productos: List<ProductoEntity>)

    // ---------- Borrar la copia vieja antes de guardar la nueva ----------

    @Query("DELETE FROM servicios")
    suspend fun borrarServicios()

    @Query("DELETE FROM terapeutas")
    suspend fun borrarTerapeutas()

    @Query("DELETE FROM productos")
    suspend fun borrarProductos()
}