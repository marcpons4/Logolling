package com.logolling.logolling_api.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.BatchSize;

@Entity
@Table(name = "publicaciones")
public class Publicaciones {

    public enum Modalidad {
        PRESENCIAL, ONLINE, AMBAS
    }

    public enum Estado {
        ACTIVA, PAUSADA, FINALIZADA, ELIMINADA, BLOQUEADA
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_publicacion")
    private Long idPublicacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false, foreignKey = @ForeignKey(name = "fk_publicacion_usuario"))
    private Usuarios usuario;

    @ManyToMany
    @JoinTable(name = "publicaciones_tipos_servicio",
            joinColumns = @JoinColumn(name = "id_publicacion"),
            inverseJoinColumns = @JoinColumn(name = "id_tipo_servicio"))
    @BatchSize(size = 32)
    private Set<TiposServicio> tiposServicio = new HashSet<>();

    @Column(name = "titulo", length = 100, nullable = false)
    private String titulo;

    @Column(name = "descripcion", nullable = false, columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "imagen", length = 500)
    private String imagen;

    @Enumerated(EnumType.STRING)
    @Column(name = "modalidad", nullable = false, columnDefinition = "ENUM('PRESENCIAL','ONLINE','AMBAS')")
    private Modalidad modalidad;

    @Column(name = "ubicacion", length = 150)
    private String ubicacion;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, columnDefinition = "ENUM('ACTIVA','PAUSADA','FINALIZADA','ELIMINADA','BLOQUEADA')")
    private Estado estado = Estado.ACTIVA;

    @OneToMany(mappedBy = "publicacion")
    private List<Favoritos> favoritos = new ArrayList<>();

    @OneToMany(mappedBy = "publicacion")
    private List<Conversaciones> conversaciones = new ArrayList<>();

    @OneToMany(mappedBy = "publicacion")
    private List<Servicios> servicios = new ArrayList<>();

    public Publicaciones() {
    }

    public Long getIdPublicacion() {
        return idPublicacion;
    }

    public Usuarios getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuarios usuario) {
        this.usuario = usuario;
    }

    public Set<TiposServicio> getTiposServicio() {
        return tiposServicio;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
    }

    public Modalidad getModalidad() {
        return modalidad;
    }

    public void setModalidad(Modalidad modalidad) {
        this.modalidad = modalidad;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public List<Favoritos> getFavoritos() {
        return favoritos;
    }

    public List<Conversaciones> getConversaciones() {
        return conversaciones;
    }

    public List<Servicios> getServicios() {
        return servicios;
    }
}
