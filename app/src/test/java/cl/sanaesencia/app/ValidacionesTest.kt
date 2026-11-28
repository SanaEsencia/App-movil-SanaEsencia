package cl.sanaesencia.app

import cl.sanaesencia.app.logic.Validaciones
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

// Pruebas de las validaciones de login, registro y perfil (guía 15: Kotest).
// Cada función devuelve null si el dato está bien, o el mensaje de error
class ValidacionesTest : StringSpec({

    "un nombre correcto no da error" {
        Validaciones.nombre("Lucía Pérez") shouldBe null
    }

    "un nombre con numeros da error" {
        Validaciones.nombre("Luc1a") shouldBe "Usa al menos 3 letras, sin números ni símbolos"
    }

    "un correo correcto no da error" {
        Validaciones.correo("paciente@sanaesencia.cl") shouldBe null
    }

    "un correo vacio pide ingresarlo" {
        Validaciones.correo("") shouldBe "Ingresa tu correo"
    }

    "un correo sin arroba da error" {
        Validaciones.correo("paciente.cl") shouldBe "Correo no válido (ejemplo: nombre@correo.cl)"
    }

    "un telefono con formato +569 no da error" {
        Validaciones.telefono("+56912345678") shouldBe null
    }

    "un telefono corto da error" {
        Validaciones.telefono("12345") shouldBe "Usa el formato +569XXXXXXXX"
    }

    "una clave con letras y numeros no da error" {
        Validaciones.clave("Clave2026") shouldBe null
    }

    "una clave de menos de 8 caracteres da error" {
        Validaciones.clave("abc1") shouldBe "Debe tener al menos 8 caracteres"
    }

    "una clave sin numeros da error" {
        Validaciones.clave("SoloLetras") shouldBe "Debe incluir al menos un número"
    }

    "si las claves no coinciden da error" {
        Validaciones.confirmarClave("Clave2026", "Clave2027") shouldBe "Las contraseñas no coinciden"
    }
})