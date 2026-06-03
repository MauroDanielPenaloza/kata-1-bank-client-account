-- Datos de prueba. Se cargan al arrancar.

INSERT INTO clientes (nombre, apellido, email, documento, activo, fecha_alta) VALUES
('Maria',  'Gonzalez',  'maria.gonzalez@example.com',   '28456789', TRUE,  '2023-01-15'),
('Juan',   'Perez',     'juan.perez@example.com',       '30123456', TRUE,  '2023-03-22'),
('Lucia',  'Fernandez', 'lucia.fernandez@example.com',  '25987654', TRUE,  '2022-11-05'),
('Carlos', 'Rodriguez', 'carlos.rodriguez@example.com', '33456123', FALSE, '2024-02-10'),
('Sofia',  'Martinez',  'sofia.martinez@example.com',   '27345678', TRUE,  '2023-07-30');

-- Cliente 1 y 3 tienen varias cuentas. Cliente 4 (inactivo) no tiene ninguna -> caso borde lindo para el demo.
INSERT INTO cuentas (cliente_id, numero_cuenta, tipo, moneda, saldo, activa, fecha_apertura) VALUES
(1, '0001-00012345-01', 'CAJA_AHORRO',      'ARS', 152340.50, TRUE, '2023-01-20'),
(1, '0001-00012345-02', 'CAJA_AHORRO',      'USD',   1200.00, TRUE, '2023-02-01'),
(2, '0001-00067890-01', 'CUENTA_CORRIENTE', 'ARS', 890000.00, TRUE, '2023-03-25'),
(3, '0001-00045678-01', 'CAJA_AHORRO',      'ARS',  45000.75, TRUE, '2022-11-10'),
(3, '0001-00045678-02', 'CUENTA_CORRIENTE', 'USD',   5400.00, TRUE, '2022-12-01'),
(5, '0001-00099887-01', 'CAJA_AHORRO',      'ARS', 230000.00, TRUE, '2023-08-02');
