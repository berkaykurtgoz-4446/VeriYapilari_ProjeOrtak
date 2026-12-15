package managers;

import java.io.File; // test dosyasini silmek icin
import java.io.IOException; // dosya islemlerinde olusabilecek hata
import java.time.LocalDate; // islem tarihleri icin

//bu test uygulamasidir daha sonra silinebilir dogru calisip calismadigini gormek icin var
//islemleri karisik tarihlerle ekler, siralamayi ve geri almayi ekrana yazdirarak test eder
public class TestYapilari {
    public static void main(String[] args) throws IOException {
        String dosyaYolu = "test_islemler.btc";
        new File(dosyaYolu).delete(); // her testte temiz dosyayla basla

        IslemGecmisiYoneticisi yonetici = new IslemGecmisiYoneticisi(dosyaYolu); // dosya silindigi icin bos liste ve bos yiginlarla baslar

        //tarihler bilerek karisik sirada ekleniyor, listede sirali gorunmeleri gerekir
        yonetici.islemEkle("GELIR", 20000, LocalDate.of(2026, 10, 1), "Maaş", "Maas"); // 1 ekim: bos listeye ilk eleman, bas ve son bu olur
        yonetici.islemEkle("GIDER", 150, LocalDate.of(2026, 10, 20), "Market", "Market"); // 20 ekim: en yeni, sona eklenir
        yonetici.islemEkle("GIDER", 5000, LocalDate.of(2026, 10, 5), "Kira", "Kira"); // 5 ekim: 1 ekim ile 20 ekim arasina girer (araya ekleme testi)
        yonetici.islemEkle("GIDER", 80, LocalDate.of(2026, 10, 12), "Yeme-içme", "Kafe"); // 12 ekim: 5 ekim ile 20 ekim arasina girer

        System.out.println("Bastan sona: eskiden yeniye: "); // beklenen sira: Maas, Kira, Kafe, Market
        yonetici.gecmisiGetir().bastanSonaYazdir(); // sonraki baglantilarini izler
        System.out.println("Sondan basa: yeniden eskiye: "); // beklenen sira: Market, Kafe, Kira, Maas
        yonetici.gecmisiGetir().sondanBasaYazdir(); // onceki baglantilarini izler, cift yonlu liste testi

        System.out.println("geri al: "); // yigin testi: en son eklenen ilk cikar (LIFO)
        System.out.println("geri alinan: "+yonetici.geriAl()); // son eklenen kafe
        System.out.println("geri alinan: "+yonetici.geriAl()); //ondan once kira

        System.out.println("geri aldiktan sonra liste: "); // beklenen: sadece Maas ve Market kalir
        yonetici.gecmisiGetir().bastanSonaYazdir(); // geri alinan iki islem listeden silinmis olmali

        //dosyadan tekrar yukleyerek silinen islemlerin dosyada da olmadigini kontrol et
        System.out.println("dosyadan yeniden yuklenen liste: ");
        new IslemGecmisiYoneticisi(dosyaYolu).gecmisiGetir().bastanSonaYazdir(); // yine sadece Maas ve Market cikmali, cikarsa dosya kaydi dogru

        new File(dosyaYolu).delete(); // test bitince test dosyasi silinir, projede iz kalmaz
    }
}
