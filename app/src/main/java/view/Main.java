package view;

import controller.Kontroladorea;
import dao.ErabiltzaileaDAO;
import util.AplikazioHobespenak;
import util.I18n;
import web.KatalogoWebZerbitzaria;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        AplikazioHobespenak.kargatu();
        I18n.setHizkuntza(AplikazioHobespenak.getHizkuntza());
        UiTema.aplikatuGaia(AplikazioHobespenak.isModuIluna());
        KatalogoWebZerbitzaria.abiaraziAtzekoPlanoan();
        Runtime.getRuntime().addShutdownHook(new Thread(KatalogoWebZerbitzaria::gelditu));

        SwingUtilities.invokeLater(() -> {
            LoginIkuspegia loginVista = new LoginIkuspegia();
            ErabiltzaileaDAO erabDAO = new ErabiltzaileaDAO();
            new Kontroladorea(loginVista, erabDAO);
            loginVista.setVisible(true);
        });
    }
}
