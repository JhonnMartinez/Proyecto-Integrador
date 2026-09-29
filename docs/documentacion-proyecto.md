# VetCare

### Sistema de Información para la Gestión Integral de una Clínica Veterinaria

Institución Educativa Antonio José Camacho
Documentación del Proyecto Integrador
Asignaturas: Base de Datos · Ingeniería de Software · Programación

Jhonny Alejandro Martínez Pérez
Juan Fernando Hurtado Oviedo

---

## Nota sobre el ajuste de alcance

Este proyecto partió de una idea inicial llamada **ZooData**, un sistema de gestión integral
para un zoológico o reserva biológica (animales, hábitats, países de origen, dietas de
alimentación en cautiverio, cuidadores, etc.). Tras evaluar el tiempo disponible para el
desarrollo del proyecto integrador, se decidió **reducir y enfocar el alcance** hacia un
dominio más acotado y manejable: **la gestión de una clínica veterinaria**, donde el eje
central pasa a ser la relación entre un **cliente (dueño)** y las **mascotas** que deja a
cargo del centro veterinario.

Este ajuste conserva el núcleo académico del proyecto original (modelo relacional,
historia clínica, diagnósticos, tratamientos, medicamentos, usuarios y roles) y elimina los
módulos que solo tenían sentido en el contexto de un zoológico:

| Se elimina (específico de zoológico) | Se agrega / se ajusta (específico de veterinaria) |
| --- | --- |
| `thabitat` (hábitats de exhibición) | `tcliente` (dueño de la mascota) |
| `tpaisorigen` (país de origen del animal) | `tcita` (agenda de citas / recepción de mascotas) |
| `talimento` / `tdieta` (dietas de cautiverio) | `tvacuna` / `tmascota_vacuna` (control de vacunación) |
| `CUIDADOR` (cuidador de zoológico) | `tmascota` reemplaza a `tanimal`, ahora asociada a un cliente |
| Rol *Nutricionista* | Rol *Recepcionista* (gestiona clientes, mascotas y citas) |

El resultado es un modelo más pequeño, mejor normalizado y directamente alineado con el
caso de uso real: un cliente llega con su mascota, la dejan en la clínica, y el personal
veterinario registra la atención, el diagnóstico, el tratamiento y las vacunas aplicadas.

---

## Resumen

El proyecto VetCare tiene como objetivo diseñar e implementar un sistema de información
para la gestión integral de una clínica veterinaria, que centralice el registro de clientes
y sus mascotas, el historial clínico de cada animal, el personal veterinario responsable y
los catálogos de apoyo (especies, razas y vacunas), integrando en una sola solución los
aportes de las asignaturas de Base de Datos, Ingeniería de Software y Programación.

## Introducción

VetCare es un sistema de información diseñado para apoyar la gestión integral de una
clínica u hospital veterinario: el registro de clientes y sus mascotas, el estado sanitario
de cada animal, sus historias clínicas, diagnósticos, tratamientos, medicamentos y esquema
de vacunación, así como la administración del personal (veterinarios y demás roles
operativos), la agenda de citas y los catálogos de apoyo (especies y razas).

Además de permitir registrar los datos de los clientes, sus mascotas, el historial médico y
los veterinarios, el sistema busca hacer mucho más eficiente y confiable la tarea diaria de
recepción, atención clínica y seguimiento que hoy se realiza de forma manual o dispersa.

Este documento reúne la documentación del proyecto integrador que combina tres componentes
complementarios del programa académico: la asignatura de Base de Datos, que aporta el
modelo relacional y el script de creación de la base de datos; la asignatura de Ingeniería
de Software, que aporta el análisis de requisitos, los diagramas y la arquitectura de la
solución; y la asignatura de Programación, que aporta la aplicación que consume dicha base
de datos.

## Planteamiento del problema

La gestión de una clínica veterinaria involucra información sensible y dispersa: los datos
de contacto de cada cliente, la identificación de sus mascotas, el estado de salud de cada
animal, su historial de consultas y tratamientos, las vacunas aplicadas y los insumos que
requiere. Cuando esta información se maneja en registros físicos u hojas de cálculo
independientes, es difícil garantizar su trazabilidad, consistencia y disponibilidad para
los distintos roles que la necesitan (veterinarios, recepción, administración).

Se plantea entonces la necesidad de una aplicación de software respaldada por una base de
datos relacional que centralice esta información, permita vincular cada mascota con su
respectivo dueño, registrar y consultar el historial clínico de cada animal, controlar citas,
tratamientos, medicamentos y vacunas, y administrar de forma segura los usuarios y roles del
personal de la clínica.

## Justificación

El desarrollo de VetCare se justifica desde tres perspectivas:

- **Académica:** permite integrar los conocimientos de las tres asignaturas en un solo
  proyecto aplicado, mostrando el ciclo completo de un sistema de información: modelado de
  datos, análisis y diseño de software, e implementación. El alcance reducido frente a la
  propuesta inicial (ZooData) hace viable completar ese ciclo completo dentro del tiempo del
  curso.
- **Técnica:** propone una base de datos normalizada y una arquitectura por capas que
  facilita el mantenimiento, la escalabilidad y la separación de responsabilidades del
  sistema.
- **Funcional:** responde a una necesidad real y común de organización que beneficia a
  cualquier clínica veterinaria, digitalizando procesos que habitualmente se llevan en
  papel o en hojas de cálculo sueltas.

### ¿A quién beneficia?

- **A los clientes (dueños de las mascotas):** obtienen un historial clínico confiable y
  siempre disponible de su mascota, además de citas organizadas y control de las vacunas
  aplicadas y pendientes, sin depender de recordar fechas o guardar papeles.
- **A los veterinarios:** cuentan con acceso centralizado a diagnósticos, tratamientos y
  antecedentes de cada mascota, lo que agiliza la consulta y reduce el riesgo de decisiones
  clínicas tomadas con información incompleta.
- **A la recepción/administración de la clínica:** disponen de una gestión ordenada de
  clientes, mascotas y agenda de citas, y de una bitácora de usuarios que respalda la
  trazabilidad de cada acción realizada en el sistema.
- **A la clínica veterinaria como negocio:** gana eficiencia operativa, reduce errores por
  registros duplicados o extraviados, y facilita el control administrativo del servicio que
  presta.
- **A los estudiantes desarrolladores:** consolidan, en un proyecto real y acotado, los
  conocimientos de Base de Datos, Ingeniería de Software y Programación.

### ¿Por qué es importante resolver este problema?

Porque cuando la información clínica de una mascota está dispersa en papel o en hojas de
cálculo independientes, se pierde trazabilidad: se pueden aplicar tratamientos duplicados,
omitir una vacuna o pasar por alto una alergia o enfermedad previa, lo que compromete
directamente el bienestar y la seguridad del animal. Además, esa dispersión dificulta que
la clínica rinda cuentas sobre la atención prestada, complica el trabajo diario de
recepción y veterinarios, y afecta la confianza del cliente en el servicio. Resolverlo con
un sistema de información centralizado no es un caso hipotético: es una necesidad vigente
en la mayoría de clínicas veterinarias pequeñas y medianas, que hoy siguen operando de
forma manual.

## Objetivo general

Diseñar e implementar un sistema de información para la gestión de una clínica veterinaria,
integrando una base de datos relacional, un análisis de ingeniería de software y una
aplicación que permita administrar clientes, mascotas, personal veterinario e historias
clínicas.

## Objetivos específicos

Cada objetivo se redacta siguiendo la estructura **verbo + qué (resultado a lograr) + cómo
(medio con el que se logra)**:

1. **Implementar** el módulo de clientes y mascotas (**qué**) mediante formularios de
   registro, consulta y actualización conectados a la base de datos relacional (**cómo**),
   que mantengan asociada cada mascota con su dueño, especie y raza.
2. **Desarrollar** el módulo de agenda de citas (**qué**) mediante un calendario de
   programación que registre y actualice el estado de cada cita —programada, atendida o
   cancelada— en la base de datos (**cómo**).
3. **Diseñar** el módulo de historia clínica (**qué**) mediante formularios de captura
   enlazados por mascota que registren diagnósticos, tratamientos, medicamentos y vacunas
   junto con el veterinario responsable (**cómo**).
4. **Administrar** la información del personal veterinario y sus especialidades (**qué**)
   mediante un catálogo relacional que permita asignar el responsable adecuado a cada
   atención o cita (**cómo**).
5. **Establecer** el módulo de usuarios y roles (**qué**) mediante un mecanismo de
   autenticación con permisos diferenciados y una bitácora que registre cada acción
   realizada en el sistema (**cómo**).

## Lista de requerimientos para una buena gestión

Para una buena gestión de la clínica veterinaria se necesita saber:

- Quién es el dueño de cada mascota y cómo contactarlo.
- Qué enfermedades ha tenido cada mascota.
- Qué vacunas tiene cada mascota y cuándo le corresponde la próxima dosis.
- Qué veterinario atendió a cada mascota.
- Cuándo fue la última vez que se atendió a cada mascota y cuántas consultas ha tenido.
- Qué mascotas ya han sido vacunadas contra cierto padecimiento.
- Qué citas están programadas, atendidas o canceladas.
- Cuántos medicamentos se han formulado y a qué tratamiento pertenecen.

## Roles del usuario

El sistema VetCare implementa un control de acceso basado en roles, para garantizar que
cada colaborador acceda únicamente a las funcionalidades correspondientes a sus
responsabilidades operativas:

| Rol | Descripción | Funciones principales |
| --- | --- | --- |
| **Administrador** | Responsable de la configuración general del sistema y de la supervisión de la operación. | • Crear, editar e inactivar usuarios del sistema.<br>• Asignar roles y permisos a cada usuario.<br>• Consultar la bitácora de acciones de todos los usuarios. |
| **Veterinario** | Profesional de la salud animal encargado del seguimiento clínico. | • Registrar y consultar historias clínicas de las mascotas atendidas.<br>• Registrar diagnósticos asociados a una enfermedad.<br>• Registrar tratamientos y los medicamentos asociados a cada tratamiento.<br>• Registrar vacunas aplicadas.<br>• Consultar cuántas consultas ha tenido cada mascota y cuándo fue la última revisión. |
| **Recepcionista** | Personal administrativo encargado del primer contacto con el cliente. | • Registrar clientes y sus mascotas.<br>• Agendar, confirmar y cancelar citas.<br>• Registrar la recepción (check-in) de la mascota el día de la cita. |

## Modelo de base de datos

| Tabla | Descripción | Campos principales |
| --- | --- | --- |
| `trol` | Catálogo de roles del personal de la clínica | `idrol` (PK), `nomrol`, `descrol` |
| `tusuario` | Usuarios del sistema | `idusuario` (PK), `idrol` (FK), `nombre`, `apellido`, `usuario`, `contrasena`, `estado` |
| `tbitacora` | Registro de acciones realizadas por los usuarios | `idbitacora` (PK), `idusuario` (FK), `descaccion`, `fecha_accion`, `hora_accion` |
| `tcliente` | Dueños de las mascotas atendidas en la clínica | `idcliente` (PK), `tipo_documento`, `num_documento`, `nombre`, `apellido`, `telefono`, `email`, `direccion` |
| `tespecie` | Catálogo de especies animales | `idespecie` (PK), `nom_especie` |
| `traza` | Catálogo de razas por especie | `idraza` (PK), `idespecie` (FK), `nom_raza` |
| `tmascota` | Ficha principal de cada mascota | `idmascota` (PK), `idcliente`/`idespecie`/`idraza` (FK), `nom_mascota`, `sexo_mascota`, `fecha_nacimiento`, `color`, `esterilizado`, `estado_sanitario` |
| `tespecialidad_veterinaria` | Especialidades veterinarias | `idespecialidad` (PK), `nom_especialidad`, `descripcion` |
| `tveterinario` | Veterinarios registrados | `idveterinario` (PK), `idespecialidad` (FK), `nombre`, `apellido`, `num_licencia`, `telefono`, `email` |
| `tcita` | Citas agendadas para dejar/atender una mascota | `idcita` (PK), `idmascota`/`idveterinario` (FK), `fecha_cita`, `hora_cita`, `motivo`, `estado` |
| `thistoria_clinica` | Historia clínica de cada mascota | `idhistoclinica` (PK), `idmascota` (FK), `fecha_apertura` |
| `tdetalle_historia` | Consultas / eventos dentro de una historia clínica | `iddetalle` (PK), `idhistoclinica`/`idveterinario` (FK), `idcita` (FK opcional), `fecha`, `motivo_consulta`, `peso`, `temperatura`, `observaciones` |
| `tenfermedad` | Catálogo de enfermedades | `idenfermedad` (PK), `nom_enfermedad`, `descripcion` |
| `tdiagnostico` | Diagnósticos registrados en una consulta | `iddiagnostico` (PK), `iddetalle`/`idenfermedad` (FK), `descripcion` |
| `ttratamiento` | Tratamientos derivados de un diagnóstico | `idtratamiento` (PK), `iddiagnostico` (FK), `fecha_inicio`, `fecha_fin`, `descripcion` |
| `tmedicamento` | Medicamentos formulados por tratamiento | `idmedicamento` (PK), `idtratamiento` (FK), `nom_medicamento`, `descripcion`, `dosis` |
| `tvacuna` | Catálogo de vacunas | `idvacuna` (PK), `nom_vacuna`, `descripcion` |
| `tmascota_vacuna` | Vacunas aplicadas a cada mascota | `idmascotavacuna` (PK), `idmascota`/`idvacuna`/`idveterinario` (FK), `fecha_aplicacion`, `fecha_proxima_dosis` |

### Diagrama entidad-relación (modelo lógico)

```mermaid
erDiagram
    TROL {
        int idrol PK
        varchar nomrol
        varchar descrol
    }
    TUSUARIO {
        int idusuario PK
        int idrol FK
        varchar nombre
        varchar apellido
        varchar usuario
        varchar contrasena
        varchar estado
    }
    TBITACORA {
        int idbitacora PK
        int idusuario FK
        varchar descaccion
        date fecha_accion
        time hora_accion
    }
    TCLIENTE {
        int idcliente PK
        varchar tipo_documento
        varchar num_documento
        varchar nombre
        varchar apellido
        varchar telefono
        varchar email
        varchar direccion
    }
    TESPECIE {
        int idespecie PK
        varchar nom_especie
    }
    TRAZA {
        int idraza PK
        int idespecie FK
        varchar nom_raza
    }
    TMASCOTA {
        int idmascota PK
        int idcliente FK
        int idespecie FK
        int idraza FK
        varchar nom_mascota
        varchar sexo_mascota
        date fecha_nacimiento
        varchar color
        boolean esterilizado
        varchar estado_sanitario
    }
    TESPECIALIDAD_VETERINARIA {
        int idespecialidad PK
        varchar nom_especialidad
        varchar descripcion
    }
    TVETERINARIO {
        int idveterinario PK
        int idespecialidad FK
        varchar nombre
        varchar apellido
        varchar num_licencia
        varchar telefono
        varchar email
    }
    TCITA {
        int idcita PK
        int idmascota FK
        int idveterinario FK
        date fecha_cita
        time hora_cita
        varchar motivo
        varchar estado
    }
    THISTORIA_CLINICA {
        int idhistoclinica PK
        int idmascota FK
        date fecha_apertura
    }
    TDETALLE_HISTORIA {
        int iddetalle PK
        int idhistoclinica FK
        int idveterinario FK
        int idcita FK
        date fecha
        varchar motivo_consulta
        decimal peso
        decimal temperatura
        varchar observaciones
    }
    TENFERMEDAD {
        int idenfermedad PK
        varchar nom_enfermedad
        varchar descripcion
    }
    TDIAGNOSTICO {
        int iddiagnostico PK
        int iddetalle FK
        int idenfermedad FK
        varchar descripcion
    }
    TRATAMIENTO {
        int idtratamiento PK
        int iddiagnostico FK
        date fecha_inicio
        date fecha_fin
        varchar descripcion
    }
    TMEDICAMENTO {
        int idmedicamento PK
        int idtratamiento FK
        varchar nom_medicamento
        varchar descripcion
        varchar dosis
    }
    TVACUNA {
        int idvacuna PK
        varchar nom_vacuna
        varchar descripcion
    }
    TMASCOTA_VACUNA {
        int idmascotavacuna PK
        int idmascota FK
        int idvacuna FK
        int idveterinario FK
        date fecha_aplicacion
        date fecha_proxima_dosis
    }

    TROL ||--o{ TUSUARIO : clasifica
    TUSUARIO ||--o{ TBITACORA : genera
    TCLIENTE ||--o{ TMASCOTA : posee
    TESPECIE ||--o{ TRAZA : clasifica
    TESPECIE ||--o{ TMASCOTA : tipifica
    TRAZA ||--o{ TMASCOTA : tipifica
    TESPECIALIDAD_VETERINARIA ||--o{ TVETERINARIO : posee
    TMASCOTA ||--o{ TCITA : agenda
    TVETERINARIO ||--o{ TCITA : atiende
    TMASCOTA ||--|| THISTORIA_CLINICA : tiene
    THISTORIA_CLINICA ||--o{ TDETALLE_HISTORIA : contiene
    TVETERINARIO ||--o{ TDETALLE_HISTORIA : registra
    TCITA ||--o| TDETALLE_HISTORIA : origina
    TDETALLE_HISTORIA ||--o{ TDIAGNOSTICO : genera
    TENFERMEDAD ||--o{ TDIAGNOSTICO : clasifica
    TDIAGNOSTICO ||--o{ TRATAMIENTO : origina
    TRATAMIENTO ||--o{ TMEDICAMENTO : formula
    TMASCOTA ||--o{ TMASCOTA_VACUNA : recibe
    TVACUNA ||--o{ TMASCOTA_VACUNA : corresponde
    TVETERINARIO ||--o{ TMASCOTA_VACUNA : aplica
```

El script de creación de la base de datos correspondiente a este modelo se encuentra en
[`database/schema.sql`](../database/schema.sql).
