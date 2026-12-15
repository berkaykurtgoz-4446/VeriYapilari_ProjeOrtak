package managers;

import java.io.IOException; // dosya islemlerinde olusabilecek hata
import java.time.LocalDate; // islemlerin tarih turu

// bagli listeyi, yigini,ve dosyayi bir arada calistiran sinif
public class IslemGecmisiYoneticisi { // arayuz liste ve yiginlarla dogrudan ugrasmaz, hep bu sinif uzerinden calisir
    private IslemGecmisi gecmis = new IslemGecmisi(); // tarihe gore sirali cift yonlu liste
    private GeriAlmaYigini geriAlmaYigini = new GeriAlmaYigini(); // yapilan islemler (undo icin)
    private GeriAlmaYigini ileriAlmaYigini = new GeriAlmaYigini(); // geri alinan kayitlar burada tutulur, ileri alma (redo) icin ayni yigin sinifindan ikinci nesne
    private IslemDosyasi dosya; // islemler.btc dosyasi
    private int sonrakiId; // yeni eklenecek islemin alacagi numara

    //yoneticiyi olusturur ve daha once dosyaya kaydedilmis islemleri listeye yukler
    public IslemGecmisiYoneticisi(String dosyaYolu) throws IOException {
        dosya = new IslemDosyasi(dosyaYolu); // dosya nesnesi olusturulur
        dosya.yukle(gecmis); // dosyadaki islemler listeye tarih sirasina gore yuklenir
        sonrakiId = gecmis.enBuyukId() + 1; // idler cakismasin diye kaldigi yerden devam eder
    }

    //yeni bir islem olusturur, listeye tarih sirasina gore ekler, yigina atar ve listenin guncel halini dosyaya bastan yazar
    public Islem islemEkle(String tur, double tutar, LocalDate tarih, String kategori, String aciklama) throws IOException {
        Islem islem = new Islem(sonrakiId++, tur, tutar, tarih, kategori, aciklama); // sonrakiId++: once mevcut deger kullanilir, sonra bir artar
        gecmis.siraliEkle(islem); // listede tarihine gore dogru yere girer
        geriAlmaYigini.ekle(islem, "EKLEME"); // geri alinirken silinecegini bilmek icin turuyle birlikte yigina atilir
        ileriAlmaYigini.temizle(); // yeni islem yapilinca daha once geri alinanlar artik ileri alinamaz
        dosya.tumunuKaydet(gecmis); // listenin guncel hali dosyaya yazilir
        return islem; // olusturulan islem dondurulur
    }

    // undo: yiginin tepesindeki kaydi cikarir, eklenmis bir islemse listeden siler, silinmis bir islemse listeye geri ekler, guncellenmisse eski haline dondurur
    // listenin guncel halini dosyaya yazar, geri alinan islemi dondurur, geri alinacak islem yoksa null dondurur
    public Islem geriAl() throws IOException {
        String tur = geriAlmaYigini.ustTuruGor(); // cikarmadan once ne tur bir kayit oldugunu ogreniyoruz
        Islem islem = geriAlmaYigini.cikar(); // tepedeki kayit cikarilir
        if(islem == null) return null; // yigin bostu, yapilacak bir sey yok

        if(tur.equals("EKLEME")) gecmis.sil(islem.idGetir()); // eklenen islem geri alinirsa silinir
        else if(tur.equals("SILME")) gecmis.siraliEkle(islem); // silinen islem geri alinirsa tarihine gore listeye geri eklenir
        else islem = degistir(islem); // guncelleme geri alinirsa eski hal geri konur, cikan yeni hal ileri alma yiginina gider

        ileriAlmaYigini.ekle(islem, tur); // geri alinan kayit ileri alinabilsin diye ikinci yigina atilir

        dosya.tumunuKaydet(gecmis); // degisiklik dosyaya yazilir
        return islem;
    }

    // redo: geri alinan son kaydi ikinci yigindan cikarir ve aynisini tekrar uygular
    // eklemeyse islem listeye geri eklenir, silmeyse tekrar silinir, guncellemeyse yeni hal tekrar konur, kayit yeniden geri alma yiginina atilir
    public Islem ileriAl() throws IOException {
        String tur = ileriAlmaYigini.ustTuruGor(); // cikarmadan once turu ogren
        Islem islem = ileriAlmaYigini.cikar(); // ileri alma yigininin tepesi cikarilir
        if(islem == null) return null; // ileri alinacak kayit yok

        if(tur.equals("EKLEME")) gecmis.siraliEkle(islem); // geri alinan ekleme tekrar eklenir
        else if(tur.equals("SILME")) gecmis.sil(islem.idGetir()); // geri alinan silme tekrar silinir
        else islem = degistir(islem); // guncelleme: yeni hal tekrar konur, cikan eski hal geri alma yiginina gider

        geriAlmaYigini.ekle(islem, tur); // ileri alinan kayit tekrar geri alinabilir
        dosya.tumunuKaydet(gecmis);
        return islem;
    }

    // ileri alma yigininda kac kayit oldugunu dondurur, ileri al butonunda gostermek icin
    public int ileriAlinabilecekSayi() {
        return ileriAlmaYigini.boyut();
    }

    // siradaki ileri alinacak islemi cikarmadan dondurur, ileri al butonunun ipucu yazisi icin
    public Islem siradakiIleriAlinacak() {
        return ileriAlmaYigini.ustuGor(); // peek: cikarmadan bakar
    }

    // siradaki ileri alinacak kaydin turunu dondurur ("EKLEME", "SILME" veya "GUNCELLEME")
    public String siradakiIleriAlmaTuru() {
        return ileriAlmaYigini.ustTuruGor();
    }

    // id si verilen islemi listeden siler, geri alinabilmesi icin yigina "SILME" olarak atar ve dosyayi gunceller
    // silinen islemi dondurur, bulunamazsa null
    public Islem islemSil(int id) throws IOException {
        Islem islem = gecmis.bul(id); // silmeden once islemi al, yigina koymak icin lazim
        if(islem == null) return null; // bu id yok

        gecmis.sil(id); // listeden cikarilir
        geriAlmaYigini.ekle(islem, "SILME"); // geri alinirsa listeye geri eklenecek
        ileriAlmaYigini.temizle(); // yeni islem yapilinca daha once geri alinanlar artik ileri alinamaz
        dosya.tumunuKaydet(gecmis); // degisiklik dosyaya yazilir
        return islem;
    }

    // id si verilen islemi yeni bilgileriyle degistirir, numarasi ayni kalir
    // tarih de degismis olabilecegi icin eski hali listeden cikarilir, yeni hali tarihine gore sirali eklenir
    // geri alinabilmesi icin eski hali yigina "GUNCELLEME" olarak atilir, guncellenen islemi dondurur, bulamazsa null
    public Islem islemGuncelle(int id, String tur, double tutar, LocalDate tarih, String kategori, String aciklama) throws IOException {
        Islem eski=gecmis.bul(id); // listedeki mevcut hal
        if(eski==null) return null; // bu id yok

        Islem yeni=new Islem(id, tur, tutar, tarih, kategori, aciklama); // ayni numarayla yeni nesne; Islem'de setter olmadigi icin eskisi degistirilmez
        degistir(yeni); // eski cikar, yeni tarihine gore girer
        geriAlmaYigini.ekle(eski, "GUNCELLEME"); // geri alinirken bu eski hal listeye geri konacak
        ileriAlmaYigini.temizle(); // yeni islem yapilinca daha once geri alinanlar artik ileri alinamaz
        dosya.tumunuKaydet(gecmis); // degisiklik dosyaya yazilir
        return yeni;
    }

    // listedeki ayni numarali islemi cikarip yerine verilen islemi tarihine gore sirali ekler
    // cikarilan (listede olan) hali dondurur, geri alma ve ileri almada obur yigina bu atilir
    private Islem degistir(Islem konacak) {
        Islem cikan=gecmis.bul(konacak.idGetir()); // listedeki hali sakla, dondurulecek
        gecmis.sil(konacak.idGetir()); // listeden cikar
        gecmis.siraliEkle(konacak); // yeni hali tarihine gore ekle; tarih degistiyse listede yeri de degisir
        return cikan;
    }

    // siradaki geri alinacak kaydin turunu dondurur ("EKLEME", "SILME" veya "GUNCELLEME"), arayuzdeki ipucu yazisi icin
    public String siradakiGeriAlmaTuru() {
        return geriAlmaYigini.ustTuruGor();
    }

    //geri alinabilecek islem kalip kalmadigini kontrol eder arayuzde is yapacak
    public boolean geriAlinabilirMi() {
        return !geriAlmaYigini.bosMu(); // yigin bos degilse geri alinabilir; geri al butonu buna gore aktif/pasif olur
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
        return gecmis; // arayuz listeyi buradan alip diziyeCevir / tersDiziyeCevir ile ekrana basar
    }
}
