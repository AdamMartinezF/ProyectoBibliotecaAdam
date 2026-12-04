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

La aplicación separa estrictamente en Modelo, Vista y Controlador, siendo el modelo las clases java con sus tipos de datos, la Vista lo que puede observar el usuario, y el controlador lo que gestiona la logica que hay por detras(Duplicados, filtros, etc...)

Capa Modelo:
- Libro: Representa un libro incluido en el catalogo.
- Biblioteca: almacena el catálogo en memoria mediante una ObservableList<Libro>.

Capa Vista:
- VistaPrincipal: monta por código las cinco zonas de la ventana principal y ofrece getters y métodos para pintar la información.
- VistaNuevoLibro: crea la ventana para añadir un libro con su formulario y los botones Guardar y Cancelar.

Capa Controlador:
- ControladorPrincipal: conecta la vista con el modelo, registra los listeners y eventos de la ventana principal, ejecuta las acciones sobre el modelo y refresca lo que se ve en pantalla.
- ControladorNuevoLibro: revisa que los datos del formulario de nuevo libro sean válidos antes de guardar, crea el `Libro` si todo está bien o cancela si no.

Arranque:
- App: crea el modelo, la vista principal y el controlador principal, ajusta el tamaño de la ventana (`900 x 550`, mínimo `750 x 450`) y la muestra.

Asi queda el modelo:

<img width="202" height="164" alt="image" src="https://github.com/user-attachments/assets/b4e6e3e1-62bc-42c7-b284-142f580fee2a" />


### ¿Qué cambiaría si mañana los libros se guardaran en un fichero?
Si el día de mañana los libros se guardaran en un fichero, no habría que rehacer la Vista ni los controladores:
- El cambio iría principalmente en el Modelo (por ejemplo, añadiendo métodos para cargar y guardar los libros desde `Biblioteca` o con una clase auxiliar en ese paquete).
- Como mucho, al arrancar en `App` o al cerrar en `ControladorPrincipal` se llamaría a esa carga o guardado, sin tener que tocar cómo funcionan los filtros, la ficha ni la interfaz.
---

## Eventos

La aplicación combina listeners de propiedades observables (addListener sobre textProperty(), valueProperty(), selectedToggleProperty() y selectedItemProperty()) para reaccionar de forma continua ante cambios de estado, y **manejadores de eventos** (setOnAction, setOnCloseRequest) para acciones puntuales del usuario:

| Req. | Control | Evento o propiedad observada | Método del controlador | Actualización en la vista |
| :--- | :--- | :--- | :--- | :--- |
| E1 | TextField búsqueda (campoBusqueda) | textProperty() (addListener) | actualizarLista() | Filtra en tiempo real la lista por título o autor y actualiza el contador Mostrando X de X libros. |
| E2 | ComboBox género y ToggleGroup disponibilidad | valueProperty() y selectedToggleProperty() (addListener) | actualizarLista() | Combina los libros que cumplan con las condiciones que sean indicadas (También funciona si lo combinas con la busqueda del requisito E1) y actualiza lista y contador. |
| E3 | ListView<Libro> (listaLibros) | getSelectionModel().selectedItemProperty() (addListener) | alSeleccionarLibro() | Muestra la ficha del libro en caso de que halla uno seleccionado, si no, muestra un mensaje que dice que escojas un libro, además habilita/deshabilita Prestar, Devolver y Eliminar. |
| E4 | MenuItem Prestar / Devolver (menú Libro) | setOnAction | prestarSeleccionado() / devolverSeleccionado() | Vuelve a aplicar el filtro, refresca la lista, actualiza la ficha y los menús según si está prestado o disponible, y muestra el mensaje en la barra de estado. |
| E5 | MenuItem Eliminar (menú contextual de la lista) | setOnAction | eliminarSeleccionado() | Muestra una alerta de confirmación; si aceptas, quita el libro, actualiza los géneros y el contador, y muestra el aviso en la barra de estado. |
| E6 | MenuItem Nuevo libro… (Ctrl+N) y botones Guardar / Cancelar del diálogo | setOnAction | abrirDialogoNuevoLibro() y guardarLibro() / cancelar() | Abre la ventana modal; si falta algún dato o está mal, muestra la alerta de aviso sin cerrar el diálogo, y si es válido añade el libro, actualiza géneros, lo selecciona en la lista y avisa abajo. |
| E7 | MenuItem Salir (Ctrl+Q) y botón X de la ventana | setOnAction y stage.setOnCloseRequest | confirmarSalida() | Muestra una alerta de confirmación avisando de que al salir se perderán los cambios en memoria, y cierra la ventana solo si confirmas. |
---

## Usabilidad

### Reparto de acciones (U1 – U3)
- **Menú principal (U1):** *Archivo* va el primero y *Ayuda* el último. *Nuevo libro…* lleva puntos suspensivos porque abre un diálogo para pedir datos, hay un separador antes de *Salir* y se muestran los atajos *Ctrl+N* y *Ctrl+Q*. En el menú *Libro*, las opciones que no aplican en ese momento (*Prestar* o *Devolver*) se dejan deshabilitadas en lugar de ocultarlas.
- **Menú contextual (U2):** al hacer clic derecho sobre la lista aparece *Eliminar* para el libro seleccionado, y queda deshabilitada cuando no hay ningún libro seleccionado.
- **Distribución sin duplicar y ayuda visible (U3):** cada acción está en un único lugar: las generales en *Archivo* y *Ayuda*, *Prestar* y *Devolver* en *Libro*, y *Eliminar* en el menú contextual. En la ficha de la derecha se indica al usuario dónde encontrar estas acciones.

## Usabilidad

### Reparto de acciones (U1 – U3)
- Menú principal (U1): Archivo va el primero y Ayuda el último. Nuevo libro… lleva puntos suspensivos porque abre un diálogo para pedir datos, hay un separador antes de Salir y se muestran los atajos Ctrl+N y Ctrl+Q. En el menú Libro, las opciones que no aplican en ese momento (Prestar o Devolver) se dejan deshabilitadas en lugar de ocultarlas.
- Menú contextual (U2): al hacer clic derecho sobre la lista aparece Eliminar para el libro seleccionado, y queda deshabilitada cuando no hay ningún libro seleccionado.
- Distribución sin duplicar y ayuda visible (U3): cada acción está en un único lugar: las generales en Archivo y Ayuda, Prestar y Devolver en Libro, y Eliminar en el menú contextual. En la ficha de la derecha se indica al usuario dónde encontrar estas acciones.

### Mensajes de la aplicación (U4)
Todos los avisos se muestran en la barra de estado inferior o mediante Alert (nunca por consola), con un título que indica la acción y explicando qué ha ocurrido y cómo solucionarlo cuando hay error:

| Situación | Texto | Dónde aparece |
| :--- | :--- | :--- |
| Inicio de la aplicación | Listo. | Barra de estado |
| Prestar un libro | Libro prestado: «<título>». | Barra de estado |
| Devolver un libro | Libro devuelto: «<título>». | Barra de estado |
| Confirmar eliminar un libro | Título: Eliminar libro — Texto: ¿Eliminar «<título>»? Esta acción quitará el libro del catálogo de la biblioteca. | Alert (CONFIRMATION) |
| Libro eliminado | Libro eliminado: «<título>». | Barra de estado |
| Cancelar alta de libro | Alta cancelada. | Barra de estado |
| Añadir libro válido | Añadido: «<título>». | Barra de estado |
| Error: falta el título | Título: Nuevo libro — Cabecera: No se puede guardar el libro — Texto: Falta el título. Escríbelo para poder guardar. | Alert (WARNING) |
| Error: falta el autor | Título: Nuevo libro — Cabecera: No se puede guardar el libro — Texto: Falta el autor. Escríbelo para poder guardar. | Alert (WARNING) |
| Error: falta el género | Título: Nuevo libro — Cabecera: No se puede guardar el libro — Texto: Falta el género. Selecciona o escribe uno para poder guardar. | Alert (WARNING) |
| Error: año posterior al actual | Título: Nuevo libro — Cabecera: No se puede guardar el libro — Texto: El año no puede ser posterior a <año>. Revísalo para guardar. | Alert (WARNING) |
| Error: libro duplicado | Título: Nuevo libro — Cabecera: No se puede guardar el libro — Texto: Ya existe un libro con ese título y autor. Cambia alguno de los datos para guardar. | Alert (WARNING) |
| Confirmar salida (Salir, Ctrl+Q o X) | Título: Salir — Texto: Los datos no se guardan: al salir se perderán los libros añadidos y los préstamos realizados. ¿Quieres salir? | Alert (CONFIRMATION) |
| Ayuda -> Acerca de | Título: Acerca de — Texto: Aplicación de gestión de catálogo en memoria desarrollada con JavaFX y arquitectura MVC. | Alert (INFORMATION) |

## Tabla de pruebas

| N.º | Acción | Resultado esperado | Resultado obtenido | Incidencia |
| :-: | :--- | :--- | :--- | :--- |
| 1 | Escribir «un» en el campo de búsqueda | La lista muestra solo libros con «un» en el título o el autor y se actualiza el contador | Funciona Correctamente | Ninguna |
| 2 | Filtrar por género y disponibilidad (Disponibles / Prestados) | La lista combina texto, género y disponibilidad en el filtro y actualiza el contador | Funciona Correctamente | Ninguna |
| 3 | Seleccionar un libro prestado y abrir el menú Libro | Prestar aparece deshabilitado y Devolver habilitado; la ficha muestra el estado prestado | Funciona Correctamente | Ninguna |
| 4 | Seleccionar un libro disponible y pulsar Libro -> Prestar | Cambia a prestado, se refrescan lista, ficha y menús, y muestra el aviso en la barra de estado | Funciona Correctamente | Ninguna |
| 5 | Hacer clic derecho sobre un libro, pulsar Eliminar y confirmar | Pide confirmación; al aceptar elimina el libro, actualiza géneros y contador y avisa abajo | Funciona Correctamente | Ninguna |
| 6 | Abrir Nuevo libro (Ctrl+N), dejar el autor vacío y pulsar Guardar | Muestra aviso indicando que falta el autor y mantiene el diálogo modal abierto | Funciona Correctamente| Ninguna |
| 7 | Intentar guardar un libro ya existente con el mismo título y autor | Muestra aviso de libro duplicado y el diálogo modal sigue abierto | Funciona Correctamente| Ninguna |
| 8 | Pulsar el botón X de la ventana (o Salir / Ctrl+Q) y elegir Cancelar | Pide confirmación para salir y al cancelar la ventana sigue abierta | Funciona Correctamente | Ninguna |
