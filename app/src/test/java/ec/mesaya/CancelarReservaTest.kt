package ec.mesaya

import ec.mesaya.domain.CancelarReserva
import ec.mesaya.domain.CancelarReserva.Resultado
import ec.mesaya.domain.Reserva
import ec.mesaya.domain.ReservasRepository
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Test

class CancelarReservaTest {
    private val reloj = Clock.fixed(Instant.parse("2026-12-26T15:00:00Z"), ZoneOffset.UTC)
    private val falso = object : ReservasRepository {
        val lista = mutableListOf<Reserva>()
        override fun listar() = lista.toList()
        override fun guardar(reserva: Reserva) { lista.add(reserva) }
        override fun eliminar(id: String) { lista.removeAll { it.id == id } }
    }
    private val cancelar = CancelarReserva(falso, reloj)

    private fun crear(segundos: Long) =
        Reserva("La Terraza", reloj.instant().plusSeconds(segundos), 2).also(falso::guardar)

    @Test fun cancelaSoloLaElegidaConDosHorasYUnSegundo() {
        val otra = crear(9000)
        assertEquals(Resultado.CANCELADA, cancelar(crear(7201).id))
        assertEquals(listOf(otra), falso.listar())
    }

    @Test fun conservaLaReservaConDosHorasExactas() {
        val reserva = crear(7200)
        assertEquals(Resultado.FUERA_DE_PLAZO, cancelar(reserva.id))
        assertEquals(listOf(reserva), falso.listar())
    }

    @Test fun conservaLaReservaConMenosDeDosHoras() {
        val reserva = crear(7199)
        assertEquals(Resultado.FUERA_DE_PLAZO, cancelar(reserva.id))
        assertEquals(listOf(reserva), falso.listar())
    }

    @Test fun rechazaReservasPasadas() {
        assertEquals(Resultado.FUERA_DE_PLAZO, cancelar(crear(-1).id))
    }

    @Test fun noEliminaSiFaltaLaReserva() {
        val otra = crear(8000)
        assertEquals(Resultado.INEXISTENTE, cancelar("ausente"))
        assertEquals(listOf(otra), falso.listar())
    }
}
