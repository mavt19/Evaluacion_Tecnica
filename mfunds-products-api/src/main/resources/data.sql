INSERT INTO products (code, name, description, price, category, reg_date, mod_date, state)
SELECT v.code, v.name, v.description, v.price, v.category, v.reg_date, v.mod_date, v.state
FROM (VALUES
    ('ACC0001', 'Cuenta de Ahorro Digital', 'Cuenta sin mantenimiento, apertura 100% digital.', 0.00, 'Cuenta', TIMESTAMP '2025-12-01 09:00:00', TIMESTAMP '2026-01-10 10:30:00', TRUE),
    ('CCP0002', 'Cuenta Corriente Premium', 'Cuenta corriente con beneficios y sobregiro.', 0.00, 'Cuenta', TIMESTAMP '2025-12-02 09:00:00', NULL, TRUE),
    ('CRE0003', 'Crédito Personal', 'Financiamiento rápido con cuotas fijas.', 10000.00, 'Crédito', TIMESTAMP '2025-12-03 09:00:00', TIMESTAMP '2026-01-05 14:15:00', TRUE),
    ('HIP0004', 'Crédito Hipotecario', 'Compra tu vivienda con tasas competitivas.', 150000.00, 'Crédito', TIMESTAMP '2025-12-04 09:00:00', NULL, TRUE),
    ('VEH0005', 'Crédito Vehicular', 'Financia tu auto nuevo o usado.', 25000.00, 'Crédito', TIMESTAMP '2025-12-05 09:00:00', NULL, TRUE),
    ('TCC0006', 'Tarjeta de Crédito Clásica', 'Tarifa preferencial y cuotas sin interés.', 0.00, 'Tarjeta', TIMESTAMP '2025-12-06 09:00:00', NULL, TRUE),
    ('TCO0007', 'Tarjeta de Crédito Oro', 'Programa de recompensas y seguros incluidos.', 0.00, 'Tarjeta', TIMESTAMP '2025-12-07 09:00:00', NULL, TRUE),
    ('TCP0008', 'Tarjeta de Crédito Platinum', 'Beneficios premium y sala VIP.', 0.00, 'Tarjeta', TIMESTAMP '2025-12-08 09:00:00', NULL, TRUE),
    ('ACS0009', 'Cuenta Sueldo', 'Afiliación de planilla con beneficios exclusivos.', 0.00, 'Cuenta', TIMESTAMP '2025-12-09 09:00:00', NULL, TRUE),
    ('CEM0010', 'Crédito Empresarial', 'Línea para capital de trabajo y expansión.', 50000.00, 'Crédito', TIMESTAMP '2025-12-10 09:00:00', TIMESTAMP '2026-01-15 11:00:00', TRUE)
) AS v (code, name, description, price, category, reg_date, mod_date, state)
WHERE NOT EXISTS (SELECT 1 FROM products)
ORDER BY v.reg_date;

