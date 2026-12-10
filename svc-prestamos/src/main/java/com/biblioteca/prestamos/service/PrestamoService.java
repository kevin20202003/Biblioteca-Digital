package com.biblioteca.prestamos.service;

import com.biblioteca.prestamos.model.Prestamo;
import com.biblioteca.prestamos.repository.PrestamoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

@Service
public class PrestamoService implements CommandLineRunner {

    private static final Duration TTL = Duration.ofSeconds(60);
    private static final String PREFIJO = "prestamo:";
    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("EEE MMM dd yyyy", Locale.ENGLISH);

    private final PrestamoRepository repo;
    private final RedisTemplate<String, Object> redis;

    public PrestamoService(PrestamoRepository repo, RedisTemplate<String, Object> redis) {
        this.repo = repo;
        this.redis = redis;
    }

    // Prestamo de ejemplo: se inserta solo si la tabla esta vacia
    @Override
    public void run(String... args) {
        if (repo.count() == 0) {
            Prestamo p = new Prestamo();
            p.setId("PRE-1780676532330");
            p.setIsbn("978-3-16-148410-0");
            p.setMiembroId("M001");
            LocalDate hoy = LocalDate.now();
            p.setFechaPrestamo(hoy.format(FORMATO));
            p.setFechaDevolucionEstimada(hoy.plusDays(14).format(FORMATO));
            p.setEstado("ACTIVO");
            repo.save(p);
        }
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
        return repo.save(p);
    }

    // Patron Cache-Aside: Redis primero; si no esta, PostgreSQL y se guarda en Redis con TTL
    public Map<String, Object> buscarPorId(String id) {
        long inicio = System.currentTimeMillis();
        String clave = PREFIJO + id;

        Object enCache = redis.opsForValue().get(clave);
        if (enCache != null) {
            return respuesta("CACHE Redis", inicio, enCache);
        }

        simularLatenciaBD();
        Prestamo p = repo.findById(id).orElse(null);
        if (p == null) {
            return null;
        }
        if (actualizarAtraso(p)) {
            p = repo.save(p);
        }
        redis.opsForValue().set(clave, p, TTL);
        return respuesta("BASE DE DATOS", inicio, p);
    }

    public Prestamo devolver(String id) {
        Prestamo p = repo.findById(id).orElse(null);
        if (p == null) {
            return null;
        }
        p.setFechaDevolucionReal(LocalDate.now().format(FORMATO));
        p.setEstado("DEVUELTO");
        Prestamo guardado = repo.save(p);
        redis.delete(PREFIJO + id); // el dato cambio: se invalida la cache
        return guardado;
    }

    private boolean actualizarAtraso(Prestamo p) {
        if (!"ACTIVO".equals(p.getEstado())) return false;
        try {
            LocalDate limite = LocalDate.parse(p.getFechaDevolucionEstimada(), FORMATO);
            if (LocalDate.now().isAfter(limite)) {
                p.setEstado("ATRASADO");
                return true;
            }
        } catch (Exception ignored) {
            // si la fecha viene en otro formato no se evalua el atraso
        }
        return false;
    }

    private Map<String, Object> respuesta(String fuente, long inicio, Object data) {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("fuente", fuente);
        r.put("tiempoMs", System.currentTimeMillis() - inicio);
        r.put("data", data);
        return r;
    }

    // Simula la latencia de una BD en red (~80ms), igual que en la practica guiada
    private void simularLatenciaBD() {
        try { Thread.sleep(80); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
