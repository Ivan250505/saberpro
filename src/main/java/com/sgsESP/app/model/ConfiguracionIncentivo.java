package com.sgsESP.app.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "configuracion_incentivo")
public class ConfiguracionIncentivo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_configuracion")
    private Integer idConfiguracion;

    @Column(name = "puntaje_minimo", nullable = false)
    private Integer puntajeMinimo;

    @Column(name = "puntaje_maximo", nullable = false)
    private Integer puntajeMaximo;

    @Column(name = "nota_asignada", nullable = false, precision = 2, scale = 1)
    private BigDecimal notaAsignada;

    @Column(name = "porcentaje_beca_derechos", nullable = false)
    private Integer porcentajeBecaDerechos;

    @Column(name = "descripcion", length = 255)
    private String descripcion;

    @Column(name = "activo")
    private Boolean activo = true;

    @Column(name = "fecha_creacion", updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    // Constructores
    public ConfiguracionIncentivo() {
        this.fechaCreacion = LocalDateTime.now();
        this.fechaActualizacion = LocalDateTime.now();
    }

    public ConfiguracionIncentivo(Integer puntajeMinimo, Integer puntajeMaximo,
                                  BigDecimal notaAsignada, Integer porcentajeBecaDerechos, String descripcion) {
        this();
        this.puntajeMinimo = puntajeMinimo;
        this.puntajeMaximo = puntajeMaximo;
        this.notaAsignada = notaAsignada;
        this.porcentajeBecaDerechos = porcentajeBecaDerechos;
        this.descripcion = descripcion;
    }

    @PreUpdate
    public void preUpdate() {
        this.fechaActualizacion = LocalDateTime.now();
    }

    // Getters y Setters
    public Integer getIdConfiguracion() {
        return idConfiguracion;
    }

    public void setIdConfiguracion(Integer idConfiguracion) {
        this.idConfiguracion = idConfiguracion;
    }

    public Integer getPuntajeMinimo() {
        return puntajeMinimo;
    }

    public void setPuntajeMinimo(Integer puntajeMinimo) {
        this.puntajeMinimo = puntajeMinimo;
    }

    public Integer getPuntajeMaximo() {
        return puntajeMaximo;
    }

    public void setPuntajeMaximo(Integer puntajeMaximo) {
        this.puntajeMaximo = puntajeMaximo;
    }

    public BigDecimal getNotaAsignada() {
        return notaAsignada;
    }

    public void setNotaAsignada(BigDecimal notaAsignada) {
        this.notaAsignada = notaAsignada;
    }

    public Integer getPorcentajeBecaDerechos() {
        return porcentajeBecaDerechos;
    }

    public void setPorcentajeBecaDerechos(Integer porcentajeBecaDerechos) {
        this.porcentajeBecaDerechos = porcentajeBecaDerechos;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }
}
