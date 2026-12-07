CREATE DATABASE IF NOT EXISTS reino_duelistas CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE reino_duelistas;

CREATE TABLE IF NOT EXISTS proveedor (
    id INT AUTO_INCREMENT PRIMARY KEY,
    rut VARCHAR(20) NOT NULL UNIQUE,
    nombre_completo VARCHAR(120) NOT NULL,
    correo VARCHAR(120) NOT NULL,
    telefono VARCHAR(9) NOT NULL
);

CREATE TABLE IF NOT EXISTS carta_coleccionable (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_tipo INT NOT NULL,
    codigo_sku VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(120) NOT NULL,
    franquicia VARCHAR(30) NOT NULL,
    idioma VARCHAR(30) NOT NULL,
    precio_base DOUBLE NOT NULL,
    estado VARCHAR(30) NOT NULL,
    porcentaje_descuento DOUBLE NOT NULL DEFAULT 0,
    id_proveedor INT NOT NULL,
    condicion_fisica VARCHAR(30) NULL,
    acabado VARCHAR(30) NULL,
    formato VARCHAR(40) NULL,
    cantidad_cartas INT NULL,
    empresa_certificadora VARCHAR(30) NULL,
    calificacion INT NULL,
    CONSTRAINT fk_carta_proveedor FOREIGN KEY (id_proveedor) REFERENCES proveedor(id)
);

-- 1. Proveedores de ejemplo
INSERT INTO proveedor (rut, nombre_completo, correo, telefono) VALUES
('16.782.341-9', 'Camila Soto Fuenzalida', 'camila.soto@dueloscl.cl', '984512309'),
('14.290.815-K', 'Tomás Herrera Lagos', 'therrera@cartasur.cl', '972198432'),
('19.334.512-3', 'Valentina Rojas Pino', 'vrojas@holoarena.cl', '965482107');

-- 2. Cartas y productos de ejemplo (los 3 tipos, distintos estados y descuentos)
INSERT INTO carta_coleccionable (
    id_tipo, codigo_sku, nombre, franquicia, idioma, precio_base, estado,
    porcentaje_descuento, id_proveedor, condicion_fisica, acabado,
    formato, cantidad_cartas, empresa_certificadora, calificacion
) VALUES
-- Tipo 1: Carta Individual
(1, 'YGO-0001', 'Dragón Blanco de Ojos Azules', 'Yu-Gi-Oh!', 'Español',
 18000, 'En revisión', 0, 1, 'Casi nueva', 'Full Art',
 NULL, NULL, NULL, NULL),

(1, 'YGO-0002', 'Mago Oscuro Edición Clásica', 'Yu-Gi-Oh!', 'Inglés',
 12000, 'Disponible', 10, 1, 'Nueva', 'Especial',
 NULL, NULL, NULL, NULL),

(1, 'PKM-0003', 'Charizard Base Set', 'Pokémon', 'Inglés',
 45000, 'Reservada', 0, 2, 'Usada', 'Normal',
 NULL, NULL, NULL, NULL),

-- Tipo 2: Producto Sellado
(2, 'PKM-0101', 'Caja de Sobres Escarlata y Púrpura', 'Pokémon', 'Inglés',
 95000, 'Disponible', 5, 2, NULL, NULL,
 'Caja de sobres', 180, NULL, NULL),

(2, 'MAG-0102', 'Mazo Preconstruido Comandante', 'Magic', 'Español',
 32000, 'En revisión', 0, 3, NULL, NULL,
 'Mazo preconstruido', 100, NULL, NULL),

-- Tipo 3: Carta Gradeada
(3, 'MAG-0201', 'Loto Negro Coleccionista', 'Magic', 'Inglés',
 120000, 'Disponible', 0, 1, NULL, NULL,
 NULL, NULL, 'PSA', 9),

(3, 'PKM-0202', 'Pikachu Ilustración Promocional', 'Pokémon', 'Japonés',
 85000, 'Vendida', 0, 3, NULL, NULL,
 NULL, NULL, 'Beckett', 10);