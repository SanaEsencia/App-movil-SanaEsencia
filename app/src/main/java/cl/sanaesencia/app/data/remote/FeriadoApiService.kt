package cl.sanaesencia.app.data.remote

import cl.sanaesencia.app.data.model.Feriado
import retrofit2.http.GET
import retrofit2.http.Path

// API externa de feriados de Chile (https://date.nager.at), no necesita clave
interface FeriadoApiService {

    // GET api/v3/PublicHolidays/2026/CL -> lista de feriados de ese año
    @GET("api/v3/PublicHolidays/{anio}/CL")
    suspend fun obtenerFeriados(@Path("anio") anio: Int): List<Feriado>
}
