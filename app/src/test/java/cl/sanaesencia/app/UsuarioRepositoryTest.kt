package cl.sanaesencia.app

import cl.sanaesencia.app.data.SesionDataStore
import cl.sanaesencia.app.data.UsuarioDao
import cl.sanaesencia.app.data.UsuarioEntity
import cl.sanaesencia.app.data.model.UsuarioRemoto
import cl.sanaesencia.app.data.remote.UsuarioApiService
import cl.sanaesencia.app.model.Rol
import cl.sanaesencia.app.repository.UsuarioRepository
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import retrofit2.HttpException
import java.io.IOException

// Pruebas del login, registro y perfil (guía 15: Kotest + MockK).
// Se MOCKEAN el servidor (UsuarioApiService), Room (UsuarioDao) y DataStore (SesionDataStore)
class UsuarioRepositoryTest : StringSpec({

    // Lo que respondería ms-usuarios y la copia que se espera en Room (sin la clave)
    val remoto = UsuarioRemoto(1, "Paciente Demo", "paciente@sanaesencia.cl", "+56911111111", "PACIENTE", 0)
    val copia = UsuarioEntity(1, "Paciente Demo", "paciente@sanaesencia.cl", "", "+56911111111", Rol.PACIENTE, 0)

    "login correcto guarda la copia en Room sin la clave y la sesion" {
        val api = mockk<UsuarioApiService>()
        val dao = mockk<UsuarioDao>(relaxed = true)
        val sesion = mockk<SesionDataStore>(relaxed = true)
        coEvery { api.login(any()) } returns remoto

        val usuario = UsuarioRepository(dao, sesion, api).login("paciente@sanaesencia.cl", "Paciente123")

        usuario.nombre shouldBe "Paciente Demo"
        usuario.rol shouldBe Rol.PACIENTE
        coVerify(exactly = 1) { dao.guardar(copia) }
        coVerify(exactly = 1) { sesion.guardarSesion("paciente@sanaesencia.cl") }
    }

    "login rechazado por el servidor no guarda nada" {
        val api = mockk<UsuarioApiService>()
        val dao = mockk<UsuarioDao>(relaxed = true)
        val sesion = mockk<SesionDataStore>(relaxed = true)
        coEvery { api.login(any()) } throws mockk<HttpException>(relaxed = true)

        shouldThrow<HttpException> {
            UsuarioRepository(dao, sesion, api).login("paciente@sanaesencia.cl", "ClaveMala99")
        }

        coVerify(exactly = 0) { dao.guardar(any()) }
        coVerify(exactly = 0) { sesion.guardarSesion(any()) }
    }

    "login sin conexion no guarda nada" {
        val api = mockk<UsuarioApiService>()
        val dao = mockk<UsuarioDao>(relaxed = true)
        val sesion = mockk<SesionDataStore>(relaxed = true)
        coEvery { api.login(any()) } throws IOException("Sin conexion")

        shouldThrow<IOException> {
            UsuarioRepository(dao, sesion, api).login("paciente@sanaesencia.cl", "Paciente123")
        }

        coVerify(exactly = 0) { dao.guardar(any()) }
        coVerify(exactly = 0) { sesion.guardarSesion(any()) }
    }

    "registrar no deja la sesion iniciada" {
        val api = mockk<UsuarioApiService>()
        val dao = mockk<UsuarioDao>(relaxed = true)
        val sesion = mockk<SesionDataStore>(relaxed = true)
        coEvery { api.registrar(any()) } returns remoto

        UsuarioRepository(dao, sesion, api)
            .registrar("Paciente Demo", "paciente@sanaesencia.cl", "+56911111111", "Paciente123")

        coVerify(exactly = 0) { sesion.guardarSesion(any()) }
    }

    "editar el perfil actualiza la copia en Room" {
        val api = mockk<UsuarioApiService>()
        val dao = mockk<UsuarioDao>(relaxed = true)
        val sesion = mockk<SesionDataStore>(relaxed = true)
        coEvery { api.actualizar(1, any()) } returns remoto

        val usuario = UsuarioRepository(dao, sesion, api).actualizarPerfil(1, "Paciente Demo", "+56911111111")

        usuario.nombre shouldBe "Paciente Demo"
        coVerify(exactly = 1) { dao.guardar(copia) }
    }
})