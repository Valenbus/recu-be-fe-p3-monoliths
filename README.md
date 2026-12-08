# El Desafío de los Monolitos Cromáticos

> Recuperatorio de **Programación III** · Tecnicatura Universitaria en Programación, UTN FRC (2026).

Juego de lógica: reconstruir una torre de **36 monolitos** (prismas hexagonales de 8 caras)
respetando las reglas de conexión y composición. Backend Spring Boot + Frontend Angular 3D.

## Arquitectura (DDD por capas)

```
Backend/src/main/java/com/example/demo
├── domain/          # Modelo puro (sin frameworks): model, rules, service, command, repository (puerto), exception
├── application/     # Casos de uso (services) — Facade sobre el dominio
├── infrastructure/  # Entities JPA, repos Spring Data, adapters, seguridad (JWT + Bucket4j), config
└── interfaces/      # Controllers REST, DTOs, mappers (ObjectMapper), manejo de excepciones
```

- **Mapeo separado**: `ModelMapper` sólo Dominio↔Entity (persistencia); `ObjectMapper` (Jackson) sólo Dominio→DTO (salida).
- **Seguridad**: OAuth 2.1 / JWT (HS256 auto-emitido en `/auth/login`) + Rate Limiting por IP (Bucket4j).
- **Patrones GoF**: ver [Backend/PATRONES.md](Backend/PATRONES.md) (Strategy, Template Method, Command, Factory, Builder, Adapter, Facade, Chain of Responsibility, Singleton).

## Cómo correr

**Backend** (Java 21, puerto 8080):
```bash
cd Backend
./mvnw spring-boot:run     # API en http://localhost:8080 · consola H2 en /h2-console
./mvnw test                # 14 tests (reglas, generador, integración con JWT, rate limit)
```

**Frontend** (Node 20+, puerto 4200):
```bash
cd Frontend
npm install
npm start                  # http://localhost:4200
```

Credenciales demo: **jugador / jugador123**.

## API (todas bajo `/api/v1`, requieren `Authorization: Bearer <token>` salvo el login)

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/auth/login` | Devuelve un JWT |
| POST | `/games` | Crea una partida (genera 36 monolitos con solución garantizada) |
| GET | `/games/{id}` | Estado de la partida |
| GET | `/games/{id}/monoliths` | Monolitos disponibles |
| POST | `/games/{id}/placements` | Coloca un monolito (valida las 7 reglas; 422 si es inválido) |

## Reglas del juego (7)
Conexión (misma figura, distinto color) · color vertical (≤2 consecutivos) · figura vertical
(consecutivos distintos) · estrellas frontales (no 3 seguidas) · diversidad en bloques de 6 ·
límite frontal (no 4 figuras seguidas) · filtro de color en múltiplos de 5.

---

<sub>Scaffolding original de GitHub Classroom (EXAM-BE-FE-Empty-Scaffolding).</sub>
