package cl.sanaesencia.app

import cl.sanaesencia.app.data.PromocionDao
import cl.sanaesencia.app.data.PromocionEntity
import cl.sanaesencia.app.data.model.PromocionRemota
import cl.sanaesencia.app.data.remote.CatalogoApiService
import cl.sanaesencia.app.repository.PromocionRepository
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

// Pruebas del repositorio de promociones (guía 15: Kotest + MockK).
// Se MOCKEAN el servidor (CatalogoApiService) y Room (PromocionDao):
// así la prueba no necesita internet, ni ms-catalogo, ni el emulador
class PromocionRepositoryTest : StringSpec({

    // Respuesta falsa del servidor con un código de error (ej. 404 o 409)
    fun respuestaConError(codigo: Int): Response<Unit> {
        val respuesta = mockk<Response<Unit>>()
        every { respuesta.isSuccessful } returns false
        every { respuesta.code() } returns codigo
        every { respuesta.message() } returns "Error $codigo"
        return respuesta
    }

    "crear guarda en Room la promocion con el id que puso el servidor" {
        val api = mockk<CatalogoApiService>()
        val dao = mockk<PromocionDao>(relaxed = true)
        // Simulamos que el servidor responde 201 con la promoción creada (id 7)
        coEvery { api.crearPromocion(any()) } returns PromocionRemota(7, "Promo Verano", "Descuento", 20, "Todos")

        PromocionRepository(dao, api).crear("Promo Verano", "Descuento", 20, "Todos")

        // Se espera que se haya guardado en Room una sola vez, con el id 7
        coVerify(exactly = 1) { dao.guardar(PromocionEntity(7, "Promo Verano", "Descuento", 20, "Todos")) }
    }

    "si el servidor responde 409 se lanza HttpException y no se guarda nada" {
        val api = mockk<CatalogoApiService>()
        val dao = mockk<PromocionDao>(relaxed = true)
        // Simulamos que el servidor rechaza el título repetido
        coEvery { api.crearPromocion(any()) } throws HttpException(respuestaConError(409))

        val error = shouldThrow<HttpException> {
            PromocionRepository(dao, api).crear("Promo Verano", "Descuento", 20, "Todos")
        }

        error.code() shouldBe 409
        coVerify(exactly = 0) { dao.guardar(any()) }
    }

    "sin conexion se lanza IOException y no se guarda nada" {
        val api = mockk<CatalogoApiService>()
        val dao = mockk<PromocionDao>(relaxed = true)
        coEvery { api.crearPromocion(any()) } throws IOException("Sin conexion")

        shouldThrow<IOException> {
            PromocionRepository(dao, api).crear("Promo Verano", "Descuento", 20, "Todos")
        }

        coVerify(exactly = 0) { dao.guardar(any()) }
    }

    "eliminar con 204 borra la promocion de Room" {
        val api = mockk<CatalogoApiService>()
        val dao = mockk<PromocionDao>(relaxed = true)
        coEvery { api.eliminarPromocion(3) } returns Response.success(Unit)

        PromocionRepository(dao, api).eliminar(3)

        coVerify(exactly = 1) { dao.borrar(3) }
    }

    "eliminar una promocion que no existe (404) no borra nada de Room" {
        val api = mockk<CatalogoApiService>()
        val dao = mockk<PromocionDao>(relaxed = true)
        coEvery { api.eliminarPromocion(99) } returns respuestaConError(404)

        val error = shouldThrow<HttpException> {
            PromocionRepository(dao, api).eliminar(99)
        }

        error.code() shouldBe 404
        coVerify(exactly = 0) { dao.borrar(any()) }
    }
})