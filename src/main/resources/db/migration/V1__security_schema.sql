-- =====================================================================
-- NOVAUTO ERP — V1: Esquema de Seguridad (RBAC Híbrido + Multisucursal)
-- Motor: PostgreSQL 16+
-- =====================================================================
-- El permiso EFECTIVO = (permisos de roles) + (GRANT directos) - (DENY directos)
-- El DENY directo SIEMPRE gana. El filtrado multisucursal se hace en la capa
-- de aplicación (BranchContext); aquí solo garantizamos columnas/FKs/índices.
-- =====================================================================
CREATE EXTENSION IF NOT EXISTS citext;

-- 1. SUCURSALES
CREATE TABLE sucursales (
    id             BIGSERIAL     PRIMARY KEY,
    codigo         VARCHAR(20)   NOT NULL,
    nombre         VARCHAR(120)  NOT NULL,
    direccion      VARCHAR(255),
    ciudad         VARCHAR(80),
    telefono       VARCHAR(30),
    estado         VARCHAR(20)   NOT NULL DEFAULT 'ACTIVA' CHECK (estado IN ('ACTIVA','INACTIVA')),
    creado_en      TIMESTAMPTZ   NOT NULL DEFAULT now(),
    actualizado_en TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT uq_sucursales_codigo UNIQUE (codigo)
);

-- 2. USUARIOS
CREATE TABLE usuarios (
    id              BIGSERIAL    PRIMARY KEY,
    username        CITEXT       NOT NULL,
    password_hash   VARCHAR(255) NOT NULL,
    email           CITEXT       NOT NULL,
    nombre_completo VARCHAR(150) NOT NULL,
    estado          VARCHAR(20)  NOT NULL DEFAULT 'ACTIVO' CHECK (estado IN ('ACTIVO','INACTIVO','BLOQUEADO')),
    sucursal_id     BIGINT       REFERENCES sucursales(id),
    es_superusuario BOOLEAN      NOT NULL DEFAULT FALSE,
    creado_en       TIMESTAMPTZ  NOT NULL DEFAULT now(),
    actualizado_en  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_usuarios_username UNIQUE (username),
    CONSTRAINT uq_usuarios_email    UNIQUE (email)
);
CREATE INDEX idx_usuarios_sucursal ON usuarios(sucursal_id);

-- 3. ROLES
CREATE TABLE roles (
    id          BIGSERIAL    PRIMARY KEY,
    nombre      VARCHAR(60)  NOT NULL,
    descripcion VARCHAR(255),
    creado_en   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_roles_nombre UNIQUE (nombre)
);

-- 4. PERMISOS
CREATE TABLE permisos (
    id             BIGSERIAL    PRIMARY KEY,
    codigo_permiso VARCHAR(80)  NOT NULL,
    nombre         VARCHAR(120) NOT NULL,
    modulo         VARCHAR(60)  NOT NULL,
    descripcion    VARCHAR(255),
    CONSTRAINT uq_permisos_codigo UNIQUE (codigo_permiso)
);
CREATE INDEX idx_permisos_modulo ON permisos(modulo);

-- 5. UNIÓN RBAC CLÁSICO
CREATE TABLE usuario_roles (
    usuario_id BIGINT NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
    rol_id     BIGINT NOT NULL REFERENCES roles(id)    ON DELETE CASCADE,
    PRIMARY KEY (usuario_id, rol_id)
);
CREATE TABLE rol_permisos (
    rol_id     BIGINT NOT NULL REFERENCES roles(id)    ON DELETE CASCADE,
    permiso_id BIGINT NOT NULL REFERENCES permisos(id) ON DELETE CASCADE,
    PRIMARY KEY (rol_id, permiso_id)
);
CREATE INDEX idx_rol_permisos_permiso ON rol_permisos(permiso_id);

-- 6. PERMISOS DIRECTOS (HÍBRIDO)
CREATE TABLE usuario_permisos_directos (
    usuario_id     BIGINT      NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
    permiso_id     BIGINT      NOT NULL REFERENCES permisos(id) ON DELETE CASCADE,
    tipo_concesion VARCHAR(5)  NOT NULL CHECK (tipo_concesion IN ('GRANT','DENY')),
    asignado_por   BIGINT      REFERENCES usuarios(id),
    asignado_en    TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (usuario_id, permiso_id)
);

-- 7. VISTA DE PERMISOS EFECTIVOS: (roles + GRANT) - DENY
CREATE OR REPLACE VIEW v_usuario_permisos_efectivos AS
WITH permisos_por_rol AS (
    SELECT ur.usuario_id, rp.permiso_id
    FROM usuario_roles ur JOIN rol_permisos rp ON rp.rol_id = ur.rol_id
),
grants_directos AS (
    SELECT usuario_id, permiso_id FROM usuario_permisos_directos WHERE tipo_concesion = 'GRANT'
),
denies_directos AS (
    SELECT usuario_id, permiso_id FROM usuario_permisos_directos WHERE tipo_concesion = 'DENY'
),
base AS (
    SELECT usuario_id, permiso_id FROM permisos_por_rol
    UNION
    SELECT usuario_id, permiso_id FROM grants_directos
)
SELECT b.usuario_id, p.id AS permiso_id, p.codigo_permiso
FROM base b JOIN permisos p ON p.id = b.permiso_id
WHERE NOT EXISTS (
    SELECT 1 FROM denies_directos d
    WHERE d.usuario_id = b.usuario_id AND d.permiso_id = b.permiso_id
);
