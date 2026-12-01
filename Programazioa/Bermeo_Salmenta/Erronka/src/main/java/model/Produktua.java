package model;

import java.util.ArrayList;

/**
 * Produktu bat adierazten duen klasea, bere ezaugarri eta stock mugimenduekin.
 *
 * @author Beñat eta Jon Ander
 * @version 01/05/2026
 */
public class Produktua {
    private String id;
    private String izena;
    private double prezioa;
    private int stock;
    private int stockMinimoa;
    private String deskripzioa;
    private ArtikuluMota mota;
    private ArrayList<StockMugimendua> mugimenduList;

    /**
     * Produktuaren eraikitzaile hutsa.
     */
    public Produktua() {
    }

    /**
     * Produktuaren eraikitzailea parametro guztiekin.
     *
     * @param id            Produktuaren identifikatzaile alfanumerikoa (adib. LI-001)
     * @param izena         Produktuaren izena
     * @param prezioa       Produktuaren prezioa
     * @param stock         Produktuaren unean uneko stock kantitatea
     * @param stockMinimoa  Produktuak izan dezakeen gutxieneko stocka
     * @param deskripzioa   Produktuaren deskribapena
     * @param mota          Produktuaren mota (ArtikuluMota)
     * @param mugimenduList Produktuaren stock mugimenduen zerrenda
     */
    public Produktua(String id, String izena, double prezioa, int stock, int stockMinimoa, String deskripzioa,
                     ArtikuluMota mota, ArrayList<StockMugimendua> mugimenduList) {
        this.id = id;
        this.izena = izena;
        this.prezioa = prezioa;
        this.stock = stock;
        this.stockMinimoa = stockMinimoa;
        this.deskripzioa = deskripzioa;
        this.mota = mota;
        this.mugimenduList = mugimenduList;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getIzena() {
        return izena;
    }

    public void setIzena(String izena) {
        this.izena = izena;
    }

    public double getPrezioa() {
        return prezioa;
    }

    public void setPrezioa(double prezioa) {
        this.prezioa = prezioa;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public int getStockMinimoa() {
        return stockMinimoa;
    }

    public void setStockMinimoa(int stockMinimoa) {
        this.stockMinimoa = stockMinimoa;
    }

    public String getDeskripzioa() {
        return deskripzioa;
    }

    public void setDeskripzioa(String deskripzioa) {
        this.deskripzioa = deskripzioa;
    }

    public ArtikuluMota getMota() {
        return mota;
    }

    public void setMota(ArtikuluMota mota) {
        this.mota = mota;
    }

    public ArrayList<StockMugimendua> getMugimenduList() {
        return mugimenduList;
    }

    public void setMugimenduList(ArrayList<StockMugimendua> mugimenduList) {
        this.mugimenduList = mugimenduList;
    }

    @Override
    public String toString() {
        StringBuilder lerroa = new StringBuilder();
        lerroa.append("Id produktua= ").append(id)
              .append(" | Produktu izena= ").append(izena)
              .append(" | Prezioa= ").append(prezioa)
              .append(" | Stock-a= ").append(stock)
              .append(" | Stock Minimoa= ").append(stockMinimoa)
              .append(" | Deskripzioa= ").append(deskripzioa)
              .append(" | Mota= ").append(mota)
              .append(" | Mugimenduak= ");
        if (mugimenduList != null) {
            for (StockMugimendua sm : mugimenduList) {
                lerroa.append("\n").append(sm.toString());
            }
        }
        return lerroa.toString();
    }
}
