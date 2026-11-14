CREATE TABLE usuarios (
    codigo VARCHAR(40) PRIMARY KEY,
    nombres VARCHAR(100) NOT NULL CHECK (length(trim(nombres)) > 0),
    apellidos VARCHAR(100) NOT NULL CHECK (length(trim(apellidos)) > 0),
    correo VARCHAR(254) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL
        CHECK (password_hash ~ '^\$2[aby]\$[0-9]{2}\$'),
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    correo_verificado BOOLEAN NOT NULL DEFAULT FALSE,
    autenticador_vinculado BOOLEAN NOT NULL DEFAULT FALSE,
    CHECK (length(trim(codigo)) > 0)
);
CREATE UNIQUE INDEX uq_usuarios_codigo_ci ON usuarios (lower(codigo));
CREATE UNIQUE INDEX uq_usuarios_correo_ci ON usuarios (lower(correo));

CREATE TABLE estudiantes (
    codigo VARCHAR(40) PRIMARY KEY REFERENCES usuarios(codigo) ON DELETE RESTRICT,
    programa_academico VARCHAR(150) NOT NULL CHECK (length(trim(programa_academico)) > 0),
    semestre VARCHAR(30) NOT NULL CHECK (length(trim(semestre)) > 0),
    codigo_programa VARCHAR(40) NOT NULL CHECK (length(trim(codigo_programa)) > 0)
);

CREATE TABLE docentes (
    codigo VARCHAR(40) PRIMARY KEY REFERENCES usuarios(codigo) ON DELETE RESTRICT,
    codigo_docente VARCHAR(40) NOT NULL UNIQUE CHECK (length(trim(codigo_docente)) > 0),
    profesion VARCHAR(120) NOT NULL CHECK (length(trim(profesion)) > 0),
    departamento VARCHAR(120) NOT NULL CHECK (length(trim(departamento)) > 0)
);
CREATE UNIQUE INDEX uq_docentes_codigo_docente_ci ON docentes (lower(codigo_docente));

CREATE TABLE administradores (
    codigo VARCHAR(40) PRIMARY KEY REFERENCES usuarios(codigo) ON DELETE RESTRICT,
    codigo_administrador VARCHAR(40) NOT NULL UNIQUE
        CHECK (length(trim(codigo_administrador)) > 0),
    nivel_acceso VARCHAR(30) NOT NULL CHECK (length(trim(nivel_acceso)) > 0)
);
CREATE UNIQUE INDEX uq_administradores_codigo_ci ON administradores (lower(codigo_administrador));

CREATE TABLE asignaturas (
    codigo VARCHAR(40) PRIMARY KEY CHECK (length(trim(codigo)) > 0),
    nombre VARCHAR(150) NOT NULL CHECK (length(trim(nombre)) > 0),
    descripcion VARCHAR(1000),
    docente_codigo VARCHAR(40) NOT NULL REFERENCES docentes(codigo_docente) ON DELETE RESTRICT,
    estado BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE UNIQUE INDEX uq_asignaturas_codigo_ci ON asignaturas (lower(codigo));
CREATE INDEX ix_asignaturas_docente ON asignaturas (docente_codigo);

CREATE FUNCTION asisu_validar_docente_activo_asignatura() RETURNS trigger AS $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM docentes d JOIN usuarios u ON u.codigo = d.codigo
        WHERE d.codigo_docente = NEW.docente_codigo AND u.estado
    ) THEN
        RAISE EXCEPTION 'La asignatura requiere un docente existente y activo';
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;
CREATE TRIGGER tr_asignaturas_docente_activo
    BEFORE INSERT ON asignaturas
    FOR EACH ROW EXECUTE FUNCTION asisu_validar_docente_activo_asignatura();

CREATE TABLE grupos (
    codigo VARCHAR(40) PRIMARY KEY CHECK (length(trim(codigo)) > 0),
    nombre VARCHAR(120) NOT NULL CHECK (length(trim(nombre)) > 0),
    horario VARCHAR(150) NOT NULL CHECK (length(trim(horario)) > 0),
    asignatura_codigo VARCHAR(40) NOT NULL REFERENCES asignaturas(codigo) ON DELETE RESTRICT,
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_grupos_codigo_asignatura UNIQUE (codigo, asignatura_codigo)
);
CREATE UNIQUE INDEX uq_grupos_codigo_ci ON grupos (lower(codigo));
CREATE INDEX ix_grupos_asignatura ON grupos (asignatura_codigo);

CREATE FUNCTION asisu_validar_docente_activo_grupo() RETURNS trigger AS $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM asignaturas a
        JOIN docentes d ON d.codigo_docente = a.docente_codigo
        JOIN usuarios u ON u.codigo = d.codigo
        WHERE a.codigo = NEW.asignatura_codigo AND u.estado
    ) THEN
        RAISE EXCEPTION 'El grupo requiere una asignatura de un docente existente y activo';
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;
CREATE TRIGGER tr_grupos_docente_activo
    BEFORE INSERT ON grupos
    FOR EACH ROW EXECUTE FUNCTION asisu_validar_docente_activo_grupo();

CREATE TABLE inscripciones (
    codigo VARCHAR(40) PRIMARY KEY CHECK (length(trim(codigo)) > 0),
    estudiante_codigo VARCHAR(40) NOT NULL REFERENCES estudiantes(codigo) ON DELETE RESTRICT,
    asignatura_codigo VARCHAR(40) NOT NULL REFERENCES asignaturas(codigo) ON DELETE RESTRICT,
    grupo_codigo VARCHAR(40) NOT NULL,
    fecha_inscripcion DATE NOT NULL,
    metodo_inscripcion VARCHAR(60) NOT NULL CHECK (length(trim(metodo_inscripcion)) > 0),
    estado VARCHAR(20) NOT NULL DEFAULT 'Activa' CHECK (estado IN ('Activa', 'Cancelada')),
    CONSTRAINT fk_inscripciones_grupo_asignatura
        FOREIGN KEY (grupo_codigo, asignatura_codigo)
        REFERENCES grupos (codigo, asignatura_codigo) ON DELETE RESTRICT,
    CONSTRAINT uq_inscripciones_estudiante_grupo UNIQUE (estudiante_codigo, grupo_codigo)
);
CREATE UNIQUE INDEX uq_inscripciones_codigo_ci ON inscripciones (lower(codigo));
CREATE INDEX ix_inscripciones_asignatura ON inscripciones (asignatura_codigo);
CREATE INDEX ix_inscripciones_grupo ON inscripciones (grupo_codigo);

CREATE FUNCTION asisu_validar_estudiante_activo_inscripcion() RETURNS trigger AS $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM estudiantes e JOIN usuarios u ON u.codigo = e.codigo
        WHERE e.codigo = NEW.estudiante_codigo AND u.estado
    ) THEN
        RAISE EXCEPTION 'La inscripcion requiere un estudiante existente y activo';
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;
CREATE TRIGGER tr_inscripciones_estudiante_activo
    BEFORE INSERT ON inscripciones
    FOR EACH ROW EXECUTE FUNCTION asisu_validar_estudiante_activo_inscripcion();

CREATE TABLE sesiones (
    codigo VARCHAR(40) PRIMARY KEY CHECK (length(trim(codigo)) > 0),
    asignatura_codigo VARCHAR(40) NOT NULL REFERENCES asignaturas(codigo) ON DELETE RESTRICT,
    grupo_codigo VARCHAR(40) NOT NULL,
    fecha DATE NOT NULL,
    hora_inicio TIME NOT NULL,
    hora_fin TIME NOT NULL,
    tema VARCHAR(300) NOT NULL CHECK (length(trim(tema)) > 0),
    estado VARCHAR(20) NOT NULL DEFAULT 'Programada'
        CHECK (estado IN ('Programada', 'En curso', 'Finalizada', 'Cancelada')),
    CONSTRAINT ck_sesiones_horario CHECK (hora_fin > hora_inicio),
    CONSTRAINT fk_sesiones_grupo_asignatura
        FOREIGN KEY (grupo_codigo, asignatura_codigo)
        REFERENCES grupos (codigo, asignatura_codigo) ON DELETE RESTRICT,
    CONSTRAINT uq_sesiones_codigo_grupo UNIQUE (codigo, grupo_codigo),
    CONSTRAINT uq_sesiones_codigo_grupo_fecha UNIQUE (codigo, grupo_codigo, fecha)
);
CREATE UNIQUE INDEX uq_sesiones_codigo_ci ON sesiones (lower(codigo));
CREATE INDEX ix_sesiones_grupo_fecha ON sesiones (grupo_codigo, fecha);

CREATE FUNCTION asisu_validar_sesion_activa() RETURNS trigger AS $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM asignaturas a
        JOIN grupos g ON g.codigo = NEW.grupo_codigo
                     AND g.asignatura_codigo = a.codigo
        JOIN docentes d ON d.codigo_docente = a.docente_codigo
        JOIN usuarios u ON u.codigo = d.codigo
        WHERE a.codigo = NEW.asignatura_codigo
          AND a.estado AND g.estado AND u.estado
    ) THEN
        RAISE EXCEPTION 'La sesion requiere asignatura y grupo propios, existentes y activos';
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;
CREATE TRIGGER tr_sesiones_relaciones_activas
    BEFORE INSERT ON sesiones
    FOR EACH ROW EXECUTE FUNCTION asisu_validar_sesion_activa();

CREATE TABLE asistencias (
    codigo VARCHAR(40) PRIMARY KEY CHECK (length(trim(codigo)) > 0),
    estudiante_codigo VARCHAR(40) NOT NULL REFERENCES estudiantes(codigo) ON DELETE RESTRICT,
    sesion_codigo VARCHAR(40) NOT NULL,
    grupo_codigo VARCHAR(40) NOT NULL,
    fecha DATE NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'Pendiente'
        CHECK (estado IN ('Presente', 'Ausente', 'Tarde', 'Pendiente')),
    observacion VARCHAR(1000) DEFAULT 'Sin observaciones',
    CONSTRAINT fk_asistencias_inscripcion
        FOREIGN KEY (estudiante_codigo, grupo_codigo)
        REFERENCES inscripciones (estudiante_codigo, grupo_codigo) ON DELETE RESTRICT,
    CONSTRAINT fk_asistencias_sesion_grupo
        FOREIGN KEY (sesion_codigo, grupo_codigo, fecha)
        REFERENCES sesiones (codigo, grupo_codigo, fecha) ON DELETE RESTRICT,
    CONSTRAINT uq_asistencias_estudiante_sesion UNIQUE (estudiante_codigo, sesion_codigo)
);
CREATE UNIQUE INDEX uq_asistencias_codigo_ci ON asistencias (lower(codigo));
CREATE INDEX ix_asistencias_sesion ON asistencias (sesion_codigo);

CREATE FUNCTION asisu_validar_inscripcion_activa_asistencia() RETURNS trigger AS $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM inscripciones i
        WHERE i.estudiante_codigo = NEW.estudiante_codigo
          AND i.grupo_codigo = NEW.grupo_codigo
          AND i.estado = 'Activa'
    ) THEN
        RAISE EXCEPTION 'La asistencia requiere una inscripcion activa en el grupo de la sesion';
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;
CREATE TRIGGER tr_asistencias_inscripcion_activa
    BEFORE INSERT ON asistencias
    FOR EACH ROW EXECUTE FUNCTION asisu_validar_inscripcion_activa_asistencia();
