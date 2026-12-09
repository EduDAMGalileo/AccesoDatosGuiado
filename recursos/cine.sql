-- ============================================================
-- cine.sql - Base de datos del cuaderno guiado del bloque 2
-- ------------------------------------------------------------
-- Cines Mirador: un cine pequeno con cuatro salas. Es una base
-- ficticia, distinta de centrofp (la del temario) y de rodadura
-- (la del cuaderno 2 de ejercicios).
--
-- CARGA (sobre una base cine ya creada y vacia, con su dueno):
--   psql -h localhost -U admin_cine -d cine -f cine.sql
--
-- Cada base tiene sus propios usuarios: admin_cine es el dueno
-- (crea y recrea las tablas) y app_cine es el del programa Java.
-- Los dos se crean en el apartado 1.3 del cuaderno.
--
-- El guion borra y recrea todo: se puede volver a cargar en
-- cualquier momento para dejar la base como al principio.
--
-- Casos que los ejercicios usan a proposito:
--   - la sesion 5 tiene UNA butaca libre (carreras, cap. 13)
--   - la sesion 6 esta agotada
--   - la sesion 4 no ha vendido ninguna entrada
--   - una pelicula sin sinopsis (NULL)
--   - un cliente sin correo (NULL) y otro sin ninguna compra
--   - dos clientes con el mismo nombre y apellidos
--   - una clienta con apostrofo en el apellido (D'Amico)
--   - una pelicula con apostrofo en el titulo (L'Atalante)
--   - una compra anulada, sin entradas
-- ============================================================

SET client_min_messages = warning;   -- sin avisos al recargar

DROP TABLE IF EXISTS entrada  CASCADE;
DROP TABLE IF EXISTS compra   CASCADE;
DROP TABLE IF EXISTS cliente  CASCADE;
DROP TABLE IF EXISTS sesion   CASCADE;
DROP TABLE IF EXISTS pelicula CASCADE;
DROP TABLE IF EXISTS sala     CASCADE;

CREATE TABLE sala (
    id      INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre  VARCHAR(30) NOT NULL UNIQUE,
    aforo   INTEGER     NOT NULL CHECK (aforo > 0)
);

CREATE TABLE pelicula (
    id            INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    titulo        VARCHAR(100) NOT NULL,
    duracion_min  INTEGER      NOT NULL CHECK (duracion_min > 0),
    calificacion  VARCHAR(3)   NOT NULL,          -- TP, 7, 12, 16, 18
    sinopsis      TEXT                            -- puede ser NULL
);

-- Una sesion es un pase de una pelicula en una sala.
-- butacas_libres empieza en el aforo de la sala y baja con cada
-- entrada vendida. El CHECK impide que quede en negativo.
CREATE TABLE sesion (
    id              INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    pelicula_id     INTEGER      NOT NULL REFERENCES pelicula(id),
    sala_id         INTEGER      NOT NULL REFERENCES sala(id),
    inicio          TIMESTAMP    NOT NULL,
    precio          NUMERIC(5,2) NOT NULL CHECK (precio >= 0),
    butacas_libres  INTEGER      NOT NULL CHECK (butacas_libres >= 0)
);

CREATE TABLE cliente (
    id         INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    dni        VARCHAR(9)   NOT NULL UNIQUE,
    nombre     VARCHAR(40)  NOT NULL,
    apellidos  VARCHAR(80)  NOT NULL,
    correo     VARCHAR(120),                      -- puede ser NULL
    socio      VARCHAR(10)  UNIQUE,               -- tarjeta de socio, opcional
    alta       DATE         NOT NULL DEFAULT CURRENT_DATE
);

-- Una compra es la cabecera; sus entradas son las lineas.
CREATE TABLE compra (
    id          INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    cliente_id  INTEGER   NOT NULL REFERENCES cliente(id),
    momento     TIMESTAMP NOT NULL DEFAULT now()
);

-- Cada entrada es una butaca concreta de una sesion concreta.
-- La restriccion UNIQUE impide vender dos veces la misma butaca.
-- El precio se copia de la sesion en el momento de la venta.
CREATE TABLE entrada (
    id         INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    compra_id  INTEGER      NOT NULL REFERENCES compra(id) ON DELETE CASCADE,
    sesion_id  INTEGER      NOT NULL REFERENCES sesion(id) ON DELETE RESTRICT,
    fila       SMALLINT     NOT NULL CHECK (fila > 0),
    butaca     SMALLINT     NOT NULL CHECK (butaca > 0),
    precio     NUMERIC(5,2) NOT NULL CHECK (precio >= 0),
    CONSTRAINT butaca_unica UNIQUE (sesion_id, fila, butaca)
);

CREATE INDEX idx_sesion_pelicula ON sesion(pelicula_id);
CREATE INDEX idx_compra_cliente  ON compra(cliente_id);


-- ================================================================
-- DATOS
-- ================================================================

INSERT INTO sala (nombre, aforo) VALUES
    ('Sala 1',       120),
    ('Sala 2',        80),
    ('Sala 3',        40),
    ('Sala Estudio',   4);     -- sala diminuta del cineforum

INSERT INTO pelicula (titulo, duracion_min, calificacion, sinopsis) VALUES
    ('El último verano',  104, '7',
        'Tres hermanos vuelven al pueblo de su infancia para vender la casa familiar.'),
    ('Ruta de invierno',  118, '12',
        'Una conductora de quitanieves queda aislada en un puerto de montaña.'),
    ('La casa del faro',   96, 'TP',
        'Una niña descubre que el farero de su isla guarda un secreto.'),
    ('L''Atalante',        89, 'TP',
        'Clásico francés de 1934 en copia restaurada. Sesión de cineforum.'),
    ('Código rojo',       131, '16',
        'Una analista de un hospital detecta un error que nadie quiere ver.'),
    ('Mareas',             92, '7',
        NULL);                                     -- SIN SINOPSIS

-- butacas_libres = aforo - entradas vendidas (cuadra con los datos de abajo)
INSERT INTO sesion (pelicula_id, sala_id, inicio, precio, butacas_libres) VALUES
    (1, 1, '2026-11-06 18:00', 7.90, 115),   -- 1
    (1, 1, '2026-11-06 21:00', 7.90, 120),   -- 2
    (2, 2, '2026-11-06 19:30', 7.90,  79),   -- 3
    (3, 3, '2026-11-07 17:00', 6.50,  40),   -- 4  sin ventas
    (4, 4, '2026-11-07 20:00', 9.00,   1),   -- 5  UNA butaca libre
    (4, 4, '2026-11-08 20:00', 9.00,   0),   -- 6  agotada
    (5, 2, '2026-11-08 22:15', 7.90,  79),   -- 7
    (6, 3, '2026-11-09 12:00', 4.50,  39);   -- 8  sesion matinal

INSERT INTO cliente (dni, nombre, apellidos, correo, socio, alta) VALUES
    ('11111111H', 'Laura',  'Gómez Prieto',   'laura.gomez@correo.es',  'SOC-001', '2025-09-14'),
    ('22222222J', 'Andrés', 'Molina Sáez',    NULL,                     NULL,      '2025-10-02'),  -- SIN CORREO
    ('33333333P', 'Nerea',  'D''Amico Vidal', 'nerea.damico@correo.es', NULL,      '2026-01-20'),  -- APOSTROFO
    ('44444444A', 'Laura',  'Gómez Prieto',   'lgomez.p@correo.es',     'SOC-002', '2026-03-03'),  -- HOMONIMA
    ('55555555K', 'Óscar',  'Peña Ibarra',    'oscar.pena@correo.es',   NULL,      '2026-05-11'),  -- SIN COMPRAS
    ('66666666Q', 'Irene',  'Castaño Ruiz',   'irene.castano@correo.es','SOC-003', '2026-06-30');

INSERT INTO compra (cliente_id, momento) VALUES
    (1, '2026-11-02 10:15'),   -- 1
    (2, '2026-11-02 18:40'),   -- 2
    (3, '2026-11-03 09:05'),   -- 3  dos sesiones distintas
    (4, '2026-11-03 12:30'),   -- 4
    (6, '2026-11-04 20:00'),   -- 5  agota la sesion 6
    (1, '2026-11-05 11:00'),   -- 6  ANULADA: sin entradas
    (6, '2026-11-05 17:20');   -- 7

INSERT INTO entrada (compra_id, sesion_id, fila, butaca, precio) VALUES
    (1, 1,  5,  7, 7.90), (1, 1,  5,  8, 7.90),
    (2, 3,  3,  1, 7.90),
    (3, 5,  1,  1, 9.00), (3, 5,  1,  2, 9.00), (3, 7,  8, 10, 7.90),
    (4, 5,  1,  3, 9.00),
    (5, 6,  1,  1, 9.00), (5, 6,  1,  2, 9.00), (5, 6,  1,  3, 9.00), (5, 6,  1,  4, 9.00),
    (7, 1, 10,  1, 7.90), (7, 1, 10,  2, 7.90), (7, 1, 10,  3, 7.90),
    (7, 8,  2,  5, 4.50);

ANALYZE sala, pelicula, sesion, cliente, compra, entrada;
