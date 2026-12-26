package ec.mesaya

import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ec.mesaya.data.ReservasEnMemoria
import ec.mesaya.presentation.ReservasViewModel

val fabricaReservas = viewModelFactory {
    initializer { ReservasViewModel(ReservasEnMemoria()) }
}
