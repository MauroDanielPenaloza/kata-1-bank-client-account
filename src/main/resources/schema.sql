-- Esquema de la base. Se ejecuta al arrancar (ddl-auto=none).
-- NOTA: la tabla "cuentas" ya existe y se carga con datos, pero NO hay
-- codigo Java que la exponga todavia. Exponerla es el ejercicio en vivo.

DROP TABLE IF EXISTS cuentas;
DROP TABLE IF EXISTS clientes;

CREATE TABLE clientes (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(80)  NOT NULL,
    apellido    VARCHAR(80)  NOT NULL,
    email       VARCHAR(150) NOT NULL UNIQUE,
    documento   VARCHAR(20)  NOT NULL UNIQUE,
    activo      BOOLEAN      NOT NULL DEFAULT TRUE,
    fecha_alta  DATE         NOT NULL
);

CREATE TABLE cuentas (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    cliente_id      BIGINT        NOT NULL,
    numero_cuenta   VARCHAR(30)   NOT NULL UNIQUE,
    tipo            VARCHAR(20)   NOT NULL,   -- CAJA_AHORRO | CUENTA_CORRIENTE
    moneda          VARCHAR(3)    NOT NULL,   -- ARS | USD
    saldo           DECIMAL(15,2) NOT NULL DEFAULT 0,
    activa          BOOLEAN       NOT NULL DEFAULT TRUE,
    fecha_apertura  DATE          NOT NULL,
    CONSTRAINT fk_cuentas_cliente FOREIGN KEY (cliente_id) REFERENCES clientes (id)
);
