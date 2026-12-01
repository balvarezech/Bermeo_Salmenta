package dao;

import Logger.LoggerHtml;
import model.Administraria;
import model.Erabiltzailea;
import model.Salmentaerabiltzailea;

import java.sql.*;
import java.util.ArrayList;
import java.util.Locale;

/**
 * Erabiltzaileen datu-baseko eragiketak kudeatzen dituen klasea (DAO: Data Access Object).
 *
 * @author Beñat eta Jon Ander
 * @version 01/05/2026
 */
public class ErabiltzaileaDAO {

    /**
     * Datu-baseko erabiltzaile guztiak lortzen ditu String formatuan.
     */
    public ArrayList<String> lortuErabiltzaileGuztiak() {
        ArrayList<String> lista = new ArrayList<>();
        String sql = "SELECT idErabiltzailea, erabiltzaileIzena, abizena, erabiltzailea, rola, email FROM erabiltzailea ORDER BY idErabiltzailea ASC";

        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String lerroa = rs.getInt("idErabiltzailea") + ";;"
                        + rs.getString("erabiltzaileIzena") + ";;"
                        + rs.getString("abizena") + ";;"
                        + rs.getString("erabiltzailea") + ";;"
                        + rs.getString("rola") + ";;"
                        + rs.getString("email");
                lista.add(lerroa);
            }
            LoggerHtml.logActivity("Erabiltzaile guztiak lortu dira datu-basetik.");
        } catch (SQLException e) {
            System.err.println("Errorea erabiltzaileak kargatzean, fitxategi bitarrera pasatzen: " + e.getMessage());
            LoggerHtml.logError("Errorea erabiltzaileak kargatzean, datu-basetik", e);
            ArrayList<Erabiltzailea> erabiltzaileak = kargatuErabiltzaileakFitxategitik();
            for (Erabiltzailea er : erabiltzaileak) {
                String rola = (er instanceof Administraria) ? "administraria" : "salmenta_erabiltzailea";
                String lerroa = er.getId() + ";;" + er.getIzena() + ";;" + er.getAbizena() + ";;" + er.getErabiltzailea() + ";;" + rola + ";;" + er.getEmaila();
                lista.add(lerroa);
            }
        }
        return lista;
    }

    public boolean gehituErabiltzailea(String izena, String abizena, String erab, String pass, String rola, String email) {
        String sql = "INSERT INTO erabiltzailea (erabiltzaileIzena, abizena, erabiltzailea, pasahitza, rola, email) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql)) {
            ps.setString(1, izena);
            ps.setString(2, abizena);
            ps.setString(3, erab);
            ps.setString(4, pass);
            ps.setString(5, rola);
            ps.setString(6, email);
            boolean arrakasta = ps.executeUpdate() > 0;
            if (arrakasta) {
                gordeErabiltzaileakFitxategian();
                LoggerHtml.logActivity("Erabiltzaile berria gehitu da: " + erab);
            }
            return arrakasta;
        } catch (SQLException e) {
            System.err.println("ERROREA erabiltzailea gehitzean: " + e.getMessage());
            LoggerHtml.logError("Errorea erabiltzailea (" + erab + ") gehitzean", e);
            return false;
        }
    }

    public boolean eguneratuErabiltzailea(int id, String izena, String abizena, String erab, String pass, String rola, String email) {
        String sql;
        boolean updatePass = (pass != null && !pass.trim().isEmpty());

        if (updatePass) {
            sql = "UPDATE erabiltzailea SET erabiltzaileIzena = ?, abizena = ?, erabiltzailea = ?, pasahitza = ?, rola = ?, email = ? WHERE idErabiltzailea = ?";
        } else {
            sql = "UPDATE erabiltzailea SET erabiltzaileIzena = ?, abizena = ?, erabiltzailea = ?, rola = ?, email = ? WHERE idErabiltzailea = ?";
        }

        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql)) {
            ps.setString(1, izena);
            ps.setString(2, abizena);
            ps.setString(3, erab);

            if (updatePass) {
                ps.setString(4, pass);
                ps.setString(5, rola);
                ps.setString(6, email);
                ps.setInt(7, id);
            } else {
                ps.setString(4, rola);
                ps.setString(5, email);
                ps.setInt(6, id);
            }
            boolean arrakasta = ps.executeUpdate() > 0;
            if (arrakasta) {
                gordeErabiltzaileakFitxategian();
                LoggerHtml.logActivity("Erabiltzailea (" + id + ") eguneratu da.");
            }
            return arrakasta;
        } catch (SQLException e) {
            System.err.println("ERROREA erabiltzailea eguneratzean: " + e.getMessage());
            LoggerHtml.logError("Errorea erabiltzailea (" + id + ") eguneratzean", e);
            return false;
        }
    }

    public boolean ezabatuErabiltzailea(int id) {
        String sql = "DELETE FROM erabiltzailea WHERE idErabiltzailea = ?";
        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql)) {
            ps.setInt(1, id);
            boolean arrakasta = ps.executeUpdate() > 0;
            if (arrakasta) {
                gordeErabiltzaileakFitxategian();
                LoggerHtml.logActivity("Erabiltzailea (" + id + ") ezabatu da.");
            }
            return arrakasta;
        } catch (SQLException e) {
            System.err.println("ERROREA erabiltzailea ezabatzean: " + e.getMessage());
            LoggerHtml.logError("Errorea erabiltzailea (" + id + ") ezabatzean", e);
            return false;
        }
    }

    public Erabiltzailea saioaHasi(String erabIzena, String pasahitza) {
        String sql = "SELECT * FROM erabiltzailea WHERE erabiltzailea = ? AND pasahitza = ?";

        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql)) {

            ps.setString(1, erabIzena);
            ps.setString(2, pasahitza);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("idErabiltzailea");
                    String izena = rs.getString("erabiltzaileIzena");
                    String abizena = rs.getString("abizena");
                    String email = rs.getString("email");
                    String rola = rs.getString("rola");

                    gordeErabiltzaileakFitxategian();
                    LoggerHtml.logActivity("Saioa hasi da: " + erabIzena);

                    switch (rola) {
                        case "administraria":
                        case "kudeatzailea":
                            return new Administraria(id, izena, abizena, erabIzena, pasahitza, email);
                        case "salmenta_erabiltzailea":
                            return new Salmentaerabiltzailea(id, izena, abizena, erabIzena, pasahitza, email);
                        default:
                            return null;
                    }
                } else {
                    LoggerHtml.logActivity("Saio hasiera hutsegina erabiltzailearentzat: " + erabIzena);
                }
            }
        } catch (SQLException e) {
            System.err.println("Errorea saioa hastean, datubase konexiorik ez: " + e.getMessage());
            LoggerHtml.logError("Errorea saioa hastean (" + erabIzena + "), datubase konexiorik ez", e);
            ArrayList<Erabiltzailea> erabiltzaileak = kargatuErabiltzaileakFitxategitik();
            for (Erabiltzailea er : erabiltzaileak) {
                if (er.getErabiltzailea().equals(erabIzena) && er.getPasahitza().equals(pasahitza)) {
                    LoggerHtml.logActivity("Saioa hasi da (fitxategi bitarretik): " + erabIzena);
                    return er;
                }
            }
        }
        return null;
    }

    public void gordeErabiltzaileakFitxategian() {
        String sql = "SELECT * FROM erabiltzailea";
        ArrayList<Erabiltzailea> listaObj = new ArrayList<>();
        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("idErabiltzailea");
                String izena = rs.getString("erabiltzaileIzena");
                String abizena = rs.getString("abizena");
                String erab = rs.getString("erabiltzailea");
                String pass = rs.getString("pasahitza");
                String email = rs.getString("email");
                String rola = rs.getString("rola");

                if ("administraria".equals(rola) || "kudeatzailea".equals(rola)) {
                    listaObj.add(new Administraria(id, izena, abizena, erab, pass, email));
                } else if ("salmenta_erabiltzailea".equals(rola)) {
                    listaObj.add(new Salmentaerabiltzailea(id, izena, abizena, erab, pass, email));
                }
            }

            try (java.io.ObjectOutputStream oos = new java.io.ObjectOutputStream(new java.io.FileOutputStream("erabiltzaileak.dat"))) {
                oos.writeObject(listaObj);
                LoggerHtml.logActivity("Erabiltzaileak fitxategi bitarrean gorde dira.");
            } catch (java.io.IOException ex) {
                LoggerHtml.logError("Errorea erabiltzaileak fitxategi bitarrean gordetzean", ex);
            }

        } catch (SQLException e) {
            LoggerHtml.logError("Errorea datu-basetik erabiltzaileak lortzean fitxategian gordetzeko", e);
        }
    }

    @SuppressWarnings("unchecked")
    public ArrayList<Erabiltzailea> kargatuErabiltzaileakFitxategitik() {
        ArrayList<Erabiltzailea> lista = new ArrayList<>();
        try (java.io.ObjectInputStream ois = new java.io.ObjectInputStream(new java.io.FileInputStream("erabiltzaileak.dat"))) {
            lista = (ArrayList<Erabiltzailea>) ois.readObject();
            LoggerHtml.logActivity("Erabiltzaileak kargatu dira fitxategi bitarretik.");
        } catch (java.io.IOException | ClassNotFoundException e) {
            LoggerHtml.logError("Errorea erabiltzaileak fitxategitik kargatzean", e);
        }
        return lista;
    }

    public ArrayList<String> lortuErabiltzaileakIzenetik(String testua) {
        ArrayList<String> lista = new ArrayList<>();
        String bilaketa = testua == null ? "" : testua.trim().toLowerCase(Locale.ROOT);
        String sql = "SELECT idErabiltzailea, erabiltzaileIzena, abizena, erabiltzailea, rola, email "
                   + "FROM erabiltzailea "
                   + "WHERE LOWER(erabiltzaileIzena) LIKE ? OR LOWER(abizena) LIKE ? OR LOWER(erabiltzailea) LIKE ? OR LOWER(email) LIKE ? "
                   + "ORDER BY idErabiltzailea ASC";
        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql)) {
            ps.setString(1, "%" + bilaketa + "%");
            ps.setString(2, "%" + bilaketa + "%");
            ps.setString(3, "%" + bilaketa + "%");
            ps.setString(4, "%" + bilaketa + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String lerroa = rs.getInt("idErabiltzailea") + ";;"
                            + rs.getString("erabiltzaileIzena") + ";;"
                            + rs.getString("abizena") + ";;"
                            + rs.getString("erabiltzailea") + ";;"
                            + rs.getString("rola") + ";;"
                            + rs.getString("email");
                    lista.add(lerroa);
                }
            }
            LoggerHtml.logActivity("Erabiltzaileak bilatu dira izenetik: " + testua);
        } catch (SQLException e) {
            LoggerHtml.logError("Errorea erabiltzaileak izenetik bilatzean: " + testua, e);
        }
        return lista;
    }
}
