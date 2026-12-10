package com.biblioteca.catalogo.service;

import com.biblioteca.catalogo.model.Libro;
import com.biblioteca.catalogo.repository.LibroRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class LibroService implements CommandLineRunner {

    private static final Duration TTL = Duration.ofSeconds(60);
    private static final String PREFIJO = "libro:";

    private final LibroRepository repo;
    private final RedisTemplate<String, Object> redis;

    public LibroService(LibroRepository repo, RedisTemplate<String, Object> redis) {
        this.repo = repo;
        this.redis = redis;
    }

    // Datos de ejemplo: se insertan solo si la tabla esta vacia
    @Override
    public void run(String... args) {
        if (repo.count() == 0) {
            repo.save(new Libro("978-3-16-148410-0", "Cien Años de Soledad", "Gabriel García Márquez",
                    "Realismo mágico", 1967, 5, 3));
            repo.save(new Libro("978-84-376-0494-7", "Don Quijote de la Mancha", "Miguel de Cervantes",
                    "Novela", 1605, 4, 4));
            repo.save(new Libro("978-0-14-303943-3", "Huasipungo", "Jorge Icaza",
                    "Indigenismo", 1934, 2, 0));
        }
    }

    // Patron Cache-Aside: Redis primero; si no esta, PostgreSQL y se guarda en Redis con TTL
    public Map<String, Object> buscarPorIsbn(String isbn) {
        long inicio = System.currentTimeMillis();
        String clave = PREFIJO + isbn;

        Object enCache = redis.opsForValue().get(clave);
        if (enCache != null) {
            return respuesta("CACHE Redis", inicio, enCache);
        }

        simularLatenciaBD();
        Libro libro = repo.findById(isbn).orElse(null);
        if (libro == null) {
            return null;
        }
        redis.opsForValue().set(clave, libro, TTL);
        return respuesta("BASE DE DATOS", inicio, libro);
    }

    public Libro crear(Libro libro) {
        if (libro.getCopiasTotales() == null) libro.setCopiasTotales(1);
        if (libro.getCopiasDisponibles() == null) libro.setCopiasDisponibles(libro.getCopiasTotales());
        libro.setDisponible(libro.getCopiasDisponibles() > 0);
        Libro guardado = repo.save(libro);
        redis.delete(PREFIJO + libro.getIsbn()); // invalida la cache si existia
        return guardado;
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
