package managers;

import java.io.IOException;
import java.time.LocalDate;

// bagli listeyi, yigini,ve dosyayi bir arada calistiran sinif
public class IslemGecmisiYoneticisi {
    private IslemGecmisi gecmis = new IslemGecmisi(); // tarihe gore sirali cift yonlu liste
    private GeriAlmaYigini geriAlmaYigini = new GeriAlmaYigini();
    private GeriAlmaYigini ileriAlmaYigini = new GeriAlmaYigini(); // geri alinan kayitlar burada tutulur, ileri alma (redo) icin ayni yigin sinifindan ikinci nesne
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
        geriAlmaYigini.ekle(islem, "EKLEME"); // geri alinirken silinecegini bilmek icin turuyle birlikte yigina atilir
        ileriAlmaYigini.temizle(); // yeni islem yapilinca daha once geri alinanlar artik ileri alinamaz
        dosya.tumunuKaydet(gecmis);
        return islem;
    }

    // undo: yiginin tepesindeki kaydi cikarir, eklenmis bir islemse listeden siler, silinmis bir islemse listeye geri ekler
    // listenin guncel halini dosyaya yazar, geri alinan islemi dondurur, geri alinacak islem yoksa null dondurur
    public Islem geriAl() throws IOException {
        String tur = geriAlmaYigini.ustTuruGor(); // cikarmadan once ne tur bir kayit oldugunu ogreniyoruz
        Islem islem = geriAlmaYigini.cikar();
        if(islem == null) return null;

        if(tur.equals("EKLEME")) gecmis.sil(islem.idGetir()); // eklenen islem geri alinirsa silinir
        else gecmis.siraliEkle(islem); // silinen islem geri alinirsa tarihine gore listeye geri eklenir

        ileriAlmaYigini.ekle(islem, tur); // geri alinan kayit ileri alinabilsin diye ikinci yigina atilir

        dosya.tumunuKaydet(gecmis);
        return islem;
    }

    // redo: geri alinan son kaydi ikinci yigindan cikarir ve aynisini tekrar uygular
    // eklemeyse islem listeye geri eklenir, silmeyse tekrar silinir, kayit yeniden geri alma yiginina atilir
    public Islem ileriAl() throws IOException {
        String tur = ileriAlmaYigini.ustTuruGor();
        Islem islem = ileriAlmaYigini.cikar();
        if(islem == null) return null;

        if(tur.equals("EKLEME")) gecmis.siraliEkle(islem);
        else gecmis.sil(islem.idGetir());
        geriAlmaYigini.ekle(islem, tur); // ileri alinan kayit tekrar geri alinabilir
        dosya.tumunuKaydet(gecmis);
        return islem;
    }

    // ileri alma yigininda kac kayit oldugunu dondurur, ileri al butonunda gostermek icin
    public int ileriAlinabilecekSayi() {
        return ileriAlmaYigini.boyut();
    }

    // siradaki geri alinacak islemi cikarmadan dondurur, ipucu yazisi icin
    public Islem siradakiIleriAlinacak() {
        return ileriAlmaYigini.ustuGor();
    }

    // siradaki ileri alinacak kaydin turunu dondurur ("EKLEME" veya "SILME")
    public String siradakiIleriAlmaTuru() {
        return ileriAlmaYigini.ustTuruGor();
    }

    // id si verilen islemi listeden siler, geri alinabilmesi icin yigina "SILME" olarak atar ve dosyayi gunceller
    // silinen islemi dondurur, bulunamazsa null
    public Islem islemSil(int id) throws IOException {
        Islem islem = gecmis.bul(id);
        if(islem == null) return null;

        gecmis.sil(id);
        geriAlmaYigini.ekle(islem, "SILME");
        ileriAlmaYigini.temizle(); // yeni islem yapilinca daha once geri alinanlar artik ileri alinamaz
        dosya.tumunuKaydet(gecmis);
        return islem;
    }

    // siradaki geri alinacak kaydin turunu dondurur ("EKLEME" veya "SILME"), arayuzdeki ipucu yazisi icin
    public String siradakiGeriAlmaTuru() {
        return geriAlmaYigini.ustTuruGor();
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
