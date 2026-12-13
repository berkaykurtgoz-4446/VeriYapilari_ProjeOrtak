package managers;

import java.io.BufferedReader; // dosyayi satir satir okumak icin
import java.io.BufferedWriter; // dosyaya satir satir yazmakk icin
import java.io.File; // dosyanin yolunu tutar
import java.io.FileReader; // dosyayi okumak icin acar
import java.io.FileWriter; // dosyayi yazmak icin acar
import java.io.IOException; // dosya islemlerinde olusabilecek hata turu

// islemleri kalici olarak saklamak icin metin dosyasini yonetir
// ramden silindigi icin hdd ye kaydediyoruz gibi
public class IslemDosyasi {
    private File dosya; // islemler.btc dosyasi

    // islemlerin saklanacagi dosyanin yolunu alir
    public IslemDosyasi(String dosyaYolu) {
        this.dosya = new File(dosyaYolu); // File nesnesi olusturmak dosyayi olusturmaz, sadece yolu tutar
    }

    //program acilirken dosyadaki tum islemleri okuyup bagli listeye tarih sirasina gore yukler
    //dosya henuz yoksa hicbir sey yapmaz
    public void yukle(IslemGecmisi gecmis) throws IOException {
        if(!dosya.exists()) return; // ilk acilista dosya yok, liste bos baslar

        try(BufferedReader okuyucu = new BufferedReader(new FileReader(dosya))) {
            String satir; // okunan her satir buraya gelir
            while((satir = okuyucu.readLine()) != null) {
                if(satir.isBlank()) continue; // bos satirlari atla
                gecmis.siraliEkle(Islem.dosyaSatirindanOlustur(satir)); // satiri Islem'e cevirip tarihine gore listeye ekler
            }
        }
    }

    //her degisiklikten sonra bagli listedeki tum islemleri dosyaya bastan yazar
    //dosyanin eski icerigi tamamen silini, yerine listenin guncel hali yazilir
    public void tumunuKaydet(IslemGecmisi gecmis) throws IOException {
        try(BufferedWriter yazici = new BufferedWriter(new FileWriter(dosya, false))) { // false: dosyanin ustune yaz, true olsaydi sona ekleyecekti
            //bagli listeyi bastan sona gez, her islemi bir satir olarak yaz
            for(ListeDugumu gecici = gecmis.basGetir(); gecici != null; gecici = gecici.sonraki) { // bastan baslar, her adimda sonraki dugume gecer, null olunca liste biter
                yazici.write(gecici.islem.dosyaSatirinaCevir()); // dugumdeki islemi metne cevirip yazar
                yazici.newLine(); // alt satira gecer
            }
        }
    }
}
