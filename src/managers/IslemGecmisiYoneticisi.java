package managers;

import java.io.IOException;
import java.time.LocalDate;

// bagli listeyi, yigini,ve dosyayi bir arada calistiran sinif
public class IslemGecmisiYoneticisi {
    private IslemGecmisi gecmis = new IslemGecmisi(); // tarihe gore sirali cift yonlu liste
    private GeriAlmaYigini geriAlmaYigini = new GeriAlmaYigini();
    private IslemDosyasi dosya;
    private int sonrakiId;

    //yoneticiyi olusturur ve daha once dosyaya kaydedilmis islemleri listeye yukler
    public IslemGecmisiYoneticisi(String dosyaYolu) throws IOException {
        dosya = new IslemDosyasi(dosyaYolu);
        dosya.yukle(gecmis);
        sonrakiId = gecmis.enBuyukId() + 1; // idler cakismasin diye kaldigi yerden devam eder
    }

    //yeni bir islem olusturur, listeye tarih sirasina gore ekler, yigina atar ve listenin guncel halini dosyaya bastan yazar
    public Islem islemEkle(String tur, double tutar, LocalDate tarih, String kategori, String aciklama) throws IOException {
        Islem islem = new Islem(sonrakiId++, tur, tutar, tarih, kategori, aciklama);
        gecmis.siraliEkle(islem);
        geriAlmaYigini.ekle(islem); //yigina atilir geri alabilmek icin
        dosya.tumunuKaydet(gecmis);
        return islem;
    }

    //undo son eklenen islemi yigindan cikarir,bagli listeden siler ve listenin guncel halini dosyaya bastan yazar boylece
    // dosyadan da silinir, geri alinan islemi dondurur,geri alinacak islem yoksa null dondurur
    public Islem geriAl() throws IOException {
        Islem islem = geriAlmaYigini.cikar();
        if(islem == null) return null;

        gecmis.sil(islem.idGetir());
        dosya.tumunuKaydet(gecmis);
        return islem;
    }

    //geri alinabilecek islem kalip kalmadigini kontrol eder arayuzde is yapacak
    public boolean geriAlinabilirMi() {
        return !geriAlmaYigini.bosMu();
    }

    //yigindaki islem sayisini dondurur, arayuzde arayuzde kac islem geri alinabilir gostermek icin
    public int geriAlinabilecekSayi() {
        return geriAlmaYigini.boyut();
    }

    //siradaki geri alinacak islemi cikarmadan dondurur(peek)
    public Islem siradakiGeriAlinacak() {
        return geriAlmaYigini.ustuGor();
    }

    //islem gecmisini dondurur yani bagli listeyi, gezinme ve yazdirma icin kullanilir
    public IslemGecmisi gecmisiGetir() {
        return gecmis;
    }
}
