package cl.sanaesencia.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import cl.sanaesencia.app.model.CategoriaProducto
import cl.sanaesencia.app.model.Modalidad

// Tablas de Room con la copia del catálogo que viene de ms-catalogo.
// El id NO es autoGenerate: se usa el mismo id que tiene el servidor

// Tabla "servicios"
@Entity(tableName = "servicios")
data class ServicioEntity(
    @PrimaryKey val id: Int,
    val nombre: String,
    val especialidad: String,
    val descripcion: String,
    val duracionMinutos: Int,
    val precio: Int,
    val modalidad: Modalidad,
    // Room no guarda listas, por eso los ids van como texto: "1,2"
    val terapeutaIds: String
)

// Tabla "terapeutas"
@Entity(tableName = "terapeutas")
data class TerapeutaEntity(
    @PrimaryKey val id: Int,
    val nombre: String,
    val especialidad: String,
    val descripcion: String,
    val modalidad: Modalidad,
    val agendaDisponible: Boolean
)

// Tabla "productos"
@Entity(tableName = "productos")
data class ProductoEntity(
    @PrimaryKey val id: Int,
    val nombre: String,
    val categoria: CategoriaProducto,
    val descripcion: String,
    val precio: Int,
    val stock: Int
)