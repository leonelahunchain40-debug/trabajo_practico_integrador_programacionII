package src;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AlumnoDAO {

    public void insertar(Alumno alumno) throws SQLException {
        String sql = "INSERT INTO alumnos (dni, nombre, apellido, correo) VALUES (?, ?, ?, ?)";

        try (Connection con = Conexion.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, alumno.getDni());
            ps.setString(2, alumno.getNombre());
            ps.setString(3, alumno.getApellido());
            ps.setString(4, alumno.getCorreo());

            ps.executeUpdate();
        }
    }
    
    public List<Alumno> listarTodos() throws SQLException {
        List<Alumno> lista = new ArrayList<>();
        String sql = "SELECT dni, nombre, apellido, correo FROM alumnos ORDER BY apellido ASC, nombre ASC";

        try (Connection con = Conexion.abrir();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Alumno a = new Alumno(
                    rs.getString("dni"),
                    rs.getString("nombre"),
                    rs.getString("apellido"),
                    rs.getString("correo")
                );
                lista.add(a);
            }
        }
        return lista;
    }
}