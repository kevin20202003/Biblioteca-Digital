package com.biblioteca.prestamos.service;

import com.biblioteca.prestamos.dto.PrestamoRequest;
import com.biblioteca.prestamos.model.Prestamo;
import com.biblioteca.prestamos.repository.PrestamoRepository;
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
public class PrestamoService {

    private static final Duration TTL = Duration.ofSeconds(60);
    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("EEE MMM dd yyyy", Locale.ENGLISH);

    @Autowired
    private PrestamoRepository prestamoRepository;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    public Prestamo crear(PrestamoRequest dto) {
        LocalDate hoy = LocalDate.now();
        Prestamo prestamo = new Prestamo();
        prestamo.setId("PRE-" + System.currentTimeMillis());
        prestamo.setIsbn(dto.getIsbn());
        prestamo.setMiembroId(dto.getMiembroId());
        prestamo.setFechaPrestamo(hoy.format(FORMATO));
        prestamo.setFechaDevolucionEstimada(hoy.plusDays(14).format(FORMATO));
        prestamo.setFechaDevolucionReal(null);
        prestamo.setEstado("ACTIVO");
        return prestamoRepository.save(prestamo);
    }

    // Consulta con cache: primero Redis, si no esta va a PostgreSQL y lo guarda en Redis
    public Map<String, Object> buscarPorId(String id) {
        long inicio = System.currentTimeMillis();
        String clave = "prestamo:" + id;

        Object enCache = redisTemplate.opsForValue().get(clave);
        if (enCache != null) {
            return respuesta("CACHE Redis", inicio, enCache);
        }

        simularLatenciaBD();
        Prestamo prestamo = prestamoRepository.findById(id).orElse(null);
        if (prestamo == null) {
            return null;
        }
        redisTemplate.opsForValue().set(clave, prestamo, TTL);
        return respuesta("BASE DE DATOS", inicio, prestamo);
    }

    public Prestamo devolver(String id) {
        Prestamo prestamo = prestamoRepository.findById(id).orElse(null);
        if (prestamo == null) {
            return null;
        }
        prestamo.setFechaDevolucionReal(LocalDate.now().format(FORMATO));
        prestamo.setEstado("DEVUELTO");
        redisTemplate.delete("prestamo:" + id); // el dato cambio, se borra de la cache
        return prestamoRepository.save(prestamo);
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
