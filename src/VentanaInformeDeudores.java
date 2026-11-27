package src;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class VentanaInformeDeudores extends JFrame {
    private JTable tablaDeudores;
    private DefaultTableModel modeloTabla;
    private ReporteDAO reporteDAO;

    public VentanaInformeDeudores() {
        super("Informe de Alumnos Deudores");
        this.reporteDAO = new ReporteDAO();

        setSize(750, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JLabel titulo = new JLabel("Listado de Cuotas Impagas", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 16));
        titulo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(titulo, BorderLayout.NORTH);

        String[] columnas = {"DNI", "Alumno", "Curso", "Mes", "Importe"};

        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public Class<?> getColumnClass(int columna) {
                return (columna == 4) ? Double.class : String.class;
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaDeudores = new JTable(modeloTabla);
        tablaDeudores.setAutoCreateRowSorter(true);

        add(new JScrollPane(tablaDeudores), BorderLayout.CENTER);

        cargarDeudores();
    }

    private void cargarDeudores() {
        try {
            List<ReporteDAO.DeudorDTO> lista = reporteDAO.obtenerDeudores();
            
            for (ReporteDAO.DeudorDTO d : lista) {
                modeloTabla.addRow(new Object[]{
                    d.getDni(),
                    d.getAlumno(),
                    d.getCurso(),
                    d.getMes(),
                    d.getImporte()
                });
            }

            if (lista.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "No se registran deudores con cuotas impagas en este momento.", 
                    "Informe limpio", 
                    JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, 
                "No se pudo generar el informe de deudores por un problema de conexión con la base de datos.", 
                "Error al consultar", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
}