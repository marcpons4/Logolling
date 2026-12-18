-- Logolling: modelo simplificado de nueve tablas
-- MySQL 8.0.16 o superior (restricciones CHECK aplicadas).
-- No elimina bases de datos ni tablas existentes.
CREATE DATABASE IF NOT EXISTS logolling
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE logolling;

CREATE TABLE usuarios (
    id_usuario BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    email VARCHAR(254) NOT NULL UNIQUE,
    contrasena_hash VARCHAR(255) NOT NULL,
    foto_perfil VARCHAR(500),
    descripcion VARCHAR(1000),
    telefono VARCHAR(20),
    es_admin BOOLEAN NOT NULL DEFAULT FALSE,
    activo BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE tipos_servicio (
    id_tipo_servicio INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(60) NOT NULL UNIQUE,
    icono VARCHAR(50) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE publicaciones (
    id_publicacion BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_usuario BIGINT NOT NULL,
    titulo VARCHAR(100) NOT NULL,
    descripcion TEXT NOT NULL,
    imagen VARCHAR(500),
    modalidad ENUM('PRESENCIAL','ONLINE','AMBAS') NOT NULL,
    ubicacion VARCHAR(150),
    estado ENUM('ACTIVA','PAUSADA','FINALIZADA','ELIMINADA','BLOQUEADA') NOT NULL DEFAULT 'ACTIVA',
    CONSTRAINT fk_publicacion_usuario FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario)
) ENGINE=InnoDB;

CREATE TABLE publicaciones_tipos_servicio (
    id_publicacion BIGINT NOT NULL,
    id_tipo_servicio INT NOT NULL,
    PRIMARY KEY (id_publicacion, id_tipo_servicio),
    KEY ix_publicacion_categoria_tipo (id_tipo_servicio, id_publicacion),
    CONSTRAINT fk_categoria_publicacion FOREIGN KEY (id_publicacion)
        REFERENCES publicaciones(id_publicacion) ON DELETE CASCADE,
    CONSTRAINT fk_categoria_tipo FOREIGN KEY (id_tipo_servicio)
        REFERENCES tipos_servicio(id_tipo_servicio)
) ENGINE=InnoDB;

CREATE TABLE favoritos (
    id_usuario BIGINT NOT NULL,
    id_publicacion BIGINT NOT NULL,
    PRIMARY KEY (id_usuario, id_publicacion),
    CONSTRAINT fk_favorito_usuario FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario) ON DELETE CASCADE,
    CONSTRAINT fk_favorito_publicacion FOREIGN KEY (id_publicacion) REFERENCES publicaciones(id_publicacion) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE disponibilidad_semanal (
    id_usuario BIGINT NOT NULL,
    dia_semana TINYINT NOT NULL COMMENT '1=Lunes, 7=Domingo',
    hora TIME NOT NULL COMMENT 'Inicio de una franja de una hora',
    estado ENUM('DISPONIBLE','PREGUNTAR','NO_DISPONIBLE') NOT NULL DEFAULT 'NO_DISPONIBLE',
    PRIMARY KEY (id_usuario, dia_semana, hora),
    CONSTRAINT chk_dia_semana CHECK (dia_semana BETWEEN 1 AND 7),
    CONSTRAINT chk_hora CHECK (hora BETWEEN '00:00:00' AND '23:00:00' AND MINUTE(hora)=0 AND SECOND(hora)=0),
    CONSTRAINT fk_disponibilidad_usuario FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE conversaciones (
    id_conversacion BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_publicacion BIGINT NOT NULL,
    id_interesado BIGINT NOT NULL,
    CONSTRAINT uq_conversacion UNIQUE (id_publicacion, id_interesado),
    CONSTRAINT fk_conversacion_publicacion FOREIGN KEY (id_publicacion) REFERENCES publicaciones(id_publicacion),
    CONSTRAINT fk_conversacion_interesado FOREIGN KEY (id_interesado) REFERENCES usuarios(id_usuario)
) ENGINE=InnoDB;

CREATE TABLE mensajes (
    id_mensaje BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_conversacion BIGINT NOT NULL,
    id_emisor BIGINT NOT NULL,
    contenido TEXT NOT NULL,
    imagen VARCHAR(64) NULL,
    fecha_envio DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    leido BOOLEAN NOT NULL DEFAULT FALSE,
    INDEX idx_mensajes_chat_fecha (id_conversacion, fecha_envio),
    CONSTRAINT fk_mensaje_conversacion FOREIGN KEY (id_conversacion) REFERENCES conversaciones(id_conversacion),
    CONSTRAINT fk_mensaje_emisor FOREIGN KEY (id_emisor) REFERENCES usuarios(id_usuario)
) ENGINE=InnoDB;

CREATE TABLE servicios (
    id_servicio BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_publicacion BIGINT NOT NULL,
    id_solicitante BIGINT NOT NULL,
    estado ENUM('PENDIENTE','ACEPTADO','COMPLETADO','CANCELADO','EN_CURSO','RECHAZADO') NOT NULL DEFAULT 'PENDIENTE',
    fecha_servicio DATETIME,
    fecha_solicitud DATETIME NULL,
    fecha_inicio DATETIME NULL,
    ultima_actividad DATETIME NULL,
    fin_solicitante BOOLEAN NOT NULL DEFAULT FALSE,
    fin_prestador BOOLEAN NOT NULL DEFAULT FALSE,
    activo_unico TINYINT GENERATED ALWAYS AS (IF(estado IN ('PENDIENTE','ACEPTADO','EN_CURSO'), 1, NULL)) STORED,
    UNIQUE KEY uq_acuerdo_activo (id_publicacion,id_solicitante,activo_unico),
    CONSTRAINT fk_servicio_publicacion FOREIGN KEY (id_publicacion) REFERENCES publicaciones(id_publicacion),
    CONSTRAINT fk_servicio_solicitante FOREIGN KEY (id_solicitante) REFERENCES usuarios(id_usuario)
) ENGINE=InnoDB;

CREATE TABLE valoraciones (
    id_servicio BIGINT PRIMARY KEY,
    puntuacion TINYINT NOT NULL,
    comentario VARCHAR(500),
    CONSTRAINT chk_puntuacion CHECK (puntuacion BETWEEN 1 AND 5),
    CONSTRAINT fk_valoracion_servicio FOREIGN KEY (id_servicio) REFERENCES servicios(id_servicio)
) ENGINE=InnoDB;

-- Reglas de negocio que debe comprobar la API:
-- 1. Solo el propietario de una publicacion y el interesado pueden leer/enviar mensajes de su chat.
-- 2. Un usuario no puede solicitar su propia publicacion ni abrir un chat consigo mismo.
-- 3. Solo el solicitante puede valorar un servicio COMPLETADO.
-- 4. El propietario de una publicacion no debe cambiarse si existen servicios o chats asociados.
-- 5. Una franja sin registro se interpreta como NO_DISPONIBLE.
-- 6. El historial se obtiene consultando servicios COMPLETADOS.
-- 7. Las contrasenas se guardan como hash seguro generado por el backend.
