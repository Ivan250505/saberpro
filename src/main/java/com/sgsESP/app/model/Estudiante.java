package com.sgsESP.app.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "estudiante")
public class Estudiante {

    @Id
    @Column(name = "num_documento", length = 20)
    private String numDocumento;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_documento")
    private TipoDocumento tipoDocumento = TipoDocumento.CC;

    @Column(name = "primer_apellido", nullable = false, length = 50)
    private String primerApellido;

    @Column(name = "segundo_apellido", length = 50)
    private String segundoApellido;

    @Column(name = "primer_nombre", nullable = false, length = 50)
    private String primerNombre;

    @Column(name = "segundo_nombre", length = 50)
    private String segundoNombre;

    @Column(name = "correo_electronico", nullable = false, unique = true, length = 100)
    private String correoElectronico;

    @Column(name = "num_telefono", length = 15)
    private String numTelefono;

    @Column(name = "num_registro_icfes", nullable = false, unique = true, length = 50)
    private String numRegistroIcfes;

    @Column(name = "propuesta_tg_aprobada")
    private Boolean propuestaTgAprobada = false;

    @Column(name = "programa_academico", length = 100)
    private String programaAcademico;

    @Column(name = "fecha_registro", updatable = false)
    private LocalDateTime fechaRegistro;

    @OneToOne(mappedBy = "estudiante", cascade = CascadeType.ALL)
    private ResultadoSaberPro resultadoSaberPro;

    @OneToOne(mappedBy = "estudiante", cascade = CascadeType.ALL)
    private IncentivoUTS incentivoUTS;

    // Constructores
    public Estudiante() {
        this.fechaRegistro = LocalDateTime.now();
    }

    // Método helper para obtener nombre completo
    public String getNombreCompleto() {
        StringBuilder nombre = new StringBuilder();
        nombre.append(primerNombre);
        if (segundoNombre != null && !segundoNombre.isEmpty()) {
            nombre.append(" ").append(segundoNombre);
        }
        nombre.append(" ").append(primerApellido);
        if (segundoApellido != null && !segundoApellido.isEmpty()) {
            nombre.append(" ").append(segundoApellido);
        }
        return nombre.toString();
    }

    // Getters y Setters
    public String getNumDocumento() {
        return numDocumento;
    }

    public void setNumDocumento(String numDocumento) {
        this.numDocumento = numDocumento;
    }

    public TipoDocumento getTipoDocumento() {
        return tipoDocumento;
    }

    public void setTipoDocumento(TipoDocumento tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }

    public String getPrimerApellido() {
        return primerApellido;
    }

    public void setPrimerApellido(String primerApellido) {
        this.primerApellido = primerApellido;
    }

    public String getSegundoApellido() {
        return segundoApellido;
    }

    public void setSegundoApellido(String segundoApellido) {
        this.segundoApellido = segundoApellido;
    }

    public String getPrimerNombre() {
        return primerNombre;
    }

    public void setPrimerNombre(String primerNombre) {
        this.primerNombre = primerNombre;
    }

    public String getSegundoNombre() {
        return segundoNombre;
    }

    public void setSegundoNombre(String segundoNombre) {
        this.segundoNombre = segundoNombre;
    }

    public String getCorreoElectronico() {
        return correoElectronico;
    }

    public void setCorreoElectronico(String correoElectronico) {
        this.correoElectronico = correoElectronico;
    }

    public String getNumTelefono() {
        return numTelefono;
    }

    public void setNumTelefono(String numTelefono) {
        this.numTelefono = numTelefono;
    }

    public String getNumRegistroIcfes() {
        return numRegistroIcfes;
    }

    public void setNumRegistroIcfes(String numRegistroIcfes) {
        this.numRegistroIcfes = numRegistroIcfes;
    }

    public Boolean getPropuestaTgAprobada() {
        return propuestaTgAprobada;
    }

    public void setPropuestaTgAprobada(Boolean propuestaTgAprobada) {
        this.propuestaTgAprobada = propuestaTgAprobada;
    }

    public String getProgramaAcademico() {
        return programaAcademico;
    }

    public void setProgramaAcademico(String programaAcademico) {
        this.programaAcademico = programaAcademico;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public ResultadoSaberPro getResultadoSaberPro() {
        return resultadoSaberPro;
    }

    public void setResultadoSaberPro(ResultadoSaberPro resultadoSaberPro) {
        this.resultadoSaberPro = resultadoSaberPro;
    }

    public IncentivoUTS getIncentivoUTS() {
        return incentivoUTS;
    }

    public void setIncentivoUTS(IncentivoUTS incentivoUTS) {
        this.incentivoUTS = incentivoUTS;
    }

    // Enum para tipo de documento
    public enum TipoDocumento {
        CC, CE, TI, PAS
    }
}
