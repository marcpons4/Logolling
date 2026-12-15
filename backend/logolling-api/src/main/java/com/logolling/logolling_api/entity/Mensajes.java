package com.logolling.logolling_api.entity;

import jakarta.persistence.*;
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
