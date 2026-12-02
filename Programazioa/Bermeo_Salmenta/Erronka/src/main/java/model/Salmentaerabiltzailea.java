package model;

/**
 * Erabiltzailea klasearen azpiklasea da, sistemako salmenta-erabiltzaile (saltzaile) bat adierazten du.
 * 
 * @author Beñat eta Jon Ander
 * @version 28/04/2026
 */
public class Salmentaerabiltzailea extends Erabiltzailea {

	/**
	 * Salmentaerabiltzailea klasearen eraikitzaile hutsa.
	 */
	public Salmentaerabiltzailea() {
		super();
		setRola("salmenta_erabiltzailea");
	}

	/**
	 * Salmentaerabiltzailea klasearen eraikitzailea parametro guztiekin.
	 * 
	 * @param id Saltzailearen identifikatzailea
	 * @param izena Saltzailearen izena
	 * @param abizena Saltzailearen abizena
	 * @param erabiltzailea Saltzailearen erabiltzaile-izena (login)
	 * @param pasahitza Saltzailearen pasahitza
	 * @param emaila Saltzailearen posta elektronikoa
	 */
	public Salmentaerabiltzailea(int id, String izena, String abizena, String erabiltzailea, String pasahitza,
			String emaila) {
		super(id, izena, abizena, erabiltzailea, pasahitza, emaila);
		setRola("salmenta_erabiltzailea");
	}

	/**
	 * Salmenta-erabiltzailearen informazioa testu formatuan itzultzen du.
	 * 
	 * @return Saltzailearen datuak dituen katea
	 */
	@Override
	public String imprimitu() {
		return "Saltzaile id= " + super.getId() + " | Saltzaile izena= " + super.getIzena() + " | Saltzaile abizena= " + super.getAbizena() + " | Saltzaile erabiltzailea= " + super.getErabiltzailea() + " | Saltzaile pasahitza= " + super.getPasahitza() + " | Saltzaile emaila= " + super.getEmaila();
	}

}
