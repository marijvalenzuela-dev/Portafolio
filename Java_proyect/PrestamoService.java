package servicio;

import dao.LibroDAO;
import dao.PrestamoDAO;
import modelo.Libro;
import modelo.Prestamo;
import util.DatabaseConnection;


import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

public class PrestamoService {
    private final LibroDAO libroDAO = new LibroDAO();
    private final PrestamoDAO prestamoDAO = new PrestamoDAO();

    public synchronized void registrarPrestamo (int idEstudiante, int idLibro, int diasPrestamo)
        throws SQLException {
        Connection con = DatabaseConnection.getInstance().getConnection();
        try {
            con.setAutoCommit(false);
            Libro libro = libroDAO.buscarPorId(idLibro);

            if (libro == null) {
                throw new IllegalArgumentException("El libro con is" + idLibro + "no existe");
            }
            if (libro.getStock() <= 0) {
                throw new IllegalStateException("Sin stock disponible de:" + libro.getTitulo());
            }

            LocalDate hoy = LocalDate.now();
            Prestamo prestamo = new Prestamo(0,idEstudiante,idLibro,hoy,hoy.plusDays(diasPrestamo),false);
            prestamoDAO.crear(prestamo);

            libro.setStock(libro.getStock()-1);
            libroDAO.actualizar(libro);

            con.commit();
        }catch (SQLException| RuntimeException e){
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(true);
        }
    }
    public synchronized void registrarDevolucion (int idPrestamo) throws SQLException{
        Connection con = DatabaseConnection.getInstance().getConnection();
        try {
            con.setAutoCommit(false);
            Prestamo prestamo = prestamoDAO.buscarPorId(idPrestamo);
            if (prestamo == null){
                throw new IllegalArgumentException("Este préstamo ya fue devuelto");
            }
            prestamoDAO.marcarDevuelto(idPrestamo);

            Libro libro = libroDAO.buscarPorId(prestamo.getIdLibro());
            libro.setStock(libro.getStock()+1);
            libroDAO.actualizar(libro);

            con.commit();
        }catch (SQLException|RuntimeException e) {
            con.rollback();
            throw e;
        }finally {
            con.setAutoCommit(true);
        }
    }
}
