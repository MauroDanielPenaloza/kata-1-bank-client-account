# Kata-1-bank-client-account-api-seed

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

