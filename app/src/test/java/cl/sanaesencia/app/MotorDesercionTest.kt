package cl.sanaesencia.app

import cl.sanaesencia.app.logic.MotorDesercion
import cl.sanaesencia.app.model.Cita
import cl.sanaesencia.app.model.EstadoCita
import cl.sanaesencia.app.model.Modalidad
import cl.sanaesencia.app.model.NivelRiesgo
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import java.time.LocalDate

// Pruebas de la regla de deserción con Kotest (guía 15). No necesita mocks: es pura lógica
class MotorDesercionTest : StringSpec({

    // Fecha fija para que la prueba dé siempre lo mismo
    val hoy = LocalDate.of(2026, 11, 28)

    // Crea una cita de prueba; solo cambian los datos que importan en cada caso
    fun cita(correo: String, fecha: String, estado: EstadoCita) =
        Cita(0, correo, "Paciente $correo", 1, 2, fecha, "10:00", Modalidad.PRESENCIAL, 1, estado)

    "pocas sesiones, mas de 21 dias sin venir y sin cita futura es riesgo ALTO" {
        MotorDesercion.nivel(sesionesCompletadas = 2, diasSinSesion = 30, tieneCitaFutura = false) shouldBe NivelRiesgo.ALTO
    }

    "con 4 o mas sesiones y mas de 14 dias sin venir es riesgo MEDIO" {
        MotorDesercion.nivel(sesionesCompletadas = 6, diasSinSesion = 20, tieneCitaFutura = false) shouldBe NivelRiesgo.MEDIO
    }

    "si tiene una cita futura el riesgo es BAJO aunque lleve muchos dias" {
        MotorDesercion.nivel(sesionesCompletadas = 2, diasSinSesion = 30, tieneCitaFutura = true) shouldBe NivelRiesgo.BAJO
    }

    "cuenta los dias desde la ultima sesion completada" {
        val citas = listOf(cita("ana@correo.cl", "01/11/2026", EstadoCita.COMPLETADA))
        val alerta = MotorDesercion.alertaDe(citas, "ana@correo.cl", hoy)
        alerta.diasSinSesion shouldBe 27
        alerta.sesionesCompletadas shouldBe 1
        alerta.nivel shouldBe NivelRiesgo.ALTO
    }

    "la lista de alertas muestra primero a los de riesgo ALTO" {
        val citas = listOf(
            // Paciente al dia: sesion reciente y cita futura -> BAJO
            cita("bajo@correo.cl", "25/11/2026", EstadoCita.COMPLETADA),
            cita("bajo@correo.cl", "02/12/2026", EstadoCita.AGENDADA),
            // Paciente que no viene hace mas de un mes -> ALTO
            cita("alto@correo.cl", "15/10/2026", EstadoCita.COMPLETADA)
        )
        val alertas = MotorDesercion.alertas(citas, hoy)
        alertas.first().correoPaciente shouldBe "alto@correo.cl"
        MotorDesercion.contar(alertas, NivelRiesgo.ALTO) shouldBe 1
    }
})