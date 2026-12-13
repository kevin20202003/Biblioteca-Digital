package com.biblioteca.prestamos.controller;

import com.biblioteca.prestamos.dto.PrestamoRequest;
import com.biblioteca.prestamos.model.Prestamo;
import com.biblioteca.prestamos.service.PrestamoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/prestamos")
public class PrestamoController {

    @Autowired
    private PrestamoService prestamoService;

    @PostMapping
    public ResponseEntity<Prestamo> crear(@Valid @RequestBody PrestamoRequest dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(prestamoService.crear(dto));
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("servicio", "svc-prestamos", "estado", "UP");
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtener(@PathVariable String id) {
        Map<String, Object> r = prestamoService.buscarPorId(id);
        if (r == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Prestamo no encontrado"));
        }
        return ResponseEntity.ok(r);
    }

    @PutMapping("/{id}/devolver")
    public ResponseEntity<?> devolver(@PathVariable String id) {
        Prestamo prestamo = prestamoService.devolver(id);
        if (prestamo == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Prestamo no encontrado"));
        }
        return ResponseEntity.ok(prestamo);
    }
}
