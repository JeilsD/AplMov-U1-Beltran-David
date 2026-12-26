package ec.mesaya.domain

interface ReservasRepository {
    fun listar(): List<Reserva>
    fun guardar(reserva: Reserva)
    fun eliminar(id: String)
}
