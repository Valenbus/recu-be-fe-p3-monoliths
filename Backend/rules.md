# Backend Rules — Spring Boot 4.1 + Java 21

**Claude must follow these.** Read alongside [../rules.md](../rules.md).

## Layered architecture (strict)

```
Controller  →  Service  →  Repository  →  Entity (DB)
   ↑              ↑
  DTO          uses Mapper (ModelMapper) to convert DTO ↔ Entity
```

- **Controller**: HTTP only — receive DTOs, return DTOs, no business logic, no JPA calls.
- **Service**: business logic, transactions (`@Transactional`), orchestration. Returns DTOs.
- **Repository**: extends `JpaRepository<Entity, IdType>`. No business logic.
- **Entity**: persistence shape only. **Never** returned from a controller.
- **DTO**: API shape. Lives in `dto/` (e.g. `UserDto`, `CreateUserDto`, `UpdateUserDto`).
- **Mapper**: a `@Component` wrapping `ModelMapper`, or a dedicated mapper class. Inject it; don't `new` it.

## Package layout (feature-first)

```
com.example.demo
├── user/
│   ├── UserController.java
│   ├── UserService.java
│   ├── UserRepository.java
│   ├── User.java                (entity)
│   ├── dto/UserDto.java
│   └── dto/CreateUserDto.java
├── config/                       (CORS, Security, ModelMapper bean)
└── common/exception/             (custom exceptions + GlobalExceptionHandler)
```

## REST conventions

- Resource URLs: `/api/v1/users`, `/api/v1/users/{id}`, `/api/v1/users/{id}/orders`. **Plural nouns. No verbs. Version prefix always.**
- Verbs: `GET` list/read, `POST` create, `PUT` full replace, `PATCH` partial, `DELETE` remove.
- Status codes: `200` OK, `201` Created (+ `Location` header), `204` No Content, `400` validation, `404` not found, `409` conflict, `500` server.
- Return `ResponseEntity<T>` from controllers when you need to set status/headers.

```java
@PostMapping
public ResponseEntity<UserDto> create(@Valid @RequestBody CreateUserDto dto) {
    UserDto saved = service.create(dto);
    return ResponseEntity.status(HttpStatus.CREATED).body(saved);
}
```

## DTOs + Validation

- **Always** accept DTOs in controllers, never entities. **Always** return DTOs.
- Annotate request DTOs with Bean Validation: `@NotNull`, `@NotBlank`, `@Email`, `@Size`, `@Min`, `@Positive`.
- Add `@Valid` on the controller parameter to trigger validation.
- `@Data` on DTOs is fine (no JPA equals/hashCode footguns).

```java
public record CreateUserDto(
    @NotBlank @Size(max = 80) String name,
    @NotBlank @Email String email
) {}
```

Records are great for immutable DTOs. Use classes + Lombok when you need setters (e.g. partial updates).

## Exception handling

- Custom exceptions extend `RuntimeException`: `NotFoundException`, `ConflictException`, etc.
- One `@RestControllerAdvice` class with `@ExceptionHandler` methods → consistent error shape.
- Never let a raw stack trace leak in the response body.

```java
@RestControllerAdvice
class GlobalExceptionHandler {
    @ExceptionHandler(NotFoundException.class)
    ResponseEntity<ErrorResponse> handleNotFound(NotFoundException ex) {
        return ResponseEntity.status(404).body(ErrorResponse.of(404, ex.getMessage()));
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) { ... }
}
```

## JPA entities

- `@Entity`, `@Table(name = "users")`, `@Id`, `@GeneratedValue(strategy = IDENTITY)`.
- Use `@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder` — **avoid `@Data` on entities** (the generated `equals`/`hashCode` breaks with lazy proxies).
- Mark string columns `@Column(nullable = false, length = N)` when relevant.
- Default `FetchType` is `LAZY` for `@OneToMany`/`@ManyToMany`, `EAGER` for `@*ToOne` — **override all to-one relationships to `LAZY`**.

## Relationships

- Bidirectional: owning side has `@JoinColumn`, inverse side has `mappedBy`.
- Avoid `CascadeType.ALL` unless the child genuinely has no life outside the parent (e.g. `Order` → `OrderItem`).
- For lists in `@OneToMany`, initialize: `private List<Order> orders = new ArrayList<>();`.

```java
@Entity
class User {
    @Id @GeneratedValue(strategy = IDENTITY) Long id;
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    List<Order> orders = new ArrayList<>();
}
```

## Repositories

- Extend `JpaRepository<Entity, Long>`.
- Derived queries first: `findByEmail(String email)`, `existsByEmail(...)`.
- Use `@Query` (JPQL) when derived names get ugly. Native queries only as a last resort.

## Services

- `@Service` + constructor injection. **Never `@Autowired` on fields.**
- `@Transactional` on write methods. `@Transactional(readOnly = true)` on read methods (or class-level read-only + override on writes).
- Throw domain exceptions (`NotFoundException`) — let the advice translate them to HTTP.

```java
@Service
@RequiredArgsConstructor
class UserService {
    private final UserRepository repo;
    private final ModelMapper mapper;

    @Transactional
    public UserDto create(CreateUserDto dto) {
        User entity = mapper.map(dto, User.class);
        return mapper.map(repo.save(entity), UserDto.class);
    }
}
```

## ModelMapper

- Register one `@Bean ModelMapper modelMapper()` in `config/`.
- Inject it; don't `new ModelMapper()` per call.
- For non-trivial mappings, configure `TypeMap` once at startup, not per request.

## Lombok cheat-sheet

| Where | Use |
|-------|-----|
| Entity | `@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder` |
| DTO (class) | `@Data @NoArgsConstructor @AllArgsConstructor` |
| DTO (record) | none — records are already immutable |
| Service / Component | `@RequiredArgsConstructor` (constructor injection of `final` fields) |

## Security

- Even a permissive dev config must be **explicit**. Don't ship the default "everything requires auth" if the exam doesn't need it.
- For exam: a `SecurityFilterChain` bean that `permitAll()` on `/api/**` and disables CSRF is usually enough.

```java
@Bean
SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    return http.csrf(c -> c.disable())
        .authorizeHttpRequests(a -> a.anyRequest().permitAll())
        .build();
}
```

## Don't

- Don't return entities from controllers.
- Don't use field injection.
- Don't put business logic in controllers or repositories.
- Don't catch `Exception` and swallow it.
- Don't use `EAGER` fetching by default.
- Don't add `@Transactional` to controllers.
