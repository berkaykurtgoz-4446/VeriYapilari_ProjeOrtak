package managers;

// son islemi geri almak icin kullanilan yigin kullanilir tabak sirasi gibi LIFO
public class GeriAlmaYigini { // ayni siniftan iki nesne var: biri geri alma, biri ileri alma icin
    private YiginDugumu ust; //yiginin tepesi, en son eklenen islem
    private int boyut; // yiginda kac islem var

    //push islemi yiginin en ustune koyar
    public void ekle(Islem islem, String islemTuru) {
        YiginDugumu yeni = new YiginDugumu(islem, islemTuru); // islemi ve turunu tasiyan dugum
        yeni.alt = ust; // yeninin alti suanki tepe olur (yigin bossa null)
        ust = yeni; // artik tepe yeni dugum
        boyut++; // eleman sayisi 1 artar
    } // listeyi gezmeden sadece tepede is yapildigi icin O(1)

    //pop yigindan en ustteki islemi cikarip dondurur, yigin bossa null dondurur
    public Islem cikar() {
        if(ust == null) return null; // yigin bos, cikarilacak bir sey yok
        Islem islem = ust.islem; // tepedeki islemi kaybetmeden once bir degiskende tut
        ust = ust.alt; // tepe bir asagi kayar, eski tepeye kimse bagli kalmaz ve java onu siler
        boyut--; // eleman sayisi 1 azalir
        return islem; // cikarilan islemi dondur
    } // O(1)

    //ustugor yani peek en ustteki islemi cikarmadan sadece gosterir, yigin bossa null doner
    public Islem ustuGor() {
        return ust == null ? null : ust.islem; // yigin bossa null, degilse tepedeki islem
    } // geri al butonunun ipucu yazisi bunu kullanir

    // en ustteki kaydin turunu cikarmadan dondurur ("EKLEME", "SILME" veya "GUNCELLEME"), yigin bossa null
    public String ustTuruGor() {
        return ust == null ? null : ust.islemTuru; // geriAl cikarmadan once ne yapacagini bu metotla ogrenir
    }

    // yigini bosaltir, yeni bir islem yapildiginda ileri alma yigini icin kullanilir
    public void temizle() {
        ust = null; // tepeyi null yapinca butun dugumlere giden yol kopar, java hepsini siler
        boyut = 0; // sayac sifirlanir
    }

    // yigin bos mu diye kontrol eder
    public boolean bosMu() {
        return ust == null; // tepe yoksa yigin bostur
    }

    // yigindaki islem sayisini dondurur
    public int boyut() {
        return boyut; // geri al ve ileri al butonundaki (3) gibi sayi buradan gelir
    }
}
