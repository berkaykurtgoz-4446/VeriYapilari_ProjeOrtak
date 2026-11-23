package reports;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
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
		List<Islem> islemler = gecmistenIslemleriTopla(gecmis);
		islemlerdenHesapla(islemler);
	}
	
	//Dışarıdanişlem listesi verildiğinde hesaplama yapar
	public void islemlerdenHesapla(List<Islem> islemler) {
		sifirla();
		if(islemler==null) {
			return;
		}
		
		for(Islem islem : islemler) {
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
	
	//İşlem geçmişi paket içi ID aramasıyla veya mevcut kayıtlarla calisabilmesi icin yardımcı liste oluşturur.
	private List<Islem> gecmistenIslemleriTopla(IslemGecmisi gecmis){
		List<Islem> liste = new ArrayList<>();
		int maxId = gecmis.enBuyukId();
		for(int id=1; id <=maxId;id++) {
			Islem bulunan= gecmis.bul(id); 
			if(bulunan!=null) {
				liste.add(bulunan);
			}
		}
		return liste;
	}
	
	//En yuksek N harcamayı Max-Heap sırasına göre döndürür.  
	public List<Islem> enYuksekHarcamalariGetir(int adet){
		List<Islem> sonuc = new ArrayList<Islem>();
		if(adet <= 0 || enYuksekHarcamaKuyrugu.isEmpty()) {
			return sonuc;
		}
		
		PriorityQueue<Islem> kopyaKuyruk = new PriorityQueue<>(enYuksekHarcamaKuyrugu);
		int sayac=0;
		while(!kopyaKuyruk.isEmpty() && sayac < adet) {
			sonuc.add(kopyaKuyruk.poll());
			sayac++;
		}
		return sonuc;
	}
	
	public List<Islem> enYuksek5HarcamayiGetir(){
		return enYuksekHarcamalariGetir(5);
	}
	
	//En yüksek 5 harcamayı ekrana yazdırır
	public void raporuYazdir() {
		System.out.println("\n------------- FINANSAL RAPOR -------------");
		System.out.println("Toplam Gelir   : %.2f TL%n"+ toplamGelir);
		System.out.println("Toplam Gider   : %.2f TL%n"+ toplamGider);
		System.out.println("Bakiye         : %.2f TL%n"+ bakiye);
		System.out.println("Tasarruf Orani : %.2f TL%n"+ tasarrufOrani);
		
		System.out.println("\n--- En Yuksek 5 Harcama ---");
		List<Islem> enYuksekler = enYuksek5HarcamayiGetir();
		if(enYuksekler.isEmpty()) {
			System.out.println("Kayıtlı gider islemi bulunamadi");
		}else {
			for(int i=0;i < enYuksekler.size();i++) {
				System.out.println((i + 1)+". "+enYuksekler.get(i));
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