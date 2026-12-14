-- =====================================================================
-- 1. TABLAS
-- =====================================================================
CREATE TABLE cliente (
  id_cliente       NUMBER(6),
  nombre           VARCHAR2(50),
  apellido_pacli   VARCHAR2(50),
  apellido_macli   VARCHAR2(50),
  fecha_nacimiento DATE,
  rfc              VARCHAR2(13),
  telefono         VARCHAR2(15),
  ubicacion        VARCHAR2(100)
);

CREATE TABLE aval (
  id_aval         NUMBER(6),
  nombre_aval     VARCHAR2(50),
  apellido_paval  VARCHAR2(50),
  apellido_maval  VARCHAR2(50),
  num_ine         VARCHAR2(18),
  telefono_aval   VARCHAR2(15),
  parentesco_aval VARCHAR2(30),
  id_cliente      NUMBER(6)
);

CREATE TABLE trabajador (
  id_trabajador  NUMBER(6),
  nombre         VARCHAR2(50),
  apellido_patra VARCHAR2(50),
  apellido_matra VARCHAR2(50),
  edad           NUMBER(3),
  sueldo         NUMBER(9,2),
  puesto         VARCHAR2(30),
  telefono       VARCHAR2(15),
  direccion      VARCHAR2(100),
  imagen         VARCHAR2(100),
  usuario_bd     VARCHAR2(30)
);

CREATE TABLE producto (
  id_producto NUMBER(6),
  nombre      VARCHAR2(60),
  categoria   VARCHAR2(30),
  color       VARCHAR2(30),
  precio      NUMBER(9,2),
  stock       NUMBER(5),
  marca       VARCHAR2(30),
  imagen      VARCHAR2(100)
);

CREATE TABLE proveedor (
  id_proveedor         NUMBER(6),
  nombre_prov_empresa  VARCHAR2(60),
  productos_suministra VARCHAR2(100),
  telefono             VARCHAR2(15),
  direccion            VARCHAR2(100),
  marca                VARCHAR2(30)
);

CREATE TABLE venta (
  id_venta             NUMBER(6),
  fecha_venta          DATE,
  metodo_pago          VARCHAR2(10),
  enganche             NUMBER(9,2),
  total_venta          NUMBER(9,2),
  saldo_restante       NUMBER(9,2),
  fecha_inicio_credito DATE,
  estado_venta         VARCHAR2(15),
  id_cliente           NUMBER(6),
  id_trabajador        NUMBER(6)
);

CREATE TABLE pago (
  id_pago                NUMBER(6),
  fecha_pago             DATE,
  monto_pagado           NUMBER(9,2),
  saldo_anterior         NUMBER(9,2),
  saldo_restante_despues NUMBER(9,2),
  forma_pago             VARCHAR2(15),
  id_venta               NUMBER(6)
);

CREATE TABLE detalle_venta (
  id_venta        NUMBER(6),
  id_producto     NUMBER(6),
  cantidad        NUMBER(4),
  precio_unitario NUMBER(9,2)
);

CREATE TABLE proveedor_producto (
  id_proveedor NUMBER(6),
  id_producto  NUMBER(6)
);

CREATE TABLE bitacora (
  id_bitacora NUMBER(10),
  fecha_hora  TIMESTAMP DEFAULT SYSTIMESTAMP,
  usuario     VARCHAR2(30),
  tabla       VARCHAR2(30),
  operacion   VARCHAR2(10),
  id_registro VARCHAR2(30),
  detalle     VARCHAR2(400)
);

-- =====================================================================
-- 2. LLAVES PRIMARIAS, FORANEAS Y RESTRICCIONES
-- =====================================================================
ALTER TABLE cliente          ADD CONSTRAINT cliente_pk         PRIMARY KEY (id_cliente);
ALTER TABLE aval             ADD CONSTRAINT aval_pk            PRIMARY KEY (id_aval);
ALTER TABLE trabajador       ADD CONSTRAINT trabajador_pk      PRIMARY KEY (id_trabajador);
ALTER TABLE producto         ADD CONSTRAINT producto_pk        PRIMARY KEY (id_producto);
ALTER TABLE proveedor        ADD CONSTRAINT proveedor_pk       PRIMARY KEY (id_proveedor);
ALTER TABLE venta            ADD CONSTRAINT venta_pk           PRIMARY KEY (id_venta);
ALTER TABLE pago             ADD CONSTRAINT pago_pk            PRIMARY KEY (id_pago);
ALTER TABLE detalle_venta    ADD CONSTRAINT detalle_venta_pk   PRIMARY KEY (id_venta, id_producto);
ALTER TABLE proveedor_producto ADD CONSTRAINT prov_prod_pk     PRIMARY KEY (id_proveedor, id_producto);
ALTER TABLE bitacora         ADD CONSTRAINT bitacora_pk        PRIMARY KEY (id_bitacora);

ALTER TABLE aval ADD CONSTRAINT aval_cliente_fk
  FOREIGN KEY (id_cliente) REFERENCES cliente(id_cliente);
ALTER TABLE venta ADD CONSTRAINT venta_cliente_fk
  FOREIGN KEY (id_cliente) REFERENCES cliente(id_cliente);
ALTER TABLE venta ADD CONSTRAINT venta_trabajador_fk
  FOREIGN KEY (id_trabajador) REFERENCES trabajador(id_trabajador);
ALTER TABLE pago ADD CONSTRAINT pago_venta_fk
  FOREIGN KEY (id_venta) REFERENCES venta(id_venta);
ALTER TABLE detalle_venta ADD CONSTRAINT detalle_venta_fk
  FOREIGN KEY (id_venta) REFERENCES venta(id_venta);
ALTER TABLE detalle_venta ADD CONSTRAINT detalle_producto_fk
  FOREIGN KEY (id_producto) REFERENCES producto(id_producto);
ALTER TABLE proveedor_producto ADD CONSTRAINT provprod_proveedor_fk
  FOREIGN KEY (id_proveedor) REFERENCES proveedor(id_proveedor);
ALTER TABLE proveedor_producto ADD CONSTRAINT provprod_producto_fk
  FOREIGN KEY (id_producto) REFERENCES producto(id_producto);

ALTER TABLE cliente    ADD CONSTRAINT cliente_rfc_uq     UNIQUE (rfc);
ALTER TABLE aval       ADD CONSTRAINT aval_ine_uq        UNIQUE (num_ine);
ALTER TABLE trabajador ADD CONSTRAINT trabajador_usuario_uq UNIQUE (usuario_bd);

ALTER TABLE producto   ADD CONSTRAINT producto_precio_ck   CHECK (precio > 0);
ALTER TABLE producto   ADD CONSTRAINT producto_stock_ck    CHECK (stock >= 0);
ALTER TABLE trabajador ADD CONSTRAINT trabajador_sueldo_ck CHECK (sueldo > 0);
ALTER TABLE trabajador ADD CONSTRAINT trabajador_edad_ck   CHECK (edad >= 18);

ALTER TABLE venta ADD CONSTRAINT venta_metodo_ck
  CHECK (metodo_pago IN ('Contado', 'Credito'));
ALTER TABLE venta ADD CONSTRAINT venta_estado_ck
  CHECK (estado_venta IN ('Pendiente', 'Liquidada'));
ALTER TABLE venta ADD CONSTRAINT venta_enganche_ck CHECK (enganche >= 0);
ALTER TABLE venta ADD CONSTRAINT venta_saldo_ck    CHECK (saldo_restante >= 0);

ALTER TABLE pago ADD CONSTRAINT pago_monto_ck CHECK (monto_pagado > 0);
ALTER TABLE pago ADD CONSTRAINT pago_forma_ck
  CHECK (forma_pago IN ('Efectivo', 'Transferencia'));

ALTER TABLE detalle_venta ADD CONSTRAINT detalle_cantidad_ck CHECK (cantidad > 0);

ALTER TABLE cliente    ADD CONSTRAINT cliente_tel_ck
  CHECK (REGEXP_LIKE(telefono, '^[0-9]{10}$')) ENABLE NOVALIDATE;
ALTER TABLE cliente    ADD CONSTRAINT cliente_rfc_ck
  CHECK (rfc IS NULL OR REGEXP_LIKE(rfc, '^[A-Z&]{3,4}[0-9]{6}[A-Z0-9]{3}$')) ENABLE NOVALIDATE;
ALTER TABLE aval       ADD CONSTRAINT aval_tel_ck
  CHECK (telefono_aval IS NULL OR REGEXP_LIKE(telefono_aval, '^[0-9]{10}$')) ENABLE NOVALIDATE;
ALTER TABLE trabajador ADD CONSTRAINT trabajador_tel_ck
  CHECK (telefono IS NULL OR REGEXP_LIKE(telefono, '^[0-9]{10}$')) ENABLE NOVALIDATE;
ALTER TABLE proveedor  ADD CONSTRAINT proveedor_tel_ck
  CHECK (telefono IS NULL OR REGEXP_LIKE(telefono, '^[0-9]{10}$')) ENABLE NOVALIDATE;

ALTER TABLE cliente  MODIFY nombre     VARCHAR2(50) CONSTRAINT cliente_nombre_nn  NOT NULL;
ALTER TABLE cliente  MODIFY telefono   VARCHAR2(15) CONSTRAINT cliente_tel_nn     NOT NULL;
ALTER TABLE producto MODIFY nombre     VARCHAR2(60) CONSTRAINT producto_nombre_nn NOT NULL;
ALTER TABLE venta    MODIFY id_cliente NUMBER(6)    CONSTRAINT venta_cliente_nn   NOT NULL;
ALTER TABLE pago     MODIFY id_venta   NUMBER(6)    CONSTRAINT pago_venta_nn      NOT NULL;

-- =====================================================================
-- 3. SECUENCIAS
-- =====================================================================
CREATE SEQUENCE seq_cliente    START WITH 1001 INCREMENT BY 1;
CREATE SEQUENCE seq_aval       START WITH 1501 INCREMENT BY 1;
CREATE SEQUENCE seq_trabajador START WITH 2001 INCREMENT BY 1;
CREATE SEQUENCE seq_producto   START WITH 5001 INCREMENT BY 1;
CREATE SEQUENCE seq_proveedor  START WITH 7001 INCREMENT BY 1;
CREATE SEQUENCE seq_venta      START WITH 9001 INCREMENT BY 1;
CREATE SEQUENCE seq_pago       START WITH 11001 INCREMENT BY 1;
CREATE SEQUENCE seq_bitacora   START WITH 1 INCREMENT BY 1;

-- =====================================================================
-- 4. DATOS INICIALES
-- =====================================================================
INSERT INTO trabajador (id_trabajador, nombre, apellido_patra, apellido_matra, edad, sueldo, puesto, telefono, direccion, usuario_bd)
VALUES (seq_trabajador.NEXTVAL, 'Gerardo', 'Munoz', 'Garcia', 45, 9500, 'Dueno', '7221234567', 'San Pablo Autopan', 'USR_GERARDO');
INSERT INTO trabajador (id_trabajador, nombre, apellido_patra, apellido_matra, edad, sueldo, puesto, telefono, direccion, usuario_bd)
VALUES (seq_trabajador.NEXTVAL, 'Rosa', 'Garcia', 'Perez', 32, 6500, 'Vendedora', '7229876543', 'Toluca Centro', 'USR_ROSA');
INSERT INTO trabajador (id_trabajador, nombre, apellido_patra, apellido_matra, edad, sueldo, puesto, telefono, direccion, usuario_bd)
VALUES (seq_trabajador.NEXTVAL, 'Luis', 'Hernandez', 'Cruz', 28, 6000, 'Vendedor', '7225551122', 'San Pablo Autopan', 'USR_LUIS');
INSERT INTO trabajador (id_trabajador, nombre, apellido_patra, apellido_matra, edad, sueldo, puesto, telefono, direccion, usuario_bd)
VALUES (seq_trabajador.NEXTVAL, 'Marta', 'Lopez', 'Reyes', 36, 6200, 'Almacenista', '7224443322', 'Toluca', 'USR_MARTA');

INSERT INTO cliente (id_cliente, nombre, apellido_pacli, apellido_macli, fecha_nacimiento, rfc, telefono, ubicacion)
VALUES (seq_cliente.NEXTVAL, 'Juan', 'Ramirez', 'Lopez', DATE '1985-03-12', 'RALJ850312AB1', '7221110001', 'Calle Hidalgo 12, San Pablo Autopan');
INSERT INTO cliente (id_cliente, nombre, apellido_pacli, apellido_macli, fecha_nacimiento, rfc, telefono, ubicacion)
VALUES (seq_cliente.NEXTVAL, 'Ana', 'Torres', 'Mendoza', DATE '1990-07-25', 'TOMA900725CD2', '7221110002', 'Av. Juarez 45, Toluca');
INSERT INTO cliente (id_cliente, nombre, apellido_pacli, apellido_macli, fecha_nacimiento, rfc, telefono, ubicacion)
VALUES (seq_cliente.NEXTVAL, 'Carlos', 'Sanchez', 'Diaz', DATE '1978-11-03', 'SADC781103EF3', '7221110003', 'Calle Morelos 8, San Pablo Autopan');
INSERT INTO cliente (id_cliente, nombre, apellido_pacli, apellido_macli, fecha_nacimiento, rfc, telefono, ubicacion)
VALUES (seq_cliente.NEXTVAL, 'Elena', 'Vargas', 'Ruiz', DATE '1995-01-30', 'VARE950130GH4', '7221110004', 'Col. Centro, Toluca');

INSERT INTO aval (id_aval, nombre_aval, apellido_paval, apellido_maval, num_ine, telefono_aval, parentesco_aval, id_cliente)
VALUES (seq_aval.NEXTVAL, 'Pedro', 'Ramirez', 'Soto', '123456789012345678', '7222220001', 'Hermano', 1001);
INSERT INTO aval (id_aval, nombre_aval, apellido_paval, apellido_maval, num_ine, telefono_aval, parentesco_aval, id_cliente)
VALUES (seq_aval.NEXTVAL, 'Lucia', 'Mendoza', 'Rios', '223456789012345678', '7222220002', 'Madre', 1002);
INSERT INTO aval (id_aval, nombre_aval, apellido_paval, apellido_maval, num_ine, telefono_aval, parentesco_aval, id_cliente)
VALUES (seq_aval.NEXTVAL, 'Raul', 'Sanchez', 'Gomez', '323456789012345678', '7222220003', 'Primo', 1003);

INSERT INTO producto (id_producto, nombre, categoria, color, precio, stock, marca, imagen)
VALUES (seq_producto.NEXTVAL, 'Colchon matrimonial', 'Colchon', 'Blanco', 5200, 12, 'Descansa', '5001.jpg');
INSERT INTO producto (id_producto, nombre, categoria, color, precio, stock, marca, imagen)
VALUES (seq_producto.NEXTVAL, 'Estufa 4 quemadores', 'Estufa', 'Gris', 6800, 6, 'Hogar Plus', '5002.jpg');
INSERT INTO producto (id_producto, nombre, categoria, color, precio, stock, marca, imagen)
VALUES (seq_producto.NEXTVAL, 'Recamara matrimonial', 'Recamara', 'Cafe', 12500, 3, 'Maderart', '5003.jpg');
INSERT INTO producto (id_producto, nombre, categoria, color, precio, stock, marca, imagen)
VALUES (seq_producto.NEXTVAL, 'Comedor 6 sillas', 'Comedor', 'Nogal', 9800, 5, 'Maderart', '5004.jpg');
INSERT INTO producto (id_producto, nombre, categoria, color, precio, stock, marca, imagen)
VALUES (seq_producto.NEXTVAL, 'Sala 3 piezas', 'Sala', 'Beige', 14200, 3, 'Confort Mex', '5005.jpg');

INSERT INTO proveedor (id_proveedor, nombre_prov_empresa, productos_suministra, telefono, direccion, marca)
VALUES (seq_proveedor.NEXTVAL, 'Maderart SA de CV', 'Recamaras y comedores', '7226660001', 'Parque Industrial Toluca', 'Maderart');
INSERT INTO proveedor (id_proveedor, nombre_prov_empresa, productos_suministra, telefono, direccion, marca)
VALUES (seq_proveedor.NEXTVAL, 'Descansa Colchones', 'Colchones', '7226660002', 'Lerma, Edomex', 'Descansa');
INSERT INTO proveedor (id_proveedor, nombre_prov_empresa, productos_suministra, telefono, direccion, marca)
VALUES (seq_proveedor.NEXTVAL, 'Hogar Plus Distribuciones', 'Estufas y electrodomesticos', '7226660003', 'Naucalpan, Edomex', 'Hogar Plus');

INSERT INTO proveedor_producto (id_proveedor, id_producto) VALUES (7001, 5003);
INSERT INTO proveedor_producto (id_proveedor, id_producto) VALUES (7001, 5004);
INSERT INTO proveedor_producto (id_proveedor, id_producto) VALUES (7002, 5001);
INSERT INTO proveedor_producto (id_proveedor, id_producto) VALUES (7003, 5002);

INSERT INTO venta (id_venta, fecha_venta, metodo_pago, enganche, total_venta, saldo_restante, fecha_inicio_credito, estado_venta, id_cliente, id_trabajador)
VALUES (seq_venta.NEXTVAL, DATE '2026-10-05', 'Credito', 2000, 12500, 7500, DATE '2026-10-05', 'Pendiente', 1001, 2002);
INSERT INTO venta (id_venta, fecha_venta, metodo_pago, enganche, total_venta, saldo_restante, fecha_inicio_credito, estado_venta, id_cliente, id_trabajador)
VALUES (seq_venta.NEXTVAL, DATE '2026-10-12', 'Contado', 0, 5200, 0, NULL, 'Liquidada', 1002, 2003);
INSERT INTO venta (id_venta, fecha_venta, metodo_pago, enganche, total_venta, saldo_restante, fecha_inicio_credito, estado_venta, id_cliente, id_trabajador)
VALUES (seq_venta.NEXTVAL, DATE '2026-11-02', 'Credito', 3000, 9800, 5800, DATE '2026-11-02', 'Pendiente', 1003, 2002);

INSERT INTO detalle_venta (id_venta, id_producto, cantidad, precio_unitario) VALUES (9001, 5003, 1, 12500);
INSERT INTO detalle_venta (id_venta, id_producto, cantidad, precio_unitario) VALUES (9002, 5001, 1, 5200);
INSERT INTO detalle_venta (id_venta, id_producto, cantidad, precio_unitario) VALUES (9003, 5004, 1, 9800);

INSERT INTO pago (id_pago, fecha_pago, monto_pagado, saldo_anterior, saldo_restante_despues, forma_pago, id_venta)
VALUES (seq_pago.NEXTVAL, DATE '2026-11-05', 1500, 10500, 9000, 'Efectivo', 9001);
INSERT INTO pago (id_pago, fecha_pago, monto_pagado, saldo_anterior, saldo_restante_despues, forma_pago, id_venta)
VALUES (seq_pago.NEXTVAL, DATE '2026-12-05', 1500, 9000, 7500, 'Transferencia', 9001);
INSERT INTO pago (id_pago, fecha_pago, monto_pagado, saldo_anterior, saldo_restante_despues, forma_pago, id_venta)
VALUES (seq_pago.NEXTVAL, DATE '2026-12-02', 1000, 6800, 5800, 'Efectivo', 9003);

COMMIT;

-- =====================================================================
-- 5. VISTAS USADAS POR LA APLICACION JAVA
-- =====================================================================
CREATE OR REPLACE VIEW v_ventas_credito AS
SELECT v.id_venta,
       c.nombre || ' ' || c.apellido_pacli AS cliente,
       v.total_venta,
       v.enganche,
       v.saldo_restante,
       v.estado_venta
  FROM venta v
 INNER JOIN cliente c ON v.id_cliente = c.id_cliente
 WHERE v.metodo_pago = 'Credito';

CREATE OR REPLACE VIEW v_stock_productos AS
SELECT nombre, categoria, marca, precio, stock
  FROM producto;

CREATE OR REPLACE VIEW v_trabajadores_ventas AS
SELECT id_trabajador,
       nombre || ' ' || apellido_patra AS nombre,
       puesto
  FROM trabajador
 WHERE puesto IN ('Dueno', 'Vendedora', 'Vendedor');

CREATE OR REPLACE VIEW v_detalle_ventas_rep AS
SELECT v.id_venta,
       v.fecha_venta,
       v.metodo_pago,
       v.estado_venta,
       c.id_cliente,
       c.nombre || ' ' || c.apellido_pacli AS cliente,
       t.id_trabajador,
       t.nombre || ' ' || t.apellido_patra AS trabajador,
       p.id_producto,
       p.nombre AS producto,
       p.categoria,
       p.imagen,
       d.cantidad,
       d.precio_unitario,
       d.cantidad * d.precio_unitario AS subtotal
  FROM venta v
  JOIN cliente c        ON c.id_cliente = v.id_cliente
  LEFT JOIN trabajador t ON t.id_trabajador = v.id_trabajador
  JOIN detalle_venta d  ON d.id_venta = v.id_venta
  JOIN producto p       ON p.id_producto = d.id_producto;

CREATE OR REPLACE VIEW v_pagos_rep AS
SELECT pg.id_pago,
       pg.fecha_pago,
       pg.monto_pagado,
       pg.forma_pago,
       pg.id_venta,
       c.nombre || ' ' || c.apellido_pacli AS cliente
  FROM pago pg
  JOIN venta v   ON v.id_venta = pg.id_venta
  JOIN cliente c ON c.id_cliente = v.id_cliente;

CREATE OR REPLACE VIEW v_clientes_saldo AS
SELECT c.id_cliente,
       c.nombre || ' ' || c.apellido_pacli AS cliente,
       c.telefono,
       COUNT(v.id_venta) AS ventas_pendientes,
       SUM(v.saldo_restante) AS saldo_total
  FROM cliente c
  JOIN venta v ON v.id_cliente = c.id_cliente
 WHERE v.saldo_restante > 0
 GROUP BY c.id_cliente, c.nombre, c.apellido_pacli, c.telefono;

CREATE OR REPLACE VIEW v_mi_trabajador AS
SELECT id_trabajador,
       nombre || ' ' || apellido_patra AS nombre,
       puesto,
       imagen
  FROM trabajador
 WHERE UPPER(usuario_bd) = SYS_CONTEXT('USERENV', 'SESSION_USER');

-- =====================================================================
-- 6. PROCEDIMIENTOS Y TRIGGERS USADOS POR LA APLICACION JAVA
-- =====================================================================
CREATE OR REPLACE PROCEDURE sp_surtir_producto (
  p_id_producto IN producto.id_producto%TYPE,
  p_piezas      IN NUMBER
) IS
BEGIN
  IF p_piezas <= 0 THEN
    RAISE_APPLICATION_ERROR(-20005, 'Las piezas deben ser mayores a cero');
  END IF;
  UPDATE producto SET stock = stock + p_piezas WHERE id_producto = p_id_producto;
  IF SQL%ROWCOUNT = 0 THEN
    RAISE_APPLICATION_ERROR(-20006, 'Producto no encontrado');
  END IF;
  COMMIT;
END sp_surtir_producto;
/

CREATE OR REPLACE PROCEDURE sp_registrar_pago (
  p_id_venta IN pago.id_venta%TYPE,
  p_monto    IN pago.monto_pagado%TYPE,
  p_forma    IN pago.forma_pago%TYPE
) IS
BEGIN
  INSERT INTO pago (id_pago, fecha_pago, monto_pagado, forma_pago, id_venta)
  VALUES (seq_pago.NEXTVAL, SYSDATE, p_monto, p_forma, p_id_venta);
  COMMIT;
EXCEPTION WHEN OTHERS THEN
  ROLLBACK;
  RAISE;
END sp_registrar_pago;
/

CREATE OR REPLACE PROCEDURE sp_crear_venta (
  p_id_cliente    IN venta.id_cliente%TYPE,
  p_id_trabajador IN venta.id_trabajador%TYPE,
  p_metodo        IN venta.metodo_pago%TYPE,
  p_enganche      IN venta.enganche%TYPE,
  p_id_venta      OUT venta.id_venta%TYPE
) IS
BEGIN
  IF p_metodo NOT IN ('Contado', 'Credito') THEN
    RAISE_APPLICATION_ERROR(-20012, 'Metodo de pago no valido');
  END IF;

  p_id_venta := seq_venta.NEXTVAL;

  INSERT INTO venta (id_venta, fecha_venta, metodo_pago, enganche, total_venta,
                     saldo_restante, fecha_inicio_credito, estado_venta, id_cliente, id_trabajador)
  VALUES (p_id_venta, SYSDATE, p_metodo,
          CASE WHEN p_metodo = 'Credito' THEN NVL(p_enganche, 0) ELSE 0 END,
          0, 0,
          CASE WHEN p_metodo = 'Credito' THEN SYSDATE END,
          'Pendiente', p_id_cliente, p_id_trabajador);
END sp_crear_venta;
/

CREATE OR REPLACE PROCEDURE sp_agregar_detalle (
  p_id_venta    IN detalle_venta.id_venta%TYPE,
  p_id_producto IN detalle_venta.id_producto%TYPE,
  p_cantidad    IN detalle_venta.cantidad%TYPE
) IS
  v_precio producto.precio%TYPE;
BEGIN
  IF p_cantidad <= 0 THEN
    RAISE_APPLICATION_ERROR(-20013, 'La cantidad debe ser mayor a cero');
  END IF;

  SELECT precio INTO v_precio FROM producto WHERE id_producto = p_id_producto;

  INSERT INTO detalle_venta (id_venta, id_producto, cantidad, precio_unitario)
  VALUES (p_id_venta, p_id_producto, p_cantidad, v_precio);
EXCEPTION WHEN NO_DATA_FOUND THEN
  RAISE_APPLICATION_ERROR(-20011, 'Producto no encontrado');
END sp_agregar_detalle;
/

CREATE OR REPLACE PROCEDURE sp_finalizar_venta (p_id_venta IN venta.id_venta%TYPE) IS
  v_total    NUMBER;
  v_saldo    NUMBER;
  v_metodo   venta.metodo_pago%TYPE;
  v_enganche venta.enganche%TYPE;
BEGIN
  SELECT metodo_pago, enganche INTO v_metodo, v_enganche
    FROM venta WHERE id_venta = p_id_venta;

  SELECT NVL(SUM(cantidad * precio_unitario), 0) INTO v_total
    FROM detalle_venta WHERE id_venta = p_id_venta;

  IF v_total = 0 THEN
    RAISE_APPLICATION_ERROR(-20014, 'La venta no tiene productos');
  END IF;

  IF v_metodo = 'Contado' THEN
    v_enganche := 0;
    v_saldo := 0;
  ELSE
    v_saldo := v_total - v_enganche;
    IF v_saldo < 0 THEN
      RAISE_APPLICATION_ERROR(-20010, 'El enganche no puede ser mayor al total');
    END IF;
  END IF;

  UPDATE venta
     SET total_venta = v_total,
         enganche = v_enganche,
         saldo_restante = v_saldo,
         estado_venta = CASE WHEN v_saldo = 0 THEN 'Liquidada' ELSE 'Pendiente' END
   WHERE id_venta = p_id_venta;
END sp_finalizar_venta;
/

CREATE OR REPLACE PROCEDURE sp_bitacora (
  p_tabla     IN VARCHAR2,
  p_operacion IN VARCHAR2,
  p_id        IN VARCHAR2,
  p_detalle   IN VARCHAR2
) IS
BEGIN
  INSERT INTO bitacora (id_bitacora, fecha_hora, usuario, tabla, operacion, id_registro, detalle)
  VALUES (seq_bitacora.NEXTVAL, SYSTIMESTAMP, SYS_CONTEXT('USERENV', 'SESSION_USER'),
          p_tabla, p_operacion, p_id, SUBSTR(p_detalle, 1, 400));
END sp_bitacora;
/

CREATE OR REPLACE TRIGGER trg_validar_stock
BEFORE INSERT ON detalle_venta FOR EACH ROW
DECLARE
  v_stock producto.stock%TYPE;
BEGIN
  SELECT stock INTO v_stock FROM producto WHERE id_producto = :NEW.id_producto;
  IF v_stock < :NEW.cantidad THEN
    RAISE_APPLICATION_ERROR(-20001, 'Stock insuficiente para este producto');
  END IF;
END trg_validar_stock;
/

CREATE OR REPLACE TRIGGER trg_descontar_stock
AFTER INSERT ON detalle_venta FOR EACH ROW
BEGIN
  UPDATE producto SET stock = stock - :NEW.cantidad
   WHERE id_producto = :NEW.id_producto;
END trg_descontar_stock;
/

CREATE OR REPLACE TRIGGER trg_validar_pago
BEFORE INSERT ON pago FOR EACH ROW
DECLARE
  v_saldo  venta.saldo_restante%TYPE;
  v_metodo venta.metodo_pago%TYPE;
BEGIN
  SELECT saldo_restante, metodo_pago INTO v_saldo, v_metodo
    FROM venta WHERE id_venta = :NEW.id_venta;

  IF v_metodo = 'Contado' THEN
    RAISE_APPLICATION_ERROR(-20020, 'Una venta de contado no admite pagos');
  END IF;
  IF :NEW.monto_pagado > v_saldo THEN
    RAISE_APPLICATION_ERROR(-20021, 'El pago es mayor al saldo pendiente');
  END IF;

  :NEW.saldo_anterior := v_saldo;
  :NEW.saldo_restante_despues := v_saldo - :NEW.monto_pagado;
END trg_validar_pago;
/

CREATE OR REPLACE TRIGGER trg_actualizar_saldo
AFTER INSERT ON pago FOR EACH ROW
BEGIN
  UPDATE venta
     SET saldo_restante = :NEW.saldo_restante_despues,
         estado_venta = CASE WHEN :NEW.saldo_restante_despues = 0 THEN 'Liquidada' ELSE estado_venta END
   WHERE id_venta = :NEW.id_venta;
END trg_actualizar_saldo;
/

CREATE OR REPLACE TRIGGER trg_bit_cliente
AFTER INSERT OR UPDATE OR DELETE ON cliente FOR EACH ROW
BEGIN
  IF INSERTING THEN
    sp_bitacora('CLIENTE', 'INSERT', :NEW.id_cliente, 'Alta: ' || :NEW.nombre || ' ' || :NEW.apellido_pacli);
  ELSIF UPDATING THEN
    sp_bitacora('CLIENTE', 'UPDATE', :NEW.id_cliente, 'Modificado: ' || :NEW.nombre || ' ' || :NEW.apellido_pacli || ' | tel ' || :NEW.telefono);
  ELSE
    sp_bitacora('CLIENTE', 'DELETE', :OLD.id_cliente, 'Baja: ' || :OLD.nombre || ' ' || :OLD.apellido_pacli);
  END IF;
END trg_bit_cliente;
/

CREATE OR REPLACE TRIGGER trg_bit_aval
AFTER INSERT OR UPDATE OR DELETE ON aval FOR EACH ROW
BEGIN
  IF INSERTING THEN
    sp_bitacora('AVAL', 'INSERT', :NEW.id_aval, 'Alta: ' || :NEW.nombre_aval || ' ' || :NEW.apellido_paval);
  ELSIF UPDATING THEN
    sp_bitacora('AVAL', 'UPDATE', :NEW.id_aval, 'Modificado: ' || :NEW.nombre_aval || ' ' || :NEW.apellido_paval);
  ELSE
    sp_bitacora('AVAL', 'DELETE', :OLD.id_aval, 'Baja: ' || :OLD.nombre_aval || ' ' || :OLD.apellido_paval);
  END IF;
END trg_bit_aval;
/

CREATE OR REPLACE TRIGGER trg_bit_producto
AFTER INSERT OR UPDATE OR DELETE ON producto FOR EACH ROW
BEGIN
  IF INSERTING THEN
    sp_bitacora('PRODUCTO', 'INSERT', :NEW.id_producto, 'Alta: ' || :NEW.nombre || ' | precio ' || :NEW.precio || ' | stock ' || :NEW.stock);
  ELSIF UPDATING THEN
    sp_bitacora('PRODUCTO', 'UPDATE', :NEW.id_producto, :NEW.nombre || ' | precio ' || :OLD.precio || ' -> ' || :NEW.precio || ' | stock ' || :OLD.stock || ' -> ' || :NEW.stock);
  ELSE
    sp_bitacora('PRODUCTO', 'DELETE', :OLD.id_producto, 'Baja: ' || :OLD.nombre);
  END IF;
END trg_bit_producto;
/

CREATE OR REPLACE TRIGGER trg_bit_proveedor
AFTER INSERT OR UPDATE OR DELETE ON proveedor FOR EACH ROW
BEGIN
  IF INSERTING THEN
    sp_bitacora('PROVEEDOR', 'INSERT', :NEW.id_proveedor, 'Alta: ' || :NEW.nombre_prov_empresa);
  ELSIF UPDATING THEN
    sp_bitacora('PROVEEDOR', 'UPDATE', :NEW.id_proveedor, 'Modificado: ' || :NEW.nombre_prov_empresa);
  ELSE
    sp_bitacora('PROVEEDOR', 'DELETE', :OLD.id_proveedor, 'Baja: ' || :OLD.nombre_prov_empresa);
  END IF;
END trg_bit_proveedor;
/

CREATE OR REPLACE TRIGGER trg_bit_trabajador
AFTER INSERT OR UPDATE OR DELETE ON trabajador FOR EACH ROW
BEGIN
  IF INSERTING THEN
    sp_bitacora('TRABAJADOR', 'INSERT', :NEW.id_trabajador, 'Alta: ' || :NEW.nombre || ' ' || :NEW.apellido_patra || ' (' || :NEW.puesto || ')');
  ELSIF UPDATING THEN
    sp_bitacora('TRABAJADOR', 'UPDATE', :NEW.id_trabajador, 'Modificado: ' || :NEW.nombre || ' ' || :NEW.apellido_patra || ' (' || :NEW.puesto || ')');
  ELSE
    sp_bitacora('TRABAJADOR', 'DELETE', :OLD.id_trabajador, 'Baja: ' || :OLD.nombre || ' ' || :OLD.apellido_patra);
  END IF;
END trg_bit_trabajador;
/

CREATE OR REPLACE TRIGGER trg_bit_venta
AFTER INSERT OR UPDATE OR DELETE ON venta FOR EACH ROW
BEGIN
  IF INSERTING THEN
    sp_bitacora('VENTA', 'INSERT', :NEW.id_venta, 'Venta ' || :NEW.metodo_pago || ' | cliente ' || :NEW.id_cliente);
  ELSIF UPDATING THEN
    sp_bitacora('VENTA', 'UPDATE', :NEW.id_venta, 'Total ' || :NEW.total_venta || ' | saldo ' || :OLD.saldo_restante || ' -> ' || :NEW.saldo_restante || ' | ' || :NEW.estado_venta);
  ELSE
    sp_bitacora('VENTA', 'DELETE', :OLD.id_venta, 'Venta eliminada | total ' || :OLD.total_venta);
  END IF;
END trg_bit_venta;
/

CREATE OR REPLACE TRIGGER trg_bit_pago
AFTER INSERT OR UPDATE OR DELETE ON pago FOR EACH ROW
BEGIN
  IF INSERTING THEN
    sp_bitacora('PAGO', 'INSERT', :NEW.id_pago, 'Pago de $' || :NEW.monto_pagado || ' a la venta ' || :NEW.id_venta || ' (' || :NEW.forma_pago || ')');
  ELSIF UPDATING THEN
    sp_bitacora('PAGO', 'UPDATE', :NEW.id_pago, 'Pago modificado | venta ' || :NEW.id_venta);
  ELSE
    sp_bitacora('PAGO', 'DELETE', :OLD.id_pago, 'Pago eliminado | venta ' || :OLD.id_venta);
  END IF;
END trg_bit_pago;
/

-- =====================================================================
-- 7. ROLES Y PRIVILEGIOS DE OBJETO EN MUNGAR
-- =====================================================================
CREATE ROLE rol_administrador;
CREATE ROLE rol_vendedor;
CREATE ROLE rol_almacenista;

GRANT SELECT, INSERT, UPDATE, DELETE ON cliente            TO rol_administrador;
GRANT SELECT, INSERT, UPDATE, DELETE ON aval               TO rol_administrador;
GRANT SELECT, INSERT, UPDATE, DELETE ON trabajador         TO rol_administrador;
GRANT SELECT, INSERT, UPDATE, DELETE ON producto           TO rol_administrador;
GRANT SELECT, INSERT, UPDATE, DELETE ON proveedor          TO rol_administrador;
GRANT SELECT, INSERT, UPDATE, DELETE ON venta              TO rol_administrador;
GRANT SELECT, INSERT, UPDATE, DELETE ON pago               TO rol_administrador;
GRANT SELECT, INSERT, UPDATE, DELETE ON detalle_venta      TO rol_administrador;
GRANT SELECT, INSERT, UPDATE, DELETE ON proveedor_producto TO rol_administrador;
GRANT SELECT ON bitacora             TO rol_administrador;
GRANT SELECT ON v_ventas_credito     TO rol_administrador;
GRANT SELECT ON v_stock_productos    TO rol_administrador;
GRANT SELECT ON v_trabajadores_ventas TO rol_administrador;
GRANT SELECT ON v_detalle_ventas_rep TO rol_administrador;
GRANT SELECT ON v_pagos_rep          TO rol_administrador;
GRANT SELECT ON v_clientes_saldo     TO rol_administrador;
GRANT SELECT ON v_mi_trabajador      TO rol_administrador;
GRANT SELECT ON seq_cliente          TO rol_administrador;
GRANT SELECT ON seq_aval             TO rol_administrador;
GRANT SELECT ON seq_trabajador       TO rol_administrador;
GRANT SELECT ON seq_producto         TO rol_administrador;
GRANT SELECT ON seq_proveedor        TO rol_administrador;
GRANT EXECUTE ON sp_registrar_venta  TO rol_administrador;
GRANT EXECUTE ON sp_registrar_pago   TO rol_administrador;
GRANT EXECUTE ON sp_surtir_producto  TO rol_administrador;
GRANT EXECUTE ON sp_crear_venta      TO rol_administrador;
GRANT EXECUTE ON sp_agregar_detalle  TO rol_administrador;
GRANT EXECUTE ON sp_finalizar_venta  TO rol_administrador;

GRANT SELECT, INSERT, UPDATE ON cliente TO rol_vendedor;
GRANT SELECT, INSERT, UPDATE ON aval    TO rol_vendedor;
GRANT SELECT ON producto              TO rol_vendedor;
GRANT SELECT ON venta                 TO rol_vendedor;
GRANT SELECT ON detalle_venta         TO rol_vendedor;
GRANT SELECT ON pago                  TO rol_vendedor;
GRANT SELECT ON v_ventas_credito      TO rol_vendedor;
GRANT SELECT ON v_stock_productos     TO rol_vendedor;
GRANT SELECT ON v_trabajadores_ventas TO rol_vendedor;
GRANT SELECT ON v_detalle_ventas_rep  TO rol_vendedor;
GRANT SELECT ON v_pagos_rep           TO rol_vendedor;
GRANT SELECT ON v_clientes_saldo      TO rol_vendedor;
GRANT SELECT ON v_mi_trabajador       TO rol_vendedor;
GRANT SELECT ON seq_cliente           TO rol_vendedor;
GRANT SELECT ON seq_aval              TO rol_vendedor;
GRANT EXECUTE ON sp_registrar_venta   TO rol_vendedor;
GRANT EXECUTE ON sp_registrar_pago    TO rol_vendedor;
GRANT EXECUTE ON sp_crear_venta       TO rol_vendedor;
GRANT EXECUTE ON sp_agregar_detalle   TO rol_vendedor;
GRANT EXECUTE ON sp_finalizar_venta   TO rol_vendedor;

GRANT SELECT, INSERT, UPDATE         ON producto           TO rol_almacenista;
GRANT SELECT, INSERT, UPDATE, DELETE ON proveedor          TO rol_almacenista;
GRANT SELECT, INSERT, UPDATE, DELETE ON proveedor_producto TO rol_almacenista;
GRANT SELECT ON v_stock_productos  TO rol_almacenista;
GRANT SELECT ON v_mi_trabajador    TO rol_almacenista;
GRANT SELECT ON seq_producto       TO rol_almacenista;
GRANT SELECT ON seq_proveedor      TO rol_almacenista;
GRANT EXECUTE ON sp_surtir_producto TO rol_almacenista;

-- =====================================================================
-- 8. USUARIOS Y PERMISOS ADMINISTRATIVOS 
-- =====================================================================
ALTER SESSION SET CONTAINER = FREEPDB1;

CREATE USER usr_admin IDENTIFIED BY "Admin_2026"
  DEFAULT TABLESPACE users TEMPORARY TABLESPACE temp QUOTA 0 ON users;
CREATE USER usr_marieli IDENTIFIED BY "Marieli_2026"
  DEFAULT TABLESPACE users TEMPORARY TABLESPACE temp QUOTA 0 ON users;
CREATE USER usr_guadalupe IDENTIFIED BY "Clave1234"
  DEFAULT TABLESPACE users TEMPORARY TABLESPACE temp QUOTA 0 ON users;

GRANT CREATE SESSION, CREATE USER, ALTER USER, GRANT ANY ROLE TO usr_admin, usr_marieli;
GRANT CREATE SESSION TO usr_guadalupe;

GRANT rol_administrador TO usr_admin, usr_marieli WITH ADMIN OPTION;
GRANT rol_vendedor      TO usr_admin, usr_marieli WITH ADMIN OPTION;
GRANT rol_almacenista   TO usr_admin, usr_marieli WITH ADMIN OPTION;
GRANT rol_almacenista   TO usr_guadalupe;

ALTER USER usr_admin     DEFAULT ROLE ALL;
ALTER USER usr_marieli   DEFAULT ROLE ALL;
ALTER USER usr_guadalupe DEFAULT ROLE ALL;

UPDATE MUNGAR.trabajador SET usuario_bd = 'USR_GUADALUPE' WHERE id_trabajador = 2013;
COMMIT;