package cl.sanaesencia.app.repository

import cl.sanaesencia.app.data.SesionDataStore
import cl.sanaesencia.app.data.UsuarioDao
import cl.sanaesencia.app.data.UsuarioEntity
import cl.sanaesencia.app.data.model.ActualizarUsuarioRequest
import cl.sanaesencia.app.data.model.ErrorRespuesta
import cl.sanaesencia.app.data.model.LoginRequest
import cl.sanaesencia.app.data.model.RegistroRequest
import cl.sanaesencia.app.data.model.UsuarioRemoto
import cl.sanaesencia.app.data.remote.RetrofitInstance
import cl.sanaesencia.app.data.remote.UsuarioApiService
import cl.sanaesencia.app.model.Rol
import cl.sanaesencia.app.model.Usuario
import com.google.gson.Gson
import kotlinx.coroutines.flow.first
import retrofit2.HttpException

// Intermediario entre los ViewModel y los datos de usuarios:
// el servidor (ms-usuarios con Retrofit), la copia local en Room y la sesión en DataStore
class UsuarioRepository(
    private val dao: UsuarioDao,
    private val sesion: SesionDataStore,
    // Por defecto usa el servicio real; en las pruebas se le puede pasar uno simulado (MockK)
    private val api: UsuarioApiService = RetrofitInstance.usuariosApi
) {

    // Convierte lo que responde el servidor en el Usuario de la app.
    // La clave queda vacía: ya no se guarda en el teléfono, vive cifrada en el servidor
    private fun aUsuario(remoto: UsuarioRemoto): Usuario {
        return Usuario(
            nombre = remoto.nombre,
            correo = remoto.correo,
            clave = "",
            telefono = remoto.telefono,
            rol = Rol.valueOf(remoto.rol),
            terapeutaId = remoto.terapeutaId,
            id = remoto.id.toInt()
        )
    }

    // Guarda (o reemplaza) la copia local del usuario en Room
    private suspend fun guardarCopiaLocal(usuario: Usuario) {
        dao.guardar(
            UsuarioEntity(
                id = usuario.id,
                nombre = usuario.nombre,
                correo = usuario.correo,
                clave = "",
                telefono = usuario.telefono,
                rol = usuario.rol,
                terapeutaId = usuario.terapeutaId
            )
        )
    }

    // Login en el servidor. Si responde bien, guarda la copia local y la sesión.
    // Si falla, Retrofit lanza HttpException (por ejemplo 401) o IOException (sin conexión)
    // y el ViewModel la captura con try-catch para mostrar el mensaje
    suspend fun login(correo: String, clave: String): Usuario {
        val remoto = api.login(LoginRequest(correo.trim().lowercase(), clave))
        val usuario = aUsuario(remoto)
        guardarCopiaLocal(usuario)
        sesion.guardarSesion(usuario.correo)
        return usuario
    }

    // Registro en el servidor (siempre como paciente). Despues el paciente entra desde el login
    suspend fun registrar(nombre: String, correo: String, telefono: String, clave: String): Usuario {
        val remoto = api.registrar(
            RegistroRequest(
                nombre = nombre.trim(),
                correo = correo.trim().lowercase(),
                clave = clave,
                telefono = telefono.trim()
            )
        )
        val usuario = aUsuario(remoto)
        guardarCopiaLocal(usuario)

        return usuario
    }

    // Edita nombre y teléfono en el servidor y actualiza la copia local
    suspend fun actualizarPerfil(id: Int, nombre: String, telefono: String): Usuario {
        val remoto = api.actualizar(id.toLong(), ActualizarUsuarioRequest(nombre.trim(), telefono.trim()))
        val usuario = aUsuario(remoto)
        guardarCopiaLocal(usuario)
        return usuario
    }

    suspend fun cerrarSesion() {
        sesion.cerrarSesion()
    }

    // Usuario con sesión iniciada. Se lee de la copia en Room, así funciona sin internet
    suspend fun usuarioEnSesion(): Usuario? {
        val correo = sesion.obtenerSesion().first()
        if (correo.isBlank()) {
            return null
        }
        val fila = dao.buscarPorCorreo(correo) ?: return null
        return Usuario(fila.nombre, fila.correo, fila.clave, fila.telefono, fila.rol, fila.terapeutaId, fila.id)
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