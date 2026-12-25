package vista;

import controlador.EstudianteController;
import controlador.LibroController;
import controlador.LoginController;
import controlador.PrestamoController;
import controlador.ReporteController;
import dao.CategoriaDAO;
import dao.EstudianteDAO;
import dao.LibroDAO;
import dao.ReporteDAO;
import dao.UsuarioDAO;
import modelo.Usuario;
import servicio.PrestamoService;

import javax.swing.*;
import java.awt.*;

public class MenuPrincipalFrame extends JFrame {

    private final Usuario usuario;
    private final boolean esBibliotecario;

    private final PrestamoService prestamoService = new PrestamoService();

    private final JButton btnLibros = new JButton("Libros");
    private final JButton btnEstudiantes = new JButton("Estudiantes");
    private final JButton btnPrestamos = new JButton("Préstamos y devoluciones");
    private final JButton btnReportes = new JButton("Reportes");
    private final JButton btnCerrarSesion = new JButton("Cerrar sesión");

    public MenuPrincipalFrame(Usuario usuario) {
        this.usuario = usuario;
        this.esBibliotecario = "BIBLIOTECARIO".equalsIgnoreCase(usuario.getRol());

        setTitle("Biblioteca Escolar - Menú principal");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(420, 380);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel bienvenida = new JLabel(
                "<html>Bienvenido/a, <b>" + usuario.getNombre() + "</b><br>Rol: "
                        + usuario.getRol() + "</html>");
        panel.add(bienvenida, BorderLayout.NORTH);

        JPanel botones = new JPanel(new GridLayout(5, 1, 8, 8));
        botones.add(btnLibros);
        botones.add(btnEstudiantes);
        botones.add(btnPrestamos);
        botones.add(btnReportes);
        botones.add(btnCerrarSesion);
        panel.add(botones, BorderLayout.CENTER);

        setContentPane(panel);

        aplicarPermisos();
        configurarAcciones();
    }

    private void aplicarPermisos() {
        btnEstudiantes.setEnabled(esBibliotecario);
        btnReportes.setEnabled(esBibliotecario);
    }

    private void configurarAcciones() {
        btnLibros.addActionListener(e -> abrirLibros());
        btnEstudiantes.addActionListener(e -> abrirEstudiantes());
        btnPrestamos.addActionListener(e -> abrirPrestamos());
        btnReportes.addActionListener(e -> abrirReportes());

        btnCerrarSesion.addActionListener(e -> {
            dispose();
            LoginFrame login = new LoginFrame();
            new LoginController(login, new UsuarioDAO());
            login.setVisible(true);
        });
    }

    private void abrirLibros() {
        LibroPanel panel = new LibroPanel();
        new LibroController(panel, new LibroDAO(), new CategoriaDAO(), esBibliotecario);
        mostrarDialogo("Libros", panel, 850, 520);
    }

    private void abrirEstudiantes() {
        EstudiantePanel panel = new EstudiantePanel();
        new EstudianteController(panel, new EstudianteDAO());
        mostrarDialogo("Estudiantes", panel, 850, 480);
    }

    private void abrirPrestamos() {
        PrestamoPanel panel = new PrestamoPanel();
        new PrestamoController(panel, prestamoService, usuario, esBibliotecario);
        mostrarDialogo("Préstamos y devoluciones", panel, 1000, 560);
    }

    private void abrirReportes() {
        ReportePanel panel = new ReportePanel();
        new ReporteController(panel, new ReporteDAO(), new EstudianteDAO());
        mostrarDialogo("Reportes", panel, 900, 520);
    }

    private void mostrarDialogo(String titulo, JPanel panel, int ancho, int alto) {
        JDialog dialogo = new JDialog(this, titulo, true);
        dialogo.setContentPane(panel);
        dialogo.setSize(ancho, alto);
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }
}