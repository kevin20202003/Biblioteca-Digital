package com.biblioteca.catalogo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LibroRequest {
    @NotBlank(message = "El isbn es obligatorio")
    private String isbn;

    @NotBlank(message = "El titulo es obligatorio")
    private String titulo;

    @NotBlank(message = "El autor es obligatorio")
    private String autor;

    private String genero;

    @NotNull(message = "El anio de publicacion es obligatorio")
    private Integer anioPublicacion;

    @NotNull(message = "Las copias totales son obligatorias")
    @Min(value = 1, message = "Minimo 1 copia")
    private Integer copiasTotales;

    @NotNull(message = "Las copias disponibles son obligatorias")
    @Min(value = 0, message = "No puede ser negativo")
    private Integer copiasDisponibles;
}
