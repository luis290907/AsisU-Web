-- Agrega la tabla de administrador en bases donde V1 ya se aplicó
-- antes de que esta entidad estuviera incluida en el esquema.
CREATE TABLE IF NOT EXISTS administradores (
    codigo VARCHAR(40) PRIMARY KEY
        REFERENCES usuarios(codigo) ON DELETE RESTRICT,
    codigo_administrador VARCHAR(40) NOT NULL UNIQUE
        CHECK (length(trim(codigo_administrador)) > 0),
    nivel_acceso VARCHAR(30) NOT NULL
        CHECK (length(trim(nivel_acceso)) > 0)
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_administradores_codigo_ci
    ON administradores (lower(codigo_administrador));
