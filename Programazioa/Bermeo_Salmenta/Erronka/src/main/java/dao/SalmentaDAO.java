package dao;

import Logger.LoggerHtml;
import model.OrgakoLerroa;
import model.SalmentaItxaronean;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Salmenten datu-baseko eragiketak kudeatzen dituen klasea (DAO).
 */
public class SalmentaDAO {

    private String azkenErrorea = "";

    public String getAzkenErrorea() {
        return azkenErrorea;
    }

    /**
     * Salmenta berri bat sortzen du datu-basean, totala hasieran 0.0 izanda.
     */
    public int sortuSalmenta(int idSaltzailea, String data) {
        String sql = "INSERT INTO salmenta (idSaltzailea, totala, data, bukatuta) VALUES (?, 0.0, ?, false)";
        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, idSaltzailea);
            ps.setDate(2, java.sql.Date.valueOf(data));
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    LoggerHtml.logActivity("Salmenta berria sortu da. ID: " + id + ", Saltzailea: " + idSaltzailea);
                    return id;
                }
            }
        } catch (SQLException e) {
            System.err.println("ERROREA salmenta sortzean: " + e.getMessage());
            LoggerHtml.logError("Errorea salmenta sortzean. Saltzailea ID: " + idSaltzailea, e);
        }
        return -1;
    }

    /**
     * Produktu bat gehitzen du existitzen den salmentara.
     */
    public boolean gehituProduktuaSalmentara(int idSalmenta, String idProduktua, int kantitatea, double prezioa) {
        if (kantitatea <= 0 || idProduktua == null || idProduktua.trim().isEmpty()) {
            return false;
        }
        Connection kon = null;
        try {
            kon = Konexioa.getKonexioa();
            kon.setAutoCommit(false);

            String sqlDetalle = "INSERT INTO saldu_da (idProduktua, idSalmenta, kantitatea, prezioa) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps1 = kon.prepareStatement(sqlDetalle)) {
                ps1.setString(1, idProduktua.trim());
                ps1.setInt(2, idSalmenta);
                ps1.setInt(3, kantitatea);
                ps1.setDouble(4, prezioa);
                ps1.executeUpdate();
            }

            kon.commit();
            LoggerHtml.logActivity("Produktua (" + idProduktua + ") gehitu da salmentara (" + idSalmenta + "). Kantitatea: " + kantitatea);
            return true;
        } catch (SQLException e) {
            LoggerHtml.logError("Errorea produktua (" + idProduktua + ") salmentara (" + idSalmenta + ") gehitzean", e);
            rollbackSegurua(kon, "gehituProduktuaSalmentara");
            return false;
        } finally {
            itxiKonexioa(kon, "gehituProduktuaSalmentara");
        }
    }

    /**
     * Salmenta baten egoera "bukatuta" bezala markatzen du eta totala eguneratzen du.
     */
    public boolean bukatuSalmenta(int idSalmenta, double totala) {
        String sql = "UPDATE salmenta SET totala = ?, bukatuta = true WHERE idSalmenta = ?";
        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql)) {
            ps.setDouble(1, totala);
            ps.setInt(2, idSalmenta);
            boolean ondo = ps.executeUpdate() > 0;
            if (ondo) {
                LoggerHtml.logActivity("Salmenta (" + idSalmenta + ") bukatu da. Totala: " + totala);
            }
            return ondo;
        } catch (SQLException e) {
            LoggerHtml.logError("Errorea salmenta (" + idSalmenta + ") bukatzean", e);
        }
        return false;
    }

    /**
     * Orga itxaronean (bukatuta = false) gordetzen du stock-a deskontatu gabe,
     * bezeroa beranduago artatzen jarraitzeko.
     *
     * @return Itxaroneko salmentaren ID-a, edo -1 errorea egon bada.
     */
    public int gordeItxaronean(Integer lehendikIdSalmenta, int idSaltzailea, String data, List<OrgakoLerroa> lerroak) {
        azkenErrorea = "";
        Map<String, OrgakoLerroa> bateratuak = bateratuEtaBalidatu(lerroak);
        if (bateratuak == null) {
            return -1;
        }
        java.sql.Date sqlData = parseData(data);
        if (sqlData == null) {
            return -1;
        }

        double totala = kalkulatuTotala(bateratuak.values());
        Connection kon = null;
        try {
            kon = Konexioa.getKonexioa();
            kon.setAutoCommit(false);

            int idSalmenta;
            if (lehendikIdSalmenta != null && lehendikIdSalmenta > 0) {
                if (!egiaztatuItxaroneanDago(kon, lehendikIdSalmenta)) {
                    kon.rollback();
                    return -1;
                }
                idSalmenta = lehendikIdSalmenta;
                ezabatuLerroakSalmentatik(kon, idSalmenta);
                String sqlUpd = "UPDATE salmenta SET idSaltzailea = ?, totala = ?, data = ?, bukatuta = false WHERE idSalmenta = ?";
                try (PreparedStatement ps = kon.prepareStatement(sqlUpd)) {
                    ps.setInt(1, idSaltzailea);
                    ps.setDouble(2, totala);
                    ps.setDate(3, sqlData);
                    ps.setInt(4, idSalmenta);
                    ps.executeUpdate();
                }
            } else {
                String sqlIns = "INSERT INTO salmenta (idSaltzailea, totala, data, bukatuta) VALUES (?, ?, ?, false)";
                idSalmenta = sortuSalmentaBurua(kon, sqlIns, idSaltzailea, totala, sqlData);
                if (idSalmenta == -1) {
                    kon.rollback();
                    azkenErrorea = "Ezin izan da itxaroneko salmentaren ID-a lortu.";
                    return -1;
                }
            }

            txertatuSalduDaLerroak(kon, idSalmenta, bateratuak.values());
            kon.commit();
            LoggerHtml.logActivity("Salmenta itxaronean gorde da. ID: " + idSalmenta + ", Totala: " + totala);
            return idSalmenta;
        } catch (SQLException e) {
            azkenErrorea = "Errorea salmenta itxaronean gordetzean: " + e.getMessage();
            LoggerHtml.logError("Errorea salmenta itxaronean gordetzean", e);
            rollbackSegurua(kon, "gordeItxaronean");
            return -1;
        } finally {
            itxiKonexioa(kon, "gordeItxaronean");
        }
    }

    /**
     * Itxaronean dauden salmenta guztiak itzultzen ditu (aukeran saltzaile batenak bakarrik).
     */
    public List<SalmentaItxaronean> lortuItxaronekoSalmentak(Integer idSaltzailea) {
        List<SalmentaItxaronean> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT s.idSalmenta, s.idSaltzailea, COALESCE(e.erabiltzaileIzena, '') AS saltzailea, "
                        + "s.data, s.totala, COUNT(sd.idProduktua) AS lerroKop, COALESCE(SUM(sd.kantitatea), 0) AS unitateKop "
                        + "FROM salmenta s "
                        + "LEFT JOIN erabiltzailea e ON s.idSaltzailea = e.idErabiltzailea "
                        + "LEFT JOIN saldu_da sd ON s.idSalmenta = sd.idSalmenta "
                        + "WHERE s.bukatuta = false"
        );
        if (idSaltzailea != null && idSaltzailea > 0) {
            sql.append(" AND s.idSaltzailea = ?");
        }
        sql.append(" GROUP BY s.idSalmenta, s.idSaltzailea, e.erabiltzaileIzena, s.data, s.totala ORDER BY s.idSalmenta DESC");

        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql.toString())) {
            if (idSaltzailea != null && idSaltzailea > 0) {
                ps.setInt(1, idSaltzailea);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new SalmentaItxaronean(
                            rs.getInt("idSalmenta"),
                            rs.getInt("idSaltzailea"),
                            rs.getString("saltzailea"),
                            rs.getDate("data").toString(),
                            rs.getDouble("totala"),
                            rs.getInt("lerroKop"),
                            rs.getInt("unitateKop")
                    ));
                }
            }
        } catch (SQLException e) {
            LoggerHtml.logError("Errorea itxaroneko salmentak lortzean", e);
        }
        return lista;
    }

    /**
     * Salmenta baten produktu-lerroak irakurtzen ditu (itxaroneko orga berreskuratzeko).
     */
    public List<OrgakoLerroa> lortuSalmentarenLerroak(int idSalmenta) {
        List<OrgakoLerroa> lerroak = new ArrayList<>();
        String sql = "SELECT sd.idProduktua, COALESCE(p.produktuIzena, sd.idProduktua) AS produktuIzena, sd.prezioa, sd.kantitatea "
                + "FROM saldu_da sd "
                + "LEFT JOIN produktua p ON sd.idProduktua = p.idProduktua "
                + "WHERE sd.idSalmenta = ? ORDER BY sd.idProduktua ASC";
        try (Connection kon = Konexioa.getKonexioa();
             PreparedStatement ps = kon.prepareStatement(sql)) {
            ps.setInt(1, idSalmenta);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lerroak.add(new OrgakoLerroa(
                            rs.getString("idProduktua"),
                            rs.getString("produktuIzena"),
                            rs.getDouble("prezioa"),
                            rs.getInt("kantitatea")
                    ));
                }
            }
        } catch (SQLException e) {
            LoggerHtml.logError("Errorea salmentaren lerroak irakurtzean (" + idSalmenta + ")", e);
        }
        return lerroak;
    }

    /**
     * Itxaroneko salmenta bat (bukatuta = false bakarrik) ezabatzen du datu-basetik.
     */
    public boolean ezabatuItxaronekoSalmenta(int idSalmenta) {
        azkenErrorea = "";
        if (idSalmenta <= 0) {
            return false;
        }
        Connection kon = null;
        try {
            kon = Konexioa.getKonexioa();
            kon.setAutoCommit(false);

            if (!egiaztatuItxaroneanDago(kon, idSalmenta)) {
                kon.rollback();
                return false;
            }
            ezabatuLerroakSalmentatik(kon, idSalmenta);
            String sqlDel = "DELETE FROM salmenta WHERE idSalmenta = ? AND bukatuta = false";
            int ezabatua;
            try (PreparedStatement ps = kon.prepareStatement(sqlDel)) {
                ps.setInt(1, idSalmenta);
                ezabatua = ps.executeUpdate();
            }
            kon.commit();
            if (ezabatua > 0) {
                LoggerHtml.logActivity("Itxaroneko salmenta ezabatu da. ID: " + idSalmenta);
            }
            return ezabatua > 0;
        } catch (SQLException e) {
            azkenErrorea = "Errorea itxaroneko salmenta ezabatzean: " + e.getMessage();
            LoggerHtml.logError("Errorea itxaroneko salmenta ezabatzean (" + idSalmenta + ")", e);
            rollbackSegurua(kon, "ezabatuItxaronekoSalmenta");
            return false;
        } finally {
            itxiKonexioa(kon, "ezabatuItxaronekoSalmenta");
        }
    }

    /**
     * Salmenta osoa transakzio atomiko bakar batean erregistratzen du.
     */
    public int erregistratuSalmentaOsoa(int idSaltzailea, String data, List<OrgakoLerroa> lerroak) {
        return erregistratuSalmentaOsoa(null, idSaltzailea, data, lerroak);
    }

    /**
     * Salmenta osoa (berria edo aurretik itxaronean gordetakoa) transakzio atomiko bakar batean amaitzen du:
     * 1. Lerro errepikatuak bateratzen ditu.
     * 2. Produktu bakoitzaren stock-a blokeatu eta nahikoa dagoela egiaztatzen du (stock < 0 eragotziz).
     * 3. Salmenta (bukatuta=true), saldu_da lerroak eta stockmugimendua ('irten') gordetzen ditu.
     * 4. Stock-a deskontatzen du.
     */
    public int erregistratuSalmentaOsoa(Integer itxaronekoIdSalmenta, int idSaltzailea, String data, List<OrgakoLerroa> lerroak) {
        azkenErrorea = "";
        Map<String, OrgakoLerroa> bateratuak = bateratuEtaBalidatu(lerroak);
        if (bateratuak == null) {
            return -1;
        }
        java.sql.Date sqlData = parseData(data);
        if (sqlData == null) {
            return -1;
        }

        Connection kon = null;
        try {
            kon = Konexioa.getKonexioa();
            kon.setAutoCommit(false);

            double totala = 0.0;
            String sqlCheck = "SELECT stock, produktuIzena FROM produktua WHERE idProduktua = ? FOR UPDATE";
            for (OrgakoLerroa lerroa : bateratuak.values()) {
                try (PreparedStatement psCheck = kon.prepareStatement(sqlCheck)) {
                    psCheck.setString(1, lerroa.getIdProduktua());
                    try (ResultSet rs = psCheck.executeQuery()) {
                        if (!rs.next()) {
                            kon.rollback();
                            azkenErrorea = "Ez da aurkitu '" + lerroa.getIdProduktua() + "' artikulua.";
                            return -1;
                        }
                        int unekoStock = rs.getInt("stock");
                        String izenaDb = rs.getString("produktuIzena");
                        if (unekoStock < lerroa.getKantitatea()) {
                            kon.rollback();
                            azkenErrorea = "Stock nahikorik ez '" + izenaDb + "' (" + lerroa.getIdProduktua()
                                    + ") artikuluan. Stock-a: " + unekoStock + ", eskatutakoa: " + lerroa.getKantitatea() + ".";
                            return -1;
                        }
                    }
                }
                totala += lerroa.getSubtotala();
            }

            int idSalmenta;
            if (itxaronekoIdSalmenta != null && itxaronekoIdSalmenta > 0) {
                if (!egiaztatuItxaroneanDago(kon, itxaronekoIdSalmenta)) {
                    kon.rollback();
                    return -1;
                }
                idSalmenta = itxaronekoIdSalmenta;
                ezabatuLerroakSalmentatik(kon, idSalmenta);
                String sqlUpd = "UPDATE salmenta SET idSaltzailea = ?, totala = ?, data = ?, bukatuta = true WHERE idSalmenta = ? AND bukatuta = false";
                try (PreparedStatement psUpd = kon.prepareStatement(sqlUpd)) {
                    psUpd.setInt(1, idSaltzailea);
                    psUpd.setDouble(2, totala);
                    psUpd.setDate(3, sqlData);
                    psUpd.setInt(4, idSalmenta);
                    if (psUpd.executeUpdate() != 1) {
                        kon.rollback();
                        azkenErrorea = "Ezin izan da itxaroneko salmenta amaitu.";
                        return -1;
                    }
                }
            } else {
                String sqlSalmenta = "INSERT INTO salmenta (idSaltzailea, totala, data, bukatuta) VALUES (?, ?, ?, true)";
                idSalmenta = sortuSalmentaBurua(kon, sqlSalmenta, idSaltzailea, totala, sqlData);
                if (idSalmenta == -1) {
                    kon.rollback();
                    azkenErrorea = "Ezin izan da salmentaren ID-a lortu.";
                    return -1;
                }
            }

            String sqlMugimendua = "INSERT INTO stockmugimendua (idProduktua, idKudeatzailea, data, kantitatea, mota) VALUES (?, ?, ?, ?, 'irten')";
            String sqlUpdateStock = "UPDATE produktua SET stock = stock - ? WHERE idProduktua = ? AND stock >= ?";

            txertatuSalduDaLerroak(kon, idSalmenta, bateratuak.values());
            for (OrgakoLerroa lerroa : bateratuak.values()) {
                try (PreparedStatement psMug = kon.prepareStatement(sqlMugimendua)) {
                    psMug.setString(1, lerroa.getIdProduktua());
                    psMug.setInt(2, idSaltzailea);
                    psMug.setDate(3, sqlData);
                    psMug.setInt(4, lerroa.getKantitatea());
                    psMug.executeUpdate();
                }

                try (PreparedStatement psStock = kon.prepareStatement(sqlUpdateStock)) {
                    psStock.setInt(1, lerroa.getKantitatea());
                    psStock.setString(2, lerroa.getIdProduktua());
                    psStock.setInt(3, lerroa.getKantitatea());
                    if (psStock.executeUpdate() != 1) {
                        kon.rollback();
                        azkenErrorea = "Ezin izan da stock-a deskontatu '" + lerroa.getIdProduktua() + "' artikuluan.";
                        return -1;
                    }
                }
            }

            kon.commit();
            LoggerHtml.logActivity("Salmenta osoa burutu da. ID: " + idSalmenta + ", Totala: " + totala);
            return idSalmenta;
        } catch (SQLException e) {
            azkenErrorea = "Errorea salmenta gordetzean: " + e.getMessage();
            LoggerHtml.logError("Errorea salmenta osoa gordetzean", e);
            rollbackSegurua(kon, "erregistratuSalmentaOsoa");
            return -1;
        } finally {
            itxiKonexioa(kon, "erregistratuSalmentaOsoa");
        }
    }

    private Map<String, OrgakoLerroa> bateratuEtaBalidatu(List<OrgakoLerroa> lerroak) {
        if (lerroak == null || lerroak.isEmpty()) {
            azkenErrorea = "Orga hutsik dago.";
            return null;
        }
        Map<String, OrgakoLerroa> bateratuak = new LinkedHashMap<>();
        for (OrgakoLerroa l : lerroak) {
            if (l.getIdProduktua() == null || l.getIdProduktua().trim().isEmpty() || l.getKantitatea() <= 0) {
                azkenErrorea = "Salmenta lerro baliogabea.";
                return null;
            }
            String id = l.getIdProduktua().trim();
            OrgakoLerroa lehendik = bateratuak.get(id);
            if (lehendik == null) {
                bateratuak.put(id, new OrgakoLerroa(id, l.getIzena(), l.getPrezioa(), l.getKantitatea()));
            } else {
                lehendik.setKantitatea(lehendik.getKantitatea() + l.getKantitatea());
            }
        }
        return bateratuak;
    }

    private java.sql.Date parseData(String data) {
        try {
            return java.sql.Date.valueOf(data.trim());
        } catch (Exception e) {
            azkenErrorea = "Dataren formatua okerra da.";
            return null;
        }
    }

    private double kalkulatuTotala(Collection<OrgakoLerroa> lerroak) {
        double totala = 0.0;
        for (OrgakoLerroa l : lerroak) {
            totala += l.getSubtotala();
        }
        return totala;
    }

    private boolean egiaztatuItxaroneanDago(Connection kon, int idSalmenta) throws SQLException {
        String sql = "SELECT bukatuta FROM salmenta WHERE idSalmenta = ? FOR UPDATE";
        try (PreparedStatement ps = kon.prepareStatement(sql)) {
            ps.setInt(1, idSalmenta);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    azkenErrorea = "Ez da aurkitu itxaroneko salmenta (#" + idSalmenta + ").";
                    return false;
                }
                if (rs.getBoolean("bukatuta")) {
                    azkenErrorea = "Salmenta hau (#" + idSalmenta + ") dagoeneko amaituta dago.";
                    return false;
                }
                return true;
            }
        }
    }

    private int sortuSalmentaBurua(Connection kon, String sql, int idSaltzailea, double totala, java.sql.Date sqlData) throws SQLException {
        try (PreparedStatement psSal = kon.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            psSal.setInt(1, idSaltzailea);
            psSal.setDouble(2, totala);
            psSal.setDate(3, sqlData);
            psSal.executeUpdate();
            try (ResultSet rsKeys = psSal.getGeneratedKeys()) {
                if (rsKeys.next()) {
                    return rsKeys.getInt(1);
                }
            }
        }
        return -1;
    }

    private void ezabatuLerroakSalmentatik(Connection kon, int idSalmenta) throws SQLException {
        String sqlDel = "DELETE FROM saldu_da WHERE idSalmenta = ?";
        try (PreparedStatement ps = kon.prepareStatement(sqlDel)) {
            ps.setInt(1, idSalmenta);
            ps.executeUpdate();
        }
    }

    private void txertatuSalduDaLerroak(Connection kon, int idSalmenta, Collection<OrgakoLerroa> lerroak) throws SQLException {
        String sqlSalduDa = "INSERT INTO saldu_da (idProduktua, idSalmenta, kantitatea, prezioa) VALUES (?, ?, ?, ?)";
        for (OrgakoLerroa lerroa : lerroak) {
            try (PreparedStatement psSd = kon.prepareStatement(sqlSalduDa)) {
                psSd.setString(1, lerroa.getIdProduktua());
                psSd.setInt(2, idSalmenta);
                psSd.setInt(3, lerroa.getKantitatea());
                psSd.setDouble(4, lerroa.getPrezioa());
                psSd.executeUpdate();
            }
        }
    }

    private void rollbackSegurua(Connection kon, String metodoa) {
        if (kon != null) {
            try {
                kon.rollback();
            } catch (SQLException ex) {
                LoggerHtml.logError("Errorea rollback egiterakoan (" + metodoa + ")", ex);
            }
        }
    }

    private void itxiKonexioa(Connection kon, String metodoa) {
        if (kon != null) {
            try {
                kon.setAutoCommit(true);
                kon.close();
            } catch (SQLException ex) {
                LoggerHtml.logError("Errorea konexioa ixterakoan (" + metodoa + ")", ex);
            }
        }
    }
}
