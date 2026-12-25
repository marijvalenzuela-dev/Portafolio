package controlador;

import dao.CategoriaDAO;
import dao.LibroDAO;
import modelo.Categoria;
import modelo.Libro;
import vista.LibroPanel;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class LibroController {

    private final LibroPanel vista;
    private final LibroDAO libroDAO;
    private final CategoriaDAO categoriaDAO;

    public LibroController(LibroPanel vista, LibroDAO libroDAO, CategoriaDAO categoriaDAO,
                           boolean puedeEditar) {
        this.vista = vista;
        this.libroDAO = libroDAO;
        this.categoriaDAO = categoriaDAO;

        cargarCategorias();
        cargarTabla();

        vista.addAgregarListener(e -> agregar());
        vista.addActualizarListener(e -> actualizar());
        vista.addEliminarListener(e -> eliminar());
        vista.addLimpiarListener(e -> vista.limpiarFormulario());
        vista.addSeleccionListener(e -> {
            if (!e.getValueIsAdjusting()) mostrarSeleccionado();
        });

        vista.setModoLectura(!puedeEditar);
    }

    private void cargarCategorias() {
        try {
            vista.setCategorias(categoriaDAO.listar());
        } catch (SQLException ex) {
            vista.mostrarError("No se pudieron cargar las categorías: " + ex.getMessage());
        }
    }

    private void cargarTabla() {
        try {
            Map<Integer, String> nombres = new HashMap<>();
            for (Categoria c : categoriaDAO.listar()) {
                nombres.put(c.getId(), c.getNombre());
            }
            vista.setLibros(libroDAO.listar(), nombres);
        } catch (SQLException ex) {
            vista.mostrarError("No se pudieron cargar los libros: " + ex.getMessage());
        }
    }

    private void mostrarSeleccionado() {
        int id = vista.getIdSeleccionado();
        if (id < 0) return;
        try {
            Libro libro = libroDAO.buscarPorId(id);
            if (libro != null) vista.mostrarLibro(libro);
        } catch (SQLException ex) {
            vista.mostrarError("Error al leer el libro: " + ex.getMessage());
        }
    }

    private Libro leerFormulario(int id) {
        String titulo = vista.getTitulo();
        String autor = vista.getAutor();
        String isbn = vista.getIsbn();
        Categoria categoria = vista.getCategoriaSeleccionada();

        if (titulo.isEmpty() || autor.isEmpty() || isbn.isEmpty()) {
            vista.mostrarError("Título, autor e ISBN son obligatorios.");
            return null;
        }
        if (categoria == null) {
            vista.mostrarError("Selecciona una categoría.");
            return null;
        }
        int stock;
        try {
            stock = Integer.parseInt(vista.getStockTexto());
            if (stock < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            vista.mostrarError("El stock debe ser un número entero mayor o igual a 0.");
            return null;
        }
        return new Libro(id, titulo, autor, isbn, vista.getEditorial(), stock, categoria.getId());
    }

    private void agregar() {
        Libro libro = leerFormulario(0);
        if (libro == null) return;
        try {
            libroDAO.crear(libro);
            cargarTabla();
            vista.limpiarFormulario();
            vista.mostrarInfo("Libro agregado correctamente.");
        } catch (SQLException ex) {
            vista.mostrarError("No se pudo agregar el libro (¿ISBN repetido?): " + ex.getMessage());
        }
    }

    private void actualizar() {
        int id = vista.getIdSeleccionado();
        if (id < 0) {
            vista.mostrarError("Selecciona un libro de la tabla para actualizarlo.");
            return;
        }
        Libro libro = leerFormulario(id);
        if (libro == null) return;
        try {
            libroDAO.actualizar(libro);
            cargarTabla();
            vista.limpiarFormulario();
            vista.mostrarInfo("Libro actualizado correctamente.");
        } catch (SQLException ex) {
            vista.mostrarError("No se pudo actualizar el libro: " + ex.getMessage());
        }
    }

    private void eliminar() {
        int id = vista.getIdSeleccionado();
        if (id < 0) {
            vista.mostrarError("Selecciona un libro de la tabla para eliminarlo.");
            return;
        }
        if (!vista.confirmar("¿Seguro que quieres eliminar este libro?")) return;
        try {
            libroDAO.eliminar(id);
            cargarTabla();
            vista.limpiarFormulario();
            vista.mostrarInfo("Libro eliminado.");
        } catch (SQLException ex) {
            vista.mostrarError("No se pudo eliminar. Si el libro tiene préstamos registrados, "
                    + "no se puede borrar.\nDetalle: " + ex.getMessage());
        }
    }
}