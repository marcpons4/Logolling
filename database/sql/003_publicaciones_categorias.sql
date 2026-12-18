-- Paso 1. Seleccionar logolling en Adminer y detener las escrituras antes de copiar.
CREATE TABLE IF NOT EXISTS publicaciones_tipos_servicio (
    id_publicacion BIGINT NOT NULL,
    id_tipo_servicio INT NOT NULL,
    PRIMARY KEY (id_publicacion, id_tipo_servicio),
    KEY ix_publicacion_categoria_tipo (id_tipo_servicio, id_publicacion),
    CONSTRAINT fk_categoria_publicacion FOREIGN KEY (id_publicacion)
        REFERENCES publicaciones(id_publicacion) ON DELETE CASCADE,
    CONSTRAINT fk_categoria_tipo FOREIGN KEY (id_tipo_servicio)
        REFERENCES tipos_servicio(id_tipo_servicio)
) ENGINE=InnoDB;

-- Se copian también las categorías de publicaciones que ya no están activas.
INSERT INTO publicaciones_tipos_servicio (id_publicacion, id_tipo_servicio)
SELECT p.id_publicacion, p.id_tipo_servicio
FROM publicaciones p
WHERE NOT EXISTS (
    SELECT 1 FROM publicaciones_tipos_servicio c
    WHERE c.id_publicacion = p.id_publicacion AND c.id_tipo_servicio = p.id_tipo_servicio
);

SELECT COUNT(*) AS categorias_sin_copiar
FROM publicaciones p
LEFT JOIN publicaciones_tipos_servicio c
    ON c.id_publicacion = p.id_publicacion AND c.id_tipo_servicio = p.id_tipo_servicio
WHERE c.id_publicacion IS NULL;

-- Paso 2. Ejecutar por separado cuando categorias_sin_copiar sea 0.
ALTER TABLE publicaciones
    DROP FOREIGN KEY fk_publicacion_tipo,
    DROP COLUMN id_tipo_servicio;
