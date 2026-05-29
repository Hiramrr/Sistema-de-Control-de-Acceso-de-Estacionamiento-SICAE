CREATE TABLE IF NOT EXISTS espacios (
  id_espacio INT AUTO_INCREMENT PRIMARY KEY,
  codigo VARCHAR(20) NOT NULL UNIQUE,
  ocupado BOOLEAN NOT NULL DEFAULT FALSE,
  activo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS movimientos (
  id_movimiento INT AUTO_INCREMENT PRIMARY KEY,
  id_usuario INT NOT NULL,
  clave_usuario VARCHAR(20) NOT NULL,
  id_vehiculo INT NOT NULL,
  placa VARCHAR(15) NOT NULL,
  id_espacio INT NOT NULL,
  tarifa_hora DECIMAL(10, 2) NOT NULL,
  tiempo_entrada DATETIME NOT NULL,
  tiempo_salida DATETIME NULL,
  minutos_estacionado INT NULL,
  horas_cobradas INT NULL,
  costo_total DECIMAL(10, 2) NULL,
  creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  actualizado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_movimientos_espacios FOREIGN KEY (id_espacio) REFERENCES espacios(id_espacio)
);

CREATE INDEX ix_movimientos_usuario_abierto ON movimientos (id_usuario, tiempo_salida);
CREATE INDEX ix_movimientos_placa_abierto ON movimientos (placa, tiempo_salida);

INSERT IGNORE INTO espacios (id_espacio, codigo, ocupado, activo) VALUES
  (1, 'A-01', FALSE, TRUE),
  (2, 'A-02', FALSE, TRUE),
  (3, 'A-03', FALSE, TRUE),
  (4, 'A-04', FALSE, TRUE),
  (5, 'A-05', FALSE, TRUE),
  (6, 'B-01', FALSE, TRUE),
  (7, 'B-02', FALSE, TRUE),
  (8, 'B-03', FALSE, TRUE),
  (9, 'B-04', FALSE, TRUE),
  (10, 'B-05', FALSE, TRUE);
