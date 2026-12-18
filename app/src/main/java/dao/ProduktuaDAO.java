package dao;

import Logger.LoggerHtml;
import model.ArtikuluMota;
import model.ProduktuAukera;
import util.I18n;
import util.IrudiKudeatzailea;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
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
    private static final String SQL_ERRESERBATUTA =
            "COALESCE((SELECT SUM(sd.kantitatea) FROM saldu_da sd "
            + "JOIN salmenta s ON sd.idSalmenta = s.idSalmenta "
            + "WHERE sd.idProduktua = p.idProduktua AND s.bukatuta = false), 0) AS erreserbatuta";
    private String azkenErrorea = "";
    private int azkenStockDoikuntza = 0;

    public String getAzkenErrorea() {
        return azkenErrorea;
    }

    public int getAzkenStockDoikuntza() {
        return azkenStockDoikuntza;
    }

    public static boolean baliozkoIdDa(String id) {
        return id != null && ID_BALIOZKOA.matcher(id.trim()).matches();
    }

    private static String garbituTestua(String s) {
        return s == null ? "" : s.replace(";;", " ");
    }

    /**
     * Produktu guztiak itzultzen ditu String formatuan (id;;izena;;deskribapena;;prezioa;;stock;;stockMin;;mota;;erreserbatuta).
     */
    public ArrayList<String> lortuProduktuGuztiak() {
        ArrayList<String> lista = new ArrayList<>();
        String sql = "SELECT p.idProduktua, p.produktuIzena, COALESCE(p.deskribapena, '') AS deskribapena, "
                   + "p.prezioa, p.stock, p.stock_minimoa, p.mota, " + SQL_ERRESERBATUTA
                   + " FROM produktua p ORDER BY p.idProduktua ASC";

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
                        + garbituTestua(rs.getString("mota")) + ";;"
                        + rs.getInt("erreserbatuta");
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
        String sql = "SELECT p.idProduktua, p.produktuIzena, COALESCE(p.deskribapena, '') AS deskribapena, "
                   + "p.prezioa, p.stock, p.stock_minimoa, p.mota, " + SQL_ERRESERBATUTA + ", "
                   + "CASE WHEN p.irudia IS NOT NULL THEN 1 ELSE 0 END AS badu_irudia "
                   + "FROM produktua p ORDER BY p.produktuIzena ASC, p.idProduktua ASC";

        try (Connection kon = Konexioa.getKonexioa()) {
            ziurtatuIrudiaZutabeak(kon);
            try (PreparedStatement ps = kon.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new ProduktuAukera(
                            rs.getString("idProduktua"),
                            rs.getString("produktuIzena"),
                            rs.getString("deskribapena"),
                            rs.getDouble("prezioa"),
                            rs.getInt("stock"),
                            rs.getInt("stock_minimoa"),
                            rs.getString("mota"),
                            rs.getInt("erreserbatuta"),
                            rs.getInt("badu_irudia") == 1
                    ));
                }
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
        String sql = "SELECT p.idProduktua, p.produktuIzena, COALESCE(p.deskribapena, '') AS deskribapena, "
                   + "p.prezioa, p.stock, p.stock_minimoa, p.mota, " + SQL_ERRESERBATUTA + ", "
                   + "CASE WHEN p.irudia IS NOT NULL THEN 1 ELSE 0 END AS badu_irudia "
                   + "FROM produktua p WHERE p.idProduktua = ?";
        try (Connection kon = Konexioa.getKonexioa()) {
            ziurtatuIrudiaZutabeak(kon);
            try (PreparedStatement ps = kon.prepareStatement(sql)) {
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
                                rs.getString("mota"),
                                rs.getInt("erreserbatuta"),
                                rs.getInt("badu_irudia") == 1
                        );
                    }
                }
            }
        } catch (SQLException e) {
            LoggerHtml.logError("Errorea produktua IDtik lortzean: " + idProduktua, e);
        }
        return null;
    }

    /**
     * Produktu baten gordetako irudia eta MIME mota irakurtzen ditu, edo null irudirik ez badu.
     */
    public IrudiKudeatzailea.IrudiDatuak lortuProduktuIrudia(String idProduktua) {
        if (idProduktua == null || idProduktua.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT irudia, irudia_mota FROM produktua WHERE idProduktua = ?";
        try (Connection kon = Konexioa.getKonexioa()) {
            ziurtatuIrudiaZutabeak(kon);
            try (PreparedStatement ps = kon.prepareStatement(sql)) {
                ps.setString(1, idProduktua.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        byte[] bytes = rs.getBytes("irudia");
                        String mime = rs.getString("irudia_mota");
                        if (bytes != null && bytes.length > 0) {
                            return new IrudiKudeatzailea.IrudiDatuak(
                                    bytes,
                                    (mime != null && !mime.isBlank()) ? mime : "image/jpeg"
                            );
                        }
                    }
                }
            }
        } catch (SQLException e) {
            LoggerHtml.logError("Errorea produktuaren irudia irakurtzean: " + idProduktua, e);
        }
        return null;
    }

    /**
     * Produktu baten irudia eguneratzen edo kentzen du (irudia == null denean).
     */
    public boolean eguneratuProduktuIrudia(String idProduktua, byte[] irudia, String irudiaMota) {
        if (idProduktua == null || idProduktua.trim().isEmpty()) {
            return false;
        }
        String sql = "UPDATE produktua SET irudia = ?, irudia_mota = ? WHERE idProduktua = ?";
        try (Connection kon = Konexioa.getKonexioa()) {
            ziurtatuIrudiaZutabeak(kon);
            try (PreparedStatement ps = kon.prepareStatement(sql)) {
                ezarriIrudiaParametroak(ps, 1, 2, irudia, irudiaMota);
                ps.setString(3, idProduktua.trim());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            LoggerHtml.logError("Errorea produktuaren irudia eguneratzean: " + idProduktua, e);
            return false;
        }
    }

    private void ezarriIrudiaParametroak(PreparedStatement ps, int bytesIdx, int mimeIdx,
                                         byte[] irudia, String irudiaMota) throws SQLException {
        if (irudia != null && irudia.length > 0) {
            ps.setBytes(bytesIdx, irudia);
            ps.setString(mimeIdx, (irudiaMota != null && !irudiaMota.isBlank()) ? irudiaMota : "image/jpeg");
        } else {
            ps.setNull(bytesIdx, Types.BLOB);
            ps.setNull(mimeIdx, Types.VARCHAR);
        }
    }

    private void ziurtatuIrudiaZutabeak(Connection kon) {
        if (!badagoZutabea(kon, "irudia")) {
            try (Statement st = kon.createStatement()) {
                st.execute("ALTER TABLE produktua ADD COLUMN irudia MEDIUMBLOB NULL");
            } catch (SQLException ignored) {
            }
        }
        if (!badagoZutabea(kon, "irudia_mota")) {
            try (Statement st = kon.createStatement()) {
                st.execute("ALTER TABLE produktua ADD COLUMN irudia_mota VARCHAR(50) NULL");
            } catch (SQLException ignored) {
            }
        }
    }

    private boolean badagoZutabea(Connection kon, String colName) {
        String sql = "SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS "
                   + "WHERE LOWER(TABLE_SCHEMA) = LOWER(SCHEMA()) "
                   + "AND LOWER(TABLE_NAME) = 'produktua' "
                   + "AND LOWER(COLUMN_NAME) = ?";
        try (PreparedStatement ps = kon.prepareStatement(sql)) {
            ps.setString(1, colName.toLowerCase(Locale.ROOT));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ignored) {
            return false;
        }
    }

    /**
     * Produktu batek itxaroneko salmentetan (bukatuta = false) erreserbatuta dituen unitateak itzultzen ditu.
     */
    public int lortuErreserbatuta(String idProduktua) {
        if (idProduktua == null || idProduktua.trim().isEmpty()) {
            return 0;
        }
        String sql = "SELECT COALESCE(SUM(sd.kantitatea), 0) "
                   + "FROM saldu_da sd "
                   + "JOIN salmenta s ON sd.idSalmenta = s.idSalmenta "
                   + "WHERE sd.idProduktua = ? AND s.bukatuta = false";
        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql)) {
            ps.setString(1, idProduktua.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            LoggerHtml.logError("Errorea erreserbatutako kantitatea kontsultatzean: " + idProduktua, e);
        }
        return 0;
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
        String sql = "SELECT p.idProduktua, p.produktuIzena, COALESCE(p.deskribapena, '') AS deskribapena, "
                   + "p.prezioa, p.stock, p.stock_minimoa, p.mota, " + SQL_ERRESERBATUTA
                   + " FROM produktua p WHERE LOWER(p.produktuIzena) LIKE ? OR LOWER(p.idProduktua) LIKE ? OR LOWER(COALESCE(p.deskribapena, '')) LIKE ? "
                   + "ORDER BY p.idProduktua ASC";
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
                            + garbituTestua(rs.getString("mota")) + ";;"
                            + rs.getInt("erreserbatuta");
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
                "SELECT p.idProduktua, p.produktuIzena, COALESCE(p.deskribapena, '') AS deskribapena, "
              + "p.prezioa, p.stock, p.stock_minimoa, p.mota, " + SQL_ERRESERBATUTA
              + " FROM produktua p WHERE 1=1");

        ArrayList<Object> params = new ArrayList<>();

        if (testua != null && !testua.trim().isEmpty()) {
            String q = "%" + testua.trim().toLowerCase(Locale.ROOT) + "%";
            sql.append(" AND (LOWER(p.produktuIzena) LIKE ? OR LOWER(p.idProduktua) LIKE ? OR LOWER(COALESCE(p.deskribapena, '')) LIKE ?)");
            params.add(q);
            params.add(q);
            params.add(q);
        }
        if (mota != null && !mota.trim().isEmpty()) {
            String kanonikoa = ArtikuluMota.motaDatuBasera(mota);
            if (!"Guztiak".equalsIgnoreCase(kanonikoa)) {
                sql.append(" AND LOWER(p.mota) = ?");
                params.add(kanonikoa.toLowerCase(Locale.ROOT));
            }
        }
        if (prezioMin != null && !prezioMin.trim().isEmpty()) {
            try {
                double pMin = Double.parseDouble(prezioMin.trim().replace(",", "."));
                sql.append(" AND p.prezioa >= ?");
                params.add(pMin);
            } catch (NumberFormatException e) {
                LoggerHtml.logError("Errorea prezio minimoa zenbaki bihurtzean", e);
            }
        }
        if (prezioMax != null && !prezioMax.trim().isEmpty()) {
            try {
                double pMax = Double.parseDouble(prezioMax.trim().replace(",", "."));
                sql.append(" AND p.prezioa <= ?");
                params.add(pMax);
            } catch (NumberFormatException e) {
                LoggerHtml.logError("Errorea prezio maximoa zenbaki bihurtzean", e);
            }
        }

        sql.append(" ORDER BY p.idProduktua ASC");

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
                            + garbituTestua(rs.getString("mota")) + ";;"
                            + rs.getInt("erreserbatuta");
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
                   + "WHERE s.bukatuta = true AND s.data >= ? "
                   + "GROUP BY p.idProduktua, p.produktuIzena, p.mota "
                   + "ORDER BY total DESC LIMIT 5";
        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(mugaData));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(I18n.tf(
                            "dash.top.item",
                            rs.getString("idProduktua"),
                            rs.getString("produktuIzena"),
                            rs.getInt("total"),
                            ArtikuluMota.motaBistara(rs.getString("mota")).toUpperCase(Locale.ROOT)
                    ));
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
                String lerroa = I18n.tf(
                        "dash.alerts.item",
                        rs.getString("idProduktua"),
                        rs.getString("produktuIzena"),
                        rs.getInt("stock"),
                        rs.getInt("stock_minimoa")
                );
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
        return gehituProduktua(id, izena, deskribapena, prezioa, stock, stockMinimoa, mota, null, null);
    }

    /**
     * Artikulu berri bat gehitzen du datu-basera, aukeran produktuaren irudia ere gordez.
     */
    public boolean gehituProduktua(String id, String izena, String deskribapena, double prezioa,
                                   int stock, int stockMinimoa, String mota, byte[] irudia, String irudiaMota) {
        azkenErrorea = "";
        if (!baliozkoIdDa(id)) {
            azkenErrorea = I18n.t("dao.prod.err.id.invalid");
            return false;
        }
        String idGarbia = id.trim();
        if (izena == null || izena.trim().isEmpty()) {
            azkenErrorea = I18n.t("dao.prod.err.name.req");
            return false;
        }
        if (prezioa < 0 || stock < 0 || stockMinimoa < 0) {
            azkenErrorea = I18n.t("dao.prod.err.negative");
            return false;
        }
        if (existitzenDaId(idGarbia)) {
            azkenErrorea = I18n.tf("dao.prod.err.id.exists", idGarbia);
            return false;
        }

        String sql = "INSERT INTO produktua (idProduktua, produktuIzena, deskribapena, prezioa, stock, stock_minimoa, mota, irudia, irudia_mota) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection kon = Konexioa.getKonexioa()) {
            ziurtatuIrudiaZutabeak(kon);
            try (PreparedStatement ps = kon.prepareStatement(sql)) {
                ps.setString(1, idGarbia);
                ps.setString(2, izena.trim());
                ps.setString(3, deskribapena != null ? deskribapena.trim() : "");
                ps.setDouble(4, prezioa);
                ps.setInt(5, stock);
                ps.setInt(6, stockMinimoa);
                ps.setString(7, mota != null ? ArtikuluMota.motaDatuBasera(mota) : "bestelakoak");
                ezarriIrudiaParametroak(ps, 8, 9, irudia, irudiaMota);
                boolean ondo = ps.executeUpdate() > 0;
                if (ondo) {
                    LoggerHtml.logActivity("Produktua gehitu da: " + idGarbia + " - " + izena);
                }
                return ondo;
            }
        } catch (SQLException e) {
            azkenErrorea = I18n.tf("dao.prod.err.db.add", e.getMessage());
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
        return eguneratuProduktua(idZaharra, idBerria, izena, deskribapena, prezioa, stock, stockMinimoa, mota, null, false, null, null);
    }

    /**
     * Artikulu baten datuak eguneratzen ditu transakzio atomikoan, aurreko irudia bere horretan mantenduz.
     */
    public boolean eguneratuProduktua(String idZaharra, String idBerria, String izena, String deskribapena,
                                      double prezioa, int stock, int stockMinimoa, String mota, Integer idKudeatzailea) {
        return eguneratuProduktua(idZaharra, idBerria, izena, deskribapena, prezioa, stock, stockMinimoa, mota, idKudeatzailea, false, null, null);
    }

    /**
     * Artikulu baten datuak eguneratzen ditu transakzio atomikoan (irudia aukeran eguneratuz/ezabatuz),
     * eta stock-a aldatu bada doikuntza-mugimendu automatikoa ('sartu'/'irten') erregistratzen du.
     */
    public boolean eguneratuProduktua(String idZaharra, String idBerria, String izena, String deskribapena,
                                      double prezioa, int stock, int stockMinimoa, String mota,
                                      Integer idKudeatzailea, boolean irudiaAldatuta, byte[] irudia, String irudiaMota) {
        azkenErrorea = "";
        azkenStockDoikuntza = 0;
        if (idZaharra == null || idZaharra.trim().isEmpty()) {
            azkenErrorea = I18n.t("dao.prod.err.orig.id.empty");
            return false;
        }
        if (!baliozkoIdDa(idBerria)) {
            azkenErrorea = I18n.t("dao.prod.err.new.id.invalid");
            return false;
        }
        if (izena == null || izena.trim().isEmpty()) {
            azkenErrorea = I18n.t("dao.prod.err.name.req");
            return false;
        }
        if (prezioa < 0 || stock < 0 || stockMinimoa < 0) {
            azkenErrorea = I18n.t("dao.prod.err.negative");
            return false;
        }

        String zaharra = idZaharra.trim();
        String berria = idBerria.trim();
        if (!zaharra.equalsIgnoreCase(berria) && existitzenDaId(berria)) {
            azkenErrorea = I18n.tf("dao.prod.err.new.id.exists", berria);
            return false;
        }

        String motaGarbia = mota != null ? ArtikuluMota.motaDatuBasera(mota) : "bestelakoak";
        String sqlAurkituStock = "SELECT stock FROM produktua WHERE idProduktua = ? FOR UPDATE";
        String sqlUpdate = irudiaAldatuta
                ? "UPDATE produktua SET idProduktua = ?, produktuIzena = ?, deskribapena = ?, prezioa = ?, stock = ?, stock_minimoa = ?, mota = ?, irudia = ?, irudia_mota = ? WHERE idProduktua = ?"
                : "UPDATE produktua SET idProduktua = ?, produktuIzena = ?, deskribapena = ?, prezioa = ?, stock = ?, stock_minimoa = ?, mota = ? WHERE idProduktua = ?";
        String sqlMugimendua = "INSERT INTO stockmugimendua (idProduktua, idKudeatzailea, data, kantitatea, mota) VALUES (?, ?, ?, ?, ?)";

        Connection kon = null;
        try {
            kon = Konexioa.getKonexioa();
            if (irudiaAldatuta) {
                ziurtatuIrudiaZutabeak(kon);
            }
            kon.setAutoCommit(false);

            int aurrekoStock;
            try (PreparedStatement psStock = kon.prepareStatement(sqlAurkituStock)) {
                psStock.setString(1, zaharra);
                try (ResultSet rs = psStock.executeQuery()) {
                    if (!rs.next()) {
                        kon.rollback();
                        azkenErrorea = I18n.tf("dao.prod.err.not.found", zaharra);
                        return false;
                    }
                    aurrekoStock = rs.getInt("stock");
                }
            }

            try (PreparedStatement ps = kon.prepareStatement(sqlUpdate)) {
                ps.setString(1, berria);
                ps.setString(2, izena.trim());
                ps.setString(3, deskribapena != null ? deskribapena.trim() : "");
                ps.setDouble(4, prezioa);
                ps.setInt(5, stock);
                ps.setInt(6, stockMinimoa);
                ps.setString(7, motaGarbia);
                if (irudiaAldatuta) {
                    ezarriIrudiaParametroak(ps, 8, 9, irudia, irudiaMota);
                    ps.setString(10, zaharra);
                } else {
                    ps.setString(8, zaharra);
                }
                if (ps.executeUpdate() <= 0) {
                    kon.rollback();
                    azkenErrorea = I18n.tf("dao.prod.err.not.found", zaharra);
                    return false;
                }
            }

            int delta = stock - aurrekoStock;
            if (delta != 0 && idKudeatzailea != null && idKudeatzailea > 0) {
                try (PreparedStatement psMug = kon.prepareStatement(sqlMugimendua)) {
                    psMug.setString(1, berria);
                    psMug.setInt(2, idKudeatzailea);
                    psMug.setDate(3, java.sql.Date.valueOf(LocalDate.now()));
                    psMug.setInt(4, Math.abs(delta));
                    psMug.setString(5, delta > 0 ? "sartu" : "irten");
                    psMug.executeUpdate();
                }
                azkenStockDoikuntza = delta;
            }

            kon.commit();
            LoggerHtml.logActivity("Produktua (" + zaharra + " -> " + berria + ") eguneratu da"
                    + (azkenStockDoikuntza != 0 ? " [Stock doikuntza: " + azkenStockDoikuntza + "]" : "") + ".");
            return true;
        } catch (SQLException e) {
            azkenErrorea = I18n.tf("dao.prod.err.db.upd", e.getMessage());
            System.err.println("Errorea produktua eguneratzean: " + e.getMessage());
            LoggerHtml.logError("Errorea produktua (" + zaharra + ") eguneratzean", e);
            if (kon != null) {
                try {
                    kon.rollback();
                } catch (SQLException ex) {
                    LoggerHtml.logError("Errorea rollback egiterakoan (eguneratuProduktua)", ex);
                }
            }
            return false;
        } finally {
            if (kon != null) {
                try {
                    kon.setAutoCommit(true);
                    kon.close();
                } catch (SQLException ex) {
                    LoggerHtml.logError("Errorea konexioa ixterakoan (eguneratuProduktua)", ex);
                }
            }
        }
    }

    public boolean eguneratuProduktua(String id, String izena, String deskribapena, double prezioa, int stock, int stockMinimoa, String mota) {
        return eguneratuProduktua(id, id, izena, deskribapena, prezioa, stock, stockMinimoa, mota, null);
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
              + "WHERE s.bukatuta = true"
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
        String sql = "SELECT COALESCE(SUM(totala), 0) FROM salmenta WHERE bukatuta = true";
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
        String sql = "SELECT COALESCE(SUM(totala), 0) FROM salmenta WHERE bukatuta = true AND data = ?";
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

    /**
     * Azken N egunetako salmenta amaituen bilakaera itzultzen du egun bakoitzerako (0.0 hutsuneetan).
     */
    public Map<LocalDate, Double> lortuEgunekoSalmentak(int egunak) {
        int epe = Math.max(1, egunak);
        LocalDate gaur = LocalDate.now();
        LocalDate hasiera = gaur.minusDays(epe - 1L);

        Map<LocalDate, Double> seriea = new LinkedHashMap<>();
        for (LocalDate d = hasiera; !d.isAfter(gaur); d = d.plusDays(1)) {
            seriea.put(d, 0.0);
        }

        String sql = "SELECT data, COALESCE(SUM(totala), 0) AS guztira "
                + "FROM salmenta WHERE bukatuta = true AND data >= ? AND data <= ? "
                + "GROUP BY data ORDER BY data ASC";
        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(hasiera));
            ps.setDate(2, java.sql.Date.valueOf(gaur));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    java.sql.Date d = rs.getDate("data");
                    if (d != null) {
                        LocalDate ld = d.toLocalDate();
                        if (seriea.containsKey(ld)) {
                            seriea.put(ld, rs.getDouble("guztira"));
                        }
                    }
                }
            }
        } catch (SQLException e) {
            LoggerHtml.logError("Errorea eguneko salmenten seriea lortzean", e);
        }
        return seriea;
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
