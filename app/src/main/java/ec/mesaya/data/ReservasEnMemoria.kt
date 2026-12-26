package ec.mesaya.data

import ec.mesaya.domain.Reserva
import ec.mesaya.domain.ReservasRepository

class ReservasEnMemoria : ReservasRepository {
    private val reservas = mutableMapOf<String, Reserva>()

    override fun listar() = reservas.values.sortedBy { it.fecha }

    override fun guardar(reserva: Reserva) {
        reservas[reserva.id] = reserva
    }

    override fun eliminar(id: String) {
        reservas.remove(id)
    }
}
