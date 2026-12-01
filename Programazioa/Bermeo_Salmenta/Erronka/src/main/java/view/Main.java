package view;

import com.formdev.flatlaf.FlatLightLaf;
import controller.Kontroladorea;
import dao.ErabiltzaileaDAO;

import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        try {
            FlatLightLaf.setup();
            UIManager.put("Button.arc", 8);
            UIManager.put("Component.arc", 8);
            UIManager.put("TextComponent.arc", 8);
            UIManager.put("ScrollBar.width", 10);
            UIManager.put("Table.showHorizontalLines", true);
            UIManager.put("TableHeader.background", UiTema.NAVY);
            UIManager.put("TableHeader.foreground", Color.WHITE);
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
        }
        SwingUtilities.invokeLater(() -> {
            LoginIkuspegia loginVista = new LoginIkuspegia();
            ErabiltzaileaDAO erabDAO = new ErabiltzaileaDAO();
            new Kontroladorea(loginVista, erabDAO);
            loginVista.setVisible(true);
        });
    }
}
