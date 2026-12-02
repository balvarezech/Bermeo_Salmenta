package dao;

import Logger.LoggerHtml;
import model.Administraria;
import model.Erabiltzailea;
import model.Kudeatzailea;
import model.Salmentaerabiltzailea;
import util.I18n;
import util.PasahitzaZifratzailea;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Erabiltzaileen datu-baseko eragiketak kudeatzen dituen klasea (DAO: Data Access Object).
 * Pasahitzak PBKDF2-SHA256 bidez zifratuta gordetzen eta egiaztatzen ditu.
 *
 * @author Beñat eta Jon Ander
 * @version 01/05/2026
 */
public class ErabiltzaileaDAO {

    private String azkenErrorea = "";

    public String getAzkenErrorea() {
        return azkenErrorea;
    }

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
                String rola = er.getRola();
                String lerroa = er.getId() + ";;" + er.getIzena() + ";;" + er.getAbizena() + ";;" + er.getErabiltzailea() + ";;" + rola + ";;" + er.getEmaila();
                lista.add(lerroa);
            }
        }
        return lista;
    }

    public boolean gehituErabiltzailea(String izena, String abizena, String erab, String pass, String rola, String email) {
        azkenErrorea = "";
        String sql = "INSERT INTO erabiltzailea (erabiltzaileIzena, abizena, erabiltzailea, pasahitza, rola, email) VALUES (?, ?, ?, ?, ?, ?)";
        String passZifratua = PasahitzaZifratzailea.zifratuBeharBada(pass);
        try (Connection kon = Konexioa.getKonexioa()) {
            boolean arrakasta;
            try {
                arrakasta = exekutatuGehitu(kon, sql, izena, abizena, erab, passZifratua, rola, email);
            } catch (SQLException e) {
                if (daLuzeraErrorea(e)) {
                    ziurtatuPasahitzaZutabea(kon);
                    arrakasta = exekutatuGehitu(kon, sql, izena, abizena, erab, passZifratua, rola, email);
                } else {
                    throw e;
                }
            }
            if (arrakasta) {
                gordeErabiltzaileakFitxategian();
                LoggerHtml.logActivity("Erabiltzaile berria gehitu da: " + erab);
            }
            return arrakasta;
        } catch (SQLException e) {
            azkenErrorea = deskribatuSqlErrorea(e, "gehitzean");
            System.err.println("ERROREA erabiltzailea gehitzean: " + e.getMessage());
            LoggerHtml.logError("Errorea erabiltzailea (" + erab + ") gehitzean", e);
            return false;
        }
    }

    private boolean exekutatuGehitu(Connection kon, String sql, String izena, String abizena,
                                    String erab, String passZifratua, String rola, String email) throws SQLException {
        try (PreparedStatement ps = kon.prepareStatement(sql)) {
            ps.setString(1, izena);
            ps.setString(2, abizena);
            ps.setString(3, erab);
            ps.setString(4, passZifratua);
            ps.setString(5, rola);
            ps.setString(6, email);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eguneratuErabiltzailea(int id, String izena, String abizena, String erab, String pass, String rola, String email) {
        azkenErrorea = "";
        boolean updatePass = (pass != null && !pass.trim().isEmpty());
        String passZifratua = updatePass ? PasahitzaZifratzailea.zifratuBeharBada(pass) : null;

        String sql = updatePass
                ? "UPDATE erabiltzailea SET erabiltzaileIzena = ?, abizena = ?, erabiltzailea = ?, pasahitza = ?, rola = ?, email = ? WHERE idErabiltzailea = ?"
                : "UPDATE erabiltzailea SET erabiltzaileIzena = ?, abizena = ?, erabiltzailea = ?, rola = ?, email = ? WHERE idErabiltzailea = ?";

        try (Connection kon = Konexioa.getKonexioa()) {
            boolean arrakasta;
            try {
                arrakasta = exekutatuEguneratu(kon, sql, id, izena, abizena, erab, updatePass, passZifratua, rola, email);
            } catch (SQLException e) {
                if (updatePass && daLuzeraErrorea(e)) {
                    ziurtatuPasahitzaZutabea(kon);
                    arrakasta = exekutatuEguneratu(kon, sql, id, izena, abizena, erab, true, passZifratua, rola, email);
                } else {
                    throw e;
                }
            }
            if (arrakasta) {
                gordeErabiltzaileakFitxategian();
                LoggerHtml.logActivity("Erabiltzailea (" + id + ") eguneratu da.");
            }
            return arrakasta;
        } catch (SQLException e) {
            azkenErrorea = deskribatuSqlErrorea(e, "eguneratzean");
            System.err.println("ERROREA erabiltzailea eguneratzean: " + e.getMessage());
            LoggerHtml.logError("Errorea erabiltzailea (" + id + ") eguneratzean", e);
            return false;
        }
    }

    private boolean exekutatuEguneratu(Connection kon, String sql, int id, String izena, String abizena,
                                       String erab, boolean updatePass, String passZifratua,
                                       String rola, String email) throws SQLException {
        try (PreparedStatement ps = kon.prepareStatement(sql)) {
            ps.setString(1, izena);
            ps.setString(2, abizena);
            ps.setString(3, erab);
            if (updatePass) {
                ps.setString(4, passZifratua);
                ps.setString(5, rola);
                ps.setString(6, email);
                ps.setInt(7, id);
            } else {
                ps.setString(4, rola);
                ps.setString(5, email);
                ps.setInt(6, id);
            }
            return ps.executeUpdate() > 0;
        }
    }

    public boolean ezabatuErabiltzailea(int id) {
        azkenErrorea = "";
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
            azkenErrorea = deskribatuSqlErrorea(e, "ezabatzean");
            System.err.println("ERROREA erabiltzailea ezabatzean: " + e.getMessage());
            LoggerHtml.logError("Errorea erabiltzailea (" + id + ") ezabatzean", e);
            return false;
        }
    }

    public Erabiltzailea saioaHasi(String erabIzena, String pasahitza) {
        if (erabIzena == null || erabIzena.trim().isEmpty() || pasahitza == null || pasahitza.isEmpty()) {
            return null;
        }

        String sql = "SELECT * FROM erabiltzailea WHERE erabiltzailea = ?";

        try (Connection kon = Konexioa.getKonexioa()) {
            int matchedId = -1;
            String izena = null;
            String abizena = null;
            String email = null;
            String rola = null;
            String gordetakoPass = null;

            try (PreparedStatement ps = kon.prepareStatement(sql)) {
                ps.setString(1, erabIzena);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String dbPass = rs.getString("pasahitza");
                        if (PasahitzaZifratzailea.egiaztatu(pasahitza, dbPass)) {
                            matchedId = rs.getInt("idErabiltzailea");
                            izena = rs.getString("erabiltzaileIzena");
                            abizena = rs.getString("abizena");
                            email = rs.getString("email");
                            rola = rs.getString("rola");
                            gordetakoPass = dbPass;
                            break;
                        }
                    }
                }
            }

            if (matchedId != -1) {
                if (!PasahitzaZifratzailea.zifratutaDago(gordetakoPass)) {
                    migratuErabiltzailePasahitza(kon, matchedId, pasahitza);
                }
                if ("administraria".equals(rola) || "kudeatzailea".equals(rola)) {
                    try {
                        zifratuPasahitzZaharrak(kon);
                    } catch (Exception ignored) {
                    }
                }
                gordeErabiltzaileakFitxategian();
                LoggerHtml.logActivity("Saioa hasi da: " + erabIzena);
                return sortuErabiltzaileObjektua(matchedId, izena, abizena, erabIzena, email, rola);
            } else {
                LoggerHtml.logActivity("Saio hasiera hutsegina erabiltzailearentzat: " + erabIzena);
            }
        } catch (SQLException e) {
            System.err.println("Errorea saioa hastean, datubase konexiorik ez: " + e.getMessage());
            LoggerHtml.logError("Errorea saioa hastean (" + erabIzena + "), datubase konexiorik ez", e);
            ArrayList<Erabiltzailea> erabiltzaileak = kargatuErabiltzaileakFitxategitik();
            for (Erabiltzailea er : erabiltzaileak) {
                if (er.getErabiltzailea() != null && er.getErabiltzailea().equals(erabIzena)
                        && PasahitzaZifratzailea.egiaztatu(pasahitza, er.getPasahitza())) {
                    LoggerHtml.logActivity("Saioa hasi da (fitxategi bitarretik): " + erabIzena);
                    return sortuErabiltzaileObjektua(
                            er.getId(), er.getIzena(), er.getAbizena(), er.getErabiltzailea(), er.getEmaila(), er.getRola()
                    );
                }
            }
        }
        return null;
    }

    /**
     * Datu-basean testu lauan zeuden pasahitz zahar guztiak PBKDF2-SHA256 bidez zifratzen ditu.
     *
     * @return Zifratu diren erabiltzaile kopurua.
     */
    public int zifratuPasahitzZaharrak() {
        try (Connection kon = Konexioa.getKonexioa()) {
            return zifratuPasahitzZaharrak(kon);
        } catch (SQLException e) {
            LoggerHtml.logError("Errorea pasahitz zaharrak zifratzean", e);
            return 0;
        }
    }

    private int zifratuPasahitzZaharrak(Connection kon) {
        List<Integer> idak = new ArrayList<>();
        List<String> pasahitzZaharrak = new ArrayList<>();

        String sqlSelect = "SELECT idErabiltzailea, pasahitza FROM erabiltzailea";
        try (PreparedStatement ps = kon.prepareStatement(sqlSelect);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("idErabiltzailea");
                String pass = rs.getString("pasahitza");
                if (pass != null && !pass.isEmpty() && !PasahitzaZifratzailea.zifratutaDago(pass)) {
                    idak.add(id);
                    pasahitzZaharrak.add(pass);
                }
            }
        } catch (SQLException e) {
            LoggerHtml.logError("Errorea pasahitz zaharrak irakurtzean", e);
            return 0;
        }

        if (idak.isEmpty()) {
            return 0;
        }

        ziurtatuPasahitzaZutabea(kon);

        int migratuak = 0;
        String sqlUpdate = "UPDATE erabiltzailea SET pasahitza = ? WHERE idErabiltzailea = ?";
        try (PreparedStatement psUpd = kon.prepareStatement(sqlUpdate)) {
            for (int i = 0; i < idak.size(); i++) {
                psUpd.setString(1, PasahitzaZifratzailea.zifratu(pasahitzZaharrak.get(i)));
                psUpd.setInt(2, idak.get(i));
                migratuak += psUpd.executeUpdate();
            }
        } catch (SQLException e) {
            LoggerHtml.logError("Errorea pasahitz zaharrak eguneratzean", e);
        }
        return migratuak;
    }

    private void migratuErabiltzailePasahitza(Connection kon, int id, String pasahitzaGarbia) {
        try {
            ziurtatuPasahitzaZutabea(kon);
            String sqlUpd = "UPDATE erabiltzailea SET pasahitza = ? WHERE idErabiltzailea = ?";
            try (PreparedStatement ps = kon.prepareStatement(sqlUpd)) {
                ps.setString(1, PasahitzaZifratzailea.zifratu(pasahitzaGarbia));
                ps.setInt(2, id);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            LoggerHtml.logError("Ezin izan da erabiltzailearen pasahitza automatikoki migratu (ID: " + id + ")", e);
        }
    }

    private void ziurtatuPasahitzaZutabea(Connection kon) {
        String[] taulak = {"erabiltzailea", "erabiltzaile_historikoa"};
        for (String taula : taulak) {
            try {
                int luzeera = lortuPasahitzaZutabeTamaina(kon, taula);
                if (luzeera > 0 && luzeera < 120) {
                    try (Statement st = kon.createStatement()) {
                        st.execute("ALTER TABLE " + taula + " MODIFY COLUMN pasahitza VARCHAR(255) NOT NULL");
                    }
                }
            } catch (SQLException ignored) {
                // Erabiltzaileak ALTER baimenik ez badu edo taula existitzen ez bada, isilik jarraitzen du.
            }
        }
    }

    private int lortuPasahitzaZutabeTamaina(Connection kon, String taula) throws SQLException {
        String sql = "SELECT CHARACTER_MAXIMUM_LENGTH FROM INFORMATION_SCHEMA.COLUMNS "
                + "WHERE LOWER(TABLE_SCHEMA) = LOWER(SCHEMA()) "
                + "AND LOWER(TABLE_NAME) = ? "
                + "AND LOWER(COLUMN_NAME) = 'pasahitza'";
        try (PreparedStatement ps = kon.prepareStatement(sql)) {
            ps.setString(1, taula.toLowerCase(Locale.ROOT));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    private boolean daLuzeraErrorea(SQLException e) {
        if (e == null) return false;
        String sqlState = e.getSQLState() != null ? e.getSQLState() : "";
        String msg = e.getMessage() != null ? e.getMessage().toLowerCase(Locale.ROOT) : "";
        return "22001".equals(sqlState) || e.getErrorCode() == 1406
                || msg.contains("too long") || msg.contains("truncat");
    }

    private String deskribatuSqlErrorea(SQLException e, String ekintza) {
        String sqlState = e.getSQLState() != null ? e.getSQLState() : "";
        String msg = e.getMessage() != null ? e.getMessage().toLowerCase(Locale.ROOT) : "";
        int code = e.getErrorCode();

        if (e instanceof SQLNonTransientConnectionException
                || e instanceof SQLTransientConnectionException
                || e instanceof SQLRecoverableException
                || e.getClass().getSimpleName().contains("Communications")
                || sqlState.startsWith("08")
                || msg.contains("communications link failure")
                || msg.contains("connection refused")) {
            return "Ezin da datu-basearekin konektatu. Egiaztatu MySQL / XAMPP martxan dagoela.";
        }
        if (e instanceof SQLIntegrityConstraintViolationException || code == 1062 || sqlState.startsWith("23")) {
            if (msg.contains("foreign key") || code == 1451) {
                return "Ezin da erabiltzailea ezabatu (salmentekin edo mugimenduekin lotuta dago).";
            }
            return "Email hori dagoeneko beste erabiltzaile batek erabiltzen du.";
        }
        if (daLuzeraErrorea(e)) {
            return "Eremu baten testua luzeegia da datu-baseko zutaberako (pasahitza zutabeak VARCHAR(255) behar du).";
        }
        return "Datu-base errorea (" + ekintza + "): " + e.getMessage();
    }

    /**
     * Saioa hasita duen erabiltzailearen pasahitza aldatzen du, lehenik uneko pasahitza egiaztatuz.
     */
    public boolean aldatuPasahitzaPropia(int idErabiltzailea, String unekoPasahitza, String pasahitzBerria) {
        azkenErrorea = "";
        if (idErabiltzailea <= 0) {
            azkenErrorea = I18n.isCastellano() ? "Usuario inválido." : "Erabiltzaile baliogabea.";
            return false;
        }
        if (unekoPasahitza == null || unekoPasahitza.isEmpty() || pasahitzBerria == null || pasahitzBerria.isEmpty()) {
            azkenErrorea = I18n.t("profile.err.empty");
            return false;
        }
        if (pasahitzBerria.length() < 4) {
            azkenErrorea = I18n.t("profile.err.short");
            return false;
        }

        String sqlSelect = "SELECT pasahitza FROM erabiltzailea WHERE idErabiltzailea = ?";
        String sqlUpdate = "UPDATE erabiltzailea SET pasahitza = ? WHERE idErabiltzailea = ?";
        try (Connection kon = Konexioa.getKonexioa()) {
            String gordetakoa = null;
            try (PreparedStatement ps = kon.prepareStatement(sqlSelect)) {
                ps.setInt(1, idErabiltzailea);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        gordetakoa = rs.getString("pasahitza");
                    }
                }
            }

            if (gordetakoa == null) {
                azkenErrorea = I18n.isCastellano()
                        ? "No se ha encontrado el usuario en la base de datos."
                        : "Ez da erabiltzailea datu-basean aurkitu.";
                return false;
            }

            if (!PasahitzaZifratzailea.egiaztatu(unekoPasahitza, gordetakoa)) {
                azkenErrorea = I18n.isCastellano()
                        ? "La contraseña actual no es correcta."
                        : "Uneko pasahitza ez da zuzena.";
                return false;
            }

            String hashBerria = PasahitzaZifratzailea.zifratu(pasahitzBerria);
            int aldatuak;
            try {
                aldatuak = exekutatuPasahitzAldaketa(kon, sqlUpdate, hashBerria, idErabiltzailea);
            } catch (SQLException e) {
                if (daLuzeraErrorea(e)) {
                    ziurtatuPasahitzaZutabea(kon);
                    aldatuak = exekutatuPasahitzAldaketa(kon, sqlUpdate, hashBerria, idErabiltzailea);
                } else {
                    throw e;
                }
            }

            if (aldatuak > 0) {
                gordeErabiltzaileakFitxategian();
                LoggerHtml.logActivity("Erabiltzaileak (" + idErabiltzailea + ") bere pasahitza aldatu du.");
                return true;
            }
            azkenErrorea = I18n.isCastellano()
                    ? "No se pudo actualizar la contraseña."
                    : "Ezin izan da pasahitza eguneratu.";
            return false;
        } catch (SQLException e) {
            azkenErrorea = deskribatuSqlErrorea(e, "pasahitza aldatzean");
            LoggerHtml.logError("Errorea pasahitza propioa aldatzean (ID: " + idErabiltzailea + ")", e);
            return false;
        }
    }

    private int exekutatuPasahitzAldaketa(Connection kon, String sql, String hashBerria, int idErabiltzailea) throws SQLException {
        try (PreparedStatement ps = kon.prepareStatement(sql)) {
            ps.setString(1, hashBerria);
            ps.setInt(2, idErabiltzailea);
            return ps.executeUpdate();
        }
    }

    private Erabiltzailea sortuErabiltzaileObjektua(int id, String izena, String abizena,
                                                      String erabIzena, String email, String rola) {
        if (rola == null) {
            return null;
        }
        switch (rola) {
            case "administraria":
                return new Administraria(id, izena, abizena, erabIzena, "", email);
            case "kudeatzailea":
                return new Kudeatzailea(id, izena, abizena, erabIzena, "", email);
            case "salmenta_erabiltzailea":
                return new Salmentaerabiltzailea(id, izena, abizena, erabIzena, "", email);
            default:
                return null;
        }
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
                String pass = PasahitzaZifratzailea.zifratuBeharBada(rs.getString("pasahitza"));
                String email = rs.getString("email");
                String rola = rs.getString("rola");

                if ("administraria".equals(rola)) {
                    listaObj.add(new Administraria(id, izena, abizena, erab, pass, email));
                } else if ("kudeatzailea".equals(rola)) {
                    listaObj.add(new Kudeatzailea(id, izena, abizena, erab, pass, email));
                } else if ("salmenta_erabiltzailea".equals(rola)) {
                    listaObj.add(new Salmentaerabiltzailea(id, izena, abizena, erab, pass, email));
                }
            }

            try (java.io.ObjectOutputStream oos = new java.io.ObjectOutputStream(new java.io.FileOutputStream("erabiltzaileak.dat"))) {
                oos.writeObject(listaObj);
                LoggerHtml.logActivity("Erabiltzaileak fitxategi bitarrean gorde dira (pasahitz zifratuekin).");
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
