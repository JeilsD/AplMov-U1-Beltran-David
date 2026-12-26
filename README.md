# MesaYa

MesaYa es una aplicación nativa de Android desarrollada en Kotlin para gestionar reservas de mesas. Permite crear reservas, consultarlas en orden cronológico y cancelar una reserva cuando faltan **más de dos horas** para la visita.

El proyecto corresponde a la actividad de la **Unidad 1 de Arquitectura de Aplicaciones Móviles** de la Universidad Politécnica Salesiana.

## Funcionalidades

- **Listar reservas.** Muestra el restaurante, la fecha, la hora y el número de personas. Las reservas se ordenan de la más próxima a la más lejana.
- **Crear reservas.** Solicita el nombre del restaurante, el número de personas y una fecha y hora futuras. Valida los datos antes de guardar.
- **Cancelar reservas.** Pide confirmación y comprueba el tiempo restante en ese momento. Si faltan exactamente dos horas o menos, conserva la reserva.
- **Conservar la lista al girar el dispositivo.** Al recrearse la actividad, el `ViewModel` conserva el estado de la pantalla.

## Capturas

Las capturas se tomaron en un emulador de Android 15.

| Lista de reservas | Nueva reserva | Confirmación de cancelación |
| :---: | :---: | :---: |
| <img src="docs/capturas/01-Reservas.png" width="210" alt="Lista de reservas de MesaYa"> | <img src="docs/capturas/03-Nueva-reserva.png" width="210" alt="Formulario para crear una reserva"> | <img src="docs/capturas/06-Confirmar-cancelacion.png" width="210" alt="Diálogo de confirmación de cancelación"> |

[Lista en horizontal](docs/capturas/02-Reservas-horizontal.png) · [Validación del nombre](docs/capturas/04-Validacion.png) · [Reserva creada](docs/capturas/05-Reserva-creada.png) · [Cancelación rechazada](docs/capturas/07-Cancelacion-rechazada.png) · [Reserva cancelada](docs/capturas/09-Reserva-cancelada.png)

## Arquitectura

MesaYa combina **tres capas** con el patrón **MVVM** para la presentación. El diagrama muestra las dependencias del código y las opciones de almacenamiento.

```mermaid
flowchart TD
    subgraph P["Presentación"]
        UI["MainActivity y AdaptadorReservas"]
        VM["ReservasViewModel"]
        UI -->|"Envía acciones"| VM
        VM -->|"Publica estado mediante StateFlow"| UI
    end

    subgraph D["Dominio"]
        R["Reserva"]
        C["CancelarReserva"]
        I["ReservasRepository"]
        C -->|"Usa"| I
        I -->|"Consulta y guarda"| R
    end

    subgraph A["Datos"]
        M["ReservasEnMemoria"]
        L["Almacenamiento local en memoria"]
        S["Servicio remoto · posible ampliación"]
        M --> L
    end

    VM -->|"Ejecuta la cancelación"| C
    VM -->|"Recibe por constructor"| I
    M -->|"Implementa"| I
    A -.->|"Posible integración futura"| S
```

- **Presentación.** `MainActivity` muestra la lista y el formulario con vistas XML y View Binding. `ReservasViewModel` recibe las acciones y publica el estado mediante `StateFlow`.
- **Dominio.** `Reserva` representa los datos de una reserva, `ReservasRepository` define el contrato de almacenamiento y `CancelarReserva` aplica la regla de las dos horas. Esta capa es independiente de Android.
- **Datos.** `ReservasEnMemoria` implementa el contrato y devuelve las reservas ordenadas por fecha. Las reservas se pierden cuando Android termina el proceso. El servicio remoto se contempla como una ampliación futura.

`Dependencias.kt` construye el repositorio y proporciona la fábrica del `ViewModel`. La actividad obtiene la fábrica y el `ViewModel` recibe el repositorio por constructor.

### Por qué MVVM

El `ViewModel` concentra el estado de la pantalla y lo conserva durante cambios de configuración como el giro. La actividad observa `StateFlow` con `repeatOnLifecycle` y representa el estado más reciente cada vez que vuelve a estar visible.

En una implementación MVC sencilla, gestionar ese estado desde la actividad aumentaría las responsabilidades de la pantalla. Con MVP, el presentador podría probarse por separado y habría que gestionar su vínculo con la vista al recrearla. En MesaYa, MVVM permite que la nueva actividad observe el estado que ya mantiene el `ViewModel`.

## Ejecutar el proyecto

**Requisitos:** Android Studio, JDK 17, Android SDK Platform 35 y un emulador o dispositivo con Android 8.0 (API 26) o posterior. El proyecto incluye el Gradle Wrapper con Gradle 8.9.

1. Clona este repositorio y abre la carpeta `AplMov-U1-Beltran-David` en Android Studio.
2. Selecciona JDK 17 como **Gradle JDK** en la configuración de Gradle y sincroniza el proyecto.
3. Selecciona un emulador o dispositivo Android y ejecuta la configuración `app`.

Para compilar desde PowerShell en Windows, ejecuta este comando desde la raíz del repositorio.

```powershell
.\gradlew.bat assembleDebug
```

## Pruebas

```powershell
.\gradlew.bat testDebugUnitTest
```

En Windows se aprobaron **9 pruebas automatizadas**. Cinco comprueban la lógica de cancelación con un repositorio falso y un reloj fijo. Las cuatro restantes corresponden a dos escenarios de pantalla ejecutados con Robolectric en Android 14 y 15.

En el emulador Android 15 también se verificaron el orden cronológico, las validaciones del formulario, la conservación de la lista al girar y las cancelaciones dentro y fuera del plazo. Para observar el ciclo de vida en Android Studio, filtra Logcat con `tag:MesaYa`. La aplicación registra `onCreate`, `onResume` y `onPause`.

## Autor

**David Beltrán**<br>
Carrera de Software · Universidad Politécnica Salesiana<br>
Arquitectura de Aplicaciones Móviles · Unidad 1
