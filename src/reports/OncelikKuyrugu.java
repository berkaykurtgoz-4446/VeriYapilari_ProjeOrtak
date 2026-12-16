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
		//diziyi olusturur ve atar
		this.kuyruk = new Islem[kapasite];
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

		kuyruk[elemanSayisi] = islem;
		yukariTasi(elemanSayisi); // yeni islemi sona koyar kural(max heap) bozulmasın diye yukarri tasir.
		elemanSayisi++;
	}

	// en yuksek islem en once cikar İlk Giren İlk Cikar(FIFO)
	public Islem cikar() {
		if (bosMu()) {
			return null; // kuyruk bossa cıkaramaz.
		}

		Islem enYuksek = kuyruk[0]; // en yuksek islem en bastadir.
		elemanSayisi--;
		//hala eleman varsa
		if (elemanSayisi > 0) {
			kuyruk[0] = kuyruk[elemanSayisi];//sondaki elemani basa tasir
			kuyruk[elemanSayisi] = null;
			asagiTasi(0);//max heap'e gore sıralar yerlerini degistirir.
		} else {//cıkan eleman son elemansa 
			kuyruk[0] = null;
		}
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

	// kuyrugun bir kopyasını olusturur.
	public OncelikKuyrugu kopyala() {
		OncelikKuyrugu kopya = new OncelikKuyrugu(Math.max(1, kuyruk.length));
		for (int i = 0; i < elemanSayisi; i++) {
			kopya.kuyruk[i] = this.kuyruk[i];
		}
		kopya.elemanSayisi = this.elemanSayisi;
		return kopya;
	}

	// kuyruktaki elemanlari oncelik sirasina gore yazdirir.
	public void yazdir() {
		if (bosMu()) {
			System.out.println("Oncelik Kuyrugu bos.");
			return;
		}
		//yazdirirken asil kuyrugu bozmamak için 
		OncelikKuyrugu kopya = kopyala();
		int sira = 1;
		while (!kopya.bosMu()) {
			System.out.println(sira + ". " + kopya.cikar());
			sira++;
		}
	}
	
	//max heap kuralına gore sıralar sondakileri basa tasir.
	private void yukariTasi(int index) {
		while (index > 0) {
			int ebeveyn = (index - 1) / 2;
			if (kuyruk[index].tutarGetir() <= kuyruk[ebeveyn].tutarGetir()) {
				break;
			}
			degistir(index, ebeveyn);
			index = ebeveyn;
		}
	}
	
	//max heap kuralina gore sıralar bastakileri sona tasir.
	private void asagiTasi(int index) {
		while (true) {
			int sol = 2 * index + 1;
			int sag = 2 * index + 2;
			int enBuyuk = index;

			if (sol < elemanSayisi && kuyruk[sol].tutarGetir() > kuyruk[enBuyuk].tutarGetir()) {
				enBuyuk = sol;
			}
			if (sag < elemanSayisi && kuyruk[sag].tutarGetir() > kuyruk[enBuyuk].tutarGetir()) {
				enBuyuk = sag;
			}
			if (enBuyuk == index) {
				break;
			}
			degistir(index, enBuyuk);
			index = enBuyuk;
		}
	}
	
	//kuyruktaki iki elemanin yerini degistirir. 
	private void degistir(int i, int j) {
		Islem gecici = kuyruk[i];
		kuyruk[i] = kuyruk[j];
		kuyruk[j] = gecici;
	}
}
