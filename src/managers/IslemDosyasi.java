package managers;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

// islemleri kalici olarak saklamak icin metin dosyasini yonetir
// ramden silindigi icin hdd ye kaydediyoruz gibi
public class IslemDosyasi {
    private File dosya;

    // islemlerin saklanacagi dosyanin yolunu alir
    public IslemDosyasi(String dosyaYolu) {
        this.dosya = new File(dosyaYolu);
    }

    //program acilirken dosyadaki tum islemleri okuyup bagli listeye tarih sirasina gore yukler
    //dosya henuz yoksa hicbir sey yapmaz
    public void yukle(IslemGecmisi gecmis) throws IOException {
        if(!dosya.exists()) return;

        try(BufferedReader okuyucu = new BufferedReader(new FileReader(dosya))) {
            String satir;
            while((satir = okuyucu.readLine()) != null) {
                if(satir.isBlank()) continue; // bos satirlari atla
                gecmis.siraliEkle(Islem.dosyaSatirindanOlustur(satir));
            }
        }
    }

    //her degisiklikten sonra bagli listedeki tum islemleri dosyaya bastan yazar
    //dosyanin eski icerigi tamamen silini, yerine listenin guncel hali yazilir
    public void tumunuKaydet(IslemGecmisi gecmis) throws IOException {
        try(BufferedWriter yazici = new BufferedWriter(new FileWriter(dosya, false))) {
            //bagli listeyi bastan sona gez, her islemi bir satir olarak yaz
            for(ListeDugumu gecici = gecmis.basGetir(); gecici != null; gecici = gecici.sonraki) {
                yazici.write(gecici.islem.dosyaSatirinaCevir());
                yazici.newLine();
            }
        }
    }
}
