package com.biblioteca.catalogo.controller;

import com.biblioteca.catalogo.dto.LibroRequest;
import com.biblioteca.catalogo.model.Libro;
import com.biblioteca.catalogo.service.LibroService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class LibroController {

    @Autowired
    private LibroService libroService;

    @GetMapping("/libros/{isbn}")
    public ResponseEntity<?> obtener(@PathVariable String isbn) {
        Map<String, Object> r = libroService.buscarPorIsbn(isbn);
        if (r == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Libro no encontrado"));
        }
        return ResponseEntity.ok(r);
    }

    @PostMapping("/libros")
    public ResponseEntity<Libro> crear(@Valid @RequestBody LibroRequest dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(libroService.crear(dto));
    }

    @GetMapping("/catalogo/health")
    public Map<String, String> health() {
        return Map.of("servicio", "svc-catalogo", "estado", "UP");
    }
}
