package cl.sanaesencia.app.data.remote

import cl.sanaesencia.app.data.model.ActualizarUsuarioRequest
import cl.sanaesencia.app.data.model.LoginRequest
import cl.sanaesencia.app.data.model.RegistroRequest
import cl.sanaesencia.app.data.model.UsuarioRemoto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Endpoints del microservicio ms-usuarios (guía 14, como ApiService.kt)
interface UsuarioApiService {

    // Lista de todos los usuarios
    @GET("api/usuarios")
    suspend fun obtenerUsuarios(): List<UsuarioRemoto>

    // Un usuario por su id
    @GET("api/usuarios/{id}")
    suspend fun obtenerUsuario(@Path("id") id: Long): UsuarioRemoto

    // Registro de un paciente nuevo (responde 201, o 409 si el correo ya existe)
    @POST("api/usuarios")
    suspend fun registrar(@Body datos: RegistroRequest): UsuarioRemoto

    // Inicio de sesión (responde 401 si el correo o la clave no coinciden)
    @POST("api/usuarios/login")
    suspend fun login(@Body datos: LoginRequest): UsuarioRemoto

    // Edición del perfil
    @PUT("api/usuarios/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body datos: ActualizarUsuarioRequest): UsuarioRemoto

    // Eliminar usuario (responde 204 sin contenido, por eso se usa Response<Unit>)
    @DELETE("api/usuarios/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>
}