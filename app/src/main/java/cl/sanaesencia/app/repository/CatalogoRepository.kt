package cl.sanaesencia.app.repository

import cl.sanaesencia.app.data.CatalogoDao
import cl.sanaesencia.app.data.ProductoEntity
import cl.sanaesencia.app.data.ServicioEntity
import cl.sanaesencia.app.data.TerapeutaEntity
import cl.sanaesencia.app.data.remote.CatalogoApiService
import cl.sanaesencia.app.data.remote.RetrofitInstance
import cl.sanaesencia.app.model.CategoriaProducto
import cl.sanaesencia.app.model.Modalidad
import cl.sanaesencia.app.model.Producto
import cl.sanaesencia.app.model.Servicio
import cl.sanaesencia.app.model.Terapeuta
import retrofit2.HttpException
import java.io.IOException

// Catálogo del centro: servicios, profesionales y productos.
// Patrón: pide los datos a ms-catalogo (Retrofit), los guarda en Room y la app lee la copia de Room.
// Si no hay conexión, se usa lo que ya estaba guardado en Room.
class CatalogoRepository(
    // Por defecto usa el servicio real; en las pruebas se le puede pasar uno simulado (MockK)
    private val api: CatalogoApiService = RetrofitInstance.catalogoApi
) {

    companion object {
        // DAO de Room. Se conecta una sola vez al abrir la app (MainActivity).
        // En las vistas previas y pruebas queda en null y se usan los datos de respaldo
        private var dao: CatalogoDao? = null

        fun conectarBaseDeDatos(catalogoDao: CatalogoDao) {
            dao = catalogoDao
        }

        // Copia en memoria que usan todas las pantallas (catálogo, agenda, terapeuta).
        // Parte con datos de respaldo (los de la EP2) por si es la primera vez y no hay internet,
        // y se reemplaza con lo que hay en Room después de sincronizar
        private var servicios: List<Servicio> = ServicioRepository().obtenerServicios()

        private var terapeutas: List<Terapeuta> = listOf(
            Terapeuta(1, "Ps. Camila Rojas", "Psicología", "Psicóloga infanto juvenil, trabaja con niños y adolescentes.", Modalidad.AMBAS, false),
            Terapeuta(2, "Ps. Matías Soto", "Psicología", "Psicólogo de adultos y adolescentes con enfoque integrativo.", Modalidad.AMBAS, true),
            Terapeuta(3, "Fga. Valentina Muñoz", "Fonoaudiología", "Fonoaudióloga especialista en lenguaje infantil.", Modalidad.PRESENCIAL, true),
            Terapeuta(4, "T.O. Javiera Pizarro", "Terapia ocupacional", "Terapeuta ocupacional, integración sensorial y autonomía.", Modalidad.PRESENCIAL, true),
            Terapeuta(5, "Ter. Francisca Vera", "Terapias integrativas", "Terapeuta floral y de aromaterapia.", Modalidad.AMBAS, true)
        )

        private var productos: List<Producto> = listOf(
            Producto(1, "Kit Calma", CategoriaProducto.KIT, "Roll-on, bruma y esencia floral para momentos de ansiedad.", 18990, 12),
            Producto(2, "Kit Sueño", CategoriaProducto.KIT, "Bruma para almohada y roll-on de lavanda.", 16990, 8),
            Producto(3, "Roll-on Lavanda", CategoriaProducto.ROLL_ON, "Aceite esencial de lavanda para aplicar en las muñecas.", 6990, 25),
            Producto(4, "Roll-on Cítrico", CategoriaProducto.ROLL_ON, "Mezcla de naranja y limón para empezar el día.", 6990, 0),
            Producto(5, "Bruma Almohada", CategoriaProducto.BRUMA, "Bruma de manzanilla y lavanda para antes de dormir.", 8990, 15),
            Producto(6, "Bruma Eucalipto", CategoriaProducto.BRUMA, "Bruma ambiental de eucalipto para el hogar.", 8490, 10)
        )
    }

    // true si el repositorio ya está conectado a Room (en la app real siempre)
    fun tieneBaseDeDatos(): Boolean = dao != null

    // Pide el catálogo al servidor y lo guarda en Room.
    // Devuelve null si todo salió bien, o un aviso para mostrar en pantalla si falló
    suspend fun sincronizar(): String? {
        val baseLocal = dao ?: return null
        try {
            val serviciosRemotos = api.obtenerServicios()
            val terapeutasRemotos = api.obtenerTerapeutas()
            val productosRemotos = api.obtenerProductos()

            // Se borra la copia vieja y se guarda la nueva
            baseLocal.borrarServicios()
            baseLocal.guardarServicios(serviciosRemotos.map {
                ServicioEntity(
                    id = it.id.toInt(),
                    nombre = it.nombre,
                    especialidad = it.especialidad,
                    descripcion = it.descripcion,
                    duracionMinutos = it.duracionMinutos,
                    precio = it.precio,
                    modalidad = Modalidad.valueOf(it.modalidad),
                    terapeutaIds = it.terapeutaIds.joinToString(",")
                )
            })
            baseLocal.borrarTerapeutas()
            baseLocal.guardarTerapeutas(terapeutasRemotos.map {
                TerapeutaEntity(
                    id = it.id.toInt(),
                    nombre = it.nombre,
                    especialidad = it.especialidad,
                    descripcion = it.descripcion ?: "",
                    modalidad = Modalidad.valueOf(it.modalidad),
                    agendaDisponible = it.agendaDisponible
                )
            })
            baseLocal.borrarProductos()
            baseLocal.guardarProductos(productosRemotos.map {
                ProductoEntity(
                    id = it.id.toInt(),
                    nombre = it.nombre,
                    categoria = CategoriaProducto.valueOf(it.categoria),
                    descripcion = it.descripcion ?: "",
                    precio = it.precio,
                    stock = it.stock
                )
            })
            cargarDesdeRoom(baseLocal)
            return null
        } catch (e: IOException) {
            // Sin internet o ms-catalogo apagado: se muestra lo que hay guardado
            cargarDesdeRoom(baseLocal)
            return "Sin conexión con el servidor. Se muestra el catálogo guardado en el teléfono"
        } catch (e: HttpException) {
            // El servidor respondió con error (4xx o 5xx)
            cargarDesdeRoom(baseLocal)
            return "El servidor respondió con un error (${e.code()}). Se muestra el catálogo guardado"
        }
    }

    // Lee las tablas de Room y actualiza la copia en memoria.
    // Si una tabla está vacía (primera vez sin internet) se mantienen los datos de respaldo
    private suspend fun cargarDesdeRoom(baseLocal: CatalogoDao) {
        val filasServicios = baseLocal.obtenerServicios()
        if (filasServicios.isNotEmpty()) {
            servicios = filasServicios.map {
                Servicio(
                    id = it.id,
                    nombre = it.nombre,
                    especialidad = it.especialidad,
                    descripcion = it.descripcion,
                    duracionMinutos = it.duracionMinutos,
                    precio = it.precio,
                    modalidad = it.modalidad,
                    // "1,2" -> [1, 2]
                    terapeutaIds = it.terapeutaIds.split(",").mapNotNull { id -> id.trim().toIntOrNull() }
                )
            }
        }
        val filasTerapeutas = baseLocal.obtenerTerapeutas()
        if (filasTerapeutas.isNotEmpty()) {
            terapeutas = filasTerapeutas.map {
                Terapeuta(it.id, it.nombre, it.especialidad, it.descripcion, it.modalidad, it.agendaDisponible)
            }
        }
        val filasProductos = baseLocal.obtenerProductos()
        if (filasProductos.isNotEmpty()) {
            productos = filasProductos.map {
                Producto(it.id, it.nombre, it.categoria, it.descripcion, it.precio, it.stock)
            }
        }
    }

    // ---------- Igual que antes: las usan el catálogo, la agenda y el panel del terapeuta ----------

    fun obtenerServicios(): List<Servicio> = servicios

    fun obtenerTerapeutas(): List<Terapeuta> = terapeutas

    fun obtenerProductos(): List<Producto> = productos

    // Busca un servicio por su id. Devuelve null si no existe.
    fun buscarServicio(id: Int): Servicio? = servicios.firstOrNull { it.id == id }

    // Busca un profesional por su id. Devuelve null si no existe.
    fun buscarTerapeuta(id: Int): Terapeuta? = terapeutas.firstOrNull { it.id == id }

    // Profesionales que atienden un servicio y tienen la agenda abierta (los que se pueden elegir al agendar)
    fun terapeutasDeServicio(servicio: Servicio): List<Terapeuta> =
        terapeutas.filter { servicio.terapeutaIds.contains(it.id) && it.agendaDisponible }
}