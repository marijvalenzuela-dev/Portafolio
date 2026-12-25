package controlador;

import dao.EstudianteDAO;
import dao.ReporteDAO;
import modelo.Estudiante;
import vista.ReportePanel;

import java.sql.SQLException;
import java.util.List;

public class ReporteController {

    private final ReportePanel vista;
    private final ReporteDAO reporteDAO;

    public ReporteController(ReportePanel vista, ReporteDAO reporteDAO, EstudianteDAO estudianteDAO) {
        this.vista = vista;
        this.reporteDAO = reporteDAO;

        try {
            vista.setEstudiantes(estudianteDAO.listar());
        } catch (SQLException ex) {
            vista.mostrarError("No se pudieron cargar los estudiantes: " + ex.getMessage());
        }

        vista.addGenerarListener(e -> generar());
        generar(); // muestra el primer reporte al abrir
    }

    private void generar() {
        String tipo = vista.getTipoSeleccionado();
        try {
            switch (tipo) {
                case ReportePanel.MAS_PRESTADOS -> vista.setResultado(
                        new String[]{"Libro", "Autor", "Veces prestado"},
                        reporteDAO.librosMasPrestados());

                case ReportePanel.HISTORIAL -> {
                    Estudiante estudiante = vista.getEstudianteSeleccionado();
                    if (estudiante == null) {
                        vista.mostrarError("Selecciona un estudiante.");
                        return;
                    }
                    List<Object[]> filas = reporteDAO.historialPorEstudiante(estudiante.getId());
                    vista.setResultado(
                            new String[]{"ID", "Libro", "Fecha préstamo", "Vence", "Estado"}, filas);
                }

                case ReportePanel.EN_PRESTAMO -> vista.setResultado(
                        new String[]{"Libro", "Estudiante", "Curso", "Fecha préstamo", "Vence", "Estado"},
                        reporteDAO.librosEnPrestamo());

                default -> vista.mostrarError("Tipo de reporte desconocido.");
            }
        } catch (SQLException ex) {
            vista.mostrarError("No se pudo generar el reporte: " + ex.getMessage());
        }
    }
}
