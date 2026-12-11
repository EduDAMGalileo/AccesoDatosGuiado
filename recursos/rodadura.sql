-- ============================================================
-- rodadura.sql - Base de datos de ejemplo para el cuaderno de
--                ejercicios del bloque 2 (conectores).
-- ------------------------------------------------------------
-- Empresa ficticia: Rodadura, S.L., cadena de tiendas de
-- bicicletas. Esta base la usan los ejercicios del cuaderno;
-- NO tiene relacion con centrofp, la base del temario.
--
-- CARGA (sobre una base rodadura ya creada y vacia):
--   PGPASSWORD=... psql -h localhost -U profesor -d rodadura -f rodadura.sql
--
-- El guion borra y recrea todo, asi que se puede volver a cargar
-- para dejar la base en su estado inicial.
--
-- Contiene, a proposito, los mismos "casos trampa" que atraviesan
-- la serie, para que los ejercicios los tengan que tratar:
--   - un producto con stock 0 (agotado)
--   - un producto con stock 1 (para las pruebas de concurrencia)
--   - un cliente sin correo
--   - un cliente sin ninguna venta
--   - dos clientes con el mismo nombre y apellidos (homonimos)
--   - una venta sin lineas (anulada, conservada como historico)
-- ============================================================

DROP TABLE IF EXISTS linea_venta CASCADE;
DROP TABLE IF EXISTS venta       CASCADE;
DROP TABLE IF EXISTS cliente     CASCADE;
DROP TABLE IF EXISTS producto    CASCADE;
DROP TABLE IF EXISTS tienda      CASCADE;

-- ----------------------------------------------------------------
-- Tiendas
-- ----------------------------------------------------------------
CREATE TABLE tienda (
    id        INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    codigo    VARCHAR(8)  NOT NULL UNIQUE,
    nombre    VARCHAR(80) NOT NULL,
    ciudad    VARCHAR(60) NOT NULL
);

-- ----------------------------------------------------------------
-- Productos
--   precio en NUMERIC: nunca coma flotante para dinero.
--   stock con CHECK para que no pueda quedar negativo desde SQL;
--   los ejercicios de concurrencia deben respetarlo desde Java.
-- ----------------------------------------------------------------
CREATE TABLE producto (
    id          INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    referencia  VARCHAR(16)  NOT NULL UNIQUE,
    nombre      VARCHAR(120) NOT NULL,
    tipo        VARCHAR(30)  NOT NULL,
    precio      NUMERIC(8,2) NOT NULL CHECK (precio >= 0),
    stock       INTEGER      NOT NULL DEFAULT 0 CHECK (stock >= 0),
    stock_minimo INTEGER     NOT NULL DEFAULT 0,
    descripcion TEXT                                    -- puede ser NULL
);

-- ----------------------------------------------------------------
-- Clientes
--   correo puede faltar (NULL).
--   tarjeta de fidelizacion opcional y unica cuando existe.
-- ----------------------------------------------------------------
CREATE TABLE cliente (
    id        INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    documento VARCHAR(16)  NOT NULL UNIQUE,
    nombre    VARCHAR(60)  NOT NULL,
    apellidos VARCHAR(80)  NOT NULL,
    correo    VARCHAR(120),                             -- puede ser NULL
    tarjeta   VARCHAR(20)  UNIQUE,                       -- puede ser NULL
    alta      DATE         NOT NULL DEFAULT CURRENT_DATE
);

-- ----------------------------------------------------------------
-- Ventas (cabecera)
--   fecha con hora: es un TIMESTAMP.
--   una venta pertenece a un cliente y a una tienda.
-- ----------------------------------------------------------------
CREATE TABLE venta (
    id         INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    cliente_id INTEGER   NOT NULL REFERENCES cliente(id),
    tienda_id  INTEGER   NOT NULL REFERENCES tienda(id),
    momento    TIMESTAMP NOT NULL DEFAULT now()
);

-- ----------------------------------------------------------------
-- Lineas de venta (detalle)
--   al borrar una venta se borran sus lineas (cascade).
--   al intentar borrar un producto con lineas, se impide (restrict).
--   precio_unitario se guarda en la linea: el precio del producto
--   puede cambiar despues, y la venta debe conservar el de entonces.
-- ----------------------------------------------------------------
CREATE TABLE linea_venta (
    id              INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    venta_id        INTEGER      NOT NULL REFERENCES venta(id) ON DELETE CASCADE,
    producto_id     INTEGER      NOT NULL REFERENCES producto(id) ON DELETE RESTRICT,
    cantidad        INTEGER      NOT NULL CHECK (cantidad > 0),
    precio_unitario NUMERIC(8,2) NOT NULL CHECK (precio_unitario >= 0),
    UNIQUE (venta_id, producto_id)          -- un producto no se repite en una venta
);

-- Indices sobre las claves ajenas que se usan en uniones.
-- (El de linea_venta.venta_id no hace falta: lo cubre el UNIQUE.)
CREATE INDEX idx_venta_cliente     ON venta(cliente_id);
CREATE INDEX idx_venta_tienda      ON venta(tienda_id);
CREATE INDEX idx_linea_producto    ON linea_venta(producto_id);


-- ================================================================
-- DATOS DE EJEMPLO
-- ================================================================

INSERT INTO tienda (codigo, nombre, ciudad) VALUES
    ('T-BCN', 'Rodadura Barcelona Centro', 'Barcelona'),
    ('T-MAD', 'Rodadura Madrid Norte',     'Madrid'),
    ('T-VLC', 'Rodadura Valencia Puerto',  'Valencia');

INSERT INTO producto (referencia, nombre, tipo, precio, stock, stock_minimo, descripcion) VALUES
    ('BIC-MTB-01', 'Bicicleta montaña Sierra 27,5"', 'bicicleta', 549.00, 12, 3,
        'Cuadro de aluminio, 21 velocidades, frenos de disco.'),
    ('BIC-CAR-01', 'Bicicleta carretera Ruta 700',   'bicicleta', 899.50,  4, 2,
        'Cuadro de carbono, grupo de 22 velocidades.'),
    ('BIC-URB-01', 'Bicicleta urbana Paseo',          'bicicleta', 329.00,  0, 2,     -- AGOTADA
        NULL),                                                                        -- sin descripcion
    ('CAS-001',    'Casco Aera, talla M',             'casco',      59.95,  1, 5,     -- STOCK 1
        'Certificado europeo, sistema de ajuste.'),
    ('CAM-700',    'Cámara 700x25, válvula fina',      'camara',      6.50, 40, 10,
        'Repuesto estándar para rueda de carretera.'),
    ('LUZ-LED-01', 'Juego de luces LED recargables',  'accesorio',  24.90,  8, 4,
        'Delantera y trasera, carga por USB.'),
    ('GUA-INV-01', 'Guantes de invierno, "grip" extra','accesorio', 19.99,  0, 3,     -- AGOTADA
        'Comillas en el nombre a proposito, para los CSV.');

INSERT INTO cliente (documento, nombre, apellidos, correo, tarjeta, alta) VALUES
    ('11111111A', 'Marta',  'Ibáñez Soler',    'marta.ibanez@correo.es', 'FID-0001', '2025-01-15'),
    ('22222222B', 'Roberto','Vidal Castro',    NULL,                     NULL,        '2025-02-03'),  -- SIN CORREO
    ('33333333C', 'Lucía',  'Santamaría Sanz', 'lucia.ss@correo.es',     'FID-0002', '2025-02-20'),  -- SIN VENTAS
    ('44444444D', 'Sara',   'Villalba Marco',  'sara.v1@correo.es',      NULL,        '2025-03-01'),  -- HOMONIMA 1
    ('55555555E', 'Sara',   'Villalba Marco',  'sara.v2@correo.es',      'FID-0003', '2025-03-02');  -- HOMONIMA 2

-- Ventas.
-- Marta: dos ventas con lineas. Roberto: una venta. Sara(44): una venta.
-- Ademas, una venta anulada sin lineas (historico), de Marta.
INSERT INTO venta (cliente_id, tienda_id, momento) VALUES
    (1, 1, '2026-01-10 10:30:00'),   -- venta 1, Marta, BCN
    (1, 1, '2026-02-14 17:05:00'),   -- venta 2, Marta, BCN
    (2, 2, '2026-01-22 12:00:00'),   -- venta 3, Roberto, MAD
    (4, 3, '2026-03-05 19:45:00'),   -- venta 4, Sara(44), VLC
    (1, 1, '2026-03-10 11:00:00');   -- venta 5, Marta, BCN, ANULADA (sin lineas)

INSERT INTO linea_venta (venta_id, producto_id, cantidad, precio_unitario) VALUES
    (1, 1, 1, 549.00),               -- venta 1: una MTB
    (1, 4, 1,  59.95),               --          y un casco
    (2, 5, 2,   6.50),               -- venta 2: dos camaras
    (3, 6, 1,  24.90),               -- venta 3: unas luces
    (4, 2, 1, 899.50),               -- venta 4: una de carretera
    (4, 5, 3,   6.50);               --          y tres camaras

-- Actualizar las estadisticas para que el planificador use los indices.
ANALYZE;