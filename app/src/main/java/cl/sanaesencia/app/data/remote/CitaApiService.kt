package cl.sanaesencia.app.data.remote

import cl.sanaesencia.app.data.model.CambioEstadoRequest
import cl.sanaesencia.app.data.model.CitaRemota
import cl.sanaesencia.app.data.model.CitaRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Endpoints del microservicio ms-agenda, puerto 8082 (guía 14)
interface CitaApiService {

    // Todas las citas del centro (administración y sincronización)
    @GET("api/citas")
    suspend fun obtenerCitas(): List<CitaRemota>

    // Citas de un paciente: GET /api/citas?correo=...
    @GET("api/citas")
    suspend fun obtenerPorCorreo(@Query("correo") correo: String): List<CitaRemota>

    // Citas de un profesional: GET /api/citas?terapeutaId=...
    @GET("api/citas")
    suspend fun obtenerPorTerapeuta(@Query("terapeutaId") terapeutaId: Long): List<CitaRemota>

    // Horas que ya no se pueden tomar ese día: ["10:00", "11:00"]
    @GET("api/citas/ocupadas")
    suspend fun horasOcupadas(
        @Query("fecha") fecha: String,
        @Query("terapeutaId") terapeutaId: Long,
        @Query("modalidad") modalidad: String
    ): List<String>

    // Responde 201 con la cita (el servidor asigna el box), 400 o 409 si está ocupado
    @POST("api/citas")
    suspend fun agendar(@Body datos: CitaRequest): CitaRemota

    // Cancelar o marcar como completada
    @PUT("api/citas/{id}/estado")
    suspend fun cambiarEstado(@Path("id") id: Long, @Body datos: CambioEstadoRequest): CitaRemota
}