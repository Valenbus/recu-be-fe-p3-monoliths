# Patrones de diseño (GoF) aplicados

Arquitectura: DDD por capas (`domain` puro / `application` / `infrastructure` / `interfaces`).
Mapeo separado por responsabilidad: **ModelMapper** solo Dominio↔Entity (persistencia) y **ObjectMapper** (Jackson) solo Dominio→DTO (salida al frontend).

| Patrón GoF | Tipo | Clases / ubicación |
|---|---|---|
| **Strategy** | Comportamiento | `domain/rules/ReglaColocacion` + las 7 reglas concretas; `domain/service/ValidadorMovimiento` es el contexto que las ejecuta |
| **Template Method** | Comportamiento | `domain/rules/ReglaBase` define `validar()` (plantilla) que delega en `evaluar()` (abstracto) implementado por cada regla |
| **Command** | Comportamiento | `domain/command/ColocarMonolitoCommand` encapsula una jugada; el Controller lo arma desde el DTO y `PartidaService` lo ejecuta |
| **Factory Method** | Creacional | `domain/service/MonolitoFactory` crea `Monolito`; `domain/service/GeneradorPartida.crear()` produce la `Partida` |
| **Builder** | Creacional | `domain/model/Monolito` (Lombok `@Builder`) y armado de sus 8 caras |
| **Adapter** | Estructural | `infrastructure/persistence/PartidaRepositorioImpl` adapta Spring Data JPA al puerto `domain/repository/PartidaRepositorio`; mappers de persistencia/presentación |
| **Facade** | Estructural | `application/service/PartidaService` unifica generador + validador + repositorio detrás de una interfaz simple |
| **Chain of Responsibility** | Comportamiento | Cadena de filtros de Spring Security: `RateLimitFilter` → validación JWT (resource server) |
| **Singleton** | Creacional | Beans gestionados por el contenedor de Spring (`@Service`, `@Component`, `@Bean`) |

Cada clase incluye un comentario `// Patrón GoF: <nombre>` en su declaración.
