package ui;

import java.util.Scanner;
import reports.NotificationQueue;

public class Main {

	public static void main(String[] args) {
		Scanner scanner = new Scanner(System.in);
		NotificationQueue notifications = new NotificationQueue();
		boolean isRunning = true;
		
		notifications.enqueue("Sisteme giris yapildi.");
		notifications.enqueue("Market kategorisi butçe limitine yaklasti!");
		
		System.out.println("=== Kisisel Butce ve Harcama Takip Sistemine Hos Geldiniz ===");
		
		while (isRunning) {
			// Varsa bekleyen bildirimleri ekrana yaz
			while (notifications.hasNotification()) {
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
				System.out.println("-> IslemGecmisiYoneticisi ve CustomDynamicArray baglantisi yapilacak.");
				break;
			case 2:
				System.out.println("-> GeriAlmaYigiti cagirilarak son islem geri alinacak.");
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
