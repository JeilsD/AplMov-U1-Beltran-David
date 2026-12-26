package ec.mesaya

import android.content.res.Configuration
import android.os.Looper
import android.view.View
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import ec.mesaya.presentation.MainActivity
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowAlertDialog
import org.robolectric.shadows.ShadowLog

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34, 35], qualifiers = "port")
class PantallaTest {
    private fun pulsar(vista: View) {
        vista.performClick()
        shadowOf(Looper.getMainLooper()).idle()
    }

    @Test fun creaGiraConservaYPermiteCancelar() {
        val controlador = Robolectric.buildActivity(MainActivity::class.java).setup()
        val inicial = controlador.get()
        pulsar(inicial.findViewById(R.id.nueva))
        inicial.findViewById<EditText>(R.id.nombre).setText("El Molino")
        pulsar(inicial.findViewById(R.id.guardar))
        assertEquals(1, inicial.findViewById<ListView>(R.id.lista).count)
        val horizontal = Configuration(inicial.resources.configuration).apply {
            orientation = Configuration.ORIENTATION_LANDSCAPE
            screenWidthDp = 800
            screenHeightDp = 360
        }
        controlador.configurationChange(horizontal)
        shadowOf(Looper.getMainLooper()).idle()
        val actual = controlador.get()
        assertNotSame(inicial, actual)
        assertEquals(Configuration.ORIENTATION_LANDSCAPE, actual.resources.configuration.orientation)
        val lista = actual.findViewById<ListView>(R.id.lista)
        assertEquals(1, lista.count)
        val fila = lista.adapter.getView(0, null, lista)
        assertEquals("El Molino", fila.findViewById<TextView>(R.id.restaurante).text.toString())
        pulsar(fila.findViewById(R.id.cancelar))
        pulsar(ShadowAlertDialog.getLatestAlertDialog().getButton(android.app.AlertDialog.BUTTON_POSITIVE))
        assertEquals(0, lista.count)
        val eventos = ShadowLog.getLogsForTag("MesaYa").map { it.msg }
        assertTrue(eventos.containsAll(listOf("onCreate", "onResume", "onPause")))
        controlador.pause().stop().destroy()
    }

    @Test fun rechazaRestauranteVacio() {
        val controlador = Robolectric.buildActivity(MainActivity::class.java).setup()
        val pantalla = controlador.get()
        pulsar(pantalla.findViewById(R.id.nueva))
        pulsar(pantalla.findViewById(R.id.guardar))
        assertEquals(0, pantalla.findViewById<ListView>(R.id.lista).count)
        assertEquals(View.VISIBLE, pantalla.findViewById<TextView>(R.id.aviso).visibility)
        controlador.pause().stop().destroy()
    }
}
