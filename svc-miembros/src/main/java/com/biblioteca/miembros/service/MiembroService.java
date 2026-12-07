package com.biblioteca.miembros.service;

import com.biblioteca.miembros.model.Miembro;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class MiembroService {

    private static final Duration TTL = Duration.ofSeconds(120);
    private static final String PREFIJO = "miembro:";
    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("EEE MMM dd yyyy", Locale.ENGLISH);

    private final Map<String, Miembro> baseDatos = new ConcurrentHashMap<>();
    private final AtomicInteger secuencia = new AtomicInteger(0);
    private final RedisTemplate<String, Object> redis;

    public MiembroService(RedisTemplate<String, Object> redis) {
        this.redis = redis;
        Miembro m = new Miembro();
        m.setNombre("Carla Mendoza");
        m.setEmail("carla.mendoza@uisrael.edu.ec");
        m.setTipoMiembro("ESTUDIANTE");
        crear(m); // queda como M001
    }

    public Miembro crear(Miembro datos) {
        Miembro m = new Miembro();
        m.setId(String.format("M%03d", secuencia.incrementAndGet()));
        m.setNombre(datos.getNombre());
        m.setEmail(datos.getEmail());
        m.setTipoMiembro(datos.getTipoMiembro() != null ? datos.getTipoMiembro().toUpperCase() : "ESTUDIANTE");
        m.setFechaRegistro(LocalDate.now().format(FORMATO));
        m.setPrestamosActivos(0);
        baseDatos.put(m.getId(), m);
        return m;
    }

    public Map<String, Object> buscarPorId(String id) {
        long inicio = System.currentTimeMillis();
        String clave = PREFIJO + id;

        Object enCache = redis.opsForValue().get(clave);
        if (enCache != null) {
            return respuesta("CACHE Redis", inicio, enCache);
        }

        simularLatenciaBD();
        Miembro m = baseDatos.get(id);
        if (m == null) {
            return null;
        }
        redis.opsForValue().set(clave, m, TTL);
        return respuesta("BASE DE DATOS", inicio, m);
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
