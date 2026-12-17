package com.logolling.logolling_api.service;

import com.logolling.logolling_api.exception.ErrorApi;
import com.logolling.logolling_api.exception.RecursoNoEncontradoException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.*;
import java.util.UUID;

/** Guarda los adjuntos en el volumen privado de la API. El cliente nunca decide la ruta. */
@Component
public class ImagenesMensajes {
    private static final Logger LOG = LoggerFactory.getLogger(ImagenesMensajes.class);
    private static final long MAX_BYTES = 5L * 1024 * 1024;
    private final Path directorio;

    public ImagenesMensajes(@Value("${logolling.imagenes.directorio}") String directorio) {
        this.directorio = Path.of(directorio).toAbsolutePath().normalize();
    }

    String guardar(MultipartFile imagen) {
        String nombre = UUID.randomUUID() + validar(imagen);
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
            throw new UncheckedIOException(e);
        } catch (IOException e) {
            descartar(nombre);
            throw new UncheckedIOException(e);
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
                lector.read(0, opciones);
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
        if (nombre == null || !nombre.matches("[0-9a-f-]{36}\\.(jpg|png)"))
            throw new RecursoNoEncontradoException("Imagen no encontrada");
        Path archivo = directorio.resolve(nombre);
        if (!Files.isRegularFile(archivo, LinkOption.NOFOLLOW_LINKS))
            throw new RecursoNoEncontradoException("Imagen no encontrada");
        return new FileSystemResource(archivo);
    }

    void descartar(String nombre) {
        try {
            Files.deleteIfExists(directorio.resolve(nombre));
        } catch (IOException e) {
            LOG.warn("No se pudo descartar el adjunto incompleto {}", nombre, e);
        }
    }
}
