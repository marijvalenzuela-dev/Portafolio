package main;

import controlador.LoginController;
import dao.UsuarioDAO;
import vista.LoginFrame;

import javax.swing.*;


public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LoginFrame login = new LoginFrame();
            new LoginController(login, new UsuarioDAO());
            login.setVisible(true);
        });
    }
}