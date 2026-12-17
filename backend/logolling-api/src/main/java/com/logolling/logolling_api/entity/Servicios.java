package com.logolling.logolling_api.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "servicios")
public class Servicios {

        public enum Estado {
                PENDIENTE, ACEPTADO, COMPLETADO, CANCELADO, EN_CURSO, RECHAZADO
        }

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "id_servicio")
        private Long idServicio;

        @ManyToOne(fetch = FetchType.LAZY, optional = false)
        @JoinColumn(name = "id_publicacion", nullable = false, foreignKey = @ForeignKey(name = "fk_servicio_publicacion"))
        private Publicaciones publicacion;

        @ManyToOne(fetch = FetchType.LAZY, optional = false)
        @JoinColumn(name = "id_solicitante", nullable = false, foreignKey = @ForeignKey(name = "fk_servicio_solicitante"))
        private Usuarios solicitante;

        @Enumerated(EnumType.STRING)
        @Column(name = "estado", nullable = false, columnDefinition = "ENUM('PENDIENTE','ACEPTADO','COMPLETADO','CANCELADO','EN_CURSO','RECHAZADO')")
        private Estado estado = Estado.PENDIENTE;

        @Column(name = "fecha_servicio")
        private LocalDateTime fechaServicio;

        @OneToOne(mappedBy = "servicio", fetch = FetchType.LAZY)
        private Valoraciones valoracion;

        private LocalDateTime fechaSolicitud;
        private LocalDateTime fechaInicio;
        private LocalDateTime ultimaActividad;

        public void registrarActividad(LocalDateTime fecha) { ultimaActividad = fecha; }

        @org.hibernate.annotations.ColumnDefault("false")
        private boolean finSolicitante;
        @org.hibernate.annotations.ColumnDefault("false")
        private boolean finPrestador;

        public LocalDateTime getFechaSolicitud() { return fechaSolicitud; }
        public void setFechaSolicitud(LocalDateTime fecha) { fechaSolicitud = fecha; }
        public LocalDateTime getFechaInicio() { return fechaInicio; }
        public void setFechaInicio(LocalDateTime fecha) { fechaInicio = fecha; }
        public boolean isFinSolicitante() { return finSolicitante; }
        public boolean isFinPrestador() { return finPrestador; }
        public void confirmarFin(boolean solicitante) {
            if (solicitante) finSolicitante = true;
            else finPrestador = true;
        }

        public Servicios() {
        }

        public Long getIdServicio() {
                return idServicio;
        }

        public Publicaciones getPublicacion() {
                return publicacion;
        }

        public void setPublicacion(Publicaciones publicacion) {
                this.publicacion = publicacion;
        }

        public Usuarios getSolicitante() {
                return solicitante;
        }

        public void setSolicitante(Usuarios solicitante) {
                this.solicitante = solicitante;
        }

        public Estado getEstado() {
                return estado;
        }

        public void setEstado(Estado estado) {
                this.estado = estado;
        }

        public LocalDateTime getFechaServicio() {
                return fechaServicio;
        }

        public void setFechaServicio(LocalDateTime fechaServicio) {
                this.fechaServicio = fechaServicio;
        }

        public Valoraciones getValoracion() {
                return valoracion;
        }

        public void setValoracion(Valoraciones valoracion) {
                this.valoracion = valoracion;
        }
}
