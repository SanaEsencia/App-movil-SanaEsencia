package cl.sanaesencia.app.repository

import cl.sanaesencia.app.data.remote.FeriadoApiService
import cl.sanaesencia.app.data.remote.RetrofitInstance
import cl.sanaesencia.app.logic.Fechas
import java.time.LocalDate

// Pide los feriados a la API externa y los deja con el formato de fecha de la agenda ("dd/MM/yyyy").
// No se guardan en Room ni se mezclan con ms-agenda: solo sirven para bloquear fechas en el formulario.
class FeriadoRepository(
    // Por defecto usa la API real; en las pruebas se le pasa una simulada (MockK)
    private val api: FeriadoApiService = RetrofitInstance.feriadosApi
) {

    // Feriados entre dos fechas: "dd/MM/yyyy" -> nombre del feriado.
    // Las fechas para agendar pueden cruzar de un año a otro (diciembre a enero), por eso se pide cada año
    suspend fun feriadosEntre(desde: LocalDate, hasta: LocalDate): Map<String, String> {
        val resultado = mutableMapOf<String, String>()
        for (anio in desde.year..hasta.year) {
            val feriados = api.obtenerFeriados(anio)
            for (feriado in feriados) {
                val dia = LocalDate.parse(feriado.date)
                if (!dia.isBefore(desde) && !dia.isAfter(hasta)) {
                    resultado[Fechas.formatear(dia)] = feriado.localName
                }
            }
        }
        return resultado
    }
}
