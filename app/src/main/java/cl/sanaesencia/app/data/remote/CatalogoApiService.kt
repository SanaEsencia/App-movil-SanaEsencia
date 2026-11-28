package cl.sanaesencia.app.data.remote

import cl.sanaesencia.app.data.model.ProductoRemoto
import cl.sanaesencia.app.data.model.PromocionRemota
import cl.sanaesencia.app.data.model.PromocionRequest
import cl.sanaesencia.app.data.model.ServicioRemoto
import cl.sanaesencia.app.data.model.TerapeutaRemoto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Endpoints del microservicio ms-catalogo, puerto 8083 (guía 14)
interface CatalogoApiService {

    @GET("api/servicios")
    suspend fun obtenerServicios(): List<ServicioRemoto>

    @GET("api/terapeutas")
    suspend fun obtenerTerapeutas(): List<TerapeutaRemoto>

    @GET("api/productos")
    suspend fun obtenerProductos(): List<ProductoRemoto>

    @GET("api/promociones")
    suspend fun obtenerPromociones(): List<PromocionRemota>

    // Responde 201, o 400 si los datos son inválidos y 409 si el título ya existe
    @POST("api/promociones")
    suspend fun crearPromocion(@Body datos: PromocionRequest): PromocionRemota

    @PUT("api/promociones/{id}")
    suspend fun actualizarPromocion(@Path("id") id: Long, @Body datos: PromocionRequest): PromocionRemota

    // Responde 204 sin contenido, por eso se usa Response<Unit>
    @DELETE("api/promociones/{id}")
    suspend fun eliminarPromocion(@Path("id") id: Long): Response<Unit>
}