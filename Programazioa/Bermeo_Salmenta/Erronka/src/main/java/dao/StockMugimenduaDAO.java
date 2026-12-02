package dao;

import Logger.LoggerHtml;

import java.sql.*;
import java.util.ArrayList;
import java.util.Locale;

/**
 * Stock mugimenduen (sarrerak eta irteerak) datu-baseko eragiketak kudeatzen dituen klasea (DAO).
 */
public class StockMugimenduaDAO {

    private String azkenErrorea = "";

    public String getAzkenErrorea() {
        return azkenErrorea;
    }

    private static String garbituTestua(String s) {
        return s == null ? "" : s.replace(";;", " ");
    }

    private String formatMugimendua(ResultSet rs) throws SQLException {
        return rs.getInt("idMugimendua") + ";;"
                + garbituTestua(rs.getString("idProduktua")) + ";;"
                + garbituTestua(rs.getString("produktuIzena")) + ";;"
                + garbituTestua(rs.getString("deskribapena")) + ";;"
                + garbituTestua(rs.getString("erabiltzaileIzena")) + ";;"
                + rs.getDate("data").toString() + ";;"
                + rs.getInt("kantitatea") + ";;"
                + garbituTestua(rs.getString("mota"));
    }

    /**
     * Datu-baseko stock mugimendu guztiak lortzen ditu String formatuan.
     * Formatua: idMugimendua;;idProduktua;;produktuIzena;;deskribapena;;erabiltzaileIzena;;data;;kantitatea;;mota
     */
    public ArrayList<String> lortuMugimenduGuztiak() {
        ArrayList<String> lista = new ArrayList<>();
        String sql = "SELECT m.idMugimendua, p.idProduktua, p.produktuIzena, COALESCE(p.deskribapena, '') AS deskribapena, "
                   + "e.erabiltzaileIzena, m.data, m.kantitatea, m.mota "
                   + "FROM stockmugimendua m "
                   + "JOIN produktua p ON m.idProduktua = p.idProduktua "
                   + "JOIN erabiltzailea e ON m.idKudeatzailea = e.idErabiltzailea "
                   + "ORDER BY m.data DESC, m.idMugimendua DESC";

        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(formatMugimendua(rs));
            }
            LoggerHtml.logActivity("Stock mugimendu guztiak lortu dira.");
        } catch (SQLException e) {
            System.err.println("Errorea mugimenduak kargatzean: " + e.getMessage());
            LoggerHtml.logError("Errorea stock mugimenduak kargatzean", e);
        }
        return lista;
    }

    /**
     * Stock mugimenduak bilatzen ditu izenaren, ID-aren edo motaren arabera.
     */
    public ArrayList<String> lortuMugimenduakIzenetik(String testua) {
        ArrayList<String> lista = new ArrayList<>();
        String bilaketa = testua == null ? "" : testua.trim().toLowerCase(Locale.ROOT);
        String sql = "SELECT m.idMugimendua, p.idProduktua, p.produktuIzena, COALESCE(p.deskribapena, '') AS deskribapena, "
                   + "e.erabiltzaileIzena, m.data, m.kantitatea, m.mota "
                   + "FROM stockmugimendua m "
                   + "JOIN produktua p ON m.idProduktua = p.idProduktua "
                   + "JOIN erabiltzailea e ON m.idKudeatzailea = e.idErabiltzailea "
                   + "WHERE LOWER(p.produktuIzena) LIKE ? OR LOWER(p.idProduktua) LIKE ? OR LOWER(m.mota) LIKE ? OR CAST(m.idMugimendua AS CHAR) LIKE ? "
                   + "ORDER BY m.data DESC, m.idMugimendua DESC";
        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql)) {
            ps.setString(1, "%" + bilaketa + "%");
            ps.setString(2, "%" + bilaketa + "%");
            ps.setString(3, "%" + bilaketa + "%");
            ps.setString(4, "%" + bilaketa + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(formatMugimendua(rs));
                }
            }
            LoggerHtml.logActivity("Stock mugimenduak bilatu dira izenetik: " + testua);
        } catch (SQLException e) {
            System.err.println("Errorea mugimenduak izenetik bilatzean: " + e.getMessage());
            LoggerHtml.logError("Errorea mugimenduak izenetik bilatzean", e);
        }
        return lista;
    }

    /**
     * Stock mugimenduen bilaketa aurreratua egiten du iragazki ezberdinak erabiliz.
     */
    public ArrayList<String> bilaketaAurreratua(String testua, String mota, String kudeatzailea, String dataHasiera, String dataAmaiera) {
        ArrayList<String> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT m.idMugimendua, p.idProduktua, p.produktuIzena, COALESCE(p.deskribapena, '') AS deskribapena, "
              + "e.erabiltzaileIzena, m.data, m.kantitatea, m.mota "
              + "FROM stockmugimendua m "
              + "JOIN produktua p ON m.idProduktua = p.idProduktua "
              + "JOIN erabiltzailea e ON m.idKudeatzailea = e.idErabiltzailea "
              + "WHERE 1=1"
        );

        ArrayList<Object> params = new ArrayList<>();

        if (testua != null && !testua.trim().isEmpty()) {
            String q = "%" + testua.trim().toLowerCase(Locale.ROOT) + "%";
            sql.append(" AND (LOWER(p.produktuIzena) LIKE ? OR LOWER(p.idProduktua) LIKE ? OR LOWER(COALESCE(p.deskribapena, '')) LIKE ? OR CAST(m.idMugimendua AS CHAR) LIKE ?)");
            params.add(q);
            params.add(q);
            params.add(q);
            params.add(q);
        }

        if (mota != null && !mota.equalsIgnoreCase("Guztiak") && !mota.equalsIgnoreCase("Todos")) {
            String motaDb = normalizatuMota(mota);
            if (motaDb != null) {
                sql.append(" AND LOWER(m.mota) = ?");
                params.add(motaDb);
            }
        }

        if (kudeatzailea != null && !kudeatzailea.equalsIgnoreCase("Guztiak") && !kudeatzailea.equalsIgnoreCase("Todos")) {
            try {
                int kudeatzaileaId = Integer.parseInt(kudeatzailea.split(" - ")[0].trim());
                sql.append(" AND m.idKudeatzailea = ?");
                params.add(kudeatzaileaId);
            } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                LoggerHtml.logError("Errorea kudeatzailea ID lortzean bilaketa aurreratuan", e);
            }
        }
        if (dataHasiera != null && !dataHasiera.trim().isEmpty()) {
            sql.append(" AND m.data >= ?");
            params.add(java.sql.Date.valueOf(dataHasiera.trim()));
        }
        if (dataAmaiera != null && !dataAmaiera.trim().isEmpty()) {
            sql.append(" AND m.data <= ?");
            params.add(java.sql.Date.valueOf(dataAmaiera.trim()));
        }

        sql.append(" ORDER BY m.data DESC, m.idMugimendua DESC");

        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(formatMugimendua(rs));
                }
            }
            LoggerHtml.logActivity("Stock mugimenduen bilaketa aurreratua egin da.");
        } catch (SQLException | IllegalArgumentException e) {
            System.err.println("Errorea datak lortzean bilaketa aurreratuan: " + e.getMessage());
            LoggerHtml.logError("Errorea datak lortzean bilaketa aurreratuan", e);
        }
        return lista;
    }

    private String normalizatuMota(String mota) {
        if (mota == null) return null;
        String m = mota.trim().toLowerCase(Locale.ROOT);
        if ("sarrera".equals(m) || "sartu".equals(m) || "entrada".equals(m)) return "sartu";
        if ("irteera".equals(m) || "irten".equals(m) || "salida".equals(m)) return "irten";
        return m;
    }

    /**
     * Stock mugimendu berri bat gehitzen du datu-basean transakzio atomiko batean,
     * eta stock-a negatiboan jartzea eragozten du.
     */
    public boolean gehituMugimendua(String idProduktua, int idKudeatzailea, int kantitatea, String data, String mota) {
        azkenErrorea = "";
        if (idProduktua == null || idProduktua.trim().isEmpty()) {
            azkenErrorea = "Artikuluaren ID-a derrigorrezkoa da.";
            return false;
        }
        if (kantitatea <= 0) {
            azkenErrorea = "Kantitatea 0 baino handiagoa izan behar da.";
            return false;
        }
        String motaGarbia = normalizatuMota(mota);
        if (!"sartu".equals(motaGarbia) && !"irten".equals(motaGarbia)) {
            azkenErrorea = "Mugimendu mota baliogabea: " + mota;
            return false;
        }

        java.sql.Date sqlDate;
        try {
            sqlDate = java.sql.Date.valueOf(data.trim());
        } catch (Exception e) {
            azkenErrorea = "Dataren formatua okerra da (UUUU-HH-EE).";
            return false;
        }

        String idGarbia = idProduktua.trim();
        Connection kon = null;
        try {
            kon = Konexioa.getKonexioa();
            kon.setAutoCommit(false);

            int unekoStock;
            String produktuIzena;
            String sqlCheck = "SELECT stock, produktuIzena FROM produktua WHERE idProduktua = ? FOR UPDATE";
            try (PreparedStatement psCheck = kon.prepareStatement(sqlCheck)) {
                psCheck.setString(1, idGarbia);
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (!rs.next()) {
                        kon.rollback();
                        azkenErrorea = "Ez da aurkitu '" + idGarbia + "' ID-a duen artikulurik.";
                        return false;
                    }
                    unekoStock = rs.getInt("stock");
                    produktuIzena = rs.getString("produktuIzena");
                }
            }

            if ("irten".equals(motaGarbia)) {
                if (unekoStock < kantitatea) {
                    kon.rollback();
                    azkenErrorea = "Stock nahikorik ez '" + produktuIzena + "' artikuluan! Uneko stock-a: "
                            + unekoStock + ", eskatutako irteera: " + kantitatea + ".";
                    return false;
                }
                String sqlUpdate = "UPDATE produktua SET stock = stock - ? WHERE idProduktua = ? AND stock >= ?";
                try (PreparedStatement psUpd = kon.prepareStatement(sqlUpdate)) {
                    psUpd.setInt(1, kantitatea);
                    psUpd.setString(2, idGarbia);
                    psUpd.setInt(3, kantitatea);
                    if (psUpd.executeUpdate() != 1) {
                        kon.rollback();
                        azkenErrorea = "Ezin izan da stock-a eguneratu (stock nahikorik ez).";
                        return false;
                    }
                }
            } else {
                String sqlUpdate = "UPDATE produktua SET stock = stock + ? WHERE idProduktua = ?";
                try (PreparedStatement psUpd = kon.prepareStatement(sqlUpdate)) {
                    psUpd.setInt(1, kantitatea);
                    psUpd.setString(2, idGarbia);
                    if (psUpd.executeUpdate() != 1) {
                        kon.rollback();
                        azkenErrorea = "Ezin izan da stock-a handitu.";
                        return false;
                    }
                }
            }

            String sqlMugimendua = "INSERT INTO stockmugimendua (idProduktua, idKudeatzailea, data, kantitatea, mota) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps1 = kon.prepareStatement(sqlMugimendua)) {
                ps1.setString(1, idGarbia);
                ps1.setInt(2, idKudeatzailea);
                ps1.setDate(3, sqlDate);
                ps1.setInt(4, kantitatea);
                ps1.setString(5, motaGarbia);
                ps1.executeUpdate();
            }

            kon.commit();
            LoggerHtml.logActivity("Stock mugimendu berria gehitu da: Produktua " + idGarbia + ", Mota " + motaGarbia + ", Kantitatea " + kantitatea);
            return true;

        } catch (SQLException e) {
            azkenErrorea = "Errorea mugimendua gehitzean: " + e.getMessage();
            System.err.println(azkenErrorea);
            LoggerHtml.logError("Errorea mugimendua gehitzean", e);
            if (kon != null) {
                try {
                    kon.rollback();
                } catch (SQLException ex) {
                    LoggerHtml.logError("Errorea rollback egiterakoan (gehituMugimendua)", ex);
                }
            }
            return false;
        } finally {
            if (kon != null) {
                try {
                    kon.setAutoCommit(true);
                    kon.close();
                } catch (SQLException ex) {
                    LoggerHtml.logError("Errorea konexioa ixterakoan (gehituMugimendua)", ex);
                }
            }
        }
    }
}
