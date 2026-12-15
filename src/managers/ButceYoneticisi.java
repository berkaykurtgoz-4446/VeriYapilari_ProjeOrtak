package managers;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Locale;
import reports.BildirimKuyrugu;
import ui.Kategoriler;

public class ButceYoneticisi {

	// kategori, harcanan, limit ve dolulugu bir arada tutuyorum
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

	private final KategoriTablosu kategoriLimitleri; // kategori -> limit
	private final KategoriTablosu kategoriHarcamalari; // kategori -> harcama
	private final KategoriTablosu silinenKategoriler; // silinecekleri tabloyla isaretliyorum
	private double uyariEsigiOrani = 0.80; // ayarlar ekranindan gelen esik

	public ButceYoneticisi() {
		this.kategoriHarcamalari = new KategoriTablosu(16);
		this.kategoriLimitleri = new KategoriTablosu(16);
		this.silinenKategoriler = new KategoriTablosu(16);
	}

	// kucuk harfe cekip anahtar gibi kullaniyorum
	private String normalizeAnahtar(String kategoriAdi) {
		return kategoriAdi.trim().toLowerCase(Locale.ROOT);
	}

	// esigi disaridan aliyorum ki kodda 80 sabit kalmasin
	public void uyariEsigiAyarla(double oran) {
		if (oran > 0.0 && oran <= 1.0) {
			this.uyariEsigiOrani = oran;
		}
	}
	
	public double uyariEsigiGetir() {
	    return uyariEsigiOrani;
	}

	// 10 varsayilan kategori + eklenenler, silinenler haric
	public String[] kategorileriGetir() {
		String[] limitAnahtarlari = kategoriLimitleri.anahtarlar();
		String[] adaylar = new String[Kategoriler.GIDER.length + limitAnahtarlari.length];
		int adet = 0;

		for (int i = 0; i < Kategoriler.GIDER.length; i++) {
			String k = Kategoriler.GIDER[i];
			if (!silinenKategoriler.iceriyorMu(normalizeAnahtar(k)) && !diziIceriyorMu(adaylar, adet, k)) {
				adaylar[adet++] = k;
			}
		}

		for (int i = 0; i < limitAnahtarlari.length; i++) {
			String k = limitAnahtarlari[i];
			if (!silinenKategoriler.iceriyorMu(normalizeAnahtar(k)) && !diziIceriyorMu(adaylar, adet, k)) {
				adaylar[adet++] = k;
			}
		}

		String[] sonuc = new String[adet];
		for (int i = 0; i < adet; i++) {
			sonuc[i] = adaylar[i];
		}
		return sonuc;
	}

	// dizide ayni kategori var mi diye elle kontrol ediyorum
	private boolean diziIceriyorMu(String[] dizi, int boyut, String aranan) {
		for (int i = 0; i < boyut; i++) {
			if (dizi[i] != null && dizi[i].equalsIgnoreCase(aranan)) {
				return true;
			}
		}
		return false;
	}

	// limitler kalsin, harcanan tutarlari sifirliyorum
	public void harcamalariSifirla() {
		String[] kategoriler = kategoriHarcamalari.anahtarlar();
		for (int i = 0; i < kategoriler.length; i++) {
			kategoriHarcamalari.koy(kategoriler[i], 0.0);
		}
	}

	// islemi varsa silmiyorum, bos olanlari listeden dusuyorum
	public boolean kategoriSil(String kategoriAdi, IslemGecmisi gecmis) {
		if (kategoriAdi == null || kategoriAdi.isBlank()) {
			return false;
		}
		String anahtar = kategoriAdi.trim();
		if (gecmis != null) {
			Islem[] islemler = gecmis.diziyeCevir();
			for (int i = 0; i < islemler.length; i++) {
				Islem islem = islemler[i];
				if (islem != null && anahtar.equalsIgnoreCase(islem.kategoriGetir())) {
					return false; // kaydi olan kategori silinmez
				}
			}
		}
		kategoriLimitleri.koy(anahtar, 0.0);
		kategoriHarcamalari.koy(anahtar, 0.0);
		silinenKategoriler.koy(normalizeAnahtar(anahtar), 1.0);
		return true;
	}

	// sadece limitini asan kategorileri topluyorum
	public String[] butcesiniAsanKategoriler() {
		String[] aktifler = kategorileriGetir();
		String[] gecici = new String[aktifler.length];
		int adet = 0;

		for (int i = 0; i < aktifler.length; i++) {
			KategoriDurum durum = kategoriDurumuGetir(aktifler[i]);
			if (durum.limit > 0.0 && durum.harcanan > durum.limit) {
				gecici[adet++] = aktifler[i];
			}
		}

		String[] sonuc = new String[adet];
		for (int i = 0; i < adet; i++) {
			sonuc[i] = gecici[i];
		}
		return sonuc;
	}

	// kategoriye limit yazar, daha once silindiyse geri acar
	public void limitBelirle(String kategoriAdi, double limit) {
		if (kategoriAdi == null || kategoriAdi.isBlank() || limit < 0) {
			return;
		}
		String anahtar = kategoriAdi.trim();
		if (anahtar.length() == 0) {
			return;
		}

		silinenKategoriler.sil(normalizeAnahtar(anahtar)); // harcama eklenen kategori silinmis listesinden cikar
		kategoriLimitleri.koy(anahtar, limit);

		if (!kategoriHarcamalari.iceriyorMu(anahtar)) {
			kategoriHarcamalari.koy(anahtar, 0.0);
		}
	}

	// harcamayi ekleyip esik ve asim uyarilarini kuyruga atiyorum
	public void harcamaEkle(String kategoriAdi, double tutar, BildirimKuyrugu bildirimKuyrugu) {
		if (kategoriAdi == null || kategoriAdi.isBlank() || tutar <= 0) {
			return;
		}
		String anahtar = kategoriAdi.trim();
		if (anahtar.length() == 0) {
			return;
		}
		silinenKategoriler.sil(normalizeAnahtar(anahtar)); // limit verilen kategori silinmis listesinden cikar
		double mevcutToplam = kategoriHarcamalari.getirVeyaVarsayilan(anahtar, 0.0);
		double yeniToplam = mevcutToplam + tutar;
		kategoriHarcamalari.koy(anahtar, yeniToplam);

		if (kategoriLimitleri.iceriyorMu(anahtar)) {
			double limit = kategoriLimitleri.getirVeyaVarsayilan(anahtar, 0.0);
			if (limit > 0.0) {
				if (bildirimKuyrugu != null) {
					bildirimKuyrugu.butceLimitKontrolu(anahtar, yeniToplam, limit); // kuyruktaki esik kontrolu
				}
				if (yeniToplam > limit) {
					String mesaj = "Butce Asimi! " + anahtar + " kategorisinde harcama (" + yeniToplam + " TL), limiti ("
							+ limit + " TL) asti.";
					if (bildirimKuyrugu != null) {
						bildirimKuyrugu.enqueue(mesaj);
					} else {
						System.out.println("[UYARI] " + mesaj);
					}
				} else if (yeniToplam >= limit * uyariEsigiOrani) {
					String mesaj = String.format(Locale.forLanguageTag("tr-TR"),
							"Uyari: %s kategorisi limitin %%%.0f seviyesine ulasti.",
							anahtar, uyariEsigiOrani * 100.0);
					if (bildirimKuyrugu != null) {
						bildirimKuyrugu.enqueue(mesaj);
					}
				}
			}
		}
	}

	// geri alma olunca kategori toplamini 0'in altina dusurmeden geri cekiyorum
	public void harcamaCikar(String kategoriAdi, double tutar) {
		if (kategoriAdi == null || kategoriAdi.isBlank() || tutar <= 0) {
			return;
		}
		String anahtar = kategoriAdi.trim();
		if (anahtar.length() == 0) {
			return;
		}
		double mevcutToplam = kategoriHarcamalari.getirVeyaVarsayilan(anahtar, 0.0);
		double guncelToplam = Math.max(0.0, mevcutToplam - tutar);
		kategoriHarcamalari.koy(anahtar, guncelToplam);
	}

	// kategorinin tanimli limitini doner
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

	// harcanan, limit ve yuzdeyi hesaplayip paketliyorum
	public KategoriDurum kategoriDurumuGetir(String kategoriAdi) {
		String anahtar = kategoriAdi == null ? "" : kategoriAdi.trim();
		double harcanan = kategoriHarcamalari.getirVeyaVarsayilan(anahtar, 0.0);
		double limit = kategoriLimitleri.getirVeyaVarsayilan(anahtar, 0.0);

		double dolulukYuzdesi = limit > 0.0 ? (harcanan / limit) * 100.0 : 0.0;
		return new KategoriDurum(anahtar, harcanan, limit, dolulukYuzdesi);
	}

	// aktif kategorilerin limitlerini dosyaya yaziyorum
	public void limitleriKaydet(String dosyaYolu) throws IOException {
		File dosya = new File(dosyaYolu);
		File ustKlasor = dosya.getParentFile();
		if (ustKlasor != null && !ustKlasor.exists()) {
			ustKlasor.mkdirs();
		}
		try (BufferedWriter yazici = new BufferedWriter(new FileWriter(dosya, false))) {
			String[] kategoriler = kategorileriGetir();
			for (int i = 0; i < kategoriler.length; i++) {
				String kategori = kategoriler[i];
				double limit = kategoriLimitleri.getirVeyaVarsayilan(kategori, 0.0);
				yazici.write(kategori + ";" + limit);
				yazici.newLine();
			}
		}
	}

	// dosyadaki satirlar varsa limitleri geri yukluyorum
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

	// konsol tarafi icin ozet basiyor
	public void durumYazdir() {
		System.out.println("\n--- KATEGORI BUTCE DURUMU ---");
		if (kategoriLimitleri.bosMu() && kategoriHarcamalari.bosMu()) {
			System.out.println("Henuz kategori ve butce kaydi bulunmuyor.");
			return;
		}
		String[] kategoriler = kategorileriGetir();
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