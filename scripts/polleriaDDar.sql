DROP DATABASE IF EXISTS polleria_don_dario;
CREATE DATABASE IF NOT EXISTS polleria_don_dario
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_spanish_ci;
USE polleria_don_dario;

CREATE TABLE cliente (
    id              INT          NOT NULL AUTO_INCREMENT,
    rut             VARCHAR(12)  NOT NULL,
    nombre_completo VARCHAR(120) NOT NULL,
    telefono        VARCHAR(9)   NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (id),
    CONSTRAINT uq_cliente_rut UNIQUE (rut),
    CONSTRAINT ck_cliente_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
);

CREATE TABLE tipo_pedido (
    id_tipo     INT         NOT NULL,
    descripcion VARCHAR(30) NOT NULL,
    CONSTRAINT pk_tipo_pedido PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_pedido_descripcion UNIQUE (descripcion)
);

CREATE TABLE estado_pedido (
    id_estado INT         NOT NULL,
    nombre    VARCHAR(20) NOT NULL,
    orden     INT         NOT NULL,
    CONSTRAINT pk_estado_pedido PRIMARY KEY (id_estado),
    CONSTRAINT uq_estado_pedido_nombre UNIQUE (nombre),
    CONSTRAINT uq_estado_pedido_orden UNIQUE (orden)
);

CREATE TABLE pedido_ave (
    id                  INT           NOT NULL AUTO_INCREMENT,
    codigo              CHAR(6)       NOT NULL,
    id_cliente          INT           NOT NULL,
    id_tipo             INT           NOT NULL,
    id_estado           INT           NOT NULL DEFAULT 1,
    peso_kg             DECIMAL(7, 2) NOT NULL,
    precio_kg           DECIMAL(10, 2) NOT NULL,

    categoria           VARCHAR(20)   NULL,
    incluye_menudencia  BOOLEAN       NULL,

    corte               VARCHAR(20)   NULL,
    presentacion        VARCHAR(20)   NULL,
    CONSTRAINT pk_pedido_ave PRIMARY KEY (id),
    CONSTRAINT uq_pedido_ave_codigo UNIQUE (codigo),
    CONSTRAINT fk_pedido_ave_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id),
    CONSTRAINT fk_pedido_ave_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_pedido (id_tipo),
    CONSTRAINT fk_pedido_ave_estado FOREIGN KEY (id_estado) REFERENCES estado_pedido (id_estado),
    CONSTRAINT ck_pedido_ave_codigo CHECK (codigo REGEXP '^[A-Z]{2}[0-9]{4}$'),
    CONSTRAINT ck_pedido_ave_peso CHECK (peso_kg > 0),
    CONSTRAINT ck_pedido_ave_precio CHECK (precio_kg > 0),
    CONSTRAINT ck_pedido_ave_categoria CHECK (categoria IS NULL OR categoria IN ('Corriente', 'Campo', 'Organico')),
    CONSTRAINT ck_pedido_ave_corte CHECK (corte IS NULL OR corte IN ('Pechuga', 'Trutro', 'Alitas')),
    CONSTRAINT ck_pedido_ave_presentacion CHECK (presentacion IS NULL OR presentacion IN ('Con hueso', 'Deshuesado'))
);


INSERT INTO tipo_pedido (id_tipo, descripcion) VALUES
    (1, 'PolloEntero'),
    (2, 'CortePollo');

INSERT INTO estado_pedido (id_estado, nombre) VALUES
    (1, 'Recibido'),
    (2, 'En preparacion'),
    (3, 'Listo'),
    (4, 'Entregado');