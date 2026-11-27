package src;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReporteDAO {

    public List<DeudorDTO> obtenerDeudores() throws SQLException {
        List<DeudorDTO> deudores = new ArrayList<>();
        
        String sql = "SELECT a.dni, a.nombre, a.apellido, c.idioma, c.nivel, cu.importe, cu.mes " +
                     "FROM cuotas cu " +
                     "JOIN alumnos a ON cu.alumno_dni = a.dni " +
                     "JOIN cursos c ON cu.curso_codigo = c.codigo " +
                     "WHERE cu.estado = 'IMPAGA' " +
                     "ORDER BY a.apellido ASC";

        try (Connection con = Conexion.abrir();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String dni = rs.getString("dni");
                String nombreCompleto = rs.getString("apellido") + ", " + rs.getString("nombre");
                String curso = rs.getString("idioma") + " - " + rs.getString("nivel");
                double importe = rs.getDouble("importe");
                String mes = rs.getString("mes");

                deudores.add(new DeudorDTO(dni, nombreCompleto, curso, importe, mes));
            }
        }
        return deudores;
    }

    public static class DeudorDTO {
        private String dni;
        private String alumno;
        private String curso;
        private double importe;
        private String mes;

        public DeudorDTO(String dni, String alumno, String curso, double importe, String mes) {
            this.dni = dni;
            this.alumno = alumno;
            this.curso = curso;
            this.importe = importe;
            this.mes = mes;
        }

        public String getDni() { return dni; }
        public String getAlumno() { return alumno; }
        public String getCurso() { return curso; }
        public double getImporte() { return importe; }
        public String getMes() { return mes; }
    }
}