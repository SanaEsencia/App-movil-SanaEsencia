package cl.sanaesencia.app.model

// Lo que muestra el Inicio sobre el clima
data class ClimaUiState(
    val cargando: Boolean = true,
    // null = todavía no hay datos
    val temperatura: Double? = null,
    val descripcion: String = "",
    // null = sin error
    val error: String? = null
)