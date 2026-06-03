# Guía de prompts — Tarea 1 (API de Cuentas)

Documento de referencia para repetir el flujo de trabajo usado en Cursor durante la capacitación: **investigar → planificar → refinar → implementar**.

La tarea original está en [Tarea1.md](Tarea1.md). El plan generado quedó en [implementar_api_cuentas_1a86ebc8.plan.md](implementar_api_cuentas_1a86ebc8.plan.md).

---

## Metodología en 4 fases

```mermaid
flowchart LR
    A[Ask - Investigar] --> B[Plan - Diseñar]
    B --> C[Plan - Refinar]
    C --> D[Agent - Implementar]
```

| Fase | Modo en Cursor | Objetivo | Resultado esperado |
|------|----------------|----------|-------------------|
| 1 | **Ask** | Entender el código existente y cómo encaja la tarea | Investigación escrita, sin cambios en el repo |
| 2 | **Plan** | Definir arquitectura, archivos y pasos concretos | Archivo `.plan.md` con todos accionables |
| 3 | **Plan** (iteración) | Ajustar decisiones antes de codear | Plan actualizado (paths, tests, etc.) |
| 4 | **Agent** | Ejecutar el plan tal cual | Código + script de pruebas + verificación |

**Regla clave:** no implementar hasta tener un plan revisado. Las iteraciones sobre el plan son baratas; rehacer código no.

---

## Fase 1 — Ask: investigación

### Prompt usado

```
Eres un desarrollador senior java.
Necesito que realices una investigacion sobre como implmentar este endpoint.

@Tarea1.md
```

### Por qué funciona

- Define **rol** (desarrollador senior Java) → el agente prioriza convenciones Spring Boot y patrones del proyecto.
- Adjunta **contexto concreto** (`@Tarea1.md`) → no hay que re-explicar la tarea.
- Pide **investigación**, no código → en modo Ask el agente explora `Cliente`, `ApiResponse`, `GlobalExceptionHandler`, etc. sin tocar archivos.

### Qué pedir en esta fase

- Convenciones del módulo `Cliente` a replicar.
- Estructura de paquetes y capas (controller → service → repository → mapper → DTOs).
- Mapeo entidad ↔ tabla `cuentas`.
- Decisiones abiertas (body del POST, generación de `numero_cuenta`, rutas anidadas vs. controller único).
- Casos de error (404, 400, 409) y quién los maneja.

### Tip

Mencionar `@README.md` o `@ClienteController.java` si querés que compare explícitamente con el código ya implementado.

---

## Fase 2 — Plan: diseño antes de codear

### Prompt usado

```
Ahora realiza el plan para implementar esta tarea @Tarea1.md
```

### Por qué funciona

- Es corto porque la **investigación previa** ya está en el hilo de chat.
- Cursor genera un plan con todos, orden de implementación y archivos a crear.

### Qué debe incluir un buen plan

1. Endpoints y rutas HTTP.
2. Lista de archivos nuevos (entidad, enums, DTOs, mapper, service, controllers).
3. Reglas de negocio por operación.
4. Qué **no** tocar (`schema.sql`, `GlobalExceptionHandler`, etc.).
5. Cómo verificar (curl, script, `mvn compile`).
6. Orden de implementación.

### Tip

Revisá el plan antes de pasar a Agent. Si algo no cierra, iterá en Plan (fase 3).

---

## Fase 3 — Plan: refinamientos

En esta sesión hubo **dos iteraciones** sobre el plan antes de implementar.

### Iteración A — Paths en inglés

**Prompt:**

```
@implementar_api_cuentas_1a86ebc8.plan.md (95) cambia el path al ingles
```

**Efecto:** las URLs pasaron de español a inglés:

| Antes | Después |
|-------|---------|
| `/api/clientes/{clienteId}/cuentas` | `/api/clients/{clientId}/accounts` |
| `/api/cuentas/{id}` | `/api/accounts/{id}` |

**Tip:** podés citar una línea concreta del plan (`@archivo (N)`) para cambios puntuales.

### Iteración B — Script de pruebas

**Prompt:**

```
Agrega al plan un script de pruebas similar a este @test-api-clientes.ps1
```

**Efecto:** se añadió al plan la creación de `test-api-accounts.ps1` con 6 casos (200, 201, 404, 400) y un nuevo todo en el plan.

**Tip:** adjuntar un archivo existente como referencia (`@test-api-clientes.ps1`) hace que el agente copie estructura y estilo, no solo la idea.

---

## Fase 4 — Agent: implementación

### Prompt usado

```
Plan: API de Cuentas (Tarea1)

Implement the plan as specified, it is attached for your reference.
Do NOT edit the plan file itself.

To-do's from the plan have already been created. Do not create them again.
Mark them as in_progress as you work, starting with the first one.
Don't stop until you have completed all the to-dos.
```

### Por qué funciona

- Referencia el **plan adjunto** como fuente de verdad.
- **Prohíbe editar el plan** → el agente solo codea.
- Pide seguimiento de **todos** → trabajo ordenado y verificable.
- **“Don't stop until completed”** → compila y prueba al final.

### Orden de ejecución (según el plan)

1. Enums + entidad + repository  
2. DTOs + mapper  
3. Service (interfaz + impl)  
4. Controllers  
5. Script `test-api-accounts.ps1`  
6. `mvn compile` + ejecutar script  

### Tip

Dejá la API corriendo (`mvn spring-boot:run`) antes del script, o pedile al agente que la levante y pruebe.

---

## Prompts listos para copiar

### Bloque completo (sesión desde cero)

```
1) [Ask]
Eres un desarrollador senior java.
Necesito que realices una investigacion sobre como implementar este endpoint.
@Tarea1.md

2) [Plan]
Ahora realiza el plan para implementar esta tarea @Tarea1.md

3) [Plan - opcional]
Agrega al plan un script de pruebas similar a este @test-api-clientes.ps1

4) [Plan - opcional]
Cambia los paths del plan al ingles: /api/clients/{clientId}/accounts y /api/accounts/{id}

5) [Agent]
Implement the plan as specified, it is attached for your reference.
Do NOT edit the plan file itself.
To-do's from the plan have already been created. Do not create them again.
Mark them as in_progress as you work, starting with the first one.
Don't stop until you have completed all the to-dos.
```

### Variantes útiles

**Solo investigación (sin tocar código):**

```
En modo Ask: analizá @Tarea1.md y el módulo Cliente. ¿Qué archivos habría que crear y qué convenciones copiar?
```

**Plan con restricción explícita:**

```
Realizá el plan para @Tarea1.md. No modifiques schema.sql ni GlobalExceptionHandler.
```

**Implementación parcial:**

```
Implementá solo la capa de datos del plan adjunto (enums, entidad, repository).
```

**Verificación:**

```
Con la API en marcha, ejecutá @test-api-accounts.ps1 y corregí lo que falle.
```

---

## Resultado de esta sesión

### Endpoints implementados

- `GET /api/clients/{clientId}/accounts`
- `GET /api/accounts/{id}`
- `POST /api/clients/{clientId}/accounts`

### Archivos creados

```
src/main/java/com/andbank/api/cuenta/
├── TipoCuenta.java, Moneda.java
├── Cuenta.java, CuentaRepository.java
├── CuentaService.java, CuentaServiceImpl.java
├── CuentaMapper.java
├── CuentaController.java, ClienteCuentaController.java
└── dto/CuentaRequest.java, CuentaResponse.java

test-api-accounts.ps1   (raíz del proyecto)
```

### Verificación

```powershell
mvn spring-boot:run
# En otra terminal:
.\test-api-accounts.ps1
```

---

## Buenas prácticas aprendidas

1. **Un módulo de referencia** (`Cliente`) vale más que un prompt largo: “respetá las convenciones de Cliente”.
2. **Ask antes de Agent** evita código desalineado con el proyecto.
3. **Plan explícito** permite iterar paths, tests y reglas de negocio sin reescribir Java.
4. **@archivo** en el prompt acota el contexto y reduce alucinaciones.
5. **Script de pruebas** como el de clientes da criterio de “terminado” repetible.
6. **Todos en el plan** + “mark in_progress” mantiene trazabilidad en sesiones largas.

---

## Checklist rápido

- [ ] Leí `Tarea1.md` y el README del seed.
- [ ] Ask: investigué convenciones de `Cliente`.
- [ ] Plan: revisé archivos, endpoints y orden.
- [ ] Plan: ajusté paths / tests si hace falta.
- [ ] Agent: implementé sin editar el plan.
- [ ] `mvn compile` OK.
- [ ] `test-api-accounts.ps1` OK con API en marcha.

---

*Guía generada a partir del flujo de la sesión de capacitación IA — Módulos 1 y 2 (Cursor Ask / Plan / Agent).*
