
**Objetivo:** exponer por la API las cuentas (la tabla `cuentas` ya existe con datos), respetando
las convenciones de `Cliente`. Endpoints objetivo, por ejemplo:

- `GET /api/clientes/{clienteId}/cuentas` — listar cuentas de un cliente
- `GET /api/cuentas/{id}` — obtener una cuenta
- `POST /api/clientes/{clienteId}/cuentas` — abrir una cuenta

### Tabla `cuentas` (referencia)

| Columna          | Tipo          | Notas                                   |
|------------------|---------------|-----------------------------------------|
| `id`             | BIGINT PK     | autoincremental                         |
| `cliente_id`     | BIGINT FK     | → `clientes.id`                         |
| `numero_cuenta`  | VARCHAR(30)   | único                                   |
| `tipo`           | VARCHAR(20)   | `CAJA_AHORRO` \| `CUENTA_CORRIENTE`     |
| `moneda`         | VARCHAR(3)    | `ARS` \| `USD`                          |
| `saldo`          | DECIMAL(15,2) |                                         |
| `activa`         | BOOLEAN       |                                         |
| `fecha_apertura` | DATE          |                                         |
