package cl.sanaesencia.app.data.model

// Un feriado de la API pública Nager.Date (guía 14). Solo se usan los campos que necesita la app.
// JSON: { "date": "2026-12-08", "localName": "Inmaculada Concepción", ... }
data class Feriado(
    val date: String,       // "yyyy-MM-dd"
    val localName: String   // nombre del feriado en español
)
