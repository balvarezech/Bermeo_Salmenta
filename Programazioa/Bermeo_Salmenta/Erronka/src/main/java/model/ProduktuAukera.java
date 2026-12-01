package model;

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

    public ProduktuAukera(String id, String izena, String deskribapena, double prezioa, int stock, int stockMinimoa, String mota) {
        this.id = id;
        this.izena = izena;
        this.deskribapena = deskribapena != null ? deskribapena : "";
        this.prezioa = prezioa;
        this.stock = stock;
        this.stockMinimoa = stockMinimoa;
        this.mota = mota != null ? mota : "";
    }

    public String getId() { return id; }
    public String getIzena() { return izena; }
    public String getDeskribapena() { return deskribapena; }
    public double getPrezioa() { return prezioa; }
    public int getStock() { return stock; }
    public int getStockMinimoa() { return stockMinimoa; }
    public String getMota() { return mota; }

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
        return String.format(Locale.US, "%s  |  %s  (%.2f €)  [Stock: %d]", id, izena, prezioa, stock);
    }
}
