package models;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import managers.Islem;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

// kapasite dolunca boyutu 2 katina cikarir
public class OzelDinamikDizi {
	private Islem[] dizi;
	private int elemanSayisi; // dizide bulunan islem adedi

	public OzelDinamikDizi() {
		this(4); // Baslangic kapasitesi 4
	}

	public OzelDinamikDizi(int baslangicKapasitesi) {
		if (baslangicKapasitesi < 1) {
			baslangicKapasitesi = 4;
		}
		this.dizi = new Islem[baslangicKapasitesi];
		this.elemanSayisi = 0;
	}

	// Dizi tam dolu ise kapasiteyi 2 katına öıkaran method
	public void kapasiteyiArtir() {
		int yeniKapasite = dizi.length * 2;
		Islem[] yeniDizi = new Islem[yeniKapasite]; // Islem sınıfından yeniDizi adında dizi olustu
		for (int i = 0; i < elemanSayisi; i++) {
			yeniDizi[i] = dizi[i]; // Dizi içindeki elemanları
		} // 2 katı kapasitesi olan yeni diziye ekledim
		dizi = yeniDizi;
	}

	// Dizinin sonuna yeni Islem ekler yer yoksa önce 2 katına çıkarır
	public void ekle(Islem islem) {
		if (islem == null) {
			return;
		}
		if (elemanSayisi == dizi.length) { // kısaca dizi dolu ise
			kapasiteyiArtir();
		}
		dizi[elemanSayisi] = islem;
		elemanSayisi++;
	}

	// verilen indeksteki elemanı getirir
	public Islem getir(int index) {
		if (index < 0 || index >= elemanSayisi) { // eleman null ise
			return null;
		}
		return dizi[index]; // gecerli ise elamni dondur
	}

	// verilen indexteki elemanı siler sağındakileri sola kaydirir
	public boolean indekstenSil(int index) {
		if (index < 0 || index >= elemanSayisi) { // eleman null ise
			return false;
		}

		// Silinen yerden itibaren sagdaki verileri sola kaydiriyorum
		for (int i = index; i < elemanSayisi - 1; i++) {
			dizi[i] = dizi[i + 1];
		}

		// son elemanı null yapıp eleman sayisini bir azaltiyorum
		dizi[elemanSayisi - 1] = null;
		elemanSayisi--;
		return true;
	}

	// Id'ye gore islemi bulur ve siler
	public boolean IDileSil(int id) {
		for (int i = 0; i < elemanSayisi; i++) {
			// dizide bulunuyorsa siler
			if (dizi[i] != null && dizi[i].idGetir() == id) {
				return indekstenSil(i);
			}
		}
		// bulunmuyorsa false doner
		return false;
	}

	// dizideki elemanları dosya satırına cevirir
	public void dosayayaKaydet(String dosyaYolu) throws IOException {
		File dosya = new File(dosyaYolu);
		try (BufferedWriter yazici = new BufferedWriter(new FileWriter(dosya, false))) {
			for (int i = 0; i < elemanSayisi; i++) {
				yazici.write(dizi[i].dosyaSatirinaCevir());
				yazici.newLine();
			}
		}
	}

	// dosyadaki kayitlari okuyup dinamik diziye aktarir
	public void dosyadanYukle(String dosyaYolu) throws FileNotFoundException, IOException {
		File dosya = new File(dosyaYolu);
		if (!dosya.exists()) {
			return;
		}

		// eski kayitlarin ust uste binmemesi icin diziyi sifirlar
		this.dizi = new Islem[4];
		this.elemanSayisi = 0;

		try (BufferedReader okuyucu = new BufferedReader(new FileReader(dosya))) {
			String satir;
			while ((satir = okuyucu.readLine()) != null) {// okunacak satir bos değilse
				if (satir.isBlank()) {
					continue;
				}
				Islem islem = Islem.dosyaSatirindanOlustur(satir);
				ekle(islem);
			}
		}
	}

	public int boyut() {
		return elemanSayisi;
	}

	public int kapasite() {
		return dizi.length;
	}

	public boolean bosMu() {
		return elemanSayisi == 0;
	}

	public void yazdir() {
		if (elemanSayisi == 0) {
			System.out.println("Dinamik dizi bos.");
			return;
		}
		for (int i = 0; i < elemanSayisi; i++) {
			System.out.println(i + ": " + dizi[i]);
		}
	}
}
