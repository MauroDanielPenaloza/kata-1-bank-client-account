---
name: Implementar API Cuentas
overview: Crear el módulo `cuenta` siguiendo el mismo patrón vertical de `Cliente` (entity, repository, service, mapper, DTOs, controllers) para exponer los 3 endpoints definidos en Tarea1.md sobre la tabla `cuentas` ya existente en H2.
todos:
  - id: enums-entity-repo
    content: Crear TipoCuenta, Moneda, entidad Cuenta y CuentaRepository
    status: completed
  - id: dtos-mapper
    content: Crear CuentaRequest, CuentaResponse y CuentaMapper con defaults de apertura
    status: completed
  - id: service
    content: Implementar CuentaService / CuentaServiceImpl con validación de cliente y reglas de negocio
    status: completed
  - id: controllers
    content: Crear ClienteCuentaController (GET list + POST) y CuentaController (GET by id)
    status: completed
  - id: test-script
    content: Crear test-api-accounts.ps1 con casos exitosos y de error (404, 400)
    status: completed
  - id: verify
    content: Compilar con mvn compile y ejecutar test-api-accounts.ps1 contra la API en marcha
    status: completed
isProject: false
---

# Plan: API de Cuentas (Tarea1)

## Objetivo

Exponer cuentas bancarias respetando las convenciones del módulo [`Cliente`](src/main/java/com/andbank/api/cliente/ClienteController.java):

- `GET /api/clients/{clientId}/accounts` — listar cuentas de un cliente
- `GET /api/accounts/{id}` — obtener una cuenta
- `POST /api/clients/{clientId}/accounts` — abrir una cuenta

> **Nota:** Tarea1.md usa paths en español; este plan adopta paths en inglés para el módulo de cuentas. El módulo `Cliente` existente sigue en `/api/clientes`.

No se modifica [`schema.sql`](src/main/resources/schema.sql) ni [`GlobalExceptionHandler`](src/main/java/com/andbank/api/common/exception/GlobalExceptionHandler.java): la tabla ya existe y los errores 404/409/400 ya están centralizados.

## Arquitectura

```mermaid
flowchart TB
    subgraph controllers [Controllers]
        CCC[ClienteCuentaController]
        CC[CuentaController]
    end
    subgraph service [Service Layer]
        CSI[CuentaServiceImpl]
    end
    subgraph data [Data Layer]
        CuR[CuentaRepository]
        ClR[ClienteRepository]
    end
    CCC -->|"GET/POST /api/clients/{id}/accounts"| CSI
    CC -->|"GET /api/accounts/{id}"| CSI
    CSI --> CuR
    CSI --> ClR
```

## Estructura de archivos a crear

Nuevo paquete `com.andbank.api.cuenta` (escaneado automáticamente por [`AndbankApiApplication`](src/main/java/com/andbank/api/AndbankApiApplication.java)):

```
src/main/java/com/andbank/api/cuenta/
├── TipoCuenta.java              # CAJA_AHORRO, CUENTA_CORRIENTE
├── Moneda.java                  # ARS, USD
├── Cuenta.java                  # Entidad JPA → tabla "cuentas"
├── CuentaRepository.java
├── CuentaService.java
├── CuentaServiceImpl.java
├── CuentaMapper.java
├── CuentaController.java        # GET /api/accounts/{id}
├── ClienteCuentaController.java # GET/POST anidados bajo /api/clients/{clientId}/accounts
└── dto/
    ├── CuentaRequest.java
    └── CuentaResponse.java

test-api-accounts.ps1              # Script de pruebas (raíz del proyecto)
```

## Capa de datos

### Entidad `Cuenta`

Mapear columnas de [Tarea1.md](Tarea1.md) con el mismo estilo que [`Cliente.java`](src/main/java/com/andbank/api/cliente/Cliente.java):

| Columna | Java |
|---------|------|
| `id` | `Long` + `@GeneratedValue(IDENTITY)` |
| `cliente_id` | `Long clienteId` (sin `@ManyToOne`, coherente con el proyecto) |
| `numero_cuenta` | `String`, `unique = true`, `length = 30` |
| `tipo` | `TipoCuenta` con `@Enumerated(STRING)` |
| `moneda` | `Moneda` con `@Enumerated(STRING)` |
| `saldo` | `BigDecimal`, `precision = 15, scale = 2` |
| `activa` | `boolean` |
| `fecha_apertura` | `LocalDate` |

### Repository

```java
public interface CuentaRepository extends JpaRepository<Cuenta, Long> {
    List<Cuenta> findByClienteId(Long clienteId);
    boolean existsByNumeroCuenta(String numeroCuenta);
}
```

## DTOs y Mapper

### `CuentaRequest` (POST)

Campos obligatorios: `tipo` y `moneda` (como enums, con `@NotNull` y mensajes en español, igual que [`ClienteRequest`](src/main/java/com/andbank/api/cliente/dto/ClienteRequest.java)).

`Tarea1.md` no define el body; esta es la decisión mínima alineada con "abrir una cuenta": el cliente elige tipo y moneda, el resto lo asigna el sistema.

### `CuentaResponse`

Todos los campos de la entidad, incluido `clienteId`.

### `CuentaMapper`

Responsable de defaults al crear (análogo a `activo=true` y `fechaAlta=now()` en [`ClienteMapper`](src/main/java/com/andbank/api/cliente/ClienteMapper.java)):

- `saldo = BigDecimal.ZERO`
- `activa = true`
- `fechaApertura = LocalDate.now()`
- `clienteId` = path variable `clientId` del POST
- `numeroCuenta` = generado automáticamente (ej. `"ACC-" + clienteId + "-" + System.currentTimeMillis()`), truncado a 30 chars si hiciera falta

## Service (`CuentaServiceImpl`)

Interfaz con 3 métodos; implementación con `@Service`, `@Transactional` y `@Transactional(readOnly = true)` en lecturas (como [`ClienteServiceImpl`](src/main/java/com/andbank/api/cliente/ClienteServiceImpl.java)).

Inyectar: `CuentaRepository`, `CuentaMapper`, `ClienteRepository`.

| Método | Lógica |
|--------|--------|
| `listarPorCliente(clienteId)` | Si `!clienteRepository.existsById(clienteId)` → `ResourceNotFoundException`. Buscar con `findByClienteId`, mapear a lista (puede estar vacía). |
| `obtenerPorId(id)` | `findById` o `ResourceNotFoundException` con mensaje `"No se encontro la cuenta con id {id}"`. |
| `abrir(clienteId, request)` | Validar cliente existe (404). Mapear request a entidad con defaults. Si `existsByNumeroCuenta` → `BusinessException` (409). `save` y devolver response. |

Helper privado `buscarOFallar(Long id)` igual al patrón de clientes.

## Controllers (finos, sin try/catch)

### [`ClienteCuentaController`](src/main/java/com/andbank/api/cuenta/ClienteCuentaController.java)

```java
@RequestMapping("/api/clients/{clientId}/accounts")
```

- `GET` → `ApiResponse.ok(cuentaService.listarPorCliente(clientId))`
- `POST` con `@Valid @RequestBody CuentaRequest` → `ResponseEntity.status(CREATED).body(ApiResponse.ok(..., "Cuenta abierta correctamente"))`

### [`CuentaController`](src/main/java/com/andbank/api/cuenta/CuentaController.java)

```java
@RequestMapping("/api/accounts")
```

- `GET /{id}` → `ApiResponse.ok(cuentaService.obtenerPorId(id))`

## Script de pruebas

Crear [`test-api-accounts.ps1`](test-api-accounts.ps1) en la raíz del proyecto, siguiendo la misma estructura que [`test-api-clientes.ps1`](test-api-clientes.ps1):

- Parámetro `$BaseUrl` (default `http://localhost:8080`)
- Funciones reutilizadas: `Write-TestHeader` e `Invoke-ApiTest` (misma lógica PS 5/7, colores, JSON formateado)
- URLs base:
  - `$ClientAccountsUrl = "$BaseUrl/api/clients/{clientId}/accounts"`
  - `$AccountsUrl = "$BaseUrl/api/accounts"`

### Casos a cubrir

| Caso | Método | URI | Status esperado |
|------|--------|-----|-----------------|
| Listar cuentas del cliente 1 (seed) | GET | `/api/clients/1/accounts` | 200 |
| Obtener cuenta por id (seed) | GET | `/api/accounts/1` | 200 |
| Abrir cuenta | POST | `/api/clients/1/accounts` | 201 |
| Cliente inexistente | GET | `/api/clients/999/accounts` | 404 |
| Cuenta inexistente | GET | `/api/accounts/999` | 404 |
| Validación body vacío | POST | `/api/clients/1/accounts` con `{}` | 400 |

Body del POST exitoso:

```powershell
$openBody = @{
    tipo   = "CAJA_AHORRO"
    moneda = "ARS"
} | ConvertTo-Json -Compress
```

Body de validación:

```powershell
$validationBody = '{}'
```

No se incluye caso 409 (numero de cuenta duplicado): el numero se genera automaticamente y es poco reproducible sin forzar colision.

Ejecución:

```powershell
# Con la API corriendo (mvn spring-boot:run)
.\test-api-accounts.ps1
# .\test-api-accounts.ps1 -BaseUrl "http://localhost:8080"
```

## Qué NO tocar

- [`application.properties`](src/main/resources/application.properties) — JPA ya apunta a H2 con scripts SQL
- [`GlobalExceptionHandler`](src/main/java/com/andbank/api/common/exception/GlobalExceptionHandler.java) — 404/409/400 ya cubiertos
- [`ClienteController`](src/main/java/com/andbank/api/cliente/ClienteController.java) — las rutas anidadas van en su propio controller
- SQL seed — datos de prueba ya cargados (6 cuentas)

## Verificación manual

Tras `mvn spring-boot:run`, ejecutar el script:

```powershell
.\test-api-accounts.ps1
```

Equivalente manual con curl:

```bash
# Datos seed existentes
curl http://localhost:8080/api/clients/1/accounts
curl http://localhost:8080/api/accounts/1

# Abrir cuenta
curl -X POST http://localhost:8080/api/clients/1/accounts \
  -H "Content-Type: application/json" \
  -d '{"tipo":"CAJA_AHORRO","moneda":"ARS"}'

# Errores esperados
curl http://localhost:8080/api/clients/999/accounts   # 404
curl http://localhost:8080/api/accounts/999            # 404
curl -X POST http://localhost:8080/api/clients/1/accounts \
  -H "Content-Type: application/json" -d '{}'         # 400
```

Compilar con `mvn compile` para validar que la entidad mapea correctamente contra la tabla existente.

## Orden de implementación

1. Enums + entidad + repository
2. DTOs + mapper
3. Service (interfaz + impl)
4. Controllers
5. Script `test-api-accounts.ps1`
6. Compilar y ejecutar el script de pruebas
