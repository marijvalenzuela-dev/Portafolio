package controlador;

import dao.UsuarioDAO;
import modelo.Usuario;
import vista.LoginFrame;
import vista.MenuPrincipalFrame;

import java.sql.SQLException;


public class LoginController {

    private final LoginFrame vista;
    private final UsuarioDAO usuarioDAO;

    public LoginController(LoginFrame vista, UsuarioDAO usuarioDAO) {
        this.vista = vista;
        this.usuarioDAO = usuarioDAO;
        this.vista.addIngresarListener (e -> iniciarSesion());
    }

    private void iniciarSesion() {
        String correo = vista.getCorreo();
        String contrasena = vista.getContrasena();

        if (correo.isEmpty() || contrasena.isEmpty()) {
            vista.mostrarError("Ingresa tu correo y tu contraseña.");
            return;
        }

        try {
            Usuario usuario = usuarioDAO.autenticar(correo, contrasena);
            if (usuario == null) {
                vista.mostrarError("Correo o contraseña incorrectos.");
                vista.limpiarContrasena();
                return;
            }
            vista.dispose();
            new MenuPrincipalFrame(usuario).setVisible(true);
        } catch (SQLException ex) {
            vista.mostrarError("Error de base de datos: " + ex.getMessage());
        }
    }
}