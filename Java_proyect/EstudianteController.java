package controlador;

import dao.EstudianteDAO;
import modelo.Estudiante;
import vista.EstudiantePanel;

import java.sql.SQLException;

public class EstudianteController {

    private final EstudiantePanel vista;
    private final EstudianteDAO dao;

    public EstudianteController(EstudiantePanel vista, EstudianteDAO dao) {
        this.vista = vista;
        this.dao = dao;

        cargarTabla();

        vista.addAgregarListener(e -> agregar());
        vista.addActualizarListener(e -> actualizar());
        vista.addEliminarListener(e -> eliminar());
        vista.addLimpiarListener(e -> vista.limpiarFormulario());
        vista.addSeleccionListener(e -> {
            if (!e.getValueIsAdjusting()) mostrarSeleccionado();
        });
    }

    private void cargarTabla() {
        try {
            vista.setEstudiantes(dao.listar());
        } catch (SQLException ex) {
            vista.mostrarError("No se pudieron cargar los estudiantes: " + ex.getMessage());
        }
    }

    private void mostrarSeleccionado() {
        int id = vista.getIdSeleccionado();
        if (id < 0) return;
        try {
            Estudiante e = dao.buscarPorId(id);
            if (e != null) vista.mostrarEstudiante(e);
        } catch (SQLException ex) {
            vista.mostrarError("Error al leer el estudiante: " + ex.getMessage());
        }
    }

    private Estudiante leerFormulario(int id) {
        String nombre = vista.getNombre();
        String rut = vista.getRut();
        String curso = vista.getCurso();
        String correo = vista.getCorreo();

        if (nombre.isEmpty() || rut.isEmpty() || curso.isEmpty() || correo.isEmpty()) {
            vista.mostrarError("Todos los campos son obligatorios.");
            return null;
        }
        if (!correo.contains("@")) {
            vista.mostrarError("El correo no es válido.");
            return null;
        }
        return new Estudiante(id, nombre, rut, curso, correo);
    }

    private void agregar() {
        Estudiante estudiante = leerFormulario(0);
        if (estudiante == null) return;
        try {
            dao.crear(estudiante);
            cargarTabla();
            vista.limpiarFormulario();
            vista.mostrarInfo("Estudiante agregado correctamente.");
        } catch (SQLException ex) {
            vista.mostrarError("No se pudo agregar (¿RUT repetido?): " + ex.getMessage());
        }
    }

    private void actualizar() {
        int id = vista.getIdSeleccionado();
        if (id < 0) {
            vista.mostrarError("Selecciona un estudiante de la tabla para actualizarlo.");
            return;
        }
        Estudiante estudiante = leerFormulario(id);
        if (estudiante == null) return;
        try {
            dao.actualizar(estudiante);
            cargarTabla();
            vista.limpiarFormulario();
            vista.mostrarInfo("Estudiante actualizado correctamente.");
        } catch (SQLException ex) {
            vista.mostrarError("No se pudo actualizar: " + ex.getMessage());
        }
    }

    private void eliminar() {
        int id = vista.getIdSeleccionado();
        if (id < 0) {
            vista.mostrarError("Selecciona un estudiante de la tabla para eliminarlo.");
            return;
        }
        if (!vista.confirmar("¿Seguro que quieres eliminar este estudiante?")) return;
        try {
            dao.eliminar(id);
            cargarTabla();
            vista.limpiarFormulario();
            vista.mostrarInfo("Estudiante eliminado.");
        } catch (SQLException ex) {
            vista.mostrarError("No se pudo eliminar. Si el estudiante tiene préstamos registrados, "
                    + "no se puede borrar.\nDetalle: " + ex.getMessage());
        }
    }
}
