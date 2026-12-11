CREATE DATABASE IF NOT EXISTS printlab;

USE printlab;

CREATE TABLE IF NOT EXISTS cliente (
    codigo_cliente VARCHAR(30) NOT NULL,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono VARCHAR(9) NOT NULL,

    CONSTRAINTSpk_cliente PRIMARY KEY (codigo_cliente)
    );

CREATE TABLE IF NOT EXISTS pedido (
    codigo_pedido CHAR(8) NOT NULL,
    nombre_trabajo VARCHAR(150) NOT NULL,
    fecha DATE NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT "Pendiente",
    tipo_impresion VARCHAR(20) NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario INT NOT NULL,
    codigo_cliente VARCHAR(30) NOT NULL,


   CONSTRAINT pk_peddido PRIMARY KEY (codigo_pedido),
   CONSTRAINT fk_pedido_cliente FOREIGN KEY (codigo_cliente)
        REFERENCES cliente (codigo_cliente)

   )