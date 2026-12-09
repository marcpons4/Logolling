package com.logolling.logolling_api.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "usuarios")
public class Usuarios {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Long idUsuario;

    @Column(name = "nombre", length = 50, nullable = false)
    private String nombre;

    @Column(name = "apellidos", length = 100, nullable = false)
    private String apellidos;

    @Column(name = "email", length = 254, nullable = false, unique = true)
    private String email;

    @Column(name = "contrasena_hash", length = 255, nullable = false)
    private String contrasenaHash;

    @Column(name = "foto_perfil", length = 500)
    private String fotoPerfil;

    @Column(name = "descripcion", length = 1000)
    private String descripcion;

    @Column(name = "telefono", length = 20)
    private String telefono;

    @Column(name = "es_admin", nullable = false)
    private boolean esAdmin = false;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    @OneToMany(mappedBy = "usuario")
    private List<Publicaciones> publicaciones = new ArrayList<>();

    @OneToMany(mappedBy = "usuario")
    private List<Favoritos> favoritos = new ArrayList<>();

    @OneToMany(mappedBy = "usuario")
    private List<DisponibilidadSemanal> disponibilidades = new ArrayList<>();

    @OneToMany(mappedBy = "interesado")
    private List<Conversaciones> conversaciones = new ArrayList<>();

    @OneToMany(mappedBy = "emisor")
    private List<Mensajes> mensajes = new ArrayList<>();

    @OneToMany(mappedBy = "solicitante")
    private List<Servicios> serviciosSolicitados = new ArrayList<>();

    public Usuarios() {
    }

    public Usuarios(String nombre, String apellidos, String email, String contrasenaHash,
            String fotoPerfil, String descripcion, String telefono,
            boolean esAdmin, boolean activo) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.email = email;
        this.contrasenaHash = contrasenaHash;
        this.fotoPerfil = fotoPerfil;
        this.descripcion = descripcion;
        this.telefono = telefono;
        this.esAdmin = esAdmin;
        this.activo = activo;
    }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getContrasenaHash() {
        return contrasenaHash;
    }

    public void setContrasenaHash(String contrasenaHash) {
        this.contrasenaHash = contrasenaHash;
    }

    public String getFotoPerfil() {
        return fotoPerfil;
    }

    public void setFotoPerfil(String fotoPerfil) {
        this.fotoPerfil = fotoPerfil;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public boolean isEsAdmin() {
        return esAdmin;
    }

    public void setEsAdmin(boolean esAdmin) {
        this.esAdmin = esAdmin;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public List<Publicaciones> getPublicaciones() {
        return publicaciones;
    }

    public List<Favoritos> getFavoritos() {
        return favoritos;
    }

    public List<DisponibilidadSemanal> getDisponibilidades() {
        return disponibilidades;
    }

    public List<Conversaciones> getConversaciones() {
        return conversaciones;
    }

    public List<Mensajes> getMensajes() {
        return mensajes;
    }

    public List<Servicios> getServiciosSolicitados() {
        return serviciosSolicitados;
    }
}
