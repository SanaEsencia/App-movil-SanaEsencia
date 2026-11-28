# Contrato API REST – Sanaesencia (v1.0, EFT)

Tres microservicios Spring Boot independientes, cada uno en su propio repositorio de la organización y con su propia base de datos MySQL (XAMPP).

| Microservicio | Repositorio | Puerto | Base de datos | URL desde el emulador |
|---|---|---|---|---|
| ms-usuarios | SanaEsencia/ms-usuarios | 8081 | sanaesencia_usuarios | http://10.0.2.2:8081/ |
| ms-agenda | SanaEsencia/ms-agenda | 8082 | sanaesencia_agenda | http://10.0.2.2:8082/ |
| ms-catalogo | SanaEsencia/ms-catalogo | 8083 | sanaesencia_catalogo | http://10.0.2.2:8083/ |

`10.0.2.2` es el computador visto desde el emulador. Usar un emulador **API 36 o menor**: con `targetSdk = 37`, Android 17 bloquea la red local por defecto.

## Reglas comunes

- Formato JSON, UTF-8. Solo datos ficticios (Ley 21.719 y 19.628).
- Fecha `"dd/MM/yyyy"`, hora `"HH:mm"` (iguales a los de la app).
- Enums como texto en mayúsculas (`"PRESENCIAL"`, `"AGENDADA"`).
- Errores: `{"mensaje": "texto"}` con el código HTTP adecuado:

| Código | Significado |
|---|---|
| 400 | Datos inválidos o regla de negocio no cumplida |
| 401 | Credenciales incorrectas |
| 404 | El registro no existe |
| 409 | Conflicto (correo ya registrado, box u hora ocupada, título repetido) |

## ms-usuarios (8081)

```
Usuario: { "id", "nombre", "correo", "telefono", "rol": "PACIENTE|TERAPEUTA|ADMIN", "terapeutaId" }
```

| Método | Ruta | Body | Respuesta |
|---|---|---|---|
| POST | `/api/usuarios` | `{ nombre, correo, clave, telefono }` | 201 Usuario · 409 correo ya registrado |
| POST | `/api/usuarios/login` | `{ correo, clave }` | 200 Usuario · 401 |
| GET | `/api/usuarios` | — | Lista de usuarios |
| GET | `/api/usuarios/{id}` | — | Usuario · 404 |
| PUT | `/api/usuarios/{id}` | `{ nombre, telefono }` | Usuario |
| DELETE | `/api/usuarios/{id}` | — | 204 |

La clave se guarda cifrada (BCrypt) y nunca se devuelve. Cuentas de prueba: `paciente@sanaesencia.cl / Paciente123`, `terapeuta@sanaesencia.cl / Terapeuta123` (terapeutaId 2), `admin@sanaesencia.cl / Admin1234`.

## ms-agenda (8082)

```
Cita: { "id", "correoPaciente", "nombrePaciente", "servicioId", "terapeutaId", "fecha", "hora",
        "modalidad": "PRESENCIAL|ONLINE", "box", "estado": "AGENDADA|COMPLETADA|CANCELADA", "motivo" }
```

| Método | Ruta | Body | Respuesta |
|---|---|---|---|
| GET | `/api/citas` | — | Todas (administración) |
| GET | `/api/citas?correo=...` | — | Citas de un paciente |
| GET | `/api/citas?terapeutaId=...` | — | Citas de un profesional |
| GET | `/api/citas/ocupadas?fecha=...&terapeutaId=...&modalidad=...` | — | Horas no disponibles `["10:00", ...]` |
| POST | `/api/citas` | Cita sin id ni box | 201 Cita (el servidor asigna box y estado) · 409 |
| PUT | `/api/citas/{id}/estado` | `{ "estado": "CANCELADA" }` | Cita |
| DELETE | `/api/citas/{id}` | — | 204 |

Reglas del servidor: lunes a sábado, en punto entre 09:00 y 18:00; 8 boxes presenciales; un profesional no puede tener dos citas a la misma hora.

## ms-catalogo (8083)

```
Servicio:  { "id", "nombre", "especialidad", "descripcion", "duracionMinutos", "precio",
             "modalidad": "PRESENCIAL|ONLINE|AMBAS", "terapeutaIds": [1, 2] }
Terapeuta: { "id", "nombre", "especialidad", "descripcion", "modalidad", "agendaDisponible" }
Producto:  { "id", "nombre", "categoria": "KIT|ROLL_ON|BRUMA", "descripcion", "precio", "stock" }
Promocion: { "id", "titulo", "descripcion", "descuento", "segmento": "Todos|Inactivos|Nuevos" }
```

| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/api/servicios`, `/api/terapeutas`, `/api/productos`, `/api/promociones` | Lista |
| GET | `/api/{recurso}/{id}` | Objeto · 404 |
| POST | `/api/servicios`, `/api/productos`, `/api/promociones` | 201 · 400 · 409 (promoción con título repetido) |
| PUT | `/api/servicios/{id}`, `/api/productos/{id}`, `/api/promociones/{id}` | 200 · 400 · 404 · 409 |
| DELETE | `/api/servicios/{id}`, `/api/productos/{id}`, `/api/promociones/{id}` | 204 · 404 |

Reglas: precio mayor a 0, stock no negativo, descuento entre 1 y 100, todo servicio con al menos un profesional existente. Los profesionales son solo de lectura.

## APIs externas (Retrofit, sin clave)

| API | Uso | URL |
|---|---|---|
| Open-Meteo | Clima de Los Vilos en el Inicio | `https://api.open-meteo.com/v1/forecast?latitude=-31.91&longitude=-71.51&current=temperature_2m,weather_code` |
| Nager.Date | Feriados de Chile, no se agenda en feriados | `https://date.nager.at/api/v3/PublicHolidays/{año}/CL` |

Diferencia con los microservicios: las APIs externas son de terceros, solo se consultan (GET) y no se controlan sus datos ni su disponibilidad. Los microservicios son nuestros, guardan los datos del centro y la app puede crear, editar y eliminar.

## Patrón en la app

Repository → Retrofit pide al microservicio → guarda en Room → la pantalla lee desde Room. Cada llamada va en `try-catch` (`IOException` sin conexión, `HttpException` para 4xx y 5xx) y el mensaje llega a la pantalla en el `UiState`. Sin conexión se muestran los datos guardados con un aviso.