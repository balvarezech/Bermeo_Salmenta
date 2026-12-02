package model;

/**
 * Itxaronean gordetako (bukatu gabeko) salmenta baten laburpena.
 */
public class SalmentaItxaronean {

    private final int idSalmenta;
    private final int idSaltzailea;
    private final String saltzaileIzena;
    private final String data;
    private final double totala;
    private final int lerroKopurua;
    private final int unitateGuztira;

    public SalmentaItxaronean(int idSalmenta, int idSaltzailea, String saltzaileIzena,
                              String data, double totala, int lerroKopurua, int unitateGuztira) {
        this.idSalmenta = idSalmenta;
        this.idSaltzailea = idSaltzailea;
        this.saltzaileIzena = saltzaileIzena != null ? saltzaileIzena : "";
        this.data = data != null ? data : "";
        this.totala = totala;
        this.lerroKopurua = lerroKopurua;
        this.unitateGuztira = unitateGuztira;
    }

    public int getIdSalmenta() {
        return idSalmenta;
    }

    public int getIdSaltzailea() {
        return idSaltzailea;
    }

    public String getSaltzaileIzena() {
        return saltzaileIzena;
    }

    public String getData() {
        return data;
    }

    public double getTotala() {
        return totala;
    }

    public int getLerroKopurua() {
        return lerroKopurua;
    }

    public int getUnitateGuztira() {
        return unitateGuztira;
    }
}
