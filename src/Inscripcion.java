package src;

import java.time.LocalDate;

public class Inscripcion {
    private Alumno alumno;
    private Curso curso;
    private LocalDate fechaInscripcion;
    private boolean cuotaMesPaga;

    public Inscripcion(Alumno alumno, Curso curso, LocalDate fechaInscripcion,
                       boolean cuotaMesPaga) {
        this.alumno = alumno;
        this.curso = curso;
        this.fechaInscripcion = fechaInscripcion;
        this.cuotaMesPaga = cuotaMesPaga;
    }

    public Alumno getAlumno() {
        return alumno;
    }

    public void setAlumno(Alumno alumno) {
        this.alumno = alumno;
    }

    public Curso getCurso() {
        return curso;
    }

    public void setCurso(Curso curso) {
        this.curso = curso;
    }

    public LocalDate getFechaInscripcion() {
        return fechaInscripcion;
    }

    public void setFechaInscripcion(LocalDate fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    public boolean isCuotaMesPaga() {
        return cuotaMesPaga;
    }

    public void setCuotaMesPaga(boolean cuotaMesPaga) {
        this.cuotaMesPaga = cuotaMesPaga;
    }
}