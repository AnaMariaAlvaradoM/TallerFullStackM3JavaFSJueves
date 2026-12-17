package com.devsenior.llavemaestra.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "herramientas")
public class Herramienta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CategoriaHerramienta categoria;

    @Column(length = 500)
    private String descripcion;

    @Column(nullable = false)
    private Integer precioDia;

    @Column(nullable = false)
    private Integer deposito;

    @Column(nullable = false)
    private Integer unidades;

    private String imagenUrl;

    @Column(nullable = false)
    private boolean activa = true;

    public Herramienta() {
    }

    public Herramienta(
            String nombre,
            CategoriaHerramienta categoria,
            String descripcion,
            Integer precioDia,
            Integer deposito,
            Integer unidades,
            String imagenUrl,
            boolean activa
    ) {
        this.nombre = nombre;
        this.categoria = categoria;
        this.descripcion = descripcion;
        this.precioDia = precioDia;
        this.deposito = deposito;
        this.unidades = unidades;
        this.imagenUrl = imagenUrl;
        this.activa = activa;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public CategoriaHerramienta getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaHerramienta categoria) {
        this.categoria = categoria;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Integer getPrecioDia() {
        return precioDia;
    }

    public void setPrecioDia(Integer precioDia) {
        this.precioDia = precioDia;
    }

    public Integer getDeposito() {
        return deposito;
    }

    public void setDeposito(Integer deposito) {
        this.deposito = deposito;
    }

    public Integer getUnidades() {
        return unidades;
    }

    public void setUnidades(Integer unidades) {
        this.unidades = unidades;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }
}
