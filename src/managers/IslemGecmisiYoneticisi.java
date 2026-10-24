package managers;

import java.io.IOException;
import java.time.LocalDate;

// bagli listeyi, yigiti,ve dosyayi bir arada calistiran sinif
public class IslemGecmisiYoneticisi {
    private IslemGecmisi gecmis = new IslemGecmisi();
    private GeriAlmaYigiti geriAlmaYigiti = new GeriAlmaYigiti();
    private IslemDosyasi dosya;
    private int sonrakiId;

    //yoneticiyi olusturur ve daha once dosyaya kaydedilmis islemleri listeye yukler
    public IslemGecmisiYoneticisi(String dosyaYolu) throws IOException {
        dosya = new IslemDosyasi(dosyaYolu);
        dosya.yukle(gecmis);
        sonrakiId = gecmis.enBuyukId() + 1; // idler cakismasin diye kaldigi yerden devam eder
    }

    //yeni bir islem olusturur, listeye tarih sirasina gore ekler, yigita atar ve listenin guncel halini dosyaya bastan yazar
    public Islem islemEkle(String tur, double tutar, LocalDate tarih, String aciklama) throws IOException {
        Islem islem = new Islem(sonrakiId++, tur, tutar, tarih, aciklama);
        gecmis.siraliEkle(islem);
        geriAlmaYigiti.ekle(islem);
        dosya.tumunuKaydet(gecmis);
        return islem;
    }

    //undo son eklenen islemi yigittan cikarir,bagli listeden siler ve listenin guncel halini dosyaya bastan yazar boylece
    // dosyadan da silinir, geri alinan islemi dondurur,geri alinacak islem yoksa null dondurur
    public Islem geriAl() throws IOException {
        Islem islem = geriAlmaYigiti.cikar();
        if(islem == null) return null;

        gecmis.sil(islem.idGetir());
        dosya.tumunuKaydet(gecmis);
        return islem;
    }

    //geri alinabilecek islem kalip kalmadigini kontrol eder
    public boolean geriAlinabilirMi() {
        return !geriAlmaYigiti.bosMu();
    }

    //islem gecmisini dondurur yani bagli listeyi, gezinme ve yazdirma icin kullanilir
    public IslemGecmisi gecmisiGetir() {
        return gecmis;
    }
}
