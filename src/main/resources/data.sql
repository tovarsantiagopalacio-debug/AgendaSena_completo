-- Ambientes de prueba
INSERT INTO ambientes (nombre, tipo, capacidad, activo) VALUES
('Sala 101', 'SALA', 30, true),
('Sala 102', 'SALA', 25, true),
('Laboratorio de Redes', 'LABORATORIO', 20, true),
('Auditorio Principal', 'AUDITORIO', 100, true),
('Laboratorio de IoT', 'LABORATORIO', 15, false),
('Sala 201', 'SALA', 35, true);

-- Instructores de prueba
INSERT INTO instructores (nombre) VALUES
('Carlos García'),
('María López'),
('Andrés Ramírez'),
('Diana Torres');

-- Reservas de prueba (fechas: 2026-06-23)
-- Reserva 1: Sala 101, Carlos, 8:00-10:00
INSERT INTO reservas (ambiente_id, instructor_id, fecha_hora_inicio, fecha_hora_fin, numero_aprendices, estado) VALUES
(1, 1, '2026-06-23 08:00:00', '2026-06-23 10:00:00', 25, 'ACTIVA');

-- Reserva 2: Sala 102, María, 10:00-12:00
INSERT INTO reservas (ambiente_id, instructor_id, fecha_hora_inicio, fecha_hora_fin, numero_aprendices, estado) VALUES
(2, 2, '2026-06-23 10:00:00', '2026-06-23 12:00:00', 20, 'ACTIVA');

-- Reserva 3: Auditorio, Andrés, 14:00-17:00
INSERT INTO reservas (ambiente_id, instructor_id, fecha_hora_inicio, fecha_hora_fin, numero_aprendices, estado) VALUES
(4, 3, '2026-06-23 14:00:00', '2026-06-23 17:00:00', 80, 'ACTIVA');

-- Reserva 4: Sala 101, Carlos, 13:00-14:00 (mismo ambiente, misma persona, sin solapar)
INSERT INTO reservas (ambiente_id, instructor_id, fecha_hora_inicio, fecha_hora_fin, numero_aprendices, estado) VALUES
(1, 1, '2026-06-23 13:00:00', '2026-06-23 14:00:00', 15, 'ACTIVA');

-- Reserva 5: Cancelada (para probar que no cuenta en solapamientos)
INSERT INTO reservas (ambiente_id, instructor_id, fecha_hora_inicio, fecha_hora_fin, numero_aprendices, estado) VALUES
(1, 2, '2026-06-23 08:00:00', '2026-06-23 10:00:00', 10, 'CANCELADA');
