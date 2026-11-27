package src;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class VentanaInscripcion extends JFrame {
    private JComboBox<AlumnoItem> comboAlumnos;
    private JComboBox<CursoItem> comboCursos;
    private InscripcionDAO inscripcionDAO;
    private AlumnoDAO alumnoDAO;
    private CursoDAO cursoDAO;

    public VentanaInscripcion() {
        super("Inscribir Alumno a Curso");
        this.inscripcionDAO = new InscripcionDAO();
        this.alumnoDAO = new AlumnoDAO();
        this.cursoDAO = new CursoDAO();

        setSize(450, 220);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(3, 2, 10, 15));

        add(new JLabel("  Seleccionar Alumno:"));
        comboAlumnos = new JComboBox<>();
        add(comboAlumnos);

        add(new JLabel("  Seleccionar Curso:"));
        comboCursos = new JComboBox<>();
        add(comboCursos);

        JButton btnInscribir = new JButton("Confirmar Inscripción");
        JButton btnCancelar = new JButton("Cancelar");

        btnInscribir.addActionListener(e -> realizarInscripcion());
        btnCancelar.addActionListener(e -> dispose());

        add(btnInscribir);
        add(btnCancelar);

        cargarDesplegables();
    }

    private void cargarDesplegables() {
        try {
            List<Alumno> alumnos = alumnoDAO.listarTodos();
            for (Alumno a : alumnos) {
                comboAlumnos.addItem(new AlumnoItem(a.getDni(), a.getApellido() + ", " + a.getNombre()));
            }

            List<Curso> cursos = cursoDAO.listarConVacantes();
            for (Curso c : cursos) {
                comboCursos.addItem(new CursoItem(c.getCodigo(), c.getIdioma() + " - " + c.getNivel() + " (" + c.getTurno() + ")"));
            }
        } catch (SQLException ex) {
            String mensaje = (ex.getSQLState() != null && ex.getSQLState().startsWith("08"))
                ? "No se pudo conectar con el servidor de base de datos. Verificá que MySQL esté encendido."
                : "No se pudieron cargar las listas de alumnos o cursos desde el servidor.";

            JOptionPane.showMessageDialog(this, mensaje, "Error de Conexión", JOptionPane.ERROR_MESSAGE);
            dispose();
        }
    }

    private void realizarInscripcion() {
        AlumnoItem alumnoSel = (AlumnoItem) comboAlumnos.getSelectedItem();
        CursoItem cursoSel = (CursoItem) comboCursos.getSelectedItem();

        if (alumnoSel == null || cursoSel == null) {
            JOptionPane.showMessageDialog(this, "Debés seleccionar un alumno y un curso.", "Selección incompleta", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            inscripcionDAO.inscribirAlumno(alumnoSel.getDni(), cursoSel.getCodigo());

            JOptionPane.showMessageDialog(this, "¡Inscripción realizada con éxito!", "Operación Exitosa", JOptionPane.INFORMATION_MESSAGE);
            dispose();

        } catch (CursoSinCupoException | AlumnoYaInscriptoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Aviso de Negocio", JOptionPane.WARNING_MESSAGE);

        } catch (SQLException ex) {
            String mensaje = (ex.getSQLState() != null && ex.getSQLState().startsWith("08"))
                ? "Se perdió la conexión con el servidor. La base de datos parece estar apagada."
                : "Ocurrió un inconveniente con la base de datos al procesar la inscripción.";

            JOptionPane.showMessageDialog(this, mensaje, "Error de Sistema", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static class AlumnoItem {
        private String dni, etiqueta;
        public AlumnoItem(String dni, String etiqueta) { this.dni = dni; this.etiqueta = etiqueta; }
        public String getDni() { return dni; }
        @Override public String toString() { return dni + " - " + etiqueta; }
    }

    private static class CursoItem {
        private String codigo, etiqueta;
        public CursoItem(String codigo, String etiqueta) { this.codigo = codigo; this.etiqueta = etiqueta; }
        public String getCodigo() { return codigo; }
        @Override public String toString() { return "[" + codigo + "] " + etiqueta; }
    }
}