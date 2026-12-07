package com.biblioteca.prestamos.service;

import com.biblioteca.prestamos.model.Prestamo;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PrestamoService {

    private static final Duration TTL = Duration.ofSeconds(60);
    private static final String PREFIJO = "prestamo:";
    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("EEE MMM dd yyyy", Locale.ENGLISH);

    private final Map<String, Prestamo> baseDatos = new ConcurrentHashMap<>();
    private final RedisTemplate<String, Object> redis;

    public PrestamoService(RedisTemplate<String, Object> redis) {
        this.redis = redis;
        // Prestamo de ejemplo para probar el GET sin crear nada
        Prestamo p = new Prestamo();
        p.setId("PRE-1780676532330");
        p.setIsbn("978-3-16-148410-0");
        p.setMiembroId("M001");
        LocalDate hoy = LocalDate.now();
        p.setFechaPrestamo(hoy.format(FORMATO));
        p.setFechaDevolucionEstimada(hoy.plusDays(14).format(FORMATO));
        p.setFechaDevolucionReal(null);
        p.setEstado("ACTIVO");
        baseDatos.put(p.getId(), p);
    }

    public Prestamo crear(Prestamo datos) {
        Prestamo p = new Prestamo();
        p.setId("PRE-" + System.currentTimeMillis());
        p.setIsbn(datos.getIsbn());
        p.setMiembroId(datos.getMiembroId());
        LocalDate hoy = LocalDate.now();
        p.setFechaPrestamo(hoy.format(FORMATO));
        p.setFechaDevolucionEstimada(
                datos.getFechaDevolucionEstimada() != null && !datos.getFechaDevolucionEstimada().isBlank()
                        ? datos.getFechaDevolucionEstimada()
                        : hoy.plusDays(14).format(FORMATO));
        p.setFechaDevolucionReal(null);
        p.setEstado("ACTIVO");
        baseDatos.put(p.getId(), p);
        return p;
    }

    public Map<String, Object> buscarPorId(String id) {
        long inicio = System.currentTimeMillis();
        String clave = PREFIJO + id;

        Object enCache = redis.opsForValue().get(clave);
        if (enCache != null) {
            return respuesta("CACHE Redis", inicio, enCache);
        }

        simularLatenciaBD();
        Prestamo p = baseDatos.get(id);
        if (p == null) {
            return null;
        }
        actualizarAtraso(p);
        redis.opsForValue().set(clave, p, TTL);
        return respuesta("BASE DE DATOS", inicio, p);
    }

    public Prestamo devolver(String id) {
        Prestamo p = baseDatos.get(id);
        if (p == null) {
            return null;
        }
        p.setFechaDevolucionReal(LocalDate.now().format(FORMATO));
        p.setEstado("DEVUELTO");
        redis.delete(PREFIJO + id); // el dato cambio: se invalida la cache
        return p;
    }

    private void actualizarAtraso(Prestamo p) {
        if (!"ACTIVO".equals(p.getEstado())) return;
        try {
            LocalDate limite = LocalDate.parse(p.getFechaDevolucionEstimada(), FORMATO);
            if (LocalDate.now().isAfter(limite)) p.setEstado("ATRASADO");
        } catch (Exception ignored) {
            // si la fecha viene en otro formato no se evalua el atraso
        }
    }

    private Map<String, Object> respuesta(String fuente, long inicio, Object data) {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("fuente", fuente);
        r.put("tiempoMs", System.currentTimeMillis() - inicio);
        r.put("data", data);
        return r;
    }

    private void simularLatenciaBD() {
        try { Thread.sleep(80); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
