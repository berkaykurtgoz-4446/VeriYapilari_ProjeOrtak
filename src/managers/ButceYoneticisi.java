package managers;

import java.util.HashMap;
import java.util.Map;
import reports.BildirimKuyrugu;

public class ButceYoneticisi {
	// String : Kategori adi , Double : Butce Limiti
	//her kategori adina gelen butce limitini tutar.
	private final Map<String, Double> kategoriLimitleri;

	// String : Kategori adi , Double : Kategoriye yapilan harcama
	//her kategori adina o ana kadar yapilan toplam harcamayi tutar 
	private final Map<String, Double> kategoriHarcamalari;

	public ButceYoneticisi() {
		this.kategoriHarcamalari = new HashMap<>();
		this.kategoriLimitleri = new HashMap<>();
	}

	// Kategori icin butce limitini tanimlar ve
	public void limitBelirle(String kategoriAdi, double limit) {
		if (kategoriAdi == null || kategoriAdi.isBlank() || limit < 0) {
			return;
		}
		String anahtar = kategoriAdi.trim();
		kategoriLimitleri.put(anahtar, limit);
		kategoriHarcamalari.putIfAbsent(anahtar, 0.0);
	}

	// harcama eklendiginde kategori toplamini arttirir ve limit asimini kuyruga
	// yazar
	public void harcamaEkle(String kategoriAdi, double tutar, BildirimKuyrugu bildirimKuyrugu) {
		if (kategoriAdi == null || kategoriAdi.isBlank() || tutar <= 0) {
			return;
		}

		String anahtar = kategoriAdi.trim();
		double mevcutToplam = kategoriHarcamalari.getOrDefault(anahtar, 0.0);
		double yeniToplam = mevcutToplam + tutar;
		kategoriHarcamalari.put(anahtar, yeniToplam);

		Double limit = kategoriLimitleri.get(anahtar);
		if (limit != null && limit > 0 && yeniToplam > limit) {
			String mesaj = "Butce Asimi! " + anahtar + "" + " kategorisinde harcama (" + yeniToplam + " TL),"
					+ " limiti (" + limit + " TL) asti.";
			if (bildirimKuyrugu != null) {
				bildirimKuyrugu.enqueue(mesaj);
			} else {
				System.out.println("[UYARI] " + mesaj);
			}
		}
	}

	// Islem geri alindiginda kategori harcama toplamini dusurur.
	public void harcamaCikar(String kategoriAdi, double tutar) {
		if (kategoriAdi == null || kategoriAdi.isBlank() || tutar <= 0) {
			return;
		}

		String anahtar = kategoriAdi.trim();
		double mevcutToplam = kategoriHarcamalari.getOrDefault(anahtar, 0.0);
		double guncelToplam = Math.max(0.0, mevcutToplam - tutar);
		kategoriHarcamalari.put(anahtar, guncelToplam);
	}

	public double limitGetir(String kategoriAdi) {
		if (kategoriAdi == null) {
			return 0.0;
		}
		return kategoriLimitleri.getOrDefault(kategoriAdi.trim(), 0.0);
	}

	public void durumYazdir() {
		System.out.println("\n--- KATEGORI BUTCE DURUMU ---");
		if (kategoriLimitleri.isEmpty() && kategoriHarcamalari.isEmpty()) {
			System.out.println("Henuz kategori ve butce kaydi bulunmuyor.");
			return;
		}
		for (String kategori : kategoriHarcamalari.keySet()) {
			double harcanan = kategoriHarcamalari.getOrDefault(kategori, 0.0);
			double limit = kategoriLimitleri.getOrDefault(kategori, 0.0);
			if (limit > 0) {
				System.out.println("Kategori: " + kategori + " | Harcanan: " + harcanan + " TL | Limit" + limit + " TL");
			} else {
				System.out.println("Kategori: " + kategori + " | Harcanan: " + harcanan + " TL | Limit: Belirlenmedi");
			}
		}
	}
}
