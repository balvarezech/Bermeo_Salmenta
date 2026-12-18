package model;

import java.util.Date;

/**
 * Produktu baten stock mugimendu bat (sarrera, irteera, etab.) adierazten duen klasea.
 *
 * @author Beñat eta Jon Ander
 * @version 01/05/2026
 */
public class StockMugimendua {
    private int id;
    private String produktu_id;
    private Date data;
    private int kantitatea;
    private String mota;
    private String deskripzioa;

    public StockMugimendua() {
    }

    public StockMugimendua(int id, String produktu_id, Date data, int kantitatea, String mota, String deskripzioa) {
        this.id = id;
        this.produktu_id = produktu_id;
        this.data = data;
        this.kantitatea = kantitatea;
        this.mota = mota;
        this.deskripzioa = deskripzioa;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getProduktu_id() {
        return produktu_id;
    }

    public void setProduktu_id(String produktu_id) {
        this.produktu_id = produktu_id;
    }

    public Date getData() {
        return data;
    }

    public void setData(Date data) {
        this.data = data;
    }

    public int getKantitatea() {
        return kantitatea;
    }

    public void setKantitatea(int kantitatea) {
        this.kantitatea = kantitatea;
    }

    public String getMota() {
        return mota;
    }

    public void setMota(String mota) {
        this.mota = mota;
    }

    public String getDeskripzioa() {
        return deskripzioa;
    }

    public void setDeskripzioa(String deskripzioa) {
        this.deskripzioa = deskripzioa;
    }

    @Override
    public String toString() {
        return "Mugimendu id= " + id + " | Produktu id= " + produktu_id + " | Data= " + data
                + " | Kantitatea= " + kantitatea + " | Mota= " + mota + " | Deskripzioa= " + deskripzioa;
    }
}
