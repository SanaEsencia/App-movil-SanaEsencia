package cl.sanaesencia.app.data.remote

import cl.sanaesencia.app.data.model.ClimaRemoto
import retrofit2.http.GET

// API externa Open-Meteo: no necesita clave y solo se consulta
interface ClimaApiService {

    // Clima actual de Los Vilos (latitud y longitud fijas)
    @GET("v1/forecast?latitude=-31.91&longitude=-71.51&current=temperature_2m,weather_code")
    suspend fun obtenerClima(): ClimaRemoto
}