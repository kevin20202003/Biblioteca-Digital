package com.biblioteca.miembros.service;

import com.biblioteca.miembros.model.Miembro;
import com.biblioteca.miembros.repository.MiembroRepository;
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
public class MiembroService implements CommandLineRunner {

    private static final Duration TTL = Duration.ofSeconds(120);
    private static final String PREFIJO = "miembro:";
    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("EEE MMM dd yyyy", Locale.ENGLISH);

    private final MiembroRepository repo;
    private final RedisTemplate<String, Object> redis;

    public MiembroService(MiembroRepository repo, RedisTemplate<String, Object> redis) {
        this.repo = repo;
        this.redis = redis;
    }

    // Miembro de ejemplo: se inserta solo si la tabla esta vacia (queda como M001)
    @Override
    public void run(String... args) {
        if (repo.count() == 0) {
            Miembro m = new Miembro();
            m.setNombre("Carla Mendoza");
            m.setEmail("carla.mendoza@uisrael.edu.ec");
            m.setTipoMiembro("ESTUDIANTE");
            crear(m);
        }
    }

    public synchronized Miembro crear(Miembro datos) {
        Miembro m = new Miembro();
        m.setId(siguienteId());
        m.setNombre(datos.getNombre());
        m.setEmail(datos.getEmail());
        m.setTipoMiembro(datos.getTipoMiembro() != null ? datos.getTipoMiembro().toUpperCase() : "ESTUDIANTE");
        m.setFechaRegistro(LocalDate.now().format(FORMATO));
        m.setPrestamosActivos(0);
        return repo.save(m);
    }

    // Genera M001, M002, ... sin repetir
    private String siguienteId() {
        long n = repo.count() + 1;
        String id = String.format("M%03d", n);
        while (repo.existsById(id)) {
            id = String.format("M%03d", ++n);
        }
        return id;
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
        Miembro m = repo.findById(id).orElse(null);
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

    // Simula la latencia de una BD en red (~80ms), igual que en la practica guiada
    private void simularLatenciaBD() {
        try { Thread.sleep(80); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
