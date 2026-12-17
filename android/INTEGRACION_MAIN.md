# Integración de Logolling

## Acceso y navegación

MainActivity aplica el tema y abre LogollingConSesion. Login y Registro envían el correo y la contraseña a la API. Tras recibir el JWT, Android consulta el perfil en `/api/usuarios/me`. La sesión vive en memoria. Al salir, caducar la sesión o finalizar el proceso, se vuelve al formulario de acceso.

Inicio, Buscar y Favoritos comparten el catálogo y los favoritos de la cuenta. Mensajes abre la bandeja. Usuario reúne los datos del perfil, el calendario semanal, el cierre de sesión y la entrada al historial. Las franjas se guardan por día y hora. La cuadrícula muestra tres horas a la vez para poder editar cada fila del esquema original.

## Pantallas pendientes

El detalle completo de publicación y el editor de publicaciones quedan pendientes de diseño e implementación. El futuro detalle podrá abrir una conversación mediante `POST /api/conversaciones` y dirigir al chat del ID devuelto. Las listas y tarjetas existentes siguen en el catálogo.

## Contratos de las pantallas privadas

Todas las rutas de la tabla llevan el prefijo `/api` y requieren `Authorization: Bearer <JWT>`.

| Método y ruta | Uso |
| --- | --- |
| GET `/conversaciones` | Propietario o interesado. Incluye nombre, apellidos, foto del interlocutor, último mensaje, fecha y número de recibidos sin leer. Las conversaciones vacías se colocan al final. |
| GET `/conversaciones/{id}` | Una conversación de la sesión. Se mantiene la ruta antigua por interesado para consultas propias. |
| GET `/mensajes/conversacion/{id}` | Android pide `limite=50` y usa `antesDe` para páginas anteriores o `despuesDe` sin límite para novedades. Sin parámetros se conserva la lectura completa de main. |
| POST `/mensajes` | JSON con `idConversacion`, `idEmisor` y `contenido` de 1 a 4000 caracteres. Se contrasta el emisor con el principal. |
| POST `/mensajes/conversacion/{id}/imagen` | Multipart con el campo `imagen`. Devuelve el mensaje con una ruta de API relativa. |
| GET `/mensajes/{id}/imagen` | Descarga privada con JWT y `Cache-Control: no-store`. Coil usa la sesión y no conserva los adjuntos en disco. |
| PATCH `/mensajes/conversacion/{id}/leidos?hasta={idMensaje}` | Confirma solo mensajes del otro participante, hasta el ID recibido. Se conserva el PATCH individual de main. |
| GET `/servicios/historial` | Servicios completados de la sesión por fecha descendente. Incluye el papel del usuario, los datos del otro participante, la publicación y la nota, si existe. |
| POST `/valoraciones` | `idServicio`, `puntuacion` de 1 a 5 y comentario opcional. Solo puede crearla el solicitante del servicio completado. |
| GET `/valoraciones/{idServicio}` | Ambos participantes pueden leer la nota. Ante un 409 al reintentar, Android consulta la nota guardada. |

La actualización se detiene al salir de la pantalla o pasar la aplicación a segundo plano. La bandeja se consulta cada 8 segundos y el chat cada 4. Los intervalos se cuentan al terminar la petición anterior. El historial se recarga al entrar. La pestaña Prestados muestra al solicitante y la puntuación recibida en modo lectura. Utilizados muestra al propietario y permite valorar una vez. Los completados no se pueden borrar ni volver a otro estado. Se conserva la fecha del servicio y, si falta al completarlo, se toma la hora del servidor. Los registros antiguos sin fecha muestran «Sin fecha».

## Integración del servidor

Se ha mantenido una sola entidad JPA por tabla y un controlador por recurso. Las consultas de catálogo de Alex usan las entidades y los repositorios de main. Se retiraron los nombres singulares duplicados y se incorporaron sus consultas a las clases compartidas. Las lecturas paginadas devuelven fichas activas. La consulta autenticada sin parámetros conserva el array de main. Las categorías exponen tanto `idTipoServicio` como `id`. El detalle activo incluye `idPublicacion`, `idTipoServicio`, `id` y la categoría anidada.

## Despliegue

Consulta la [guía de ZimaOS](../docs/despliegue-zimaos.md). Debug usa la URL de desarrollo por Tailscale. Release requiere especificar la propiedad Gradle `logollingApiUrlRelease` con la dirección HTTPS del entorno.
