package managers;

public class KategoriTablosu {
	private static class Dugum {
		String anahtar;
		String normalizeAnahtar;
		double deger;
		Dugum sonraki;

		Dugum(String anahtar, String normalizeAnahtar, double deger, Dugum sonraki) {
			this.anahtar = anahtar;
			this.normalizeAnahtar = normalizeAnahtar;
			this.deger = deger;
			this.sonraki = sonraki;
		}
	}

	private Dugum[] tablo;
	private int kapasite;
	private int elemanSayisi;
	private final double yukFaktoruEsigi; // doluluk oranı

	public KategoriTablosu() {
		this(16); // varsayilan kapasite
	}

	public KategoriTablosu(int baslangicKapasitesi) {
		// kapasite negatif veya sıfır ise 16 olarak alır.
		if (baslangicKapasitesi <= 0) {
			this.kapasite = 16;
		} else {
			this.kapasite = baslangicKapasitesi;
		}
		// kapasiteyi diziye ekler ve tabloya atar
		this.tablo = new Dugum[this.kapasite];
		this.elemanSayisi = 0;
		this.yukFaktoruEsigi = 0.75;
	}

	// metnin basıindaki ve sonundaki bosluklari temizler.
	private String bosluklariKirp(String metin) {
		// metin bossa bos doner
		if (metin == null) {
			return "";
		}
		int bas = 0;
		int son = metin.length() - 1;
		// metin bos degilse
		// metnin basindaki boslugu tenizler.
		while (bas <= son && metin.charAt(bas) <= ' ') {
			bas++;
		}
		// metnin sonundaki boslugu tenizler.
		while (son >= bas && metin.charAt(son) <= ' ') {
			son--;
		}
		if (bas > son) {
			return "";
		}
		return metin.substring(bas, son + 1); // metni bastan son + 1'e kadar metni keser.
	}

	// turkce buyuk harf kucuk harf farklarini ortadan kaldırır tek tip olur.
	private String anahtarNormalizeEt(String kirpilmisMetin) {
		char[] karakterler = new char[kirpilmisMetin.length()];
		for (int i = 0; i < kirpilmisMetin.length(); i++) {
			char c = kirpilmisMetin.charAt(i); // karakterleri tek tek dizi gibi tutar.
			if (c >= 'A' && c <= 'Z') {
				karakterler[i] = (char) (c + ('a' - 'A'));
			} else if (c == 'İ' || c == 'I') {
				karakterler[i] = 'i';
			} else if (c == 'Ğ') {
				karakterler[i] = 'ğ';
			} else if (c == 'Ü') {
				karakterler[i] = 'ü';
			} else if (c == 'Ş') {
				karakterler[i] = 'ş';
			} else if (c == 'Ö') {
				karakterler[i] = 'ö';
			} else if (c == 'Ç') {
				karakterler[i] = 'ç';
			} else {
				karakterler[i] = c; // karakterler sinifini tekrar eski haline getirir
			}
		}
		return new String(karakterler);
	}

	// normalize edilmiş anahtarlar karakter bazinda birebir esitligi kontrol
	// edilir.
	private boolean anahtarlarEsitMi(String a, String b) {
		// anahtarlar bossa
		if (a == null || b == null) {
			return false;
		}
		// anahtarlar bos degilse
		// anahtarlarin uzunluklari esit değilse
		if (a.length() != b.length()) {
			return false;
		}
		// ilk anahtari tek tek gez
		for (int i = 0; i < a.length(); i++) {
			// anahtarda bir harf bile farklıysa
			if (a.charAt(i) != b.charAt(i)) {
				return false;
			}
		}
		// anahtarlar birebir aynıysa
		return true;
	}

	private int hashIndeksiHesapla(String normalizeAnahtar, int m) {
		long hash = 0; // tasmayi onlemek icin long kullandım
		long asalCarpan = 31;// overflow onlemi
		for (int i = 0; i < normalizeAnahtar.length(); i++) {
			// metindeki her karakteri polinoma ekler.
			hash = (hash * asalCarpan + normalizeAnahtar.charAt(i)) % m;
		}
		int indeks = (int) (hash % m);// sonucu indirger ve int'e cevirir.
		// negatif olma ihtimalini ortadan kaldirir.
		if (indeks < 0) {
			indeks += m;
		}
		return indeks;
	}

	// tablo doluluk orani esigi astigi zaman 2 katına çıkarır ve tum degerleri
	// tabloya yeniden yerlestirir.
	private void yenidenHashle() {
		int yeniKapasite = kapasite * 2;
		Dugum[] yeniTablo = new Dugum[yeniKapasite];
		for (int i = 0; i < kapasite; i++) {
			Dugum mevcut = tablo[i];
			while (mevcut != null) {
				Dugum sonrakiDugum = mevcut.sonraki; // liste kopmasin diye tuttum
				int yeniIndeks = hashIndeksiHesapla(mevcut.normalizeAnahtar, yeniKapasite);

				// Dugumu yeni tablodaki bagli listenin basina ekle
				mevcut.sonraki = yeniTablo[yeniIndeks];
				yeniTablo[yeniIndeks] = mevcut;

				mevcut = sonrakiDugum;
			}
		}
		tablo = yeniTablo;
		kapasite = yeniKapasite;
	}

	//
	public void koy(String anahtar, double deger) {
		String kirpilmis = bosluklariKirp(anahtar);
		if (kirpilmis.length() == 0) {
			return;
		}
		String norm = anahtarNormalizeEt(kirpilmis);

		// ekleme oncesi doluluk oranı kontrolu
		double mevcutYukFaktoru = (double) (elemanSayisi + 1) / (double) kapasite;
		if (mevcutYukFaktoru > yukFaktoruEsigi) {
			yenidenHashle(); // dolu
		}

		int indeks = hashIndeksiHesapla(norm, kapasite);
		Dugum gezen = tablo[indeks];
		// listede anahtar var mı diye arama yapar
		while (gezen != null) {
			if (anahtarlarEsitMi(gezen.normalizeAnahtar, norm)) {
				gezen.deger = deger;
				return;
			}
			gezen = gezen.sonraki;
		}
		// Anahtar yoksa listenin basina yeni dugum baglar.
		Dugum yeniDugum = new Dugum(kirpilmis, norm, deger, tablo[indeks]);
		tablo[indeks] = yeniDugum;
		elemanSayisi++;
	}

	// Verilen anahtarin tabloda bulunup bulunmadigini dondurur.

	public boolean iceriyorMu(String anahtar) {
		String kirpilmis = bosluklariKirp(anahtar);
		// anahtar bossa
		if (kirpilmis.length() == 0) {
			return false;
		}
		String norm = anahtarNormalizeEt(kirpilmis);
		int indeks = hashIndeksiHesapla(norm, kapasite);

		Dugum gezen = tablo[indeks];
		while (gezen != null) {
			if (anahtarlarEsitMi(gezen.normalizeAnahtar, norm)) {
				return true;
			}
			gezen = gezen.sonraki;
		}
		return false;
	}

	// Anahtar bulunursa degerini bulunamazsa varsayilan degeri dondurur.
	public double getirVeyaVarsayilan(String anahtar, double varsayilan) {
		String kirpilmis = bosluklariKirp(anahtar);
		if (kirpilmis.length() == 0) {
			return varsayilan;
		}
		String norm = anahtarNormalizeEt(kirpilmis);
		int indeks = hashIndeksiHesapla(norm, kapasite);

		Dugum gezen = tablo[indeks];
		while (gezen != null) {
			if (anahtarlarEsitMi(gezen.normalizeAnahtar, norm)) {
				return gezen.deger;
			}
			gezen = gezen.sonraki;
		}
		return varsayilan;
	}

	// belirtilen anahtari ve bagli liste dugumunu tablodan siler.
	public boolean sil(String anahtar) {
		String kirpilmis = bosluklariKirp(anahtar);
		if (kirpilmis.length() == 0) {
			return false;
		}
		String norm = anahtarNormalizeEt(kirpilmis);
		int indeks = hashIndeksiHesapla(norm, kapasite);

		Dugum onceki = null;
		Dugum gezen = tablo[indeks];

		while (gezen != null) {
			if (anahtarlarEsitMi(gezen.normalizeAnahtar, norm)) {
				if (onceki == null) {
					tablo[indeks] = gezen.sonraki; // Kova basindaki dugum siliniyor
				} else {
					onceki.sonraki = gezen.sonraki; // Ortadaki veya sondaki dugum atlanir
				}
				elemanSayisi--;
				return true;
			}
			onceki = gezen;
			gezen = gezen.sonraki;
		}
		return false;
	}

	// Tablodaki tum kategori anahtarlarini yeni bir String dizisi olarak dondurur.
	public String[] anahtarlar() {
		String[] dizi = new String[elemanSayisi];
		int yazmaIndeksi = 0;

		for (int i = 0; i < kapasite; i++) {
			Dugum gezen = tablo[i];
			while (gezen != null) {
				dizi[yazmaIndeksi] = gezen.anahtar;
				yazmaIndeksi++;
				gezen = gezen.sonraki;
			}
		}
		return dizi;
	}

	public boolean bosMu() {
		return elemanSayisi == 0;
	}

	public int boyut() {
		return elemanSayisi;
	}

	public int kapasite() {
		return kapasite;
	}
}