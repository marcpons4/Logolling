# Entrega de imágenes y contraseñas de Logolling

## Qué cambia

- **Perfil y publicaciones.** Android usa Photo Picker y guarda la selección en el ViewModel hasta confirmar. Retrofit envía los datos junto al archivo. Spring comprueba el JWT, el titular, el formato, el tamaño y las dimensiones. MySQL guarda el nombre UUID. Coil descarga cada imagen de una ruta de la API con el JWT de la sesión. Al sustituirla cambia la URL y el archivo anterior se retira tras confirmar la operación.
- **Chat.** Mantiene el flujo de imágenes sin texto, la vista previa y la ampliación. El almacenamiento usa las mismas comprobaciones que el resto de imágenes. La descarga sigue limitada a los participantes de la conversación.
- **Fallos recuperables.** Si una subida falla, Android conserva la selección. Los datos y el archivo de la publicación se guardan juntos. Los reintentos de un alta con imagen usan la misma clave para recuperar la publicación ya creada. El borrado lógico conserva la referencia de la imagen.
- **Contraseñas.** Android y Spring comprueban entre 8 y 100 caracteres, una mayúscula, un número y un carácter especial al registrar o cambiar la contraseña. El formulario comprueba también la confirmación. El inicio de sesión usa el hash de la cuenta y admite las contraseñas anteriores.

## Problemas resueltos

El botón de foto del perfil solo mostraba un aviso, el formulario de publicaciones carecía de selector y el avatar de Inicio usaba la foto leída al abrir sesión. Ahora el avatar se actualiza al recibir la respuesta del servidor y una cuenta sin foto muestra sus iniciales. La lista de requisitos se retiró del inicio de sesión y se añadió una comprobación independiente para cada requisito de la contraseña nueva.

## Verificación

- Android compiló el APK de depuración y el APK instrumentado. Ejecutó 31 pruebas unitarias y 15 pruebas en el emulador. El catálogo, los favoritos, el chat y el flujo de acuerdo y finalización conservaron sus pruebas.
- Maven compiló el JAR ejecutable. Ejecutó 18 pruebas correctamente y omitió una de Testcontainers por falta de Docker. La prueba de API cubre el rechazo de contraseñas incompletas, la compatibilidad con BCrypt, el cambio de contraseña, los formularios multipart, la sustitución de imágenes, el control de permisos y el borrado lógico.
- El ensayo independiente usó los clientes Retrofit del proyecto con Spring Boot y MySQL Community Server 8.4.13. Dos altas simultáneas con la misma clave crearon una publicación. Verificó la foto de perfil, la imagen de publicación, el envío de un adjunto sin texto, el 403 para un tercero y la lectura de las tres imágenes tras reiniciar la API.

## Archivos de esta entrega

Los nombres siguientes se agrupan por carpeta. La revisión partió de `main` con los cambios locales del catálogo, el calendario y las valoraciones ya presentes.

### Creados

- `android/app/src/main/java/com/marponlac/logolling/` — `data/model/ClaveNueva.kt`, `data/remote/MultipartImagen.kt`, `ui/components/CampoImagen.kt`, `ui/components/ImagenRemota.kt`, `viewmodel/EditorImagenViewModel.kt`.
- `backend/logolling-api/src/main/java/com/logolling/logolling_api/` — `controller/RespuestaImagen.java`, `dto/ReferenciaImagen.java`, `service/AlmacenImagenes.java`, `service/ImagenesCatalogo.java`, `service/LimpiezaImagenes.java`.
- `docs/` — `imagenes-zimaos.md`, `entrega-imagenes.md`.

### Modificados

- Android, datos — `data/remote/FotoPerfil.kt`, `data/remote/SesionLogolling.kt`, `data/remote/api/IntercambioApi.kt`, `data/remote/dto/IntercambioDtos.kt`, `data/repository/IntercambioRepository.kt`, `data/repository/MensajesRepository.kt`.
- Android, interfaz — `ui/components/AvatarUsuario.kt`, `ui/components/TarjetaHistorial.kt`, `ui/components/TarjetaPublicacion.kt`, `ui/navigation/LogollingConSesion.kt`, `ui/navigation/NavegacionLogolling.kt`, `ui/screens/auth/CampoAcceso.kt`, `ui/screens/auth/Login.kt`, `ui/screens/auth/Registro.kt`, `ui/screens/inicio/InicioScreen.kt`, `ui/screens/mensajes/MensajesScreen.kt`, `ui/screens/perfil/DialogoPerfil.kt`, `ui/screens/perfil/PantallaPerfil.kt`, `ui/screens/publicaciones/Detalle.kt`, `ui/screens/publicaciones/Formulario.kt`.
- Android, pruebas — `AccesoComposeTest.kt`, `EnsayoTemporal.kt`, `HistorialViewModelTest.kt`.
- Spring Boot, controladores — `MensajesController.java`, `PublicacionesController.java`, `UsuariosController.java`.
- Spring Boot, DTO y errores — `CambioClaveDTO.java`, `ConversacionDTO.java`, `FichaCatalogo.java`, `RegistroDTO.java`, `ManejadorErrores.java`.
- Spring Boot, repositorios — `MensajesRepository.java`, `PublicacionesRepository.java`, `UsuariosRepository.java`.
- Spring Boot, servicios — `ConversacionesService.java`, `ImagenesMensajes.java`, `MensajesService.java`, `PublicacionesService.java`, `ServiciosService.java`, `UsuariosService.java`.
- Spring Boot, pruebas — `ApiPrivadaTests.java`, `HistorialTests.java`, `LogollingApiApplicationTests.java`.
- Configuración y documentación — `backend/logolling-api/.env.example`, `backend/logolling-api/compose.yaml`, `backend/logolling-api/src/main/resources/application.properties`, `docs/despliegue-zimaos.md`.

## Pendiente en ZimaOS

Sigue la [guía de despliegue](imagenes-zimaos.md) para conservar el volumen anterior de chat, preparar los permisos, editar el Compose e instalar el JAR. La comprobación de la instancia real queda pendiente. Si hay fotos antiguas que solo apuntaban a un teléfono o a una web, vuelve a seleccionarlas desde Android. La mejora usa las columnas de imágenes existentes. La migración 003 pertenece al catálogo y se necesita únicamente si todavía no está aplicada.
