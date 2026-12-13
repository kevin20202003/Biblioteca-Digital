package com.biblioteca.prestamos.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.io.Serializable;

@Data
@Entity
@Table(name = "prestamos")
public class Prestamo implements Serializable {
    @Id
    private String id;
    private String isbn;
    private String miembroId;
    private String fechaPrestamo;
    private String fechaDevolucionEstimada;
    private String fechaDevolucionReal;
    private String estado; // ACTIVO / DEVUELTO / ATRASADO
}
