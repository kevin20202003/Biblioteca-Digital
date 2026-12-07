package com.biblioteca.catalogo.service;

import com.biblioteca.catalogo.model.Libro;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LibroService {

    private static final Duration TTL = Duration.ofSeconds(60);
    private static final String PREFIJO = "libro:";

    // "Base de datos" simulada en memoria (igual que en la practica guiada)
    private final Map<String, Libro> baseDatos = new ConcurrentHashMap<>();
    private final RedisTemplate<String, Object> redis;

    public LibroService(RedisTemplate<String, Object> redis) {
        this.redis = redis;
        guardarEnBD(new Libro("978-3-16-148410-0", "Cien Años de Soledad", "Gabriel García Márquez",
                "Realismo mágico", 1967, 5, 3));
        guardarEnBD(new Libro("978-84-376-0494-7", "Don Quijote de la Mancha", "Miguel de Cervantes",
                "Novela", 1605, 4, 4));
        guardarEnBD(new Libro("978-0-14-303943-3", "Huasipungo", "Jorge Icaza",
                "Indigenismo", 1934, 2, 0));
    }

    private void guardarEnBD(Libro libro) {
        baseDatos.put(libro.getIsbn(), libro);
    }

    public Map<String, Object> buscarPorIsbn(String isbn) {
        long inicio = System.currentTimeMillis();
        String clave = PREFIJO + isbn;

        Object enCache = redis.opsForValue().get(clave);
        if (enCache != null) {
            return respuesta("CACHE Redis", inicio, enCache);
        }

        simularLatenciaBD();
        Libro libro = baseDatos.get(isbn);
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
        guardarEnBD(libro);
        redis.delete(PREFIJO + libro.getIsbn()); // invalida cache si existia
        return libro;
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
