package ec.mesaya.presentation

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import ec.mesaya.databinding.ReservaBinding
import ec.mesaya.domain.Reserva
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

class AdaptadorReservas(private val confirmar: (Reserva) -> Unit) : BaseAdapter() {
    private val formato = DateTimeFormatter.ofPattern("EEE d MMM yyyy · HH:mm", Locale("es"))
    private var filas = emptyList<Reserva>()

    fun actualizar(reservas: List<Reserva>) {
        filas = reservas
        notifyDataSetChanged()
    }

    override fun getCount() = filas.size
    override fun getItem(position: Int) = filas[position]
    override fun getItemId(position: Int) = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val vista = convertView?.let { ReservaBinding.bind(it) }
            ?: ReservaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        val reserva = getItem(position)
        val fecha = formato.format(reserva.fecha.atZone(ZoneId.systemDefault()))
        val grupo = if (reserva.personas == 1) "1 persona" else "${reserva.personas} personas"
        vista.restaurante.text = reserva.restaurante
        vista.detalle.text = "$fecha\n$grupo"
        vista.cancelar.setOnClickListener { confirmar(reserva) }
        return vista.root
    }
}
