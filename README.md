# andbank-api-seed

Proyecto semilla para la **Capacitación IA — Módulos 1 y 2**.

Es un backend Spring Boot mínimo con **una feature ya implementada (`Cliente`)** que sigue
convenciones claras. La base H2 ya trae cargadas las tablas `clientes` **y** `cuentas` con datos,
pero **no existe código Java que exponga las cuentas**. Exponerlas es la tarea del ejercicio.

---

## Requisitos

- Java 17 o superior (probado con 17 y 21)
- Maven 3.9+

## Cómo correrlo

```bash
mvn spring-boot:run
```

La API queda en `http://localhost:8080`.

### Consola de H2

`http://localhost:8080/h2-console`

| Campo    | Valor                            |
|----------|----------------------------------|
| JDBC URL | `jdbc:h2:mem:andbank`            |
| User     | `sa`                             |
| Password | *(vacío)*                        |

Ahí se ven las dos tablas con datos: `CLIENTES` (5 filas) y `CUENTAS` (6 filas).

### Probar la API de clientes

```bash
curl http://localhost:8080/api/clientes
curl http://localhost:8080/api/clientes/1

curl -X POST http://localhost:8080/api/clientes \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Ana","apellido":"Lopez","email":"ana.lopez@example.com","documento":"29111222"}'
```

Probar también los errores (todo sale envuelto en el mismo formato):

```bash
# 404 -> manejado por GlobalExceptionHandler
curl http://localhost:8080/api/clientes/999

# 400 -> validación del Request DTO
curl -X POST http://localhost:8080/api/clientes \
  -H "Content-Type: application/json" -d '{"nombre":"","email":"no-es-mail"}'

# 409 -> regla de negocio (email duplicado)
curl -X POST http://localhost:8080/api/clientes \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Maria","apellido":"Gonzalez","email":"maria.gonzalez@example.com","documento":"99999999"}'
```

---

## Convenciones del proyecto (esto es la lección)

La feature `Cliente` establece patrones que la nueva feature **debe respetar**. Un prompt vago
tirado directo al Agent tiende a romperlos. Estos son los que conviene mirar en el diff:

1. **Envelope `ApiResponse<T>`** — ningún endpoint devuelve la entidad cruda ni un DTO suelto;
   todo sale por `ApiResponse.ok(...)` / `ApiResponse.error(...)`.
2. **Errores centralizados** — `GlobalExceptionHandler` (`@RestControllerAdvice`) traduce
   `ResourceNotFoundException` → 404 y `BusinessException` → 409. Nada de `try/catch` ni 404 a mano.
3. **DTOs separados** — `XxxRequest` (con Bean Validation) y `XxxResponse`. La entidad JPA
   nunca sale del service.
4. **Mapper dedicado** — la conversión entidad ↔ DTO vive en un `@Component` Mapper.
5. **Service interface + Impl** — la lógica y las validaciones de negocio viven en el service.
   El controller es fino y solo delega.
6. **Estructura por feature** — todo lo de `Cliente` vive en el paquete `cliente`. La nueva
   feature debería vivir en su propio paquete `cuenta`.

> Nota intencional: el proyecto **no** trae `.cursor/rules`. Las convenciones viven en el
> código a propósito, para que el valor del modo **Ask** (descubrirlas leyendo el repo) quede claro.
