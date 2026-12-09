package models;

//Kullanıcın bilgilerini ve aylik butce limitini tutar 
public class Kullanici {
	private int id;
	private String adSoyad;
	private double aylikButceLimiti;

	public Kullanici(int id, String adSoyad, double aylikButceLimiti) {
		this.id = id;
		this.adSoyad = adSoyad;
		this.aylikButceLimiti = aylikButceLimiti;
	}

	public int getId() {
		return id;
	}

	public String getAdSoyad() {
		return adSoyad;
	}

	public double getAylikButceLimiti() {
		return aylikButceLimiti;
	}

	// yeni aylik butce limitini belirler.
	public void aylikButceLimitiniBerlirle(double yeniLimit) {
		// limitin negatif olmasını engeller.
		if (yeniLimit >= 0) {
			this.aylikButceLimiti = yeniLimit;
		}
	}

	//kullanıcı bilgilerini ekranda metin olarak dondurur.
	@Override
	public String toString() {
		return "#" + id + " " + adSoyad + " (Limit: " + aylikButceLimiti + " TL)";
	}

}
