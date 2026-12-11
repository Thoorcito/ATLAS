-- Atlas - esquema inicial (EFT). Compatible con MySQL 8.4 y con H2 en modo MySQL (pruebas).
-- El esquema lo administra Flyway: cada cambio futuro va en un archivo V2__..., V3__..., etc.

CREATE TABLE usuarios (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    nombre_usuario  VARCHAR(50)  NOT NULL,
    nombre_completo VARCHAR(100) NOT NULL,
    hash_contrasena VARCHAR(100) NOT NULL,
    rol             VARCHAR(20)  NOT NULL,
    activo          BOOLEAN      NOT NULL,
    creado_en       TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_usuarios_nombre UNIQUE (nombre_usuario)
);

CREATE TABLE clientes (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    rut         VARCHAR(12)  NOT NULL,
    nombre      VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255),
    direccion   VARCHAR(150) NOT NULL,
    email       VARCHAR(120) NOT NULL,
    telefono    VARCHAR(13)  NOT NULL,
    activo      BOOLEAN      NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_clientes_rut UNIQUE (rut)
);

CREATE INDEX ix_clientes_nombre ON clientes (nombre);

CREATE TABLE contratos (
    id            BIGINT         NOT NULL AUTO_INCREMENT,
    cliente_id    BIGINT         NOT NULL,
    titulo        VARCHAR(120)   NOT NULL,
    descripcion   VARCHAR(500),
    fecha_inicio  DATE           NOT NULL,
    fecha_termino DATE           NOT NULL,
    monto         DECIMAL(14, 2) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_contratos_cliente FOREIGN KEY (cliente_id) REFERENCES clientes (id)
);

CREATE INDEX ix_contratos_cliente ON contratos (cliente_id);

-- Auditoría (RF-6): sin datos personales de los clientes (Ley 19.628 / Ley 21.719).
CREATE TABLE auditoria (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    fecha      TIMESTAMP(6) NOT NULL,
    usuario    VARCHAR(50)  NOT NULL,
    accion     VARCHAR(30)  NOT NULL,
    recurso    VARCHAR(30),
    recurso_id BIGINT,
    PRIMARY KEY (id)
);

CREATE INDEX ix_auditoria_fecha ON auditoria (fecha);
CREATE INDEX ix_auditoria_accion ON auditoria (accion);
