package managers;

import java.time.LocalDate; // tarihleri karsilastirmak icin

// kullanicinin ekledigi tek bir gelir veya gideri temsil eder

public class Islem {
    private int id; // her islemi digerinden ayirmak icin
    private String tur; // gelir veya gider
    private double tutar;
    private LocalDate tarih; // bagli listede siralama bu alana gore yapilir
    private String kategori; // islemin hangi gruba ait oldugu (market,kira,maas gibi)
    private String aciklama;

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
        return id;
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
        return id + ";" + tur + ";" + tutar + ";" + tarih + ";" + kategori + ";" + aciklama;
    }

    // dosyadan okunan tek satirlik metinden tekrar islem nesnesi olusturur
    public static Islem dosyaSatirindanOlustur(String satir) {
        String[] parcalar = satir.split(";", 6);
        // burdaki return once olusturup sonra return etmenin kisa versiyonu
        return new Islem(
                Integer.parseInt(parcalar[0]),
                parcalar[1],
                Double.parseDouble(parcalar[2]),
                LocalDate.parse(parcalar[3]),
                parcalar[4],
                parcalar[5]);
    }

    // islemi tekrar okunakli sekilde gormek icin metne cevirir
    @Override
    public String toString() {
        return "#" + id + " | " + tarih + " | " + tur + " | " + kategori + " | " + tutar + " TL | " + aciklama;
    }
}
