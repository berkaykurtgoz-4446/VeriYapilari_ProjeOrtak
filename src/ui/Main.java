package ui;

import java.util.Scanner;
import reports.BildirimKuyrugu;
import reports.BildirimKuyrugu;
import java.io.IOException;
import java.time.LocalDate;
import managers.Islem;
import managers.IslemGecmisiYoneticisi;

public class Main {

	public static void main(String[] args) throws IOException {
		Scanner scanner = new Scanner(System.in);
		BildirimKuyrugu notifications = new BildirimKuyrugu();
		IslemGecmisiYoneticisi yonetici = new IslemGecmisiYoneticisi("islemler.btc");
		boolean isRunning = true;
		
		notifications.enqueue("Sisteme giris yapildi.");
		notifications.enqueue("Market kategorisi butçe limitine yaklasti!");
		
		System.out.println("=== Kisisel Butce ve Harcama Takip Sistemine Hos Geldiniz ===");
		
		while (isRunning) {
			// Varsa bekleyen bildirimleri ekrana yaz
			while (notifications.BildirimVarMi()) {
				System.out.println("[UYARI]" + notifications.dequeue());
			}

			System.out.println("\n--- ANA MENU ---");
			System.out.println("1. Yeni Gelir/Gider Ekle");
			System.out.println("2. Son Islemi Geri Al");
			System.out.println("3. Finansal Raporu ve En Yuksek Harcamalari Gor");
			System.out.println("4. Kategori ve Butce Limiti Belirle");
			System.out.println("5. Tutara Gore Harcama Filtreleme");
			System.out.println("0. Cikis");
			System.out.println("Seciminiz: ");

			int choice = scanner.nextInt();
			scanner.nextLine();

			switch (choice) {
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
				System.out.println("Eklendi: "+eklenen);
				System.out.println("Islem gecmisi: ");
				yonetici.gecmisiGetir().bastanSonaYazdir();
				break;
			case 2:
				Islem geriAlinan = yonetici.geriAl();
				if(geriAlinan == null) {
					System.out.println("Geri alinacak islem yok");
				}else {
					System.out.println("Geri alindi: "+geriAlinan);
				}
				System.out.println("Islem gecmisi: ");
				yonetici.gecmisiGetir().bastanSonaYazdir();
				break;
			case 3:
				System.out.println("-> Priority Queue ile en yuksek harcamalar listelenecek.");
				break;
			case 4:
			case 5:
				System.out.println("-> BudgetManager uzerinden HashMap ile limit belirlenecek.");
				break;
			case 0:
				System.out.println("Programdan cikiliyor. Veriler dosyaya kaydedildi.");
				isRunning = false;
				break;
			default:
				System.out.println("Gecersiz secim. Lutfen tekrar deneyin.");
			}

		}
		scanner.close();
	}

}
