package managers;

// kullanicinin tum gelir-giderlerini tarih sirasina gore tutan cift yonlu bagli liste
public class IslemGecmisi {
    private ListeDugumu bas; // en eski tarihli islem
    private ListeDugumu son; // en yeni tarihli islem
    private int boyut; // listede kac islem var her ekleme ve silmede guncellenir

    // yeni islemi tarihe bakarak dogru yere ekler
    public void siraliEkle(Islem islem) {
        ListeDugumu yeni = new ListeDugumu(islem); // islemi tasiyan, henuz baglantisi olmayan dugum

        if(bas == null) bas = son = yeni; // liste bossa son ve basa yeniyi atiyoruz
        else if(islem.tarihGetir().isBefore(bas.islem.tarihGetir())) { // yeni islem bastakinden de eskiyse
            // en eski tarihli olan basa ekleriz
            yeni.sonraki = bas; // yeni'nin sagi eski bas olur
            bas.onceki = yeni; // eski bas'in solu yeni olur
            bas = yeni; // artik listenin basi yeni dugumu
        }else {
            // kendisinden sonra gelen ilk daha yeni tarihli islemi bulana kadar ilerle
            ListeDugumu gecici = bas; // bastan baslayarak gezecek isaretci
            while(gecici.sonraki != null && !gecici.sonraki.islem.tarihGetir().isAfter(islem.tarihGetir())) { // sonraki dugum yoksa ya da sonrakinin tarihi yeniden sonraytsa durur
                gecici = gecici.sonraki; // bir saga kay
            } // ayni tarihli islemler varsa yeni olan onlarin sagina eklenir

            // yeni dugumu gecici ile gecici.sonraki arasina yerlestir
            yeni.onceki = gecici; // yeni'nin solu gecici
            yeni.sonraki = gecici.sonraki; // yeninin sagi geciciden sonraki dugum (sona ekleniyorsa null)

            if(gecici.sonraki != null) { // araya ekleniyorsa
                gecici.sonraki.onceki = yeni; // sagdaki dugumun solu artik yeni
            }else {
                son = yeni; // sona eklendi
            }

            gecici.sonraki = yeni; // geciciden sonraki artik yeni; bu satir en sonda cunku yukarida eski gecici.sonraki kullanildi
        }

        boyut++; // eleman sayisi 1 artar
    } // en kotu durumda butun liste gezilir: O(n)

    // id si verilen islemi listeden cikarir, bulamazsa false, bulursa true dondurur
    public boolean sil(int id) {
        ListeDugumu gecici = bas; // bastan aramaya basla
        while(gecici != null) { // liste bitene kadar
            if(gecici.islem.idGetir() == id) { // silinecek dugum bulundu
                // onceki dugumu, silinenin sonrakine bagla
                if(gecici.onceki != null) gecici.onceki.sonraki = gecici.sonraki; // soldaki dugumun sag eli silineni birakip sagdakini tutar
                else bas = gecici.sonraki; // silinen bastaysa yeni bas sonraki olur
                // sonraki dugumu, silinenin oncekine bagla
                if(gecici.sonraki != null) gecici.sonraki.onceki = gecici.onceki; // sagdaki dugumun sol eli silineni birakip soldakini tutar
                else son = gecici.onceki; // silinen sondaysa yeni son onceki olur
                boyut--; // eleman sayisi 1 azalir
                return true; // dugum'e artik kimse baglanmadigi icin java onu bellekten temizler
            }

            gecici = gecici.sonraki; // bulunamadiysa bir saga kay
        }

        return false; // liste bitti, bu id yok
    }

    // id si verilen islemi bulup dondurur, yoksa null doner
    // arayuzdeki arama kutusunda islem bulmak icin yaptim
    public Islem bul(int id) {
        for(ListeDugumu gecici = bas; gecici != null; gecici = gecici.sonraki) { // bastan sona gez
            if(gecici.islem.idGetir() == id) // id eslesiyorsa
                return gecici.islem; // islemi dondur ve metottan cik
        }

        return null; // bulunamadi
    }

    // yeni islemlere numara vermek icin en buyuk id yi dondurur, liste bossa 0
    public int enBuyukId() {
        int enBuyuk = 0;
        for(ListeDugumu gecici = bas; gecici != null; gecici=gecici.sonraki) { // butun listeyi gez
            if(gecici.islem.idGetir() > enBuyuk) enBuyuk = gecici.islem.idGetir(); // daha buyuk id gorulurse onu tut
        } // liste tarihe gore sirali, id ye gore degil; bu yuzden son dugume bakmak yetmez, hepsi gezilir

        return enBuyuk;
    }

    // listedeki islem sayisini dondurur
    public int boyut() {
        return boyut; // sayac tuttugumuz icin listeyi saymaya gerek yok: O(1)
    }

    // liste bos mu diye kontrol eder
    public boolean bosMu() {
        return bas == null; // bas yoksa liste bostur
    }

    //listenin ilk dugumunu dondurur
    ListeDugumu basGetir() {
        return bas;
    }

    // gecmisi eskiden yeniye dogru bastan sona ileri dogru yazdirir
    public void bastanSonaYazdir() { // sadece konsol testinde (TestYapilari) kullaniliyor
        for(ListeDugumu gecici = bas; gecici != null; gecici = gecici.sonraki) {
            System.out.println(gecici.islem);
        }
    }

    // cift yonlu bagli liste sayesinde gecmisi yeniden eskiye sondan basa geriye dogru yazdirir
    public void sondanBasaYazdir() { // sadece konsol testinde (TestYapilari) kullaniliyor
        for(ListeDugumu gecici = son; gecici != null; gecici = gecici.onceki) {
            System.out.println(gecici.islem);
        }
    }

    // listedeki islemleri bastan sona diziye koyar, arayuzde listelemek icin kullanilir
    public Islem[] diziyeCevir() {
        Islem[] dizi = new Islem[boyut]; // boyut bilindigi icin dizi tam olcude acilir
        int i = 0;
        for(ListeDugumu gecici=bas; gecici!=null; gecici=gecici.sonraki) { // bastan sona gez
            dizi[i] = gecici.islem; // islemi diziye koy
            i++;
        }
        return dizi; // eskiden yeniye sirali dizi; tutar ve aciklama siralamasinda bu dizi merge sort ile yeniden siralanir
    }

    // listeyi sondan basa onceki baglantilariyla gezip diziye koyar, yeniden eskiye siralama icin
    public Islem[] tersDiziyeCevir() {
        Islem[] dizi = new Islem[boyut];
        int i=0;
        for(ListeDugumu gecici=son; gecici!=null; gecici=gecici.onceki) { // sondan basa gez, siralama algoritmasi gerekmez
            dizi[i] = gecici.islem;
            i++;
        }
        return dizi; // yeniden eskiye sirali dizi, islemler sayfasinin varsayilan siralamasi
    }
}
