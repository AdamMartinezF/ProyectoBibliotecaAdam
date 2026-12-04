# Proyecto Biblioteca — Desarrollo de Interfaces (2.º DAM)

Aplicación que simula el funcionamiento de una biblioteca en Java y JavaFX usando el patron Modelo Vista Controlador para gestionar el catálogo en memoria de una biblioteca. Permite muchas funcionalidades.

---

## Capturas de pantalla

1. Ventana principal con filtros aplicados:
Buscando solo un autor:

<img width="672" height="431" alt="image" src="https://github.com/user-attachments/assets/4b666c2b-7dda-4f1c-85b0-ba7284ba15be" />

Buscando solo por genero:

<img width="676" height="435" alt="image" src="https://github.com/user-attachments/assets/69ddfdae-f452-4d0f-8f4e-c444321cb5a8" />

Buscando por disponibilidad:

<img width="670" height="432" alt="image" src="https://github.com/user-attachments/assets/0bae7b07-72c8-40e0-b9ff-bf002a248a77" />


2. Menú contextual abierto sobre un libro prestado:

<img width="670" height="431" alt="image" src="https://github.com/user-attachments/assets/d40a1a07-4f26-425c-a92f-d736b1febe75" />


3. Diálogo de nuevo libro con aviso de validación:

   <img width="190" height="199" alt="image" src="https://github.com/user-attachments/assets/77536309-22a6-4d89-ab63-405e021e6df9" />

   Cuando falta algun dato:
   
   <img width="670" height="403" alt="image" src="https://github.com/user-attachments/assets/ce9d76a2-8059-45f1-91fe-d79677bdc300" />



---

## Arquitectura MVC

La aplicación separa estrictamente la gestión de datos, la construcción visual de controles y el control de eventos en tres capas:

* **Capa Modelo (`Modelo` / `modelo`):**
  * `Libro`: representa cada ejemplar del catálogo (título, autor, año, páginas, género y disponibilidad) junto con sus reglas de negocio (`prestar()`, `devolver()`, `antiguedad()`).
  * `Biblioteca`: almacena el catálogo en memoria mediante una `ObservableList<Libro>`, evita duplicados por título y autor (`existe()`), gestiona altas/bajas y obtiene los géneros únicos ordenados (`generos()`). No importa nada de `javafx.scene`.
* **Capa Vista (`Vista` / `vista`):**
  * `VistaPrincipal`: construye por código las cinco zonas del `BorderPane` principal (menú superior, panel de filtros izquierdo, lista central con menú contextual, ficha derecha y barra de estado inferior) y expone getters y métodos de visualización (`mostrarFicha()`, `mostrarMensaje()`, `mostrarContador()`). No registra eventos ni accede al modelo.
  * `VistaNuevoLibro`: construye la ventana modal (`WINDOW_MODAL`) de alta de libro con formulario y botones *Guardar* (por defecto) y *Cancelar* (cancelación).
* **Capa Controlador (`Controlador` / `controlador`):**
  * `ControladorPrincipal`: enlaza `FilteredList<Libro>` con `modelo.getLibros()`, registra todos los eventos y listeners de la ventana principal, ejecuta las operaciones sobre el modelo y actualiza la vista.
  * `ControladorNuevoLibro`: gestiona la validación del formulario modal de alta y construye el `Libro` válido o cancela la operación.
* **Arranque (`App` / `BibliotecaApp`):** instancia el modelo, la vista principal y el controlador principal, configura el `Stage` (900 × 550 px, mínimo 750 × 450 px) y muestra la ventana.

### ¿Qué cambiaría si mañana los libros se guardaran en un fichero?
Gracias al desacoplamiento del patrón MVC, **ninguna clase de la Vista (`VistaPrincipal`, `VistaNuevoLibro`) ni los Controladores necesitarían rediseñarse**:
* Los cambios se concentrarían en la **capa Modelo** (por ejemplo, añadiendo métodos de carga y guardado en `Biblioteca` o creando una clase auxiliar de persistencia en `modelo` para leer/escribir la lista de libros al iniciar y al modificar el catálogo).
* Como mucho, en el arranque (`BibliotecaApp`) o en el cierre (`ControladorPrincipal`) se invocaría la carga inicial desde fichero o el volcado al salir, manteniendo intacta toda la lógica de interfaz, filtros y eventos.

---

## Eventos

La aplicación combina **listeners de propiedades observables** (`addListener` sobre `textProperty()`, `valueProperty()`, `selectedToggleProperty()` y `selectedItemProperty()`) para reaccionar de forma continua ante cambios de estado, y **manejadores de eventos** (`setOnAction`, `setOnCloseRequest`) para acciones puntuales del usuario:

| Req. | Control | Evento o propiedad observada | Método del controlador | Actualización en la vista |
| :--- | :--- | :--- | :--- | :--- |
| **E1** | `TextField` búsqueda (`campoBusqueda`) | `textProperty()` (`addListener`) | `actualizarLista()` | Filtra en tiempo real la `ListView` por título o autor y actualiza el contador «Mostrando X de Y libros». |
| **E2** | `ComboBox` género y `ToggleGroup` disponibilidad | `valueProperty()` y `selectedToggleProperty()` (`addListener`) | `actualizarLista()` | Combina búsqueda + género + estado en el predicado de `FilteredList` y actualiza lista y contador. |
| **E3** | `ListView<Libro>` (`listaLibros`) | `getSelectionModel().selectedItemProperty()` (`addListener`) | `alSeleccionarLibro()` | Muestra la ficha del libro (o «Selecciona un libro») y habilita/deshabilita *Prestar*, *Devolver* y *Eliminar*. |
| **E4** | `MenuItem` *Prestar* / *Devolver* (menú *Libro*) | `setOnAction` | `prestarSeleccionado()` / `devolverSeleccionado()` | Reaplica el filtro (`actualizarLista()`), refresca la lista (`refresh()`), actualiza ficha y menús, y muestra el resultado en la barra de estado. |
| **E5** | `MenuItem` *Eliminar* (`ContextMenu` de la lista) | `setOnAction` | `eliminarSeleccionado()` | Muestra un `Alert` de confirmación; si se acepta, elimina el libro de la lista, refresca géneros/contador y avisa en la barra de estado. |
| **E6** | `MenuItem` *Nuevo libro…* (`Ctrl+N`) y botones del modal | `setOnAction` | `abrirDialogoNuevoLibro()` y `guardarLibro()` / `cancelar()` | Abre el modal; si hay error muestra `Alert` `WARNING` sin cerrar; si es válido añade el libro, actualiza géneros, lo selecciona en la lista y avisa en la barra de estado. |
| **E7** | `MenuItem` *Salir* (`Ctrl+Q`) y botón `X` de la ventana | `setOnAction` y `stage.setOnCloseRequest` | `confirmarSalida()` | Muestra un `Alert` `CONFIRMATION` avisando de que los datos en memoria se perderán; cierra la ventana solo si el usuario confirma. |

---

## Usabilidad

### Distribución de acciones (U1 – U3)
* **Menú principal estándar (`U1`):** situado en la parte superior con *Archivo* en primer lugar y *Ayuda* al final. Las opciones que requieren entrada de datos llevan puntos suspensivos (*Nuevo libro…*), hay un separador antes de *Salir* y los atajos estándar (`Ctrl+N` y `Ctrl+Q`) están asignados mediante `setAccelerator` y `KeyCombination.SHORTCUT_DOWN`. En el menú *Libro*, las acciones no aplicables (*Prestar* o *Devolver*) se muestran **deshabilitadas**, nunca ocultas.
* **Menú contextual (`U2`):** asociado directamente a la `ListView` con la opción destructiva *Eliminar*, que permanece deshabilitada mientras no exista un libro seleccionado.
* **Sin duplicación y ayuda visible (`U3`):** cada acción reside en un único lugar (generales en *Archivo* y *Ayuda*, operaciones de préstamo en *Libro* y borrado separado en el menú contextual). En el panel derecho de la ficha se incluye una indicación clara explicando dónde se encuentran dichas acciones.

### Tabla de mensajes de la aplicación (U4)

| Situación | Texto mostrado | Dónde aparece |
| :--- | :--- | :--- |
| Arranque de la aplicación | `Listo.` | Barra de estado inferior (`Label`) |
| Préstamo realizado | `Libro prestado: «<título>».` | Barra de estado inferior (`Label`) |
| Devolución realizada | `Libro devuelto: «<título>».` | Barra de estado inferior (`Label`) |
| Confirmación al eliminar un libro | Título: `Eliminar libro` — Texto: `¿Eliminar «<título>»? Esta acción quitará el libro del catálogo de la biblioteca.` | `Alert` (`CONFIRMATION`) |
| Libro eliminado correctamente | `Libro eliminado: «<título>».` | Barra de estado inferior (`Label`) |
| Alta de libro cancelada | `Alta cancelada.` | Barra de estado inferior (`Label`) |
| Nuevo libro añadido | `Añadido: «<título>».` | Barra de estado inferior (`Label`) |
| Validación: título vacío | Título: `Nuevo libro` — Cabecera: `No se puede guardar el libro` — Texto: `Falta el título. Escríbelo para poder guardar.` | `Alert` (`WARNING`) |
| Validación: autor vacío | Título: `Nuevo libro` — Cabecera: `No se puede guardar el libro` — Texto: `Falta el autor. Escríbelo para poder guardar.` | `Alert` (`WARNING`) |
| Validación: género vacío | Título: `Nuevo libro` — Cabecera: `No se puede guardar el libro` — Texto: `Falta el género. Selecciona o escribe uno para poder guardar.` | `Alert` (`WARNING`)
