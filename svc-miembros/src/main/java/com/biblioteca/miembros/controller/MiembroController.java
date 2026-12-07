package com.biblioteca.miembros.controller;

import com.biblioteca.miembros.model.Miembro;
import com.biblioteca.miembros.service.MiembroService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/miembros")
public class MiembroController {

    private final MiembroService service;

    public MiembroController(MiembroService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Miembro miembro) {
        if (miembro.getNombre() == null || miembro.getNombre().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "El campo nombre es obligatorio"));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(miembro));
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("servicio", "svc-miembros", "estado", "UP");
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtener(@PathVariable String id) {
        Map<String, Object> r = service.buscarPorId(id);
        if (r == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Miembro no encontrado", "id", id));
        }
        return ResponseEntity.ok(r);
    }
}
