package src;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CursoDAO {

    public List<Curso> listarConVacantes() throws SQLException {
        List<Curso> lista = new ArrayList<>();
        
        String sql = "SELECT c.codigo, c.idioma, c.nivel, c.turno, c.cupo " +
                     "FROM cursos c " +
                     "LEFT JOIN inscripciones i ON c.codigo = i.curso_codigo " +
                     "GROUP BY c.codigo, c.idioma, c.nivel, c.turno, c.cupo " +
                     "HAVING c.cupo > COUNT(i.curso_codigo) " +
                     "ORDER BY c.idioma ASC, c.nivel ASC";

        try (Connection con = Conexion.abrir();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Curso c = new Curso(
                    rs.getString("codigo"),
                    rs.getString("idioma"),
                    rs.getString("nivel"),
                    rs.getString("turno"),
                    rs.getInt("cupo")
                );
                lista.add(c);
            }
        }
        return lista;
    }
}