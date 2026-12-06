-- =====================================================================
-- LUMEN ESTUDIO FOTOGRÁFICO - Base de datos
-- Caso 1 - tablas cliente, sesion y tipo_sesion
-- Ejecuta el script completo (borra y recrea las tablas).
-- =====================================================================

DROP TABLE IF EXISTS sesion;
DROP TABLE IF EXISTS cliente;
DROP TABLE IF EXISTS tipo_sesion;

-- ---------------------------------------------------------------------
-- Catálogo de tipos de sesión: 1 Retrato, 2 Boda, 3 Evento corporativo
-- ---------------------------------------------------------------------
CREATE TABLE tipo_sesion (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    PRIMARY KEY (id_tipo),
    UNIQUE KEY uq_tipo_sesion_descripcion (descripcion)
);

-- ---------------------------------------------------------------------
-- Cliente: un cliente puede tener varias sesiones (máx. 4 por regla R2,
-- eso se valida en Java, no en la BD).
-- ---------------------------------------------------------------------
CREATE TABLE cliente (
    id              INT           NOT NULL AUTO_INCREMENT,
    rut             VARCHAR(12)   NOT NULL,
    nombre_completo VARCHAR(100)  NOT NULL,
    correo          VARCHAR(100)  NOT NULL,
    telefono        CHAR(9)       NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_cliente_rut (rut),
    UNIQUE KEY uq_cliente_correo (correo)
);

-- ---------------------------------------------------------------------
-- Sesión: UNA sola tabla para los 3 tipos (herencia por tabla).
-- Cada tipo usa sus propias columnas; las demás quedan en NULL.
--
--   Retrato          -> cantidad_personas, tipo_fondo
--   Boda             -> cantidad_invitados, cantidad_fotografos
--   Evento corp.     -> cantidad_asistentes, tipo_cobertura
--
-- El precio y las horas de retoque NO se guardan: se calculan en Java.
-- ---------------------------------------------------------------------
CREATE TABLE sesion (
    id                  INT           NOT NULL AUTO_INCREMENT,
    codigo              VARCHAR(8)    NOT NULL,   -- RET-0123 / BOD-0045 / COR-0007
    id_tipo             INT           NOT NULL,   -- FK tipo_sesion
    id_cliente          INT           NOT NULL,   -- FK cliente
    descripcion         VARCHAR(200)  NOT NULL,
    lugar               VARCHAR(100)  NOT NULL,
    fecha               DATE          NOT NULL,
    duracion_horas      INT           NOT NULL,   -- 1 a 12
    estado              VARCHAR(12)   NOT NULL DEFAULT 'AGENDADA',
    -- Retrato
    cantidad_personas   INT           NULL,       -- 1 a 10
    tipo_fondo          VARCHAR(10)   NULL,       -- ESTUDIO / EXTERIOR / URBANO
    -- Boda
    cantidad_invitados  INT           NULL,       -- 10 a 500
    cantidad_fotografos INT           NULL,       -- 1 a 3
    -- Evento corporativo
    cantidad_asistentes INT           NULL,       -- 10 a 1000
    tipo_cobertura      VARCHAR(15)   NULL,       -- CONFERENCIA / LANZAMIENTO / CELEBRACION
    PRIMARY KEY (id),
    UNIQUE KEY uq_sesion_codigo (codigo),
    CONSTRAINT fk_sesion_tipo    FOREIGN KEY (id_tipo)    REFERENCES tipo_sesion (id_tipo),
    CONSTRAINT fk_sesion_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id),
    CONSTRAINT ck_sesion_horas     CHECK (duracion_horas BETWEEN 1 AND 12),
    CONSTRAINT ck_sesion_estado    CHECK (estado IN ('AGENDADA', 'EN_EDICION', 'ENTREGADA')),
    CONSTRAINT ck_sesion_personas  CHECK (cantidad_personas   IS NULL OR cantidad_personas   BETWEEN 1 AND 10),
    CONSTRAINT ck_sesion_fondo     CHECK (tipo_fondo          IS NULL OR tipo_fondo          IN ('ESTUDIO', 'EXTERIOR', 'URBANO')),
    CONSTRAINT ck_sesion_invitados CHECK (cantidad_invitados  IS NULL OR cantidad_invitados  BETWEEN 10 AND 500),
    CONSTRAINT ck_sesion_fotos     CHECK (cantidad_fotografos IS NULL OR cantidad_fotografos BETWEEN 1 AND 3),
    CONSTRAINT ck_sesion_asisten   CHECK (cantidad_asistentes IS NULL OR cantidad_asistentes BETWEEN 10 AND 1000),
    CONSTRAINT ck_sesion_cobertura CHECK (tipo_cobertura      IS NULL OR tipo_cobertura      IN ('CONFERENCIA', 'LANZAMIENTO', 'CELEBRACION'))
);

-- Catálogo inicial
INSERT INTO tipo_sesion (id_tipo, descripcion) VALUES
    (1, 'Retrato'),
    (2, 'Boda'),
    (3, 'Evento corporativo');
