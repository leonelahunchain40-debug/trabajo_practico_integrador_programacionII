DROP DATABASE IF EXISTS instituto;
CREATE DATABASE instituto;
USE instituto;

CREATE TABLE cursos (
	codigo VARCHAR(20) PRIMARY KEY,
	idioma VARCHAR(60) NOT NULL,
	nivel VARCHAR(40) NOT NULL,
	turno VARCHAR(30) NOT NULL,
	cupo INT NOT NULL CHECK (cupo > 0),
	cuota_mensual DECIMAL(10, 2) NOT NULL CHECK (cuota_mensual >= 0)
);

CREATE TABLE alumnos (
	dni VARCHAR(20) PRIMARY KEY,
	nombre VARCHAR(100) NOT NULL,
	apellido VARCHAR(100) NOT NULL,
	correo VARCHAR(255)
);

CREATE TABLE inscripciones (
	alumno_dni VARCHAR(20) NOT NULL REFERENCES alumnos(dni),
	curso_codigo VARCHAR(20) NOT NULL REFERENCES cursos(codigo),
	fecha_inscripcion DATE NOT NULL DEFAULT (CURRENT_DATE),
	cuota_mes_paga BOOLEAN NOT NULL DEFAULT FALSE,
	CONSTRAINT inscripcion_unica_por_alumno_curso UNIQUE (alumno_dni, curso_codigo)
);
