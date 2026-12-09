package managers;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;

//bu test uygulamasidir daha sonra silinebilir dogru calisip calismadigini gormek icin var
//islemleri karisik tarihlerle ekler, siralamayi ve geri almayi ekrana yazdirarak test eder
public class TestYapilari {
    public static void main(String[] args) throws IOException {
        String dosyaYolu = "test_islemler.btc";
        new File(dosyaYolu).delete(); // her testte temiz dosyayla basla

        IslemGecmisiYoneticisi yonetici = new IslemGecmisiYoneticisi(dosyaYolu);

        //tarihler bilerek karisik sirada ekleniyor, listede sirali gorunmeleri gerekir
        yonetici.islemEkle("GELIR", 20000, LocalDate.of(2026, 10, 1), "Maaş", "Maas");
        yonetici.islemEkle("GIDER", 150, LocalDate.of(2026, 10, 20), "Market", "Market");
        yonetici.islemEkle("GIDER", 5000, LocalDate.of(2026, 10, 5), "Kira", "Kira");
        yonetici.islemEkle("GIDER", 80, LocalDate.of(2026, 10, 12), "Yeme-içme", "Kafe");

        System.out.println("Bastan sona: eskiden yeniye: ");
        yonetici.gecmisiGetir().bastanSonaYazdir();
        System.out.println("Sondan basa: yeniden eskiye: ");
        yonetici.gecmisiGetir().sondanBasaYazdir();

        System.out.println("geri al: ");
        System.out.println("geri alinan: "+yonetici.geriAl()); // son eklenen kafe
        System.out.println("geri alinan: "+yonetici.geriAl()); //ondan once kira

        System.out.println("geri aldiktan sonra liste: ");
        yonetici.gecmisiGetir().bastanSonaYazdir();

        //dosyadan tekrar yukleyerek silinen islemlerin dosyada da olmadigini kontrol et
        System.out.println("dosyadan yeniden yuklenen liste: ");
        new IslemGecmisiYoneticisi(dosyaYolu).gecmisiGetir().bastanSonaYazdir();

        new File(dosyaYolu).delete();
    }
}
