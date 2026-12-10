package models;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import managers.Islem;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

// kapasite dolunca boyutu 2 katina cikarir
public class OzelDinamikDizi {
	private Islem[] dizi;
	private int elemanSayisi;

	public static class KategoriOzet {
		public final String kategori;
		public final double toplam;
		public final double yuzde;

		public KategoriOzet(String kategori, double toplam, double yuzde) {
			this.kategori = kategori;
			this.toplam = toplam;
			this.yuzde = yuzde;
		}
	}

	// bu ay ve gecen ayin kategori karsilastirmasini yapar.
	public static class KategoriKarsilastirma {
		public final String kategori;
		public final double buAyToplam;
		public final double gecenAyToplam;
		public final double fark;
		public final Double degisimYuzdesi;

		public KategoriKarsilastirma(String kategori, double buAyToplam, double gecenAyToplam, double fark,
				Double degisimYuzdesi) {
			this.kategori = kategori;
			this.buAyToplam = buAyToplam;
			this.gecenAyToplam = gecenAyToplam;
			this.fark = fark;
			this.degisimYuzdesi = degisimYuzdesi;
		}
	}

	public OzelDinamikDizi() {
		this(4); // Baslangic kapasitesi 4
	}

	public OzelDinamikDizi(int baslangicKapasitesi) {
		if (baslangicKapasitesi < 1) {
			baslangicKapasitesi = 4;
		}
		this.dizi = new Islem[baslangicKapasitesi];
		this.elemanSayisi = 0;
	}

	// Dizi tam dolu ise kapasiteyi 2 katına öıkaran method
	public void kapasiteyiArtir() {
		int yeniKapasite = dizi.length * 2;
		Islem[] yeniDizi = new Islem[yeniKapasite]; // Islem sınıfından yeniDizi adında dizi olustu
		for (int i = 0; i < elemanSayisi; i++) {
			yeniDizi[i] = dizi[i]; // Dizi içindeki elemanları
		} // 2 katı kapasitesi olan yeni diziye ekledim
		dizi = yeniDizi;
	}

	// Dizinin sonuna yeni Islem ekler yer yoksa önce 2 katına çıkarır
	public void ekle(Islem islem) {
		// islem bos
		if (islem == null) {
			return;
		}
		if (elemanSayisi == dizi.length) { // kısaca dizi dolu ise
			kapasiteyiArtir();
		}
		dizi[elemanSayisi] = islem;
		elemanSayisi++;
	}

	// verilen indeksteki elemanı getirir
	public Islem getir(int index) {
		if (index < 0 || index >= elemanSayisi) { // eleman null ise
			return null;
		}
		return dizi[index]; // gecerli ise elamni dondur
	}

	// verilen indexteki elemanı siler sağındakileri sola kaydirir
	public boolean indekstenSil(int index) {
		if (index < 0 || index >= elemanSayisi) { // eleman null ise
			return false;
		}

		// Silinen yerden itibaren sagdaki verileri sola kaydiriyorum
		for (int i = index; i < elemanSayisi - 1; i++) {
			dizi[i] = dizi[i + 1];
		}

		// son elemanı null yapıp eleman sayisini bir azaltiyorum
		dizi[elemanSayisi - 1] = null;
		elemanSayisi--;
		return true;
	}

	// Id'ye gore islemi bulur ve siler
	public boolean IDileSil(int id) {
		for (int i = 0; i < elemanSayisi; i++) {
			// dizide bulunuyorsa siler
			if (dizi[i] != null && dizi[i].idGetir() == id) {
				return indekstenSil(i);
			}
		}
		// bulunmuyorsa false doner
		return false;
	}

	// secilen yıl ve aya ait islemleri toplar dondurur.
	public OzelDinamikDizi aylikIslemleriGetir(int yil, int ay) {
		OzelDinamikDizi sonuc = new OzelDinamikDizi();
		for (int i = 0; i < elemanSayisi; i++) {
			Islem islem = dizi[i];
			if (islem == null || islem.tarihGetir() == null) {
				continue;
			}
			LocalDate tarih = islem.tarihGetir();
			if (tarih.getYear() == yil && tarih.getMonthValue() == ay) {
				sonuc.ekle(islem);
			}
		}
		return sonuc;
	}

	// secilen ay icin kategori turunde toplam harcama ve yuzdeyi hesaplar.
	public KategoriOzet[] kategoriOzetleriGetir(int yil, int ay, boolean sadeceGider) {
		OzelDinamikDizi aylik = aylikIslemleriGetir(yil, ay);
		String[] kategoriler = new String[aylik.boyut()];
		double[] toplamlar = new double[aylik.boyut()];
		int kategoriSayisi = 0;
		double genelToplam = 0.0;

		for (int i = 0; i < aylik.boyut(); i++) {
			Islem islem = aylik.getir(i);
			if (islem == null) {
				continue;
			}
			if (sadeceGider && !"GIDER".equalsIgnoreCase(turNormalize(islem.turGetir()))) {
				continue;
			}
			String kategori = kategoriAdiAl(islem);
			double tutar = islem.tutarGetir();
			int idx = kategoriIndexBul(kategoriler, kategoriSayisi, kategori);
			if (idx == -1) {
				kategoriler[kategoriSayisi] = kategori;
				toplamlar[kategoriSayisi] = tutar;
				kategoriSayisi++;
			} else {
				toplamlar[idx] += tutar;
			}
			genelToplam += tutar;
		}

		KategoriOzet[] ozetler = new KategoriOzet[kategoriSayisi];
		for (int i = 0; i < kategoriSayisi; i++) {
			double yuzde = genelToplam > 0.0 ? (toplamlar[i] / genelToplam) * 100.0 : 0.0;
			ozetler[i] = new KategoriOzet(kategoriler[i], toplamlar[i], yuzde);
		}
		return ozetler;
	}

	// secilen ay ile bir onceki ayın gider kategorilerini karsılastirir.
	public KategoriKarsilastirma[] aylikKategoriKarsilastir(int yil, int ay) {
		LocalDate buAyTarih = LocalDate.of(yil, ay, 1);
		LocalDate oncekiAyTarih = buAyTarih.minusMonths(1);

		KategoriOzet[] buAyOzet = kategoriOzetleriGetir(buAyTarih.getYear(), buAyTarih.getMonthValue(), true);
		KategoriOzet[] oncekiAyOzet = kategoriOzetleriGetir(oncekiAyTarih.getYear(), oncekiAyTarih.getMonthValue(),
				true);

		int maxBoyut = buAyOzet.length + oncekiAyOzet.length;
		String[] kategoriler = new String[maxBoyut];
		double[] buAyTutar = new double[maxBoyut];
		double[] gecenAyTutar = new double[maxBoyut];
		int sayi = 0;

		for (KategoriOzet ozet : buAyOzet) {
			int idx = kategoriIndexBul(kategoriler, sayi, ozet.kategori);
			if (idx == -1) {
				kategoriler[sayi] = ozet.kategori;
				buAyTutar[sayi] = ozet.toplam;
				sayi++;
			} else {
				buAyTutar[idx] += ozet.toplam;
			}
		}

		for (KategoriOzet ozet : oncekiAyOzet) {
			int idx = kategoriIndexBul(kategoriler, sayi, ozet.kategori);
			if (idx == -1) {
				kategoriler[sayi] = ozet.kategori;
				gecenAyTutar[sayi] = ozet.toplam;
				sayi++;
			} else {
				gecenAyTutar[idx] += ozet.toplam;
			}
		}

		KategoriKarsilastirma[] sonuc = new KategoriKarsilastirma[sayi];
		for (int i = 0; i < sayi; i++) {
			double fark = buAyTutar[i] - gecenAyTutar[i];
			Double degisim = gecenAyTutar[i] > 0.0 ? (fark / gecenAyTutar[i]) * 100.0 : null;
			sonuc[i] = new KategoriKarsilastirma(kategoriler[i], buAyTutar[i], gecenAyTutar[i], fark, degisim);
		}
		return sonuc;
	}

	// dizideki kategori adının indeksini dondurur
	private int kategoriIndexBul(String[] kategoriler, int boyut, String aranan) {
		for (int i = 0; i < boyut; i++) {
			if (kategoriler[i].equalsIgnoreCase(aranan)) {
				return i;
			}
		}
		return -1;
	}

	// Islem içindeki kategori bilgisini cikarir.
	private String kategoriAdiAl(Islem islem) {
		String aciklama = islem.aciklamaGetir();
		if (aciklama == null || aciklama.isBlank()) {
			return "Genel";
		}
		return aciklama.trim(); // aciklamayi kirpar.
	}

	// Turkce karakter farklarini esitleyerek turu normalize eder.
	private String turNormalize(String tur) {
		if (tur == null) {
			return "";
		}
		return tur.trim().toUpperCase().replace('İ', 'I');
	}

	// dizideki elemanları dosya satırına cevirir
	public void dosayayaKaydet(String dosyaYolu) throws IOException {
		File dosya = new File(dosyaYolu);
		try (BufferedWriter yazici = new BufferedWriter(new FileWriter(dosya, false))) {
			for (int i = 0; i < elemanSayisi; i++) {
				yazici.write(dizi[i].dosyaSatirinaCevir());
				yazici.newLine();
			}
		}
	}

	// dosyadaki kayitlari okuyup dinamik diziye aktarir
	public void dosyadanYukle(String dosyaYolu) throws FileNotFoundException, IOException {
		File dosya = new File(dosyaYolu);
		if (!dosya.exists()) {
			return;
		}

		// eski kayitlarin ust uste binmemesi icin diziyi sifirlar
		this.dizi = new Islem[4];
		this.elemanSayisi = 0;

		try (BufferedReader okuyucu = new BufferedReader(new FileReader(dosya))) {
			String satir;
			while ((satir = okuyucu.readLine()) != null) {// okunacak satir bos değilse
				if (satir.isBlank()) {
					continue;
				}
				Islem islem = Islem.dosyaSatirindanOlustur(satir);
				ekle(islem);
			}
		}
	}

	public int boyut() {
		return elemanSayisi;
	}

	public int kapasite() {
		return dizi.length;
	}

	public boolean bosMu() {
		return elemanSayisi == 0;
	}

	public void yazdir() {
		if (elemanSayisi == 0) {
			System.out.println("Dinamik dizi bos.");
			return;
		}
		for (int i = 0; i < elemanSayisi; i++) {
			System.out.println(i + ": " + dizi[i]);
		}
	}
}
