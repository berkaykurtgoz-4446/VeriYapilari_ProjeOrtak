package models;

//Gelir, gider ve limiti tutar 
public class Kategori {
	private int id;
	private String ad;
	private String tur;
	private double limitTutar;

	public Kategori(int id, String ad, String tur, double limitTutar) {
		this.id = id;
		this.ad = ad;
		this.tur = tur;
		this.limitTutar = limitTutar;
	}

	public int getId() {
		return id;
	}

	public String getAd() {
		return ad;
	}

	public String getTur() {
		return tur;
	}

	public double getLimitTutar() {
		return limitTutar;
	}

	//
	public void limitTutarGuncelle(double yeniLimit) {
		// degerin negatif olmamasi için kullandım.
		if (yeniLimit >= 0) {
			this.limitTutar = yeniLimit;
		}
	}

	//
	@Override
	public String toString() {
		return ad + " [" + tur + "] - Limit: " + limitTutar + "TL";
	}

}
