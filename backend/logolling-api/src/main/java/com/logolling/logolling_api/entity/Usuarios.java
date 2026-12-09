package com.logolling.logolling_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;


@Entity
@Table(name = "usuarios")
public class Usuarios {
    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private int id_usuario;

    @Column(name = "nombre", length = 50, nullable = false)
    private String nombre;

    @Column(name = "apellidos", length = 100, nullable = false)
    private String apellidos;

    @Column(name = "email", length = 254, nullable = false, unique = true)
    private String email;

    @Column(name = "contrasena_hash", length = 255, nullable = false)
    private String contrasena_hash;

    @Column(name = "foto_perfil", length = 500)
    private String foto_perfil;

    @Column(name = "descripcion", length = 1000)
    private String descripcion;

    @Column(name = "telefono", length = 20)
    private String telefono;

    @Column(name = "es_admin", nullable = false)
    private boolean es_admin = false;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    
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

    public String getContrasena_hash() {
        return contrasena_hash;
    }

    public void setContrasena_hash(String contrasena_hash) {
        this.contrasena_hash = contrasena_hash;
    }

    public String getFoto_perfil() {
        return foto_perfil;
    }

    public void setFoto_perfil(String foto_perfil) {
        this.foto_perfil = foto_perfil;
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

    public boolean isEs_admin() {
        return es_admin;
    }

    public void setEs_admin(boolean es_admin) {
        this.es_admin = es_admin;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
    
    public int getId_usuario() {
        return id_usuario;
    }

    public Usuarios(String nombre, String apellidos, String email, String contrasena_hash, String foto_perfil,
            String descripcion, String telefono, boolean es_admin, boolean activo) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.email = email;
        this.contrasena_hash = contrasena_hash;
        this.foto_perfil = foto_perfil;
        this.descripcion = descripcion;
        this.telefono = telefono;
        this.es_admin = es_admin;
        this.activo = activo;
    }

    public Usuarios() {
    }



    //A partir de aquí irán las relaciones (serán un montón)

}
