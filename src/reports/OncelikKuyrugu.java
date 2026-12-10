package reports;

import managers.Islem;

//Islemleri buyukten kucuge siralayan ozel oncelik kuyrugu
//en yuksek tutarlı islem en ondedir.
public class OncelikKuyrugu {
	private Islem[] kuyruk;
	private int elemanSayisi;

	// varsayılan kapasitede kuyruk olusturur.
	public OncelikKuyrugu() {
		this(10);
	}

	// Belirtilen kapasite ile kuyruk olusturur.
	public OncelikKuyrugu(int kapasite) {
		// kuyruk en az 2 kişiden olusur.
		if (kapasite < 1) {
			kapasite = 10;
		}
		this.kuyruk = kuyruk;
		this.elemanSayisi = 0;
	}

	// kuyruk dizisi doldugunda kapasite 2 katına cıkar.
	private void kapasiteArttir() {
		Islem[] yeniKuyruk = new Islem[kuyruk.length * 2];
		for (int i = 0; i < elemanSayisi; i++) {
			yeniKuyruk[i] = kuyruk[i];
		}
		kuyruk = yeniKuyruk;
	}

	// yeni islemi oncelik sirasina gore kuyruga alir.
	public void ekle(Islem islem) {
		// eklenen islem bossa
		if (islem == null) {
			return;
		}
		if (elemanSayisi == kuyruk.length) {
			kapasiteArttir(); // dizi dolarsa
		}

		// yeni eleman once sona koyulur sonra oncelige gore onlere gecer.
		int i = elemanSayisi - 1;
		while (i >= 0 && kuyruk[i].tutarGetir() < islem.tutarGetir()) {
			kuyruk[i + 1] = kuyruk[i];
			i--;
		}

		kuyruk[i + 1] = kuyruk[i];
		elemanSayisi++;
	}

	// en yuksek islem en once cikar İlk Giren İlk Cikar(FIFO)
	public Islem cikar() {
		if (bosMu()) {
			return null; // kuyruk bossa cıkaramaz.
		}

		Islem enYuksek = kuyruk[0]; // en yuksek islem en bastadir.

		// bastaki eleman cikarsa kalanlar sola kayar.
		for (int i = 0; i < elemanSayisi; i++) {
			kuyruk[i] = kuyruk[i + 1];
		}

		kuyruk[elemanSayisi - 1] = null;// kuyruk bir kisi azaldı son eleman bir one gecti o yuzden son eleman null olur
		elemanSayisi--;
		return enYuksek;
	}

	// en yuksek oncelikli islemi gosterir.
	public Islem enYuksekGor() {
		// bossa en yuksek yoktur.
		if (bosMu()) {
			return null;
		}
		return kuyruk[0];
	}

	// kuyrugu kontrol eder.
	public boolean bosMu() {
		return elemanSayisi == 0;
	}

	// eleman sayısını dondurur.
	public int boyut() {
		return elemanSayisi;
	}

	// kuyruktaki tum elemanları siler
	public void temizle() {
		for (int i = 0; i < elemanSayisi; i++) {
			kuyruk[i] = null;
		}
		elemanSayisi = 0;
	}

	// kuyruktaki elemanlari oncelik sirasina gore yazdirir.
	public void yazdir() {
		if (bosMu()) {
			System.out.println("Oncelik Kuyrugu bos.");
			return;
		}
		for (int i = 0; i < elemanSayisi; i++) {
			System.out.println((i + 1) + ". " + kuyruk[i]);
		}
	}
}
