package cl.sanaesencia.app.repository

import cl.sanaesencia.app.data.model.ClimaActual
import cl.sanaesencia.app.data.remote.ClimaApiService
import cl.sanaesencia.app.data.remote.RetrofitInstance

// Pide el clima a la API externa. En las pruebas se le puede pasar un servicio simulado (MockK)
class ClimaRepository(private val api: ClimaApiService = RetrofitInstance.climaApi) {

    suspend fun obtenerClima(): ClimaActual {
        return api.obtenerClima().current
    }
}