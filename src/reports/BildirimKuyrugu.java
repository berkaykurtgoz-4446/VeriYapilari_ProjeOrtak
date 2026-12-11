package reports;

public class BildirimKuyrugu {
	private static class Dugum {
		String mesaj;
		Dugum sonraki;

		Dugum(String mesaj) {
			this.mesaj = mesaj;
			this.sonraki = null;
		}
	}

	private Dugum bas;
	private Dugum son;
	private int boyut;
	private int okunmamisSayisi;

	private final String[] sonUyarilar;
	private int uyariSayisi;
	private int yazmaIndeksi;

	public BildirimKuyrugu() {
		this.bas = null; // front=bas
		this.son = null; // rear=son
		this.boyut = 0;
		this.okunmamisSayisi = 0;
		this.sonUyarilar = new String[64];
		this.uyariSayisi = 0;
		this.yazmaIndeksi = 0;
	}

	// Metni kirpip tekrar kontrolu yapmadan kuyruga ekler.
	private void kuyrugaEkle(String mesaj) {
		Dugum yeni = new Dugum(mesaj);
		if (son == null) {
			bas = yeni;
			son = yeni;
		} else {
			son.sonraki = yeni;
			son = yeni;
		}
		boyut++;
		okunmamisSayisi++;
	}

	// kuyruğun sonuna bildirim ekler.
	public boolean enqueue(String mesaj) {
		if (mesaj == null) {
			return false;
		}
		String kirpilmis = mesaj.trim();
		if (kirpilmis.length() == 0) {
			return false;
		}
		if (tekrarVarMi(kirpilmis)) {
			return false;
		}
		kuyrugaEkle(kirpilmis);
		gecmiseKaydet(kirpilmis);
		return true;
	}

	// kuyruğun başından bildirim alır ve siler(FIFO)
	public String dequeue() {
		if (bas == null) {
			return null;
		}
		String mesaj = bas.mesaj;
		bas = bas.sonraki;
		if (bas == null) {
			son = null;
		}
		boyut--;
		if (okunmamisSayisi > 0) {
			okunmamisSayisi--;
		}
		return mesaj;
	}

	// bildirim kontrolü
	public boolean BildirimVarMi() {
		return boyut > 0;
	}

	// okunmamis bildirim sayisini dondurur.
	public int okunmamisBildirimSayisi() {
		return okunmamisSayisi;
	}

	// boyutu dondurur.
	public int boyut() {
		return boyut;
	}

	// Kategori limiti %80 dolunca ve asilinca ilgili uyarilari kuyruga ekler
	public void butceLimitKontrolu(String kategori, double harcanan, double limit) {
		if (kategori == null || limit <= 0.0) {
			return;
		}
		String k = kategori.trim();
		double oran = harcanan / limit;

		if (harcanan > limit) {
			enqueue("BUTCE ASIMI: " + k + " kategorisinde harcama (" + harcanan + " TL), limiti (" + limit
					+ " TL) asti.");
		} else if (oran >= 0.80) {
			enqueue("LIMIT UYARISI (%80+): " + k + " kategorisi limitinin %" + (int) (oran * 100) + "'i doldu.");
		}
	}

	// Tasarruf orani dusukse kuyruga uyari ekler
	public void tasarrufKontrolu(double toplamGelir, double tasarrufOrani, double esikYuzde) {
		if (toplamGelir > 0.0 && tasarrufOrani < esikYuzde) {
			enqueue("TASARRUF UYARISI: Tasarruf oraniniz %" + String.format("%.1f", tasarrufOrani)
					+ " seviyesinde (hedef: %" + String.format("%.1f", esikYuzde) + ").");
		}
	}

	// Yeni donem veya kategori sifirlamasinda gecmis tekrar kilidini temizler
	public void gecmisiTemizle() {
		for (int i = 0; i < sonUyarilar.length; i++) {
			sonUyarilar[i] = null;
		}
		uyariSayisi = 0;
		yazmaIndeksi = 0;
	}

	private boolean tekrarVarMi(String mesaj) {
		Dugum gezen = bas;
		while (gezen != null) {
			if (metinEsitMi(gezen.mesaj, mesaj)) {
				return true;
			}
			gezen = gezen.sonraki;
		}
		for (int i = 0; i < uyariSayisi; i++) {
			if (sonUyarilar[i] != null && metinEsitMi(sonUyarilar[i], mesaj)) {
				return true;
			}
		}
		return false;
	}

	private void gecmiseKaydet(String mesaj) {
		sonUyarilar[yazmaIndeksi] = mesaj;
		yazmaIndeksi = (yazmaIndeksi + 1) % sonUyarilar.length;
		if (uyariSayisi < sonUyarilar.length) {
			uyariSayisi++;
		}
	}

	private boolean metinEsitMi(String a, String b) {
		if (a == null || b == null || a.length() != b.length()) {
			return false;
		}
		for (int i = 0; i < a.length(); i++) {
			if (a.charAt(i) != b.charAt(i)) {
				return false;
			}
		}
		return true;
	}
}
