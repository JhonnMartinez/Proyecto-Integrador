-- Generado por Oracle SQL Developer Data Modeler 24.3.1.351.0831
--   en:        2026-09-30 23:15:05 COT
--   sitio:      Oracle Database 21c
--   tipo:      Oracle Database 21c



-- predefined type, no DDL - MDSYS.SDO_GEOMETRY

-- predefined type, no DDL - XMLTYPE

CREATE TABLE cita 
    ( 
     id_cita     INTEGER  NOT NULL , 
     fecha_cita  DATE  NOT NULL , 
     motivo_cita VARCHAR2 (200)  NOT NULL , 
     estado      VARCHAR2 (100)  NOT NULL , 
     id_mascota  INTEGER  NOT NULL , 
     id_veteri   INTEGER  NOT NULL 
    ) 
;

ALTER TABLE cita 
    ADD CONSTRAINT cita_estado_CK 
    CHECK (estado IN ('ATENDIDA', 'CANCELADA', 'CONFIRMADA', 'EN_ATENCION', 'PROGRAMADA')) 
;

ALTER TABLE cita 
    ADD CONSTRAINT cita_PK PRIMARY KEY ( id_cita ) ;

CREATE TABLE Cliente 
    ( 
     id_cliente       INTEGER  NOT NULL , 
     num_documento    INTEGER  NOT NULL , 
     nombre_cliente   VARCHAR2 (40)  NOT NULL , 
     apellido_cliente VARCHAR2 (40)  NOT NULL , 
     tel_cliente      INTEGER  NOT NULL , 
     email            VARCHAR2 (100) , 
     direccion        VARCHAR2 (100)  NOT NULL 
    ) 
;

ALTER TABLE Cliente 
    ADD CONSTRAINT Cliente_PK PRIMARY KEY ( id_cliente ) ;

ALTER TABLE Cliente 
    ADD CONSTRAINT "Cliente.num_documento" UNIQUE ( num_documento ) ;

CREATE TABLE espec_veterinario 
    ( 
     idespec_veteri   INTEGER  NOT NULL , 
     desc_veteri      VARCHAR2 (300)  NOT NULL , 
     nom_especialidad VARCHAR2 (100)  NOT NULL 
    ) 
;

ALTER TABLE espec_veterinario 
    ADD CONSTRAINT espec_veterinario_PK PRIMARY KEY ( idespec_veteri ) ;

CREATE TABLE tbitacora 
    ( 
     idbitacora   INTEGER  NOT NULL , 
     descaccion   VARCHAR2 (300)  NOT NULL , 
     fecha_accion TIMESTAMP WITH LOCAL TIME ZONE  NOT NULL , 
     iduser       INTEGER  NOT NULL 
    ) 
;

ALTER TABLE tbitacora 
    ADD CONSTRAINT tbitacora_PK PRIMARY KEY ( idbitacora ) ;

CREATE TABLE tdetalle_historia 
    ( 
     id_detahistoria    INTEGER  NOT NULL , 
     fechadeta_historia DATE  NOT NULL , 
     descrdeta_historia VARCHAR2 (300) , 
     id_histoclinica    INTEGER  NOT NULL , 
     id_veteri          INTEGER  NOT NULL , 
     id_cita            INTEGER  NOT NULL , 
     cita_id_cita       INTEGER  NOT NULL 
    ) 
;

ALTER TABLE tdetalle_historia 
    ADD CONSTRAINT tdetalle_historia_PK PRIMARY KEY ( id_detahistoria ) ;

CREATE TABLE tdiagnostico 
    ( 
     id_diagnostico   INTEGER  NOT NULL , 
     fecha_diagnos    DATE  NOT NULL , 
     descr_diagnos    VARCHAR2 (500)  NOT NULL , 
     id_detahistoria  INTEGER  NOT NULL , 
     id_enfermedad    INTEGER  NOT NULL , 
     id_detahistoria1 INTEGER  NOT NULL 
    ) 
;

ALTER TABLE tdiagnostico 
    ADD CONSTRAINT tdiagnostico_PK PRIMARY KEY ( id_diagnostico ) ;

CREATE TABLE tenfermedad 
    ( 
     id_enfermedad   INTEGER  NOT NULL , 
     nom_enfermedad  VARCHAR2 (100)  NOT NULL , 
     desc_enfermedad VARCHAR2 (300)  NOT NULL 
    ) 
;

ALTER TABLE tenfermedad 
    ADD CONSTRAINT tenfermedad_PK PRIMARY KEY ( id_enfermedad ) ;

CREATE TABLE tespecie 
    ( 
     id_especie  INTEGER  NOT NULL , 
     nom_especie VARCHAR2 (30)  NOT NULL 
    ) 
;

ALTER TABLE tespecie 
    ADD CONSTRAINT tespecie_PK PRIMARY KEY ( id_especie ) ;

CREATE TABLE thistoria_clinica 
    ( 
     id_histoclinica INTEGER  NOT NULL , 
     fecha_inicio    DATE  NOT NULL , 
     fecha_ultimo    DATE  NOT NULL , 
     id_mascota      INTEGER  NOT NULL 
    ) 
;
CREATE UNIQUE INDEX thistoria_clinica__IDX ON thistoria_clinica 
    ( 
     id_mascota ASC 
    ) 
;

ALTER TABLE thistoria_clinica 
    ADD CONSTRAINT thistoria_clinica_PK PRIMARY KEY ( id_histoclinica ) ;

CREATE TABLE tmascota 
    ( 
     id_mascota         INTEGER  NOT NULL , 
     nom_mascota        VARCHAR2 (50)  NOT NULL , 
     edad_mascota       INTEGER  NOT NULL , 
     sexo_mascota       VARCHAR2 (20)  NOT NULL , 
     fechanaci_mascota  DATE  NOT NULL , 
     estadosani_mascota VARCHAR2 (300)  NOT NULL , 
     id_cliente         INTEGER  NOT NULL , 
     id_raza            INTEGER  NOT NULL 
    ) 
;

ALTER TABLE tmascota 
    ADD CONSTRAINT tmascotal_PK PRIMARY KEY ( id_mascota ) ;

CREATE TABLE tMascota_vacuna 
    ( 
     id_mascota_vacuna INTEGER  NOT NULL , 
     fecha_aplicacion  DATE  NOT NULL , 
     proxima_dosis     DATE  NOT NULL , 
     id_mascota        INTEGER  NOT NULL , 
     id_vacuna         INTEGER  NOT NULL , 
     id_veteri         INTEGER  NOT NULL 
    ) 
;

ALTER TABLE tMascota_vacuna 
    ADD CONSTRAINT tMascota_vacuna_PK PRIMARY KEY ( id_mascota_vacuna ) ;

CREATE TABLE tmedicamento 
    ( 
     id_medicamento    INTEGER  NOT NULL , 
     nom_medicamento   VARCHAR2 (100)  NOT NULL , 
     descr_medicamento VARCHAR2 (300)  NOT NULL , 
     dosis             VARCHAR2 (100) , 
     id_tratamiento    INTEGER  NOT NULL 
    ) 
;

ALTER TABLE tmedicamento 
    ADD CONSTRAINT tmedicamento_PK PRIMARY KEY ( id_medicamento ) ;

CREATE TABLE tratamiento 
    ( 
     id_tratamiento    INTEGER  NOT NULL , 
     fechainicio_trata DATE  NOT NULL , 
     fechafin_trata    DATE , 
     descr_trata       VARCHAR2 (500)  NOT NULL , 
     id_diagnostico    INTEGER  NOT NULL 
    ) 
;

ALTER TABLE tratamiento 
    ADD CONSTRAINT tratamiento_PK PRIMARY KEY ( id_tratamiento ) ;

CREATE TABLE traza 
    ( 
     id_raza    INTEGER  NOT NULL , 
     nom_raza   VARCHAR2 (100)  NOT NULL , 
     id_especie INTEGER  NOT NULL 
    ) 
;

ALTER TABLE traza 
    ADD CONSTRAINT traza_PK PRIMARY KEY ( id_raza ) ;

CREATE TABLE tRol 
    ( 
     idrol   INTEGER  NOT NULL , 
     nomrol  VARCHAR2 (100)  NOT NULL , 
     descrol VARCHAR2 (300)  NOT NULL 
    ) 
;

ALTER TABLE tRol 
    ADD CONSTRAINT tRol_PK PRIMARY KEY ( idrol ) ;

CREATE TABLE Tuser 
    ( 
     iduser                 INTEGER  NOT NULL , 
     nomuser                VARCHAR2 (50)  NOT NULL , 
     apelluser              VARCHAR2 (50)  NOT NULL , 
     fecha_naci             DATE  NOT NULL , 
     edad_user              INTEGER  NOT NULL , 
     idrol                  INTEGER  NOT NULL , 
     estado                 VARCHAR2 (10)  NOT NULL , 
     password               VARCHAR2 (100)  NOT NULL , 
     username               VARCHAR2 (50)  NOT NULL , 
     tveterinario_id_veteri INTEGER 
    ) 
;

ALTER TABLE Tuser 
    ADD 
    CHECK (estado IN ('ACTIVO', 'INACTIVO')) 
;
CREATE UNIQUE INDEX Tuser__IDX ON Tuser 
    ( 
     tveterinario_id_veteri ASC 
    ) 
;

ALTER TABLE Tuser 
    ADD CONSTRAINT Tuser_PK PRIMARY KEY ( iduser ) ;

ALTER TABLE Tuser 
    ADD CONSTRAINT Tuser_username_UN UNIQUE ( username ) ;

CREATE TABLE tveterinario 
    ( 
     id_veteri        INTEGER  NOT NULL , 
     nom_veteri       VARCHAR2 (300)  NOT NULL , 
     apell_veteri     VARCHAR2 (100)  NOT NULL , 
     fechanaci_veteri DATE  NOT NULL , 
     edad_veteri      INTEGER , 
     genero_veteri    VARCHAR2 (100)  NOT NULL , 
     tel_veteri       INTEGER  NOT NULL , 
     email_veteri     VARCHAR2 (100) , 
     direcci_veteri   VARCHAR2 (100) , 
     idespec_veteri   INTEGER  NOT NULL , 
     Tuser_iduser     INTEGER 
    ) 
;
CREATE UNIQUE INDEX tveterinario__IDX ON tveterinario 
    ( 
     Tuser_iduser ASC 
    ) 
;

ALTER TABLE tveterinario 
    ADD CONSTRAINT tveterinario_PK PRIMARY KEY ( id_veteri ) ;

CREATE TABLE Vacuna 
    ( 
     id_vacuna    INTEGER  NOT NULL , 
     nom_vacuna   VARCHAR2 (100)  NOT NULL , 
     descr_vacuna VARCHAR2 (200) 
    ) 
;

ALTER TABLE Vacuna 
    ADD CONSTRAINT Vacuna_PK PRIMARY KEY ( id_vacuna ) ;

ALTER TABLE tveterinario 
    ADD CONSTRAINT Accede FOREIGN KEY 
    ( 
     Tuser_iduser
    ) 
    REFERENCES Tuser 
    ( 
     iduser
    ) 
;

ALTER TABLE Tuser 
    ADD CONSTRAINT Accedev1 FOREIGN KEY 
    ( 
     tveterinario_id_veteri
    ) 
    REFERENCES tveterinario 
    ( 
     id_veteri
    ) 
;

ALTER TABLE cita 
    ADD CONSTRAINT Agenda FOREIGN KEY 
    ( 
     id_mascota
    ) 
    REFERENCES tmascota 
    ( 
     id_mascota
    ) 
;

ALTER TABLE tveterinario 
    ADD CONSTRAINT Agrupa FOREIGN KEY 
    ( 
     idespec_veteri
    ) 
    REFERENCES espec_veterinario 
    ( 
     idespec_veteri
    ) 
;

ALTER TABLE tMascota_vacuna 
    ADD CONSTRAINT Aplica FOREIGN KEY 
    ( 
     id_veteri
    ) 
    REFERENCES tveterinario 
    ( 
     id_veteri
    ) 
;

ALTER TABLE cita 
    ADD CONSTRAINT Atiende FOREIGN KEY 
    ( 
     id_veteri
    ) 
    REFERENCES tveterinario 
    ( 
     id_veteri
    ) 
;

ALTER TABLE Tuser 
    ADD CONSTRAINT Clasifica FOREIGN KEY 
    ( 
     idrol
    ) 
    REFERENCES tRol 
    ( 
     idrol
    ) 
;

ALTER TABLE traza 
    ADD CONSTRAINT Clasificav2 FOREIGN KEY 
    ( 
     id_especie
    ) 
    REFERENCES tespecie 
    ( 
     id_especie
    ) 
;

ALTER TABLE tdiagnostico 
    ADD CONSTRAINT Clasificav3 FOREIGN KEY 
    ( 
     id_enfermedad
    ) 
    REFERENCES tenfermedad 
    ( 
     id_enfermedad
    ) 
;

ALTER TABLE tdetalle_historia 
    ADD CONSTRAINT Contiene FOREIGN KEY 
    ( 
     id_histoclinica
    ) 
    REFERENCES thistoria_clinica 
    ( 
     id_histoclinica
    ) 
;

ALTER TABLE tMascota_vacuna 
    ADD CONSTRAINT Corresponde FOREIGN KEY 
    ( 
     id_vacuna
    ) 
    REFERENCES Vacuna 
    ( 
     id_vacuna
    ) 
;

ALTER TABLE tmedicamento 
    ADD CONSTRAINT Formula FOREIGN KEY 
    ( 
     id_tratamiento
    ) 
    REFERENCES tratamiento 
    ( 
     id_tratamiento
    ) 
;

ALTER TABLE tbitacora 
    ADD CONSTRAINT Genera FOREIGN KEY 
    ( 
     iduser
    ) 
    REFERENCES Tuser 
    ( 
     iduser
    ) 
;

ALTER TABLE tdiagnostico 
    ADD CONSTRAINT Generav2 FOREIGN KEY 
    ( 
     id_detahistoria
    ) 
    REFERENCES tdetalle_historia 
    ( 
     id_detahistoria
    ) 
;

ALTER TABLE tdetalle_historia 
    ADD CONSTRAINT Origina FOREIGN KEY 
    ( 
     id_cita
    ) 
    REFERENCES cita 
    ( 
     id_cita
    ) 
;

ALTER TABLE tdetalle_historia 
    ADD CONSTRAINT Originav1 FOREIGN KEY 
    ( 
     cita_id_cita
    ) 
    REFERENCES cita 
    ( 
     id_cita
    ) 
;

ALTER TABLE tratamiento 
    ADD CONSTRAINT Originav2 FOREIGN KEY 
    ( 
     id_diagnostico
    ) 
    REFERENCES tdiagnostico 
    ( 
     id_diagnostico
    ) 
;

ALTER TABLE tmascota 
    ADD CONSTRAINT Posee FOREIGN KEY 
    ( 
     id_cliente
    ) 
    REFERENCES Cliente 
    ( 
     id_cliente
    ) 
;

ALTER TABLE tMascota_vacuna 
    ADD CONSTRAINT Recibe FOREIGN KEY 
    ( 
     id_mascota
    ) 
    REFERENCES tmascota 
    ( 
     id_mascota
    ) 
;

ALTER TABLE tdetalle_historia 
    ADD CONSTRAINT Registra FOREIGN KEY 
    ( 
     id_veteri
    ) 
    REFERENCES tveterinario 
    ( 
     id_veteri
    ) 
;

ALTER TABLE thistoria_clinica 
    ADD CONSTRAINT Tiene FOREIGN KEY 
    ( 
     id_mascota
    ) 
    REFERENCES tmascota 
    ( 
     id_mascota
    ) 
;

ALTER TABLE tmascota 
    ADD CONSTRAINT Tipificav2 FOREIGN KEY 
    ( 
     id_raza
    ) 
    REFERENCES traza 
    ( 
     id_raza
    ) 
;

CREATE SEQUENCE cita_id_cita_SEQ 
START WITH 1 
    NOCACHE 
    ORDER ;

CREATE OR REPLACE TRIGGER cita_id_cita_TRG 
BEFORE INSERT ON cita 
FOR EACH ROW 
WHEN (NEW.id_cita IS NULL) 
BEGIN 
    :NEW.id_cita := cita_id_cita_SEQ.NEXTVAL; 
END;
/

CREATE SEQUENCE Cliente_id_cliente_SEQ 
START WITH 1 
    NOCACHE 
    ORDER ;

CREATE OR REPLACE TRIGGER Cliente_id_cliente_TRG 
BEFORE INSERT ON Cliente 
FOR EACH ROW 
WHEN (NEW.id_cliente IS NULL) 
BEGIN 
    :NEW.id_cliente := Cliente_id_cliente_SEQ.NEXTVAL; 
END;
/

CREATE SEQUENCE espec_veterinario_idespec_vete 
START WITH 1 
    NOCACHE 
    ORDER ;

CREATE OR REPLACE TRIGGER espec_veterinario_idespec_vete 
BEFORE INSERT ON espec_veterinario 
FOR EACH ROW 
WHEN (NEW.idespec_veteri IS NULL) 
BEGIN 
    :NEW.idespec_veteri := espec_veterinario_idespec_vete.NEXTVAL; 
END;
/

CREATE SEQUENCE tbitacora_idbitacora_SEQ 
START WITH 1 
    NOCACHE 
    ORDER ;

CREATE OR REPLACE TRIGGER tbitacora_idbitacora_TRG 
BEFORE INSERT ON tbitacora 
FOR EACH ROW 
WHEN (NEW.idbitacora IS NULL) 
BEGIN 
    :NEW.idbitacora := tbitacora_idbitacora_SEQ.NEXTVAL; 
END;
/

CREATE SEQUENCE tdetalle_historia_id_detahisto 
START WITH 1 
    NOCACHE 
    ORDER ;

CREATE OR REPLACE TRIGGER tdetalle_historia_id_detahisto 
BEFORE INSERT ON tdetalle_historia 
FOR EACH ROW 
WHEN (NEW.id_detahistoria IS NULL) 
BEGIN 
    :NEW.id_detahistoria := tdetalle_historia_id_detahisto.NEXTVAL; 
END;
/

CREATE SEQUENCE tdiagnostico_id_diagnostico 
START WITH 1 
    NOCACHE 
    ORDER ;

CREATE OR REPLACE TRIGGER tdiagnostico_id_diagnostico 
BEFORE INSERT ON tdiagnostico 
FOR EACH ROW 
WHEN (NEW.id_diagnostico IS NULL) 
BEGIN 
    :NEW.id_diagnostico := tdiagnostico_id_diagnostico.NEXTVAL; 
END;
/

CREATE SEQUENCE tenfermedad_id_enfermedad_SEQ 
START WITH 1 
    NOCACHE 
    ORDER ;

CREATE OR REPLACE TRIGGER tenfermedad_id_enfermedad_TRG 
BEFORE INSERT ON tenfermedad 
FOR EACH ROW 
WHEN (NEW.id_enfermedad IS NULL) 
BEGIN 
    :NEW.id_enfermedad := tenfermedad_id_enfermedad_SEQ.NEXTVAL; 
END;
/

CREATE SEQUENCE tespecie_id_especie_SEQ 
START WITH 1 
    NOCACHE 
    ORDER ;

CREATE OR REPLACE TRIGGER tespecie_id_especie_TRG 
BEFORE INSERT ON tespecie 
FOR EACH ROW 
WHEN (NEW.id_especie IS NULL) 
BEGIN 
    :NEW.id_especie := tespecie_id_especie_SEQ.NEXTVAL; 
END;
/

CREATE SEQUENCE thistoria_clinica_id_histoclin 
START WITH 1 
    NOCACHE 
    ORDER ;

CREATE OR REPLACE TRIGGER thistoria_clinica_id_histoclin 
BEFORE INSERT ON thistoria_clinica 
FOR EACH ROW 
WHEN (NEW.id_histoclinica IS NULL) 
BEGIN 
    :NEW.id_histoclinica := thistoria_clinica_id_histoclin.NEXTVAL; 
END;
/

CREATE SEQUENCE tanimal_id_mascota_SEQ 
START WITH 1 
    NOCACHE 
    ORDER ;

CREATE OR REPLACE TRIGGER tanimal_id_mascota_TRG 
BEFORE INSERT ON tmascota 
FOR EACH ROW 
WHEN (NEW.id_mascota IS NULL) 
BEGIN 
    :NEW.id_mascota := tanimal_id_mascota_SEQ.NEXTVAL; 
END;
/

CREATE SEQUENCE tMascota_vacuna_id_mascota_vac 
START WITH 1 
    NOCACHE 
    ORDER ;

CREATE OR REPLACE TRIGGER tMascota_vacuna_id_mascota_vac 
BEFORE INSERT ON tMascota_vacuna 
FOR EACH ROW 
WHEN (NEW.id_mascota_vacuna IS NULL) 
BEGIN 
    :NEW.id_mascota_vacuna := tMascota_vacuna_id_mascota_vac.NEXTVAL; 
END;
/

CREATE SEQUENCE tmedicamento_id_medicamento 
START WITH 1 
    NOCACHE 
    ORDER ;

CREATE OR REPLACE TRIGGER tmedicamento_id_medicamento 
BEFORE INSERT ON tmedicamento 
FOR EACH ROW 
WHEN (NEW.id_medicamento IS NULL) 
BEGIN 
    :NEW.id_medicamento := tmedicamento_id_medicamento.NEXTVAL; 
END;
/

CREATE SEQUENCE tratamiento_id_tratamiento_SEQ 
START WITH 1 
    NOCACHE 
    ORDER ;

CREATE OR REPLACE TRIGGER tratamiento_id_tratamiento_TRG 
BEFORE INSERT ON tratamiento 
FOR EACH ROW 
WHEN (NEW.id_tratamiento IS NULL) 
BEGIN 
    :NEW.id_tratamiento := tratamiento_id_tratamiento_SEQ.NEXTVAL; 
END;
/

CREATE SEQUENCE traza_id_raza_SEQ 
START WITH 1 
    NOCACHE 
    ORDER ;

CREATE OR REPLACE TRIGGER traza_id_raza_TRG 
BEFORE INSERT ON traza 
FOR EACH ROW 
WHEN (NEW.id_raza IS NULL) 
BEGIN 
    :NEW.id_raza := traza_id_raza_SEQ.NEXTVAL; 
END;
/

CREATE SEQUENCE trol_idrol_SEQ 
START WITH 1 
    NOCACHE 
    ORDER ;

CREATE OR REPLACE TRIGGER trol_idrol_TRG 
BEFORE INSERT ON tRol 
FOR EACH ROW 
WHEN (NEW.idrol IS NULL) 
BEGIN 
    :NEW.idrol := trol_idrol_SEQ.NEXTVAL; 
END;
/

CREATE SEQUENCE tveterinario_id_veteri_SEQ 
START WITH 1 
    NOCACHE 
    ORDER ;

CREATE OR REPLACE TRIGGER tveterinario_id_veteri_TRG 
BEFORE INSERT ON tveterinario 
FOR EACH ROW 
WHEN (NEW.id_veteri IS NULL) 
BEGIN 
    :NEW.id_veteri := tveterinario_id_veteri_SEQ.NEXTVAL; 
END;
/

CREATE SEQUENCE Vacuna_id_vacuna_SEQ 
START WITH 1 
    NOCACHE 
    ORDER ;

CREATE OR REPLACE TRIGGER Vacuna_id_vacuna_TRG 
BEFORE INSERT ON Vacuna 
FOR EACH ROW 
WHEN (NEW.id_vacuna IS NULL) 
BEGIN 
    :NEW.id_vacuna := Vacuna_id_vacuna_SEQ.NEXTVAL; 
END;
/



-- Informe de Resumen de Oracle SQL Developer Data Modeler: 
-- 
-- CREATE TABLE                            18
-- CREATE INDEX                             3
-- ALTER TABLE                             44
-- CREATE VIEW                              0
-- ALTER VIEW                               0
-- CREATE PACKAGE                           0
-- CREATE PACKAGE BODY                      0
-- CREATE PROCEDURE                         0
-- CREATE FUNCTION                          0
-- CREATE TRIGGER                          17
-- ALTER TRIGGER                            0
-- CREATE COLLECTION TYPE                   0
-- CREATE STRUCTURED TYPE                   0
-- CREATE STRUCTURED TYPE BODY              0
-- CREATE CLUSTER                           0
-- CREATE CONTEXT                           0
-- CREATE DATABASE                          0
-- CREATE DIMENSION                         0
-- CREATE DIRECTORY                         0
-- CREATE DISK GROUP                        0
-- CREATE ROLE                              0
-- CREATE ROLLBACK SEGMENT                  0
-- CREATE SEQUENCE                         17
-- CREATE MATERIALIZED VIEW                 0
-- CREATE MATERIALIZED VIEW LOG             0
-- CREATE SYNONYM                           0
-- CREATE TABLESPACE                        0
-- CREATE USER                              0
-- 
-- DROP TABLESPACE                          0
-- DROP DATABASE                            0
-- 
-- REDACTION POLICY                         0
-- 
-- ORDS DROP SCHEMA                         0
-- ORDS ENABLE SCHEMA                       0
-- ORDS ENABLE OBJECT                       0
-- 
-- ERRORS                                   0
-- WARNINGS                                 0
