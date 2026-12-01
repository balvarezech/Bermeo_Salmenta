package dao;

import Logger.LoggerHtml;
import model.ProduktuAukera;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Produktuen datu-baseko eragiketak kudeatzen dituen klasea (DAO).
 *
 * @author Beñat eta Jon Ander
 * @version 01/05/2026
 */
public class ProduktuaDAO {

    private static final Pattern ID_BALIOZKOA = Pattern.compile("^[A-Za-z0-9_-]{2,30}$");
    private String azkenErrorea = "";

    public String getAzkenErrorea() {
        return azkenErrorea;
    }

    public static boolean baliozkoIdDa(String id) {
        return id != null && ID_BALIOZKOA.matcher(id.trim()).matches();
    }

    private static String garbituTestua(String s) {
        return s == null ? "" : s.replace(";;", " ");
    }

    /**
     * Produktu guztiak itzultzen ditu String formatuan (id;;izena;;deskribapena;;prezioa;;stock;;stockMin;;mota).
     */
    public ArrayList<String> lortuProduktuGuztiak() {
        ArrayList<String> lista = new ArrayList<>();
        String sql = "SELECT idProduktua, produktuIzena, COALESCE(deskribapena, '') AS deskribapena, prezioa, stock, stock_minimoa, mota "
                   + "FROM produktua ORDER BY idProduktua ASC";

        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String lerroa = garbituTestua(rs.getString("idProduktua")) + ";;"
                        + garbituTestua(rs.getString("produktuIzena")) + ";;"
                        + garbituTestua(rs.getString("deskribapena")) + ";;"
                        + rs.getDouble("prezioa") + ";;"
                        + rs.getInt("stock") + ";;"
                        + rs.getInt("stock_minimoa") + ";;"
                        + garbituTestua(rs.getString("mota"));
                lista.add(lerroa);
            }
            LoggerHtml.logActivity("Produktu guztiak lortu dira.");
        } catch (SQLException e) {
            System.err.println("Errorea produktuak kargatzean: " + e.getMessage());
            LoggerHtml.logError("Errorea produktuak kargatzean", e);
        }
        return lista;
    }

    /**
     * Produktu guztiak {@link ProduktuAukera} objektu gisa itzultzen ditu UI zerrenda eta aurkibideetarako.
     */
    public ArrayList<ProduktuAukera> lortuProduktuAukerak() {
        ArrayList<ProduktuAukera> lista = new ArrayList<>();
        String sql = "SELECT idProduktua, produktuIzena, COALESCE(deskribapena, '') AS deskribapena, prezioa, stock, stock_minimoa, mota "
                   + "FROM produktua ORDER BY produktuIzena ASC, idProduktua ASC";

        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new ProduktuAukera(
                        rs.getString("idProduktua"),
                        rs.getString("produktuIzena"),
                        rs.getString("deskribapena"),
                        rs.getDouble("prezioa"),
                        rs.getInt("stock"),
                        rs.getInt("stock_minimoa"),
                        rs.getString("mota")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Errorea produktu aukerak kargatzean: " + e.getMessage());
            LoggerHtml.logError("Errorea produktu aukerak kargatzean", e);
        }
        return lista;
    }

    /**
     * ID bidez produktu bakarra bilatzen du.
     */
    public ProduktuAukera lortuProduktuaIdtik(String idProduktua) {
        if (idProduktua == null || idProduktua.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT idProduktua, produktuIzena, COALESCE(deskribapena, '') AS deskribapena, prezioa, stock, stock_minimoa, mota "
                   + "FROM produktua WHERE idProduktua = ?";
        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql)) {
            ps.setString(1, idProduktua.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new ProduktuAukera(
                            rs.getString("idProduktua"),
                            rs.getString("produktuIzena"),
                            rs.getString("deskribapena"),
                            rs.getDouble("prezioa"),
                            rs.getInt("stock"),
                            rs.getInt("stock_minimoa"),
                            rs.getString("mota")
                    );
                }
            }
        } catch (SQLException e) {
            LoggerHtml.logError("Errorea produktua IDtik lortzean: " + idProduktua, e);
        }
        return null;
    }

    /**
     * Produktu baten uneko stock-a itzultzen du, edo -1 ez bada existitzen.
     */
    public int lortuStock(String idProduktua) {
        if (idProduktua == null || idProduktua.trim().isEmpty()) {
            return -1;
        }
        String sql = "SELECT stock FROM produktua WHERE idProduktua = ?";
        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql)) {
            ps.setString(1, idProduktua.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("stock");
                }
            }
        } catch (SQLException e) {
            LoggerHtml.logError("Errorea stock-a kontsultatzean: " + idProduktua, e);
        }
        return -1;
    }

    /**
     * Sartutako izena edo ID-a duten produktuen zerrenda itzultzen du.
     */
    public ArrayList<String> lortuProduktuakIzenetik(String testua) {
        ArrayList<String> lista = new ArrayList<>();
        String bilaketa = testua == null ? "" : testua.trim().toLowerCase(Locale.ROOT);
        String sql = "SELECT idProduktua, produktuIzena, COALESCE(deskribapena, '') AS deskribapena, prezioa, stock, stock_minimoa, mota "
                   + "FROM produktua WHERE LOWER(produktuIzena) LIKE ? OR LOWER(idProduktua) LIKE ? OR LOWER(COALESCE(deskribapena, '')) LIKE ? "
                   + "ORDER BY idProduktua ASC";
        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql)) {
            ps.setString(1, "%" + bilaketa + "%");
            ps.setString(2, "%" + bilaketa + "%");
            ps.setString(3, "%" + bilaketa + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String lerroa = garbituTestua(rs.getString("idProduktua")) + ";;"
                            + garbituTestua(rs.getString("produktuIzena")) + ";;"
                            + garbituTestua(rs.getString("deskribapena")) + ";;"
                            + rs.getDouble("prezioa") + ";;"
                            + rs.getInt("stock") + ";;"
                            + rs.getInt("stock_minimoa") + ";;"
                            + garbituTestua(rs.getString("mota"));
                    lista.add(lerroa);
                }
            }
            LoggerHtml.logActivity("Produktuak bilatu dira izenetik: " + testua);
        } catch (SQLException e) {
            System.err.println("Errorea produktuak izenetik bilatzean: " + e.getMessage());
            LoggerHtml.logError("Errorea produktuak izenetik bilatzean: " + testua, e);
        }
        return lista;
    }

    /**
     * Bilaketa aurreratua egiten du izena/ID/deskribapena, mota eta prezio-tartearen arabera.
     */
    public ArrayList<String> bilaketaAurreratua(String testua, String mota, String prezioMin, String prezioMax) {
        ArrayList<String> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT idProduktua, produktuIzena, COALESCE(deskribapena, '') AS deskribapena, prezioa, stock, stock_minimoa, mota "
              + "FROM produktua WHERE 1=1");

        ArrayList<Object> params = new ArrayList<>();

        if (testua != null && !testua.trim().isEmpty()) {
            String q = "%" + testua.trim().toLowerCase(Locale.ROOT) + "%";
            sql.append(" AND (LOWER(produktuIzena) LIKE ? OR LOWER(idProduktua) LIKE ? OR LOWER(COALESCE(deskribapena, '')) LIKE ?)");
            params.add(q);
            params.add(q);
            params.add(q);
        }
        if (mota != null && !mota.equalsIgnoreCase("Guztiak")) {
            sql.append(" AND LOWER(mota) = ?");
            params.add(mota.trim().toLowerCase(Locale.ROOT));
        }
        if (prezioMin != null && !prezioMin.trim().isEmpty()) {
            try {
                double pMin = Double.parseDouble(prezioMin.trim().replace(",", "."));
                sql.append(" AND prezioa >= ?");
                params.add(pMin);
            } catch (NumberFormatException e) {
                LoggerHtml.logError("Errorea prezio minimoa zenbaki bihurtzean", e);
            }
        }
        if (prezioMax != null && !prezioMax.trim().isEmpty()) {
            try {
                double pMax = Double.parseDouble(prezioMax.trim().replace(",", "."));
                sql.append(" AND prezioa <= ?");
                params.add(pMax);
            } catch (NumberFormatException e) {
                LoggerHtml.logError("Errorea prezio maximoa zenbaki bihurtzean", e);
            }
        }

        sql.append(" ORDER BY idProduktua ASC");

        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String lerroa = garbituTestua(rs.getString("idProduktua")) + ";;"
                            + garbituTestua(rs.getString("produktuIzena")) + ";;"
                            + garbituTestua(rs.getString("deskribapena")) + ";;"
                            + rs.getDouble("prezioa") + ";;"
                            + rs.getInt("stock") + ";;"
                            + rs.getInt("stock_minimoa") + ";;"
                            + garbituTestua(rs.getString("mota"));
                    lista.add(lerroa);
                }
            }
            LoggerHtml.logActivity("Produktuen bilaketa aurreratua egin da.");
        } catch (SQLException e) {
            System.err.println("Errorea produktuak bilaketa aurreratuaz lortzean: " + e.getMessage());
            LoggerHtml.logError("Errorea produktuak bilaketa aurreratuaz lortzean", e);
        }
        return lista;
    }

    /**
     * Denboraldi bateko 5 produkturik salduenak itzultzen ditu.
     */
    public ArrayList<String> lortuProduktuSalduenak(int hilabeteak) {
        ArrayList<String> lista = new ArrayList<>();
        LocalDate mugaData = LocalDate.now().minusMonths(Math.max(1, hilabeteak));
        String sql = "SELECT p.idProduktua, p.produktuIzena, SUM(sd.kantitatea) as total, p.mota "
                   + "FROM saldu_da sd "
                   + "JOIN salmenta s ON sd.idSalmenta = s.idSalmenta "
                   + "JOIN produktua p ON sd.idProduktua = p.idProduktua "
                   + "WHERE s.data >= ? "
                   + "GROUP BY p.idProduktua, p.produktuIzena, p.mota "
                   + "ORDER BY total DESC LIMIT 5";
        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(mugaData));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add("[" + rs.getString("idProduktua") + "] "
                            + rs.getString("produktuIzena")
                            + " (" + rs.getInt("total") + " unitate saldu dira) - "
                            + rs.getString("mota").toUpperCase(Locale.ROOT));
                }
            }
            LoggerHtml.logActivity("Produktu salduenak lortu dira.");
        } catch (SQLException e) {
            System.err.println("Errorea produktu salduenak lortzean: " + e.getMessage());
            LoggerHtml.logError("Errorea produktu salduenak lortzean", e);
        }
        return lista;
    }

    /**
     * Stock minimoaren azpitik edo parean dauden produktuen abisu zerrenda itzultzen du.
     */
    public ArrayList<String> lortuProduktuAbisuak() {
        ArrayList<String> lista = new ArrayList<>();
        String sql = "SELECT idProduktua, produktuIzena, stock, stock_minimoa "
                   + "FROM produktua WHERE stock <= stock_minimoa ORDER BY (stock - stock_minimoa) ASC, idProduktua ASC";
        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String lerroa = rs.getString("idProduktua") + " - "
                        + rs.getString("produktuIzena")
                        + " (Stock: " + rs.getInt("stock") + " / Min: " + rs.getInt("stock_minimoa") + ")";
                lista.add(lerroa);
            }
            LoggerHtml.logActivity("Produktu abisuak lortu dira.");
        } catch (SQLException e) {
            System.err.println("Errorea produktu abisuak lortzean: " + e.getMessage());
            LoggerHtml.logError("Errorea produktu abisuak lortzean", e);
        }
        return lista;
    }

    /**
     * ID bat datu-basean dagoen ala ez egiaztatzen du (letra larri/xehe bereiztu gabe).
     */
    public boolean existitzenDaId(String id) {
        if (id == null || id.trim().isEmpty()) {
            return false;
        }
        String sql = "SELECT 1 FROM produktua WHERE LOWER(idProduktua) = LOWER(?)";
        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql)) {
            ps.setString(1, id.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            LoggerHtml.logError("Errorea ID existentzia egiaztatzean: " + id, e);
            return false;
        }
    }

    /**
     * Emandako aurrizkiarekin hurrengo ID libre bat proposatzen du (adib. LI-001, CD-001, SA-001).
     */
    public String proposatuHurrengoId(String aurrizkia) {
        String garbia = aurrizkia == null ? "BE" : aurrizkia.trim().replaceAll("[^A-Za-z0-9]", "").toUpperCase(Locale.ROOT);
        if (garbia.isEmpty()) {
            garbia = "BE";
        }
        if (garbia.length() > 10) {
            garbia = garbia.substring(0, 10);
        }

        int maxZenb = 0;
        Pattern p = Pattern.compile("^" + Pattern.quote(garbia) + "-?(\\d+)$", Pattern.CASE_INSENSITIVE);
        String sql = "SELECT idProduktua FROM produktua WHERE UPPER(idProduktua) LIKE ?";

        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql)) {
            ps.setString(1, garbia + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String id = rs.getString("idProduktua");
                    if (id != null) {
                        Matcher m = p.matcher(id.trim());
                        if (m.matches()) {
                            try {
                                int n = Integer.parseInt(m.group(1));
                                if (n > maxZenb) {
                                    maxZenb = n;
                                }
                            } catch (NumberFormatException ignored) {
                            }
                        }
                    }
                }
            }
        } catch (SQLException e) {
            LoggerHtml.logError("Errorea ID berria proposatzean: " + garbia, e);
        }

        int hurrengoa = maxZenb + 1;
        String proposamena = String.format(Locale.ROOT, "%s-%03d", garbia, hurrengoa);
        while (existitzenDaId(proposamena)) {
            hurrengoa++;
            proposamena = String.format(Locale.ROOT, "%s-%03d", garbia, hurrengoa);
        }
        return proposamena;
    }

    /**
     * Artikulu berri bat gehitzen du datu-basera erabiltzaileak zehaztutako ID pertsonalizatuarekin.
     */
    public boolean gehituProduktua(String id, String izena, String deskribapena, double prezioa, int stock, int stockMinimoa, String mota) {
        azkenErrorea = "";
        if (!baliozkoIdDa(id)) {
            azkenErrorea = "ID-ak 2 eta 30 karaktere artean izan behar ditu (letrak, zenbakiak, '-' edo '_').";
            return false;
        }
        String idGarbia = id.trim();
        if (izena == null || izena.trim().isEmpty()) {
            azkenErrorea = "Artikuluaren izena derrigorrezkoa da.";
            return false;
        }
        if (prezioa < 0 || stock < 0 || stockMinimoa < 0) {
            azkenErrorea = "Prezioa, stock-a eta stock minimoa ezin dira negatiboak izan.";
            return false;
        }
        if (existitzenDaId(idGarbia)) {
            azkenErrorea = "ID hori (" + idGarbia + ") dagoeneko existitzen da sisteman.";
            return false;
        }

        String sql = "INSERT INTO produktua (idProduktua, produktuIzena, deskribapena, prezioa, stock, stock_minimoa, mota) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql)) {
            ps.setString(1, idGarbia);
            ps.setString(2, izena.trim());
            ps.setString(3, deskribapena != null ? deskribapena.trim() : "");
            ps.setDouble(4, prezioa);
            ps.setInt(5, stock);
            ps.setInt(6, stockMinimoa);
            ps.setString(7, mota != null ? mota.trim().toLowerCase(Locale.ROOT) : "bestelakoak");
            boolean ondo = ps.executeUpdate() > 0;
            if (ondo) {
                LoggerHtml.logActivity("Produktua gehitu da: " + idGarbia + " - " + izena);
            }
            return ondo;
        } catch (SQLException e) {
            azkenErrorea = "Datu-base errorea produktua gehitzean: " + e.getMessage();
            System.err.println("Errorea produktua gehitzean: " + e.getMessage());
            LoggerHtml.logError("Errorea produktua gehitzean: " + idGarbia, e);
            return false;
        }
    }

    /**
     * Atzera-bateragarritasunerako gainkarga: ID automatikoa sortzen du motaren eta izenaren arabera.
     */
    public boolean gehituProduktua(String izena, String deskribapena, double prezioa, int stock, int stockMinimoa, String mota) {
        String aurrizkia = model.ArtikuluMota.aurrizkiaLortu(mota, izena);
        String idBerria = proposatuHurrengoId(aurrizkia);
        return gehituProduktua(idBerria, izena, deskribapena, prezioa, stock, stockMinimoa, mota);
    }

    /**
     * Artikulu baten datuak (ID-a barne, ON UPDATE CASCADE bidez) eguneratzen ditu.
     */
    public boolean eguneratuProduktua(String idZaharra, String idBerria, String izena, String deskribapena,
                                      double prezioa, int stock, int stockMinimoa, String mota) {
        azkenErrorea = "";
        if (idZaharra == null || idZaharra.trim().isEmpty()) {
            azkenErrorea = "Jatorrizko ID-a hutsik dago.";
            return false;
        }
        if (!baliozkoIdDa(idBerria)) {
            azkenErrorea = "ID berriak 2 eta 30 karaktere artean izan behar ditu (letrak, zenbakiak, '-' edo '_').";
            return false;
        }
        if (izena == null || izena.trim().isEmpty()) {
            azkenErrorea = "Artikuluaren izena derrigorrezkoa da.";
            return false;
        }
        if (prezioa < 0 || stock < 0 || stockMinimoa < 0) {
            azkenErrorea = "Prezioa, stock-a eta stock minimoa ezin dira negatiboak izan.";
            return false;
        }

        String zaharra = idZaharra.trim();
        String berria = idBerria.trim();
        if (!zaharra.equalsIgnoreCase(berria) && existitzenDaId(berria)) {
            azkenErrorea = "ID berria (" + berria + ") dagoeneko beste artikulu batena da.";
            return false;
        }

        String sql = "UPDATE produktua SET idProduktua = ?, produktuIzena = ?, deskribapena = ?, prezioa = ?, stock = ?, stock_minimoa = ?, mota = ? "
                   + "WHERE idProduktua = ?";
        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql)) {
            ps.setString(1, berria);
            ps.setString(2, izena.trim());
            ps.setString(3, deskribapena != null ? deskribapena.trim() : "");
            ps.setDouble(4, prezioa);
            ps.setInt(5, stock);
            ps.setInt(6, stockMinimoa);
            ps.setString(7, mota != null ? mota.trim().toLowerCase(Locale.ROOT) : "bestelakoak");
            ps.setString(8, zaharra);
            boolean ondo = ps.executeUpdate() > 0;
            if (ondo) {
                LoggerHtml.logActivity("Produktua (" + zaharra + " -> " + berria + ") eguneratu da.");
            } else {
                azkenErrorea = "Ez da aurkitu eguneratzeko artikulua: " + zaharra;
            }
            return ondo;
        } catch (SQLException e) {
            azkenErrorea = "Datu-base errorea produktua eguneratzean: " + e.getMessage();
            System.err.println("Errorea produktua eguneratzean: " + e.getMessage());
            LoggerHtml.logError("Errorea produktua (" + zaharra + ") eguneratzean", e);
            return false;
        }
    }

    public boolean eguneratuProduktua(String id, String izena, String deskribapena, double prezioa, int stock, int stockMinimoa, String mota) {
        return eguneratuProduktua(id, id, izena, deskribapena, prezioa, stock, stockMinimoa, mota);
    }

    /**
     * Sartutako ID-a duen produktua datu-basetik ezabatzen du.
     */
    public boolean ezabatuProduktua(String id) {
        azkenErrorea = "";
        if (id == null || id.trim().isEmpty()) {
            return false;
        }
        String sql = "DELETE FROM produktua WHERE idProduktua = ?";
        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql)) {
            ps.setString(1, id.trim());
            boolean ondo = ps.executeUpdate() > 0;
            if (ondo) {
                LoggerHtml.logActivity("Produktua (" + id + ") ezabatu da.");
            }
            return ondo;
        } catch (SQLException e) {
            azkenErrorea = e.getMessage();
            System.err.println("Errorea produktua ezabatzean: " + e.getMessage());
            LoggerHtml.logError("Errorea produktua (" + id + ") ezabatzean", e);
            return false;
        }
    }

    /**
     * Sartutako daten arteko salmenten txosten xehatua lortzen du:
     * ID Salmenta, Data, Saltzailea, ID Artikulua, Artikulua, Artikuluaren Deskribapena,
     * Kantitatea, Prezioa (€), Subtotala (€), Salmenta Totala (€).
     */
    public ArrayList<String> lortuSalmentakTxostena(String dataHasiera, String dataAmaiera) {
        ArrayList<String> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT s.idSalmenta, s.data, e.erabiltzaileIzena, "
              + "COALESCE(p.idProduktua, '-') AS idProduktua, "
              + "COALESCE(p.produktuIzena, '-') AS produktuIzena, "
              + "COALESCE(p.deskribapena, '-') AS deskribapena, "
              + "COALESCE(sd.kantitatea, 0) AS kantitatea, "
              + "COALESCE(sd.prezioa, 0.0) AS prezioa, "
              + "COALESCE(sd.kantitatea * sd.prezioa, 0.0) AS subtotala, "
              + "s.totala "
              + "FROM salmenta s "
              + "JOIN erabiltzailea e ON s.idSaltzailea = e.idErabiltzailea "
              + "LEFT JOIN saldu_da sd ON s.idSalmenta = sd.idSalmenta "
              + "LEFT JOIN produktua p ON sd.idProduktua = p.idProduktua "
              + "WHERE 1=1"
        );

        ArrayList<Object> params = new ArrayList<>();

        if (dataHasiera != null && !dataHasiera.trim().isEmpty()) {
            sql.append(" AND s.data >= ?");
            params.add(java.sql.Date.valueOf(dataHasiera.trim()));
        }
        if (dataAmaiera != null && !dataAmaiera.trim().isEmpty()) {
            sql.append(" AND s.data <= ?");
            params.add(java.sql.Date.valueOf(dataAmaiera.trim()));
        }

        sql.append(" ORDER BY s.data DESC, s.idSalmenta DESC, p.idProduktua ASC");

        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String lerroa = rs.getInt("idSalmenta") + ";;"
                            + rs.getDate("data").toString() + ";;"
                            + garbituTestua(rs.getString("erabiltzaileIzena")) + ";;"
                            + garbituTestua(rs.getString("idProduktua")) + ";;"
                            + garbituTestua(rs.getString("produktuIzena")) + ";;"
                            + garbituTestua(rs.getString("deskribapena")) + ";;"
                            + rs.getInt("kantitatea") + ";;"
                            + String.format(Locale.US, "%.2f", rs.getDouble("prezioa")) + ";;"
                            + String.format(Locale.US, "%.2f", rs.getDouble("subtotala")) + ";;"
                            + String.format(Locale.US, "%.2f", rs.getDouble("totala"));
                    lista.add(lerroa);
                }
            }
            LoggerHtml.logActivity("Salmenten txosten xehatua lortu da.");
        } catch (SQLException | IllegalArgumentException e) {
            System.err.println("Errorea salmentak kargatzean txostenerako: " + e.getMessage());
            LoggerHtml.logError("Errorea salmentak kargatzean txostenerako", e);
        }
        return lista;
    }

    public double lortuSalmentaTotalaGuztira() {
        String sql = "SELECT COALESCE(SUM(totala), 0) FROM salmenta";
        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            LoggerHtml.logError("Errorea salmenta totala kalkulatzean", e);
        }
        return 0.0;
    }

    public double lortuGaurkoSalmentak() {
        String sql = "SELECT COALESCE(SUM(totala), 0) FROM salmenta WHERE data = ?";
        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(LocalDate.now()));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
        } catch (SQLException e) {
            LoggerHtml.logError("Errorea gaurko salmentak kalkulatzean", e);
        }
        return 0.0;
    }

    public int lortuProduktuKopurua() {
        String sql = "SELECT COUNT(*) FROM produktua";
        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            LoggerHtml.logError("Errorea produktu kopurua lortzean", e);
        }
        return 0;
    }

    public int lortuStockBaxukoKopurua() {
        String sql = "SELECT COUNT(*) FROM produktua WHERE stock <= stock_minimoa";
        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            LoggerHtml.logError("Errorea stock baxuko kopurua lortzean", e);
        }
        return 0;
    }
}
