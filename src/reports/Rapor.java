package reports;

import java.util.Locale;
import managers.Islem;
import managers.IslemGecmisi;

public class Rapor {
	private double toplamGelir;
	private double toplamGider;
	private double bakiye;
	private double tasarrufOrani;

	// gider işlemlerini tutarına göre büyükten küçüğe tutan Max-Heap
	private final OncelikKuyrugu enYuksekHarcamaKuyrugu;

	public Rapor() {
		this.enYuksekHarcamaKuyrugu = new OncelikKuyrugu();
		sifirla();
	}

	private void sifirla() {
		this.toplamGelir = 0.0;
		this.bakiye = 0.0;
		this.toplamGider = 0.0;
		this.tasarrufOrani = 0.0;
		this.enYuksekHarcamaKuyrugu.temizle();
	}

	// Islem geçmişi içindeki tüm kayıtları tarayarak finansal özeti ve Max-Heap i günceller.
	public void raporuHesapla(IslemGecmisi gecmis) {
		sifirla();
		if (gecmis == null || gecmis.bosMu()) {
			return;
		}

		Islem[] islemler = gecmis.diziyeCevir();
		diziUzerindenHesapla(islemler);
	}

	// Dışarıdan işlem listesi verildiğinde hesaplama yapar
	public void diziUzerindenHesapla(Islem[] islemler) {
		sifirla();
		if (islemler == null) {
			return;
		}

		for (int i = 0; i < islemler.length; i++) {
			Islem islem = islemler[i];
			if (islem == null) {
				continue;
			}
			kaydiIsle(islem);
		}
		ozetMetrikleriHesapla();
	}

	private void kaydiIsle(Islem islem) {
		String tur = islem.turGetir();
		if (tur == null) {
			return;
		}
		String normalize = tur.trim().toUpperCase(Locale.ROOT).replace('İ', 'I');
		if ("GELIR".equals(normalize)) {
			toplamGelir += islem.tutarGetir();
		} else if ("GIDER".equals(normalize)) {
			toplamGider += islem.tutarGetir();
			enYuksekHarcamaKuyrugu.ekle(islem);
		}
	}

	private void ozetMetrikleriHesapla() {
		bakiye = toplamGelir - toplamGider;
		if (toplamGelir > 0.0) {
			tasarrufOrani = ((toplamGelir - toplamGider) / toplamGelir) * 100.0;
		} else {
			tasarrufOrani = 0.0;
		}
	}

	// En yuksek adet harcamayi Islem[] dizisi olarak döndürür
	public Islem[] enYuksekHarcamalariGetir(int adet) {
		if (adet <= 0 || enYuksekHarcamaKuyrugu.bosMu()) {
			return new Islem[0];
		}

		OncelikKuyrugu kopyaKuyruk = enYuksekHarcamaKuyrugu.kopyala();
		int alinacakSayi = Math.min(adet, kopyaKuyruk.boyut());
		Islem[] sonuc = new Islem[alinacakSayi];
		for (int i = 0; i < alinacakSayi; i++) {
			sonuc[i] = kopyaKuyruk.cikar();
		}
		return sonuc;
	}

	public Islem[] enYuksek5HarcamayiGetir() {
		return enYuksekHarcamalariGetir(5);
	}

	// En yüksek 5 harcamayı ekrana yazdırır
	public void raporuYazdir() {
		Locale tr = Locale.forLanguageTag("tr-TR");
		System.out.println("\n------------- FINANSAL RAPOR -------------");
		System.out.printf(tr, "Toplam Gelir   : %.2f TL%n", toplamGelir);
		System.out.printf(tr, "Toplam Gider   : %.2f TL%n", toplamGider);
		System.out.printf(tr, "Bakiye         : %.2f TL%n", bakiye);
		System.out.printf(tr, "Tasarruf Orani : %%%.2f%n", tasarrufOrani);

		System.out.println("\n--- En Yuksek 5 Harcama ---");
		Islem[] enYuksekler = enYuksek5HarcamayiGetir();
		if (enYuksekler.length == 0) {
			System.out.println("Kayıtlı gider islemi bulunamadi");
		} else {
			for (int i = 0; i < enYuksekler.length; i++) {
				System.out.println((i + 1) + ". " + enYuksekler[i]);
			}
		}
		System.out.println("========================================");
	}

	// bakiye negatif ise veya tasarruf oranı düsük ise uyari verir
	public void finansalUyariKontrolu(BildirimKuyrugu bildirimkurugu) {
		if (bildirimkurugu == null) {
			return;
		}
		Locale tr = Locale.forLanguageTag("tr-TR");
		if (bakiye < 0) {
			bildirimkurugu.enqueue(String.format(tr, "Dikkat: Bakiye eksiye dustu (%.2f TL)!", bakiye));
		} else if (toplamGelir > 0 && tasarrufOrani < 10.0) {
			bildirimkurugu.enqueue(String.format(tr, "Uyari: Tasarruf oraniniz %%%.2f seviyesinde.", tasarrufOrani));
		}
	}

	public double toplamGelirGetir() {
		return toplamGelir;
	}

	public double toplamGiderGetir() {
		return toplamGider;
	}

	public double bakiyeGetir() {
		return bakiye;
	}

	public double tasarrufOraniGetir() {
		return tasarrufOrani;
	}
}