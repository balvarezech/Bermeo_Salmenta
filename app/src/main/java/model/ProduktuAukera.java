package model;

import util.I18n;

import java.util.Locale;

/**
 * JComboBox eta aurkibideetan produktu bat modu seguruan hautatzeko bilgarria.
 * Honela, ID-ak marratxoak ("LI-001") izanda ere, datuak ez dira string zatiketaren mende egoten.
 */
public class ProduktuAukera {
    private final String id;
    private final String izena;
    private final String deskribapena;
    private final double prezioa;
    private final int stock;
    private final int stockMinimoa;
    private final String mota;
    private final int erreserbatuta;
    private final boolean baduIrudia;

    public ProduktuAukera(String id, String izena, String deskribapena, double prezioa, int stock, int stockMinimoa, String mota) {
        this(id, izena, deskribapena, prezioa, stock, stockMinimoa, mota, 0, false);
    }

    public ProduktuAukera(String id, String izena, String deskribapena, double prezioa, int stock, int stockMinimoa, String mota, int erreserbatuta) {
        this(id, izena, deskribapena, prezioa, stock, stockMinimoa, mota, erreserbatuta, false);
    }

    public ProduktuAukera(String id, String izena, String deskribapena, double prezioa, int stock, int stockMinimoa,
                          String mota, int erreserbatuta, boolean baduIrudia) {
        this.id = id;
        this.izena = izena;
        this.deskribapena = deskribapena != null ? deskribapena : "";
        this.prezioa = prezioa;
        this.stock = stock;
        this.stockMinimoa = stockMinimoa;
        this.mota = mota != null ? mota : "";
        this.erreserbatuta = Math.max(0, erreserbatuta);
        this.baduIrudia = baduIrudia;
    }

    public String getId() { return id; }
    public String getIzena() { return izena; }
    public String getDeskribapena() { return deskribapena; }
    public double getPrezioa() { return prezioa; }
    public int getStock() { return stock; }
    public int getStockMinimoa() { return stockMinimoa; }
    public String getMota() { return mota; }
    public int getErreserbatuta() { return erreserbatuta; }
    public int getStockErabilgarria() { return Math.max(0, stock - erreserbatuta); }
    public boolean isBaduIrudia() { return baduIrudia; }

    public boolean batDator(String bilaketa) {
        if (bilaketa == null || bilaketa.trim().isEmpty()) {
            return true;
        }
        String q = bilaketa.trim().toLowerCase(Locale.ROOT);
        return (id != null && id.toLowerCase(Locale.ROOT).contains(q))
                || (izena != null && izena.toLowerCase(Locale.ROOT).contains(q))
                || (deskribapena.toLowerCase(Locale.ROOT).contains(q))
                || (mota.toLowerCase(Locale.ROOT).contains(q));
    }

    @Override
    public String toString() {
        if (erreserbatuta > 0) {
            return String.format(Locale.US, "%s  |  %s  (%.2f €)  [Stock: %d | %s: %d]",
                    id, izena, prezioa, stock, I18n.t("col.reserved"), erreserbatuta);
        }
        return String.format(Locale.US, "%s  |  %s  (%.2f €)  [Stock: %d]", id, izena, prezioa, stock);
    }
}
