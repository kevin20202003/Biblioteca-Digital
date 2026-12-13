package com.biblioteca.miembros.service;

import com.biblioteca.miembros.dto.MiembroRequest;
import com.biblioteca.miembros.model.Miembro;
import com.biblioteca.miembros.repository.MiembroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

@Service
public class MiembroService {

    private static final Duration TTL = Duration.ofSeconds(120);
    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("EEE MMM dd yyyy", Locale.ENGLISH);

    @Autowired
    private MiembroRepository miembroRepository;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    public Miembro crear(MiembroRequest dto) {
        Miembro miembro = new Miembro();
        // ID autogenerado: M001, M002, ...
        miembro.setId(String.format("M%03d", miembroRepository.count() + 1));
        miembro.setNombre(dto.getNombre());
        miembro.setEmail(dto.getEmail());
        miembro.setTipoMiembro(dto.getTipoMiembro().toUpperCase());
        miembro.setFechaRegistro(LocalDate.now().format(FORMATO));
        miembro.setPrestamosActivos(0);
        return miembroRepository.save(miembro);
    }

    // Consulta con cache: primero Redis, si no esta va a PostgreSQL y lo guarda en Redis
    public Map<String, Object> buscarPorId(String id) {
        long inicio = System.currentTimeMillis();
        String clave = "miembro:" + id;

        Object enCache = redisTemplate.opsForValue().get(clave);
        if (enCache != null) {
            return respuesta("CACHE Redis", inicio, enCache);
        }

        simularLatenciaBD();
        Miembro miembro = miembroRepository.findById(id).orElse(null);
        if (miembro == null) {
            return null;
        }
        redisTemplate.opsForValue().set(clave, miembro, TTL);
        return respuesta("BASE DE DATOS", inicio, miembro);
    }

    private Map<String, Object> respuesta(String fuente, long inicio, Object data) {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("fuente", fuente);
        r.put("tiempoMs", System.currentTimeMillis() - inicio);
        r.put("data", data);
        return r;
    }

    // Simula la latencia de la base de datos (~80ms), igual que en la practica guiada
    private void simularLatenciaBD() {
        try { Thread.sleep(80); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
