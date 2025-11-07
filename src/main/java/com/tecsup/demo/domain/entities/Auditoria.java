package com.tecsup.demo.domain.entities;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "auditoria")
public class Auditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String recurso;

    @Column
    private Integer idRecurso;

    @Column
    @Temporal(TemporalType.TIMESTAMP)
    private Date fecha;

    @Column
    private String usuario;

    @Column
    private String accion;

    // Constructor vacío
    public Auditoria() {
    }

    // Constructor con parámetros
    public Auditoria(String recurso, Integer idRecurso, Date fecha, String usuario, String accion) {
        this.recurso = recurso;
        this.idRecurso = idRecurso;
        this.fecha = fecha;
        this.usuario = usuario;
        this.accion = accion;
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRecurso() {
        return recurso;
    }

    public void setRecurso(String recurso) {
        this.recurso = recurso;
    }

    public Integer getIdRecurso() {
        return idRecurso;
    }

    public void setIdRecurso(Integer idRecurso) {
        this.idRecurso = idRecurso;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getAccion() {
        return accion;
    }

    public void setAccion(String accion) {
        this.accion = accion;
    }
}