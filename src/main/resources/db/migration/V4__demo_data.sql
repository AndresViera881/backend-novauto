-- =====================================================================
-- NOVAUTO ERP — V4: Datos de PRUEBA / DEMO
-- =====================================================================
-- Migración SEPARADA del seed base (V3) para poder omitirla en producción.
-- Crea:
--   - Una segunda sucursal (para demostrar el aislamiento multisucursal)
--   - Un usuario por cada rol (GERENTE, ASESOR) en distintas sucursales
--   - Un ejemplo de RBAC híbrido (GRANT y DENY directos)
--   - Datos de ejemplo: clientes, vendedores, vehículos y un contrato
--
-- Contraseña de TODOS los usuarios demo: Novauto2025$
-- (el superusuario 'admin' del seed base usa: Admin123$)
-- =====================================================================

-- ---------------------------------------------------------------------
-- 1. SEGUNDA SUCURSAL
-- ---------------------------------------------------------------------
INSERT INTO sucursales (codigo, nombre, direccion, ciudad, estado)
VALUES ('SUR01', 'Sucursal Sur', 'Av. Atahualpa 45-12', 'Ambato', 'ACTIVA');

-- ---------------------------------------------------------------------
-- 2. USUARIOS DE PRUEBA (uno por rol)
-- ---------------------------------------------------------------------
-- Admin Operativo (Rol ADMIN: todo excepto usuarios/roles)
INSERT INTO usuarios (username, password_hash, email, nombre_completo, estado, sucursal_id, es_superusuario)
VALUES ('admin_op', '$2b$10$JBQQWvPK34Wgn/asgmd7jeh0CiweG4h/AohhCd01wC1KGKpxhNFFu', 'admin.op@novauto.com', 'Carlos Operaciones (Admin)',
        'ACTIVO', (SELECT id FROM sucursales WHERE codigo='MATRIZ'), FALSE);

-- Gerente de la MATRIZ
INSERT INTO usuarios (username, password_hash, email, nombre_completo, estado, sucursal_id, es_superusuario)
VALUES ('gerente', '$2b$10$JBQQWvPK34Wgn/asgmd7jeh0CiweG4h/AohhCd01wC1KGKpxhNFFu', 'gerente@novauto.com', 'Gabriela Erazo (Gerente)',
        'ACTIVO', (SELECT id FROM sucursales WHERE codigo='MATRIZ'), FALSE);

-- Asesor 1 en la MATRIZ
INSERT INTO usuarios (username, password_hash, email, nombre_completo, estado, sucursal_id, es_superusuario)
VALUES ('asesor1', '$2b$10$0BXrh8P8iaGQxa16GYj/qObexMKa760Vcisb7g/Hr4SrL3WsO6S.O', 'asesor1@novauto.com', 'Andrés Simba (Asesor Matriz)',
        'ACTIVO', (SELECT id FROM sucursales WHERE codigo='MATRIZ'), FALSE);

-- Asesor 2 en la SUCURSAL SUR (para probar aislamiento entre sucursales)
INSERT INTO usuarios (username, password_hash, email, nombre_completo, estado, sucursal_id, es_superusuario)
VALUES ('asesor2', '$2b$10$1z2SOvz93qLg5Jnl03B6y.ipumYdwPunI6oEV0PuPAjm/y06E7D.y', 'asesor2@novauto.com', 'Verónica Toapanta (Asesor Sur)',
        'ACTIVO', (SELECT id FROM sucursales WHERE codigo='SUR01'), FALSE);

-- ---------------------------------------------------------------------
-- 3. ASIGNACIÓN DE ROLES
-- ---------------------------------------------------------------------
INSERT INTO usuario_roles (usuario_id, rol_id)
SELECT u.id, r.id FROM usuarios u, roles r
WHERE (u.username, r.nombre) IN (
    ('admin_op', 'ADMIN'),
    ('gerente', 'GERENTE'),
    ('asesor1', 'ASESOR'),
    ('asesor2', 'ASESOR')
);

-- ---------------------------------------------------------------------
-- 4. RBAC HÍBRIDO EN ACCIÓN (ejemplos)
-- ---------------------------------------------------------------------
-- 4a. GRANT directo: 'asesor1' recibe CONTRATO_APPROVE (que su rol ASESOR
--     NO otorga). Podrá firmar contratos como un gerente.
INSERT INTO usuario_permisos_directos (usuario_id, permiso_id, tipo_concesion)
VALUES (
    (SELECT id FROM usuarios WHERE username='asesor1'),
    (SELECT id FROM permisos WHERE codigo_permiso='CONTRATO_APPROVE'),
    'GRANT'
);

-- 4b. DENY directo: a 'asesor2' se le revoca CONTRATO_CREATE (que su rol SÍ
--     otorga). No podrá crear contratos aunque sea asesor.
INSERT INTO usuario_permisos_directos (usuario_id, permiso_id, tipo_concesion)
VALUES (
    (SELECT id FROM usuarios WHERE username='asesor2'),
    (SELECT id FROM permisos WHERE codigo_permiso='CONTRATO_CREATE'),
    'DENY'
);

-- ---------------------------------------------------------------------
-- 5. VENDEDORES DEMO
-- ---------------------------------------------------------------------
INSERT INTO vendedores (identificacion, nombres, apellidos, email, telefono, usuario_id, sucursal_id, meta_mensual, estado)
VALUES
('1804567890', 'Andrés', 'Simba', 'asesor1@novauto.com', '0987654321',
 (SELECT id FROM usuarios WHERE username='asesor1'),
 (SELECT id FROM sucursales WHERE codigo='MATRIZ'), 50000.00, 'ACTIVO'),
('1805678901', 'Verónica', 'Toapanta', 'asesor2@novauto.com', '0998765432',
 (SELECT id FROM usuarios WHERE username='asesor2'),
 (SELECT id FROM sucursales WHERE codigo='SUR01'), 45000.00, 'ACTIVO');

-- ---------------------------------------------------------------------
-- 6. CLIENTES DEMO (repartidos por sucursal)
-- ---------------------------------------------------------------------
INSERT INTO clientes (identificacion, tipo_identificacion, nombres, apellidos, email, telefono, ciudad, sucursal_id)
VALUES
('1801112223', 'CEDULA', 'Carlos', 'Naranjo', 'carlos.n@mail.com', '0991112223', 'Ambato',
 (SELECT id FROM sucursales WHERE codigo='MATRIZ')),
('1802223334', 'CEDULA', 'María', 'Lascano', 'maria.l@mail.com', '0992223334', 'Ambato',
 (SELECT id FROM sucursales WHERE codigo='MATRIZ')),
('1803334445', 'CEDULA', 'Jorge', 'Villacís', 'jorge.v@mail.com', '0993334445', 'Ambato',
 (SELECT id FROM sucursales WHERE codigo='SUR01'));

-- ---------------------------------------------------------------------
-- 7. VEHÍCULOS DEMO (repartidos por sucursal)
-- ---------------------------------------------------------------------
INSERT INTO vehiculos (marca, modelo, anio, version, color, placa, vin, kilometraje, precio_compra, precio_venta, estado, sucursal_id)
VALUES
('Toyota', 'Corolla', 2021, 'GLI', 'Plata', 'TBA-1234', '9BRBL3HE0M0111111', 45000, 15000.00, 18500.00, 'DISPONIBLE',
 (SELECT id FROM sucursales WHERE codigo='MATRIZ')),
('Chevrolet', 'Sail', 2020, 'LS', 'Blanco', 'PCA-5678', '8LDSA76F0L0222222', 62000, 9500.00, 12000.00, 'DISPONIBLE',
 (SELECT id FROM sucursales WHERE codigo='MATRIZ')),
('Kia', 'Sportage', 2022, 'LX', 'Negro', 'TAC-9012', 'KNAPB81ABN0333333', 28000, 24000.00, 29900.00, 'RESERVADO',
 (SELECT id FROM sucursales WHERE codigo='MATRIZ')),
('Hyundai', 'Accent', 2019, 'GL', 'Rojo', 'PBX-3456', 'KMHCT41BAKU444444', 78000, 8000.00, 10500.00, 'DISPONIBLE',
 (SELECT id FROM sucursales WHERE codigo='SUR01'));

-- ---------------------------------------------------------------------
-- 8. UN CONTRATO DEMO (en la MATRIZ)
-- ---------------------------------------------------------------------
INSERT INTO contratos (numero, cliente_id, vehiculo_id, vendedor_id, monto_total, estado, sucursal_id, creado_por)
VALUES (
    'CT-1-00001',
    (SELECT id FROM clientes  WHERE identificacion='1801112223'),
    (SELECT id FROM vehiculos WHERE placa='TBA-1234'),
    (SELECT id FROM vendedores WHERE identificacion='1804567890'),
    18500.00, 'BORRADOR',
    (SELECT id FROM sucursales WHERE codigo='MATRIZ'),
    (SELECT id FROM usuarios WHERE username='asesor1')
);
