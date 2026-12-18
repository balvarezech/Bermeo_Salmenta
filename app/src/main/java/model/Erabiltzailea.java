package model;

/**
 * Sistemako erabiltzaile bat adierazten duen klase abstraktua.
 * 
 * @author Beñat eta Jon Ander
 * @version 28/04/2026
 */
public abstract class Erabiltzailea implements java.io.Serializable {
	private static final long serialVersionUID = 1L;
	private int id;
	private String izena;
	private String abizena;
	private String erabiltzailea;
	private String pasahitza;
	private String emaila;
	private String rola;
	
	/**
	 * Erabiltzailearen eraikitzaile hutsa.
	 */
	public Erabiltzailea() {
	}
	
	/**
	 * Erabiltzailearen klase eraikitzailea parametroekin.
	 * 
	 * @param id Erabiltzailearen identifikatzailea
	 * @param izena Erabiltzailearen izena
	 * @param abizena Erabiltzailearen abizena
	 * @param erabiltzailea Erabiltzaile-izena (login)
	 * @param pasahitza Erabiltzailearen pasahitza
	 * @param emaila Erabiltzailearen posta elektronikoa
	 */
	public Erabiltzailea(int id, String izena, String abizena, String erabiltzailea, String pasahitza, String emaila) {
		this.id=id;
		this.izena=izena;
		this.abizena=abizena;
		this.erabiltzailea=erabiltzailea;
		this.pasahitza=pasahitza;
		this.emaila=emaila;
	}
	/**
	 * Erabiltzailearen ID-a lortzen du.
	 * @return id Erabiltzailearen ID-a.
	 */
	public int getId() {
		return id;
	}
	/**
	 * Erabiltzailearen ID-ari balio bat esleitzen dio.
	 * @param id Erabiltzilearen ID-a.
	 */
	public void setId(int id) {
		this.id = id;
	}
	/**
	 * Erabiltzailearen izena lortzen du.
	 * @return izena Erabiltzailearen izena.
	 */
	public String getIzena() {
		return izena;
	}
	/**
	 * Erabiltzailearen izenari balio bat esleitzen dio.
	 * @param izena Erabiltzailearen izena.
	 */
	public void setIzena(String izena) {
		this.izena = izena;
	}
	/**
	 * Erabiltzailearen abizena lortzen du.
	 * @return abizena Erabiltzailearen abizena.
	 */
	public String getAbizena() {
		return abizena;
	}
	/**
	 * Erabiltzailearen abizenari balio bat esleitzen dio.
	 * @param abizena Erabiltzailearen abizena.
	 */
	public void setAbizena(String abizena) {
		this.abizena = abizena;
	}
	/**
	 * Erabiltzailearen erabiltzailea lortzen du.
	 * @return erabiltzailea Erabiltzailearen erabiltzailea.
	 */
	public String getErabiltzailea() {
		return erabiltzailea;
	}
	/**
	 * Erabiltzailearen erabiltzaileari balio bat esleitzen dio.
	 * @param erabiltzailea Erabiltzailearen erabiltzailea.
	 */
	public void setErabiltzailea(String erabiltzailea) {
		this.erabiltzailea = erabiltzailea;
	}
	/**
	 * Erabiltzailearen pasahitza lortzen du.
	 * @return pasahitza Erabiltzailearen pasahitza.
	 */
	public String getPasahitza() {
		return pasahitza;
	}
	/**
	 * Erabiltzailearen pasahitzari balio bat esleitzen dio.
	 * @param pasahitza Erabiltzailearen pasahitza.
	 */
	public void setPasahitza(String pasahitza) {
		this.pasahitza = pasahitza;
	}
	/**
	 * Erabiltzailearen emaila lortzen du.
	 * @return emaila Erabiltzailearen emaila.
	 */
	public String getEmaila() {
		return emaila;
	}
	/**
	 * Erabiltzailearen emailari balio bat esleitzen dio.
	 * @param emaila Erabiltzailearen emaila.
	 */
	public void setEmaila(String emaila) {
		this.emaila = emaila;
	}

	/**
	 * Erabiltzailearen rola itzultzen du ('administraria', 'kudeatzailea' edo 'salmenta_erabiltzailea').
	 */
	public String getRola() {
		if (rola != null && !rola.trim().isEmpty()) {
			return rola;
		}
		if (this instanceof Kudeatzailea) {
			return "kudeatzailea";
		}
		if (this instanceof Administraria) {
			return "administraria";
		}
		return "salmenta_erabiltzailea";
	}

	/**
	 * Erabiltzailearen rola ezartzen du.
	 */
	public void setRola(String rola) {
		this.rola = rola;
	}

	public boolean isAdministraria() {
		return "administraria".equalsIgnoreCase(getRola());
	}

	public boolean isKudeatzailea() {
		return "kudeatzailea".equalsIgnoreCase(getRola());
	}

	public boolean isSaltzailea() {
		return "salmenta_erabiltzailea".equalsIgnoreCase(getRola());
	}

	/**
	 * Erabiltzalearen xehetasunen deskripzioa lortzen du.
	 */
	
	public abstract String imprimitu();
	
}
