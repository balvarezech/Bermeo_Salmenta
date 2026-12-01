package model;

import java.util.ArrayList;
import java.util.Date;

/**
 * Salmenta baten informazioa eta xehetasunak gordetzen dituen klasea.
 * 
 * @author Beñat eta Jon Ander
 * @version 28/04/2026
 */
public class Salmenta {
	private int id;
	private int saltzaile_id;
	private Date data;
	private double totala;
	private boolean bukatuta;
	private ArrayList<Produktua> produktuList;
	private ArrayList<Integer> kantitateList;
	private ArrayList<Double> prezioList;

	/**
	 * Salmenta klasearen eraikitzaile hutsa. 
	 * Berez, zerrendak hasieratzen ditu salmenta sortzean.
	 */
	public Salmenta() {
		produktuList = new ArrayList<>();
		kantitateList = new ArrayList<>();
		prezioList = new ArrayList<>();
	}

	/**
	 * Salmenta klasearen eraikitzailea parametroekin.
	 * 
	 * @param id Salmentaren identifikatzailea
	 * @param saltzaile_id Salmenta egin duen saltzailearen identifikatzailea
	 * @param data Salmentaren data
	 * @param totala Salmentaren prezio totala
	 * @param bukatuta Salmenta amaituta dagoen ala ez adierazten du
	 */
	public Salmenta(int id, int saltzaile_id, Date data, double totala, boolean bukatuta) {
		this.id = id;
		this.saltzaile_id = saltzaile_id;
		this.data = data;
		this.totala = totala;
		this.bukatuta = bukatuta;
		this.produktuList = new ArrayList<>();
		this.kantitateList = new ArrayList<>();
		this.prezioList = new ArrayList<>();
	}

	/**
	 * Salmentaren identifikatzailea lortzen du.
	 * 
	 * @return Salmentaren id-a
	 */
	public int getId() {
		return id;
	}

	/**
	 * Salmentaren identifikatzailea ezartzen du.
	 * 
	 * @param id Salmentaren id berria
	 */
	public void setId(int id) {
		this.id = id;
	}

	/**
	 * Saltzailearen identifikatzailea lortzen du.
	 * 
	 * @return Saltzailearen id-a
	 */
	public int getSaltzaile_id() {
		return saltzaile_id;
	}

	/**
	 * Saltzailearen identifikatzailea ezartzen du.
	 * 
	 * @param saltzaile_id Saltzailearen id berria
	 */
	public void setSaltzaile_id(int saltzaile_id) {
		this.saltzaile_id = saltzaile_id;
	}

	/**
	 * Salmentaren data lortzen du.
	 * 
	 * @return Salmentaren data
	 */
	public Date getData() {
		return data;
	}

	/**
	 * Salmentaren data ezartzen du.
	 * 
	 * @param data Salmentaren data berria
	 */
	public void setData(Date data) {
		this.data = data;
	}

	/**
	 * Salmentaren prezio totala lortzen du.
	 * 
	 * @return Salmentaren totala
	 */
	public double getTotala() {
		return totala;
	}

	/**
	 * Salmentaren prezio totala ezartzen du.
	 * 
	 * @param totala Salmentaren total berria
	 */
	public void setTotala(double totala) {
		this.totala = totala;
	}

	/**
	 * Salmenta amaituta dagoen ala ez lortzen du.
	 * 
	 * @return Egia, salmenta amaituta badago; bestela gezurra
	 */
	public boolean isBukatuta() {
		return bukatuta;
	}

	/**
	 * Salmenta amaituta dagoen ala ez ezartzen du.
	 * 
	 * @param bukatuta Salmentaren egoera berria
	 */
	public void setBukatuta(boolean bukatuta) {
		this.bukatuta = bukatuta;
	}

	/**
	 * Salmentaren informazioa testu formatuan itzultzen du.
	 * 
	 * @return Salmentaren datuak biltzen dituen katea
	 */
	@Override
	public String toString() {
		return "Salmenta id= " + id + " | Saltzaile id= " + saltzaile_id + " | Data= " + data + " | Totala= " + totala
				+ " | Bukatuta= " + bukatuta;
	}

	/**
	 * Artikulu bat (produktua) gehitzen du salmentara, bere kantitate eta prezioarekin.
	 * 
	 * @param p Produktuaren objektua
	 * @param kantitatea Produktuaren kantitatea
	 * @param prezioaUnitateko Produktuaren unitateko prezioa
	 */
	public void artikuluaGehitu(Produktua p, int kantitatea, double prezioaUnitateko) {
		this.produktuList.add(p);
		this.kantitateList.add(kantitatea);
		this.prezioList.add(prezioaUnitateko);
	}
	
	/**
	 * Salmentaren prezio totala kalkulatzen du, produktu bakoitzaren kantitatea bere prezioarekin biderkatuz eta dena batuz.
	 * 
	 * @return Kalkulatutako prezio totala
	 */
	public double totalaKalkulatu() {
		double totala=0.0;
		for(int i=0;i<kantitateList.size();i++) {
			totala = totala + (kantitateList.get(i) * prezioList.get(i));
		}
		return totala;
	}
}
