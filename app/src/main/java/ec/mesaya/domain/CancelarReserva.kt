package ec.mesaya.domain

import java.time.Clock
import java.time.Duration

class CancelarReserva(
    private val repositorio: ReservasRepository,
    private val reloj: Clock
) {
    enum class Resultado { CANCELADA, FUERA_DE_PLAZO, INEXISTENTE }

    operator fun invoke(id: String): Resultado {
        val reserva = repositorio.listar().firstOrNull { it.id == id }
            ?: return Resultado.INEXISTENTE
        if (Duration.between(reloj.instant(), reserva.fecha) <= Duration.ofHours(2)) {
            return Resultado.FUERA_DE_PLAZO
        }
        repositorio.eliminar(id)
        return Resultado.CANCELADA
    }
}
