-- =====================================================================
-- VetCare - Exportar los datos actuales a un script
--
-- Dónde: en el PC que YA TIENE los datos.
-- Cómo:  en SQL Developer, conectado como VETCARE, abra este archivo
--        y ejecútelo con F5 (Ejecutar script, NO F9).
-- Resultado: se crea el archivo  C:\Users\Public\04_mis_datos.sql
--        Ese archivo se lleva al otro PC y se ejecuta allá (ver abajo).
--
-- El archivo generado:
--   1. borra los datos que haya en el otro PC (roles, admin, etc.)
--   2. inserta todos los datos de este PC con los mismos ID
--   3. ajusta las secuencias para que los próximos ID no se repitan
-- =====================================================================
SET DEFINE OFF
SET FEEDBACK OFF
SET VERIFY OFF
SET SERVEROUTPUT OFF
SET HEADING OFF
SET PAGESIZE 0
SET LINESIZE 4000
SET TRIMSPOOL ON
ALTER SESSION SET NLS_DATE_FORMAT = 'YYYY-MM-DD HH24:MI:SS';
ALTER SESSION SET NLS_TIMESTAMP_FORMAT = 'YYYY-MM-DD HH24:MI:SS.FF';
ALTER SESSION SET NLS_NUMERIC_CHARACTERS = '.,';

SPOOL C:\Users\Public\04_mis_datos.sql

SELECT q'[
-- =====================================================================
-- VetCare - Datos exportados con 03_exportar_datos.sql
-- Ejecutar en el otro PC, en SQL Developer conectado como VETCARE, con F5
-- ATENCIÓN: borra los datos que ya tenga ese PC y pone estos
-- =====================================================================
SET DEFINE OFF
ALTER SESSION SET NLS_DATE_FORMAT = 'YYYY-MM-DD HH24:MI:SS';
ALTER SESSION SET NLS_TIMESTAMP_FORMAT = 'YYYY-MM-DD HH24:MI:SS.FF';
ALTER SESSION SET NLS_NUMERIC_CHARACTERS = '.,';

-- 1. Borrar los datos actuales (de hijas a padres)
DELETE FROM tbitacora;
DELETE FROM tMascota_vacuna;
DELETE FROM tmedicamento;
DELETE FROM tratamiento;
DELETE FROM tdiagnostico;
DELETE FROM tdetalle_historia;
DELETE FROM cita;
DELETE FROM tenfermedad;
DELETE FROM Vacuna;
DELETE FROM tveterinario;
DELETE FROM espec_veterinario;
DELETE FROM thistoria_clinica;
DELETE FROM tmascota;
DELETE FROM Cliente;
DELETE FROM traza;
DELETE FROM tespecie;
DELETE FROM Tuser;
DELETE FROM tRol;

-- 2. Insertar los datos (de padres a hijas)
]' FROM dual;

SET SQLFORMAT INSERT
SELECT * FROM tRol ORDER BY 1;
SELECT * FROM Tuser ORDER BY 1;
SELECT * FROM tespecie ORDER BY 1;
SELECT * FROM traza ORDER BY 1;
SELECT * FROM Cliente ORDER BY 1;
SELECT * FROM tmascota ORDER BY 1;
SELECT * FROM thistoria_clinica ORDER BY 1;
SELECT * FROM espec_veterinario ORDER BY 1;
SELECT * FROM tveterinario ORDER BY 1;
SELECT * FROM Vacuna ORDER BY 1;
SELECT * FROM tenfermedad ORDER BY 1;
SELECT * FROM cita ORDER BY 1;
SELECT * FROM tdetalle_historia ORDER BY 1;
SELECT * FROM tdiagnostico ORDER BY 1;
SELECT * FROM tratamiento ORDER BY 1;
SELECT * FROM tmedicamento ORDER BY 1;
SELECT * FROM tMascota_vacuna ORDER BY 1;
SELECT * FROM tbitacora ORDER BY 1;
SET SQLFORMAT DEFAULT

SELECT q'[

-- 3. Ajustar las secuencias para que sigan después del ID más alto
DECLARE
    PROCEDURE ajustar(p_seq VARCHAR2, p_tabla VARCHAR2, p_col VARCHAR2) IS
        v_sig NUMBER;
    BEGIN
        EXECUTE IMMEDIATE 'SELECT NVL(MAX(' || p_col || '), 0) + 1 FROM ' || p_tabla INTO v_sig;
        EXECUTE IMMEDIATE 'ALTER SEQUENCE ' || p_seq || ' RESTART START WITH ' || v_sig;
    END;
BEGIN
    ajustar('trol_idrol_SEQ',                 'tRol',              'idrol');
    ajustar('tuser_iduser_SEQ',               'Tuser',             'iduser');
    ajustar('tespecie_id_especie_SEQ',        'tespecie',          'id_especie');
    ajustar('traza_id_raza_SEQ',              'traza',             'id_raza');
    ajustar('Cliente_id_cliente_SEQ',         'Cliente',           'id_cliente');
    ajustar('tanimal_id_mascota_SEQ',         'tmascota',          'id_mascota');
    ajustar('thistoria_clinica_id_histoclin', 'thistoria_clinica', 'id_histoclinica');
    ajustar('espec_veterinario_idespec_vete', 'espec_veterinario', 'idespec_veteri');
    ajustar('tveterinario_id_veteri_SEQ',     'tveterinario',      'id_veteri');
    ajustar('Vacuna_id_vacuna_SEQ',           'Vacuna',            'id_vacuna');
    ajustar('tenfermedad_id_enfermedad_SEQ',  'tenfermedad',       'id_enfermedad');
    ajustar('cita_id_cita_SEQ',               'cita',              'id_cita');
    ajustar('tdetalle_historia_id_detahisto', 'tdetalle_historia', 'id_detahistoria');
    ajustar('tdiagnostico_id_diagnostico',    'tdiagnostico',      'id_diagnostico');
    ajustar('tratamiento_id_tratamiento_SEQ', 'tratamiento',       'id_tratamiento');
    ajustar('tmedicamento_id_medicamento',    'tmedicamento',      'id_medicamento');
    ajustar('tMascota_vacuna_id_mascota_vac', 'tMascota_vacuna',   'id_mascota_vacuna');
    ajustar('tbitacora_idbitacora_SEQ',       'tbitacora',         'idbitacora');
END;]' || CHR(10) || '/' || CHR(10) || CHR(10) || 'COMMIT;' FROM dual;

SPOOL OFF
SET FEEDBACK ON
SET HEADING ON
SET PAGESIZE 50
PROMPT Listo: se creó C:\Users\Public\04_mis_datos.sql
