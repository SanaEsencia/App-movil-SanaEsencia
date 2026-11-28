package cl.sanaesencia.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.sanaesencia.app.logic.ClimaLogic
import cl.sanaesencia.app.model.ClimaUiState
import cl.sanaesencia.app.repository.ClimaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Clima de Los Vilos que se muestra en el Inicio
class ClimaViewModel(private val repositorio: ClimaRepository = ClimaRepository()) : ViewModel() {

    private val _estado = MutableStateFlow(ClimaUiState())
    val estado: StateFlow<ClimaUiState> = _estado

    // Pide el clima. Si falla, la app sigue funcionando y solo se muestra un aviso
    fun cargarClima() {
        _estado.value = ClimaUiState(cargando = true)
        viewModelScope.launch {
            try {
                val clima = repositorio.obtenerClima()
                _estado.value = ClimaUiState(
                    cargando = false,
                    temperatura = clima.temperature_2m,
                    descripcion = ClimaLogic.descripcion(clima.weather_code)
                )
            } catch (e: HttpException) {
                // La API respondió, pero con un error
                _estado.value = ClimaUiState(cargando = false, error = "El servicio del clima no está disponible")
            } catch (e: IOException) {
                // No hubo respuesta: sin internet
                _estado.value = ClimaUiState(cargando = false, error = "Sin conexión para ver el clima")
            }
        }
    }
}