package com.biblioteca.miembros.controller;

import com.biblioteca.miembros.dto.MiembroRequest;
import com.biblioteca.miembros.model.Miembro;
import com.biblioteca.miembros.service.MiembroService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/miembros")
public class MiembroController {

    @Autowired
    private MiembroService miembroService;

    @PostMapping
    public ResponseEntity<Miembro> crear(@Valid @RequestBody MiembroRequest dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(miembroService.crear(dto));
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("servicio", "svc-miembros", "estado", "UP");
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtener(@PathVariable String id) {
        Map<String, Object> r = miembroService.buscarPorId(id);
        if (r == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Miembro no encontrado"));
        }
        return ResponseEntity.ok(r);
    }
}
