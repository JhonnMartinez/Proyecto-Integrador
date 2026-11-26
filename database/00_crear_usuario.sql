-- =========================================================
-- VetCare - Crea el usuario (esquema) VETCARE
-- Ejecutar como SYSTEM conectado a FREEPDB1, antes de 01_create_tables.sql
-- =========================================================
WHENEVER SQLERROR EXIT FAILURE

CREATE USER vetcare IDENTIFIED BY VetCare2026
    DEFAULT TABLESPACE users
    QUOTA UNLIMITED ON users;

GRANT CREATE SESSION, CREATE TABLE, CREATE SEQUENCE, CREATE TRIGGER,
      CREATE VIEW, CREATE PROCEDURE TO vetcare;

EXIT
