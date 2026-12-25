package controlador;

import dao.EstudianteDAO;
import dao.LibroDAO;
import dao.PrestamoDAO;
import modelo.Estudiante;
import modelo.Libro;
import modelo.Prestamo;
import modelo.Usuario;
import servicio.PrestamoService;
import servicio.PrestamoTask;
import vista.PrestamoPanel;

import javax.swing.SwingUtilities;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PrestamoController {

    private final PrestamoPanel vista;
    private final PrestamoService servicio;   // instancia compartida entre todos los hilos
    private final PrestamoDAO prestamoDAO;
    private final LibroDAO libroDAO;
    private final EstudianteDAO estudianteDAO;
    private final Usuario usuario;
    private final boolean esBibliotecario;

    public PrestamoController(PrestamoPanel vista, PrestamoService servicio,
                              Usuario usuario, boolean esBibliotecario) {
        this.vista = vista;
        this.servicio = servicio;
        this.prestamoDAO = new PrestamoDAO();
        this.libroDAO = new LibroDAO();
        this.estudianteDAO = new EstudianteDAO();
        this.usuario = usuario;
        this.esBibliotecario = esBibliotecario;

        recargar();

        vista.addRegistrarListener(e -> registrarPrestamo());
        vista.addDevolverListener(e -> registrarDevolucion());
        vista.addActualizarListener(e -> recargar());

        vista.setModoLectura(!esBibliotecario);
    }

    private void recargar() {
        try {
            List<Estudiante> estudiantes = estudianteDAO.listar();
            List<Libro> libros = libroDAO.listar();

            Map<Integer, String> nombres = new HashMap<>();
            for (Estudiante e : estudiantes) nombres.put(e.getId(), e.getNombre());
            Map<Integer, String> titulos = new HashMap<>();
            for (Libro l : libros) titulos.put(l.getId(), l.getTitulo());

            vista.setEstudiantes(estudiantes);
            vista.setLibros(libros);
            vista.setPrestamos(prestamosVisibles(estudiantes), nombres, titulos);
        } catch (SQLException ex) {
            vista.mostrarError("No se pudieron cargar los datos: " + ex.getMessage());
        }
    }

    private List<Prestamo> prestamosVisibles(List<Estudiante> estudiantes) throws SQLException {
        if (esBibliotecario) {
            return prestamoDAO.listar();
        }
        for (Estudiante e : estudiantes) {
            if (e.getCorreo() != null && e.getCorreo().equalsIgnoreCase(usuario.getCorreo())) {
                return prestamoDAO.listarPorEstudiante(e.getId());
            }
        }
        return new ArrayList<>();
    }

    private void registrarPrestamo() {
        Estudiante estudiante = vista.getEstudianteSeleccionado();
        Libro libro = vista.getLibroSeleccionado();
        if (estudiante == null || libro == null) {
            vista.mostrarError("Selecciona un estudiante y un libro.");
            return;
        }

        vista.setOcupado(true);

        PrestamoTask tarea = new PrestamoTask(servicio, estudiante.getId(), libro.getId(), vista.getDias(),
                mensaje -> SwingUtilities.invokeLater(() -> {
                    vista.setOcupado(false);
                    vista.mostrarInfo(mensaje);
                    recargar();
                }),
                mensaje -> SwingUtilities.invokeLater(() -> {
                    vista.setOcupado(false);
                    vista.mostrarError(mensaje);
                    recargar();
                }));
        new Thread(tarea, "Hilo-Prestamo").start();
    }

    private void registrarDevolucion() {
        int idPrestamo = vista.getIdPrestamoSeleccionado();
        if (idPrestamo < 0) {
            vista.mostrarError("Selecciona un préstamo de la tabla.");
            return;
        }

        new Thread(() -> {
            try {
                servicio.registrarDevolucion(idPrestamo);
                SwingUtilities.invokeLater(() -> {
                    vista.mostrarInfo("Devolución registrada.");
                    recargar();
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    vista.mostrarError("No se pudo registrar la devolución: " + ex.getMessage());
                    recargar();
                });
            }
        }, "Hilo-Devolucion").start();
    }
}