package com.biblioteca.miembros.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.io.Serializable;

@Data
@Entity
@Table(name = "miembros")
public class Miembro implements Serializable {
    @Id
    private String id;
    private String nombre;
    private String email;
    private String tipoMiembro; // ESTUDIANTE / DOCENTE / EXTERNO
    private String fechaRegistro;
    private Integer prestamosActivos;
}
