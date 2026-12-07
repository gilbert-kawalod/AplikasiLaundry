/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package aplikasilaundry.controller;
/**
 *
 * @author kawal
 */
import aplikasilaundry.model.User;
import aplikasilaundry.model.UserDAO;
import aplikasilaundry.view.LoginFrame;
import aplikasilaundry.view.mainframe;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class LoginController {
    private final LoginFrame view;
    private final UserDAO dao = new UserDAO();

    public LoginController(LoginFrame view) {
        this.view = view;
        view.addLoginListener(e -> login());
    }

    private void login() {
        try {
            User user = dao.cekLogin(view.getUsername(), view.getPassword());
            if (user == null) {
                JOptionPane.showMessageDialog(view, "Username atau password salah");
                return;
            }
            mainframe utama = new mainframe();
            utama.setUser(user);
            utama.setLocationRelativeTo(null);
            utama.setVisible(true);
            view.dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(view, "Error database: " + ex.getMessage());
        }
    }
}
