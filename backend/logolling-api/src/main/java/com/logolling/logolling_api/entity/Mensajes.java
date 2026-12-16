package com.logolling.logolling_api.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Generated;
import java.time.LocalDateTime;

@Entity
@Table(name = "mensajes", indexes = @Index(name = "idx_mensajes_chat_fecha", columnList = "id_conversacion, fecha_envio"))
public class Mensajes {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "id_mensaje")
        private Long idMensaje;

        @ManyToOne(fetch = FetchType.LAZY, optional = false)
        @JoinColumn(name = "id_conversacion", nullable = false, foreignKey = @ForeignKey(name = "fk_mensaje_conversacion"))
        private Conversaciones conversacion;

        @ManyToOne(fetch = FetchType.LAZY, optional = false)
        @JoinColumn(name = "id_emisor", nullable = false, foreignKey = @ForeignKey(name = "fk_mensaje_emisor"))
        private Usuarios emisor;

        @Column(name = "contenido", nullable = false, columnDefinition = "TEXT")
        private String contenido;

        // MySQL solo conserva el nombre relativo asignado por el servidor.
        @Column(name = "imagen", length = 64)
        private String imagen;

        // Recuperamos el CURRENT_TIMESTAMP de MySQL también al responder al envío.
        @Generated
        @ColumnDefault("CURRENT_TIMESTAMP")
        @Column(name = "fecha_envio", nullable = false, insertable = false, updatable = false)
        private LocalDateTime fechaEnvio;

        @Column(name = "leido", nullable = false)
        private boolean leido = false;

        public Mensajes() {
        }

        public Long getIdMensaje() {
                return idMensaje;
        }

        public Conversaciones getConversacion() {
                return conversacion;
        }

        public void setConversacion(Conversaciones conversacion) {
                this.conversacion = conversacion;
        }

        public Usuarios getEmisor() {
                return emisor;
        }

        public void setEmisor(Usuarios emisor) {
                this.emisor = emisor;
        }

        public String getContenido() {
                return contenido;
        }

        public void setContenido(String contenido) {
                this.contenido = contenido;
        }

        public String getImagen() {
                return imagen;
        }

        public void setImagen(String imagen) {
                this.imagen = imagen;
        }

        public LocalDateTime getFechaEnvio() {
                return fechaEnvio;
        }

        public boolean isLeido() {
                return leido;
        }

        public void setLeido(boolean leido) {
                this.leido = leido;
        }
}
