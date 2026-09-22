-- ============================================================================
-- VetCare - Sistema de Información para la Gestión de una Clínica Veterinaria
-- Script de creación de base de datos (MySQL 8+)
-- Ver docs/documentacion-proyecto.md para el modelo lógico y su justificación
-- ============================================================================

CREATE DATABASE IF NOT EXISTS vetcare
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_general_ci;

USE vetcare;

-- ----------------------------------------------------------------------------
-- Seguridad y usuarios del sistema
-- ----------------------------------------------------------------------------

CREATE TABLE trol (
    idrol   INT AUTO_INCREMENT PRIMARY KEY,
    nomrol  VARCHAR(50)  NOT NULL UNIQUE,
    descrol VARCHAR(200)
);

CREATE TABLE tusuario (
    idusuario  INT AUTO_INCREMENT PRIMARY KEY,
    idrol      INT NOT NULL,
    nombre     VARCHAR(50)  NOT NULL,
    apellido   VARCHAR(50)  NOT NULL,
    usuario    VARCHAR(50)  NOT NULL UNIQUE,
    contrasena VARCHAR(255) NOT NULL,
    estado     ENUM('ACTIVO', 'INACTIVO') NOT NULL DEFAULT 'ACTIVO',
    CONSTRAINT fk_tusuario_trol FOREIGN KEY (idrol) REFERENCES trol (idrol)
);

CREATE TABLE tbitacora (
    idbitacora  INT AUTO_INCREMENT PRIMARY KEY,
    idusuario   INT NOT NULL,
    descaccion  VARCHAR(200) NOT NULL,
    fecha_accion DATE NOT NULL,
    hora_accion  TIME NOT NULL,
    CONSTRAINT fk_tbitacora_tusuario FOREIGN KEY (idusuario) REFERENCES tusuario (idusuario)
);

-- ----------------------------------------------------------------------------
-- Clientes y mascotas
-- ----------------------------------------------------------------------------

CREATE TABLE tcliente (
    idcliente      INT AUTO_INCREMENT PRIMARY KEY,
    tipo_documento VARCHAR(20)  NOT NULL,
    num_documento  VARCHAR(20)  NOT NULL UNIQUE,
    nombre         VARCHAR(50)  NOT NULL,
    apellido       VARCHAR(50)  NOT NULL,
    telefono       VARCHAR(20)  NOT NULL,
    email          VARCHAR(100),
    direccion      VARCHAR(150)
);

CREATE TABLE tespecie (
    idespecie   INT AUTO_INCREMENT PRIMARY KEY,
    nom_especie VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE traza (
    idraza     INT AUTO_INCREMENT PRIMARY KEY,
    idespecie  INT NOT NULL,
    nom_raza   VARCHAR(50) NOT NULL,
    CONSTRAINT fk_traza_tespecie FOREIGN KEY (idespecie) REFERENCES tespecie (idespecie)
);

CREATE TABLE tmascota (
    idmascota        INT AUTO_INCREMENT PRIMARY KEY,
    idcliente        INT NOT NULL,
    idespecie        INT NOT NULL,
    idraza           INT,
    nom_mascota      VARCHAR(50) NOT NULL,
    sexo_mascota     ENUM('MACHO', 'HEMBRA') NOT NULL,
    fecha_nacimiento DATE,
    color            VARCHAR(30),
    esterilizado     BOOLEAN NOT NULL DEFAULT FALSE,
    estado_sanitario VARCHAR(200),
    CONSTRAINT fk_tmascota_tcliente FOREIGN KEY (idcliente) REFERENCES tcliente (idcliente),
    CONSTRAINT fk_tmascota_tespecie FOREIGN KEY (idespecie) REFERENCES tespecie (idespecie),
    CONSTRAINT fk_tmascota_traza    FOREIGN KEY (idraza)    REFERENCES traza (idraza)
);

-- ----------------------------------------------------------------------------
-- Personal veterinario y citas
-- ----------------------------------------------------------------------------

CREATE TABLE tespecialidad_veterinaria (
    idespecialidad  INT AUTO_INCREMENT PRIMARY KEY,
    nom_especialidad VARCHAR(100) NOT NULL UNIQUE,
    descripcion      VARCHAR(200)
);

CREATE TABLE tveterinario (
    idveterinario   INT AUTO_INCREMENT PRIMARY KEY,
    idespecialidad  INT NOT NULL,
    nombre          VARCHAR(50) NOT NULL,
    apellido        VARCHAR(50) NOT NULL,
    num_licencia    VARCHAR(30) NOT NULL UNIQUE,
    telefono        VARCHAR(20),
    email           VARCHAR(100),
    CONSTRAINT fk_tveterinario_tespecialidad FOREIGN KEY (idespecialidad)
        REFERENCES tespecialidad_veterinaria (idespecialidad)
);

CREATE TABLE tcita (
    idcita        INT AUTO_INCREMENT PRIMARY KEY,
    idmascota     INT NOT NULL,
    idveterinario INT NOT NULL,
    fecha_cita    DATE NOT NULL,
    hora_cita     TIME NOT NULL,
    motivo        VARCHAR(200),
    estado        ENUM('PROGRAMADA', 'ATENDIDA', 'CANCELADA') NOT NULL DEFAULT 'PROGRAMADA',
    CONSTRAINT fk_tcita_tmascota     FOREIGN KEY (idmascota)     REFERENCES tmascota (idmascota),
    CONSTRAINT fk_tcita_tveterinario FOREIGN KEY (idveterinario) REFERENCES tveterinario (idveterinario)
);

-- ----------------------------------------------------------------------------
-- Historia clínica, diagnósticos, tratamientos y medicamentos
-- ----------------------------------------------------------------------------

CREATE TABLE thistoria_clinica (
    idhistoclinica INT AUTO_INCREMENT PRIMARY KEY,
    idmascota      INT NOT NULL UNIQUE,
    fecha_apertura DATE NOT NULL,
    CONSTRAINT fk_thistoria_tmascota FOREIGN KEY (idmascota) REFERENCES tmascota (idmascota)
);

CREATE TABLE tdetalle_historia (
    iddetalle      INT AUTO_INCREMENT PRIMARY KEY,
    idhistoclinica INT NOT NULL,
    idveterinario  INT NOT NULL,
    idcita         INT,
    fecha          DATE NOT NULL,
    motivo_consulta VARCHAR(200),
    peso           DECIMAL(5,2),
    temperatura    DECIMAL(4,1),
    observaciones  VARCHAR(500),
    CONSTRAINT fk_tdetalle_thistoria    FOREIGN KEY (idhistoclinica) REFERENCES thistoria_clinica (idhistoclinica),
    CONSTRAINT fk_tdetalle_tveterinario FOREIGN KEY (idveterinario)  REFERENCES tveterinario (idveterinario),
    CONSTRAINT fk_tdetalle_tcita        FOREIGN KEY (idcita)         REFERENCES tcita (idcita)
);

CREATE TABLE tenfermedad (
    idenfermedad   INT AUTO_INCREMENT PRIMARY KEY,
    nom_enfermedad VARCHAR(100) NOT NULL UNIQUE,
    descripcion    VARCHAR(300)
);

CREATE TABLE tdiagnostico (
    iddiagnostico INT AUTO_INCREMENT PRIMARY KEY,
    iddetalle     INT NOT NULL,
    idenfermedad  INT NOT NULL,
    descripcion   VARCHAR(500),
    CONSTRAINT fk_tdiagnostico_tdetalle    FOREIGN KEY (iddetalle)    REFERENCES tdetalle_historia (iddetalle),
    CONSTRAINT fk_tdiagnostico_tenfermedad FOREIGN KEY (idenfermedad) REFERENCES tenfermedad (idenfermedad)
);

CREATE TABLE ttratamiento (
    idtratamiento INT AUTO_INCREMENT PRIMARY KEY,
    iddiagnostico INT NOT NULL,
    fecha_inicio  DATE NOT NULL,
    fecha_fin     DATE,
    descripcion   VARCHAR(500),
    CONSTRAINT fk_ttratamiento_tdiagnostico FOREIGN KEY (iddiagnostico) REFERENCES tdiagnostico (iddiagnostico)
);

CREATE TABLE tmedicamento (
    idmedicamento   INT AUTO_INCREMENT PRIMARY KEY,
    idtratamiento   INT NOT NULL,
    nom_medicamento VARCHAR(100) NOT NULL,
    descripcion     VARCHAR(300),
    dosis           VARCHAR(50),
    CONSTRAINT fk_tmedicamento_ttratamiento FOREIGN KEY (idtratamiento) REFERENCES ttratamiento (idtratamiento)
);

-- ----------------------------------------------------------------------------
-- Vacunación
-- ----------------------------------------------------------------------------

CREATE TABLE tvacuna (
    idvacuna    INT AUTO_INCREMENT PRIMARY KEY,
    nom_vacuna  VARCHAR(100) NOT NULL UNIQUE,
    descripcion VARCHAR(200)
);

CREATE TABLE tmascota_vacuna (
    idmascotavacuna    INT AUTO_INCREMENT PRIMARY KEY,
    idmascota           INT NOT NULL,
    idvacuna             INT NOT NULL,
    idveterinario        INT NOT NULL,
    fecha_aplicacion     DATE NOT NULL,
    fecha_proxima_dosis  DATE,
    CONSTRAINT fk_tmascotavacuna_tmascota     FOREIGN KEY (idmascota)     REFERENCES tmascota (idmascota),
    CONSTRAINT fk_tmascotavacuna_tvacuna      FOREIGN KEY (idvacuna)      REFERENCES tvacuna (idvacuna),
    CONSTRAINT fk_tmascotavacuna_tveterinario FOREIGN KEY (idveterinario) REFERENCES tveterinario (idveterinario)
);

-- ----------------------------------------------------------------------------
-- Datos iniciales de catálogo
-- ----------------------------------------------------------------------------

INSERT INTO trol (nomrol, descrol) VALUES
    ('Administrador', 'Configuración general del sistema y supervisión de la operación'),
    ('Veterinario', 'Seguimiento clínico de las mascotas'),
    ('Recepcionista', 'Gestión de clientes, mascotas y agenda de citas');
