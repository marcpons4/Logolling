# Entrega de Alex · Mensajes e historial

La base de trabajo es `Alex` en `43e5e54`. La revisión de `origin/main` corresponde a `c6d7eb6`. La integración es selectiva y local. Se han reutilizado las clases de servidor del equipo, sin sustituir el proyecto Android por el de otra rama.

## Conectar la sesión Android

El `onLogin` de `AppNavigation.kt` en main aún no entrega una sesión. El equipo de autenticación debe llamar a `SesionLogolling.conectar(respuesta.token)` en su corrutina después de obtener el JWT y al restaurarlo, antes de mostrar `LogollingConSesion()`. Debe tratar los errores de red y de sesión al hacer esa llamada. Para salir se usa `SesionLogolling.cerrar()`. La sesión de estas pantallas solo vive en memoria. El almacenamiento seguro y la renovación de credenciales corresponden al login compartido.

`conectar` llama a `GET /api/usuarios/me`. Su ID sirve para comparar emisores. Spring comprueba por separado la identidad del JWT y la pertenencia a cada recurso. Cada cuenta tiene su propio conjunto de ViewModels. Sin sesión se conserva el catálogo de Alex y se indica que las secciones privadas requieren identificación.

- Mensajes abre siempre la bandeja. Al tocar una fila se conserva su ID real. La flecha, el botón Atrás y pulsar de nuevo Mensajes devuelven al listado.
- Usuario → Historial de servicios conserva los cinco destinos. La función `NavegacionLogolling` admite el contenido de perfil cuando se integre. El botón de historial seguirá fuera del contenido de perfil.
- El inicio de un chat desde el detalle de una publicación corresponde al flujo de detalle del equipo. Puede usar el `POST /api/conversaciones` existente con `idPublicacion` e `idInteresado`. No se abre un chat por defecto.
- Inicio, Buscar y Favoritos conservan el estado compartido de catálogo y el mapa de favoritos por sesión de Alex. La sincronización persistente de favoritos en Android quedará para la integración del equipo. No se ha añadido una segunda navegación, login, registro, perfil ni editor de publicaciones.

### Probar sin esperar a la pantalla de login

Solo la variante debug admite una entrada temporal en el directorio privado de la app. Usa un JWT de pruebas vigente emitido por la misma API. El archivo se consume una vez, se borra al leerlo y se valida contra el servidor. El token no se incluye en el APK, en los parámetros de compilación ni en un Intent exportado. En Bash, con un único emulador conectado, desde `android/`:

```bash
./gradlew :app:installDebug
paquete=com.marponlac.logolling
adb shell am force-stop "$paquete"
adb shell run-as "$paquete" mkdir -p no_backup
read -rs -p 'JWT de pruebas sin Bearer ' token
printf '%s' "$token" | adb shell -T run-as "$paquete" sh -c "'cat > no_backup/sesion.jwt'"
unset token
adb shell am start -n "$paquete/.MainActivity"
```

Para una API local aislada que escuche en 18080, usa `adb reverse tcp:18080 tcp:18080` y añade `-PlogollingApiUrl=http://127.0.0.1:18080/` al comando de instalación. Para retirar el reenvío ejecuta `adb reverse --remove tcp:18080`. La dirección debug predeterminada es `http://100.114.119.37:8080/`. Para publicar hace falta configurar una URL HTTPS real con `-PlogollingApiUrlRelease=https://dominio-del-equipo/` y firmar el APK.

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

Al preparar la integración Git, conservar las versiones reconciliadas de los controladores, DTO, repositorios, servicios, configuración y pruebas de esta rama. Hay archivos añadidos en ambas ramas con el mismo nombre. En Android conservar el catálogo, las dependencias, los recursos y la barra de Alex, y montar `LogollingConSesion()` en el destino de inicio del equipo. La aplicación no debe utilizar el cliente provisional de main con el puerto 8001.

Consulta el [procedimiento para ZimaOS](../docs/despliegue-zimaos.md) y el [contrato del catálogo](../docs/conexion-catalogo.md).

## Comprobaciones del 16 de diciembre de 2026

| Prueba | Resultado |
| --- | --- |
| Gradle, `:app:assembleDebug` y `:app:assembleRelease` | APK debug y APK release sin firmar generados. La URL release sigue pendiente. |
| `:app:test` | 31 pruebas unitarias correctas en debug, la variante de pruebas configurada por el proyecto. |
| `:app:connectedDebugAndroidTest` | 13 pruebas instrumentadas correctas en Medium Phone, Android 17. Incluyen el catálogo, navegación, chat, previsualización, desplazamiento y estrellas. |
| `:app:lintDebug` y `:app:lintRelease` | 0 errores y 22 avisos en cada variante. Afectan a versiones, etiqueta del manifiesto, nombres y recursos existentes. |
| `./mvnw clean verify` con Java 21 | JAR generado. 18 pruebas correctas con Mockito, MockMvc, H2 y JWT. Se omitió la de Testcontainers al no haber Docker. |
| MySQL 8.0.46 local | Pasó la prueba de integración de catálogo, favoritos y API privada con una copia temporal que sustituía Testcontainers por una instancia aislada en loopback. Se importaron el esquema y la migración en una base vacía. No se ha verificado MySQL 8.4 en Docker. |
| Prueba manual de extremo a extremo | Emulador y API local con dos cuentas de prueba. Se verificaron la bandeja, el envío de texto, el selector, la previsualización y el envío de una foto. Llegaron texto e imagen por actualización periódica y se comprobó la ampliación. Se verificaron los nombres relativos en MySQL y una nota de cinco estrellas tras reiniciar la app y volver a validar la sesión. |

Se mantuvo intacto el servidor real. Quedan por validar el montaje persistente y la conexión desde la red de ZimaOS tras el despliegue manual. Se revisó el diseño en el emulador con los colores y recursos del proyecto. La única captura en el repositorio muestra el esquema de base de datos. No se pudo cotejar la composición con una captura de Figma.

## Inventario respecto a Alex en 43e5e54

Los nombres se agrupan por carpeta desde la raíz del repositorio. Los archivos retirados se sustituyen por los controladores, DTO, enums, entidades, repositorios y servicios compartidos. No se elimina ninguna tabla, columna ni registro.

### Creados en Alex (43)

- `android/app/src/androidTest/java/com/marponlac/logolling/` — `HistorialComposeTest.kt`, `MensajesComposeTest.kt`
- `android/app/src/debug/java/com/marponlac/logolling/` — `AplicacionDebug.kt`
- `android/app/src/main/java/com/marponlac/logolling/data/model/` — `Mensajeria.kt`, `ServicioCompletado.kt`
- `android/app/src/main/java/com/marponlac/logolling/data/remote/` — `FotoPerfil.kt`, `SesionLogolling.kt`
- `android/app/src/main/java/com/marponlac/logolling/data/remote/api/` — `HistorialApi.kt`, `MensajesApi.kt`, `SesionApi.kt`
- `android/app/src/main/java/com/marponlac/logolling/data/remote/dto/` — `HistorialDtos.kt`, `IdentidadDto.kt`, `MensajesDtos.kt`
- `android/app/src/main/java/com/marponlac/logolling/data/repository/` — `HistorialRepository.kt`, `MensajesRepository.kt`, `SelectorImagen.kt`
- `android/app/src/main/java/com/marponlac/logolling/ui/components/` — `EditorMensaje.kt`, `FechaLocal.kt`, `ImagenMensaje.kt`, `TarjetaHistorial.kt`
- `android/app/src/main/java/com/marponlac/logolling/ui/navigation/` — `LogollingConSesion.kt`
- `android/app/src/main/java/com/marponlac/logolling/ui/screens/` — `ChatScreen.kt`, `HistorialScreen.kt`, `MensajesScreen.kt`
- `android/app/src/main/java/com/marponlac/logolling/viewmodel/` — `HistorialViewModel.kt`, `MensajesViewModel.kt`
- `android/app/src/main/res/drawable/` — `ic_adjuntar_imagen.xml`, `ic_enviar_mensaje.xml`, `ic_estrella_historial.xml`, `ic_ojo_historial.xml`
- `android/app/src/test/java/com/marponlac/logolling/data/` — `HistorialRepositoryTest.kt`, `MensajesRepositoryTest.kt`, `SesionLogollingTest.kt`
- `android/app/src/test/java/com/marponlac/logolling/viewmodel/` — `HistorialViewModelTest.kt`, `MensajesViewModelTest.kt`
- `backend/logolling-api/src/main/java/com/logolling/logolling_api/dto/` — `FichaCatalogo.java`, `FranjaActual.java`, `HistorialDTO.java`
- `backend/logolling-api/src/main/java/com/logolling/logolling_api/service/` — `ImagenesMensajes.java`
- `backend/logolling-api/src/test/java/com/logolling/logolling_api/` — `ApiPrivadaTests.java`, `HistorialTests.java`
- `backend/logolling-api/src/test/java/com/logolling/logolling_api/service/` — `MensajesServiceTests.java`
- `database/sql/` — `001_mensajes_imagen.sql`

### Incorporados sin cambios desde main (37)

- `backend/logolling-api/src/main/java/com/logolling/logolling_api/controller/` — `AuthController.java`, `DisponibilidadSemanalController.java`, `TiposServicioController.java`, `UsuariosController.java`
- `backend/logolling-api/src/main/java/com/logolling/logolling_api/dto/` — `AuthResponseDTO.java`, `CrearConversacionDTO.java`, `CrearDisponibilidadDTO.java`, `CrearPublicacionDTO.java`, `CrearServicioDTO.java`, `CrearUsuarioDTO.java`, `CrearValoracionDTO.java`, `DisponibilidadDTO.java`, `FavoritoDTO.java`, `LoginDTO.java`, `PublicacionDTO.java`, `RegistroDTO.java`, `ServicioDTO.java`, `UsuarioDTO.java`, `ValoracionDTO.java`
- `backend/logolling-api/src/main/java/com/logolling/logolling_api/entity/` — `Conversaciones.java`, `Favoritos.java`, `Publicaciones.java`, `Servicios.java`, `TiposServicio.java`, `Usuarios.java`, `Valoraciones.java`
- `backend/logolling-api/src/main/java/com/logolling/logolling_api/exception/` — `RecursoNoEncontradoException.java`, `ReglaNegocioException.java`
- `backend/logolling-api/src/main/java/com/logolling/logolling_api/repository/` — `TiposServicioRepository.java`, `UsuariosRepository.java`, `ValoracionesRepository.java`
- `backend/logolling-api/src/main/java/com/logolling/logolling_api/security/` — `JwtAuthenticationFilter.java`, `JwtService.java`
- `backend/logolling-api/src/main/java/com/logolling/logolling_api/service/` — `AuthService.java`, `DisponibilidadSemanalService.java`, `PublicacionesService.java`, `UsuariosService.java`

### Incorporados desde main y adaptados (24)

- `backend/logolling-api/src/main/java/com/logolling/logolling_api/config/` — `SecurityConfig.java`
- `backend/logolling-api/src/main/java/com/logolling/logolling_api/controller/` — `ConversacionesController.java`, `FavoritosController.java`, `MensajesController.java`, `PublicacionesController.java`, `ServiciosController.java`, `ValoracionesController.java`
- `backend/logolling-api/src/main/java/com/logolling/logolling_api/dto/` — `ConversacionDTO.java`, `CrearMensajeDTO.java`, `MensajeDTO.java`, `TipoServicioDTO.java`
- `backend/logolling-api/src/main/java/com/logolling/logolling_api/entity/` — `Mensajes.java`
- `backend/logolling-api/src/main/java/com/logolling/logolling_api/exception/` — `GlobalExceptionHandler.java`
- `backend/logolling-api/src/main/java/com/logolling/logolling_api/repository/` — `ConversacionesRepository.java`, `FavoritosRepository.java`, `MensajesRepository.java`, `PublicacionesRepository.java`, `ServiciosRepository.java`
- `backend/logolling-api/src/main/java/com/logolling/logolling_api/service/` — `ConversacionesService.java`, `FavoritosService.java`, `MensajesService.java`, `ServiciosService.java`, `TiposServicioService.java`, `ValoracionesService.java`

### Modificados (27)

- `android/` — `INTEGRACION_MAIN.md`
- `android/app/src/androidTest/java/com/marponlac/logolling/` — `CatalogoComposeTest.kt`
- `android/app/src/debug/` — `AndroidManifest.xml`
- `android/app/src/main/java/com/marponlac/logolling/` — `MainActivity.kt`
- `android/app/src/main/java/com/marponlac/logolling/data/remote/` — `RetrofitClient.kt`
- `android/app/src/main/java/com/marponlac/logolling/ui/components/` — `TarjetaPublicacion.kt`
- `android/app/src/main/java/com/marponlac/logolling/ui/navigation/` — `NavegacionLogolling.kt`
- `android/app/src/main/java/com/marponlac/logolling/viewmodel/` — `CatalogoViewModel.kt`
- `backend/logolling-api/` — `.dockerignore`, `.env.example`, `.gitignore`, `compose.yaml`, `pom.xml`
- `backend/logolling-api/src/main/java/com/logolling/logolling_api/entity/` — `DisponibilidadSemanal.java`, `DisponibilidadSemanalId.java`, `FavoritoId.java`
- `backend/logolling-api/src/main/java/com/logolling/logolling_api/exception/` — `ManejadorErrores.java`
- `backend/logolling-api/src/main/java/com/logolling/logolling_api/repository/` — `DisponibilidadSemanalRepository.java`
- `backend/logolling-api/src/main/java/com/logolling/logolling_api/service/` — `CatalogoService.java`, `DisponibilidadService.java`
- `backend/logolling-api/src/main/resources/` — `application.properties`
- `backend/logolling-api/src/test/java/com/logolling/logolling_api/` — `CatalogoControllerTests.java`, `LogollingApiApplicationTests.java`
- `database/` — `README.md`
- `docs/` — `README.md`, `conexion-catalogo.md`, `despliegue-zimaos.md`

### Retirados al consolidar el backend (14)

- `backend/logolling-api/src/main/java/com/logolling/logolling_api/controller/` — `CatalogoController.java`
- `backend/logolling-api/src/main/java/com/logolling/logolling_api/dto/` — `DisponibilidadDto.java`, `PublicacionDto.java`, `TipoServicioDto.java`
- `backend/logolling-api/src/main/java/com/logolling/logolling_api/entity/` — `EstadoDisponibilidad.java`, `EstadoPublicacion.java`, `Favorito.java`, `Modalidad.java`, `Publicacion.java`, `TipoServicio.java`
- `backend/logolling-api/src/main/java/com/logolling/logolling_api/repository/` — `FavoritoRepository.java`, `PublicacionRepository.java`, `TipoServicioRepository.java`
- `backend/logolling-api/src/main/java/com/logolling/logolling_api/service/` — `FavoritoService.java`
