/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */

import aplikasilaundry.controller.LoginController;
import aplikasilaundry.view.LoginFrame;
import javax.swing.SwingUtilities;

public class AplikasiLaundry {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LoginFrame login = new LoginFrame();
            new LoginController(login);
            login.setLocationRelativeTo(null);
            login.setVisible(true);
        });
    }
}
