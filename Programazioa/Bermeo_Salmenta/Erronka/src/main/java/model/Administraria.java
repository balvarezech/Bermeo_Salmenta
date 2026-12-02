package model;

/**
 * Erabiltzailea klasearen azpiklasea da, sistemaren administratzaile bat adierazten du.
 * 
 * @author Beñat eta Jon Ander
 * @version 28/04/2026
 */
public class Administraria extends Erabiltzailea {

	/**
	 * Administraria klasearen eraikitzaile hutsa.
	 */
	public Administraria() {
		super();
		setRola("administraria");
	}
	
	/**
	 * Administraria klasearen eraikitzailea parametro guztiekin.
	 * 
	 * @param id administrariaren ID-a
	 * @param izena administariaren izena
	 * @param abizena administrariaren abizena
	 * @param erabiltzailea administrariaren erabiltzailea
	 * @param pasahitza administrariaren pasahitza
	 * @param emaila administrariaren emaila
	 * Administrariaren eraikitzailea atributu guztiekin.
	 */
	public Administraria(int id, String izena, String abizena, String erabiltzailea, String pasahitza, String emaila) {
		super(id, izena, abizena, erabiltzailea, pasahitza, emaila);
		setRola("administraria");
	}
	
	/**
	 * Administrariaren informazioa testu formatuan itzultzen du.
	 * 
	 * @return Administrariaren datu guztiak biltzen dituen katea
	 */
	@Override
	public String imprimitu() {
		return "Administrari id= " + super.getId() + " | Administrari izena= " + super.getIzena() + " | Administrari abizena= " + super.getAbizena() + " | Administrari erabiltzailea= " + super.getErabiltzailea() + " | Administrari pasahitza= " + super.getPasahitza() + " | Administrari emaila= " + super.getEmaila();
	}

}
