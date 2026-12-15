package com.logolling.logolling_api.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tipos_servicio")
public class TiposServicio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tipo_servicio")
    private Integer idTipoServicio;

    @Column(name = "nombre", length = 60, nullable = false, unique = true)
    private String nombre;

    @Column(name = "icono", length = 50, nullable = false)
    private String icono;

    @OneToMany(mappedBy = "tipoServicio")
    private List<Publicaciones> publicaciones = new ArrayList<>();

    public TiposServicio() {
    }

    public TiposServicio(String nombre, String icono) {
        this.nombre = nombre;
        this.icono = icono;
    }

    public Integer getIdTipoServicio() {
        return idTipoServicio;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getIcono() {
        return icono;
    }

    public void setIcono(String icono) {
        this.icono = icono;
    }

    public List<Publicaciones> getPublicaciones() {
        return publicaciones;
    }
}
