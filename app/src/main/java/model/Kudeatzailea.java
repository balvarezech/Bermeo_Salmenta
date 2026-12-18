package model;

/**
 * Kudeatzaile rola duen erabiltzailea (katalogo, stock eta txostenen kudeaketa, baina erabiltzaile-administraziorik gabe).
 */
public class Kudeatzailea extends Administraria {

    private static final long serialVersionUID = 1L;

    public Kudeatzailea() {
        super();
        setRola("kudeatzailea");
    }

    public Kudeatzailea(int id, String izena, String abizena, String erabiltzailea, String pasahitza, String emaila) {
        super(id, izena, abizena, erabiltzailea, pasahitza, emaila);
        setRola("kudeatzailea");
    }

    @Override
    public String imprimitu() {
        return "Kudeatzaile id= " + getId()
                + " | Kudeatzaile izena= " + getIzena()
                + " | Kudeatzaile abizena= " + getAbizena()
                + " | Kudeatzaile erabiltzailea= " + getErabiltzailea()
                + " | Kudeatzaile emaila= " + getEmaila();
    }
}
