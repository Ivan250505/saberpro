package com.sgsESP.app.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "resultado_saber_pro")
public class ResultadoSaberPro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_resultado")
    private Integer idResultado;

    @Column(name = "num_registro_icfes", nullable = false, unique = true, length = 50)
    private String numRegistroIcfes;

    // Puntaje y Nivel Global
    @Column(name = "puntaje_global", nullable = false)
    private Integer puntajeGlobal;

    @Column(name = "nivel_global", nullable = false, length = 10)
    private String nivelGlobal;

    // Comunicación Escrita
    @Column(name = "puntaje_comunicacion_escrita", nullable = false)
    private Integer puntajeComunicacionEscrita;

    @Column(name = "nivel_comunicacion_escrita", nullable = false, length = 10)
    private String nivelComunicacionEscrita;

    // Razonamiento Cuantitativo
    @Column(name = "puntaje_razonamiento_cuantitativo", nullable = false)
    private Integer puntajeRazonamientoCuantitativo;

    @Column(name = "nivel_razonamiento_cuantitativo", nullable = false, length = 10)
    private String nivelRazonamientoCuantitativo;

    // Lectura Crítica
    @Column(name = "puntaje_lectura_critica", nullable = false)
    private Integer puntajeLecturaCritica;

    @Column(name = "nivel_lectura_critica", nullable = false, length = 10)
    private String nivelLecturaCritica;

    // Competencias Ciudadanas
    @Column(name = "puntaje_competencias_ciudadanas", nullable = false)
    private Integer puntajeCompetenciasCiudadanas;

    @Column(name = "nivel_competencias_ciudadanas", nullable = false, length = 10)
    private String nivelCompetenciasCiudadanas;

    // Inglés
    @Column(name = "puntaje_ingles", nullable = false)
    private Integer puntajeIngles;

    @Column(name = "nivel_ingles", nullable = false, length = 5)
    private String nivelIngles;

    // Formulación de Proyectos de Ingeniería
    @Column(name = "puntaje_formulacion_proyectos")
    private Integer puntajeFormulacionProyectos;

    @Column(name = "nivel_formulacion_proyectos", length = 10)
    private String nivelFormulacionProyectos;

    // Pensamiento Científico - Matemáticas y Estadística
    @Column(name = "puntaje_pensamiento_cientifico")
    private Integer puntajePensamientoCientifico;

    @Column(name = "nivel_pensamiento_cientifico", length = 10)
    private String nivelPensamientoCientifico;

    // Diseño de Software
    @Column(name = "puntaje_diseno_software")
    private Integer puntajeDisenoSoftware;

    @Column(name = "nivel_diseno_software", length = 10)
    private String nivelDisenoSoftware;

    // Resultado anulado
    @Column(name = "anulado")
    private Boolean anulado = false;

    // Fechas
    @Column(name = "fecha_presentacion")
    private LocalDate fechaPresentacion;

    @Column(name = "fecha_carga", updatable = false)
    private LocalDateTime fechaCarga;

    @OneToOne
    @JoinColumn(name = "num_registro_icfes", referencedColumnName = "num_registro_icfes", insertable = false, updatable = false)
    private Estudiante estudiante;

    // Constructores
    public ResultadoSaberPro() {
        this.fechaCarga = LocalDateTime.now();
    }

    // Getters y Setters
    public Integer getIdResultado() {
        return idResultado;
    }

    public void setIdResultado(Integer idResultado) {
        this.idResultado = idResultado;
    }

    public String getNumRegistroIcfes() {
        return numRegistroIcfes;
    }

    public void setNumRegistroIcfes(String numRegistroIcfes) {
        this.numRegistroIcfes = numRegistroIcfes;
    }

    public Integer getPuntajeGlobal() {
        return puntajeGlobal;
    }

    public void setPuntajeGlobal(Integer puntajeGlobal) {
        this.puntajeGlobal = puntajeGlobal;
    }

    public String getNivelGlobal() {
        return nivelGlobal;
    }

    public void setNivelGlobal(String nivelGlobal) {
        this.nivelGlobal = nivelGlobal;
    }

    public Integer getPuntajeComunicacionEscrita() {
        return puntajeComunicacionEscrita;
    }

    public void setPuntajeComunicacionEscrita(Integer puntajeComunicacionEscrita) {
        this.puntajeComunicacionEscrita = puntajeComunicacionEscrita;
    }

    public String getNivelComunicacionEscrita() {
        return nivelComunicacionEscrita;
    }

    public void setNivelComunicacionEscrita(String nivelComunicacionEscrita) {
        this.nivelComunicacionEscrita = nivelComunicacionEscrita;
    }

    public Integer getPuntajeRazonamientoCuantitativo() {
        return puntajeRazonamientoCuantitativo;
    }

    public void setPuntajeRazonamientoCuantitativo(Integer puntajeRazonamientoCuantitativo) {
        this.puntajeRazonamientoCuantitativo = puntajeRazonamientoCuantitativo;
    }

    public String getNivelRazonamientoCuantitativo() {
        return nivelRazonamientoCuantitativo;
    }

    public void setNivelRazonamientoCuantitativo(String nivelRazonamientoCuantitativo) {
        this.nivelRazonamientoCuantitativo = nivelRazonamientoCuantitativo;
    }

    public Integer getPuntajeLecturaCritica() {
        return puntajeLecturaCritica;
    }

    public void setPuntajeLecturaCritica(Integer puntajeLecturaCritica) {
        this.puntajeLecturaCritica = puntajeLecturaCritica;
    }

    public String getNivelLecturaCritica() {
        return nivelLecturaCritica;
    }

    public void setNivelLecturaCritica(String nivelLecturaCritica) {
        this.nivelLecturaCritica = nivelLecturaCritica;
    }

    public Integer getPuntajeCompetenciasCiudadanas() {
        return puntajeCompetenciasCiudadanas;
    }

    public void setPuntajeCompetenciasCiudadanas(Integer puntajeCompetenciasCiudadanas) {
        this.puntajeCompetenciasCiudadanas = puntajeCompetenciasCiudadanas;
    }

    public String getNivelCompetenciasCiudadanas() {
        return nivelCompetenciasCiudadanas;
    }

    public void setNivelCompetenciasCiudadanas(String nivelCompetenciasCiudadanas) {
        this.nivelCompetenciasCiudadanas = nivelCompetenciasCiudadanas;
    }

    public Integer getPuntajeIngles() {
        return puntajeIngles;
    }

    public void setPuntajeIngles(Integer puntajeIngles) {
        this.puntajeIngles = puntajeIngles;
    }

    public String getNivelIngles() {
        return nivelIngles;
    }

    public void setNivelIngles(String nivelIngles) {
        this.nivelIngles = nivelIngles;
    }

    public LocalDate getFechaPresentacion() {
        return fechaPresentacion;
    }

    public void setFechaPresentacion(LocalDate fechaPresentacion) {
        this.fechaPresentacion = fechaPresentacion;
    }

    public LocalDateTime getFechaCarga() {
        return fechaCarga;
    }

    public void setFechaCarga(LocalDateTime fechaCarga) {
        this.fechaCarga = fechaCarga;
    }

    public Estudiante getEstudiante() {
        return estudiante;
    }

    public void setEstudiante(Estudiante estudiante) {
        this.estudiante = estudiante;
    }

    public Integer getPuntajeFormulacionProyectos() {
        return puntajeFormulacionProyectos;
    }

    public void setPuntajeFormulacionProyectos(Integer puntajeFormulacionProyectos) {
        this.puntajeFormulacionProyectos = puntajeFormulacionProyectos;
    }

    public String getNivelFormulacionProyectos() {
        return nivelFormulacionProyectos;
    }

    public void setNivelFormulacionProyectos(String nivelFormulacionProyectos) {
        this.nivelFormulacionProyectos = nivelFormulacionProyectos;
    }

    public Integer getPuntajePensamientoCientifico() {
        return puntajePensamientoCientifico;
    }

    public void setPuntajePensamientoCientifico(Integer puntajePensamientoCientifico) {
        this.puntajePensamientoCientifico = puntajePensamientoCientifico;
    }

    public String getNivelPensamientoCientifico() {
        return nivelPensamientoCientifico;
    }

    public void setNivelPensamientoCientifico(String nivelPensamientoCientifico) {
        this.nivelPensamientoCientifico = nivelPensamientoCientifico;
    }

    public Integer getPuntajeDisenoSoftware() {
        return puntajeDisenoSoftware;
    }

    public void setPuntajeDisenoSoftware(Integer puntajeDisenoSoftware) {
        this.puntajeDisenoSoftware = puntajeDisenoSoftware;
    }

    public String getNivelDisenoSoftware() {
        return nivelDisenoSoftware;
    }

    public void setNivelDisenoSoftware(String nivelDisenoSoftware) {
        this.nivelDisenoSoftware = nivelDisenoSoftware;
    }

    public Boolean getAnulado() {
        return anulado;
    }

    public void setAnulado(Boolean anulado) {
        this.anulado = anulado;
    }
}
