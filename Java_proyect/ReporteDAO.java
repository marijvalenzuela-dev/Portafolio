package dao;

import util.DatabaseConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReporteDAO {

    private Connection con() {
        return DatabaseConnection.getInstance().getConnection();
    }

    public List<Object[]> librosMasPrestados() throws SQLException {
        String sql = "SELECT l.titulo, l.autor, COUNT(p.id) AS veces "
                + "FROM libros l LEFT JOIN prestamos p ON p.id_libro = l.id "
                + "GROUP BY l.id, l.titulo, l.autor "
                + "ORDER BY veces DESC, l.titulo";
        List<Object[]> filas = new ArrayList<>();
        try (PreparedStatement ps = con().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                filas.add(new Object[]{rs.getString("titulo"), rs.getString("autor"), rs.getInt("veces")});
            }
        }
        return filas;
    }

    public List<Object[]> historialPorEstudiante(int idEstudiante) throws SQLException {
        String sql = "SELECT p.id, l.titulo, p.fecha_prestamo, p.fecha_devolucion, p.devuelto "
                + "FROM prestamos p JOIN libros l ON l.id = p.id_libro "
                + "WHERE p.id_estudiante = ? ORDER BY p.fecha_prestamo DESC";
        List<Object[]> filas = new ArrayList<>();
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            ps.setInt(1, idEstudiante);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LocalDate vence = aLocalDate(rs.getDate("fecha_devolucion"));
                    filas.add(new Object[]{
                            rs.getInt("id"),
                            rs.getString("titulo"),
                            aLocalDate(rs.getDate("fecha_prestamo")),
                            vence,
                            calcularEstado(rs.getBoolean("devuelto"), vence)
                    });
                }
            }
        }
        return filas;
    }

    public List<Object[]> librosEnPrestamo() throws SQLException {
        String sql = "SELECT l.titulo, e.nombre, e.curso, p.fecha_prestamo, p.fecha_devolucion "
                + "FROM prestamos p "
                + "JOIN libros l ON l.id = p.id_libro "
                + "JOIN estudiantes e ON e.id = p.id_estudiante "
                + "WHERE p.devuelto = FALSE ORDER BY p.fecha_devolucion";
        List<Object[]> filas = new ArrayList<>();
        try (PreparedStatement ps = con().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                LocalDate vence = aLocalDate(rs.getDate("fecha_devolucion"));
                filas.add(new Object[]{
                        rs.getString("titulo"),
                        rs.getString("nombre"),
                        rs.getString("curso"),
                        aLocalDate(rs.getDate("fecha_prestamo")),
                        vence,
                        calcularEstado(false, vence)
                });
            }
        }
        return filas;
    }

    private String calcularEstado(boolean devuelto, LocalDate vence) {
        if (devuelto) return "Devuelto";
        if (vence != null && LocalDate.now().isAfter(vence)) return "Atrasado";
        return "Pendiente";
    }

    private LocalDate aLocalDate(Date fecha) {
        return fecha == null ? null : fecha.toLocalDate();
    }
}
