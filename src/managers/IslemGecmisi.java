package managers;

// kullanicinin tum gelir-giderlerini tarih sirasina gore tutan cift yonlu bagli liste
public class IslemGecmisi {
    private ListeDugumu bas; // en eski tarihli islem
    private ListeDugumu son; // en yeni tarihli islem
    private int boyut; // listede kac islem var her ekleme ve silmede guncellenir

    // yeni islemi tarihe bakarak dogru yere ekler
    public void siraliEkle(Islem islem) {
        ListeDugumu yeni = new ListeDugumu(islem);

        if(bas == null) bas = son = yeni; // liste bossa son ve basa yeniyi atiyoruz
        else if(islem.tarihGetir().isBefore(bas.islem.tarihGetir())) {
            // en eski tarihli olan basa ekleriz
            yeni.sonraki = bas;
            bas.onceki = yeni;
            bas = yeni;
        }else {
            // kendisinden sonra gelen ilk daha yeni tarihli islemi bulana kadar ilerle
            ListeDugumu gecici = bas;
            while(gecici.sonraki != null && !gecici.sonraki.islem.tarihGetir().isAfter(islem.tarihGetir())) {
                gecici = gecici.sonraki;
            }

            // yeni dugumu gecici ile gecici.sonraki arasina yerlestir
            yeni.onceki = gecici;
            yeni.sonraki = gecici.sonraki;

            if(gecici.sonraki != null) {
                gecici.sonraki.onceki = yeni;
            }else {
                son = yeni; // sona eklendi
            }

            gecici.sonraki = yeni;
        }

        boyut++;
    }

    // id si verilen islemi listeden cikarir, bulamazsa false bulursa true dondurur
    public boolean sil(int id) {
        ListeDugumu gecici = bas;
        while(gecici != null) {
            if(gecici.islem.idGetir() == id) {
                // onceki dugumu, silinenin sonrakine bagla
                if(gecici.onceki != null) gecici.onceki.sonraki = gecici.sonraki; // tutulan eller degisir
                else bas = gecici.sonraki;
                // sonraki dugumu, silinenin oncekine bagla
                if(gecici.sonraki != null) gecici.sonraki.onceki = gecici.onceki; // tutulan eller degisir
                else son = gecici.onceki;
                boyut--;
                return true;
            }

            gecici = gecici.sonraki;
        }

        return false;
    }

    // id si verilen islemi bulup dondurur, yoksa null doner
    // arayuzdeki arama kutusunda islem bulmak icin yaptim
    public Islem bul(int id) {
        for(ListeDugumu gecici = bas; gecici != null; gecici = gecici.sonraki) {
            if(gecici.islem.idGetir() == id)
                return gecici.islem;
        }

        return null;
    }

    // yeni islemlere numara vermek icin en buyuk id yi dondurur, liste bossa 0
    public int enBuyukId() {
        int enBuyuk = 0;
        for(ListeDugumu gecici = bas; gecici != null; gecici=gecici.sonraki) {
            if(gecici.islem.idGetir() > enBuyuk) enBuyuk = gecici.islem.idGetir();
        }

        return enBuyuk;
    }

    // listedeki islem sayisini dondurur
    public int boyut() {
        return boyut;
    }

    // liste bos mu diye kontrol eder
    public boolean bosMu() {
        return bas == null;
    }

    //listenin ilk dugumunu dondurur
    ListeDugumu basGetir() {
        return bas;
    }

    // gecmisi eskiden yeniye dogru bastan sona ileri dogru yazdirir
    public void bastanSonaYazdir() {
        for(ListeDugumu gecici = bas; gecici != null; gecici = gecici.sonraki) {
            System.out.println(gecici.islem);
        }
    }

    // cift yonlu bagli liste sayesinde gecmisi yeniden eskiye sondan basa geriye dogru yazdirir
    public void sondanBasaYazdir() {
        for(ListeDugumu gecici = son; gecici != null; gecici = gecici.onceki) {
            System.out.println(gecici.islem);
        }
    }

    // listedeki islemleri bastan sona diziye koyar, arayuzde listelemek icin kullanilir
    public Islem[] diziyeCevir() {
        Islem[] dizi = new Islem[boyut];
        int i = 0;
        for(ListeDugumu gecici=bas; gecici!=null; gecici=gecici.sonraki) {
            dizi[i] = gecici.islem;
            i++;
        }
        return dizi;
    }

    // listeyi sondan basa onceki baglantilariyla gezip diziye koyar, yeniden eskiye siralama icin
    public Islem[] tersDiziyeCevir() {
        Islem[] dizi = new Islem[boyut];
        int i=0;
        for(ListeDugumu gecici=son; gecici!=null; gecici=gecici.onceki) {
            dizi[i] = gecici.islem;
            i++;
        }
        return dizi;
    }
}
