package com.logolling.logolling_api.exception;

import com.logolling.logolling_api.dto.ErrorDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.*;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.*;

@org.springframework.core.annotation.Order(org.springframework.core.Ordered.LOWEST_PRECEDENCE)
@RestControllerAdvice
public class ManejadorErrores {
    private static final Logger LOG = LoggerFactory.getLogger(ManejadorErrores.class);

    @ExceptionHandler(ErrorApi.class)
    public ResponseEntity<ErrorDto> errorApi(ErrorApi error) {
        return ResponseEntity.status(error.getEstado())
                .body(new ErrorDto(error.getEstado().value(), error.getMessage()));
    }

    @ExceptionHandler(TypeMismatchException.class)
    public ResponseEntity<ErrorDto> tipoIncorrecto() {
        return ResponseEntity.badRequest().body(new ErrorDto(400, "Parámetros de la petición incorrectos"));
    }

    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    public ResponseEntity<ErrorDto> prohibido() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErrorDto(403, "Acceso denegado"));
    }

    @ExceptionHandler(org.springframework.web.multipart.MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorDto> imagenDemasiadoGrande() {
        return ResponseEntity.status(HttpStatus.CONTENT_TOO_LARGE)
                .body(new ErrorDto(413, "La imagen supera los 5 MiB"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDto> errorInesperado(Exception error) {
        if (error instanceof ErrorResponse respuesta && respuesta.getStatusCode().is4xxClientError()) {
            int codigo = respuesta.getStatusCode().value();
            String mensaje = switch (codigo) {
                case 400 -> "Parámetros o cuerpo de la petición incorrectos";
                case 404 -> "Recurso inexistente";
                default -> "No se pudo procesar la petición";
            };
            return ResponseEntity.status(codigo).headers(respuesta.getHeaders()).body(new ErrorDto(codigo, mensaje));
        }
        LOG.error("Error interno de la API", error);
        return ResponseEntity.internalServerError().body(new ErrorDto(500, "Error interno"));
    }
}
