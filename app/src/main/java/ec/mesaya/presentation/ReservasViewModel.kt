package ec.mesaya.presentation

import androidx.lifecycle.ViewModel
import ec.mesaya.domain.CancelarReserva
import ec.mesaya.domain.Reserva
import ec.mesaya.domain.ReservasRepository
import java.time.Clock
import java.time.LocalDateTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class Estado(
    val reservas: List<Reserva>,
    val formulario: Boolean = false,
    val fecha: LocalDateTime? = null,
    val aviso: String = ""
)

class ReservasViewModel(
    private val repositorio: ReservasRepository,
    private val reloj: Clock = Clock.systemDefaultZone()
) : ViewModel() {
    private val cancelarReserva = CancelarReserva(repositorio, reloj)
    private val interno = MutableStateFlow(Estado(repositorio.listar()))
    val estado = interno.asStateFlow()

    fun abrir() {
        val fecha = LocalDateTime.now(reloj).plusHours(3).withSecond(0).withNano(0)
        interno.value = Estado(repositorio.listar(), true, fecha)
    }

    fun cambiarFecha(fecha: LocalDateTime) {
        interno.value = interno.value.copy(fecha = fecha, aviso = "")
    }

    fun listar(aviso: String = "") {
        interno.value = Estado(repositorio.listar(), aviso = aviso)
    }

    fun crear(nombre: String, personas: Int?) {
        val fecha = interno.value.fecha?.atZone(reloj.zone)?.toInstant() ?: return
        val error = when {
            nombre.isBlank() -> "Escribe el nombre del restaurante."
            personas == null || personas < 1 -> "Indica al menos una persona."
            fecha <= reloj.instant() -> "Elige una fecha y hora futuras."
            else -> null
        }
        if (error != null) {
            interno.value = interno.value.copy(aviso = error)
            return
        }
        repositorio.guardar(Reserva(nombre.trim(), fecha, requireNotNull(personas)))
        listar("Reserva creada en ${nombre.trim()}.")
    }

    fun cancelar(id: String) {
        listar(when (cancelarReserva(id)) {
            CancelarReserva.Resultado.CANCELADA -> "Reserva cancelada."
            CancelarReserva.Resultado.FUERA_DE_PLAZO -> "No se pudo cancelar. Deben faltar más de 2 horas."
            CancelarReserva.Resultado.INEXISTENTE -> "Esta reserva ya no existe."
        })
    }
}
