package vista;

import modelo.Estudiante;
import modelo.Libro;
import modelo.Prestamo;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Map;

public class PrestamoPanel extends JPanel {

    private final JComboBox<Estudiante> cmbEstudiante = new JComboBox<>();
    private final JComboBox<Libro> cmbLibro = new JComboBox<>();
    private final JSpinner spnDias = new JSpinner(new SpinnerNumberModel(14, 1, 60, 1));

    private final JButton btnRegistrar = new JButton("Registrar préstamo");
    private final JButton btnDevolver = new JButton("Registrar devolución");
    private final JButton btnActualizar = new JButton("Actualizar lista");

    private final DefaultTableModel modeloTabla = new DefaultTableModel(
            new String[]{"ID", "Estudiante", "Libro", "Fecha préstamo", "Vence", "Estado"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) { return false; }
    };
    private final JTable tabla = new JTable(modeloTabla);

    private boolean soloLectura = false;

    public PrestamoPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        cmbLibro.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Libro l) {
                    setText(l.getTitulo() + " (stock: " + l.getStock() + ")");
                }
                return this;
            }
        });

        JPanel nuevo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        nuevo.setBorder(BorderFactory.createTitledBorder("Nuevo préstamo"));
        nuevo.add(new JLabel("Estudiante:"));
        nuevo.add(cmbEstudiante);
        nuevo.add(new JLabel("Libro:"));
        nuevo.add(cmbLibro);
        nuevo.add(new JLabel("Días:"));
        nuevo.add(spnDias);
        nuevo.add(btnRegistrar);
        add(nuevo, BorderLayout.NORTH);

        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        acciones.add(btnDevolver);
        acciones.add(btnActualizar);
        add(acciones, BorderLayout.SOUTH);
    }

    public Estudiante getEstudianteSeleccionado() { return (Estudiante) cmbEstudiante.getSelectedItem(); }
    public Libro getLibroSeleccionado() { return (Libro) cmbLibro.getSelectedItem(); }
    public int getDias() { return (int) spnDias.getValue(); }

    public int getIdPrestamoSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) return -1;
        return (int) modeloTabla.getValueAt(fila, 0);
    }

    public void setEstudiantes(List<Estudiante> estudiantes) {
        cmbEstudiante.removeAllItems();
        for (Estudiante e : estudiantes) cmbEstudiante.addItem(e);
    }

    public void setLibros(List<Libro> libros) {
        cmbLibro.removeAllItems();
        for (Libro l : libros) cmbLibro.addItem(l);
    }

    public void setPrestamos(List<Prestamo> prestamos,
                             Map<Integer, String> nombresEstudiante,
                             Map<Integer, String> titulosLibro) {
        modeloTabla.setRowCount(0);
        for (Prestamo p : prestamos) {
            String estado = p.isDevuelto() ? "Devuelto" : (p.estaAtrasado() ? "Atrasado" : "Pendiente");
            modeloTabla.addRow(new Object[]{
                    p.getId(),
                    nombresEstudiante.getOrDefault(p.getIdEstudiante(), "?"),
                    titulosLibro.getOrDefault(p.getIdLibro(), "?"),
                    p.getFechaPrestamo(),
                    p.getFechaDevolucion(),
                    estado
            });
        }
    }

    public void setModoLectura(boolean soloLectura) {
        this.soloLectura = soloLectura;
        cmbEstudiante.setEnabled(!soloLectura);
        cmbLibro.setEnabled(!soloLectura);
        spnDias.setEnabled(!soloLectura);
        btnRegistrar.setEnabled(!soloLectura);
        btnDevolver.setEnabled(!soloLectura);
    }

    public void setOcupado(boolean ocupado) {
        btnRegistrar.setEnabled(!ocupado && !soloLectura);
    }

    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public void mostrarInfo(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Información", JOptionPane.INFORMATION_MESSAGE);
    }

    public void addRegistrarListener(ActionListener l) { btnRegistrar.addActionListener(l); }
    public void addDevolverListener(ActionListener l) { btnDevolver.addActionListener(l); }
    public void addActualizarListener(ActionListener l) { btnActualizar.addActionListener(l); }
}