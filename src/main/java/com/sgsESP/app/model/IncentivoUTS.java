package com.sgsESP.app.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "incentivo_uts")
public class IncentivoUTS {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_incentivo")
    private Integer idIncentivo;

    @Column(name = "num_registro_icfes", nullable = false, unique = true, length = 50)
    private String numRegistroIcfes;

    // Beneficio de Exoneración de Seminario IV
    @Column(name = "exonerado_seminario")
    private Boolean exoneradoSeminario = false;

    @Column(name = "nota_seminario_asignada", precision = 2, scale = 1)
    private BigDecimal notaSeminarioAsignada;

    // Beneficio de Beca de Derechos de Grado
    @Column(name = "porcentaje_beca_derechos")
    private Integer porcentajeBecaDerechos = 0;

    // Estado de Graduación
    @Column(name = "puede_graduarse")
    private Boolean puedeGraduarse = true;

    @Column(name = "motivo_restriccion", length = 255)
    private String motivoRestriccion;

    // Vigencia del incentivo (1 año después de la publicación)
    @Column(name = "vigencia_hasta")
    private LocalDate vigenciaHasta;

    // Control
    @Column(name = "fecha_calculo", updatable = false)
    private LocalDateTime fechaCalculo;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    @OneToOne
    @JoinColumn(name = "num_registro_icfes", referencedColumnName = "num_registro_icfes", insertable = false, updatable = false)
    private Estudiante estudiante;

    // Constructores
    public IncentivoUTS() {
        this.fechaCalculo = LocalDateTime.now();
        this.fechaActualizacion = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.fechaActualizacion = LocalDateTime.now();
    }

    // Métodos helper
    public String getTipoBeca() {
        if (porcentajeBecaDerechos == null || porcentajeBecaDerechos == 0) {
            return "Sin Beca";
        } else if (porcentajeBecaDerechos == 50) {
            return "Media Beca (50%)";
        } else if (porcentajeBecaDerechos == 100) {
            return "Beca Total (100%)";
        }
        return porcentajeBecaDerechos + "%";
    }

    public boolean tieneIncentivos() {
        return exoneradoSeminario || (porcentajeBecaDerechos != null && porcentajeBecaDerechos > 0);
    }

    // Getters y Setters
    public Integer getIdIncentivo() {
        return idIncentivo;
    }

    public void setIdIncentivo(Integer idIncentivo) {
        this.idIncentivo = idIncentivo;
    }

    public String getNumRegistroIcfes() {
        return numRegistroIcfes;
    }

    public void setNumRegistroIcfes(String numRegistroIcfes) {
        this.numRegistroIcfes = numRegistroIcfes;
    }

    public Boolean getExoneradoSeminario() {
        return exoneradoSeminario;
    }

    public void setExoneradoSeminario(Boolean exoneradoSeminario) {
        this.exoneradoSeminario = exoneradoSeminario;
    }

    public BigDecimal getNotaSeminarioAsignada() {
        return notaSeminarioAsignada;
    }

    public void setNotaSeminarioAsignada(BigDecimal notaSeminarioAsignada) {
        this.notaSeminarioAsignada = notaSeminarioAsignada;
    }

    public Integer getPorcentajeBecaDerechos() {
        return porcentajeBecaDerechos;
    }

    public void setPorcentajeBecaDerechos(Integer porcentajeBecaDerechos) {
        this.porcentajeBecaDerechos = porcentajeBecaDerechos;
    }

    public Boolean getPuedeGraduarse() {
        return puedeGraduarse;
    }

    public void setPuedeGraduarse(Boolean puedeGraduarse) {
        this.puedeGraduarse = puedeGraduarse;
    }

    public String getMotivoRestriccion() {
        return motivoRestriccion;
    }

    public void setMotivoRestriccion(String motivoRestriccion) {
        this.motivoRestriccion = motivoRestriccion;
    }

    public LocalDate getVigenciaHasta() {
        return vigenciaHasta;
    }

    public void setVigenciaHasta(LocalDate vigenciaHasta) {
        this.vigenciaHasta = vigenciaHasta;
    }

    public LocalDateTime getFechaCalculo() {
        return fechaCalculo;
    }

    public void setFechaCalculo(LocalDateTime fechaCalculo) {
        this.fechaCalculo = fechaCalculo;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }

    public Estudiante getEstudiante() {
        return estudiante;
    }

    public void setEstudiante(Estudiante estudiante) {
        this.estudiante = estudiante;
    }
}
