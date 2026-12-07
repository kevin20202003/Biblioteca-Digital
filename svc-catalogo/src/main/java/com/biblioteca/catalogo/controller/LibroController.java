package com.biblioteca.catalogo.controller;

import com.biblioteca.catalogo.model.Libro;
import com.biblioteca.catalogo.service.LibroService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class LibroController {

    private final LibroService service;

    public LibroController(LibroService service) {
        this.service = service;
    }

    @GetMapping("/libros/{isbn}")
    public ResponseEntity<?> obtener(@PathVariable String isbn) {
        Map<String, Object> r = service.buscarPorIsbn(isbn);
        if (r == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Libro no encontrado", "isbn", isbn));
        }
        return ResponseEntity.ok(r);
    }

    @PostMapping("/libros")
    public ResponseEntity<?> crear(@RequestBody Libro libro) {
        if (libro.getIsbn() == null || libro.getIsbn().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "El campo isbn es obligatorio"));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(libro));
    }

    @GetMapping("/catalogo/health")
    public Map<String, String> health() {
        return Map.of("servicio", "svc-catalogo", "estado", "UP");
    }
}
