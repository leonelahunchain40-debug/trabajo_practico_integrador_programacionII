package src;

public class AlumnoYaInscriptoException extends Exception {
    public AlumnoYaInscriptoException(String dni, String codigoCurso) {
        super("El alumno con DNI " + dni + " ya se encuentra inscripto en este curso.");
    }
}