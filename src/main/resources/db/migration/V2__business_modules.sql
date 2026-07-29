-- =====================================================================
-- NOVAUTO ERP — V2: Módulos de Negocio Fase 1
-- Depende de V1 (sucursales, usuarios). Toda entidad transaccional lleva
-- sucursal_id; el filtrado lo aplica la capa de aplicación (BranchContext).
-- =====================================================================

-- 0. ARCHIVOS (Cloudinary) — relación polimórfica suave
CREATE TABLE archivos (
    id           BIGSERIAL    PRIMARY KEY,
    public_id    VARCHAR(255) NOT NULL,
    secure_url   VARCHAR(500) NOT NULL,
    formato      VARCHAR(20),
    tipo_recurso VARCHAR(20)  NOT NULL DEFAULT 'image' CHECK (tipo_recurso IN ('image','raw','video')),
    bytes        BIGINT,
    entidad_tipo VARCHAR(40)  NOT NULL,
    entidad_id   BIGINT       NOT NULL,
    categoria    VARCHAR(40),
    sucursal_id  BIGINT       REFERENCES sucursales(id),
    subido_por   BIGINT       REFERENCES usuarios(id),
    creado_en    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_archivos_public_id UNIQUE (public_id)
);
CREATE INDEX idx_archivos_entidad ON archivos(entidad_tipo, entidad_id);

-- 1. CLIENTES
CREATE TABLE clientes (
    id                  BIGSERIAL   PRIMARY KEY,
    identificacion      VARCHAR(13) NOT NULL,
    tipo_identificacion VARCHAR(10) NOT NULL DEFAULT 'CEDULA' CHECK (tipo_identificacion IN ('CEDULA','RUC','PASAPORTE')),
    nombres             VARCHAR(120) NOT NULL,
    apellidos           VARCHAR(120),
    email               CITEXT,
    telefono            VARCHAR(30),
    direccion           VARCHAR(255),
    ciudad              VARCHAR(80),
    referencias         TEXT,
    sucursal_id         BIGINT      NOT NULL REFERENCES sucursales(id),
    creado_en           TIMESTAMPTZ NOT NULL DEFAULT now(),
    actualizado_en      TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_clientes_ident_sucursal UNIQUE (identificacion, sucursal_id)
);
CREATE INDEX idx_clientes_sucursal ON clientes(sucursal_id);
CREATE INDEX idx_clientes_ident    ON clientes(identificacion);

-- 2. VENDEDORES
CREATE TABLE vendedores (
    id             BIGSERIAL     PRIMARY KEY,
    identificacion VARCHAR(13)   NOT NULL,
    nombres        VARCHAR(120)  NOT NULL,
    apellidos      VARCHAR(120),
    email          CITEXT,
    telefono       VARCHAR(30),
    usuario_id     BIGINT        REFERENCES usuarios(id),
    sucursal_id    BIGINT        NOT NULL REFERENCES sucursales(id),
    meta_mensual   NUMERIC(12,2) DEFAULT 0,
    estado         VARCHAR(20)   NOT NULL DEFAULT 'ACTIVO' CHECK (estado IN ('ACTIVO','INACTIVO')),
    creado_en      TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT uq_vendedores_ident UNIQUE (identificacion)
);
CREATE INDEX idx_vendedores_sucursal ON vendedores(sucursal_id);

-- 2.1 PROSPECTOS / LEADS
CREATE TABLE prospectos (
    id             BIGSERIAL    PRIMARY KEY,
    nombre         VARCHAR(150) NOT NULL,
    telefono       VARCHAR(30),
    email          CITEXT,
    origen         VARCHAR(40),
    estado         VARCHAR(20)  NOT NULL DEFAULT 'NUEVO' CHECK (estado IN ('NUEVO','CONTACTADO','CALIFICADO','GANADO','PERDIDO')),
    vendedor_id    BIGINT       REFERENCES vendedores(id),
    sucursal_id    BIGINT       NOT NULL REFERENCES sucursales(id),
    cliente_id     BIGINT       REFERENCES clientes(id),
    creado_en      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    actualizado_en TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_prospectos_vendedor ON prospectos(vendedor_id);
CREATE INDEX idx_prospectos_sucursal ON prospectos(sucursal_id);

-- 3. VEHÍCULOS
CREATE TABLE vehiculos (
    id             BIGSERIAL     PRIMARY KEY,
    marca          VARCHAR(60)   NOT NULL,
    modelo         VARCHAR(80)   NOT NULL,
    anio           INT           NOT NULL CHECK (anio BETWEEN 1950 AND 2100),
    version        VARCHAR(80),
    color          VARCHAR(40),
    placa          VARCHAR(15),
    vin            VARCHAR(30),
    kilometraje    INT           CHECK (kilometraje >= 0),
    precio_compra  NUMERIC(12,2) NOT NULL CHECK (precio_compra >= 0),
    precio_venta   NUMERIC(12,2) NOT NULL CHECK (precio_venta >= 0),
    estado         VARCHAR(20)   NOT NULL DEFAULT 'DISPONIBLE' CHECK (estado IN ('DISPONIBLE','RESERVADO','VENDIDO')),
    sucursal_id    BIGINT        NOT NULL REFERENCES sucursales(id),
    creado_en      TIMESTAMPTZ   NOT NULL DEFAULT now(),
    actualizado_en TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT uq_vehiculos_vin UNIQUE (vin)
);
CREATE INDEX idx_vehiculos_sucursal ON vehiculos(sucursal_id);
CREATE INDEX idx_vehiculos_estado   ON vehiculos(estado);
CREATE INDEX idx_vehiculos_disponibles ON vehiculos(sucursal_id) WHERE estado = 'DISPONIBLE';

-- 3.1 GALERÍA DE FOTOS
CREATE TABLE vehiculo_fotos (
    id           BIGSERIAL PRIMARY KEY,
    vehiculo_id  BIGINT    NOT NULL REFERENCES vehiculos(id) ON DELETE CASCADE,
    archivo_id   BIGINT    NOT NULL REFERENCES archivos(id)  ON DELETE CASCADE,
    orden        INT       NOT NULL DEFAULT 0,
    es_principal BOOLEAN   NOT NULL DEFAULT FALSE,
    CONSTRAINT uq_vehiculo_foto_archivo UNIQUE (vehiculo_id, archivo_id)
);
CREATE INDEX idx_vehiculo_fotos_vehiculo ON vehiculo_fotos(vehiculo_id);
CREATE UNIQUE INDEX uq_vehiculo_foto_principal ON vehiculo_fotos(vehiculo_id) WHERE es_principal = TRUE;

-- 4. CONTRATOS
CREATE TABLE contratos (
    id             BIGSERIAL     PRIMARY KEY,
    numero         VARCHAR(30)   NOT NULL,
    cliente_id     BIGINT        NOT NULL REFERENCES clientes(id),
    vehiculo_id    BIGINT        NOT NULL REFERENCES vehiculos(id),
    vendedor_id    BIGINT        REFERENCES vendedores(id),
    monto_total    NUMERIC(12,2) NOT NULL CHECK (monto_total >= 0),
    estado         VARCHAR(20)   NOT NULL DEFAULT 'BORRADOR' CHECK (estado IN ('BORRADOR','FIRMADO','ANULADO','LIQUIDADO')),
    fecha_contrato DATE          NOT NULL DEFAULT CURRENT_DATE,
    observaciones  TEXT,
    sucursal_id    BIGINT        NOT NULL REFERENCES sucursales(id),
    creado_por     BIGINT        REFERENCES usuarios(id),
    creado_en      TIMESTAMPTZ   NOT NULL DEFAULT now(),
    actualizado_en TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT uq_contratos_numero_sucursal UNIQUE (numero, sucursal_id)
);
CREATE INDEX idx_contratos_sucursal ON contratos(sucursal_id);
CREATE INDEX idx_contratos_cliente  ON contratos(cliente_id);
CREATE INDEX idx_contratos_estado   ON contratos(estado);
