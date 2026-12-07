package com.biblioteca.prestamos.model;

import java.io.Serializable;

public class Prestamo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String isbn;
    private String miembroId;
    private String fechaPrestamo;
    private String fechaDevolucionEstimada;
    private String fechaDevolucionReal;
    private String estado; // ACTIVO / DEVUELTO / ATRASADO

    public Prestamo() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public String getMiembroId() { return miembroId; }
    public void setMiembroId(String miembroId) { this.miembroId = miembroId; }
    public String getFechaPrestamo() { return fechaPrestamo; }
    public void setFechaPrestamo(String fechaPrestamo) { this.fechaPrestamo = fechaPrestamo; }
    public String getFechaDevolucionEstimada() { return fechaDevolucionEstimada; }
    public void setFechaDevolucionEstimada(String f) { this.fechaDevolucionEstimada = f; }
    public String getFechaDevolucionReal() { return fechaDevolucionReal; }
    public void setFechaDevolucionReal(String f) { this.fechaDevolucionReal = f; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
