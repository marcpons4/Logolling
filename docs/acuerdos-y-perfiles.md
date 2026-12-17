# Logolling · guía de estudio y entrega

## Recorrido desde el móvil hasta MySQL

Supongamos que Ana pulsa **Solicitar servicio** en una publicación de Luis. La tarjeta conserva el identificador de la publicación recibida del catálogo. La navegación abre el detalle con ese identificador y el repositorio carga la ficha, el perfil del autor, su disponibilidad actual y el último acuerdo de Ana. Así se puede volver al catálogo con los filtros de la pestaña y su lista desplazable.

Al pulsar el botón, Android llama a `IntercambioRepository.solicitar`. Retrofit lee las anotaciones de `IntercambioApi` para construir el método HTTP y la ruta. Gson convierte los datos entre JSON y los DTO Kotlin. Una función suspendida permite esperar la respuesta sin bloquear el hilo que dibuja la pantalla. El móvil solo necesita la dirección de la API.

Spring Security verifica el JWT y entrega el usuario autenticado al controlador. `ServiciosService.solicitar` usa esa identidad y comprueba la publicación. El prestador sale de la relación entre publicación y autor. El servicio crea o recupera el chat y el acuerdo dentro de una transacción. Android recibe el identificador del chat, abre Mensajes y selecciona esa conversación. Al pulsar la pestaña Mensajes directamente se ve la bandeja.

## Tablas y relaciones

| Tabla | Responsabilidad |
|---|---|
| usuarios | Identidad, contraseña con hash y datos del perfil. La fotografía admite NULL. |
| tipos_servicio | Categorías del catálogo. |
| publicaciones | Título, descripción, modalidad, ubicación, imagen opcional, estado y claves del autor y de la categoría. |
| favoritos | Relación entre un usuario y las publicaciones que ha marcado. |
| disponibilidad_semanal | Una fila por usuario, día de la semana y hora registrada. |
| conversaciones | Un chat por publicación e interesado. Las siguientes solicitudes entre ambos reutilizan ese chat. |
| mensajes | Cada mensaje tiene conversación y emisor. Los adjuntos se recuperan a través de un endpoint autenticado. |
| servicios | Un acuerdo por intento, con fechas y confirmaciones. Algunos estados permiten iniciar otro intento. |
| valoraciones | La clave del servicio es también clave primaria de la valoración. |

La eliminación de una publicación cambia su estado a ELIMINADA. Sus claves siguen disponibles para reconstruir mensajes e historial. Un acuerdo activo bloquea el borrado. El servicio de publicaciones comprueba la propiedad antes de editar o eliminar.

## Negociación y doble confirmación

| Estado guardado | Quién actúa | Resultado |
|---|---|---|
| PENDIENTE | Prestador | Aceptar lleva a ACEPTADO. Denegar cierra la solicitud. |
| PENDIENTE | Solicitante | Puede conversar o cancelar. |
| ACEPTADO | Solicitante | Su segunda confirmación inicia el servicio y registra fecha_inicio. Hasta entonces se puede desistir. |
| EN_CURSO | Cada participante | Confirmar finalización marca su propio campo booleano. |
| COMPLETADO | Solicitante | Puede valorar al prestador de 1 a 5 una sola vez. |
| CANCELADO o RECHAZADO | Solicitante | Puede iniciar un acuerdo nuevo desde la publicación. |

`ServiciosService.cambiarEstado` bloquea la fila del acuerdo antes de leer sus marcas y comprueba al participante. Si Ana confirma dos veces solo cambia su marca. Cuando Luis también confirma, se guarda la fecha de finalización en el campo existente `fecha_servicio`. Para crear una solicitud, el bloqueo se toma sobre la publicación, que ya existe incluso cuando todavía no hay acuerdo. El índice único de la migración cubre los acuerdos activos por pareja publicación/solicitante. Los históricos pueden compartir esa pareja porque la columna generada vale NULL al cerrarse.

`acuerdoChat` comprueba la participación y recupera el último acuerdo de esa conversación. La tarjeta de negociación y los mensajes se actualizan con consultas espaciadas mientras la pantalla está visible. La escritura y el selector de imágenes están disponibles durante la negociación.

## Historial, perfiles y calendario

`ServiciosService.historial` filtra por participante y estado completado. En Prestados aparece el solicitante y en Utilizados aparece el autor. Los acuerdos antiguos sin fecha siguen el criterio del historial existente. `ValoracionesService.crear` verifica el rol, el estado del servicio y la ausencia de puntuación anterior. `ValoracionesRepository.resumen` calcula AVG y COUNT sobre las valoraciones de servicios cuyas publicaciones pertenecen al prestador. Con puntuaciones 5, 4 y 3 se obtienen 4,0 y tres valoraciones, independientemente de cuántas publicaciones tenga.

El DTO público reúne nombre, apellidos, descripción, avatar, valoración, calendario y publicaciones. Los datos de contacto privados proceden de la consulta autenticada a la cuenta propia. Los avatares muestran iniciales debajo de la imagen para cubrir fotos ausentes y errores de carga. El cambio de foto de perfil muestra «Próximamente». El proyecto carece de destinatario configurado para administración. Las imágenes de chat usan su almacenamiento existente. Las publicaciones conservan su imagen anterior si la tienen. Para subir nuevas imágenes de publicaciones falta un endpoint de carga y almacenamiento accesible desde varios dispositivos.

El calendario presenta siete días y veinticuatro horas. El lunes corresponde a 1 y las franjas ausentes significan NO_DISPONIBLE. Al editar, los cambios se acumulan por día y hora. Cancelar descarta ese borrador. Guardar envía las filas modificadas juntas a `guardarSemana`, que comprueba el titular de cada fila y actualiza la semana en una transacción. El reloj por defecto del servidor usa Europe/Madrid. Mantén ese mismo valor en API_TIME_ZONE.

## Estados, sesión y componentes Android

- **AccesoViewModel** coordina registro e inicio de sesión. El backend exige contraseña no vacía, con algún carácter distinto de espacio y longitud entre 8 y 100. El login permite introducir la contraseña de una cuenta existente aunque el indicador de longitud no esté en verde.
- **SesionLogolling** valida el token mediante el perfil propio. El interceptor de OkHttp adjunta el token a peticiones de la API. Una respuesta 401 de esa API invalida la sesión correspondiente. Confirmar Cerrar sesión descarta la cuenta y su ámbito de ViewModels. Las contraseñas solo se mantienen en memoria.
- **CatalogoViewModel** conserva filtros, paginación y favoritos. La navegación conserva el estado de desplazamiento de Inicio y Buscar. El botón interior de favorito tiene su propia acción.
- **PerfilViewModel** carga el perfil solicitado y expone datos y errores mediante StateFlow. Cada perfil utiliza su identificador como clave. El formulario de publicaciones comparte los campos entre creación y edición y vuelve a cargar los listados al guardar.
- **MensajesViewModel** conserva la bandeja, el chat seleccionado, el borrador y los envíos. Utiliza el ID del mensaje para combinar las páginas. La tarjeta del acuerdo consulta su estado al volver al chat.
- **HistorialViewModel** carga los servicios completados, mantiene el apartado seleccionado y actualiza las estrellas después de guardar.
- **DatosRemotos y accionRemota** se usan en las pantallas nuevas para mostrar carga y ofrecer reintentos o comunicar errores. Una operación en curso deshabilita su botón.

## Contrato de la API utilizado

| Método y ruta bajo /api | Uso |
|---|---|
| POST servicios/solicitar/{publicacion} | Devuelve el acuerdo y el identificador de chat en una misma respuesta. |
| GET servicios/conversacion/{chat} | Último acuerdo del chat accesible al participante. |
| GET servicios/publicacion/{id}/ultimo | Último acuerdo del solicitante autenticado con la publicación. |
| PATCH servicios/{id}/estado?estado=… | Aceptar, iniciar, cancelar, rechazar o registrar la confirmación final individual. |
| GET servicios/historial y POST valoraciones | Consultar servicios completados y puntuar. |
| GET conversaciones y rutas de mensajes existentes | Bandeja con título de publicación, estado y último mensaje. Envío de texto e imágenes. |
| GET usuarios/{id}/perfil | Perfil público, resumen de valoraciones, semana y publicaciones. |
| GET y PATCH usuarios/me | Leer los datos privados propios y modificar nombre, apellidos, descripción y teléfono. |
| PUT usuarios/me/clave | Verificar la contraseña actual y almacenar el nuevo hash. |
| PUT disponibilidad/semana | Guardar la lista de cambios del calendario. |
| GET publicaciones/{id} y GET publicaciones/{id}/disponibilidad | Consultar ficha y banderín. |
| POST publicaciones, PUT y DELETE publicaciones/{id} | Crear, editar y eliminar lógicamente. |

## Archivos y punto de partida

El trabajo se realizó en main con modificaciones locales previas en los controladores, servicios, repositorios, DTO, entidad Servicios, pruebas y scripts SQL. Se integraron esos cambios. La prueba de API se amplió para cubrir negociación y consulta del perfil. La entidad recibió valores predeterminados coherentes con MySQL para las dos marcas nuevas.

En Android se añadieron IntercambioApi, IntercambioDtos, IntercambioRepository, Detalle, Formulario, DialogoPerfil, TarjetaAcuerdo, AvatarUsuario, Peticion y CampoAcceso. Se modificaron navegación, pantallas de catálogo, perfil, calendario, registro, login, chat, bandeja, tarjetas, sesión y modelos de identidad y mensajería. El historial reutiliza sus pantallas y su repositorio. La ubicación sigue siendo el campo único del modelo, que admite provincia y localidad en el mismo texto.

## Migración en Adminer y actualización manual

1. Programa una ventana sin escrituras. Detén solo la API, conserva el JAR anterior, exporta la base completa y guarda copia de los adjuntos. Anota los recuentos de usuarios, publicaciones, servicios, mensajes y valoraciones.
2. En la base existente selecciona **logolling**. La 001 ya está aplicada. Comprueba con `SHOW COLUMNS FROM mensajes LIKE 'imagen'` y `SHOW CREATE TABLE servicios`. Para esta actualización se usa exclusivamente [002_acuerdos_servicios.sql](../database/sql/002_acuerdos_servicios.sql). En una instalación vacía usa el esquema actualizado [Logolling.sql](../database/sql/Logolling.sql) una sola vez.
3. Ejecuta primero el SELECT de duplicados de 002. Si devuelve filas, detente y revisa esos acuerdos con sus titulares antes del ALTER. Ejecuta después los bloques restantes en orden. Comprueba el índice, los estados y los recuentos. La fecha histórica desconocida se conserva como NULL. MySQL confirma los cambios DDL de forma independiente. Si termina el ALTER y falla el INSERT, comprueba el esquema y continúa desde el INSERT.
4. Desde backend/logolling-api ejecuta `bash mvnw clean package`. El ejecutable es `target/logolling-api-0.0.1-SNAPSHOT.jar`. Para reproducir la compilación Android, desde android ejecuta `bash gradlew :app:assembleDebug :app:testDebugUnitTest`. Con un emulador conectado puedes añadir `:app:connectedDebugAndroidTest`.
5. Para el despliegue indicado, copia el JAR nuevo al host con un nombre temporal. Compara su SHA-256 con el local. Con la API detenida sustituye `/DATA/AppData/logolling-api/app.jar` conservando permisos y copia anterior. Recrea **solo** el servicio de API desde su Compose para que vuelva a montar el archivo. Conserva su red, variables privadas, directorio de adjuntos y configuración de zona horaria. Verifica los logs de inicio con Hibernate en validate.
6. Comprueba el catálogo y el 401 de las rutas privadas sin JWT. Inicia sesión desde Android y verifica bandeja y perfiles. Si el arranque falla antes de reabrir el servicio, conserva el diagnóstico y restaura la copia previa de base y JAR. Si ya hay actividad nueva, expórtala y planifica su conciliación antes de restaurar. Un esquema antiguo carece de columnas para representar el nuevo estado de un acuerdo.

## Ensayo manual con dos cuentas

1. En un entorno de desarrollo, entra como Luis sin foto. Edita el perfil y marca dos franjas en distintos días. Cancela, repite y guarda. Vuelve a entrar y comprueba los valores.
2. Crea una publicación sin imagen. Ábrela desde el perfil propio y edita el título. Desde la cuenta de Ana búscala escribiendo y borrando caracteres. Márcala como favorita y consulta el detalle. Abre el perfil de Luis y comprueba que la dirección de correo es privada.
3. Ana solicita el servicio. Debe entrar al chat. Luis abre Mensajes y selecciona la conversación. Intercambiad texto e imagen antes de aceptar. Salid y volved a entrar. Comprueba que se conserva la solicitud.
4. Prueba una denegación y otra solicitud. Después prueba la cancelación tras aceptar y antes de empezar. En el siguiente intento Luis acepta y Ana confirma. Comprueba que ahora los botones de cancelación desaparecen y que borrar la publicación está bloqueado.
5. Luis confirma la finalización y vuelve a abrir el chat. Solo debe aparecer su marca. Ana confirma después. Ambos consultan el historial en sus apartados correspondientes. Ana puntúa con cuatro estrellas y comprueba el resultado en el perfil tras volver a entrar.
6. Solicita otra vez y comprueba que se reutiliza el chat y se conserva la valoración antigua. Cancela la petición, elimina la publicación desde el perfil de Luis y verifica que historial y mensajes siguen presentes.
7. Prueba una contraseña actual incorrecta y una correcta. Cancela el cierre de sesión y luego confírmalo. Entra con la otra cuenta y verifica que no se conservan favoritos ni conversaciones de la anterior.

## Resultados de verificación

Android generó el APK debug. Las 31 pruebas unitarias y las 14 pruebas instrumentadas existentes pasaron en el emulador. Maven generó el JAR con 18 pruebas superadas y una de Testcontainers omitida por falta de Docker.

En un ensayo separado, MySQL Community Server 8.4.13 ejecutó el esquema de main y las migraciones 001 y 002 en una base temporal. Se conservó un servicio antiguo ACEPTADO y se creó su chat. El JAR arrancó con validación de esquema. Dos cuentas registradas mediante REST crearon y editaron una oferta, solicitaron simultáneamente el mismo servicio, intercambiaron un mensaje sin foto, confirmaron el final concurrentemente y consultaron la nota tras el borrado lógico. Las pruebas instrumentadas emplean sus servicios de prueba. Queda la comprobación visual en los móviles del equipo y el ensayo contra vuestra instalación tras el despliegue manual.

La herramienta de Figma permitió identificar la página del documento y alcanzó el límite del plan antes de obtener las pantallas. La implementación visual utiliza las indicaciones escritas, Iosevka y los componentes existentes.
