package vista;

import modelo.Categoria;
import modelo.Libro;

import javax.swing.*;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Map;

/** Vista del módulo Libros: tabla + formulario + botones. La lógica está en LibroController. */
public class LibroPanel extends JPanel {

    private final DefaultTableModel modeloTabla = new DefaultTableModel(
            new String[]{"ID", "Título", "Autor", "ISBN", "Editorial", "Stock", "Categoría"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) { return false; }
    };
    private final JTable tabla = new JTable(modeloTabla);

    private final JTextField txtTitulo = new JTextField();
    private final JTextField txtAutor = new JTextField();
    private final JTextField txtIsbn = new JTextField();
    private final JTextField txtEditorial = new JTextField();
    private final JTextField txtStock = new JTextField();
    private final JComboBox<Categoria> cmbCategoria = new JComboBox<>();

    private final JButton btnAgregar = new JButton("Agregar");
    private final JButton btnActualizar = new JButton("Actualizar");
    private final JButton btnEliminar = new JButton("Eliminar");
    private final JButton btnLimpiar = new JButton("Limpiar");

    public LibroPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel formulario = new JPanel(new GridLayout(3, 4, 8, 8));
        formulario.add(new JLabel("Título:"));    formulario.add(txtTitulo);
        formulario.add(new JLabel("Autor:"));     formulario.add(txtAutor);
        formulario.add(new JLabel("ISBN:"));      formulario.add(txtIsbn);
        formulario.add(new JLabel("Editorial:")); formulario.add(txtEditorial);
        formulario.add(new JLabel("Stock:"));     formulario.add(txtStock);
        formulario.add(new JLabel("Categoría:")); formulario.add(cmbCategoria);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        botones.add(btnAgregar);
        botones.add(btnActualizar);
        botones.add(btnEliminar);
        botones.add(btnLimpiar);

        JPanel sur = new JPanel(new BorderLayout(5, 10));
        sur.add(formulario, BorderLayout.CENTER);
        sur.add(botones, BorderLayout.SOUTH);
        add(sur, BorderLayout.SOUTH);
    }

    // ---------- Datos del formulario ----------
    public String getTitulo() { return txtTitulo.getText().trim(); }
    public String getAutor() { return txtAutor.getText().trim(); }
    public String getIsbn() { return txtIsbn.getText().trim(); }
    public String getEditorial() { return txtEditorial.getText().trim(); }
    public String getStockTexto() { return txtStock.getText().trim(); }
    public Categoria getCategoriaSeleccionada() { return (Categoria) cmbCategoria.getSelectedItem(); }

    public int getIdSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) return -1;
        return (int) modeloTabla.getValueAt(fila, 0);
    }

    public void setLibros(List<Libro> libros, Map<Integer, String> nombresCategoria) {
        modeloTabla.setRowCount(0);
        for (Libro l : libros) {
            modeloTabla.addRow(new Object[]{
                    l.getId(), l.getTitulo(), l.getAutor(), l.getIsbn(), l.getEditorial(),
                    l.getStock(), nombresCategoria.getOrDefault(l.getIdCategoria(), "?")
            });
        }
    }

    public void setCategorias(List<Categoria> categorias) {
        cmbCategoria.removeAllItems();
        for (Categoria c : categorias) {
            cmbCategoria.addItem(c);
        }
    }

    public void mostrarLibro(Libro l) {
        txtTitulo.setText(l.getTitulo());
        txtAutor.setText(l.getAutor());
        txtIsbn.setText(l.getIsbn());
        txtEditorial.setText(l.getEditorial());
        txtStock.setText(String.valueOf(l.getStock()));
        for (int i = 0; i < cmbCategoria.getItemCount(); i++) {
            if (cmbCategoria.getItemAt(i).getId() == l.getIdCategoria()) {
                cmbCategoria.setSelectedIndex(i);
                break;
            }
        }
    }

    public void limpiarFormulario() {
        txtTitulo.setText("");
        txtAutor.setText("");
        txtIsbn.setText("");
        txtEditorial.setText("");
        txtStock.setText("");
        if (cmbCategoria.getItemCount() > 0) cmbCategoria.setSelectedIndex(0);
        tabla.clearSelection();
    }

    public void setModoLectura(boolean soloLectura) {
        boolean editable = !soloLectura;
        txtTitulo.setEnabled(editable);
        txtAutor.setEnabled(editable);
        txtIsbn.setEnabled(editable);
        txtEditorial.setEnabled(editable);
        txtStock.setEnabled(editable);
        cmbCategoria.setEnabled(editable);
        btnAgregar.setEnabled(editable);
        btnActualizar.setEnabled(editable);
        btnEliminar.setEnabled(editable);
    }

    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public void mostrarInfo(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Información", JOptionPane.INFORMATION_MESSAGE);
    }

    public boolean confirmar(String mensaje) {
        return JOptionPane.showConfirmDialog(this, mensaje, "Confirmar",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    public void addAgregarListener(ActionListener l) { btnAgregar.addActionListener(l); }
    public void addActualizarListener(ActionListener l) { btnActualizar.addActionListener(l); }
    public void addEliminarListener(ActionListener l) { btnEliminar.addActionListener(l); }
    public void addLimpiarListener(ActionListener l) { btnLimpiar.addActionListener(l); }
    public void addSeleccionListener(ListSelectionListener l) {
        tabla.getSelectionModel().addListSelectionListener(l);
    }
}
