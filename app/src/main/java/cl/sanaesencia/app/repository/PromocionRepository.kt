package cl.sanaesencia.app.repository

import cl.sanaesencia.app.data.PromocionDao
import cl.sanaesencia.app.data.PromocionEntity
import cl.sanaesencia.app.data.model.ErrorRespuesta
import cl.sanaesencia.app.data.model.PromocionRemota
import cl.sanaesencia.app.data.model.PromocionRequest
import cl.sanaesencia.app.data.remote.CatalogoApiService
import cl.sanaesencia.app.data.remote.RetrofitInstance
import cl.sanaesencia.app.model.Promocion
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException

// Intermediario entre el AdminViewModel y las promociones.
// Crear, editar y eliminar se hacen en ms-catalogo (Retrofit) y la respuesta se guarda en Room.
// La pantalla siempre lee de Room, así funciona aunque no haya conexión.
// Si el servidor falla, Retrofit lanza HttpException o IOException y el ViewModel las captura.
class PromocionRepository(
    private val dao: PromocionDao,
    // Por defecto usa el servicio real; en las pruebas se le pasa uno simulado (MockK)
    private val api: CatalogoApiService = RetrofitInstance.catalogoApi
) {

    // Convierte lo que responde el servidor en una fila de Room
    private fun aEntity(remota: PromocionRemota): PromocionEntity {
        return PromocionEntity(
            id = remota.id.toInt(),
            titulo = remota.titulo,
            descripcion = remota.descripcion,
            descuento = remota.descuento,
            segmento = remota.segmento
        )
    }

    // Convierte cada fila de la tabla (Entity) en el modelo Promocion
    fun obtenerPromociones(): Flow<List<Promocion>> {
        return dao.obtenerTodas().map { filas ->
            filas.map { fila ->
                Promocion(fila.id, fila.titulo, fila.descripcion, fila.descuento, fila.segmento)
            }
        }
    }

    // Trae todas las promociones del servidor y reemplaza la copia de Room
    suspend fun sincronizar() {
        val remotas = api.obtenerPromociones()
        dao.borrarTodas()
        dao.guardarTodas(remotas.map { aEntity(it) })
    }

    // POST: crea en el servidor y guarda en Room la promoción con el id que puso el servidor
    suspend fun crear(titulo: String, descripcion: String, descuento: Int, segmento: String) {
        val remota = api.crearPromocion(PromocionRequest(titulo, descripcion, descuento, segmento))
        dao.guardar(aEntity(remota))
    }

    // PUT: edita en el servidor y reemplaza la fila en Room
    suspend fun actualizar(id: Int, titulo: String, descripcion: String, descuento: Int, segmento: String) {
        val remota = api.actualizarPromocion(id.toLong(), PromocionRequest(titulo, descripcion, descuento, segmento))
        dao.guardar(aEntity(remota))
    }

    // DELETE: responde 204 sin contenido. Como devuelve Response<Unit>, Retrofit no lanza
    // la excepción solo, por eso se revisa isSuccessful y se lanza a mano
    suspend fun eliminar(id: Int) {
        val respuesta = api.eliminarPromocion(id.toLong())
        if (!respuesta.isSuccessful) {
            throw HttpException(respuesta)
        }
        dao.borrar(id)
    }

    // Saca el texto "mensaje" del error que envía el servidor: { "mensaje": "..." }
    fun mensajeDeError(error: HttpException): String? {
        val cuerpo = error.response()?.errorBody()?.string() ?: return null
        return try {
            Gson().fromJson(cuerpo, ErrorRespuesta::class.java).mensaje
        } catch (e: Exception) {
            null
        }
    }
}