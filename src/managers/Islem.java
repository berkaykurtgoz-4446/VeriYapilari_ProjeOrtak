package managers;

import java.time.LocalDate; // tarihleri karsilastirmak icin

// kullanicinin ekledigi tek bir gelir veya gideri temsil eder

public class Islem {
    private int id; // her islemi digerinden ayirmak icin
    private String tur; // gelir veya gider
    private double tutar; // islemlerin tutari, kurus da olabilir bu yuzden double
    private LocalDate tarih; // bagli listede siralama bu alana gore yapilir
    private String kategori; // islemin hangi gruba ait oldugu (market,kira,maas gibi)
    private String aciklama; // kullanicinin yazdigi aciklama, onek agacina da bu ekleniyor

    // yeni bir islem nesnesi olusturur
    public Islem(int id, String tur, double tutar, LocalDate tarih, String kategori, String aciklama) {
        this.id = id;
        this.tur = tur;
        this.tutar = tutar;
        this.tarih = tarih;
        this.kategori=kategori;
        this.aciklama = aciklama;
    }

    // islemlerin id si
    public int idGetir() {
        return id; // alanlar private oldugu icin disaridan sadece bu metotlarla okunur
    }

    // islemlerin turu
    public String turGetir() {
        return tur;
    }

    // islemlerin tutari
    public double tutarGetir() {
        return tutar;
    }

    // islemlerin tarihleri
    public LocalDate tarihGetir() {
        return tarih;
    }

    // islemlerin kategorisi
    public String kategoriGetir() {
        return kategori;
    }

    // islemlerin aciklamalari
    public String aciklamaGetir() {
        return aciklama;
    }

    // islemi dosyaya yazilacak tek satirlik metne ceviriyor
    public String dosyaSatirinaCevir() {
        return id + ";" + tur + ";" + tutar + ";" + tarih + ";" + kategori + ";" + aciklama; // ornek: 12;GIDER;350.0;2026-12-06;Yeme-içme;Kahve
    }

    // dosyadan okunan tek satirlik metinden tekrar islem nesnesi olusturur
    public static Islem dosyaSatirindanOlustur(String satir) { // static: nesne yokken cagrilir, nesneyi kendisi uretir
        String[] parcalar = satir.split(";", 6); // en fazla 6 parca, aciklamada ; varsa bolunmez 6. parcada kalir
        // burdaki return once olusturup sonra return etmenin kisa versiyonu
        return new Islem(
                Integer.parseInt(parcalar[0]), // "12" metnini 12 sayisina cevirir (id)
                parcalar[1], // tur zaten metin
                Double.parseDouble(parcalar[2]), // 350.0 metnini 350.0 sayisina cevirir (tutar)
                LocalDate.parse(parcalar[3]), // "2026-12-06" metnini tarihe cevirir
                parcalar[4], // kategori
                parcalar[5]); // aciklama
    }

    // islemi tekrar okunakli sekilde gormek icin metne cevirir
    @Override // Object sinifindaki toString'i ezer
    public String toString() {
        return "#" + id + " | " + tarih + " | " + tur + " | " + kategori + " | " + tutar + " TL | " + aciklama; // konsolda yazdirirken (TestYapilari) kullanilir
    }
}
