package src;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class VentanaAltaAlumno extends JFrame {
    private JTextField txtDni, txtNombre, txtApellido, txtCorreo;
    private AlumnoDAO alumnoDAO;

    public VentanaAltaAlumno() {
        super("Alta de Alumno");
        this.alumnoDAO = new AlumnoDAO();

        setSize(350, 250);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(5, 2, 10, 10));

        add(new JLabel(" DNI:"));
        txtDni = new JTextField();
        add(txtDni);

        add(new JLabel(" Nombre:"));
        txtNombre = new JTextField();
        add(txtNombre);

        add(new JLabel(" Apellido:"));
        txtApellido = new JTextField();
        add(txtApellido);

        add(new JLabel(" Correo:"));
        txtCorreo = new JTextField();
        add(txtCorreo);

        JButton btnGuardar = new JButton("Guardar");
        JButton btnCancelar = new JButton("Cancelar");

        btnGuardar.addActionListener(e -> guardarAlumno());
        btnCancelar.addActionListener(e -> dispose());

        add(btnGuardar);
        add(btnCancelar);
    }

    private void guardarAlumno() {
        String dni = txtDni.getText().trim();
        String nombre = txtNombre.getText().trim();
        String apellido = txtApellido.getText().trim();
        String correo = txtCorreo.getText().trim();

        if (dni.isEmpty() || nombre.isEmpty() || apellido.isEmpty() || correo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Todos los campos son obligatorios.", "Campos vacíos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Alumno alumno = new Alumno(dni, nombre, apellido, correo);
            alumnoDAO.insertar(alumno);

            JOptionPane.showMessageDialog(this, "¡Alumno registrado con éxito!", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            dispose();

        } catch (SQLException ex) {
            String mensaje;
            if (ex.getSQLState() != null && ex.getSQLState().startsWith("08")) {
                mensaje = "No se pudo conectar con el servidor de base de datos. Verificá que MySQL esté encendido.";
            } 
            else if (ex.getErrorCode() == 1062) {
                mensaje = "Ya existe un alumno registrado con el DNI: " + dni;
            } else {
                mensaje = "Error al intentar registrar el alumno en la base de datos.";
            }

            JOptionPane.showMessageDialog(this, mensaje, "Error de Sistema", JOptionPane.ERROR_MESSAGE);
        }
    }
}