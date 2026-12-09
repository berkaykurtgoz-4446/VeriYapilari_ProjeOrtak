package models;

import java.time.LocalDate;//giderin gerçekleştiği tarihi tutar.

public class Gider {
	private int id;
	private double tutar;
	private LocalDate tarih;
	private String kategoriAdi;
	private String aciklama;

	public Gider(int id, double tutar, LocalDate tarih, String kategoriAdi, String aciklama) {
		this.id = id;
		this.tutar = tutar;
		this.tarih = tarih;
		this.kategoriAdi = kategoriAdi;
		this.aciklama = aciklama;
	}

	public int getId() {
		return id;
	}

	public double getTutar() {
		return tutar;
	}

	public LocalDate getTarih() {
		return tarih;
	}

	public String getKategoriAdi() {
		return kategoriAdi;
	}

	public String getAciklama() {
		return aciklama;
	}

	// gider kaydını ekrana düzenli bir metin şeklinde yazdırır.
	@Override
	public String toString() {
		return "[GIDER] #" + id + " | " + tarih + " | " + kategoriAdi + " | -" + tutar + " TL | " + aciklama;
	}
}
