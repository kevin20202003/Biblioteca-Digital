package com.biblioteca.miembros.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.io.Serializable;

@Entity
@Table(name = "miembros")
public class Miembro implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    private String id;
    private String nombre;
    private String email;
    private String tipoMiembro; // ESTUDIANTE / DOCENTE / EXTERNO
    private String fechaRegistro;
    private Integer prestamosActivos;

    public Miembro() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTipoMiembro() { return tipoMiembro; }
    public void setTipoMiembro(String tipoMiembro) { this.tipoMiembro = tipoMiembro; }
    public String getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(String fechaRegistro) { this.fechaRegistro = fechaRegistro; }
    public Integer getPrestamosActivos() { return prestamosActivos; }
    public void setPrestamosActivos(Integer prestamosActivos) { this.prestamosActivos = prestamosActivos; }
}
