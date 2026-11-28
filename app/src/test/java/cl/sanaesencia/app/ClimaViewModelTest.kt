package cl.sanaesencia.app

import cl.sanaesencia.app.data.model.ClimaActual
import cl.sanaesencia.app.logic.ClimaLogic
import cl.sanaesencia.app.repository.ClimaRepository
import cl.sanaesencia.app.viewmodel.ClimaViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import retrofit2.HttpException
import java.io.IOException

// Pruebas del clima (guía 15: Kotest + MockK).
// Se MOCKEA el repositorio: la prueba no necesita internet ni emulador
@OptIn(ExperimentalCoroutinesApi::class)
class ClimaViewModelTest : StringSpec({

    // viewModelScope usa el hilo principal de Android, que aquí no existe: se reemplaza por uno de prueba
    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    "el codigo 0 es despejado" {
        ClimaLogic.descripcion(0) shouldBe "Despejado"
    }

    "un codigo desconocido no rompe la app" {
        ClimaLogic.descripcion(999) shouldBe "Sin información"
    }

    "si la API responde se muestra la temperatura y la descripcion" {
        val repositorio = mockk<ClimaRepository>()
        coEvery { repositorio.obtenerClima() } returns ClimaActual(19.8, 3)

        val viewModel = ClimaViewModel(repositorio)
        viewModel.cargarClima()

        viewModel.estado.value.cargando shouldBe false
        viewModel.estado.value.temperatura shouldBe 19.8
        viewModel.estado.value.descripcion shouldBe "Nublado"
        viewModel.estado.value.error shouldBe null
    }

    "sin internet se muestra el aviso de conexion" {
        val repositorio = mockk<ClimaRepository>()
        coEvery { repositorio.obtenerClima() } throws IOException("Sin conexion")

        val viewModel = ClimaViewModel(repositorio)
        viewModel.cargarClima()

        viewModel.estado.value.cargando shouldBe false
        viewModel.estado.value.error shouldBe "Sin conexión para ver el clima"
    }

    "si la API responde con error se muestra otro aviso" {
        val repositorio = mockk<ClimaRepository>()
        coEvery { repositorio.obtenerClima() } throws mockk<HttpException>(relaxed = true)

        val viewModel = ClimaViewModel(repositorio)
        viewModel.cargarClima()

        viewModel.estado.value.error shouldBe "El servicio del clima no está disponible"
    }
})