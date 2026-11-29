package cl.sanaesencia.app.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Configuración de Retrofit para toda la app (guía 14)
object RetrofitInstance {

    // URL base de cada microservicio. 10.0.2.2 es el computador visto desde el emulador
    const val URL_USUARIOS = "http://10.0.2.2:8081/"
    const val URL_AGENDA = "http://10.0.2.2:8082/"
    const val URL_CATALOGO = "http://10.0.2.2:8083/"

    // URL base de las APIs externas (usan HTTPS)
    const val URL_CLIMA = "https://api.open-meteo.com/"
    const val URL_FERIADOS = "https://date.nager.at/"

    // Crea un Retrofit para la URL indicada, con Gson para convertir el JSON en objetos
    fun crear(baseUrl: String): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // Cada integrante agrega aquí su servicio, por ejemplo:
    val usuariosApi: UsuarioApiService by lazy {
        crear(URL_USUARIOS).create(UsuarioApiService::class.java)
    }
    //Api externa del clima
    val climaApi: ClimaApiService by lazy {
        crear(URL_CLIMA).create(ClimaApiService::class.java)
    }

    // Servicio del catálogo (servicios, profesionales, productos y promociones)
    val catalogoApi: CatalogoApiService by lazy {
        crear(URL_CATALOGO).create(CatalogoApiService::class.java)
    }

    // Servicio de la agenda (citas)
    val citasApi: CitaApiService by lazy {
        crear(URL_AGENDA).create(CitaApiService::class.java)
    }

    // API externa de feriados de Chile (Nager.Date)
    val feriadosApi: FeriadoApiService by lazy {
        crear(URL_FERIADOS).create(FeriadoApiService::class.java)
    }

    // val usuariosApi: UsuarioApiService by lazy { crear(URL_USUARIOS).create(UsuarioApiService::class.java) }
}