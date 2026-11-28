package cl.sanaesencia.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabla "promociones" de la base de datos (Room). Las crea Administración.
@Entity(tableName = "promociones")
data class PromocionEntity(
    // Ahora el id lo pone el servidor (ms-catalogo), por eso ya no es autoGenerate
    @PrimaryKey val id: Int = 0,
    val titulo: String,
    val descripcion: String,
    // Porcentaje de descuento, por ejemplo 20
    val descuento: Int,
    // "Todos", "Inactivos" o "Nuevos"
    val segmento: String
)