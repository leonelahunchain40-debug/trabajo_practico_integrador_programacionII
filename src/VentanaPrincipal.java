package src;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class VentanaPrincipal extends JFrame {
    private JTable tablaCursos;
    private DefaultTableModel modeloTabla;

    public VentanaPrincipal() {
        super("Instituto - Gestión de Cursos y Vacantes");
        setSize(1000, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        String[] columnas = {"Código", "Idioma", "Nivel", "Turno", "Cupo", "Inscriptos", "Vacantes"};

        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public Class<?> getColumnClass(int columna) {
                return (columna >= 4) ? Integer.class : String.class;
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaCursos = new JTable(modeloTabla);
        tablaCursos.setAutoCreateRowSorter(true);

        add(new JScrollPane(tablaCursos), BorderLayout.CENTER);

        JPanel panelSur = new JPanel();
        
        JButton btnNuevoAlumno = new JButton("Nuevo Alumno");
        JButton btnInscribir = new JButton("Inscribir a Curso");
        JButton btnDarDeBaja = new JButton("Dar de Baja");
        JButton btnInformeDeudores = new JButton("Ver Deudores");
        JButton btnActualizar = new JButton("Actualizar Tabla");
        JButton btnVerAlumnos = new JButton("Ver Alumnos");

        btnNuevoAlumno.addActionListener(e -> new VentanaAltaAlumno().setVisible(true));
        
        btnInscribir.addActionListener(e -> {
            VentanaInscripcion ventanaInsc = new VentanaInscripcion();
            ventanaInsc.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosed(java.awt.event.WindowEvent ev) {
                    refrescarTabla();
                }
            });
            ventanaInsc.setVisible(true);
        });

        btnDarDeBaja.addActionListener(e -> confirmarYBorrarInscripcion());
        btnInformeDeudores.addActionListener(e -> new VentanaInformeDeudores().setVisible(true));
        btnActualizar.addActionListener(e -> refrescarTabla());
        btnVerAlumnos.addActionListener(e -> mostrarAlumnosDelCurso());

        panelSur.add(btnNuevoAlumno);
        panelSur.add(btnInscribir);
        panelSur.add(btnDarDeBaja);
        panelSur.add(btnInformeDeudores);
        panelSur.add(btnActualizar);
        panelSur.add(btnVerAlumnos);

        add(panelSur, BorderLayout.SOUTH);

        cargarCursosDesdeBD();
    }

    private void cargarCursosDesdeBD() {
        String sql = "SELECT c.codigo, c.idioma, c.nivel, c.turno, c.cupo, " +
                     "COUNT(i.curso_codigo) AS inscriptos " +
                     "FROM cursos c " +
                     "LEFT JOIN inscripciones i ON c.codigo = i.curso_codigo " +
                     "GROUP BY c.codigo, c.idioma, c.nivel, c.turno, c.cupo";

        try (Connection con = Conexion.abrir();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String codigo = rs.getString("codigo");
                String idioma = rs.getString("idioma");
                String nivel = rs.getString("nivel");
                String turno = rs.getString("turno");
                int cupo = rs.getInt("cupo");
                int inscriptos = rs.getInt("inscriptos");
                int vacantes = cupo - inscriptos;

                modeloTabla.addRow(new Object[]{
                    codigo, idioma, nivel, turno, cupo, inscriptos, vacantes
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "No se pudo conectar con la base de datos para cargar los cursos. Intentá nuevamente más tarde.", 
                "Error de sistema", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refrescarTabla() {
        modeloTabla.setRowCount(0);
        cargarCursosDesdeBD();
    }

    private void confirmarYBorrarInscripcion() {
        int filaVista = tablaCursos.getSelectedRow();
        if (filaVista == -1) {
            JOptionPane.showMessageDialog(this, 
                "Elegí un curso de la tabla primero.", 
                "Ninguna fila seleccionada", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        int filaModelo = tablaCursos.convertRowIndexToModel(filaVista);
        String codigoCurso = (String) modeloTabla.getValueAt(filaModelo, 0);
        String nombreCurso = (String) modeloTabla.getValueAt(filaModelo, 1) + " - " + modeloTabla.getValueAt(filaModelo, 2);

        int respuesta = JOptionPane.showConfirmDialog(this, 
            "¿Estás seguro de dar de baja una inscripción del curso:\n[" + codigoCurso + "] " + nombreCurso + "?", 
            "Confirmar baja", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);

        if (respuesta == JOptionPane.YES_OPTION) {
            ejecutarBajaEnBD(codigoCurso);
        }
    }

    private void ejecutarBajaEnBD(String codigoCurso) {
        String dniAlumno = JOptionPane.showInputDialog(this, 
            "Ingresá el DNI del alumno cuya inscripción querés dar de baja para el curso " + codigoCurso + ":", 
            "Desinscribir alumno", 
            JOptionPane.QUESTION_MESSAGE);

        if (dniAlumno == null || dniAlumno.trim().isEmpty()) {
            return;
        }

        dniAlumno = dniAlumno.trim();
        String sqlBorrar = "DELETE FROM inscripciones WHERE alumno_dni = ? AND curso_codigo = ?";

        try (Connection con = Conexion.abrir();
             PreparedStatement ps = con.prepareStatement(sqlBorrar)) {
            
            ps.setString(1, dniAlumno);
            ps.setString(2, codigoCurso);

            int filasAfectadas = ps.executeUpdate();

            if (filasAfectadas > 0) {
                JOptionPane.showMessageDialog(this, 
                    "Inscripción dada de baja correctamente.", 
                    "Baja exitosa", 
                    JOptionPane.INFORMATION_MESSAGE);
                refrescarTabla();
            } else {
                JOptionPane.showMessageDialog(this, 
                    "No se encontró una inscripción activa para ese DNI en el curso seleccionado.", 
                    "Sin resultados", 
                    JOptionPane.WARNING_MESSAGE);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Ocurrió un error en la base de datos al procesar la baja. Intentá nuevamente.", 
                "Error de sistema", 
                JOptionPane.ERROR_MESSAGE);
        }
    }


private void mostrarAlumnosDelCurso() {
    int filaVista = tablaCursos.getSelectedRow();

    if (filaVista == -1) {
        JOptionPane.showMessageDialog(
            this,
            "Seleccioná un curso primero.",
            "Ningún curso seleccionado",
            JOptionPane.WARNING_MESSAGE
        );
        return;
    }

    int filaModelo = tablaCursos.convertRowIndexToModel(filaVista);
    String codigoCurso = (String) modeloTabla.getValueAt(filaModelo, 0);
    String nombreCurso = modeloTabla.getValueAt(filaModelo, 1)
            + " - " + modeloTabla.getValueAt(filaModelo, 2);

    String sql = "SELECT a.dni, a.nombre, a.apellido, a.correo " +
                 "FROM inscripciones i " +
                 "JOIN alumnos a ON i.alumno_dni = a.dni " +
                 "WHERE i.curso_codigo = ? " +
                 "ORDER BY a.apellido, a.nombre";

    DefaultTableModel modeloAlumnos = new DefaultTableModel(
        new String[]{"DNI", "Nombre", "Apellido", "Correo"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    try (Connection con = Conexion.abrir();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, codigoCurso);

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                modeloAlumnos.addRow(new Object[]{
                    rs.getString("dni"),
                    rs.getString("nombre"),
                    rs.getString("apellido"),
                    rs.getString("correo")
                });
            }
        }

        if (modeloAlumnos.getRowCount() == 0) {
            JOptionPane.showMessageDialog(
                this,
                "Todavía no hay alumnos inscriptos en " + nombreCurso,
                "Sin alumnos",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        JTable tablaAlumnos = new JTable(modeloAlumnos);
        tablaAlumnos.setAutoCreateRowSorter(true);

        JDialog ventana = new JDialog(
            this,
            "Alumnos de " + nombreCurso,
            true
        );

        ventana.setSize(700, 350);
        ventana.setLocationRelativeTo(this);
        ventana.setLayout(new BorderLayout());

        JLabel titulo = new JLabel(
            "Alumnos inscriptos en " + nombreCurso,
            SwingConstants.CENTER
        );

        titulo.setBorder(
            BorderFactory.createEmptyBorder(12, 10, 12, 10)
        );

        ventana.add(titulo, BorderLayout.NORTH);
        ventana.add(new JScrollPane(tablaAlumnos), BorderLayout.CENTER);

        ventana.setVisible(true);

    } catch (SQLException ex) {
        ex.printStackTrace();

        JOptionPane.showMessageDialog(
            this,
            "No se pudieron cargar los alumnos del curso.",
            "Error de base de datos",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new VentanaPrincipal().setVisible(true);
        });
    }
}