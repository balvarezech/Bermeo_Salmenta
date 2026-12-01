package model;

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

    /**
     * Artikulu motaren edo izenaren arabera 2 letrako ID aurrizkia proposatzen du.
     * Liburua -> LI, CD -> CD, Sarrera -> SA, Kontserba -> KO, Arropa -> AR, Ticket -> TI.
     * Bestelakoak edo ezezaguna denean eta izena badago, izenaren lehen 2 letra alfanumerikoak erabiltzen ditu.
     */
    public static String aurrizkiaLortu(String mota, String izena) {
        if (mota != null) {
            String garbia = mota.trim().toUpperCase();
            if (!"BESTELAKOAK".equals(garbia)) {
                for (ArtikuluMota m : values()) {
                    if (m.name().equals(garbia)) {
                        return m.getAurrizkia();
                    }
                }
            }
        }
        if (izena != null) {
            String alfanum = izena.trim().replaceAll("[^A-Za-z0-9]", "").toUpperCase();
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
