package cl.sanaesencia.app

import cl.sanaesencia.app.data.model.Feriado
import cl.sanaesencia.app.data.remote.FeriadoApiService
import cl.sanaesencia.app.logic.Validaciones
import cl.sanaesencia.app.repository.FeriadoRepository
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.IOException
import java.time.LocalDate

// Pruebas de los feriados (guía 15: Kotest + MockK).
// Se MOCKEA la API externa (FeriadoApiService): la prueba no necesita internet
class FeriadoRepositoryTest : StringSpec({

    "solo devuelve los feriados dentro del rango, con formato dd/MM/yyyy" {
        val api = mockk<FeriadoApiService>()
        // Simulamos lo que responde Nager.Date para 2026
        coEvery { api.obtenerFeriados(2026) } returns listOf(
            Feriado("2026-01-01", "Año Nuevo"),
            Feriado("2026-12-08", "Inmaculada Concepción"),
            Feriado("2026-12-25", "Navidad")
        )

        val feriados = FeriadoRepository(api).feriadosEntre(LocalDate.of(2026, 11, 28), LocalDate.of(2026, 12, 20))

        // Solo el 8 de diciembre cae entre el 28/11 y el 20/12
        feriados shouldBe mapOf("08/12/2026" to "Inmaculada Concepción")
    }

    "si las fechas cruzan de año pide los feriados de los dos años" {
        val api = mockk<FeriadoApiService>()
        coEvery { api.obtenerFeriados(2026) } returns listOf(Feriado("2026-12-25", "Navidad"))
        coEvery { api.obtenerFeriados(2027) } returns listOf(Feriado("2027-01-01", "Año Nuevo"))

        val feriados = FeriadoRepository(api).feriadosEntre(LocalDate.of(2026, 12, 20), LocalDate.of(2027, 1, 10))

        feriados.size shouldBe 2
        feriados["01/01/2027"] shouldBe "Año Nuevo"
        coVerify(exactly = 1) { api.obtenerFeriados(2026) }
        coVerify(exactly = 1) { api.obtenerFeriados(2027) }
    }

    "sin conexion se lanza IOException para que el ViewModel muestre el aviso" {
        val api = mockk<FeriadoApiService>()
        coEvery { api.obtenerFeriados(any()) } throws IOException("Sin conexion")

        shouldThrow<IOException> {
            FeriadoRepository(api).feriadosEntre(LocalDate.of(2026, 11, 28), LocalDate.of(2026, 12, 20))
        }
    }

    "la validacion rechaza un feriado y acepta un dia normal" {
        val feriados = mapOf("08/12/2026" to "Inmaculada Concepción")

        Validaciones.fechaFeriado("08/12/2026", feriados).shouldNotBeNull()
        Validaciones.fechaFeriado("09/12/2026", feriados).shouldBeNull()
    }
})
