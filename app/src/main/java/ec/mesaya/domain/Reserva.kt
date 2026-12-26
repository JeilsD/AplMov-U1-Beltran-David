package ec.mesaya.domain

import java.time.Instant
import java.util.UUID

data class Reserva(
    val restaurante: String,
    val fecha: Instant,
    val personas: Int,
    val id: String = UUID.randomUUID().toString()
) {
    init {
        require(restaurante.isNotBlank())
        require(personas > 0)
    }
}
