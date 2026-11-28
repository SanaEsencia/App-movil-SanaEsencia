package cl.sanaesencia.app.model

// Lo que se escribe en el formulario de promociones (patrón guía 11)
data class PromocionUiState(
    val titulo: String = "",
    val descripcion: String = "",
    // Se guarda como texto porque viene de un campo; se convierte a número al guardar
    val descuento: String = "",
    // "Todos", "Inactivos" o "Nuevos" ("" = no elegido)
    val segmento: String = "",
    // true = se ve el formulario, false = se ve la lista de promociones
    val mostrarFormulario: Boolean = false,
    // null = promoción nueva; con número = se está editando esa promoción
    val idEditando: Int? = null,
    // true mientras se espera la respuesta del servidor
    val cargando: Boolean = false,
    // Mensaje verde después de guardar o eliminar (null = no se muestra)
    val mensajeExito: String? = null,
    // Mensaje rojo si el servidor falló o no hay conexión (null = no se muestra)
    val mensajeError: String? = null,
    val errores: PromocionErrores = PromocionErrores()
) {
    companion object {
        // Opciones de segmento para los botones
        val SEGMENTOS = listOf("Todos", "Inactivos", "Nuevos")
    }
}

// Error de cada campo del formulario (null = sin error)
data class PromocionErrores(
    val titulo: String? = null,
    val descripcion: String? = null,
    val descuento: String? = null,
    val segmento: String? = null
)