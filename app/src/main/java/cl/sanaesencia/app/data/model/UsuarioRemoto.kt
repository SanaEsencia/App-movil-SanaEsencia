package cl.sanaesencia.app.data.model

// Clases con la misma forma que el JSON de ms-usuarios (guía 14, como Post.kt).
// Gson convierte el JSON usando los nombres de los campos, por eso deben ser iguales a los del backend.

// Lo que responde el servidor al hacer login, registro o consultar un usuario
data class UsuarioRemoto(
    val id: Long,
    val nombre: String,
    val correo: String,
    val telefono: String,
    val rol: String,           // "PACIENTE", "TERAPEUTA" o "ADMIN"
    val terapeutaId: Int
)

// Lo que se envía para iniciar sesión
data class LoginRequest(
    val correo: String,
    val clave: String
)

// Lo que se envía para registrar un paciente nuevo
data class RegistroRequest(
    val nombre: String,
    val correo: String,
    val clave: String,
    val telefono: String
)

// Lo que se envía para editar el perfil
data class ActualizarUsuarioRequest(
    val nombre: String,
    val telefono: String
)

// Forma de los errores del servidor: { "mensaje": "..." }
data class ErrorRespuesta(
    val mensaje: String?
)