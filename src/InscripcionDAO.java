package src;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InscripcionDAO {

    public boolean inscribirAlumno(String dniAlumno, String codigoCurso) 
        throws SQLException, CursoSinCupoException, AlumnoYaInscriptoException {
        
        String sqlVerificar = "SELECT COUNT(*) FROM inscripciones WHERE alumno_dni = ? AND curso_codigo = ?";
        try (Connection con = Conexion.abrir();
             PreparedStatement psVerificar = con.prepareStatement(sqlVerificar)) {
            psVerificar.setString(1, dniAlumno);
            psVerificar.setString(2, codigoCurso);
            try (ResultSet rs = psVerificar.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new AlumnoYaInscriptoException(dniAlumno, codigoCurso);
                }
            }
        }

        String sqlVacantes = "SELECT c.cupo, COUNT(i.curso_codigo) AS inscriptos " +
                             "FROM cursos c " +
                             "LEFT JOIN inscripciones i ON c.codigo = i.curso_codigo " +
                             "WHERE c.codigo = ? GROUP BY c.codigo, c.cupo";

        try (Connection con = Conexion.abrir();
             PreparedStatement ps = con.prepareStatement(sqlVacantes)) {
            ps.setString(1, codigoCurso);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int cupoTotal = rs.getInt("cupo");
                    int inscriptosActuales = rs.getInt("inscriptos");
                    if (inscriptosActuales >= cupoTotal) {
                        throw new CursoSinCupoException(codigoCurso);
                    }
                }
            }
        }

        String sqlInsertar = "INSERT INTO inscripciones (alumno_dni, curso_codigo) VALUES (?, ?)";
        try (Connection con = Conexion.abrir();
             PreparedStatement ps = con.prepareStatement(sqlInsertar)) {
            ps.setString(1, dniAlumno);
            ps.setString(2, codigoCurso);
            ps.executeUpdate();
        }

        return true;
    }

    public List<String> listar() throws SQLException {
        List<String> lista = new ArrayList<>();
        String sql = "SELECT CONCAT('Alumno: ', alumno_dni, ' - Curso: ', curso_codigo) FROM inscripciones";
        
        try (Connection con = Conexion.abrir();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(rs.getString(1));
            }
        }
        return lista;
    }
}