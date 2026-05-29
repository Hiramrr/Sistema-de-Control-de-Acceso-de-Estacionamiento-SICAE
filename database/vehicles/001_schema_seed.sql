CREATE TABLE IF NOT EXISTS marcas (
  id_marca INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(80) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS modelos (
  id_modelo INT AUTO_INCREMENT PRIMARY KEY,
  id_marca INT NOT NULL,
  nombre VARCHAR(80) NOT NULL,
  CONSTRAINT fk_modelos_marcas FOREIGN KEY (id_marca) REFERENCES marcas(id_marca),
  CONSTRAINT ux_modelo_marca UNIQUE (id_marca, nombre)
);

CREATE TABLE IF NOT EXISTS vehiculos (
  id_vehiculo INT AUTO_INCREMENT PRIMARY KEY,
  id_usuario INT NOT NULL,
  id_modelo INT NOT NULL,
  placa VARCHAR(15) NOT NULL,
  color VARCHAR(40) NOT NULL,
  anio INT NOT NULL,
  descripcion VARCHAR(255),
  activo BOOLEAN NOT NULL DEFAULT TRUE,
  creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  actualizado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_vehiculos_modelos FOREIGN KEY (id_modelo) REFERENCES modelos(id_modelo),
  CONSTRAINT ux_vehiculos_placa UNIQUE (placa)
);

INSERT IGNORE INTO marcas (id_marca, nombre) VALUES
  (1, 'Nissan'),
  (2, 'Toyota'),
  (3, 'Volkswagen'),
  (4, 'Chevrolet'),
  (5, 'Mazda');

INSERT IGNORE INTO modelos (id_modelo, id_marca, nombre) VALUES
  (1, 1, 'Versa'),
  (2, 1, 'Sentra'),
  (3, 2, 'Corolla'),
  (4, 3, 'Jetta'),
  (5, 4, 'Aveo'),
  (6, 5, 'Mazda 3');
