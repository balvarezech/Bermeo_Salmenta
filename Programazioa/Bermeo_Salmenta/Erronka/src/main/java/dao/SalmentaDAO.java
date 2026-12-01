package dao;

import Logger.LoggerHtml;
import model.OrgakoLerroa;

import java.sql.*;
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
            if (kon != null) {
                try {
                    kon.rollback();
                } catch (SQLException ex) {
                    LoggerHtml.logError("Errorea rollback egiterakoan (gehituProduktuaSalmentara)", ex);
                }
            }
            return false;
        } finally {
            if (kon != null) {
                try {
                    kon.setAutoCommit(true);
                    kon.close();
                } catch (SQLException ex) {
                    LoggerHtml.logError("Errorea konexioa ixterakoan (gehituProduktuaSalmentara)", ex);
                }
            }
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
     * Salmenta osoa transakzio atomiko bakar batean erregistratzen du:
     * 1. Lerro errepikatuak bateratzen ditu.
     * 2. Produktu bakoitzaren stock-a blokeatu eta nahikoa dagoela egiaztatzen du (stock < 0 eragotziz).
     * 3. Salmenta, saldu_da lerroak eta stockmugimendua ('irten') gordetzen ditu.
     * 4. Stock-a deskontatzen du.
     *
     * @return Sortutako salmentaren ID-a, edo -1 errorea egon bada (xehetasuna getAzkenErrorea()-n).
     */
    public int erregistratuSalmentaOsoa(int idSaltzailea, String data, List<OrgakoLerroa> lerroak) {
        azkenErrorea = "";
        if (lerroak == null || lerroak.isEmpty()) {
            azkenErrorea = "Orga hutsik dago.";
            return -1;
        }

        java.sql.Date sqlData;
        try {
            sqlData = java.sql.Date.valueOf(data.trim());
        } catch (Exception e) {
            azkenErrorea = "Dataren formatua okerra da.";
            return -1;
        }

        Map<String, OrgakoLerroa> bateratuak = new LinkedHashMap<>();
        for (OrgakoLerroa l : lerroak) {
            if (l.getIdProduktua() == null || l.getIdProduktua().trim().isEmpty() || l.getKantitatea() <= 0) {
                azkenErrorea = "Salmenta lerro baliogabea.";
                return -1;
            }
            String id = l.getIdProduktua().trim();
            OrgakoLerroa lehendik = bateratuak.get(id);
            if (lehendik == null) {
                bateratuak.put(id, new OrgakoLerroa(id, l.getIzena(), l.getPrezioa(), l.getKantitatea()));
            } else {
                lehendik.setKantitatea(lehendik.getKantitatea() + l.getKantitatea());
            }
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

            int idSalmenta = -1;
            String sqlSalmenta = "INSERT INTO salmenta (idSaltzailea, totala, data, bukatuta) VALUES (?, ?, ?, true)";
            try (PreparedStatement psSal = kon.prepareStatement(sqlSalmenta, Statement.RETURN_GENERATED_KEYS)) {
                psSal.setInt(1, idSaltzailea);
                psSal.setDouble(2, totala);
                psSal.setDate(3, sqlData);
                psSal.executeUpdate();
                try (ResultSet rsKeys = psSal.getGeneratedKeys()) {
                    if (rsKeys.next()) {
                        idSalmenta = rsKeys.getInt(1);
                    }
                }
            }

            if (idSalmenta == -1) {
                kon.rollback();
                azkenErrorea = "Ezin izan da salmentaren ID-a lortu.";
                return -1;
            }

            String sqlSalduDa = "INSERT INTO saldu_da (idProduktua, idSalmenta, kantitatea, prezioa) VALUES (?, ?, ?, ?)";
            String sqlMugimendua = "INSERT INTO stockmugimendua (idProduktua, idKudeatzailea, data, kantitatea, mota) VALUES (?, ?, ?, ?, 'irten')";
            String sqlUpdateStock = "UPDATE produktua SET stock = stock - ? WHERE idProduktua = ? AND stock >= ?";

            for (OrgakoLerroa lerroa : bateratuak.values()) {
                try (PreparedStatement psSd = kon.prepareStatement(sqlSalduDa)) {
                    psSd.setString(1, lerroa.getIdProduktua());
                    psSd.setInt(2, idSalmenta);
                    psSd.setInt(3, lerroa.getKantitatea());
                    psSd.setDouble(4, lerroa.getPrezioa());
                    psSd.executeUpdate();
                }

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
            if (kon != null) {
                try {
                    kon.rollback();
                } catch (SQLException ex) {
                    LoggerHtml.logError("Errorea rollback egiterakoan (erregistratuSalmentaOsoa)", ex);
                }
            }
            return -1;
        } finally {
            if (kon != null) {
                try {
                    kon.setAutoCommit(true);
                    kon.close();
                } catch (SQLException ex) {
                    LoggerHtml.logError("Errorea konexioa ixterakoan (erregistratuSalmentaOsoa)", ex);
                }
            }
        }
    }
}
