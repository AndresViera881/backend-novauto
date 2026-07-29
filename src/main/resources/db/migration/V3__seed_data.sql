-- =====================================================================
-- NOVAUTO ERP — V3: Datos Semilla (permisos, roles, superusuario)
-- Password del superusuario 'admin': 'Admin123$' (BCrypt). CAMBIAR en prod.
-- =====================================================================
INSERT INTO permisos (codigo_permiso, nombre, modulo, descripcion) VALUES
('SUCURSAL_VIEW','Ver sucursales','SUCURSALES','Listar y consultar sucursales'),
('SUCURSAL_CREATE','Crear sucursal','SUCURSALES','Registrar nuevas sucursales'),
('SUCURSAL_UPDATE','Editar sucursal','SUCURSALES','Modificar datos de sucursal'),
('USUARIO_VIEW','Ver usuarios','SEGURIDAD','Listar y consultar usuarios'),
('USUARIO_CREATE','Crear usuario','SEGURIDAD','Registrar nuevos usuarios'),
('USUARIO_UPDATE','Editar usuario','SEGURIDAD','Modificar usuarios'),
('USUARIO_PERMISOS','Gestionar permisos','SEGURIDAD','Asignar roles y permisos directos'),
('CLIENTE_VIEW','Ver clientes','CLIENTES','Listar y consultar clientes'),
('CLIENTE_CREATE','Crear cliente','CLIENTES','Registrar nuevos clientes'),
('CLIENTE_UPDATE','Editar cliente','CLIENTES','Modificar clientes'),
('CLIENTE_DELETE','Eliminar cliente','CLIENTES','Eliminar clientes'),
('VENDEDOR_VIEW','Ver vendedores','VENDEDORES','Listar y consultar vendedores'),
('VENDEDOR_CREATE','Crear vendedor','VENDEDORES','Registrar vendedores'),
('VENDEDOR_UPDATE','Editar vendedor','VENDEDORES','Modificar vendedores'),
('VEHICULO_VIEW','Ver vehículos','VEHICULOS','Listar y consultar vehículos'),
('VEHICULO_CREATE','Crear vehículo','VEHICULOS','Registrar vehículos'),
('VEHICULO_UPDATE','Editar vehículo','VEHICULOS','Modificar vehículos'),
('VEHICULO_DELETE','Eliminar vehículo','VEHICULOS','Eliminar vehículos'),
('CONTRATO_VIEW','Ver contratos','CONTRATOS','Listar y consultar contratos'),
('CONTRATO_CREATE','Crear contrato','CONTRATOS','Registrar contratos'),
('CONTRATO_UPDATE','Editar contrato','CONTRATOS','Modificar contratos'),
('CONTRATO_APPROVE','Aprobar/Firmar contrato','CONTRATOS','Cambiar contrato a FIRMADO'),
('CONTRATO_DELETE','Eliminar contrato','CONTRATOS','Anular/eliminar contratos'),
('REPORTE_FINANCIERO_VIEW','Ver reportes financieros','REPORTES','Acceso a reportes financieros');

INSERT INTO roles (nombre, descripcion) VALUES
('SUPER_ADMIN','Super Administrador con acceso total e irrestricto al sistema y configuraciones'),
('ADMIN','Administrador con acceso a todo excepto configuraciones de seguridad/usuarios/roles'),
('GERENTE','Gerente de sucursal con permisos de aprobación y reportes'),
('ASESOR','Asesor comercial con acceso al módulo de clientes, vehículos y contratos');

-- SUPER_ADMIN: todos los permisos del sistema
INSERT INTO rol_permisos (rol_id, permiso_id)
SELECT (SELECT id FROM roles WHERE nombre='SUPER_ADMIN'), p.id FROM permisos p;

-- ADMIN: todo EXCEPTO la administración de usuarios/roles/seguridad
INSERT INTO rol_permisos (rol_id, permiso_id)
SELECT (SELECT id FROM roles WHERE nombre='ADMIN'), p.id FROM permisos p
WHERE p.modulo != 'SEGURIDAD';

-- GERENTE: gestión operativa de sucursal, aprobación de contratos y reportes
INSERT INTO rol_permisos (rol_id, permiso_id)
SELECT (SELECT id FROM roles WHERE nombre='GERENTE'), p.id FROM permisos p
WHERE p.codigo_permiso IN ('SUCURSAL_VIEW','CLIENTE_VIEW','CLIENTE_CREATE','CLIENTE_UPDATE',
'VENDEDOR_VIEW','VENDEDOR_CREATE','VENDEDOR_UPDATE','VEHICULO_VIEW','VEHICULO_CREATE','VEHICULO_UPDATE',
'CONTRATO_VIEW','CONTRATO_CREATE','CONTRATO_UPDATE','CONTRATO_APPROVE','REPORTE_FINANCIERO_VIEW');

-- ASESOR: modulo comercial (clientes, consulta de vehículos y contratos)
INSERT INTO rol_permisos (rol_id, permiso_id)
SELECT (SELECT id FROM roles WHERE nombre='ASESOR'), p.id FROM permisos p
WHERE p.codigo_permiso IN ('CLIENTE_VIEW','CLIENTE_CREATE','CLIENTE_UPDATE','VENDEDOR_VIEW','VEHICULO_VIEW','CONTRATO_VIEW','CONTRATO_CREATE');

INSERT INTO sucursales (codigo, nombre, direccion, ciudad, estado)
VALUES ('MATRIZ','Casa Matriz','Av. Principal','Ambato','ACTIVA');

INSERT INTO usuarios (username, password_hash, email, nombre_completo, estado, es_superusuario)
VALUES ('admin','$2b$10$u2jydW8C7ruu8lCNxEF8Y.bAlbpOTlHEz/E48SI4o7xdbG.YD1Ea2',
        'admin@novauto.com','Administrador General','ACTIVO',TRUE);

INSERT INTO usuario_roles (usuario_id, rol_id)
VALUES ((SELECT id FROM usuarios WHERE username='admin'), (SELECT id FROM roles WHERE nombre='SUPER_ADMIN'));
