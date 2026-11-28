package cl.sanaesencia.app.data.model

// Clases con la misma forma que el JSON de Open-Meteo (API externa del clima).
// Solo se declaran los campos que usa la app: Gson ignora los demás.

data class ClimaRemoto(
    val current: ClimaActual
)

data class ClimaActual(
    val temperature_2m: Double, // temperatura en °C
    val weather_code: Int       // código del estado del cielo (0 = despejado, 61 = lluvia...)
)