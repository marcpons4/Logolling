package com.logolling.logolling_api.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "tipos_servicio")
public class TipoServicio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tipo_servicio")
    private Integer id;

    @Column(nullable = false, unique = true, length = 60)
    private String nombre;

    @Column(nullable = false, length = 50)
    private String icono;

    protected TipoServicio() {}

    public Integer getId() { return id; }
    public String getNombre() { return nombre; }
    public String getIcono() { return icono; }
}
