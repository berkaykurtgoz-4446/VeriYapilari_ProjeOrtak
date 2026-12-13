package ui;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Scanner;
import managers.ButceYoneticisi;
import managers.HarcamaAgaci;
import managers.Islem;
import managers.IslemGecmisiYoneticisi;
import reports.BildirimKuyrugu;
import reports.Rapor;

public class Main {

	public static void main(String[] args) throws IOException {
		Scanner scanner = new Scanner(System.in);
		BildirimKuyrugu bildirimler = new BildirimKuyrugu();
		IslemGecmisiYoneticisi yonetici = new IslemGecmisiYoneticisi("islemler.btc");
		ButceYoneticisi butceYoneticisi = new ButceYoneticisi();
		HarcamaAgaci harcamaAgaci = new HarcamaAgaci();
		Rapor rapor = new Rapor();

		// mevcut dosyadan yuklenen gider islemleri varsa harcama agacina ve butceye aktarir.
		for (Islem mevcut : yonetici.gecmisiGetir().diziyeCevir()) {
			if (mevcut != null && "GIDER".equalsIgnoreCase(mevcut.turGetir())) {
				harcamaAgaci.ekle(mevcut);
				butceYoneticisi.harcamaEkle(mevcut.kategoriGetir(), mevcut.tutarGetir(), null);
			}
		}

		bildirimler.enqueue("Sisteme giris yapildi.");
		boolean calisiyor = true;

		System.out.println("=== Kisisel Butce ve Harcama Takip Sistemine Hos Geldiniz ===");

		while (calisiyor) {
			// Varsa bekleyen bildirimleri ekrana yaz
			while (bildirimler.BildirimVarMi()) {
				System.out.println("[UYARI]" + bildirimler.dequeue());
			}

			System.out.println("\n--- ANA MENU ---");
			System.out.println("1. Yeni Gelir/Gider Ekle");
			System.out.println("2. Son Islemi Geri Al");
			System.out.println("3. Finansal Raporu ve En Yuksek Harcamalari Gor");
			System.out.println("4. Kategori ve Butce Limiti Belirle");
			System.out.println("5. Tutara Gore Harcama Filtreleme");
			System.out.println("0. Cikis");
			System.out.println("Seciminiz: ");

			int secim = scanner.nextInt();
			scanner.nextLine();

			switch (secim) {
			case 1:
				System.out.println("Tur (GELIR/GIDER): ");
				String tur = scanner.nextLine();

				System.out.println("Tutar: ");
				double tutar = scanner.nextDouble();
				scanner.nextLine();

				System.out.println("Tarih (yyyy-aa-gg): ");
				LocalDate tarih = LocalDate.parse(scanner.nextLine());
				System.out.println("Kategori: ");
				String kategori = scanner.nextLine();
				System.out.println("Aciklama: ");
				String aciklama = scanner.nextLine();

				Islem eklenen = yonetici.islemEkle(tur, tutar, tarih, kategori, aciklama);
				System.out.println("Eklendi: " + eklenen);

				// gider ise harcama agacina ekler ve kategori butce limitini kontrol eder.
				if ("GIDER".equalsIgnoreCase(tur)) {
					harcamaAgaci.ekle(eklenen);
					butceYoneticisi.harcamaEkle(kategori, tutar, bildirimler);
				}
				System.out.println("Islem gecmisi: ");
				yonetici.gecmisiGetir().bastanSonaYazdir();
				break;
			case 2:
				Islem geriAlinan = yonetici.geriAl();
				if (geriAlinan == null) {
					System.out.println("Geri alinacak islem yok");
				} else {
					System.out.println("Geri alindi: " + geriAlinan);
					if ("GIDER".equalsIgnoreCase(geriAlinan.turGetir())) {
						butceYoneticisi.harcamaCikar(geriAlinan.kategoriGetir(), geriAlinan.tutarGetir());
					}
				}
				System.out.println("Islem gecmisi: ");
				yonetici.gecmisiGetir().bastanSonaYazdir();
				break;
			case 3:
				// guncel islem gecmisine gore raporu hesaplar ve uyarilari kuyruga ekler.
				rapor.raporuHesapla(yonetici.gecmisiGetir());
				rapor.finansalUyariKontrolu(bildirimler);
				rapor.raporuYazdir();
				break;
			case 4:
				System.out.println("Kategori adi: ");
				String kategoriAdi = scanner.nextLine().trim();

				System.out.println("Butce limiti (TL): ");
				double limit = scanner.nextDouble();
				scanner.nextLine();

				butceYoneticisi.limitBelirle(kategoriAdi, limit);
				System.out.println("Limit guncellendi.");
				butceYoneticisi.durumYazdir();
				break;
			case 5:
				System.out.println("Minimum tutar: ");
				double minTutar = scanner.nextDouble();
				scanner.nextLine();

				System.out.println("Maximum tutar: ");
				double maxTutar = scanner.nextDouble();
				scanner.nextLine();

				Islem[] filtrelenenler = harcamaAgaci.aralikFiltrele(minTutar, maxTutar);
				System.out.println("\n--- Tutara Gore Filtrelenen Harcamalar ---");
				if (filtrelenenler.length == 0) {
					System.out.println("Bu tutar araliginda harcama bulunamadi.");
				} else {
					for (int i = 0; i < filtrelenenler.length; i++) {
						System.out.println((i + 1) + ". " + filtrelenenler[i]);
					}
				}
				break;
			case 0:
				System.out.println("Programdan cikiliyor. Veriler dosyaya kaydedildi.");
				calisiyor = false;
				break;
			default:
				System.out.println("Gecersiz secim. Lutfen tekrar deneyin.");
			}
		}
		scanner.close();
	}
}