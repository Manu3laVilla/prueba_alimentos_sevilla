INSERT INTO solicitudes (titulo, descripcion, area, estado, prioridad, creador_id, creado_en, actualizado_en)
VALUES (
    'Error de facturación',
    'Los clientes no pueden descargar sus facturas desde el portal',
    'TECNOLOGIA',
    'PENDIENTE',
    'ALTA',
    (SELECT id FROM usuarios ORDER BY id LIMIT 1),
    '2025-03-01T09:00:00Z',
    '2025-03-01T09:00:00Z'
);

INSERT INTO solicitudes (titulo, descripcion, area, estado, prioridad, creador_id, creado_en, actualizado_en)
VALUES (
    'Conciliación mensual de gastos',
    'Necesitamos revisar los movimientos del mes anterior antes del cierre contable',
    'FINANZAS',
    'EN_CURSO',
    'MEDIA',
    (SELECT id FROM usuarios ORDER BY id LIMIT 1),
    '2025-03-02T10:15:00Z',
    '2025-03-05T14:30:00Z'
);

INSERT INTO solicitudes (titulo, descripcion, area, estado, prioridad, creador_id, creado_en, actualizado_en)
VALUES (
    'Actualización de manual de onboarding',
    'El material de bienvenida para nuevas personas sigue mencionando políticas antiguas',
    'RECURSOS_HUMANOS',
    'RESUELTA',
    'BAJA',
    (SELECT id FROM usuarios ORDER BY id LIMIT 1),
    '2025-02-10T08:00:00Z',
    '2025-02-20T16:45:00Z'
);

INSERT INTO solicitudes (titulo, descripcion, area, estado, prioridad, creador_id, creado_en, actualizado_en)
VALUES (
    'Retraso en envíos del almacén norte',
    'Varios pedidos de prueba no salieron a tiempo en la semana pasada',
    'OPERACIONES',
    'PENDIENTE',
    'BAJA',
    (SELECT id FROM usuarios ORDER BY id LIMIT 1),
    '2025-03-03T11:20:00Z',
    '2025-03-03T11:20:00Z'
);

INSERT INTO solicitudes (titulo, descripcion, area, estado, prioridad, creador_id, creado_en, actualizado_en)
VALUES (
    'Validación de informe trimestral',
    'El informe simulado del Q1 requiere aprobación antes de compartirlo internamente',
    'FINANZAS',
    'RESUELTA',
    'ALTA',
    (SELECT id FROM usuarios ORDER BY id LIMIT 1),
    '2025-01-15T07:30:00Z',
    '2025-02-01T12:00:00Z'
);

INSERT INTO solicitudes (titulo, descripcion, area, estado, prioridad, creador_id, creado_en, actualizado_en)
VALUES (
    'Capacitación en herramientas internas',
    'Programar una sesión ficticia para el equipo sobre el uso del portal de autoservicio',
    'RECURSOS_HUMANOS',
    'EN_CURSO',
    'MEDIA',
    (SELECT id FROM usuarios ORDER BY id LIMIT 1),
    '2025-03-04T13:00:00Z',
    '2025-03-06T09:10:00Z'
);