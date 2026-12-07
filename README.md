# Sistema de Gestión de Biblioteca Digital — Microservicios

Arquitectura: **Cliente → NGINX (API Gateway, 8080) → 3 microservicios Spring Boot → Redis (caché compartida, 6379)**.
Los tres servicios son independientes y no se llaman entre sí.

| Servicio | Puerto | Endpoints | TTL caché |
|---|---|---|---|
| svc-catalogo | 8091 | `GET /libros/{isbn}` · `POST /libros` · `GET /catalogo/health` | 60 s |
| svc-prestamos | 8092 | `POST /prestamos` · `GET /prestamos/{id}` · `PUT /prestamos/{id}/devolver` · `GET /prestamos/health` | 60 s |
| svc-miembros | 8093 | `GET /miembros/{id}` · `POST /miembros` · `GET /miembros/health` | 120 s |

La "base de datos" es un mapa en memoria con una latencia simulada de ~80 ms. Los GET con caché
responden con el campo `fuente`: `BASE DE DATOS` la primera vez y `CACHE Redis` mientras dure el TTL.

## Levantar todo

```bash
docker compose up --build -d
docker compose ps
```

## Datos de ejemplo precargados

- Libro: `978-3-16-148410-0` (Cien Años de Soledad)
- Miembro: `M001` (Carla Mendoza)
- Préstamo: `PRE-1780676532330`

## Pruebas a través del Gateway (puerto 8080)

```bash
# Catálogo
curl http://localhost:8080/catalogo/health
curl http://localhost:8080/libros/978-3-16-148410-0     # 1ra vez: BASE DE DATOS
curl http://localhost:8080/libros/978-3-16-148410-0     # 2da vez: CACHE Redis
curl -X POST http://localhost:8080/libros -H "Content-Type: application/json" -d "{\"isbn\":\"978-9978-1\",\"titulo\":\"La Emancipada\",\"autor\":\"Miguel Riofrío\",\"genero\":\"Novela\",\"anioPublicacion\":1863,\"copiasTotales\":3,\"copiasDisponibles\":3}"

# Préstamos
curl http://localhost:8080/prestamos/health
curl -X POST http://localhost:8080/prestamos -H "Content-Type: application/json" -d "{\"isbn\":\"978-3-16-148410-0\",\"miembroId\":\"M001\"}"
curl http://localhost:8080/prestamos/PRE-1780676532330  # BASE DE DATOS, luego CACHE Redis
curl -X PUT http://localhost:8080/prestamos/PRE-1780676532330/devolver

# Miembros
curl http://localhost:8080/miembros/health
curl http://localhost:8080/miembros/M001                # BASE DE DATOS, luego CACHE Redis
curl -X POST http://localhost:8080/miembros -H "Content-Type: application/json" -d "{\"nombre\":\"Kevin Chala\",\"email\":\"kevin@uisrael.edu.ec\",\"tipoMiembro\":\"ESTUDIANTE\"}"
```

> En Windows usa `curl.exe` en PowerShell (o ejecuta los comandos desde CMD / Git Bash).

## Apagar

```bash
docker compose down
```
