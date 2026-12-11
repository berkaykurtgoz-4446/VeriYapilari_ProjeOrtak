package managers;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import reports.BildirimKuyrugu;

public class ButceYoneticisi {

	// Tek bir kategorinin harcanan tutarini belirlenen limitini ve
	// yuzdelik doluluk oranini bir arada tutan kayit(DTO) sinifi.

	public static class KategoriDurum {
		public final String kategori;
		public final double harcanan;
		public final double limit;
		public final double dolulukYuzdesi;

		public KategoriDurum(String kategori, double harcanan, double limit, double dolulukYuzdesi) {
			this.kategori = kategori;
			this.harcanan = harcanan;
			this.limit = limit;
			this.dolulukYuzdesi = dolulukYuzdesi;
		}
	}

	private final KategoriTablosu kategoriLimitleri; // Kategori -> Limit (TL)
	private final KategoriTablosu kategoriHarcamalari; // Kategori -> Toplam Harcama (TL)

	public ButceYoneticisi() {
		this.kategoriHarcamalari = new KategoriTablosu(16);
		this.kategoriLimitleri = new KategoriTablosu(16);
	}

	// Kategori icin butce limitini tanimlar ve
	public void limitBelirle(String kategoriAdi, double limit) {
		if (kategoriAdi == null || kategoriAdi.isBlank() || limit < 0) {
			return;
		}
		String anahtar = kategoriAdi.trim();
		if (anahtar.length() == 0) {
			return;
		}

		kategoriLimitleri.koy(anahtar, limit);

		if (!kategoriHarcamalari.iceriyorMu(anahtar)) {
			kategoriHarcamalari.koy(anahtar, 0.0);
		}
	}

	// harcama eklendiginde kategori toplamini arttirir ve limit asimini kuyruga
	// yazar
	public void harcamaEkle(String kategoriAdi, double tutar, BildirimKuyrugu bildirimKuyrugu) {
		if (kategoriAdi == null || kategoriAdi.isBlank() || tutar <= 0) {
			return;
		}
		String anahtar = kategoriAdi.trim();
		if (anahtar.length() == 0) {
			return;
		}
		double mevcutToplam = kategoriHarcamalari.getirVeyaVarsayilan(anahtar, 0.0);
		double yeniToplam = mevcutToplam + tutar;
		kategoriHarcamalari.koy(anahtar, yeniToplam);

		if (kategoriLimitleri.iceriyorMu(anahtar)) {
			double limit = kategoriLimitleri.getirVeyaVarsayilan(anahtar, 0.0);
			if (limit > 0.0 && yeniToplam > limit) {
				String mesaj = "Butce Asimi! " + anahtar + " kategorisinde harcama (" + yeniToplam + " TL), limiti ("
						+ limit + " TL) asti.";
				if (bildirimKuyrugu != null) {
					bildirimKuyrugu.enqueue(mesaj);
				} else {
					System.out.println("[UYARI] " + mesaj);
				}
			}
		}
	}

	// Islem geri alindiginda kategori harcama toplamini dusurur.
	public void harcamaCikar(String kategoriAdi, double tutar) {
		if (kategoriAdi == null || kategoriAdi.isBlank() || tutar <= 0) {
			return;
		}
		String anahtar = kategoriAdi.trim();
		if (anahtar.length() == 0) {
			return;
		}
		double mevcutToplam = kategoriHarcamalari.getirVeyaVarsayilan(anahtar, 0.0);
		double guncelToplam = mevcutToplam - tutar;
		if (guncelToplam < 0.0) {
			guncelToplam = 0.0;
		}
		kategoriHarcamalari.koy(anahtar, guncelToplam);
	}

	public double limitGetir(String kategoriAdi) {
		if (kategoriAdi == null) {
			return 0.0;
		}
		String anahtar = kategoriAdi.trim();
		if (anahtar.length() == 0) {
			return 0.0;
		}
		return kategoriLimitleri.getirVeyaVarsayilan(anahtar, 0.0);
	}

	// kategorinin harcanan tutar,limit ve doluluk oranini hesaplar.
	public KategoriDurum kategoriDurumuGetir(String kategoriAdi) {
		String anahtar = kategoriAdi == null ? "" : kategoriAdi.trim();
		double harcanan = kategoriHarcamalari.getirVeyaVarsayilan(anahtar, 0.0);
		double limit = kategoriLimitleri.getirVeyaVarsayilan(anahtar, 0.0);

		double dolulukYuzdesi;
		if (limit > 0.0) {
			dolulukYuzdesi = (harcanan / limit) * 100.0;
		} else {
			dolulukYuzdesi = 0.0;
		}
		return new KategoriDurum(anahtar, harcanan, limit, dolulukYuzdesi);
	}

	// Tanimli butce limitlerini metin dosyasina yazar.

	public void limitleriKaydet(String dosyaYolu) throws IOException {
		File dosya = new File(dosyaYolu);
		try (BufferedWriter yazici = new BufferedWriter(new FileWriter(dosya, false))) {
			String[] kategoriler = kategoriLimitleri.anahtarlar();
			for (int i = 0; i < kategoriler.length; i++) {
				String kategori = kategoriler[i];
				double limit = kategoriLimitleri.getirVeyaVarsayilan(kategori, 0.0);
				yazici.write(kategori + ";" + limit);
				yazici.newLine();
			}
		}
	}

	// Dosyadaki satirlarini ayristirip tabloya geri yukler.
	public void limitleriYukle(String dosyaYolu) throws IOException {
		File dosya = new File(dosyaYolu);
		if (!dosya.exists()) {
			return;
		}
		try (BufferedReader okuyucu = new BufferedReader(new FileReader(dosya))) {
			String satir;
			while ((satir = okuyucu.readLine()) != null) {
				String kirpilmis = satir.trim();
				if (kirpilmis.length() == 0) {
					continue;
				}
				int ayracIndeksi = kirpilmis.indexOf(';');
				if (ayracIndeksi <= 0) {
					continue;
				}
				String kategori = kirpilmis.substring(0, ayracIndeksi).trim();
				String limitMetni = kirpilmis.substring(ayracIndeksi + 1).trim();
				double limit = Double.parseDouble(limitMetni);
				limitBelirle(kategori, limit);
			}
		}
	}

	// tum kategorilerin butce ozetini yazdirir.
	public void durumYazdir() {
		System.out.println("\n--- KATEGORI BUTCE DURUMU ---");
		if (kategoriLimitleri.bosMu() && kategoriHarcamalari.bosMu()) {
			System.out.println("Henuz kategori ve butce kaydi bulunmuyor.");
			return;
		}
		String[] kategoriler = kategoriHarcamalari.anahtarlar();
		for (int i = 0; i < kategoriler.length; i++) {
			KategoriDurum durum = kategoriDurumuGetir(kategoriler[i]);
			if (durum.limit > 0.0) {
				System.out.printf("Kategori: %s | Harcanan: %.2f TL | Limit: %.2f TL | Doluluk: %.1f%%%n",
						durum.kategori, durum.harcanan, durum.limit, durum.dolulukYuzdesi);
			} else {
				System.out.printf("Kategori: %s | Harcanan: %.2f TL | Limit: Belirlenmedi%n", durum.kategori,
						durum.harcanan);
			}
		}
	}
}
