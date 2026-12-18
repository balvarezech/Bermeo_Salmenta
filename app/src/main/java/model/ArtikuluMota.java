package model;

import util.I18n;

import java.util.Locale;

/**
 * Artikuluak izan ditzakeen motak eta haien ID aurrizkiak.
 *
 * @author Beñat eta Jon Ander
 * @version 01/05/2026
 */
public enum ArtikuluMota {
    /** Liburuak (LI) */
    LIBURUA("LI"),
    /** CDak (CD) */
    CD("CD"),
    /** Sarrerak (SA) */
    SARRERA("SA"),
    /** Kontserba motako artikuluak (KO) */
    KONTSERBA("KO"),
    /** Arropa motako artikuluak (AR) */
    ARROPA("AR"),
    /** Ticket motako artikuluak (TI) */
    TICKET("TI"),
    /** Beste mota bateko artikuluak (BE) */
    BESTELAKOAK("BE");

    private final String aurrizkia;

    ArtikuluMota(String aurrizkia) {
        this.aurrizkia = aurrizkia;
    }

    public String getAurrizkia() {
        return aurrizkia;
    }

    public String getDbIzena() {
        return name().toLowerCase(Locale.ROOT);
    }

    public String getBistakoIzena() {
        return I18n.t("cat." + getDbIzena());
    }

    /**
     * Artikulu mota guztiak itzultzen ditu uneko hizkuntzan (aukeran "Guztiak / Todos" barne).
     */
    public static String[] motaAukerak(boolean guztiakBarne) {
        ArtikuluMota[] vals = values();
        int offset = guztiakBarne ? 1 : 0;
        String[] res = new String[vals.length + offset];
        if (guztiakBarne) {
            res[0] = I18n.t("cat.all");
        }
        for (int i = 0; i < vals.length; i++) {
            res[i + offset] = vals[i].getBistakoIzena();
        }
        return res;
    }

    /**
     * Datu-baseko mota uneko hizkuntzako testura bihurtzen du.
     */
    public static String motaBistara(String dbMota) {
        if (dbMota == null || dbMota.trim().isEmpty()) {
            return BESTELAKOAK.getBistakoIzena();
        }
        String kanonikoa = motaDatuBasera(dbMota);
        if ("Guztiak".equalsIgnoreCase(kanonikoa)) {
            return I18n.t("cat.all");
        }
        for (ArtikuluMota m : values()) {
            if (m.getDbIzena().equalsIgnoreCase(kanonikoa)) {
                return m.getBistakoIzena();
            }
        }
        return dbMota.trim();
    }

    /**
     * UI-ko testua (euskaraz edo gaztelaniaz) datu-baseko izen kanonikora bihurtzen du.
     */
    public static String motaDatuBasera(String uiMota) {
        if (uiMota == null) {
            return "bestelakoak";
        }
        String g = uiMota.trim().toLowerCase(Locale.ROOT);
        switch (g) {
            case "guztiak":
            case "todos":
            case "todas":
                return "Guztiak";
            case "liburua":
            case "libro":
                return "liburua";
            case "cd":
                return "cd";
            case "sarrera":
            case "entrada":
                return "sarrera";
            case "kontserba":
            case "conserva":
                return "kontserba";
            case "arropa":
            case "ropa":
                return "arropa";
            case "ticket":
                return "ticket";
            case "bestelakoak":
            case "otros":
                return "bestelakoak";
            default:
                return g;
        }
    }

    /**
     * Artikulu motaren edo izenaren arabera 2 letrako ID aurrizkia proposatzen du.
     * Liburua -> LI, CD -> CD, Sarrera -> SA, Kontserba -> KO, Arropa -> AR, Ticket -> TI.
     * Bestelakoak edo ezezaguna denean eta izena badago, izenaren lehen 2 letra alfanumerikoak erabiltzen ditu.
     */
    public static String aurrizkiaLortu(String mota, String izena) {
        if (mota != null) {
            String kanonikoa = motaDatuBasera(mota).toUpperCase(Locale.ROOT);
            if (!"BESTELAKOAK".equals(kanonikoa)) {
                for (ArtikuluMota m : values()) {
                    if (m.name().equals(kanonikoa)) {
                        return m.getAurrizkia();
                    }
                }
            }
        }
        if (izena != null) {
            String alfanum = izena.trim().replaceAll("[^A-Za-z0-9]", "").toUpperCase(Locale.ROOT);
            if (alfanum.length() >= 2) {
                return alfanum.substring(0, 2);
            }
            if (alfanum.length() == 1) {
                return alfanum + "X";
            }
        }
        return BESTELAKOAK.getAurrizkia();
    }
}
