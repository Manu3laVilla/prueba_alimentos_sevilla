CREATE TABLE usuarios (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre TEXT NOT NULL CHECK (length(trim(nombre)) > 0),
    email TEXT NOT NULL UNIQUE CHECK (length(trim(email)) > 0),
    password_hash TEXT NOT NULL CHECK (length(password_hash) > 0)
);

CREATE TABLE solicitudes (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    titulo TEXT NOT NULL CHECK (length(trim(titulo)) BETWEEN 5 AND 120),
    descripcion TEXT NOT NULL CHECK (length(trim(descripcion)) BETWEEN 10 AND 2000),
    area TEXT NOT NULL CHECK (area IN ('TECNOLOGIA', 'FINANZAS', 'RECURSOS_HUMANOS', 'OPERACIONES')),
    estado TEXT NOT NULL CHECK (estado IN ('PENDIENTE', 'EN_CURSO', 'RESUELTA')),
    prioridad TEXT NOT NULL CHECK (prioridad IN ('BAJA', 'MEDIA', 'ALTA')),
    creador_id INTEGER NOT NULL,
    creado_en TEXT NOT NULL,
    actualizado_en TEXT NOT NULL,
    FOREIGN KEY (creador_id) REFERENCES usuarios (id)
);

CREATE INDEX idx_solicitudes_estado_prioridad_area ON solicitudes (estado, prioridad, area);

CREATE TABLE analisis_ia (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    solicitud_id INTEGER NOT NULL,
    categoria TEXT NOT NULL CHECK (length(trim(categoria)) > 0),
    area TEXT NOT NULL CHECK (area IN ('TECNOLOGIA', 'FINANZAS', 'RECURSOS_HUMANOS', 'OPERACIONES')),
    prioridad TEXT NOT NULL CHECK (prioridad IN ('BAJA', 'MEDIA', 'ALTA')),
    impacto TEXT NOT NULL CHECK (length(trim(impacto)) > 0),
    accion_recomendada TEXT NOT NULL CHECK (length(trim(accion_recomendada)) > 0),
    origen TEXT NOT NULL CHECK (origen = 'SIMULADO'),
    version_analizador TEXT NOT NULL CHECK (length(trim(version_analizador)) > 0),
    creado_en TEXT NOT NULL,
    FOREIGN KEY (solicitud_id) REFERENCES solicitudes (id) ON DELETE CASCADE
);

CREATE TABLE envios_notificacion (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    solicitud_id INTEGER NOT NULL,
    resultado TEXT NOT NULL CHECK (resultado IN ('RECIBIDA', 'FALLIDA')),
    notificacion_id TEXT,
    codigo_error TEXT,
    creado_en TEXT NOT NULL,
    FOREIGN KEY (solicitud_id) REFERENCES solicitudes (id) ON DELETE CASCADE
);