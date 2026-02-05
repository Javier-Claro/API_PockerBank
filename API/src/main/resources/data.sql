-- 1. USUARIOS (Manteniendo admin, reducido)
INSERT INTO usuarios (id, nombre_completo, contrasena, email, tipo_usuario, movil, dni, confirmado) VALUES
(1, 'Admin Principal', 'admin123', 'dmnbanck@gmail.com', 'ADMIN', '555666777', '11223344C', true),
(2, 'Maria Cliente', 'cliente123', 'cliente@test.com', 'CLIENTE', '666777888', '99887766B', true),
(3, 'Juan Corriente', 'juan123', 'juan@corriente.com', 'CLIENTE', '611222333', '44556677D', true),
(4, 'Carmen García', 'carmen2024', 'carmen.garcia@email.com', 'CLIENTE', '685123456', '87654321A', true),
(5, 'Roberto Fernández', 'password123', 'roberto.f@email.com', 'CLIENTE', '672345678', '76543210B', true)
ON CONFLICT (email) DO NOTHING;

-- 2. CUENTAS (Reducidas)
INSERT INTO cuentas (id, usuario_id, numero_cuenta, balance) VALUES
(1, 1, 'ES0011223344556677889901', 25000.00),
(2, 2, 'ES0011223344556677889902', 3450.75),
(3, 3, 'ES0011223344556677889903', 8500.50),
(4, 4, 'ES0011223344556677889904', 1200.00),
(5, 5, 'ES0011223344556677889905', 5675.30)
ON CONFLICT (numero_cuenta) DO NOTHING;

-- 3. TRANSACCIONES (tipo_movimiento: retiro o ingreso)
INSERT INTO transacciones (id, cuenta_id, tipo_movimiento, cantidad, fecha_operacion, hora_operacion) VALUES
(1, 2, 'ingreso', 500.00, CURRENT_DATE - INTERVAL '10 days', CURRENT_TIME),
(2, 3, 'ingreso', 500.00, CURRENT_DATE - INTERVAL '8 days', CURRENT_TIME),
(3, 3, 'ingreso', 1950.75, CURRENT_DATE - INTERVAL '5 days', CURRENT_TIME),
(4, 4, 'ingreso', 500.00, CURRENT_DATE - INTERVAL '15 days', CURRENT_TIME),
(5, 4, 'retiro', 200.00, CURRENT_DATE - INTERVAL '12 days', CURRENT_TIME),
(6, 5, 'ingreso', 500.00, CURRENT_DATE - INTERVAL '20 days', CURRENT_TIME),
(7, 5, 'ingreso', 2500.00, CURRENT_DATE - INTERVAL '7 days', CURRENT_TIME)
ON CONFLICT DO NOTHING;

-- 4. TRANSFERENCIAS (cada transferencia genera dos movimientos: uno retiro y otro ingreso)
-- Transferencia 1: De cuenta 3 (Juan) a cuenta 2 (Maria) por 500.00
INSERT INTO transferencias (id, cuenta_id, cantidad, concepto, tipo_movimiento, fecha_operacion, hora_operacion) VALUES
(1, 3, 500.00, 'Pago de deuda', 'retiro', CURRENT_DATE - INTERVAL '4 days', CURRENT_TIME),
(2, 2, 500.00, 'Pago de deuda', 'ingreso', CURRENT_DATE - INTERVAL '4 days', CURRENT_TIME),
-- Transferencia 2: De cuenta 2 (Maria) a cuenta 3 (Juan) por 250.00
(3, 2, 250.00, 'Reembolso', 'retiro', CURRENT_DATE - INTERVAL '3 days', CURRENT_TIME),
(4, 3, 250.00, 'Reembolso', 'ingreso', CURRENT_DATE - INTERVAL '3 days', CURRENT_TIME),
-- Transferencia 3: De cuenta 5 (Roberto) a cuenta 4 (Carmen) por 1000.00
(5, 5, 1000.00, 'Pago de servicios', 'retiro', CURRENT_DATE - INTERVAL '7 days', CURRENT_TIME),
(6, 4, 1000.00, 'Pago de servicios', 'ingreso', CURRENT_DATE - INTERVAL '7 days', CURRENT_TIME),
-- Transferencia 4: De cuenta 4 (Carmen) a cuenta 5 (Roberto) por 300.00
(7, 4, 300.00, 'Devolución de préstamo', 'retiro', CURRENT_DATE - INTERVAL '2 days', CURRENT_TIME),
(8, 5, 300.00, 'Devolución de préstamo', 'ingreso', CURRENT_DATE - INTERVAL '2 days', CURRENT_TIME)
ON CONFLICT DO NOTHING;

-- Reset sequences to continue from the last inserted ID
SELECT setval('usuarios_id_seq', (SELECT MAX(id) FROM usuarios) + 1, false);
SELECT setval('cuentas_id_seq', (SELECT MAX(id) FROM cuentas) + 1, false);
SELECT setval('transacciones_id_seq', (SELECT MAX(id) FROM transacciones) + 1, false);
SELECT setval('transferencias_id_seq', (SELECT MAX(id) FROM transferencias) + 1, false);