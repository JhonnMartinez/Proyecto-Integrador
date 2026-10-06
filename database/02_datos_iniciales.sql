-- =========================================================
-- VetCare - Datos iniciales
-- Ejecutar como usuario VETCARE, después de 01_create_tables.sql
-- =========================================================

-- Roles del sistema (el ID lo asigna la secuencia automáticamente)
INSERT INTO tRol (nomrol, descrol)
VALUES ('ADMINISTRADOR', 'Configura el sistema, gestiona usuarios y consulta la bitácora');

INSERT INTO tRol (nomrol, descrol)
VALUES ('VETERINARIO', 'Registra historias clínicas, diagnósticos, tratamientos y vacunas');

INSERT INTO tRol (nomrol, descrol)
VALUES ('RECEPCIONISTA', 'Registra clientes y mascotas, y gestiona la agenda de citas');

COMMIT;

-- Usuario administrador inicial
-- Contraseña: Adminvetcare  (hash generado con PasswordUtil)
INSERT INTO Tuser (nomuser, apelluser, fecha_naci, edad_user, idrol, estado, password, username)
VALUES (
    'Administrador',
    'VetCare',
    DATE '1990-01-01',
    TRUNC(MONTHS_BETWEEN(SYSDATE, DATE '1990-01-01') / 12),
    (SELECT idrol FROM tRol WHERE nomrol = 'ADMINISTRADOR'),
    'ACTIVO',
    '210000:ryLmSi+6S46jfS5a0S/Oaw==:6SBLYdg5MPE3Ojc001oUDPQxiusVZI8CATxR7cmLu9M=',
    'admin'
);

COMMIT;