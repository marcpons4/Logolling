package com.logolling.logolling_api.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "publicaciones")
public class Publicacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_publicacion")
    private Long id;

    // La FK sigue protegida por MySQL. La entidad Usuarios se integrará con la rama del equipo.
    @Column(name = "id_usuario", nullable = false)
    private Long idUsuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_tipo_servicio", nullable = false)
    private TipoServicio tipoServicio;

    @Column(nullable = false, length = 100)
    private String titulo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String descripcion;

    @Column(length = 500)
    private String imagen;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Modalidad modalidad;

    @Column(length = 150)
    private String ubicacion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoPublicacion estado = EstadoPublicacion.ACTIVA;

    protected Publicacion() {}

    public Long getId() { return id; }
    public Long getIdUsuario() { return idUsuario; }
    public TipoServicio getTipoServicio() { return tipoServicio; }
    public String getTitulo() { return titulo; }
    public String getDescripcion() { return descripcion; }
    public String getImagen() { return imagen; }
    public Modalidad getModalidad() { return modalidad; }
    public String getUbicacion() { return ubicacion; }
    public EstadoPublicacion getEstado() { return estado; }
}
