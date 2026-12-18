package com.logolling.logolling_api.service;

import com.logolling.logolling_api.exception.ErrorApi;
import com.logolling.logolling_api.exception.RecursoNoEncontradoException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.*;
import java.util.UUID;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.time.Instant;

import static com.logolling.logolling_api.dto.ReferenciaImagen.esNombre;

/** Cada tipo de imagen usa un directorio privado y las mismas comprobaciones. */
class AlmacenImagenes {
    private static final Logger LOG = LoggerFactory.getLogger(AlmacenImagenes.class);
    private static final long MAX_BYTES = 5L * 1024 * 1024;
    private final Path directorio;

    AlmacenImagenes(String directorio) {
        this.directorio = Path.of(directorio).toAbsolutePath().normalize();
    }

    String guardar(MultipartFile imagen) {
        return guardar(imagen, UUID.randomUUID());
    }

    private String guardar(MultipartFile imagen, UUID id) {
        String nombre = id + validar(imagen);
        Path archivo = directorio.resolve(nombre);
        try {
            Files.createDirectories(directorio);
            try (var entrada = imagen.getInputStream();
                 var salida = Files.newOutputStream(archivo, StandardOpenOption.CREATE_NEW)) {
                entrada.transferTo(salida);
            }
            return nombre;
        } catch (FileAlreadyExistsException e) {
            // CREATE_NEW evita sobrescribir un fichero incluso en caso de colisión.
            throw new UncheckedIOException("No se pudo escribir la imagen", e);
        } catch (IOException e) {
            descartar(nombre);
            throw new UncheckedIOException("No se pudo escribir la imagen", e);
        }
    }

    /** Leemos el formato y las dimensiones reales antes de aceptar los datos del selector. */
    private String validar(MultipartFile imagen) {
        if (imagen.getSize() > MAX_BYTES)
            throw new ErrorApi(HttpStatus.CONTENT_TOO_LARGE, "La imagen supera los 5 MiB");
        if (imagen.isEmpty()) throw imagenInvalida();

        try (var entrada = imagen.getInputStream();
             var datos = new MemoryCacheImageInputStream(entrada)) {
            var lectores = ImageIO.getImageReaders(datos);
            if (!lectores.hasNext()) throw imagenInvalida();
            var lector = lectores.next();
            try {
                String formato = lector.getFormatName();
                boolean jpeg = "JPEG".equalsIgnoreCase(formato) && "image/jpeg".equals(imagen.getContentType());
                boolean png = "PNG".equalsIgnoreCase(formato) && "image/png".equals(imagen.getContentType());
                if (!jpeg && !png) throw imagenInvalida();

                lector.setInput(datos);
                int ancho = lector.getWidth(0);
                int alto = lector.getHeight(0);
                if (ancho > 8192 || alto > 8192 || (long) ancho * alto > 20_000_000L)
                    throw new ErrorApi(HttpStatus.BAD_REQUEST, "La imagen supera las dimensiones admitidas");

                // Comprobamos que se puede decodificar sin reservar memoria para todos los píxeles.
                var opciones = lector.getDefaultReadParam();
                opciones.setSourceSubsampling(4, 4, 0, 0);
                var avisos = new AtomicBoolean();
                lector.addIIOReadWarningListener((origen, aviso) -> avisos.set(true));
                lector.read(0, opciones);
                if (avisos.get()) throw imagenInvalida();
                return jpeg ? ".jpg" : ".png";
            } finally {
                lector.dispose();
            }
        } catch (IOException | IllegalArgumentException e) {
            throw imagenInvalida();
        }
    }

    private ErrorApi imagenInvalida() {
        return new ErrorApi(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Selecciona una imagen JPEG o PNG válida");
    }

    Resource abrir(String nombre) {
        if (!esNombre(nombre))
            throw new RecursoNoEncontradoException("Imagen no encontrada");
        Path archivo = directorio.resolve(nombre);
        if (!Files.isRegularFile(archivo, LinkOption.NOFOLLOW_LINKS))
            throw new RecursoNoEncontradoException("Imagen no encontrada");
        return new FileSystemResource(archivo);
    }

    private void descartar(String nombre) {
        if (!esNombre(nombre)) return;
        try {
            Files.deleteIfExists(directorio.resolve(nombre));
        } catch (IOException e) {
            LOG.warn("No se pudo descartar la imagen {}", nombre, e);
        }
    }

    String cambiar(String anterior, MultipartFile imagen, boolean eliminar) {
        if (imagen != null && eliminar) {
            throw new ErrorApi(HttpStatus.BAD_REQUEST, "Elige entre cambiar o eliminar la imagen");
        }
        if (imagen == null && !eliminar) return anterior;
        String nuevo = imagen == null ? null : guardar(imagen);
        limpiarTrasTransaccion(anterior, nuevo);
        return nuevo;
    }

    String guardarAlta(MultipartFile imagen, UUID id) {
        // El llamador ya ha comprobado con el perfil bloqueado que estos nombres no tienen referencia.
        descartar(id + ".jpg");
        descartar(id + ".png");
        String nombre = guardar(imagen, id);
        limpiarTrasTransaccion(null, nombre);
        return nombre;
    }

    private void limpiarTrasTransaccion(String anterior, String nuevo) {
        // Conservamos el archivo anterior hasta que MySQL confirme el cambio.
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int estado) {
                if (estado == STATUS_COMMITTED) descartar(anterior);
                if (estado == STATUS_ROLLED_BACK) descartar(nuevo);
            }
        });
    }

    void limpiar(Set<String> referencias, Instant antesDe) {
        if (!Files.isDirectory(directorio)) return;
        try (var archivos = Files.newDirectoryStream(directorio)) {
            for (Path archivo : archivos) {
                String nombre = archivo.getFileName().toString();
                if (esNombre(nombre) && !referencias.contains(nombre)
                        && Files.isRegularFile(archivo, LinkOption.NOFOLLOW_LINKS)
                        && Files.getLastModifiedTime(archivo, LinkOption.NOFOLLOW_LINKS).toInstant().isBefore(antesDe)) {
                    descartar(nombre);
                }
            }
        } catch (IOException e) {
            LOG.warn("No se pudo terminar la limpieza de imágenes", e);
        }
    }
}
