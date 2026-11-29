package cl.sanaesencia.app

import cl.sanaesencia.app.data.CitaDao
import cl.sanaesencia.app.data.model.CitaRemota
import cl.sanaesencia.app.data.remote.CitaApiService
import cl.sanaesencia.app.model.Cita
import cl.sanaesencia.app.model.EstadoCita
import cl.sanaesencia.app.model.Modalidad
import cl.sanaesencia.app.repository.CitaRepository
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

// Pruebas del repositorio de citas (guía 15: Kotest + MockK).
// Se MOCKEAN el servidor (CitaApiService de ms-agenda) y Room (CitaDao)
class CitaRepositoryTest : StringSpec({

    // Respuesta falsa del servidor con un código de error (ej. 409)
    fun respuestaConError(codigo: Int): Response<Unit> {
        val respuesta = mockk<Response<Unit>>()
        every { respuesta.isSuccessful } returns false
        every { respuesta.code() } returns codigo
        every { respuesta.message() } returns "Error $codigo"
        return respuesta
    }

    // Cita que arma la app antes de enviarla (box 0: lo decide el servidor)
    val citaNueva = Cita(
        0, "paciente@sanaesencia.cl", "Paciente Demo", 1, 2,
        "30/11/2026", "10:00", Modalidad.PRESENCIAL, 0, EstadoCita.AGENDADA
    )

    // Lo que responde ms-agenda: la misma cita con id 15 y el box 3 asignado
    fun respuestaServidor(id: Long, box: Int) = CitaRemota(
        id, "paciente@sanaesencia.cl", "Paciente Demo", 1, 2,
        "30/11/2026", "10:00", "PRESENCIAL", box, "AGENDADA", ""
    )

    "agendar guarda en Room la cita con el id y el box que asigno el servidor" {
        val api = mockk<CitaApiService>()
        val dao = mockk<CitaDao>(relaxed = true)
        coEvery { api.agendar(any()) } returns respuestaServidor(15, 3)

        val guardada = CitaRepository(dao, api).agregar(citaNueva, "Primera consulta")

        guardada.id shouldBe 15
        guardada.box shouldBe 3
        coVerify(exactly = 1) { dao.guardar(match { it.id == 15 && it.box == 3 }) }
    }

    "si el servidor responde 409 se lanza HttpException y no se guarda nada" {
        val api = mockk<CitaApiService>()
        val dao = mockk<CitaDao>(relaxed = true)
        // Simulamos que el profesional ya tiene una cita a esa hora
        coEvery { api.agendar(any()) } throws HttpException(respuestaConError(409))

        val error = shouldThrow<HttpException> {
            CitaRepository(dao, api).agregar(citaNueva, "")
        }

        error.code() shouldBe 409
        coVerify(exactly = 0) { dao.guardar(any()) }
    }

    "sincronizar reemplaza la copia de Room por las citas del servidor" {
        val api = mockk<CitaApiService>()
        val dao = mockk<CitaDao>(relaxed = true)
        coEvery { api.obtenerCitas() } returns listOf(respuestaServidor(1, 1), respuestaServidor(2, 2))

        CitaRepository(dao, api).sincronizar()

        coVerify(exactly = 1) { dao.borrarTodas() }
        coVerify(exactly = 1) { dao.guardarTodas(match { it.size == 2 }) }
    }

    "cancelar sin conexion lanza IOException y no cambia la cita en Room" {
        val api = mockk<CitaApiService>()
        val dao = mockk<CitaDao>(relaxed = true)
        coEvery { api.cambiarEstado(any(), any()) } throws IOException("Sin conexion")

        shouldThrow<IOException> {
            CitaRepository(dao, api).actualizarEstado(1, EstadoCita.CANCELADA)
        }

        coVerify(exactly = 0) { dao.actualizarEstado(any(), any()) }
    }
})
