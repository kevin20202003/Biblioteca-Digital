package com.biblioteca.prestamos.controller;

import com.biblioteca.prestamos.model.Prestamo;
import com.biblioteca.prestamos.service.PrestamoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/prestamos")
public class PrestamoController {

    private final PrestamoService service;

    public PrestamoController(PrestamoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Prestamo prestamo) {
        if (prestamo.getIsbn() == null || prestamo.getMiembroId() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "isbn y miembroId son obligatorios"));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(prestamo));
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("servicio", "svc-prestamos", "estado", "UP");
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtener(@PathVariable String id) {
        Map<String, Object> r = service.buscarPorId(id);
        if (r == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Prestamo no encontrado", "id", id));
        }
        return ResponseEntity.ok(r);
    }

    @PutMapping("/{id}/devolver")
    public ResponseEntity<?> devolver(@PathVariable String id) {
        Prestamo p = service.devolver(id);
        if (p == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Prestamo no encontrado", "id", id));
        }
        return ResponseEntity.ok(p);
    }
}
