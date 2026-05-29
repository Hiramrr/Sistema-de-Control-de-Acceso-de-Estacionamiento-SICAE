CREATE TABLE IF NOT EXISTS roles (
  id_rol SERIAL PRIMARY KEY,
  nombre VARCHAR(40) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS tipos_usuario (
  id_tipo_usuario SERIAL PRIMARY KEY,
  nombre VARCHAR(60) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS programas_educativos (
  id_programa_educativo SERIAL PRIMARY KEY,
  nombre VARCHAR(120) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS usuarios (
  id_usuario SERIAL PRIMARY KEY,
  id_rol INT NOT NULL REFERENCES roles(id_rol),
  id_tipo_usuario INT NOT NULL REFERENCES tipos_usuario(id_tipo_usuario),
  id_programa_educativo INT NOT NULL REFERENCES programas_educativos(id_programa_educativo),
  nombre VARCHAR(80) NOT NULL,
  apellido_paterno VARCHAR(80) NOT NULL,
  apellido_materno VARCHAR(80),
  usuario VARCHAR(50) NOT NULL,
  password_hash VARCHAR(120) NOT NULL,
  correo VARCHAR(120) NOT NULL,
  telefono VARCHAR(20) NOT NULL,
  clave_usuario VARCHAR(20) NOT NULL,
  activo BOOLEAN NOT NULL DEFAULT TRUE,
  creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  actualizado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_usuarios_usuario_lower ON usuarios (LOWER(usuario));
CREATE UNIQUE INDEX IF NOT EXISTS ux_usuarios_correo_lower ON usuarios (LOWER(correo));
CREATE UNIQUE INDEX IF NOT EXISTS ux_usuarios_clave_usuario ON usuarios (clave_usuario);

INSERT INTO roles (id_rol, nombre) VALUES
  (1, 'ADMINISTRADOR'),
  (2, 'USUARIO')
ON CONFLICT (id_rol) DO NOTHING;

INSERT INTO tipos_usuario (id_tipo_usuario, nombre) VALUES
  (1, 'DOCENTE'),
  (2, 'ESTUDIANTE'),
  (3, 'ADMINISTRATIVO')
ON CONFLICT (id_tipo_usuario) DO NOTHING;

INSERT INTO programas_educativos (id_programa_educativo, nombre) VALUES
  (1, 'Ingenieria en Sistemas y Tecnologias de la Informacion'),
  (2, 'Estadistica'),
  (3, 'Redes y Servicios de Computo')
ON CONFLICT (id_programa_educativo) DO NOTHING;

INSERT INTO usuarios (
  id_usuario,
  id_rol,
  id_tipo_usuario,
  id_programa_educativo,
  nombre,
  apellido_paterno,
  apellido_materno,
  usuario,
  password_hash,
  correo,
  telefono,
  clave_usuario,
  activo
) VALUES (
  1,
  1,
  3,
  1,
  'Administrador',
  'SICAE',
  'Demo',
  'admin',
  'TEMP:admin123',
  'admin@sicae.local',
  '2280000000',
  'ADM-001',
  TRUE
)
ON CONFLICT (id_usuario) DO NOTHING;

SELECT SETVAL('usuarios_id_usuario_seq', GREATEST((SELECT MAX(id_usuario) FROM usuarios), 1));
