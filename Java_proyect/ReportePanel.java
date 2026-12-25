package vista;

import modelo.Estudiante;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;

public class ReportePanel extends JPanel {

    public static final String MAS_PRESTADOS = "Libros más prestados";
    public static final String HISTORIAL = "Historial por estudiante";
    public static final String EN_PRESTAMO = "Libros actualmente en préstamo";

    private final JComboBox<String> cmbTipo =
            new JComboBox<>(new String[]{MAS_PRESTADOS, HISTORIAL, EN_PRESTAMO});
    private final JComboBox<Estudiante> cmbEstudiante = new JComboBox<>();
    private final JButton btnGenerar = new JButton("Generar reporte");

    private final JTable tabla = new JTable();
    private final JLabel lblResumen = new JLabel(" ");

    public ReportePanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        filtros.setBorder(BorderFactory.createTitledBorder("Reporte"));
        filtros.add(new JLabel("Tipo:"));
        filtros.add(cmbTipo);
        filtros.add(new JLabel("Estudiante:"));
        filtros.add(cmbEstudiante);
        filtros.add(btnGenerar);
        add(filtros, BorderLayout.NORTH);

        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(lblResumen, BorderLayout.SOUTH);

        cmbTipo.addActionListener(e -> actualizarFiltros());
        actualizarFiltros();
    }

    private void actualizarFiltros() {
        cmbEstudiante.setEnabled(HISTORIAL.equals(cmbTipo.getSelectedItem()));
    }

    public String getTipoSeleccionado() { return (String) cmbTipo.getSelectedItem(); }
    public Estudiante getEstudianteSeleccionado() { return (Estudiante) cmbEstudiante.getSelectedItem(); }

    public void setEstudiantes(List<Estudiante> estudiantes) {
        cmbEstudiante.removeAllItems();
        for (Estudiante e : estudiantes) cmbEstudiante.addItem(e);
    }

    public void setResultado(String[] columnas, List<Object[]> filas) {
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) { return false; }
        };
        for (Object[] fila : filas) modelo.addRow(fila);
        tabla.setModel(modelo);
        lblResumen.setText(filas.size() + " registro(s)");
    }

    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public void addGenerarListener(ActionListener l) { btnGenerar.addActionListener(l); }
}