package cl.sanaesencia.app.repository

import cl.sanaesencia.app.data.CitaDao
import cl.sanaesencia.app.data.CitaEntity
import cl.sanaesencia.app.data.model.CambioEstadoRequest
import cl.sanaesencia.app.data.model.CitaRemota
import cl.sanaesencia.app.data.model.CitaRequest
import cl.sanaesencia.app.data.model.ErrorRespuesta
import cl.sanaesencia.app.data.remote.CitaApiService
import cl.sanaesencia.app.data.remote.RetrofitInstance
import cl.sanaesencia.app.model.Cita
import cl.sanaesencia.app.model.EstadoCita
import cl.sanaesencia.app.model.Modalidad
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException

// Intermediario entre los ViewModels y las citas.
// Patrón: agendar y cambiar estado se hacen en ms-agenda (Retrofit), la respuesta se guarda en Room
// y las pantallas leen siempre de Room. Si el servidor falla, Retrofit lanza HttpException o
// IOException y cada ViewModel las captura con try-catch.
class CitaRepository(
    private val dao: CitaDao,
    // Por defecto usa el servicio real; en las pruebas se le puede pasar uno simulado (MockK)
    private val api: CitaApiService = RetrofitInstance.citasApi
) {

    // Convierte una fila de la tabla (Entity) en el modelo Cita
    private fun aCita(fila: CitaEntity): Cita {
        return Cita(
            fila.id, fila.correoPaciente, fila.nombrePaciente, fila.servicioId, fila.terapeutaId,
            fila.fecha, fila.hora, fila.modalidad, fila.box, fila.estado
        )
    }

    // Convierte lo que responde el servidor en una fila de Room (con el id del servidor)
    private fun aEntity(remota: CitaRemota): CitaEntity {
        return CitaEntity(
            id = remota.id.toInt(),
            correoPaciente = remota.correoPaciente,
            nombrePaciente = remota.nombrePaciente,
            servicioId = remota.servicioId.toInt(),
            terapeutaId = remota.terapeutaId.toInt(),
            fecha = remota.fecha,
            hora = remota.hora,
            modalidad = Modalidad.valueOf(remota.modalidad),
            box = remota.box ?: 0,
            estado = EstadoCita.valueOf(remota.estado ?: "AGENDADA")
        )
    }

    // Todas las citas del centro (leídas de Room)
    fun obtenerCitas(): Flow<List<Cita>> {
        return dao.obtenerTodas().map { filas -> filas.map { fila -> aCita(fila) } }
    }

    // Solo las citas de un profesional (la usa la agenda del terapeuta)
    fun obtenerPorTerapeuta(terapeutaId: Int): Flow<List<Cita>> {
        return obtenerCitas().map { citas -> citas.filter { it.terapeutaId == terapeutaId } }
    }

    // GET: trae todas las citas de ms-agenda y reemplaza la copia de Room
    suspend fun sincronizar() {
        val remotas = api.obtenerCitas()
        dao.borrarTodas()
        dao.guardarTodas(remotas.map { aEntity(it) })
    }

    // POST: agenda en el servidor (él asigna el box) y guarda la respuesta en Room.
    // Devuelve la cita como quedó en el servidor
    suspend fun agregar(cita: Cita, motivo: String = ""): Cita {
        val remota = api.agendar(
            CitaRequest(
                correoPaciente = cita.correoPaciente,
                nombrePaciente = cita.nombrePaciente,
                servicioId = cita.servicioId.toLong(),
                terapeutaId = cita.terapeutaId.toLong(),
                fecha = cita.fecha,
                hora = cita.hora,
                modalidad = cita.modalidad.name,
                motivo = motivo
            )
        )
        val fila = aEntity(remota)
        dao.guardar(fila)
        return aCita(fila)
    }

    // PUT: cambia el estado en el servidor y después en Room (cancelar o marcar como completada)
    suspend fun actualizarEstado(id: Int, estado: EstadoCita) {
        api.cambiarEstado(id.toLong(), CambioEstadoRequest(estado.name))
        dao.actualizarEstado(id, estado.name)
    }

    // Horas ocupadas según el servidor (para el paso de elegir hora)
    suspend fun horasOcupadas(fecha: String, terapeutaId: Int, modalidad: Modalidad): List<String> {
        return api.horasOcupadas(fecha, terapeutaId.toLong(), modalidad.name)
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