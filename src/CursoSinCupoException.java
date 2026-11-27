package src;

public class CursoSinCupoException extends Exception {
    public CursoSinCupoException(String codigoCurso) {
        super("El curso con código " + codigoCurso + " ya no cuenta con vacantes disponibles (Cupo completo).");
    }
}