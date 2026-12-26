package ec.mesaya.presentation

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.util.Log
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.addCallback
import androidx.activity.viewModels
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ec.mesaya.data.ReservasEnMemoria
import ec.mesaya.databinding.PrincipalBinding
import ec.mesaya.domain.Reserva
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val modelo by viewModels<ReservasViewModel> {
        viewModelFactory { initializer { ReservasViewModel(ReservasEnMemoria()) } }
    }
    private lateinit var vista: PrincipalBinding
    private val adaptador = AdaptadorReservas(::confirmar)
    private val volver = onBackPressedDispatcher.addCallback(this, false) { modelo.listar() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("MesaYa", "onCreate")
        vista = PrincipalBinding.inflate(layoutInflater)
        setContentView(vista.root)
        vista.lista.adapter = adaptador
        vista.lista.emptyView = vista.vacio
        vista.nueva.setOnClickListener {
            vista.nombre.text.clear()
            vista.personas.setText("2")
            vista.formulario.scrollTo(0, 0)
            modelo.abrir()
        }
        vista.volver.setOnClickListener { modelo.listar() }
        vista.guardar.setOnClickListener {
            modelo.crear(vista.nombre.text.toString(), vista.personas.text.toString().toIntOrNull())
        }
        vista.dia.setOnClickListener { elegirDia() }
        vista.hora.setOnClickListener { elegirHora() }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                modelo.estado.collect(::mostrar)
            }
        }
    }

    private fun mostrar(estado: Estado) {
        if (!estado.formulario && vista.formulario.isVisible) {
            getSystemService(InputMethodManager::class.java)?.hideSoftInputFromWindow(vista.root.windowToken, 0)
        }
        volver.isEnabled = estado.formulario
        vista.listado.isVisible = !estado.formulario
        vista.formulario.isVisible = estado.formulario
        vista.aviso.text = estado.aviso
        vista.aviso.isVisible = estado.aviso.isNotEmpty()
        adaptador.actualizar(estado.reservas)
        estado.fecha?.let {
            vista.dia.text = it.format(DateTimeFormatter.ofPattern("EEEE d 'de' MMMM yyyy", Locale("es")))
            vista.hora.text = it.format(DateTimeFormatter.ofPattern("HH:mm"))
        }
    }

    private fun elegirDia() {
        val fecha = modelo.estado.value.fecha ?: return
        DatePickerDialog(this, { _, anio, mes, dia ->
            modelo.cambiarFecha(LocalDate.of(anio, mes + 1, dia).atTime(fecha.toLocalTime()))
        }, fecha.year, fecha.monthValue - 1, fecha.dayOfMonth).show()
    }

    private fun elegirHora() {
        val fecha = modelo.estado.value.fecha ?: return
        TimePickerDialog(this, { _, hora, minuto ->
            modelo.cambiarFecha(fecha.toLocalDate().atTime(LocalTime.of(hora, minuto)))
        }, fecha.hour, fecha.minute, true).show()
    }

    private fun confirmar(reserva: Reserva) {
        AlertDialog.Builder(this)
            .setTitle("¿Cancelar en ${reserva.restaurante}?")
            .setMessage("Solo puedes cancelar si faltan más de 2 horas.")
            .setNegativeButton("Conservar", null)
            .setPositiveButton("Cancelar reserva") { _, _ -> modelo.cancelar(reserva.id) }
            .show()
    }

    override fun onResume() {
        super.onResume()
        Log.d("MesaYa", "onResume")
    }

    override fun onPause() {
        Log.d("MesaYa", "onPause")
        super.onPause()
    }
}
