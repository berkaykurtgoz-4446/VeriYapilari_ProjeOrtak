package reports;

import java.util.Comparator;
import java.util.PriorityQueue;
import managers.Islem;
import managers.IslemGecmisi;

public class Rapor {
	private double toplamGelir;
	private double toplamGider;
	private double bakiye;
	private double tasarrufOrani; // yüzde cinsinden

	// gider işlemlerini tutarına göre büyükten küçüğe tutan Max-Heap
	private final PriorityQueue<Islem> enYuksekHarcamaKuyrugu;

	public Rapor() {
		this.enYuksekHarcamaKuyrugu = new PriorityQueue<>(Comparator.comparingDouble(Islem::tutarGetir).reversed());
		sifirla();
	}

	private void sifirla() {
		this.toplamGelir = 0.0;
		this.bakiye = 0.0;
		this.toplamGider = 0.0;
		this.tasarrufOrani = 0.0;
		this.enYuksekHarcamaKuyrugu.clear();
	}

	// Islem geçmişi içindeki tüm kayıtları tarayarak finansal özeti ve Max-Heap i
	// günceller.
	public void raporuHesapla(IslemGecmisi gecmis) {
		sifirla();
		if(gecmis==null || gecmis.bosMu()) {
			return;
		}
		
		//Şimdilik gecici yardımcı method 
		Islem[] islemler = gecmis.diziyeCevir();
		diziUzerindenHesapla(islemler);
	}
	
	//Dışarıdanişlem listesi verildiğinde hesaplama yapar
	public void diziUzerindenHesapla(Islem[] islemler) {
		sifirla();
		if(islemler==null) {
			return;
		}
		
		for(int i=0; i< islemler.length; i++) {
			Islem islem = islemler[i]; 
			if(islemler==null) {
				continue;
			}
			kaydiIsle(islem);
		}
		
	ozetMetrikleriHesapla();	
}
	

	private void kaydiIsle(Islem islem) {
		String tur=islem.turGetir();
		if(tur==null) {
			return;
		}
		if(tur.equalsIgnoreCase("GELİR")) {
			toplamGelir += islem.tutarGetir();
		}else if(tur.equalsIgnoreCase("GİDER")){
			toplamGider += islem.tutarGetir();
			enYuksekHarcamaKuyrugu.offer(islem);
		}
	}
	
	private void ozetMetrikleriHesapla() {
		bakiye = toplamGelir-toplamGider;
		if(toplamGelir > 0.0) {
			tasarrufOrani=((toplamGelir-toplamGider)/toplamGelir)*100.0;
		}else {
			tasarrufOrani=0.0;
		}
	}
	
	// En yuksek adet harcamayi Islem[] dizisi olarak döndürür  
	public Islem[] enYuksekHarcamalariGetir(int adet){
		if(adet <= 0 || enYuksekHarcamaKuyrugu.isEmpty()) {
			return new Islem[0];
		}
		
		PriorityQueue<Islem> kopyaKuyruk = new PriorityQueue<>(enYuksekHarcamaKuyrugu);
		int alinacakSayi = Math.min(adet, kopyaKuyruk.size());
		Islem[] sonuc = new Islem[alinacakSayi];
		for(int i=0;i<alinacakSayi;i++) {
			sonuc[i]= kopyaKuyruk.poll();
		}	
		return sonuc;
	}
	
	public Islem[] enYuksek5HarcamayiGetir(){
		return enYuksekHarcamalariGetir(5);
	}
	
	//En yüksek 5 harcamayı ekrana yazdırır
	public void raporuYazdir() {
		System.out.println("\n------------- FINANSAL RAPOR -------------");
		System.out.println("Toplam Gelir   : %.2f TL%n"+ toplamGelir);
		System.out.println("Toplam Gider   : %.2f TL%n"+ toplamGider);
		System.out.println("Bakiye         : %.2f TL%n"+ bakiye);
		System.out.println("Tasarruf Orani : %%%.2f%n"+ tasarrufOrani);
		
		System.out.println("\n--- En Yuksek 5 Harcama ---");
		Islem[] enYuksekler = enYuksek5HarcamayiGetir();
		if(enYuksekler.length == 0) {
			System.out.println("Kayıtlı gider islemi bulunamadi");
		}else {
			for(int i=0;i < enYuksekler.length;i++) {
				System.out.println((i + 1)+". "+enYuksekler[i]);
			}
		}
		System.out.println("========================================");	
	}
	//bakiye negatif ise veya tasarruf oranı düsük ise uyari verir
	public void finansalUyariKontrolu(BildirimKuyrugu bildirimkurugu) {
		if(bildirimkurugu == null) {
			return;
		}
		if(bakiye < 0) {
			bildirimkurugu.enqueue("Dikkat: Bakiye eksiye dustu (%.2f TL)!"+ bakiye);
		}else if(toplamGelir > 0 && tasarrufOrani < 10.0) {
			bildirimkurugu.enqueue("Uyari: Tasarruf oraniniz %%%.2f seviyesinde."+ tasarrufOrani);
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