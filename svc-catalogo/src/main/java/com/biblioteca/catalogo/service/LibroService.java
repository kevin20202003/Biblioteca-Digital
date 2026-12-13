package com.biblioteca.catalogo.service;

import com.biblioteca.catalogo.dto.LibroRequest;
import com.biblioteca.catalogo.model.Libro;
import com.biblioteca.catalogo.repository.LibroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class LibroService {

    private static final Duration TTL = Duration.ofSeconds(60);

    @Autowired
    private LibroRepository libroRepository;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    // Consulta con cache: primero Redis, si no esta va a PostgreSQL y lo guarda en Redis
    public Map<String, Object> buscarPorIsbn(String isbn) {
        long inicio = System.currentTimeMillis();
        String clave = "libro:" + isbn;

        Object enCache = redisTemplate.opsForValue().get(clave);
        if (enCache != null) {
            return respuesta("CACHE Redis", inicio, enCache);
        }

        simularLatenciaBD();
        Libro libro = libroRepository.findById(isbn).orElse(null);
        if (libro == null) {
            return null;
        }
        redisTemplate.opsForValue().set(clave, libro, TTL);
        return respuesta("BASE DE DATOS", inicio, libro);
    }

    public Libro crear(LibroRequest dto) {
        Libro libro = new Libro();
        libro.setIsbn(dto.getIsbn());
        libro.setTitulo(dto.getTitulo());
        libro.setAutor(dto.getAutor());
        libro.setGenero(dto.getGenero());
        libro.setAnioPublicacion(dto.getAnioPublicacion());
        libro.setCopiasTotales(dto.getCopiasTotales());
        libro.setCopiasDisponibles(dto.getCopiasDisponibles());
        libro.setDisponible(dto.getCopiasDisponibles() > 0);
        return libroRepository.save(libro);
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
