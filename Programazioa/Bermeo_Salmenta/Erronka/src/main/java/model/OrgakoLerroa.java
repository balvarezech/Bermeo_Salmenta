package model;

/**
 * Salmenta bateko orgako lerro bat adierazten duen klasea.
 */
public class OrgakoLerroa {
    private final String idProduktua;
    private final String izena;
    private final double prezioa;
    private int kantitatea;

    public OrgakoLerroa(String idProduktua, String izena, double prezioa, int kantitatea) {
        this.idProduktua = idProduktua;
        this.izena = izena;
        this.prezioa = prezioa;
        this.kantitatea = kantitatea;
    }

    public String getIdProduktua() {
        return idProduktua;
    }

    public String getIzena() {
        return izena;
    }

    public double getPrezioa() {
        return prezioa;
    }

    public int getKantitatea() {
        return kantitatea;
    }

    public void setKantitatea(int kantitatea) {
        this.kantitatea = kantitatea;
    }

    public double getSubtotala() {
        return prezioa * kantitatea;
    }
}
