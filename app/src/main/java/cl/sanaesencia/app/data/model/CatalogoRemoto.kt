package cl.sanaesencia.app.data.model

// Clases con la misma forma que el JSON de ms-catalogo (guía 14, como Post.kt).
// Los nombres de los campos deben ser iguales a los del backend para que Gson los convierta

data class ServicioRemoto(
    val id: Long,
    val nombre: String,
    val especialidad: String,
    val descripcion: String,
    val duracionMinutos: Int,
    val precio: Int,
    val modalidad: String,          // "PRESENCIAL", "ONLINE" o "AMBAS"
    val terapeutaIds: List<Long>
)

data class TerapeutaRemoto(
    val id: Long,
    val nombre: String,
    val especialidad: String,
    val descripcion: String?,
    val modalidad: String,
    val agendaDisponible: Boolean
)

data class ProductoRemoto(
    val id: Long,
    val nombre: String,
    val categoria: String,          // "KIT", "ROLL_ON" o "BRUMA"
    val descripcion: String?,
    val precio: Int,
    val stock: Int
)

data class PromocionRemota(
    val id: Long,
    val titulo: String,
    val descripcion: String,
    val descuento: Int,
    val segmento: String            // "Todos", "Inactivos" o "Nuevos"
)

// Lo que se envía para crear o editar una promoción (sin id)
data class PromocionRequest(
    val titulo: String,
    val descripcion: String,
    val descuento: Int,
    val segmento: String
)