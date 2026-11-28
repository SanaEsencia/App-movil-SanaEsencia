package cl.sanaesencia.app.data.model

// Clases con la misma forma que el JSON de ms-agenda (guía 14)

// Lo que responde el servidor por cada cita
data class CitaRemota(
    val id: Long,
    val correoPaciente: String,
    val nombrePaciente: String,
    val servicioId: Long,
    val terapeutaId: Long,
    val fecha: String,              // "dd/MM/yyyy"
    val hora: String,               // "HH:mm"
    val modalidad: String,          // "PRESENCIAL" u "ONLINE"
    val box: Int?,                  // lo asigna el servidor, 0 si es online
    val estado: String?,            // "AGENDADA", "COMPLETADA" o "CANCELADA"
    val motivo: String?
)

// Lo que se envía para agendar (sin id, box ni estado: los pone el servidor)
data class CitaRequest(
    val correoPaciente: String,
    val nombrePaciente: String,
    val servicioId: Long,
    val terapeutaId: Long,
    val fecha: String,
    val hora: String,
    val modalidad: String,
    val motivo: String
)

// Lo que se envía para cambiar el estado: { "estado": "CANCELADA" }
data class CambioEstadoRequest(
    val estado: String
)